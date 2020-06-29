package hu.blackbelt.judo.meta.esm;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmTestModelBuilder;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static org.junit.jupiter.api.Assertions.*;

@Slf4j
public class TestEsmTestModelBuidler {

    private static final String TARGET_TEST_CLASSES = "target/test-classes";

    private static final String STRING = "String";
    private static final String INTEGER = "Integer";
    private static final String DOUBLE = "Double";
    private static final String BOOLEAN = "Boolean";

    private EsmModel esmModel;
    private EsmUtils esmUtils;

    private void saveModel() {
        try {
            esmModel.saveEsmModel(esmSaveArgumentsBuilder()
                    .file(new File(TARGET_TEST_CLASSES, esmModel.getName() + "-esm.model"))
                    .build());
        } catch (IOException e) {
            log.warn("Unable to save model");
        } catch (EsmModel.EsmValidationException e) {
            fail("Esm model not valid", e);
        }

        esmUtils = new EsmUtils(esmModel);
    }

    @Test
    public void testWithEmptyElements() {

        final String ESM_MODEL_NAME = "testWithEmptyElements";
        final String MODEL_NAME = "TestModel";
        final String ENTITY_NAME = "TestEntity";
        final String ENTITY_NAME1 = "TestEntity1";
        final String MAPPED_TO_NAME = "TestMappedTO";
        final String UNMAPPED_TO_NAME = "TestUnmappedTO";

        EsmTestModelBuilder esmTestModelBuilder = new EsmTestModelBuilder(MODEL_NAME);
        esmTestModelBuilder.addEntity(ENTITY_NAME);
        esmTestModelBuilder.addEntity(ENTITY_NAME1);
        esmTestModelBuilder.addMappedTransferObject(MAPPED_TO_NAME, ENTITY_NAME1);
        esmTestModelBuilder.addUnmappedTransferObject(UNMAPPED_TO_NAME);

        esmModel = EsmModel.buildEsmModel()
                .name(ESM_MODEL_NAME)
                .build();
        esmModel.addContent(esmTestModelBuilder.build());

        saveModel();

        assertTrue(esmUtils.getModel(MODEL_NAME).isPresent());
        assertTrue(esmUtils.getEntityType(MODEL_NAME, ENTITY_NAME).isPresent());
        assertTrue(esmUtils.getEntityType(MODEL_NAME, ENTITY_NAME1).isPresent());
        assertTrue(esmUtils.getTransferObjectType(MODEL_NAME, MAPPED_TO_NAME).isPresent());
        assertTrue(esmUtils.getTransferObjectType(MODEL_NAME, MAPPED_TO_NAME).get().isMapped());
        assertEquals(ENTITY_NAME1,
                esmUtils.getTransferObjectType(MODEL_NAME, MAPPED_TO_NAME).get().getMapping().getTarget()
                        .getName()
        );
        assertTrue(esmUtils.getTransferObjectType(MODEL_NAME, UNMAPPED_TO_NAME).isPresent());

    }

    private static Stream<String> testAttributesParameters() {
        return Stream.of(STRING, INTEGER, DOUBLE, BOOLEAN);
    }

    @ParameterizedTest
    @MethodSource("testAttributesParameters")
    public void testAttributes(final String attributeType) {

        final String ESM_MODEL_NAME = "testAttributes-" + attributeType;
        final String MODEL_NAME = "TestModel";
        final String ENTITY_NAME = "TestEntity";
        final String ENTITY_NAME1 = "TestEntity1";
        final String MAPPED_TO_NAME = "TestMappedTO";
        final String UNMAPPED_TO_NAME = "TestUnmappedTO";
        final String ATTRIBUTE_NAME = attributeType + "Attribute";

        EsmTestModelBuilder esmTestModelBuilder = new EsmTestModelBuilder(MODEL_NAME);
        esmTestModelBuilder.addEntity(ENTITY_NAME)
                .withAttribute(ATTRIBUTE_NAME, attributeType);

        esmTestModelBuilder.addEntity(ENTITY_NAME1)
                .withAttribute(ATTRIBUTE_NAME, attributeType);
        esmTestModelBuilder.addMappedTransferObject(MAPPED_TO_NAME, ENTITY_NAME1)
                .withAttribute(ATTRIBUTE_NAME, attributeType);

        esmTestModelBuilder.addUnmappedTransferObject(UNMAPPED_TO_NAME)
                .withAttribute(ATTRIBUTE_NAME, attributeType);

        esmModel = EsmModel.buildEsmModel()
                .name(ESM_MODEL_NAME)
                .build();
        esmModel.addContent(esmTestModelBuilder.build());

        saveModel();

        assertTrue(esmUtils.getAttribute(MODEL_NAME, ENTITY_NAME, ATTRIBUTE_NAME).isPresent());
        assertTrue(esmUtils.getAttribute(MODEL_NAME, ENTITY_NAME1, ATTRIBUTE_NAME).isPresent());
        assertTrue(esmUtils.getAttribute(MODEL_NAME, MAPPED_TO_NAME, ATTRIBUTE_NAME).isPresent());
        assertTrue(esmUtils.getAttribute(MODEL_NAME, UNMAPPED_TO_NAME, ATTRIBUTE_NAME).isPresent());

    }

