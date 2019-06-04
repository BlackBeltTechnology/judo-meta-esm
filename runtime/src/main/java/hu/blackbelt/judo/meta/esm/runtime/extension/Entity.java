package hu.blackbelt.judo.meta.esm.runtime.extension;

import hu.blackbelt.judo.meta.esm.data.*;
import org.eclipse.emf.common.util.UniqueEList;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Entities are persistable objects.
 */
@lombok.RequiredArgsConstructor
@lombok.Getter
public class Entity {

    /**
     * Entity type.
     */
    @lombok.NonNull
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

    @Override
    public String toString() {
        return entityType.getName() +
                " extends [" + entityType.getSuperEntityTypes().stream().map(m -> m.getName()).collect(Collectors.joining(",")) + "]" +
                " subtype of [" + superTypes.stream().map(i -> i.getName()).collect(Collectors.joining(",")) + "]" +
                " with dependencies [" + dependencies.stream().map(d -> d.getName()).collect(Collectors.joining(",")) + "]";
    }
}
