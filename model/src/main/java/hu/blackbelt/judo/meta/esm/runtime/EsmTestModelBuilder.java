package hu.blackbelt.judo.meta.esm.runtime;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.ModelBuilder;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.util.builder.EntityTypeBuilder;
import hu.blackbelt.judo.meta.esm.structure.util.builder.MappingBuilder;
import hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders;
import hu.blackbelt.judo.meta.esm.structure.util.builder.TransferObjectTypeBuilder;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class EsmTestModelBuilder {

    private final String modelName;

    private final Set<EsmTestBuilder> esmTestBuilders = new LinkedHashSet<>();

    private final Map<String, EntityType> entities = new HashMap<>();
    private final Map<String, TransferObjectType> transferObjects = new HashMap<>();

    public EsmTestModelBuilder(String modelName) {
        this.modelName = modelName;
        // TODO build types
    }

    public EsmTestEntityBuilder addEntity(String name) {
        EsmTestEntityBuilder builder = new EsmTestEntityBuilder(name);
        esmTestBuilders.add(builder);
        return builder;
    }

    public EsmTestMappedTransferObjectBuilder addMappedTransferObject(String name, String entityName) {
        EsmTestMappedTransferObjectBuilder builder = new EsmTestMappedTransferObjectBuilder(name, entityName);
        esmTestBuilders.add(builder);
        return builder;
    }

    public EsmTestUnmappedTransferObjectBuilder addUnmappedTransferObject(String name) {
        EsmTestUnmappedTransferObjectBuilder builder = new EsmTestUnmappedTransferObjectBuilder(name);
        esmTestBuilders.add(builder);
        return builder;
    }


    public interface EsmTestBuilder {
    }

    public class EsmTestEntityBuilder implements EsmTestBuilder {
        private final String name;

        private EsmTestEntityBuilder(String name) {
            this.name = name;
        }

        private EntityType emptyBuild() {
            EntityType build = EntityTypeBuilder.create()
                    .withName(name)
                    .build();
            entities.put(name, build);
            return build;
        }

        private EntityType build() {
            final EntityTypeBuilder builder = StructureBuilders.useEntityType(entities.get(name));

            return builder.build();
        }
    }

    public class EsmTestMappedTransferObjectBuilder implements EsmTestBuilder {
        private final String name;
        private final String entityName;

        private EsmTestMappedTransferObjectBuilder(String name, String entityName) {
            this.name = name;
            this.entityName = entityName;
        }

        private TransferObjectType emptyBuild() {
            TransferObjectType build = TransferObjectTypeBuilder.create()
                    .withName(name)
                    .build();
            transferObjects.put(name, build);
            return build;
        }

        private TransferObjectType build() {
            final TransferObjectTypeBuilder builder = TransferObjectTypeBuilder.use(transferObjects.get(name));
            builder.withMapping(MappingBuilder.create().withTarget(entities.get(entityName)).build());

            return builder.build();
        }

    }

    public class EsmTestUnmappedTransferObjectBuilder implements EsmTestBuilder {
        private final String name;

        private EsmTestUnmappedTransferObjectBuilder(String name) {
            this.name = name;
        }

        private TransferObjectType emptyBuild() {
            TransferObjectType build = TransferObjectTypeBuilder.create()
                    .withName(name)
                    .build();
            transferObjects.put(name, build);
            return build;
        }

        private TransferObjectType build() {
            final TransferObjectTypeBuilder builder = TransferObjectTypeBuilder.use(transferObjects.get(name));

            return builder.build();
        }

    }

    public Model build() {
        ModelBuilder modelBuilder = ModelBuilder.create().withName(modelName);

        for(EsmTestBuilder testBuilder : esmTestBuilders) {
            if(testBuilder instanceof EsmTestEntityBuilder) {
                final EntityType entityType = ((EsmTestEntityBuilder) testBuilder).emptyBuild();
                modelBuilder.withElements(entityType);
            }
            if(testBuilder instanceof EsmTestMappedTransferObjectBuilder) {
                final TransferObjectType transferObjectType = ((EsmTestMappedTransferObjectBuilder) testBuilder).emptyBuild();
                modelBuilder.withElements(transferObjectType);
            }
            if(testBuilder instanceof EsmTestUnmappedTransferObjectBuilder) {
                final TransferObjectType transferObjectType = ((EsmTestUnmappedTransferObjectBuilder) testBuilder).emptyBuild();
                modelBuilder.withElements(transferObjectType);
            }
        }

        for(EsmTestBuilder testBuilder : esmTestBuilders) {
            if(testBuilder instanceof EsmTestEntityBuilder) {
                ((EsmTestEntityBuilder) testBuilder).build();
            }
            if(testBuilder instanceof EsmTestMappedTransferObjectBuilder) {
                ((EsmTestMappedTransferObjectBuilder) testBuilder).build();
            }
            if(testBuilder instanceof EsmTestUnmappedTransferObjectBuilder) {
                ((EsmTestUnmappedTransferObjectBuilder) testBuilder).build();
            }
        }

        return modelBuilder.build();
    }

}