    private static Stream<Map.Entry<String, String>> testPropertiesParameter() {
        Map<String, String> properties = new HashMap<>();
        properties.put(STRING, "'apple'");
        properties.put(INTEGER, "3");
        properties.put(DOUBLE, "3.14");
        properties.put(BOOLEAN, "true");
        return properties.entrySet().stream();
    }

    @ParameterizedTest
    @MethodSource("testPropertiesParameter")
    public void testProperties(final Map.Entry<String, String> property) {

        final String ESM_MODEL_NAME = "testProperties-" + property.getKey();
        final String MODEL_NAME = "TestModel";
        final String ENTITY_NAME = "TestEntity";
        final String ENTITY_NAME1 = "TestEntity1";
        final String MAPPED_TO_NAME = "TestMappedTO";
        final String UNMAPPED_TO_NAME = "TestUnmappedTO";
        final String PROPERTY_NAME = property.getKey() + "Property";

        EsmTestModelBuilder esmTestModelBuilder = new EsmTestModelBuilder(MODEL_NAME);

        esmTestModelBuilder.addEntity(ENTITY_NAME)
                .withProperty(PROPERTY_NAME, property.getKey(), property.getValue());

        esmTestModelBuilder.addEntity(ENTITY_NAME1)
                .withProperty(PROPERTY_NAME, property.getKey(), property.getValue());
        esmTestModelBuilder.addMappedTransferObject(MAPPED_TO_NAME, ENTITY_NAME1)
                .withProperty(PROPERTY_NAME, property.getKey(), property.getValue());

        esmTestModelBuilder.addUnmappedTransferObject(UNMAPPED_TO_NAME)
                .withProperty(PROPERTY_NAME, property.getKey(), property.getValue());

        esmModel = EsmModel.buildEsmModel()
                .name(ESM_MODEL_NAME)
                .build();
        esmModel.addContent(esmTestModelBuilder.build());

        saveModel();

        assertTrue(esmUtils.getAttribute(MODEL_NAME, ENTITY_NAME, PROPERTY_NAME).isPresent());
        assertEquals(property.getValue(),
                esmUtils.getAttribute(MODEL_NAME, ENTITY_NAME, PROPERTY_NAME).get().getGetterExpression());

        assertTrue(esmUtils.getAttribute(MODEL_NAME, ENTITY_NAME1, PROPERTY_NAME).isPresent());
        assertEquals(property.getValue(),
                esmUtils.getAttribute(MODEL_NAME, ENTITY_NAME1, PROPERTY_NAME).get().getGetterExpression());

        assertTrue(esmUtils.getAttribute(MODEL_NAME, MAPPED_TO_NAME, PROPERTY_NAME).isPresent());
        assertEquals(property.getValue(),
                esmUtils.getAttribute(MODEL_NAME, MAPPED_TO_NAME, PROPERTY_NAME).get().getGetterExpression());

        assertTrue(esmUtils.getAttribute(MODEL_NAME, UNMAPPED_TO_NAME, PROPERTY_NAME).isPresent());
        assertEquals(property.getValue(),
                esmUtils.getAttribute(MODEL_NAME, UNMAPPED_TO_NAME, PROPERTY_NAME).get().getGetterExpression());
    }

}
