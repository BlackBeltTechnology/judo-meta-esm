package hu.blackbelt.judo.meta.esm.runtime;

import hu.blackbelt.judo.meta.esm.facade.BoundOperation;
import hu.blackbelt.judo.meta.esm.facade.TransferAttribute;
import hu.blackbelt.judo.meta.esm.facade.TransferObjectType;
import hu.blackbelt.judo.meta.esm.facade.TransferRelation;
import hu.blackbelt.judo.meta.esm.runtime.extension.Mixin;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.ECollections;
import org.eclipse.emf.common.util.EMap;
import org.eclipse.emf.common.util.UniqueEList;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@Slf4j
public class EsmUtils {

    /**
     * Mixins are transfer objects that container attributes, references and operations of another transfer object(s).
     */
    private final EMap<TransferObjectType, Mixin> mixins = ECollections.asEMap(new ConcurrentHashMap<>());
    private boolean failOnError;

    private ResourceSet resourceSet;

    public EsmUtils(final ResourceSet resourceSet) {
        this(resourceSet, false);
    }

    public EsmUtils(final ResourceSet resourceSet, final boolean failOnError) {
        this.resourceSet = resourceSet;
        this.failOnError = failOnError;

        processAllMixins();
    }

    public void setFailOnError(final boolean failOnError) {
        this.failOnError = failOnError;
    }

    public void processAllMixins() {
        mixins.clear();
        mixins.putAll(getEsmElement(TransferObjectType.class)
                .collect(Collectors.toMap(transferObjectType -> transferObjectType, transferObjectType -> new hu.blackbelt.judo.meta.esm.runtime.extension.Mixin(transferObjectType))));

        getEsmElement(TransferObjectType.class).forEach(transferObjectType -> transferObjectType.getMixins()
                .forEach(includedTransferObjectType -> addToMixin(transferObjectType, includedTransferObjectType)));
    }

    public void addToMixin(final TransferObjectType mixinTransferObjectType, final TransferObjectType includedTransferObjectType) {
        if (!mixinTransferObjectType.getMixins().contains(includedTransferObjectType)) {
            mixinTransferObjectType.getMixins().add(includedTransferObjectType);
        }

        final hu.blackbelt.judo.meta.esm.runtime.extension.Mixin mixin = mixins.get(mixinTransferObjectType);
        final hu.blackbelt.judo.meta.esm.runtime.extension.Mixin includedMixin = mixins.get(includedTransferObjectType);

        if (mixin.getIncludes().contains(includedTransferObjectType)) {
            log.debug("Transfer object type {} is already included in {}", includedTransferObjectType.getName(), mixinTransferObjectType.getName());
        } else {
            log.debug("Adding transfer object type {} to mixin {}", includedTransferObjectType.getName(), mixinTransferObjectType.getName());

            final List<TransferObjectType> newIncludes = new UniqueEList<>(includedMixin.getIncludes());
            newIncludes.add(includedTransferObjectType);
            final List<TransferObjectType> newDependencies = new UniqueEList<>(mixin.getDependencies());
            newDependencies.add(mixinTransferObjectType);

            if (newIncludes.parallelStream().anyMatch(i -> newDependencies.contains(i))) {
                if (failOnError) {
                    throw new IllegalStateException("Circular depencency of mixins is not supported");
                } else {
                    log.error("Circular depencency found in mixin: {} (including {})", mixinTransferObjectType.getName(), includedTransferObjectType.getName());
                }
            }

            mixin.getIncludes().addAll(newIncludes);
            mixin.getDependencies().parallelStream().forEach(d -> mixins.get(d).getIncludes().addAll(newIncludes));

            includedMixin.getDependencies().addAll(newDependencies);
            includedMixin.getIncludes().parallelStream().forEach(i -> mixins.get(i).getDependencies().addAll(newDependencies));

            refresh(mixin.getTransferObjectType());
            mixin.getDependencies().parallelStream().forEach(t -> refresh(t));
        }
    }

