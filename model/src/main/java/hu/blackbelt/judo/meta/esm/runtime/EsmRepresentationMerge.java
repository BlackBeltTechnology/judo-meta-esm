package hu.blackbelt.judo.meta.esm.runtime;

/*-
 * #%L
 * Judo :: Esm :: Model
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

import static java.util.Objects.requireNonNull;

import hu.blackbelt.judo.meta.esm.runtime.EsmModelCompare.MergeConflict;
import hu.blackbelt.judo.meta.esm.runtime.EsmModelCompare.MergeConflictKind;
import hu.blackbelt.judo.meta.esm.runtime.EsmModelCompare.MergeResult;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.compare.AttributeChange;
import org.eclipse.emf.compare.Comparison;
import org.eclipse.emf.compare.Diff;
import org.eclipse.emf.compare.EMFCompare;
import org.eclipse.emf.compare.DifferenceSource;
import org.eclipse.emf.compare.Match;
import org.eclipse.emf.compare.ReferenceChange;
import org.eclipse.emf.compare.match.IMatchEngine;
import org.eclipse.emf.compare.match.impl.MatchEngineFactoryImpl;
import org.eclipse.emf.compare.match.impl.MatchEngineFactoryRegistryImpl;
import org.eclipse.emf.compare.scope.DefaultComparisonScope;
import org.eclipse.emf.compare.utils.UseIdentifiers;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EFactory;
import org.eclipse.emf.ecore.impl.DynamicEObjectImpl;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.InternalEObject;
import org.eclipse.emf.ecore.impl.EPackageRegistryImpl;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.util.BasicExtendedMetaData;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xmi.XMIResource;
import org.eclipse.emf.ecore.xmi.XMLHelper;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.eclipse.emf.ecore.xmi.impl.XMIHelperImpl;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceImpl;
import org.eclipse.emf.ecore.xmi.impl.XMLParserPoolImpl;
import org.eclipse.emf.ecore.xmi.impl.XMLSaveImpl;

/**
 * Diff and three-way merge of ESM designer representation files ({@code .aird}, Sirius), file to
 * file, like the model merge: theirs' non-conflicting changes are applied to mine and mine's file
 * is saved in the format Sirius writes; conflicts keep mine and are reported with stable keys.
 * Every difference and conflict carries its {@link Origin} and the {@code xmi:id} of the ESM model
 * element it shows. Nothing editable is returned: other resolutions are made by editing the mine
 * file and merging again. No {@code .model} file is ever written.
 *
 * <p>Sirius and GMF are optional imports of this bundle: they are referenced only reflectively
 * (by nsURI and class name), so the bundle resolves without them. The model-only bundles
 * {@code org.eclipse.sirius.model}, {@code .diagram.model}, {@code .tree.model},
 * {@code .table.model} and {@code org.eclipse.gmf.runtime.notation} must be on the class path
 * when this class is used.
 */
public final class EsmRepresentationMerge {

    /** Where a difference comes from. */
    public enum Origin {
        /** Bookkeeping ({@code changeId}, computed tooltip text): never a conflict. */
        NOISE,
        /** Content Sirius derives from the model (model-initialised trees and tables). */
        GENERATED,
        /** Layout, style, expanded state, hand-created representations and elements. */
        USER
    }

    /** Merge options, as the CLI model merge: prefer theirs, conflict keys to take, dry run. */
    public record Options(boolean preferTheirs, Set<String> take, boolean dryRun) {
        public Options {
            take = take == null ? Set.of() : Set.copyOf(take);
        }

        public static Options defaults() {
            return new Options(false, Set.of(), false);
        }

        public Options preferTheirs(boolean value) {
            return new Options(value, take, dryRun);
        }

        public Options take(Set<String> keys) {
            return new Options(preferTheirs, keys, dryRun);
        }

        public Options dryRun(boolean value) {
            return new Options(preferTheirs, take, value);
        }
    }

    /** The paired ESM model files (read only): base, mine and theirs. */
    public record ModelFiles(Path base, Path mine, Path theirs) {
        public ModelFiles {
            requireNonNull(base, "base");
            requireNonNull(mine, "mine");
            requireNonNull(theirs, "theirs");
        }
    }

