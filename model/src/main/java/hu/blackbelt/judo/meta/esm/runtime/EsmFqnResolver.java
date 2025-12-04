package hu.blackbelt.judo.meta.esm.runtime;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;

import hu.blackbelt.judo.meta.esm.cli.FqnResolver;
import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.Claim;
import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.MeasureDefinitionTerm;
import hu.blackbelt.judo.meta.esm.namespace.MimeType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.structure.ClassReference;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.InheritedDataFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.InheritedRelationFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;

public class EsmFqnResolver implements FqnResolver {

	private final Map<String, EObject> cache = new ConcurrentHashMap<>();
	private ResourceSet resourceSet;

	@Override
	public synchronized void bind(ResourceSet resourceSet) {
		this.resourceSet = resourceSet;
		rebuildCache();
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

	private void rebuildCache() {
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
		if (eObject instanceof MeasureDefinitionTerm measureDefinitionTerm) {
			if (measureDefinitionTerm.eContainer() instanceof Measure measure) {
				return Optional.ofNullable(EsmUtils.getNamespaceElementFQName(measure) + ".term[" + measureDefinitionTerm.getUnit().getName() + "]");
			}
		}
		if (eObject instanceof ClassReference classReference) {
			EObject container = classReference.eContainer();
			if (container instanceof NamespaceElement containerElement) {
				String containerFqn = EsmUtils.getNamespaceElementFQName(containerElement);
				if (containerFqn != null) {
					return Optional.of(containerFqn);
				}
			}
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