    public void removeFromMixin(final TransferObjectType mixinTransferObjectType, final TransferObjectType removedTransferObjectType) {
        final hu.blackbelt.judo.meta.esm.runtime.extension.Mixin mixin = mixins.get(mixinTransferObjectType);
        final hu.blackbelt.judo.meta.esm.runtime.extension.Mixin removedMixin = mixins.get(removedTransferObjectType);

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

            refresh(mixin.getTransferObjectType());
            mixin.getDependencies().parallelStream().forEach(t -> refresh(t));
        } else {
            log.debug("Transfer object type {} is already excluded from {}", removedTransferObjectType.getName(), mixinTransferObjectType.getName());
        }

        if (mixinTransferObjectType.getMixins().contains(removedTransferObjectType)) {
            mixinTransferObjectType.getMixins().remove(removedTransferObjectType);
        }
    }

    public hu.blackbelt.judo.meta.esm.runtime.extension.Mixin getMixin(final TransferObjectType transferObjectType) {
        return mixins.get(transferObjectType);
    }

    private void refresh(final TransferObjectType transferObjectType) {
        final Mixin mixin = mixins.get(transferObjectType);

        final Map<String, TransferAttribute> attributes = new ConcurrentHashMap<>();
        final Map<String, TransferRelation> relations = new ConcurrentHashMap<>();
        final Map<String, BoundOperation> operations = new ConcurrentHashMap<>();

        mixin.getIncludes().parallelStream().forEach(i -> {
            attributes.putAll(i.getAttributes().stream().collect(Collectors.toMap(a -> a.getName(), a -> a)));
            relations.putAll(i.getRelations().stream().collect(Collectors.toMap(r -> r.getName(), r -> r)));
            operations.putAll(i.getOperations().stream().collect(Collectors.toMap(o -> o.getName(), o -> o)));
        });

        mixin.getAllTransferAttributes().entrySet().parallelStream()
                .filter(e -> !attributes.containsKey(e.getKey()))
                .forEach(e -> {
                    log.debug("Removing transfer attribute from mixin: {}: {}", mixin, e.getKey());
                    mixin.getAllTransferAttributes().remove(e.getKey());
                });
        mixin.getAllTransferRelations().entrySet().parallelStream()
                .filter(e -> !relations.containsKey(e.getKey()))
                .forEach(e -> {
                    log.debug("Removing transfer relation from mixin: {}: {}", mixin, e.getKey());
                    mixin.getAllTransferRelations().remove(e.getKey());
                });
        mixin.getAllTransferOperations().entrySet().parallelStream()
                .filter(e -> !relations.containsKey(e.getKey()))
                .forEach(e -> {
                    log.debug("Removing bound operation from mixin: {}: {}", mixin, e.getKey());
                    mixin.getAllTransferOperations().remove(e.getKey());
                });

        attributes.entrySet().parallelStream()
                .filter(e -> !mixin.getAllTransferAttributes().containsKey(e.getKey()))
                .forEach(e -> {
                    log.debug("Adding transfer attribute to mixin: {}: {}", mixin, e.getKey());
                    mixin.getAllTransferAttributes().putIfAbsent(e.getKey(), e.getValue());
                });
        relations.entrySet().parallelStream()
                .filter(e -> !mixin.getAllTransferRelations().containsKey(e.getKey()))
                .forEach(e -> {
                    log.debug("Adding transfer relation to mixin: {}: {}", mixin, e.getKey());
                    mixin.getAllTransferRelations().putIfAbsent(e.getKey(), e.getValue());
                });
        operations.entrySet().parallelStream()
                .filter(e -> !mixin.getAllTransferOperations().containsKey(e.getKey()))
                .forEach(e -> {
                    log.debug("Adding transfer operation to mixin: {}: {}", mixin, e.getKey());
                    mixin.getAllTransferOperations().putIfAbsent(e.getKey(), e.getValue());
                });
    }

    <T> Stream<T> getEsmElement(final Class<T> clazz) {
        final Iterable<Notifier> asmContents = resourceSet::getAllContents;
        return StreamSupport.stream(asmContents.spliterator(), false)
                .filter(e -> clazz.isAssignableFrom(e.getClass())).map(e -> (T) e);
    }
}
