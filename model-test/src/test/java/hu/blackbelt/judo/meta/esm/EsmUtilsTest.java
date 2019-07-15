package hu.blackbelt.judo.meta.esm;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.loadArgumentsBuilder;

public class EsmUtilsTest {

    private static final Logger log = LoggerFactory.getLogger(EsmUtilsTest.class);
    private EsmModel esmModel;
    private EsmUtils esmUtils;

    @BeforeEach
    public void setUp() throws IOException {

        ResourceSet esmResourceSet = EsmModelResourceSupport.createEsmResourceSet();

        esmModel = EsmModel.loadEsmModel(loadArgumentsBuilder()
                .resourceSet(Optional.of(esmResourceSet))
                .uri(URI.createFileURI(new File("src/test/model/northwind-demo-esm.model").getAbsolutePath()))
                .name("test")
                .build());

        try {
            esmUtils = new EsmUtils(esmModel.getResourceSet(), true);
        } catch (RuntimeException ex) {
            log.error("Unable to prepare tests", ex);
            throw ex;
        }
    }

    @AfterEach
    public void tearDown() {
        esmUtils = null;
        esmModel = null;
    }

    @Test
    public void testGetExtensionResourceSet() {
    }

}
