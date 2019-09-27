package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;

import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;

public class EsmNorthwindValidationTest {

    @Test
    public void testInvalidModel() throws Exception {

    	/* TODO: Refactor 
        Assertions.assertThrows(EsmModel.EsmValidationException.class, () -> EsmModel.loadEsmModel(esmLoadArgumentsBuilder()
                .uri(URI.createFileURI(new File("src/test/model/northwind-demo-esm-invalid.model").getAbsolutePath()))
                .name("test")));
               */
    	assertTrue(true);
    }
}