    /**
     * One difference between two representation states. {@code kind} is ADD, DELETE, CHANGE or
     * MOVE; {@code elementId} is the Sirius {@code uid} or {@code xmi:id} of the changed element.
     */
    public record RepresentationDifference(
        Origin origin,
        String kind,
        String representation,
        String elementType,
        String elementId,
        String feature,
        String modelElementId
    ) {
    }

    /**
     * One conflict, described with rendered values. {@code key} ({@code <id>[.<feature>]}) is
     * stable across runs and is what {@link Options#take()} accepts. {@code modelCause} is the
     * paired model merge's conflict summary for the shown model element, if any.
     */
    public record RepresentationConflict(
        String key,
        Origin origin,
        MergeConflictKind kind,
        String representation,
        String elementType,
        String feature,
        String base,
        String mine,
        String theirs,
        String modelElementId,
        String modelCause,
        boolean resolvedTheirs
    ) {
    }

    /** A representation element whose model element is not in the merged model. */
    public record DanglingLink(String representation, String elementId, String modelElementId, String modelCause) {
    }

    /**
     * Result of a merge. {@code merged} counts theirs' changes applied to mine: its non-conflicting
     * differences plus the conflicts resolved for theirs, also per origin ({@code mergedByOrigin});
     * {@code conflicts} lists every reported conflict (open and resolved for theirs);
     * {@code refreshRequired} names representations whose generated content kept mine;
     * {@code saved} tells whether the mine file was written.
     */
    public record RepresentationMergeReport(
        int merged,
        Map<Origin, Integer> mergedByOrigin,
        List<RepresentationConflict> conflicts,
        List<String> refreshRequired,
        List<DanglingLink> danglingLinks,
        boolean saved
    ) {
        public RepresentationMergeReport {
            mergedByOrigin = Collections.unmodifiableMap(new EnumMap<>(mergedByOrigin));
            conflicts = List.copyOf(conflicts);
            refreshRequired = List.copyOf(refreshRequired);
            danglingLinks = List.copyOf(danglingLinks);
        }

        /** Conflicts that still keep mine. */
        public long open() {
            return conflicts.stream().filter(conflict -> !conflict.resolvedTheirs()).count();
        }
    }

    /**
     * Representation descriptions of {@code esm.odesign} with {@code initialisation="true"}: their
     * content is built from the model, so it is {@link Origin#GENERATED}.
     */
    public static final Set<String> GENERATED_REPRESENTATIONS = Set.of(
        "Accesspoint Table", "DataTypeTable", "MenuTable", "AnnotationTable", "MimeTypeTable",
        "ModelTree", "TransferObjectViewTree", "TransferObjectFormTree", "TransferObjectTableTree", "ClassTree"
    );

    private static final String ESM_NS = "http://blackbelt.hu/judo/meta/esm";
    private static final String SIRIUS_NS = "http://www.eclipse.org/sirius/1.1.0";
    private static final String NOTATION_NS = "http://www.eclipse.org/gmf/runtime/1.0.3/notation";
    private static final List<String> REQUIRED_PACKAGES = List.of(
        "org.eclipse.sirius.viewpoint.ViewpointPackage",
        "org.eclipse.sirius.diagram.DiagramPackage",
        "org.eclipse.sirius.tree.TreePackage",
        "org.eclipse.sirius.table.metamodel.table.TablePackage",
        "org.eclipse.gmf.runtime.notation.NotationPackage"
    );
    private static final Set<String> NOISE_FEATURES = Set.of("changeId", "tooltipText");
    private static final Set<String> USER_LAYOUT_TYPES = Set.of(
        "Bounds", "Location", "Size", "RelativeBendpoints", "IdentityAnchor", "Ratio"
    );

    private EsmRepresentationMerge() {
    }

    // --- public API ------------------------------------------------------------------------

    /** Read-only differences of {@code newer} against {@code older}; no file is written. */
    public static List<RepresentationDifference> diff(Path older, Path newer) throws IOException {
        requireNonNull(older, "older");
        requireNonNull(newer, "newer");
        Resource olderResource = read(older);
        Resource newerResource = read(newer);
        Comparison comparison = EsmModelCompare.diff(olderResource, newerResource);
        List<RepresentationDifference> out = new ArrayList<>();
        for (Diff diff : comparison.getDifferences()) {
            EObject element = element(diff.getMatch(), DifferenceSource.LEFT);
            String feature = featureName(diff);
            out.add(new RepresentationDifference(
                origin(element, feature),
                kind(diff),
                representationName(element),
                element == null ? null : element.eClass().getName(),
                id(element),
                feature,
                modelElementId(element)
            ));
        }
        return out;
    }

