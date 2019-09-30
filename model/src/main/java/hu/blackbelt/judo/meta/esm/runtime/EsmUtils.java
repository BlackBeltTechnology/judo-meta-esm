package hu.blackbelt.judo.meta.esm.runtime;

import hu.blackbelt.judo.meta.esm.data.AttributeFeature;
import hu.blackbelt.judo.meta.esm.data.EntityType;
import hu.blackbelt.judo.meta.esm.data.RelationFeature;
import hu.blackbelt.judo.meta.esm.facade.BoundOperation;
import hu.blackbelt.judo.meta.esm.facade.TransferAttribute;
import hu.blackbelt.judo.meta.esm.facade.TransferObjectType;
import hu.blackbelt.judo.meta.esm.facade.TransferRelation;
import hu.blackbelt.judo.meta.esm.runtime.extension.Entity;
import hu.blackbelt.judo.meta.esm.runtime.extension.Mixin;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;

import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.ECollections;
import org.eclipse.emf.common.util.EMap;
import org.eclipse.emf.common.util.UniqueEList;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class EsmUtils {

    private static final Logger log = LoggerFactory.getLogger(EsmUtils.class);

    private final EMap<EntityType, Entity> entities = ECollections.asEMap(new ConcurrentHashMap<>());
    private final EMap<TransferObjectType, Mixin> mixins = ECollections.asEMap(new ConcurrentHashMap<>());
    private boolean failOnError;

    private EsmModelResourceSupport esmModelResourceSupport;

    public EsmUtils(final ResourceSet resourceSet) {
        this(resourceSet, false);
    }

    public EsmUtils(final ResourceSet resourceSet, final boolean failOnError) {
        this.failOnError = failOnError;

        this.esmModelResourceSupport = EsmModelResourceSupport.esmModelResourceSupportBuilder()
        		.resourceSet(resourceSet)
        		.build();

        processAllEntities();
        processAllMixins();
    }

    public void setFailOnError(final boolean failOnError) {
        this.failOnError = failOnError;
    }

    public void processAllEntities() {
        entities.clear();
        entities.putAll(esmModelResourceSupport.getStreamOf(EntityType.class)
                .collect(Collectors.toMap(entityType -> entityType, entityType -> new Entity(entityType))));

        esmModelResourceSupport.getStreamOf(EntityType.class).forEach(entityType -> entityType.getSuperEntityTypes()
                .forEach(superType -> addToEntity(entityType, superType)));
    }

    public void processAllMixins() {
        mixins.clear();
        mixins.putAll(esmModelResourceSupport.getStreamOf(TransferObjectType.class)
                .collect(Collectors.toMap(transferObjectType -> transferObjectType, transferObjectType -> new Mixin(transferObjectType))));

        esmModelResourceSupport.getStreamOf(TransferObjectType.class).forEach(transferObjectType -> transferObjectType.getMixins()
                .forEach(includedTransferObjectType -> addToMixin(transferObjectType, includedTransferObjectType)));
    }

    public void addToEntity(final EntityType entityType, final EntityType addedSuperType) {
        if (!entityType.getSuperEntityTypes().contains(addedSuperType)) {
            entityType.getSuperEntityTypes().add(addedSuperType);
        }

        final Entity entity = entities.get(entityType);
        final Entity addedEntity = entities.get(addedSuperType);

        if (entity.getSuperTypes().contains(addedSuperType)) {
            log.debug("Entity type {} is super type of {}", addedSuperType.getName(), entityType.getName());
        } else {
            log.debug("Adding super type {} to entity type {}", addedSuperType.getName(), entityType.getName());

            final List<EntityType> newSuperTypes = new UniqueEList<>(addedEntity.getSuperTypes());
            newSuperTypes.add(addedSuperType);
            final List<EntityType> newDependencies = new UniqueEList<>(entity.getDependencies());
            newDependencies.add(entityType);

            if (newSuperTypes.parallelStream().anyMatch(i -> newDependencies.contains(i))) {
                if (failOnError) {
                    throw new IllegalStateException("Circular depencency of mixins is not supported");
                } else {
                    log.error("Circular depencency found in entity type: {} (with super type {})", entityType.getName(), addedSuperType.getName());
                }
            }

            entity.getSuperTypes().addAll(newSuperTypes);
            entity.getDependencies().parallelStream().forEach(d -> entities.get(d).getSuperTypes().addAll(newSuperTypes));

            addedEntity.getDependencies().addAll(newDependencies);
            addedEntity.getSuperTypes().parallelStream().forEach(s -> entities.get(s).getDependencies().addAll(newDependencies));

            refresh(entity.getEntityType());
            entity.getDependencies().parallelStream().forEach(t -> refresh(t));
        }
    }

    public void removeFromEntity(final EntityType entityType, final EntityType removedSuperType) {
        final Entity entity = entities.get(entityType);
        final Entity removedEntity = entities.get(removedSuperType);

        if (entity.getSuperTypes().contains(removedSuperType)) {
            log.debug("Removing super entity type {} from entity type {}", removedSuperType.getName(), entityType.getName());

            final List<EntityType> superTypes = new UniqueEList<>(entity.getSuperTypes());
            final List<EntityType> dependencies = new UniqueEList<>(removedEntity.getDependencies());

            final Map<EntityType, List<EntityType>> reAddSuperTypes = dependencies.stream().collect(Collectors.toMap(d -> d, d -> new UniqueEList<>()));

            entity.getSuperTypes().removeAll(superTypes);
            reAddSuperTypes.get(entityType).addAll(entityType.getSuperEntityTypes().stream()
                    .filter(s -> superTypes.contains(s) && !EcoreUtil.equals(s, removedSuperType))
                    .collect(Collectors.toList()));
            entity.getDependencies().stream().forEach(d -> {
                reAddSuperTypes.get(d).addAll(d.getSuperEntityTypes().stream()
                        .filter(i -> superTypes.contains(i))
                        .collect(Collectors.toList()));
                entities.get(d).getSuperTypes().removeAll(superTypes);
            });

            removedEntity.getDependencies().removeAll(dependencies);
            removedEntity.getSuperTypes().parallelStream().forEach(s -> entities.get(s).getDependencies().removeAll(dependencies));

            reAddSuperTypes.forEach((transferObjectType, includedTransferObjectTypes) -> includedTransferObjectTypes
                    .forEach(includedTransferObjectType -> addToEntity(transferObjectType, includedTransferObjectType)));

            refresh(entity.getEntityType());
            entity.getDependencies().parallelStream().forEach(t -> refresh(t));
        } else {
            log.debug("Transfer super type {} is already excluded entity type {}", removedSuperType.getName(), entityType.getName());
        }

        if (entityType.getSuperEntityTypes().contains(removedSuperType)) {
            entityType.getSuperEntityTypes().remove(removedSuperType);
        }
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

            refresh(mixin.getTransferObjectType());
            mixin.getDependencies().parallelStream().forEach(t -> refresh(t));
        } else {
            log.debug("Transfer object type {} is already excluded from {}", removedTransferObjectType.getName(), mixinTransferObjectType.getName());
        }

        if (mixinTransferObjectType.getMixins().contains(removedTransferObjectType)) {
            mixinTransferObjectType.getMixins().remove(removedTransferObjectType);
        }
    }

    public Entity getEntity(final EntityType entityType) {
        return entities.get(entityType);
    }

    public Mixin getMixin(final TransferObjectType transferObjectType) {
        return mixins.get(transferObjectType);
    }

    private void refresh(final EntityType entityType) {
        final Entity entity = entities.get(entityType);

        final Map<String, AttributeFeature> attributes = new ConcurrentHashMap<>();
        final Map<String, RelationFeature> relations = new ConcurrentHashMap<>();

        entity.getSuperTypes().parallelStream().forEach(s -> {
            attributes.putAll(s.getAttributes().stream().collect(Collectors.toMap(a -> a.getName(), a -> a)));
            relations.putAll(s.getRelations().stream().collect(Collectors.toMap(r -> r.getName(), r -> r)));
        });

        entity.getAllAttributes().entrySet().parallelStream()
                .filter(e -> !attributes.containsKey(e.getKey()))
                .forEach(e -> {
                    log.debug("Removing attribute from entity type: {}: {}", entity, e.getKey());
                    entity.getAllAttributes().remove(e.getKey());
                });
        entity.getAllRelations().entrySet().parallelStream()
                .filter(e -> !relations.containsKey(e.getKey()))
                .forEach(e -> {
                    log.debug("Removing relation from entity type: {}: {}", entity, e.getKey());
                    entity.getAllRelations().remove(e.getKey());
                });

        attributes.entrySet().parallelStream()
                .filter(e -> !entity.getAllAttributes().containsKey(e.getKey()))
                .forEach(e -> {
                    log.debug("Adding attribute to entity type: {}: {}", entity, e.getKey());
                    entity.getAllAttributes().putIfAbsent(e.getKey(), e.getValue());
                });
        relations.entrySet().parallelStream()
                .filter(e -> !entity.getAllRelations().containsKey(e.getKey()))
                .forEach(e -> {
                    log.debug("Adding relation to entity type: {}: {}", entity, e.getKey());
                    entity.getAllRelations().putIfAbsent(e.getKey(), e.getValue());
                });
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
    
    //Regex Check
    public static Boolean isRegex(String regex) throws PatternSyntaxException {
        Boolean isValid = true;
        try {
            Pattern.compile(regex);
        } catch (PatternSyntaxException e) {
            isValid = false;
        }
        return isValid;
    }

}
