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
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.resource.Resource;

/**
 * Compares and merges independently loaded, git-versioned ESM model resources.
 * Elements are matched only by their stable XMI identifiers.
 */
public final class EsmModelCompare {

    /** Which side wins a REAL conflict. */
    public enum Prefer { MINE, THEIRS }

    /** What each side did to the conflicting element. */
    public enum MergeConflictKind {
        /** Both sides changed the same feature differently. */
        CHANGE_CHANGE,
        /** {@code mine} deleted the element, {@code theirs} changed it. */
        DELETE_CHANGE,
        /** {@code mine} changed the element, {@code theirs} deleted it. */
        CHANGE_DELETE
    }

    /**
     * One REAL conflict. Elements are the conflicting element in each state ({@code null} where it
     * does not exist); values are the feature's values before the merge ({@code EObject}s for
     * references, lists for multi-valued features). {@code applied} is true when {@code theirs} won.
     */
    public record MergeConflict(
        MergeConflictKind kind,
        EObject baseElement,
        EObject mineElement,
        EObject theirsElement,
        String feature,
        Object baseValue,
        Object mineValue,
        Object theirsValue,
        String summary,
        boolean applied
    ) {
    }

    /**
     * Result of merging {@code theirs} into {@code mine}. {@code conflicts} lists the summaries of
     * the conflicts left open (mine kept); {@code details} lists every REAL conflict.
     */
    public record MergeResult(int mergedChangeCount, List<String> conflicts, List<MergeConflict> details) {
        public MergeResult {
            conflicts = List.copyOf(conflicts);
            details = List.copyOf(details);
        }

        public MergeResult(int mergedChangeCount, List<String> conflicts) {
            this(mergedChangeCount, conflicts, List.of());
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
        return merge(base, mine, theirs, Prefer.MINE);
    }

    /**
     * Three-way merge as {@link #merge(Resource, Resource, Resource)}. With {@link Prefer#THEIRS}
     * REAL conflicts are resolved for {@code theirs}: mine's conflicting changes are reverted and
     * theirs' applied. The details always describe the states before the merge.
     */
    public static MergeResult merge(Resource base, Resource mine, Resource theirs, Prefer prefer) {
        requireNonNull(prefer, "prefer");
        return merge(base, mine, theirs, conflict -> prefer == Prefer.THEIRS);
    }

    /**
     * Three-way merge where {@code takeTheirs} decides per REAL conflict (described as before the
     * merge, {@code applied == false}) whether {@code theirs} wins; the others keep mine.
     */
    public static MergeResult merge(Resource base, Resource mine, Resource theirs,
                                    java.util.function.Predicate<MergeConflict> takeTheirs) {
        requireNonNull(base, "base");
        requireNonNull(mine, "mine");
        requireNonNull(theirs, "theirs");
        requireNonNull(takeTheirs, "takeTheirs");

        Comparison comparison = compare(mine, theirs, base);
        List<List<Diff>> groups = new ArrayList<>();
        List<String> summaries = new ArrayList<>();
        Set<Diff> conflicted = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Conflict conflict : comparison.getConflicts()) {
            if (conflict.getKind() == ConflictKind.REAL) {
                groups.add(conflict.getDifferences());
                summaries.add(summarizeConflict(conflict));
                conflicted.addAll(conflict.getDifferences());
            }
        }
        addImplicitDeleteConflicts(comparison, conflicted, groups, summaries);

        Set<Diff> taken = Collections.newSetFromMap(new IdentityHashMap<>());
        List<MergeConflict> details = new ArrayList<>();
        for (int i = 0; i < groups.size(); i++) {
            MergeConflict open = describeConflict(groups.get(i), summaries.get(i), false);
            if (takeTheirs.test(open)) {
                taken.addAll(groups.get(i));
                taken.addAll(deleteCleanups(comparison, groups.get(i)));
                details.add(describeConflict(groups.get(i), summaries.get(i), true));
            } else {
                details.add(open);
            }
        }

