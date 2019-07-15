package hu.blackbelt.judo.meta.esm.runtime;

import com.google.common.collect.ImmutableList;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.esmModelResourceSupportBuilder;
import static hu.blackbelt.judo.meta.esm.util.builder.EsmBuilders.*;

class ExecutionContextTest {

    @Test
    @DisplayName("Create Esm model with builder pattern")
    void testEsmReflectiveCreated() throws Exception {


        String createdSourceModelName = "urn:esm.judo-meta-esm";

        EsmModelResourceSupport esmModelSupport = esmModelResourceSupportBuilder().build();
        Resource esmResource = esmModelSupport.getResourceSet().createResource(
                URI.createFileURI(createdSourceModelName));

        // Build model here
    }
}