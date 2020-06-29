package hu.blackbelt.judo.meta.esm.runtime;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static org.junit.jupiter.api.Assertions.*;

public class TestEsmTestModelBuidler {

    private static final String TARGET_TEST_CLASSES = "target/test-classes";
    private EsmModel esmModel;
    private EsmUtils esmUtils;

    @Test
    public void testWithEmptyElements() {

        final String ESM_MODEL_NAME = "TestEsmModel";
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

    private void saveModel() {
        try {
            esmModel.saveEsmModel(esmSaveArgumentsBuilder()
                    .file(new File(TARGET_TEST_CLASSES, esmModel.getName() + "-esm.model"))
                    .build());
        } catch(IOException e) {
            fail("Unable to save model");
        } catch(EsmModel.EsmValidationException e) {
            fail("Esm model not valid");
        }

        esmUtils = new EsmUtils(esmModel);
    }

}
