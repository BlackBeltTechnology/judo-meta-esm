package hu.blackbelt.judo.meta.esm.runtime.extension;

import hu.blackbelt.judo.meta.esm.data.AttributeFeature;
import hu.blackbelt.judo.meta.esm.data.EntityType;
import hu.blackbelt.judo.meta.esm.data.RelationFeature;
import org.eclipse.emf.common.util.UniqueEList;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Entities are persistable objects.
 */
public class Entity {

    /**
     * Entity type.
     */
    private final EntityType entityType;

    /**
     * Included transfer object types.
     */
    private final List<EntityType> superTypes = new UniqueEList<>();

    /**
     * Transfer object types that are including {@link #entityType}.
     */
    private final List<EntityType> dependencies = new UniqueEList<>();

    private final Map<String, AttributeFeature> allAttributes = new ConcurrentHashMap<>();

    private final Map<String, RelationFeature> allRelations = new ConcurrentHashMap<>();

    public Entity(EntityType entityType) {
        this.entityType = entityType;
    }

    @Override
    public String toString() {
        return entityType.getName() +
                " extends [" + entityType.getSuperEntityTypes().stream().map(m -> m.getName()).collect(Collectors.joining(",")) + "]" +
                " subtype of [" + superTypes.stream().map(i -> i.getName()).collect(Collectors.joining(",")) + "]" +
                " with dependencies [" + dependencies.stream().map(d -> d.getName()).collect(Collectors.joining(",")) + "]";
    }

    public EntityType getEntityType() {
        return this.entityType;
    }

    public List<EntityType> getSuperTypes() {
        return this.superTypes;
    }

    public List<EntityType> getDependencies() {
        return this.dependencies;
    }

    public Map<String, AttributeFeature> getAllAttributes() {
        return this.allAttributes;
    }

    public Map<String, RelationFeature> getAllRelations() {
        return this.allRelations;
    }
}
