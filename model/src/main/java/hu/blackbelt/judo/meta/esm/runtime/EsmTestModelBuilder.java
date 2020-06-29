package hu.blackbelt.judo.meta.esm.runtime;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.ModelBuilder;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.util.builder.*;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.util.builder.BooleanTypeBuilder;
import hu.blackbelt.judo.meta.esm.type.util.builder.NumericTypeBuilder;
import hu.blackbelt.judo.meta.esm.type.util.builder.StringTypeBuilder;

import java.util.*;

// TODO add accespoint
// TODO add relations
// TODO add operations
public class EsmTestModelBuilder {

    private final String modelName;

    private final Set<EsmTestBuilder> esmTestBuilders = new LinkedHashSet<>();

    private static final Map<String, Primitive> dataTypes = new HashMap<>();

    private final Map<String, EntityType> entities = new HashMap<>();
    private final Map<String, TransferObjectType> transferObjects = new HashMap<>();

    public EsmTestModelBuilder(String modelName) {
        this.modelName = modelName;
        prepareDataTypes();
    }

    private void prepareDataTypes() {
        final StringType stringType = StringTypeBuilder.create().withMaxLength(255).withName("String").build();
        dataTypes.put("String", stringType);

        final NumericType integerType = NumericTypeBuilder.create().withName("Integer").withPrecision(10).withScale(0).build();
        dataTypes.put("Integer", integerType);

        final NumericType doubleType = NumericTypeBuilder.create().withName("Double").withPrecision(10).withScale(5).build();
        dataTypes.put("Double", doubleType);

        final BooleanType booleanType = BooleanTypeBuilder.create().withName("Boolean").build();
        dataTypes.put("Boolean", booleanType);
    }

    public EsmTestEntityBuilder addEntity(String name) {
        EsmTestEntityBuilder builder = new EsmTestEntityBuilder(name);
        esmTestBuilders.add(builder);
        return builder;
    }

    public Optional<EsmTestEntityBuilder> getEntity(String name) {
        return esmTestBuilders.stream()
                .filter(e -> e instanceof EsmTestEntityBuilder && ((EsmTestEntityBuilder) e).name.equals(name))
                .findFirst()
                .map(e -> (EsmTestEntityBuilder) e);
    }

    public EsmTestMappedTransferObjectBuilder addMappedTransferObject(String name, String entityName) {
        EsmTestMappedTransferObjectBuilder builder = new EsmTestMappedTransferObjectBuilder(name, entityName);
        esmTestBuilders.add(builder);
        return builder;
    }

    public Optional<EsmTestMappedTransferObjectBuilder> getMappedTransferObject(String name) {
        return esmTestBuilders.stream()
                .filter(e -> e instanceof EsmTestMappedTransferObjectBuilder && ((EsmTestMappedTransferObjectBuilder) e).name.equals(name))
                .findFirst()
                .map(e -> (EsmTestMappedTransferObjectBuilder) e);
    }

    public EsmTestUnmappedTransferObjectBuilder addUnmappedTransferObject(String name) {
        EsmTestUnmappedTransferObjectBuilder builder = new EsmTestUnmappedTransferObjectBuilder(name);
        esmTestBuilders.add(builder);
        return builder;
    }

    public Optional<EsmTestUnmappedTransferObjectBuilder> getUnmappedTransferObject(String name) {
        return esmTestBuilders.stream()
                .filter(e -> e instanceof EsmTestUnmappedTransferObjectBuilder && ((EsmTestUnmappedTransferObjectBuilder) e).name.equals(name))
                .findFirst()
                .map(e -> (EsmTestUnmappedTransferObjectBuilder) e);
    }

    private static class PropertyDefinition {
        private final String type;
        private final String expression;

        private PropertyDefinition(String type, String expression) {
            this.type = type;
            this.expression = expression;
        }
    }

    public interface EsmTestBuilder {
    }

    public class EsmTestEntityBuilder implements EsmTestBuilder {
        private final String name;
        private final Map<String, String> attributes = new HashMap<>();
        private final Map<String, PropertyDefinition> properties = new HashMap<>();

        private EsmTestEntityBuilder(String name) {
            this.name = name;
        }

        public EsmTestEntityBuilder withAttribute(String name, String type) {
            attributes.put(name, type);
            return this;
        }

