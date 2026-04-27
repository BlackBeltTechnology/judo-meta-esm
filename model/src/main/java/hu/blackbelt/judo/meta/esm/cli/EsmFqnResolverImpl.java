package hu.blackbelt.judo.meta.esm.cli;

import java.util.Optional;
import java.util.stream.Stream;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EOperation;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Objects;

import hu.blackbelt.judo.cli.api.FqnCache;
import hu.blackbelt.judo.cli.api.FqnResolver;
import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.Claim;
import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.MeasureDefinitionTerm;
import hu.blackbelt.judo.meta.esm.namespace.MimeType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.operation.InheritedOperationReference;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.Parameter;
import hu.blackbelt.judo.meta.esm.structure.ClassReference;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.InheritedDataFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.InheritedRelationFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;

/**
 * ESM FQN resolver implementation.
 * <p>
 * Implements {@link FqnResolver} from model-cli-api for type-safe FQN resolution.
 * Uses {@link FqnCache} for lazy loading - elements are only loaded when actually requested.
 */
public class EsmFqnResolverImpl implements FqnResolver {

    private ResourceSet resourceSet;
    private FqnCache cache;

    // Static reference to the currently bound resolver for cache invalidation
    private static volatile EsmFqnResolverImpl currentInstance;

    @Override
    public void bind(ResourceSet resourceSet) {
        this.resourceSet = resourceSet;
        this.cache = FqnCache.getCache(resourceSet, this::computeFqn);
        currentInstance = this;
    }

    @Override
    public void unbind() {
        if (resourceSet != null) {
            FqnCache.invalidate(resourceSet);
        }
        this.resourceSet = null;
        this.cache = null;
    }

    @Override
    public boolean isBound() {
        return resourceSet != null;
    }

    @Override
    public String getModelType() {
        return "esm";
    }

    @Override
    public Optional<EObject> resolve(String fqn) {
        if (cache == null) {
            return Optional.empty();
        }
        return cache.resolve(fqn);
    }

    @Override
    public Stream<String> getFqnCollection() {
        if (cache == null) {
            return Stream.empty();
        }
        return cache.getFqnCollection();
    }

    @Override
    public Optional<String> getFqn(EObject eObject) {
        if (cache == null) {
            return Optional.empty();
        }
        return cache.getFqn(eObject);
    }

    @Override
    public Stream<String> findByPattern(String pattern) {
        if (cache == null) {
            return Stream.empty();
        }
        return cache.findByPattern(pattern);
    }

