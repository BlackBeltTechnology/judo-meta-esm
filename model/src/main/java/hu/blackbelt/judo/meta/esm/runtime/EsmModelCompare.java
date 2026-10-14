/*-
 * #%L
 * Judo :: Esm :: Model :: Eclipse plugin
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */
package hu.blackbelt.judo.meta.esm.runtime;

import static java.util.Objects.requireNonNull;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.eclipse.emf.common.util.BasicMonitor;
import org.eclipse.emf.compare.AttributeChange;
import org.eclipse.emf.compare.Comparison;
import org.eclipse.emf.compare.Conflict;
import org.eclipse.emf.compare.ConflictKind;
import org.eclipse.emf.compare.Diff;
import org.eclipse.emf.compare.DifferenceKind;
import org.eclipse.emf.compare.DifferenceSource;
import org.eclipse.emf.compare.EMFCompare;
import org.eclipse.emf.compare.Match;
import org.eclipse.emf.compare.ReferenceChange;
import org.eclipse.emf.compare.match.IMatchEngine;
import org.eclipse.emf.compare.match.impl.MatchEngineFactoryImpl;
import org.eclipse.emf.compare.match.impl.MatchEngineFactoryRegistryImpl;
import org.eclipse.emf.compare.merge.BatchMerger;
import org.eclipse.emf.compare.merge.IMerger;
import org.eclipse.emf.compare.scope.DefaultComparisonScope;
import org.eclipse.emf.compare.utils.UseIdentifiers;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;

/**
 * Compares and merges independently loaded, git-versioned ESM model resources.
 * Elements are matched only by their stable XMI identifiers.
 */
public final class EsmModelCompare {

    /** Result of merging {@code theirs} into {@code mine}. */
    public record MergeResult(int mergedChangeCount, List<String> conflicts) {
        public MergeResult {
            conflicts = List.copyOf(conflicts);
        }

        public boolean hasConflicts() {
            return !conflicts.isEmpty();
        }
    }

    private record ContainmentChange(Diff diff, EObject element, boolean created) {
    }

    private EsmModelCompare() {
    }

    /**
     * Compares an older and newer state. The newer resource is the left side of the resulting
     * EMF Compare model, so additions and current values have {@link DifferenceSource#LEFT}.
     */
    public static Comparison diff(Resource older, Resource newer) {
        requireNonNull(older, "older");
        requireNonNull(newer, "newer");
        return compare(newer, older, null);
    }

    /**
     * Produces stable, FQN-based lines suitable for the change section of a git commit message.
     * Details inside a created or deleted containment subtree are folded into its root line.
     */
    public static List<String> summarize(Comparison comparison) {
        requireNonNull(comparison, "comparison");

        List<ContainmentChange> containmentChanges = comparison.getDifferences().stream()
            .map(diff -> containmentChange(comparison, diff))
            .filter(java.util.Objects::nonNull)
            .toList();
        List<ContainmentChange> roots = containmentChanges.stream()
            .filter(candidate -> containmentChanges.stream().noneMatch(other ->
                other != candidate &&
                other.created == candidate.created &&
                isAncestor(other.element, candidate.element)
            ))
            .toList();

        Set<Diff> folded = Collections.newSetFromMap(new IdentityHashMap<>());
        LinkedHashSet<String> lines = new LinkedHashSet<>();
        for (ContainmentChange root : roots) {
            int contained = 0;
            for (Diff candidate : comparison.getDifferences()) {
                if (candidate == root.diff) {
                    continue;
                }
                EObject affected = affectedObject(candidate);
                if (affected != null && isAncestor(root.element, affected)) {
                    folded.add(candidate);
                    contained++;
                }
            }
            folded.add(root.diff);
            String line = (root.created ? "created " : "deleted ") +
                root.element.eClass().getName() + " " + fqn(root.element);
            if (contained > 0) {
                line += " (+" + contained + " contained)";
            }
            lines.add(line);
        }

        comparison.getDifferences().stream()
            .filter(diff -> !folded.contains(diff))
            .map(EsmModelCompare::summarizeDifference)
            .filter(line -> line != null && !line.isBlank())
            .forEach(lines::add);

        List<String> result = new ArrayList<>(lines);
        result.sort(String::compareTo);
        return List.copyOf(result);
    }

    /**
     * Performs a state-based three-way merge. Non-conflicting differences originating from
     * {@code theirs} are copied into {@code mine}; REAL conflicts are returned and left untouched.
     */
    public static MergeResult merge(Resource base, Resource mine, Resource theirs) {
        requireNonNull(base, "base");
        requireNonNull(mine, "mine");
        requireNonNull(theirs, "theirs");

        Comparison comparison = compare(mine, theirs, base);
        List<Conflict> realConflicts = comparison.getConflicts().stream()
            .filter(conflict -> conflict.getKind() == ConflictKind.REAL)
            .toList();
        Set<Diff> conflicted = Collections.newSetFromMap(new IdentityHashMap<>());
        realConflicts.forEach(conflict -> conflicted.addAll(conflict.getDifferences()));

        List<Diff> mergeable = comparison.getDifferences().stream()
            .filter(diff -> diff.getSource() == DifferenceSource.RIGHT)
            .filter(diff -> !conflicted.contains(diff))
            .toList();
        if (!mergeable.isEmpty()) {
            IMerger.Registry registry = IMerger.RegistryImpl.createStandaloneInstance();
            new BatchMerger(registry).copyAllRightToLeft(mergeable, new BasicMonitor());
        }

        List<String> conflicts = realConflicts.stream()
            .map(EsmModelCompare::summarizeConflict)
            .toList();
        return new MergeResult(mergeable.size(), conflicts);
    }

