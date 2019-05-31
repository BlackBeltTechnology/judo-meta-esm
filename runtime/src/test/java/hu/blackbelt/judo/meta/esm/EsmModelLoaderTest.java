package hu.blackbelt.judo.meta.esm;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmModelLoader;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.Iterator;

@Slf4j
class EsmModelLoaderTest {

    @Test
    void loadEsmModel() throws IOException {
        EsmModel esmModel = EsmModelLoader.loadEsmModel(
                URI.createURI(new File(srcDir(), "test/models/northwind-esm.model").getAbsolutePath()),
                "test",
                "1.0.0");

        for (Iterator<EObject> i = esmModel.getResourceSet().getResource(esmModel.getUri(), false).getAllContents(); i.hasNext(); ) {
            log.trace(i.next().toString());
        }
    }

    public File srcDir(){
        String relPath = getClass().getProtectionDomain().getCodeSource().getLocation().getFile();
        File targetDir = new File(relPath+"../../src");
        if(!targetDir.exists()) {
            targetDir.mkdir();
        }
        return targetDir;
    }


}