        // PSEUDO conflict = both sides made the same change: already in mine, nothing to merge.
        Set<Diff> shared = Collections.newSetFromMap(new IdentityHashMap<>());
        comparison.getConflicts().stream()
            .filter(conflict -> conflict.getKind() == ConflictKind.PSEUDO)
            .forEach(conflict -> shared.addAll(conflict.getDifferences()));
        // A clean diff that requires a conflicting diff kept for mine would pull it in when
        // merged (EMF Compare merges requirements first), so it stays out with its conflict.
        Set<Diff> kept = Collections.newSetFromMap(new IdentityHashMap<>());
        conflicted.stream().filter(diff -> !taken.contains(diff)).forEach(kept::add);
        List<Diff> mergeable = comparison.getDifferences().stream()
            .filter(diff -> diff.getSource() == DifferenceSource.RIGHT)
            .filter(diff -> !conflicted.contains(diff) && !shared.contains(diff))
            .filter(diff -> !requiresAny(diff, kept, Collections.newSetFromMap(new IdentityHashMap<>())))
            .toList();
        BatchMerger merger = new BatchMerger(IMerger.RegistryImpl.createStandaloneInstance());
        if (!mergeable.isEmpty()) {
            merger.copyAllRightToLeft(mergeable, new BasicMonitor());
        }
        int merged = mergeable.size();
        if (!taken.isEmpty()) {
            // copyRightToLeft on a LEFT diff reverts mine's change; on a RIGHT diff applies theirs.
            // Containment deletes first: an element deleted in mine must exist again before
            // theirs' feature changes on it can be applied.
            List<Diff> conflictDiffs = comparison.getDifferences().stream()
                .filter(taken::contains)
                .sorted(java.util.Comparator.comparing(diff -> !isContainmentDelete(diff)))
                .toList();
            merger.copyAllRightToLeft(conflictDiffs, new BasicMonitor());
            merged += (int) conflictDiffs.stream().filter(diff -> diff.getSource() == DifferenceSource.RIGHT).count();
        }

        List<String> conflicts = details.stream()
            .filter(conflict -> !conflict.applied())
            .map(MergeConflict::summary)
            .toList();
        return new MergeResult(merged, conflicts, details);
    }

    /**
     * The cleanup of a containment delete in {@code group}: same-side changes inside the deleted
     * subtree (e.g. its dataType unset before removal) and same-side references pointing into it
     * (e.g. an unset mapping). Reverting the delete reverts these too, or the restored element
     * comes back incomplete or unreferenced.
     */
    private static List<Diff> deleteCleanups(Comparison comparison, List<Diff> group) {
        List<Diff> out = new ArrayList<>();
        for (Diff delete : group) {
            if (!isContainmentDelete(delete)) {
                continue;
            }
            Match deleted = comparison.getMatch(((ReferenceChange) delete).getValue());
            if (deleted == null) {
                continue;
            }
            Set<Match> subtree = Collections.newSetFromMap(new IdentityHashMap<>());
            subtree.add(deleted);
            deleted.getAllSubmatches().forEach(subtree::add);
            for (Diff diff : comparison.getDifferences()) {
                if (diff.getSource() != delete.getSource() || group.contains(diff)) {
                    continue;
                }
                boolean inside = subtree.contains(diff.getMatch()); // e.g. unset dataType before removal
                boolean pointingIn = diff instanceof ReferenceChange change &&
                    !change.getReference().isContainment() && change.getValue() != null &&
                    subtree.contains(comparison.getMatch(change.getValue()));
                if (inside || pointingIn) {
                    out.add(diff);
                }
            }
        }
        return out;
    }

