package hu.blackbelt.judo.meta.esm.runtime;

import hu.blackbelt.judo.meta.esm.facade.TransferObjectType;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.ECollections;
import org.eclipse.emf.common.util.EMap;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.common.util.UniqueEList;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.ETypedElement;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.URIHandler;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xmi.impl.EcoreResourceFactoryImpl;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static org.eclipse.emf.ecore.util.builder.EcoreBuilders.*;

@Slf4j
public class EsmUtils {

    public static final String HTTP_WWW_BLACKBELT_HU_META_ESM_EXTENSION = "http:///www.blackbelt.hu/meta/esm/extension";
    public static final String ATTRIBUTE_CONTAINER = "AttributeContainer";
    public static final String TRANSFER_ATTRIBUTE = "transferAttribute";
    public static final String CONTAINERS = "containers";

    /**
     * Mixins are transfer objects that container attributes, references and operations of another transfer object(s).
     */
    private final EMap<TransferObjectType, Mixin> mixins;

    private ResourceSet resourceSet;

    public EsmUtils(final ResourceSet resourceSet) {
        this.resourceSet = resourceSet;

        mixins = ECollections.asEMap(getEsmElement(TransferObjectType.class)
                .collect(Collectors.toMap(transferObjectType -> transferObjectType, transferObjectType -> new Mixin(transferObjectType))));

        getEsmElement(TransferObjectType.class).forEach(transferObjectType -> transferObjectType.getMixins()
                .forEach(includedTransferObjectType -> addToMixin(transferObjectType, includedTransferObjectType)));
    }

    public void addToMixin(final TransferObjectType mixinTransferObjectType, final TransferObjectType includedTransferObjectType) {
        if (!mixinTransferObjectType.getMixins().contains(includedTransferObjectType)) {
            mixinTransferObjectType.getMixins().add(includedTransferObjectType);
        }

        final Mixin mixin = mixins.get(mixinTransferObjectType);
        final Mixin includedMixin = mixins.get(includedTransferObjectType);

        if (mixin.getIncludes().contains(includedTransferObjectType)) {
            log.debug("Transfer object type {} is already included in {}", includedTransferObjectType.getName(), mixinTransferObjectType.getName());
        } else {
            log.debug("Adding transfer object type {} to mixin {}", includedTransferObjectType.getName(), mixinTransferObjectType.getName());

            final List<TransferObjectType> newIncludes = new UniqueEList<>(includedMixin.getIncludes());
            newIncludes.add(includedTransferObjectType);
            final List<TransferObjectType> newDependencies = new UniqueEList<>(mixin.getDependencies());
            newDependencies.add(mixinTransferObjectType);

            mixin.getIncludes().addAll(newIncludes);
            mixin.getDependencies().parallelStream().forEach(d -> mixins.get(d).getIncludes().addAll(newIncludes));

            includedMixin.getDependencies().addAll(newDependencies);
            includedMixin.getIncludes().parallelStream().forEach(i -> mixins.get(i).getDependencies().addAll(newDependencies));
        }
    }

    public void removeFromMixin(final TransferObjectType mixinTransferObjectType, final TransferObjectType removedTransferObjectType) {
        final Mixin mixin = mixins.get(mixinTransferObjectType);
        final Mixin removedMixin = mixins.get(removedTransferObjectType);

        if (mixin.getIncludes().contains(removedTransferObjectType)) {
            log.debug("Removing transfer object type {} from mixin {}", removedTransferObjectType.getName(), mixinTransferObjectType.getName());

            final List<TransferObjectType> includes = new UniqueEList<>(mixin.getIncludes());
            final List<TransferObjectType> dependencies = new UniqueEList<>(removedMixin.getDependencies());

            final Map<TransferObjectType, List<TransferObjectType>> reIncludes = dependencies.stream().collect(Collectors.toMap(d -> d, d -> new UniqueEList<>()));

            mixin.getIncludes().removeAll(includes);
            reIncludes.get(mixinTransferObjectType).addAll(mixinTransferObjectType.getMixins().stream()
                    .filter(i -> includes.contains(i) && !EcoreUtil.equals(i, removedTransferObjectType))
                    .collect(Collectors.toList()));
            mixin.getDependencies().stream().forEach(d -> {
                reIncludes.get(d).addAll(d.getMixins().stream()
                        .filter(i -> includes.contains(i))
                        .collect(Collectors.toList()));
                mixins.get(d).getIncludes().removeAll(includes);
            });

            removedMixin.getDependencies().removeAll(dependencies);
            removedMixin.getIncludes().parallelStream().forEach(i -> mixins.get(i).getDependencies().removeAll(dependencies));

            reIncludes.forEach((transferObjectType, includedTransferObjectTypes) -> includedTransferObjectTypes
                    .forEach(includedTransferObjectType -> addToMixin(transferObjectType, includedTransferObjectType)));
        } else {
            log.debug("Transfer object type {} is already excluded from {}", removedTransferObjectType.getName(), mixinTransferObjectType.getName());
        }

        if (mixinTransferObjectType.getMixins().contains(removedTransferObjectType)) {
            mixinTransferObjectType.getMixins().remove(removedTransferObjectType);
        }
    }

    public Mixin getMixin(final TransferObjectType transferObjectType) {
        return mixins.get(transferObjectType);
    }

    public ResourceSet createEsmExtensionModel(final String name) {
        final ResourceSet extensionResourceSet = createEsmExtensionResourceSet(name);

        return extensionResourceSet;
    }

    public static ResourceSet createEsmExtensionResourceSet(final String name) {
        return createEsmExtensionResourceSet(name, null);
    }

    public static ResourceSet createEsmExtensionResourceSet(final String name, URIHandler uriHandler) {
        final EcorePackage ecore = EcorePackage.eINSTANCE;

        final EClass attributeContainer = newEClassBuilder()
                .withName(ATTRIBUTE_CONTAINER)
                .withEStructuralFeatures(
                        newEReferenceBuilder()
                                .withName(TRANSFER_ATTRIBUTE)
                                .withUpperBound(ETypedElement.UNBOUNDED_MULTIPLICITY)
                                .withEType(ecore.getEString()))
                .withEStructuralFeatures(
                        newEAttributeBuilder()
                                .withName(CONTAINERS)
                                .withUpperBound(ETypedElement.UNBOUNDED_MULTIPLICITY)
                                .withEType(ecore.getEString()))
                .build();

        final EPackage ePackage = newEPackageBuilder()
                .withName("esmExtension")
                .withNsPrefix("esmx")
                .withNsURI(HTTP_WWW_BLACKBELT_HU_META_ESM_EXTENSION)
                .withEClassifiers(attributeContainer)
                .build();

        final ResourceSet resourceSet = new ResourceSetImpl();
        if (uriHandler != null) {
            resourceSet.getURIConverter().getURIHandlers().add(0, uriHandler);
        }
        resourceSet.getResourceFactoryRegistry().getExtensionToFactoryMap().put("*", new EcoreResourceFactoryImpl());
        final Resource resource = resourceSet.createResource(URI.createURI("esmx:" + name));
        resource.getContents().add(ePackage);

        // Register packages
        resourceSet.getPackageRegistry().put(ePackage.getNsURI(), ePackage);
        return resourceSet;
    }

    <T> Stream<T> getEsmElement(final Class<T> clazz) {
        final Iterable<Notifier> asmContents = resourceSet::getAllContents;
        return StreamSupport.stream(asmContents.spliterator(), false)
                .filter(e -> clazz.isAssignableFrom(e.getClass())).map(e -> (T) e);
    }
}
