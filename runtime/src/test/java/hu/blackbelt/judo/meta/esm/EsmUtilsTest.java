package hu.blackbelt.judo.meta.esm;

import com.google.common.collect.ImmutableMap;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmModelLoader;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

@Slf4j
public class EsmUtilsTest {

    private EsmModel esmModel;
    private EsmUtils esmUtils;
    private ResourceSet extensionResourceSet;

    public static final String ESM_EXTENSION_MODEL = "esm-extension.model";

    @BeforeEach
    public void setUp() throws IOException {
        esmModel = EsmModelLoader.loadEsmModel(
                URI.createURI(new File(srcDir(), "test/models/northwind-demo-esm.model").getAbsolutePath()),
                "test",
                "1.0.0");

        esmUtils = new EsmUtils(esmModel.getResourceSet(), "test");
        extensionResourceSet = esmUtils.getExtensionResourceSet();
    }

    @AfterEach
    public void tearDown() {
        esmUtils = null;
        esmModel = null;
    }

    @Test
    public void testGetExtensionResourceSet() throws IOException {
        Assertions.assertNotNull(extensionResourceSet);

        Resource traceResoureSaved = new XMIResourceImpl();
        traceResoureSaved.getContents().addAll(extensionResourceSet.getResources().get(0).getContents());
        traceResoureSaved.save(new FileOutputStream(new File(targetDir().getAbsolutePath(), ESM_EXTENSION_MODEL)), ImmutableMap.of());
    }

    private File srcDir() {
        String relPath = getClass().getProtectionDomain().getCodeSource().getLocation().getFile();
        File targetDir = new File(relPath + "../../src");
        if (!targetDir.exists()) {
            targetDir.mkdir();
        }
        return targetDir;
    }

    public File targetDir(){
        String relPath = getClass().getProtectionDomain().getCodeSource().getLocation().getFile();
        File targetDir = new File(relPath);
        if(!targetDir.exists()) {
            targetDir.mkdir();
        }
        return targetDir;
    }
}