    /**
     * EMF Compare treats "deleted on one side, changed to the default value on the other" as
     * compatible (deleting resets every feature) and raises no conflict. For a merge that would
     * silently drop the other side's edit (or merge theirs' delete over mine's change), so every
     * containment delete with non-conflicting changes of the other side inside the deleted subtree
     * becomes one conflict group.
     */
    private static void addImplicitDeleteConflicts(Comparison comparison, Set<Diff> conflicted,
                                                   List<List<Diff>> groups, List<String> summaries) {
        for (Diff delete : comparison.getDifferences()) {
            if (!isContainmentDelete(delete) || conflicted.contains(delete)) {
                continue;
            }
            Match deleted = comparison.getMatch(((ReferenceChange) delete).getValue());
            if (deleted == null) {
                continue;
            }
            List<Diff> group = new ArrayList<>();
            group.add(delete);
            List<Match> subtree = new ArrayList<>();
            subtree.add(deleted);
            deleted.getAllSubmatches().forEach(subtree::add);
            for (Match match : subtree) {
                // Only edits of an element that still exists on the editing side count: when
                // both sides deleted it, the other side's diffs are just its own cleanup.
                EObject onOtherSide = delete.getSource() == DifferenceSource.LEFT ? match.getRight() : match.getLeft();
                if (onOtherSide == null) {
                    continue;
                }
                for (Diff diff : match.getDifferences()) {
                    if (diff.getSource() != delete.getSource() && !conflicted.contains(diff) && !isContainmentDelete(diff)) {
                        group.add(diff);
                    }
                }
            }
            if (group.size() > 1) {
                conflicted.addAll(group);
                groups.add(List.copyOf(group));
                summaries.add(group.stream()
                    .map(EsmModelCompare::summarizeDifference)
                    .filter(java.util.Objects::nonNull)
                    .distinct()
                    .collect(Collectors.joining(" <> ")));
            }
        }
    }

    private static MergeConflict describeConflict(List<Diff> diffs, String summary, boolean applied) {
        boolean mineDeleted = diffs.stream().anyMatch(diff ->
            diff.getSource() == DifferenceSource.LEFT && isContainmentDelete(diff));
        boolean theirsDeleted = diffs.stream().anyMatch(diff ->
            diff.getSource() == DifferenceSource.RIGHT && isContainmentDelete(diff));
        MergeConflictKind kind = mineDeleted ? MergeConflictKind.DELETE_CHANGE
            : theirsDeleted ? MergeConflictKind.CHANGE_DELETE
            : MergeConflictKind.CHANGE_CHANGE;

        // The changed element is the match of the first non-delete diff (the deleted element
        // itself when one side deleted it and the other changed it).
        Diff change = diffs.stream()
            .filter(diff -> !isContainmentDelete(diff))
            .findFirst()
            .orElse(diffs.get(0));
        Match match = change.getMatch();
        EStructuralFeature feature = change instanceof AttributeChange attributeChange
            ? attributeChange.getAttribute()
            : change instanceof ReferenceChange referenceChange ? referenceChange.getReference() : null;
        return new MergeConflict(
            kind,
            match.getOrigin(),
            match.getLeft(),
            match.getRight(),
            feature == null ? null : feature.getName(),
            value(match.getOrigin(), feature),
            value(match.getLeft(), feature),
            value(match.getRight(), feature),
            summary,
            applied
        );
    }

    /** Whether {@code diff} transitively requires one of {@code kept}. */
    private static boolean requiresAny(Diff diff, Set<Diff> kept, Set<Diff> seen) {
        if (kept.isEmpty() || !seen.add(diff)) {
            return false;
        }
        for (Diff required : diff.getRequires()) {
            if (kept.contains(required) || requiresAny(required, kept, seen)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isContainmentDelete(Diff diff) {
        return diff instanceof ReferenceChange referenceChange &&
            referenceChange.getReference().isContainment() &&
            diff.getKind() == DifferenceKind.DELETE;
    }

    private static Object value(EObject element, EStructuralFeature feature) {
        if (element == null || feature == null || !feature.getEContainingClass().isSuperTypeOf(element.eClass())) {
            return null;
        }
        Object value = element.eGet(feature);
        return value instanceof List<?> list ? List.copyOf(list) : value;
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