    /** Three-way merge into {@code mine} (see the class comment). */
    public static RepresentationMergeReport merge(Path base, Path mine, Path theirs, Options options) throws IOException {
        return merge(base, mine, theirs, options, null);
    }

    /**
     * Three-way merge into {@code mine}. With {@code model} the paired model files are merged in
     * memory (never written) to attach each conflict's model cause and report dangling links.
     */
    public static RepresentationMergeReport merge(Path base, Path mine, Path theirs, Options options,
                                                  ModelFiles model) throws IOException {
        requireNonNull(base, "base");
        requireNonNull(mine, "mine");
        requireNonNull(theirs, "theirs");
        requireNonNull(options, "options");

        Resource baseResource = read(base);
        Resource mineResource = read(mine);
        Resource theirsResource = read(theirs);

        ModelContext modelContext = model == null ? null : mergeModel(model);
        Set<String> refresh = alignGenerated(baseResource, mineResource, theirsResource);

        Map<Origin, Integer> byOrigin = cleanChangesByOrigin(baseResource, mineResource, theirsResource);
        MergeResult result = EsmModelCompare.merge(baseResource, mineResource, theirsResource, conflict -> {
            EObject element = conflictElement(conflict);
            Origin origin = origin(element, conflict.feature());
            boolean takeTheirs = switch (origin) {
                case NOISE -> "changeId".equals(conflict.feature()) && compareChangeId(conflict.theirsValue(), conflict.mineValue()) > 0;
                case GENERATED -> {
                    String name = representationName(element);
                    if (name != null) {
                        refresh.add(name);
                    }
                    yield false;
                }
                case USER -> options.preferTheirs() || options.take().contains(key(conflict));
            };
            if (takeTheirs) {
                byOrigin.merge(origin, 1, Integer::sum);
            }
            return takeTheirs;
        });

        List<RepresentationConflict> conflicts = new ArrayList<>();
        for (MergeConflict conflict : result.details()) {
            Origin origin = origin(conflictElement(conflict), conflict.feature());
            if (origin != Origin.USER) {
                continue;
            }
            EObject element = conflictElement(conflict);
            String modelId = modelElementId(element);
            conflicts.add(new RepresentationConflict(
                key(conflict),
                origin,
                conflict.kind(),
                representationName(element),
                element == null ? null : element.eClass().getName(),
                conflict.feature(),
                render(conflict.baseValue()),
                render(conflict.mineValue()),
                render(conflict.theirsValue()),
                modelId,
                modelContext == null ? null : modelContext.causes().get(modelId),
                conflict.applied()
            ));
        }


        List<DanglingLink> dangling = modelContext == null ? List.of() : dangling(mineResource, modelContext);

        boolean saved = false;
        if (!options.dryRun()) {
            save(mineResource, mine);
            saved = true;
        }
        int merged = byOrigin.values().stream().mapToInt(Integer::intValue).sum();
        return new RepresentationMergeReport(merged, byOrigin, conflicts,
            new ArrayList<>(refresh), dangling, saved);
    }

    // --- reading and saving ----------------------------------------------------------------

