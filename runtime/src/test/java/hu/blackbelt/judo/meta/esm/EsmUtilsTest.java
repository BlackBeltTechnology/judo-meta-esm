package hu.blackbelt.judo.meta.esm;

import hu.blackbelt.judo.meta.esm.runtime.*;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

import static hu.blackbelt.judo.meta.esm.runtime.EsmExtensionModelLoader.saveEsmExtensionModel;

@Slf4j
public class EsmUtilsTest {

    private EsmModel esmModel;
    private EsmUtils esmUtils;
    private ResourceSet extensionResourceSet;

    public static final String ESM_EXTENSION_MODEL = "esm-extension.model";
    private URI targetUri = URI.createURI(new File(targetDir(), ESM_EXTENSION_MODEL).getAbsolutePath());

    @BeforeEach
    public void setUp() throws IOException {

        esmModel = EsmModelLoader.loadEsmModel(
                URI.createURI(new File(srcDir(), "test/models/northwind-demo-esm.model").getAbsolutePath()),
                "test",
                "1.0.0");
        try {
            esmUtils = new EsmUtils(esmModel.getResourceSet(), targetUri, Optional.of("ESM"));
            extensionResourceSet = esmUtils.getExtensionResourceSet();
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
    public void testGetExtensionResourceSet() throws IOException {
        Assertions.assertNotNull(extensionResourceSet);

        final EsmExtensionModel esmExtensionModel = EsmExtensionModel.buildEsmExtensionModel()
                .name(esmModel.getVersion())
                .resourceSet(extensionResourceSet)
                .uri(targetUri)
                .version(esmModel.getVersion())
                .build();

        saveEsmExtensionModel(esmExtensionModel);
    }

    private File srcDir() {
        String relPath = getClass().getProtectionDomain().getCodeSource().getLocation().getFile();
        File targetDir = new File(relPath + "../../src");
        if (!targetDir.exists()) {
            targetDir.mkdir();
        }
        return targetDir;
    }

    public File targetDir() {
        String relPath = getClass().getProtectionDomain().getCodeSource().getLocation().getFile();
        File targetDir = new File(relPath);
        if (!targetDir.exists()) {
            targetDir.mkdir();
        }
        return targetDir;
    }
}
