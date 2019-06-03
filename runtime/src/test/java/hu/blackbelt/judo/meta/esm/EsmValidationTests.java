package hu.blackbelt.judo.meta.esm;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.data.EntityType;
import hu.blackbelt.judo.meta.esm.facade.TransferObjectType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModelLoader;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.Arrays;
import java.util.Collection;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext.evlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.judo.meta.esm.data.util.builder.DataBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.facade.util.builder.FacadeBuilders.newTransferObjectTypeBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;

@Slf4j
public class EsmValidationTests {

    private final String createdSourceModelName = "urn:esm.judo-meta-esm";
    private ResourceSet executionResourceSet;
    private Resource esmResource;
    private ExecutionContext executionContext;

    private EsmUtils esmUtils;

    @BeforeEach
    void setUp() {
        executionResourceSet = EsmModelLoader.createEsmResourceSet();
        esmResource = executionResourceSet.createResource(
                URI.createURI(createdSourceModelName));

        Log log = new Slf4jLog();

        esmUtils = new EsmUtils(esmResource.getResourceSet(), false);

        // Execution context
        executionContext = executionContextBuilder()
                .log(log)
                .resourceSet(executionResourceSet)
                .metaModels(ImmutableList.of())
                .modelContexts(ImmutableList.of(
                        wrappedEmfModelContextBuilder()
                                .log(log)
                                .name("ESM")
                                .resource(esmResource)
                                .build()))
                .sourceDirectory(scriptDir())
                .injectContexts(ImmutableMap.of("esmUtils", esmUtils))
                .build();
    }

    @AfterEach
    void tearDown() {
        executionContext = null;
        esmResource = null;
        executionResourceSet = null;
    }

    @Test
    public void testCircularDependencyOfMixins() throws Exception {
        final TransferObjectType g = newTransferObjectTypeBuilder().withName("G").build();
        final TransferObjectType c = newTransferObjectTypeBuilder().withName("C").build();
        final TransferObjectType d = newTransferObjectTypeBuilder().withName("D").withMixins(ImmutableList.of(g)).build();
        final TransferObjectType a = newTransferObjectTypeBuilder().withName("A").withMixins(ImmutableList.of(c, d)).build();
        final TransferObjectType b = newTransferObjectTypeBuilder().withName("B").withMixins(ImmutableList.of(a)).build();
        final TransferObjectType e = newTransferObjectTypeBuilder().withName("E").withMixins(ImmutableList.of(b)).build();
        final TransferObjectType f = newTransferObjectTypeBuilder().withName("F").withMixins(ImmutableList.of(b, d)).build();
        final TransferObjectType h = newTransferObjectTypeBuilder().withName("H").withMixins(ImmutableList.of(f)).build();

        d.getMixins().add(b); // add circular dependency

        final Model model = newModelBuilder()
                .withName("Model")
                .withElements(ImmutableList.of(a, b, c, d, e, f, g, h))
                .build();

        esmResource.getContents().add(model);
        esmUtils.processAllMixins();

        runEpsilon(Arrays.asList("NoCircularDependencyFoundInMixin|Circular dependency found in mixin: A",
                "NoCircularDependencyFoundInMixin|Circular dependency found in mixin: B",
                "NoCircularDependencyFoundInMixin|Circular dependency found in mixin: D"), null);
    }

    @Test
    public void testCircularDependencyOfEntityTypes() throws Exception {
        final EntityType g = newEntityTypeBuilder().withName("G").build();
        final EntityType c = newEntityTypeBuilder().withName("C").build();
        final EntityType d = newEntityTypeBuilder().withName("D").withSuperEntityTypes(ImmutableList.of(g)).build();
        final EntityType a = newEntityTypeBuilder().withName("A").withSuperEntityTypes(ImmutableList.of(c, d)).build();
        final EntityType b = newEntityTypeBuilder().withName("B").withSuperEntityTypes(ImmutableList.of(a)).build();
        final EntityType e = newEntityTypeBuilder().withName("E").withSuperEntityTypes(ImmutableList.of(b)).build();
        final EntityType f = newEntityTypeBuilder().withName("F").withSuperEntityTypes(ImmutableList.of(b, d)).build();
        final EntityType h = newEntityTypeBuilder().withName("H").withSuperEntityTypes(ImmutableList.of(f)).build();

        d.getSuperEntityTypes().add(b); // add circular dependency

        final Model model = newModelBuilder()
                .withName("Model")
                .withElements(ImmutableList.of(a, b, c, d, e, f, g, h))
                .build();

        esmResource.getContents().add(model);
        esmUtils.processAllEntities();

        runEpsilon(Arrays.asList("NoCircularDependencyFoundInEntityType|Circular dependency found in entity type: A",
                "NoCircularDependencyFoundInEntityType|Circular dependency found in entity type: B",
                "NoCircularDependencyFoundInEntityType|Circular dependency found in entity type: D"), null);
    }

    private void runEpsilon(Collection<String> expectedErrors, Collection<String> expectedWarnings) throws Exception {
        // run the model / metadata loading
        executionContext.load();

        // Transformation script
        executionContext.executeProgram(
                evlExecutionContextBuilder()
                        .source("epsilon/validations/esm.evl")
                        .expectedErrors(expectedErrors)
                        .expectedWarnings(expectedWarnings)
                        .build());

        executionContext.commit();
        executionContext.close();
    }

    private File scriptDir() {
        String relPath = getClass().getProtectionDomain().getCodeSource().getLocation().getFile();
        File targetDir = new File(relPath + "../../src/main");
        if (!targetDir.exists()) {
            targetDir.mkdir();
        }
        return targetDir;
    }
}