    /**
     * Reads an aird. Extended metadata with lax feature processing keeps model links whose ESM
     * type no longer exists (e.g. a stale {@code accesspoint:AccessPoint} proxy) as unknown
     * content in place, so the file is written back unchanged.
     */
    private static Resource read(Path file) throws IOException {
        EPackage.Registry registry = registry();
        ResourceSet resourceSet = new ResourceSetImpl();
        resourceSet.setPackageRegistry(registry);
        XMIResourceImpl resource = new XMIResourceImpl(URI.createFileURI(file.toAbsolutePath().toString())) {
            @Override
            protected XMLHelper createXMLHelper() {
                return new XMIHelperImpl(this) {
                    @Override
                    public EObject createObject(EFactory factory, EClassifier type) {
                        // DAnalysisImpl links org.eclipse.core.runtime (ILog), which cannot be loaded
                        // on a flat class path mixing differently signed Eclipse jars; everything here
                        // is reflective, so the root is created as a dynamic object.
                        if (type instanceof EClass eClass && "DAnalysis".equals(eClass.getName())
                            && SIRIUS_NS.equals(eClass.getEPackage().getNsURI())) {
                            return new DynamicEObjectImpl(eClass);
                        }
                        // ESM objects in an aird are only links into the model (never resolved).
                        // Generated ESM classes derive values from content a proxy does not have
                        // (e.g. DataField.getName), which breaks EMF Compare copying a link.
                        if (type instanceof EClass eClass && eClass.getEPackage() != null
                            && eClass.getEPackage().getNsURI().startsWith(ESM_NS)) {
                            return new DynamicEObjectImpl(eClass);
                        }
                        return super.createObject(factory, type);
                    }
                };
            }
        };
        resourceSet.getResources().add(resource);
        resource.setIntrinsicIDToEObjectMap(new HashMap<>());
        Map<Object, Object> options = new HashMap<>();
        options.put(XMLResource.OPTION_DEFER_IDREF_RESOLUTION, Boolean.TRUE);
        options.put(XMLResource.OPTION_USE_PARSER_POOL, new XMLParserPoolImpl());
        options.put(XMLResource.OPTION_RECORD_UNKNOWN_FEATURE, Boolean.TRUE);
        options.put(XMLResource.OPTION_EXTENDED_META_DATA, new BasicExtendedMetaData(registry));
        options.put(XMLResource.OPTION_LAX_FEATURE_PROCESSING, Boolean.TRUE);
        try {
            resource.load(options);
        } catch (IOException e) {
            throw new IOException(cannotRead(file, e.getMessage()), e);
        }
        if (!resource.getErrors().isEmpty()) {
            throw new IOException(cannotRead(file, resource.getErrors().get(0).getMessage()));
        }
        return resource;
    }

    /** Files written by an older Sirius fail on attributes that moved (e.g. a diagram's name). */
    private static String cannotRead(Path file, String reason) {
        return "Cannot read " + file + ": " + reason + ". If the file was written by an older designer "
            + "(Sirius before 7), open and save it in the ESM designer first, then merge again.";
    }

