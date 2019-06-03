package hu.blackbelt.judo.meta.esm.runtime;

import hu.blackbelt.judo.meta.esm.extension.Mixin;
import hu.blackbelt.judo.meta.esm.facade.TransferObjectType;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.common.util.UniqueEList;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@Slf4j
public class EsmUtils {

    private ResourceSet resourceSet;
    private final Resource extensionResource;

    public EsmUtils(final ResourceSet resourceSet, final URI extensionUri) {
        this.resourceSet = resourceSet;
        final ResourceSet extensionResourceSet = EsmExtensionModelLoader.createEsmExtensionResourceSet();
        extensionResource = extensionResourceSet.createResource(extensionUri);

        getEsmElement(TransferObjectType.class).forEach(transferObjectType -> {
            final Mixin mixin = hu.blackbelt.judo.meta.esm.extension.ExtensionPackage.eINSTANCE.getExtensionFactory().createMixin();
            mixin.setTransferObjectType(transferObjectType);
            extensionResource.getContents().add(mixin);
        });

        getEsmElement(TransferObjectType.class).forEach(transferObjectType -> transferObjectType.getMixins()
                .forEach(includedTransferObjectType -> addToMixin(transferObjectType, includedTransferObjectType)));
    }

    public void addToMixin(final TransferObjectType mixinTransferObjectType, final TransferObjectType includedTransferObjectType) {
        if (!mixinTransferObjectType.getMixins().contains(includedTransferObjectType)) {
            mixinTransferObjectType.getMixins().add(includedTransferObjectType);
        }

        final Mixin mixin = getMixin(mixinTransferObjectType);
        final Mixin includedMixin = getMixin(includedTransferObjectType);

        if (mixin.getIncludes().contains(includedTransferObjectType)) {
            log.debug("Transfer object type {} is already included in {}", includedTransferObjectType.getName(), mixinTransferObjectType.getName());
        } else {
            log.debug("Adding transfer object type {} to mixin {}", includedTransferObjectType.getName(), mixinTransferObjectType.getName());

            final List<TransferObjectType> newIncludes = new UniqueEList<>(includedMixin.getIncludes());
            newIncludes.add(includedTransferObjectType);
            final List<TransferObjectType> newDependencies = new UniqueEList<>(mixin.getDependencies());
            newDependencies.add(mixinTransferObjectType);

            mixin.getIncludes().addAll(newIncludes);
            mixin.getDependencies().stream().forEach(d -> getMixin(d).getIncludes().addAll(newIncludes));

            includedMixin.getDependencies().addAll(newDependencies);
            includedMixin.getIncludes().stream().forEach(i -> getMixin(i).getDependencies().addAll(newDependencies));
        }
    }

    public void removeFromMixin(final TransferObjectType mixinTransferObjectType, final TransferObjectType removedTransferObjectType) {
        final Mixin mixin = getMixin(mixinTransferObjectType);
        final Mixin removedMixin = getMixin(removedTransferObjectType);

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
                getMixin(d).getIncludes().removeAll(includes);
            });

            removedMixin.getDependencies().removeAll(dependencies);
            removedMixin.getIncludes().stream().forEach(i -> getMixin(i).getDependencies().removeAll(dependencies));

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
        return getEsmExtensionElement(Mixin.class).filter(m -> EcoreUtil.equals(m.getTransferObjectType(), transferObjectType)).findAny().get();
    }

    public ResourceSet getExtensionResourceSet() {
        return extensionResource.getResourceSet();
    }

    <T> Stream<T> getEsmElement(final Class<T> clazz) {
        final Iterable<Notifier> esmContents = resourceSet::getAllContents;
        return StreamSupport.stream(esmContents.spliterator(), false)
                .filter(e -> clazz.isAssignableFrom(e.getClass())).map(e -> (T) e);
    }

    <T> Stream<T> getEsmExtensionElement(final Class<T> clazz) {
        return extensionResource.getContents().stream()
                .filter(e -> clazz.isAssignableFrom(e.getClass())).map(e -> (T) e);
    }
}