    private static Comparison compare(Resource left, Resource right, Resource origin) {
        IMatchEngine.Factory.Registry registry = new MatchEngineFactoryRegistryImpl();
        MatchEngineFactoryImpl factory = new MatchEngineFactoryImpl(UseIdentifiers.ONLY);
        factory.setRanking(20);
        registry.add(factory);
        EMFCompare emfCompare = EMFCompare.builder()
            .setMatchEngineFactoryRegistry(registry)
            .build();
        return emfCompare.compare(new DefaultComparisonScope(left, right, origin));
    }

    private static ContainmentChange containmentChange(Comparison comparison, Diff diff) {
        if (!(diff instanceof ReferenceChange referenceChange) ||
            !referenceChange.getReference().isContainment() ||
            (diff.getKind() != DifferenceKind.ADD && diff.getKind() != DifferenceKind.DELETE)) {
            return null;
        }
        EObject value = referenceChange.getValue();
        Match valueMatch = comparison.getMatch(value);
        if (valueMatch == null) {
            return null;
        }
        if (valueMatch.getLeft() != null && valueMatch.getRight() == null) {
            return new ContainmentChange(diff, valueMatch.getLeft(), true);
        }
        if (valueMatch.getLeft() == null && valueMatch.getRight() != null) {
            return new ContainmentChange(diff, valueMatch.getRight(), false);
        }
        return null;
    }

    private static String summarizeDifference(Diff diff) {
        EObject affected = affectedObject(diff);
        if (affected == null) {
            return null;
        }
        if (diff instanceof AttributeChange attributeChange) {
            return "changed " + fqn(affected) + "." + attributeChange.getAttribute().getName();
        }
        if (diff instanceof ReferenceChange referenceChange) {
            if (diff.getKind() == DifferenceKind.MOVE && referenceChange.getReference().isContainment()) {
                return summarizeMove(diff, referenceChange);
            }
            return "changed " + fqn(affected) + "." + referenceChange.getReference().getName();
        }
        return "changed " + fqn(affected);
    }

    private static String summarizeMove(Diff diff, ReferenceChange referenceChange) {
        EObject moved = referenceChange.getValue();
        Match match = diff.getMatch().getComparison().getMatch(moved);
        if (match != null && match.getLeft() != null && match.getRight() != null) {
            EObject leftParent = match.getLeft().eContainer();
            EObject rightParent = match.getRight().eContainer();
            Match leftParentMatch = leftParent == null ? null : match.getComparison().getMatch(leftParent);
            Match rightParentMatch = rightParent == null ? null : match.getComparison().getMatch(rightParent);
            boolean sameParent = leftParentMatch != null && leftParentMatch == rightParentMatch;
            boolean sameFeature = match.getLeft().eContainmentFeature() == match.getRight().eContainmentFeature();
            if (sameParent && sameFeature) {
                return "reordered " + fqn(sideObject(match, diff.getSource())) +
                    " in " + referenceChange.getReference().getName();
            }
        }
        EObject current = match == null ? moved : sideObject(match, diff.getSource());
        EObject destination = current == null ? null : current.eContainer();
        return "moved " + fqn(current) + " to " + fqn(destination);
    }

    private static String summarizeConflict(Conflict conflict) {
        return conflict.getDifferences().stream()
            .map(EsmModelCompare::summarizeDifference)
            .filter(java.util.Objects::nonNull)
            .distinct()
            .collect(Collectors.joining(" <> "));
    }

    private static EObject affectedObject(Diff diff) {
        if (diff instanceof ReferenceChange referenceChange &&
            referenceChange.getReference().isContainment() &&
            (diff.getKind() == DifferenceKind.ADD ||
                diff.getKind() == DifferenceKind.DELETE ||
                diff.getKind() == DifferenceKind.MOVE)) {
            return referenceChange.getValue();
        }
        return sideObject(diff.getMatch(), diff.getSource());
    }

    private static EObject sideObject(Match match, DifferenceSource source) {
        if (match == null) {
            return null;
        }
        EObject preferred = source == DifferenceSource.RIGHT ? match.getRight() : match.getLeft();
        if (preferred != null) {
            return preferred;
        }
        if (match.getLeft() != null) {
            return match.getLeft();
        }
        if (match.getRight() != null) {
            return match.getRight();
        }
        return match.getOrigin();
    }

    private static boolean isAncestor(EObject ancestor, EObject object) {
        for (EObject current = object == null ? null : object.eContainer(); current != null; current = current.eContainer()) {
            if (current == ancestor) {
                return true;
            }
        }
        return false;
    }

    private static String fqn(EObject object) {
        if (object == null) {
            return "<root>";
        }
        if (object instanceof Model model) {
            return model.getName();
        }
        if (object instanceof DataMember dataMember) {
            return EsmUtils.getDataMemberFQName(dataMember);
        }
        if (object instanceof TwoWayRelationMember relation) {
            return EsmUtils.getTwoWayRelationFQName(relation);
        }
        if (object instanceof OneWayRelationMember relation) {
            return EsmUtils.getOneWayRelationFQName(relation);
        }
        if (object instanceof Operation operation) {
            return EsmUtils.getTransferOperationFQName(operation);
        }
        if (object instanceof NamespaceElement namespaceElement) {
            return EsmUtils.getNamespaceElementFQName(namespaceElement);
        }
        if (object instanceof NamedElement named && named.getName() != null) {
            String parent = fqn(object.eContainer());
            return parent == null || parent.isBlank()
                ? named.getName()
                : parent + EsmUtils.NAMESPACE_SEPARATOR + named.getName();
        }
        if (object.eContainer() != null) {
            return fqn(object.eContainer()) + "/" + object.eContainmentFeature().getName();
        }
        return object.eClass().getName();
    }
}
