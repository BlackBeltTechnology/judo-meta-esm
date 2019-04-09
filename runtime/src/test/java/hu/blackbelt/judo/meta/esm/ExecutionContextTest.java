package hu.blackbelt.judo.meta.esm;

import com.google.common.collect.ImmutableList;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.*;
import org.junit.jupiter.api.Test;

import java.io.File;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModelLoader.createEsmResourceSet;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.*;

class ExecutionContextTest {

    @Test
    void testReflectiveCreated() throws Exception {


        String createdSourceModelName = "urn:esm.judo-meta-esm";

        ResourceSet executionResourceSet = createEsmResourceSet();
        Resource esmResource = executionResourceSet.createResource(
                URI.createURI(createdSourceModelName));

        Log log = new Slf4jLog();


        esmResource.getContents().add(newModelBuilder()
                .withName("Model")
                .withPackages(ImmutableList.of(
                        newPackageBuilder().withName("Package1").build(),
                        newPackageBuilder().withName("Package2").build()))
                .build());

        /*

        // Executrion context
        ExecutionContext executionContext = executionContextBuilder()
                .log(log)
                .resourceSet(executionResourceSet)
                .metaModels(ImmutableList.of())
                .modelContexts(ImmutableList.of(
                        wrappedEmfModelContextBuilder()
                                .log(log)
                                .name("JUDOPSM")
                                .resourceSet(esmResource)
                                .build()))
                .sourceDirectory(scriptDir())
                .build();

        // run the model / metadata loading
        executionContext.load();

        // Transformation script
        executionContext.executeProgram(
                evlExecutionContextBuilder()
                        .source("validations/judopsm.evl")
                        .build());



        executionContext.commit();
        executionContext.close();
        */

    }

    public File scriptDir(){
        String relPath = getClass().getProtectionDomain().getCodeSource().getLocation().getFile();
        File targetDir = new File(relPath+"../../src/main");
        if(!targetDir.exists()) {
            targetDir.mkdir();
        }
        return targetDir;
    }

}
