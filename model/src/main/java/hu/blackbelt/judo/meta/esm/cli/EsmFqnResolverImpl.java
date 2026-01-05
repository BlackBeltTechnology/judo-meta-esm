package hu.blackbelt.judo.meta.esm.cli;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;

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
 */
public class EsmFqnResolverImpl implements FqnResolver {

    private final Map<String, EObject> cache = new ConcurrentHashMap<>();
    private ResourceSet resourceSet;

    // Static reference to the currently bound resolver for cache invalidation
    private static volatile EsmFqnResolverImpl currentInstance;

    @Override
    public synchronized void bind(ResourceSet resourceSet) {
        this.resourceSet = resourceSet;
        currentInstance = this;
        rebuildCache();
    }

    @Override
    public synchronized void unbind() {
        this.resourceSet = null;
        cache.clear();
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
        if (fqn == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(cache.get(fqn));
    }

    @Override
    public Stream<String> getFqnCollection() {
        return cache.keySet().stream();
    }

    @Override
    public Optional<String> getFqn(EObject eObject) {
        return computeFqn(eObject);
    }

    @Override
    public Stream<String> findByPattern(String pattern) {
        if (pattern == null || pattern.isEmpty()) {
            return getFqnCollection();
        }
        return cache.keySet().stream()
                .filter(fqn -> fqn.matches(pattern));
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
     * This method is thread-safe and will block queries during cache rebuild.
     */
    public static void invalidateCurrentCache() {
        EsmFqnResolverImpl instance = currentInstance;
        if (instance != null) {
            instance.rebuildCache();
        }
    }

    private synchronized void rebuildCache() {
        cache.clear();
        if (resourceSet == null) {
            return;
        }
        TreeIterator<?> iterator = resourceSet.getAllContents();
        while (iterator.hasNext()) {
            Object next = iterator.next();
            if (next instanceof EObject current) {
                computeFqn(current).ifPresent(fqn -> cache.put(fqn, current));
            }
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

        EStructuralFeature nameFeature = eObject.eClass().getEStructuralFeature("name");
        if (nameFeature != null) {
            Object value = eObject.eGet(nameFeature);
            if (value instanceof String name && !name.isBlank()) {
                return Optional.of(eObject.eClass().getName() + EsmUtils.NAMESPACE_SEPARATOR + name);
            }
        }

        return Optional.of(EcoreUtil.getURI(eObject).toString());
    }
}
