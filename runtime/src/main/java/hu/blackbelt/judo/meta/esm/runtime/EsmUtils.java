package hu.blackbelt.judo.meta.esm.runtime;

import hu.blackbelt.judo.meta.esm.extension.Mixin;
import hu.blackbelt.judo.meta.esm.facade.TransferObjectType;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.ECollections;
import org.eclipse.emf.common.util.EMap;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.common.util.UniqueEList;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static hu.blackbelt.judo.meta.esm.extension.util.builder.ExtensionBuilders.*;

@Slf4j
public class EsmUtils {

    /**
     * Mixins are transfer objects that container attributes, references and operations of another transfer object(s).
     */
    private final EMap<TransferObjectType, hu.blackbelt.judo.meta.esm.runtime.temp.Mixin> mixins;
    private final EMap<TransferObjectType, Mixin> newMixins;

    private ResourceSet resourceSet;
    private final Resource extensionResource;

    public EsmUtils(final ResourceSet resourceSet, final URI extensionUri, final Optional<String> esmModelAlias) {
        this.resourceSet = resourceSet;
        final ResourceSet extensionResourceSet = EsmExtensionModelLoader.createEsmExtensionResourceSet();
        extensionResource = extensionResourceSet.createResource(extensionUri);

        mixins = ECollections.asEMap(getEsmElement(TransferObjectType.class)
                .collect(Collectors.toMap(transferObjectType -> transferObjectType, transferObjectType -> new hu.blackbelt.judo.meta.esm.runtime.temp.Mixin(transferObjectType))));

        newMixins = ECollections.asEMap(getEsmElement(TransferObjectType.class)
                .collect(Collectors.toMap(transferObjectType -> transferObjectType, transferObjectType -> newMixinBuilder()
                        .withTransferObjectType((esmModelAlias.isPresent() ? esmModelAlias.get() + "#" : "") + EcoreUtil.getURI(transferObjectType).fragment())
                        .build())));
        extensionResource.getContents().addAll(newMixins.values());

        getEsmElement(TransferObjectType.class).forEach(transferObjectType -> transferObjectType.getMixins()
                .forEach(includedTransferObjectType -> addToMixin(transferObjectType, includedTransferObjectType)));
    }

    public void addToMixin(final TransferObjectType mixinTransferObjectType, final TransferObjectType includedTransferObjectType) {
        if (!mixinTransferObjectType.getMixins().contains(includedTransferObjectType)) {
            mixinTransferObjectType.getMixins().add(includedTransferObjectType);
        }

        final hu.blackbelt.judo.meta.esm.runtime.temp.Mixin mixin = mixins.get(mixinTransferObjectType);
        final hu.blackbelt.judo.meta.esm.runtime.temp.Mixin includedMixin = mixins.get(includedTransferObjectType);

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
        final hu.blackbelt.judo.meta.esm.runtime.temp.Mixin mixin = mixins.get(mixinTransferObjectType);
        final hu.blackbelt.judo.meta.esm.runtime.temp.Mixin removedMixin = mixins.get(removedTransferObjectType);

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

    public hu.blackbelt.judo.meta.esm.runtime.temp.Mixin getMixin(final TransferObjectType transferObjectType) {
        return mixins.get(transferObjectType);
    }

    public ResourceSet getExtensionResourceSet() {
        return extensionResource.getResourceSet();
    }

    <T> Stream<T> getEsmElement(final Class<T> clazz) {
        final Iterable<Notifier> asmContents = resourceSet::getAllContents;
        return StreamSupport.stream(asmContents.spliterator(), false)
                .filter(e -> clazz.isAssignableFrom(e.getClass())).map(e -> (T) e);
    }
}