        public EsmTestEntityBuilder withProperty(String name, String type, String expression) {
            properties.put(name, new PropertyDefinition(type, expression));
            return this;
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

            attributes.forEach((key, value) -> {
                builder.withAttributes(DataMemberBuilder.create()
                        .withName(key)
                        .withDataType(dataTypes.get(value))
                        .build());
            });

            properties.forEach((key, value) -> {
                builder.withAttributes(DataMemberBuilder.create()
                        .withName(key)
                        .withDataType(dataTypes.get(value.type))
                        .withGetterExpression(value.expression)
                        .build());
            });

            return builder.build();
        }
    }

    public class EsmTestMappedTransferObjectBuilder implements EsmTestBuilder {
        private final String name;
        private final String entityName;

        private final Map<String, String> attributes = new HashMap<>();
        private final Map<String, PropertyDefinition> properties = new HashMap<>();

        private EsmTestMappedTransferObjectBuilder(String name, String entityName) {
            this.name = name;
            this.entityName = entityName;
        }

        public EsmTestMappedTransferObjectBuilder withAttribute(String name, String type) {
            attributes.put(name, type);
            return this;
        }

        public EsmTestMappedTransferObjectBuilder withProperty(String name, String type, String expression) {
            properties.put(name, new PropertyDefinition(type, expression));
            return this;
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

            attributes.forEach((key, value) -> {
                builder.withAttributes(DataMemberBuilder.create()
                        .withName(key)
                        .withDataType(dataTypes.get(value))
                        .build());
            });

            properties.forEach((key, value) -> {
                builder.withAttributes(DataMemberBuilder.create()
                        .withName(key)
                        .withDataType(dataTypes.get(value.type))
                        .withGetterExpression(value.expression)
                        .build());
            });

            return builder.build();
        }

    }

    public class EsmTestUnmappedTransferObjectBuilder implements EsmTestBuilder {
        private final String name;

        private final Map<String, String> attributes = new HashMap<>();
        private final Map<String, PropertyDefinition> properties = new HashMap<>();

        private EsmTestUnmappedTransferObjectBuilder(String name) {
            this.name = name;
        }

        public EsmTestUnmappedTransferObjectBuilder withAttribute(String name, String type) {
            attributes.put(name, type);
            return this;
        }

        public EsmTestUnmappedTransferObjectBuilder withProperty(String name, String type, String expression) {
            properties.put(name, new PropertyDefinition(type, expression));
            return this;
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

            attributes.forEach((key, value) -> {
                builder.withAttributes(DataMemberBuilder.create()
                        .withName(key)
                        .withDataType(dataTypes.get(value))
                        .build());
            });

            properties.forEach((key, value) -> {
                builder.withAttributes(DataMemberBuilder.create()
                        .withName(key)
                        .withDataType(dataTypes.get(value.type))
                        .withGetterExpression(value.expression)
                        .build());
            });

            return builder.build();
        }

    }

    public Model build() {
        ModelBuilder modelBuilder = ModelBuilder.create().withName(modelName);

        dataTypes.forEach((key, value) -> {
            modelBuilder.withElements(value);
        });

        for (EsmTestBuilder testBuilder : esmTestBuilders) {
            if (testBuilder instanceof EsmTestEntityBuilder) {
                final EntityType entityType = ((EsmTestEntityBuilder) testBuilder).emptyBuild();
                modelBuilder.withElements(entityType);
            }
            if (testBuilder instanceof EsmTestMappedTransferObjectBuilder) {
                final TransferObjectType transferObjectType = ((EsmTestMappedTransferObjectBuilder) testBuilder).emptyBuild();
                modelBuilder.withElements(transferObjectType);
            }
            if (testBuilder instanceof EsmTestUnmappedTransferObjectBuilder) {
                final TransferObjectType transferObjectType = ((EsmTestUnmappedTransferObjectBuilder) testBuilder).emptyBuild();
                modelBuilder.withElements(transferObjectType);
            }
        }

        for (EsmTestBuilder testBuilder : esmTestBuilders) {
            if (testBuilder instanceof EsmTestEntityBuilder) {
                ((EsmTestEntityBuilder) testBuilder).build();
            }
            if (testBuilder instanceof EsmTestMappedTransferObjectBuilder) {
                ((EsmTestMappedTransferObjectBuilder) testBuilder).build();
            }
            if (testBuilder instanceof EsmTestUnmappedTransferObjectBuilder) {
                ((EsmTestUnmappedTransferObjectBuilder) testBuilder).build();
            }
        }

        return modelBuilder.build();
    }

}