    /** Writes like Sirius ({@code xmi:type}, UTF-8) through a temp file moved over the target. */
    private static void save(Resource resource, Path file) throws IOException {
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        Map<Object, Object> options = new HashMap<>();
        options.put(XMLResource.OPTION_ENCODING, "UTF-8");
        options.put(XMIResource.OPTION_USE_XMI_TYPE, Boolean.TRUE);
        options.put(XMLResource.OPTION_EXTENDED_META_DATA,
            new BasicExtendedMetaData(resource.getResourceSet().getPackageRegistry()));
        options.put(XMLResource.OPTION_SAVE_TYPE_INFORMATION, new XMLSaveImpl.XMLTypeInfo() {
            @Override
            public boolean shouldSaveType(EClass objectType, EClassifier featureType, EStructuralFeature feature) {
                return true;
            }

            @Override
            public boolean shouldSaveType(EClass objectType, EClass featureType, EStructuralFeature feature) {
                return true;
            }
        });
        try (var output = Files.newOutputStream(temp)) {
            resource.save(output, options);
        } catch (IOException | RuntimeException e) {
            Files.deleteIfExists(temp);
            throw e;
        }
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    private static EPackage.Registry registry() {
        EPackage.Registry registry = new EPackageRegistryImpl(EPackage.Registry.INSTANCE);
        add(registry, hu.blackbelt.judo.meta.esm.EsmPackage.eINSTANCE);
        for (String className : REQUIRED_PACKAGES) {
            add(registry, sirius(className));
        }
        return registry;
    }

    private static EPackage sirius(String className) {
        try {
            return (EPackage) Class.forName(className).getField("eINSTANCE").get(null);
        } catch (ReflectiveOperationException | LinkageError e) {
            throw new IllegalStateException("EsmRepresentationMerge needs the Sirius/GMF model bundles "
                + "org.eclipse.sirius.model, org.eclipse.sirius.diagram.model, org.eclipse.sirius.tree.model, "
                + "org.eclipse.sirius.table.model and org.eclipse.gmf.runtime.notation on the class path ("
                + className + " not found)", e);
        }
    }

    private static void add(EPackage.Registry registry, EPackage ePackage) {
        registry.put(ePackage.getNsURI(), ePackage);
        ePackage.getESubpackages().forEach(sub -> add(registry, sub));
    }

    // --- generated-item alignment -----------------------------------------------------------

    /**
     * In generated representations, gives base's and theirs' items the uid of mine's item that
     * shows the same model element under the same parent and mapping, so regenerated items match
     * instead of being a delete plus an add. Groups whose key is ambiguous are left alone.
     */
    private static Set<String> alignGenerated(Resource base, Resource mine, Resource theirs) {
        Set<String> regeneratedByTheirs = new TreeSet<>();
        Map<String, EObject> mineByKey = generatedItems(mine);
        for (Resource other : List.of(base, theirs)) {
            Map<String, EObject> otherByKey = generatedItems(other);
            Map<String, String> renames = new LinkedHashMap<>();
            for (Map.Entry<String, EObject> entry : otherByKey.entrySet()) {
                EObject mineItem = mineByKey.get(entry.getKey());
                String mineUid = mineItem == null ? null : uid(mineItem);
                String otherUid = uid(entry.getValue());
                if (mineUid != null && otherUid != null && !mineUid.equals(otherUid)
                    && other.getEObject(mineUid) == null) {
                    renames.put(otherUid, mineUid);
                }
            }
            renames.forEach((from, to) -> {
                EObject item = other.getEObject(from);
                EObject mineItem = mine.getEObject(to);
                if (item != null) {
                    setUid(item, to);
                    alignSingleChildren(item, mineItem, other);
                    if (other == theirs) {
                        String name = representationName(item);
                        if (name != null) {
                            regeneratedByTheirs.add(name);
                        }
                    }
                }
            });
        }
        return regeneratedByTheirs;
    }

    /**
     * Regenerated items get new uids on their single-valued contained children too (their style):
     * give each the uid of mine's child in the same feature, recursively.
     */
    private static void alignSingleChildren(EObject item, EObject mineItem, Resource other) {
        if (mineItem == null) {
            return;
        }
        for (var reference : item.eClass().getEAllContainments()) {
            if (reference.isMany() || reference.isTransient()) {
                continue;
            }
            Object child = item.eGet(reference);
            Object mineChild = mineItem.eGet(reference);
            if (child instanceof EObject childObject && mineChild instanceof EObject mineChildObject
                && childObject.eClass() == mineChildObject.eClass()) {
                String mineUid = uid(mineChildObject);
                if (mineUid != null && !mineUid.equals(uid(childObject)) && other.getEObject(mineUid) == null) {
                    setUid(childObject, mineUid);
                }
                alignSingleChildren(childObject, mineChildObject, other);
            }
        }
    }

    /** Items of generated representations by (representation, parent key, mapping, target); ambiguous keys dropped. */
    private static Map<String, EObject> generatedItems(Resource resource) {
        Map<String, EObject> byKey = new HashMap<>();
        Set<String> ambiguous = new HashSet<>();
        Map<EObject, String> keys = new java.util.IdentityHashMap<>();
        resource.getAllContents().forEachRemaining(object -> {
            if (!isRepresentationItem(object)) {
                return;
            }
            String representation = representationName(object);
            if (representation == null || !GENERATED_REPRESENTATIONS.contains(representation)) {
                return;
            }
            String key = itemKey(object, keys);
            if (key == null) {
                return;
            }
            if (byKey.putIfAbsent(key, object) != null) {
                ambiguous.add(key);
            }
        });
        ambiguous.forEach(byKey::remove);
        return byKey;
    }

    private static String itemKey(EObject item, Map<EObject, String> keys) {
        String cached = keys.get(item);
        if (cached != null) {
            return cached;
        }
        EObject container = item.eContainer();
        String parent = container == null ? "" : isRepresentationItem(container) ? itemKey(container, keys) : String.valueOf(uid(container));
        if (parent == null) {
            return null;
        }
        String target = modelElementId(item);
        String key = parent + "/" + item.eContainingFeature().getName() + "|" + mapping(item) + "|" + target;
        keys.put(item, key);
        return key;
    }

    private static boolean isRepresentationItem(EObject object) {
        String name = object.eClass().getName();
        return name.equals("DTreeItem") || name.equals("DLine") || name.equals("DCell")
            || name.equals("DTargetColumn") || name.equals("DFeatureColumn");
    }

    private static String mapping(EObject item) {
        for (String featureName : List.of("actualMapping", "originMapping", "treeElementMapping")) {
            EStructuralFeature feature = item.eClass().getEStructuralFeature(featureName);
            if (feature != null && !feature.isTransient()) {
                Object value = item.eGet(feature, false);
                if (value instanceof InternalEObject internal && internal.eProxyURI() != null) {
                    return internal.eProxyURI().fragment();
                }
                if (value instanceof EObject eObject) {
                    return EcoreUtil.getURI(eObject).fragment();
                }
            }
        }
        return "";
    }

    // --- classification ---------------------------------------------------------------------

    static Origin origin(EObject element, String feature) {
        if (feature != null && NOISE_FEATURES.contains(feature)) {
            return Origin.NOISE;
        }
        if (element == null) {
            return Origin.USER;
        }
        for (EObject current = element; current != null; current = current.eContainer()) {
            if (current.eClass().getName().equals("UIState")) {
                return Origin.NOISE;
            }
        }
        if (USER_LAYOUT_TYPES.contains(element.eClass().getName()) || element.eClass().getName().endsWith("Style")) {
            return Origin.USER;
        }
        if ("expanded".equals(feature)) {
            return Origin.USER;
        }
        String representation = representationName(element);
        if (representation != null && GENERATED_REPRESENTATIONS.contains(representation)
            && !element.eClass().getName().equals("DRepresentationDescriptor")) {
            return Origin.GENERATED;
        }
        return Origin.USER;
    }

    /**
     * The description name of the representation containing {@code element} (for a descriptor,
     * its own representation's description), or null.
     */
    static String representationName(EObject element) {
        for (EObject current = element; current != null; current = current.eContainer()) {
            if (current.eClass().getName().equals("DRepresentationDescriptor")) {
                return descriptionName(current, "description");
            }
            if (isRepresentation(current)) {
                String name = descriptionName(current, "description");
                return name != null ? name : descriptorNames(current.eResource()).get(uid(current));
            }
        }
        return null;
    }

    private static final Map<Resource, Map<String, String>> DESCRIPTOR_NAMES =
        Collections.synchronizedMap(new java.util.WeakHashMap<>());

    /** Representation uid to description name, from the descriptors' {@code repPath} ({@code #<uid>}). */
    private static Map<String, String> descriptorNames(Resource resource) {
        if (resource == null) {
            return Map.of();
        }
        return DESCRIPTOR_NAMES.computeIfAbsent(resource, r -> {
            Map<String, String> names = new HashMap<>();
            for (EObject root : r.getContents()) {
                if (!root.eClass().getName().equals("DAnalysis")) {
                    continue;
                }
                root.eAllContents().forEachRemaining(object -> {
                    if (!object.eClass().getName().equals("DRepresentationDescriptor")) {
                        return;
                    }
                    EStructuralFeature repPath = object.eClass().getEStructuralFeature("repPath");
                    Object value = repPath == null ? null : object.eGet(repPath);
                    if (value != null && repPath instanceof EAttribute attribute) {
                        String path = EcoreUtil.convertToString(attribute.getEAttributeType(), value);
                        int hash = path == null ? -1 : path.lastIndexOf('#');
                        if (hash >= 0) {
                            names.put(path.substring(hash + 1), descriptionName(object, "description"));
                        }
                    }
                });
            }
            return names;
        });
    }

    private static boolean isRepresentation(EObject object) {
        for (EClass superType : object.eClass().getEAllSuperTypes()) {
            if (superType.getName().equals("DRepresentation") && SIRIUS_NS.equals(superType.getEPackage().getNsURI())) {
                return true;
            }
        }
        return false;
    }

    /** Name of the odesign description an element refers to, from the proxy fragment ({@code [name='X']}). */
    private static String descriptionName(EObject element, String featureName) {
        EStructuralFeature feature = element.eClass().getEStructuralFeature(featureName);
        if (feature == null) {
            return null;
        }
        Object value = element.eGet(feature, false);
        String fragment = null;
        if (value instanceof InternalEObject internal && internal.eProxyURI() != null) {
            fragment = internal.eProxyURI().fragment();
        } else if (value instanceof EObject eObject) {
            EStructuralFeature name = eObject.eClass().getEStructuralFeature("name");
            return name == null ? null : (String) eObject.eGet(name);
        }
        if (fragment == null) {
            return null;
        }
        int start = fragment.lastIndexOf("@ownedRepresentations[name='");
        if (start < 0) {
            return null;
        }
        start += "@ownedRepresentations[name='".length();
        int end = fragment.indexOf("']", start);
        return end < 0 ? null : URI.decode(fragment.substring(start, end));
    }

    // --- model link -------------------------------------------------------------------------

    /** The {@code xmi:id} of the ESM element the nearest semantic decorator (or GMF view) shows. */
    static String modelElementId(EObject element) {
        for (EObject current = element; current != null; current = current.eContainer()) {
            EStructuralFeature target = current.eClass().getEStructuralFeature("target");
            if (target != null && !target.isMany() && target instanceof org.eclipse.emf.ecore.EReference) {
                String id = proxyFragment(current.eGet(target, false));
                if (id != null) {
                    return id;
                }
            }
            if (NOTATION_NS.equals(current.eClass().getEPackage().getNsURI())) {
                EStructuralFeature viewElement = current.eClass().getEStructuralFeature("element");
                if (viewElement != null) {
                    Object decorator = current.eGet(viewElement, false);
                    if (decorator instanceof EObject eObject && !eObject.eIsProxy()) {
                        String id = modelElementId(eObject);
                        if (id != null) {
                            return id;
                        }
                    }
                }
            }
        }
        return null;
    }

    private static String proxyFragment(Object value) {
        if (value instanceof InternalEObject internal && internal.eProxyURI() != null) {
            String uri = internal.eProxyURI().trimFragment().toString();
            return uri.endsWith(".model") ? internal.eProxyURI().fragment() : null;
        }
        return null;
    }

    private record ModelContext(Map<String, String> causes, Set<String> mergedIds) {
    }

    /** Merges the model files in memory (never saved) for causes and the merged id set. */
    private static ModelContext mergeModel(ModelFiles files) throws IOException {
        Resource base = readModel(files.base());
        Resource mine = readModel(files.mine());
        Resource theirs = readModel(files.theirs());
        Comparison changes = EsmModelCompare.diff(base, theirs);
        Map<String, String> causes = new HashMap<>();
        for (Diff diff : changes.getDifferences()) {
            EObject element = element(diff.getMatch(), DifferenceSource.LEFT);
            String id = element == null ? null : ((XMLResource) element.eResource()).getID(element);
            if (id != null) {
                causes.putIfAbsent(id, "theirs: " + kind(diff) + (featureName(diff) == null ? "" : " " + featureName(diff)));
            }
        }
        MergeResult result = EsmModelCompare.merge(base, mine, theirs, conflict -> false);
        for (MergeConflict conflict : result.details()) {
            EObject element = conflict.mineElement() != null ? conflict.mineElement()
                : conflict.theirsElement() != null ? conflict.theirsElement() : conflict.baseElement();
            String id = element == null || element.eResource() == null ? null : ((XMLResource) element.eResource()).getID(element);
            if (id != null) {
                causes.put(id, conflict.kind() + ": " + conflict.summary());
            }
        }
        Set<String> ids = new HashSet<>();
        mine.getAllContents().forEachRemaining(object -> {
            String id = ((XMLResource) mine).getID(object);
            if (id != null) {
                ids.add(id);
            }
        });
        return new ModelContext(causes, ids);
    }

    private static Resource readModel(Path file) throws IOException {
        ResourceSet resourceSet = new ResourceSetImpl();
        resourceSet.setPackageRegistry(registry());
        resourceSet.getResourceFactoryRegistry().getExtensionToFactoryMap().put("*", new EsmResourceFactoryImpl());
        Resource resource = resourceSet.createResource(URI.createFileURI(file.toAbsolutePath().toString()));
        resource.load(Map.of());
        return resource;
    }

    private static List<DanglingLink> dangling(Resource representation, ModelContext model) {
        Map<String, DanglingLink> out = new LinkedHashMap<>();
        representation.getAllContents().forEachRemaining(object -> {
            for (String featureName : List.of("target", "semanticElements")) {
                EStructuralFeature feature = object.eClass().getEStructuralFeature(featureName);
                if (feature == null || feature.isTransient()) {
                    continue;
                }
                Object value = object.eGet(feature, false);
                List<?> values = value instanceof List<?> list ? list : value == null ? List.of() : List.of(value);
                for (Object item : values) {
                    String id = proxyFragment(item);
                    if (id != null && !model.mergedIds().contains(id)) {
                        String elementId = id(object);
                        out.putIfAbsent(elementId + "|" + id,
                            new DanglingLink(representationName(object), elementId, id, model.causes().get(id)));
                    }
                }
            }
        });
        return new ArrayList<>(out.values());
    }

    // --- helpers ----------------------------------------------------------------------------

    /** Stable conflict key: {@code <uid|xmi:id>[.<feature>]}. */
    static String key(MergeConflict conflict) {
        String id = id(conflictElement(conflict));
        return conflict.feature() == null ? id : id + "." + conflict.feature();
    }

    private static EObject conflictElement(MergeConflict conflict) {
        return conflict.mineElement() != null ? conflict.mineElement()
            : conflict.theirsElement() != null ? conflict.theirsElement() : conflict.baseElement();
    }

    static String id(EObject element) {
        if (element == null) {
            return null;
        }
        String uid = uid(element);
        if (uid != null) {
            return uid;
        }
        Resource resource = element.eResource();
        return resource instanceof XMLResource xml ? xml.getID(element) : null;
    }

    private static String uid(EObject element) {
        EStructuralFeature feature = element.eClass().getEStructuralFeature("uid");
        return feature instanceof EAttribute ? (String) element.eGet(feature) : null;
    }

    private static void setUid(EObject element, String uid) {
        EStructuralFeature feature = element.eClass().getEStructuralFeature("uid");
        if (feature instanceof EAttribute) {
            element.eSet(feature, uid);
        }
    }

    private static EObject element(Match match, DifferenceSource preferred) {
        if (match == null) {
            return null;
        }
        EObject first = preferred == DifferenceSource.LEFT ? match.getLeft() : match.getRight();
        if (first != null) {
            return first;
        }
        EObject second = preferred == DifferenceSource.LEFT ? match.getRight() : match.getLeft();
        return second != null ? second : match.getOrigin();
    }

    private static String featureName(Diff diff) {
        if (diff instanceof AttributeChange attributeChange) {
            return attributeChange.getAttribute().getName();
        }
        if (diff instanceof ReferenceChange referenceChange) {
            return referenceChange.getReference().getName();
        }
        return null;
    }

    private static String kind(Diff diff) {
        return switch (diff.getKind()) {
            case ADD -> "ADD";
            case DELETE -> "DELETE";
            case MOVE -> "MOVE";
            case CHANGE -> "CHANGE";
        };
    }

    private static int compareChangeId(Object theirs, Object mine) {
        long theirsValue = parseLong(theirs);
        long mineValue = parseLong(mine);
        return Long.compare(theirsValue, mineValue);
    }

    private static long parseLong(Object value) {
        try {
            return value == null ? Long.MIN_VALUE : Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return Long.MIN_VALUE;
        }
    }

    private static String render(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof List<?> list) {
            List<String> items = new ArrayList<>();
            list.forEach(item -> items.add(render(item)));
            return items.toString();
        }
        if (value instanceof EObject eObject) {
            if (eObject.eIsProxy()) {
                return ((InternalEObject) eObject).eProxyURI().toString();
            }
            String id = id(eObject);
            return eObject.eClass().getName() + (id == null ? "" : ":" + id);
        }
        return value.toString();
    }