    @Override
    public Optional<EObject> resolveByXmiId(String xmiId) {
        if (xmiId == null || resourceSet == null) {
            return Optional.empty();
        }
        // Iterate through all resources to find element by URI fragment
        return resourceSet.getResources().stream()
                .map(resource -> {
                    try {
                        return resource.getEObject(xmiId);
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(java.util.Objects::nonNull)
                .findFirst();
    }

    /**
     * Invalidates the FQN cache of the currently bound resolver.
     * <p>
     * Call this after mutations to ensure subsequent queries see the new elements.
     */
    public static void invalidateCurrentCache() {
        EsmFqnResolverImpl instance = currentInstance;
        if (instance != null && instance.cache != null) {
            instance.cache.clear();
        }
    }

    private Optional<String> computeFqn(EObject eObject) {
        if (eObject instanceof Model model) {
            return Optional.ofNullable(model.getName());
        }
        if (eObject instanceof MimeType mimeType) {
            return Optional.of(mimeType.getType() + "/" + mimeType.getSubType());
        }
        if (eObject instanceof NamespaceElement namespaceElement) {
            return Optional.ofNullable(EsmUtils.getNamespaceElementFQName(namespaceElement));
        }
        if (eObject instanceof Operation operation) {
            return Optional.ofNullable(EsmUtils.getTransferOperationFQName(operation));
        }
        // Parameter (on Operation - input/output/faults)
        // FQN format: operationFqn/containmentName or operationFqn/faults[name] for multi-valued
        if (eObject instanceof Parameter parameter) {
            EObject container = parameter.eContainer();
            if (container instanceof Operation operation) {
                String operationFqn = EsmUtils.getTransferOperationFQName(operation);
                if (operationFqn != null) {
                    String containmentName = parameter.eContainmentFeature().getName();

                    if ("faults".equals(containmentName)) {
                        // For faults (multi-valued), include name for uniqueness
                        String paramName = parameter.getName();
                        if (paramName != null && !paramName.isBlank()) {
                            return Optional.of(operationFqn + "/faults[" + paramName + "]");
                        } else {
                            int index = operation.getFaults().indexOf(parameter);
                            return Optional.of(operationFqn + "/faults[" + index + "]");
                        }
                    } else {
                        // For input/output (single-valued), containment name is sufficient
                        return Optional.of(operationFqn + "/" + containmentName);
                    }
                }
            }
            return Optional.empty();
        }
        if (eObject instanceof TwoWayRelationMember twoWayRelationMember) {
            return Optional.ofNullable(EsmUtils.getTwoWayRelationFQName(twoWayRelationMember));
        }
        if (eObject instanceof OneWayRelationMember oneWayRelationMember) {
            return Optional.ofNullable(EsmUtils.getOneWayRelationFQName(oneWayRelationMember));
        }
        if (eObject instanceof DataMember dataMember) {
            return Optional.ofNullable(EsmUtils.getDataMemberFQName(dataMember));
        }
        if (eObject instanceof Access access) {
            return Optional.ofNullable(EsmUtils.getAccessFQName(access));
        }
        if (eObject instanceof Claim claim) {
            EObject container = claim.eContainer();
            if (container instanceof NamespaceElement namespaceElement) {
                String containerFqn = EsmUtils.getNamespaceElementFQName(namespaceElement);
                DataMember attribute = claim.getAttribute();
                if (containerFqn != null && attribute != null && attribute.getName() != null) {
                    return Optional.of(containerFqn + EsmUtils.NAMESPACE_SEPARATOR +
                            attribute.getName() + EsmUtils.NAMESPACE_SEPARATOR +
                            claim.getClaimType().getLiteral());
                }
            }
            return Optional.empty();
        }
        if (eObject instanceof InheritedDataFeatureReference inheritedDataFeatureReference) {
            if (inheritedDataFeatureReference.eContainer() instanceof DataMember dataMember) {
                return Optional.ofNullable(EsmUtils.getDataMemberFQName(dataMember) + ".inherited");
            }
        }
        if (eObject instanceof InheritedRelationFeatureReference inheritedRelationFeatureReference) {
            if (inheritedRelationFeatureReference.eContainer() instanceof OneWayRelationMember oneWayRelationMember) {
                return Optional.ofNullable(EsmUtils.getOneWayRelationFQName(oneWayRelationMember) + ".inherited");
            }
            if (inheritedRelationFeatureReference.eContainer() instanceof TwoWayRelationMember twoWayRelationMember) {
                return Optional.ofNullable(EsmUtils.getTwoWayRelationFQName(twoWayRelationMember) + ".inherited");
            }
        }
        if (eObject instanceof InheritedOperationReference inheritedOperationReference) {
            if (inheritedOperationReference.eContainer() instanceof Operation operation) {
                return Optional.ofNullable(EsmUtils.getTransferOperationFQName(operation) + ".inherited");
            }
        }
        if (eObject instanceof MeasureDefinitionTerm measureDefinitionTerm) {
            if (measureDefinitionTerm.eContainer() instanceof Measure measure) {
                return Optional.ofNullable(EsmUtils.getNamespaceElementFQName(measure) + ".term[" + measureDefinitionTerm.getUnit().getName() + "]");
            }
        }
        // ClassReference (including Mapping) is an internal structural element contained
        // within EntityType/TransferObjectType. It should not have its own FQN as that
        // would conflict with its container's FQN and cause the container to be shadowed.
        if (eObject instanceof ClassReference) {
            return Optional.empty();
        }

        // Generic fallback for any contained element that has a name
        // (stored or derived via a getName() EOperation override).
        //
        // We use the judo-ng project convention for naming contained
        // elements: <parentFqn>::<effectiveName> recursively. This is the
        // same formula used by:
        //   - judo-meta-ui's NamedElement.getFQName() (genmodel body):
        //       parent.getFQName() + getSeparator() + getName()
        //       where getSeparator() returns "::".
        //   - judo-tatami-esm2ui ETL operation:
        //       operations/esm/ui/visualElement.eol::fqName():
        //         self.eContainer.fqName() + "::" + self.name
        //   - downstream ETL rules that compose names with
        //       s.fqName() + "::" + ... (e.g.
        //       tabularReferenceFieldTableAddSelector.etl,
        //       operationFormInput.etl).
        //
        // The recursion bottoms out at a NamespaceElement whose FQN is
        // already namespace-unique via getNamespaceElementFQName(). So
        // every intermediate name only needs to be locally unique within
        // its parent (which is a metamodel-level invariant).
        //
        // The bracketed `<containerFqn>/<containment>[<name>]` form stays
        // for the slot-disambiguating cases above (Parameter,
        // MeasureDefinitionTerm, Inherited*) where multiple containment
        // slots share a parent.
        Optional<String> contained = computeContainedFqn(eObject);
        if (contained.isPresent()) {
            return contained;
        }

        return Optional.of(EcoreUtil.getURI(eObject).toString());
    }

    // -----------------------------------------------------------------
    // Generic <parentFqn>::<effectiveName> recursion
    // -----------------------------------------------------------------

    /**
     * Cache of EOperation getter overrides per EClass. Lookup is keyed on the
     * EClass and "name" (the only attribute we currently consider for FQN
     * derivation). {@link Optional#empty()} is used as a negative cache so
     * repeated checks remain O(1).
     */
    private static final ConcurrentHashMap<EClass, Optional<EOperation>> NAME_GETTER_CACHE =
            new ConcurrentHashMap<>();

    /**
     * Computes the FQN of a contained named element using the judo-ng
     * recursive {@code parent::name} convention.
     *
     * <p>The element is considered nameable when:
     * <ul>
     *   <li>It has a {@code name} feature (either as a regular EAttribute
     *       or via a no-arg {@code getName} EOperation override declared
     *       on the EClass), AND</li>
     *   <li>It has an addressable {@code eContainer} — the recursive
     *       {@code computeFqn(container)} returns a non-empty FQN.</li>
     * </ul>
     *
     * <p>The {@code effectiveName} prefers the EOperation override when
     * present (so {@code DataColumn.getName()} returning the bound
     * feature's name wins over the typically-blank stored attribute) and
     * falls back to the stored attribute otherwise.
     *
     * @param eObject the EObject
     * @return the recursive FQN, or {@link Optional#empty()} when the
     *         element has neither a usable name nor an addressable parent
     */
    private Optional<String> computeContainedFqn(EObject eObject) {
        EObject container = eObject.eContainer();
        if (container == null) {
            return Optional.empty();
        }
        String effectiveName = readEffectiveName(eObject);
        if (effectiveName == null || effectiveName.isBlank()) {
            return Optional.empty();
        }
        Optional<String> parentFqn = computeFqn(container);
        if (parentFqn.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(parentFqn.get() + EsmUtils.NAMESPACE_SEPARATOR + effectiveName);
    }

    /**
     * Reads the effective name of an EObject. When the EClass declares a
     * no-arg {@code getName} EOperation override (the genmodel-derived
     * getter pattern, e.g. {@code DataColumn.getName()} returning
     * {@code dataFeature.member.name}), the EOperation is invoked via EMF
     * dynamic dispatch ({@link EObject#eInvoke}). Otherwise the stored
     * {@code name} EAttribute is returned via {@code eGet}.
     *
     * @param eObject the EObject
     * @return the effective name, or {@code null} when neither path
     *         yields a non-blank value
     */
    private static String readEffectiveName(EObject eObject) {
        EStructuralFeature nameFeature = eObject.eClass().getEStructuralFeature("name");
        if (nameFeature == null) {
            return null;
        }
        Optional<EOperation> override = findNameGetterOverride(eObject.eClass());
        if (override.isPresent()) {
            String derived = invokeNameGetter(eObject, override.get());
            if (derived != null && !derived.isBlank()) {
                return derived;
            }
        }
        Object stored = eObject.eGet(nameFeature);
        if (stored instanceof String s && !s.isBlank()) {
            return s;
        }
        return null;
    }

    /**
     * Returns the no-arg, String-returning EOperation that overrides
     * {@code NamedElement.name} on the given EClass, if one is declared on
     * the class or any of its supertypes.
     */
    private static Optional<EOperation> findNameGetterOverride(EClass eClass) {
        if (eClass == null) {
            return Optional.empty();
        }
        return NAME_GETTER_CACHE.computeIfAbsent(eClass, EsmFqnResolverImpl::computeNameGetterOverride);
    }

    private static Optional<EOperation> computeNameGetterOverride(EClass eClass) {
        EStructuralFeature nameFeature = eClass.getEStructuralFeature("name");
        if (nameFeature == null) {
            return Optional.empty();
        }
        EClassifier nameType = nameFeature.getEType();
        for (EOperation op : eClass.getEAllOperations()) {
            if (!op.getEParameters().isEmpty()) {
                continue;
            }
            EClassifier returnType = op.getEType();
            if (returnType == null) {
                continue;
            }
            String opName = op.getName();
            if (!"name".equals(opName) && !"getName".equals(opName)) {
                continue;
            }
            if (!isAssignmentCompatible(returnType, nameType)) {
                continue;
            }
            return Optional.of(op);
        }
        return Optional.empty();
    }

    private static boolean isAssignmentCompatible(EClassifier opType, EClassifier attrType) {
        if (opType == attrType) {
            return true;
        }
        Class<?> opClass = opType.getInstanceClass();
        Class<?> attrClass = attrType.getInstanceClass();
        if (opClass != null && attrClass != null) {
            return attrClass.isAssignableFrom(opClass);
        }
        return Objects.equals(opType.getName(), attrType.getName());
    }

    /**
     * Invokes the EOperation override on the EObject via EMF's eInvoke,
     * which dispatches to the generated implementation without needing
     * Java reflection. Returns null on any failure so the caller falls
     * back to the index-based naming.
     */
    private static String invokeNameGetter(EObject eObject, EOperation operation) {
        try {
            Object result = eObject.eInvoke(operation, new BasicEList<>());
            return result == null ? null : result.toString();
        } catch (Exception e) {
            return null;
        }
    }

}
