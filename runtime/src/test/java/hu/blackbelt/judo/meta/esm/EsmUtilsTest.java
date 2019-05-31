package hu.blackbelt.judo.meta.esm;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmModelLoader;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;

@Slf4j
public class EsmUtilsTest {

    private EsmUtils esmUtils;

    @BeforeEach
    public void setUp() throws IOException {
        final EsmModel esmModel = EsmModelLoader.loadEsmModel(
                URI.createURI(new File(srcDir(), "test/models/northwind-demo-esm.model").getAbsolutePath()),
                "test",
                "1.0.0");

        esmUtils = new EsmUtils(esmModel.getResourceSet());
    }

    @AfterEach
    public void tearDown() {
        esmUtils = null;
    }

    @Test
    public void testCreateEsmExtensionModel() {
        esmUtils.createEsmExtensionModel("test");
    }

    private File srcDir(){
        String relPath = getClass().getProtectionDomain().getCodeSource().getLocation().getFile();
        File targetDir = new File(relPath+"../../src");
        if(!targetDir.exists()) {
            targetDir.mkdir();
        }
        return targetDir;
    }
}