    /**
     * Theirs' changes that the merge applies without conflict (RIGHT diffs not in a conflict and
     * not shared with mine), counted by origin, from a read-only comparison before the merge.
     */
    private static Map<Origin, Integer> cleanChangesByOrigin(Resource base, Resource mine, Resource theirs) {
        Map<Origin, Integer> byOrigin = new EnumMap<>(Origin.class);
        for (Origin origin : Origin.values()) {
            byOrigin.put(origin, 0);
        }
        IMatchEngine.Factory.Registry registry = new MatchEngineFactoryRegistryImpl();
        MatchEngineFactoryImpl factory = new MatchEngineFactoryImpl(UseIdentifiers.ONLY);
        factory.setRanking(20);
        registry.add(factory);
        Comparison comparison = EMFCompare.builder().setMatchEngineFactoryRegistry(registry).build()
            .compare(new DefaultComparisonScope(mine, theirs, base));
        Set<Diff> excluded = Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        comparison.getConflicts().forEach(conflict -> excluded.addAll(conflict.getDifferences()));
        for (Diff diff : comparison.getDifferences()) {
            if (diff.getSource() == DifferenceSource.RIGHT && !excluded.contains(diff)) {
                byOrigin.merge(origin(element(diff.getMatch(), DifferenceSource.RIGHT), featureName(diff)), 1, Integer::sum);
            }
        }
        return byOrigin;
    }

}
