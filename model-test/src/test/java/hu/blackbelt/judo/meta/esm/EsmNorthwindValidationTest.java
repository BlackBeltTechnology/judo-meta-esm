package hu.blackbelt.judo.meta.esm;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.data.EntityType;
import hu.blackbelt.judo.meta.esm.facade.TransferObjectType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import org.eclipse.emf.common.util.Diagnostic;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.Diagnostician;
import org.junit.Ignore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext.evlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.judo.meta.esm.data.util.builder.DataBuilders.*;
import static hu.blackbelt.judo.meta.esm.facade.util.builder.FacadeBuilders.newTransferObjectTypeBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.loadArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.esmModelResourceSupportBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;

public class EsmNorthwindValidationTest {

    private static final Logger log = LoggerFactory.getLogger(EsmNorthwindValidationTest.class);
    private final String createdSourceModelName = "urn:esm.judo-meta-esm";
    private Resource esmResource;
    private ExecutionContext executionContext;
    EsmModelResourceSupport esmModelSupport;

    private EsmUtils esmUtils;

    @BeforeEach
    void setUp() throws IOException {
        ResourceSet esmResourceSet = EsmModelResourceSupport.createEsmResourceSet();

        EsmModel esmModel = EsmModel.loadEsmModel(loadArgumentsBuilder()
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

        esmModelSupport = esmModelResourceSupportBuilder().resourceSet(esmResourceSet).build();

        Log log = new Slf4jLog();

        // Execution context
        executionContext = executionContextBuilder()
                .log(log)
                .resourceSet(esmModelSupport.getResourceSet())
                .metaModels(ImmutableList.of())
                .modelContexts(ImmutableList.of(
                        wrappedEmfModelContextBuilder()
                                .log(log)
                                .name("ESM")
                                .resource(esmModel.getResourceSet().getResource(esmModel.getUri(), false))
                                .build()))
                .injectContexts(ImmutableMap.of("esmUtils", esmUtils))
                .build();
    }

    @AfterEach
    void tearDown() {
        executionContext = null;
        esmResource = null;
    }

    @Test
    public void testInvalidModel() throws Exception {
        esmUtils.processAllMixins();
        Assertions.assertThrows(IllegalStateException.class, () -> runEpsilon(null, null));
    }

    private void runEpsilon(Collection<String> expectedErrors, Collection<String> expectedWarnings) throws Exception {
        // run the model / metadata loading
        executionContext.load();

        // Transformation script
        executionContext.executeProgram(
                evlExecutionContextBuilder()
                        .source(new File("../model/src/main/epsilon/validations/esm.evl").toURI())
                        .expectedErrors(expectedErrors)
                        .expectedWarnings(expectedWarnings)
                        .build());

        executionContext.commit();
        executionContext.close();
    }
}
