package hu.blackbelt.judo.meta.esm.runtime;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.Optional;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.loadArgumentsBuilder;

public class EsmModelLoaderTest {

    static Logger log = LoggerFactory.getLogger(EsmModelLoaderTest.class);
	
    @Test
    @DisplayName("Load Esm Model")
    void loadEsmModel() throws IOException {
        ResourceSet esmResourceSet = EsmModelResourceSupport.createEsmResourceSet();

        EsmModel esmModel = EsmModel.loadEsmModel(loadArgumentsBuilder()
                .resourceSet(Optional.of(esmResourceSet))
                .uri(URI.createFileURI(new File("src/test/model/test.esm").getAbsolutePath()))
                .name("test")
                .build());

        for (Iterator<EObject> i = esmModel.getResourceSet().getResource(esmModel.getUri(), false).getAllContents(); i.hasNext(); ) {
            log.info(i.next().toString());
        }
    }
}