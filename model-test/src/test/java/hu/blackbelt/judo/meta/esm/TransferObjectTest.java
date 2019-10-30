package hu.blackbelt.judo.meta.esm;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.expression.ExpressionDialect;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import hu.blackbelt.judo.meta.esm.type.StringType;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.Collection;
import java.util.Collections;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext.evlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.judo.meta.esm.expression.ExpressionDialect.JQL;
import static hu.blackbelt.judo.meta.esm.expression.util.builder.ExpressionBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.esmModelResourceSupportBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;

@Slf4j
public class TransferObjectTest {

    private final String createdSourceModelName = "urn:esm.judo-meta-esm";
    private ExecutionContext executionContext;
    //EsmModelResourceSupport esmResourceSupport;
    EsmModel esmModel;
    Logger logger = LoggerFactory.getLogger(TransferObjectTest.class);

    private Log log;

    @BeforeEach
    void setUp() {
        esmModel = EsmModel.buildEsmModel()
                .uri(URI.createURI(createdSourceModelName))
                .name("EsmModel")
                .build();
        /*esmResourceSupport = esmModelResourceSupportBuilder()
                .uri(URI.createURI(createdSourceModelName))
                .build();*/

        log = new Slf4jLog();

        EsmUtils esmUtils = new EsmUtils(esmModel.getResourceSet(), false);

        // Execution context
        executionContext = executionContextBuilder()
                .log(log)
                .resourceSet(esmModel.getResourceSet())
                .metaModels(ImmutableList.of())
                .modelContexts(ImmutableList.of(
                        wrappedEmfModelContextBuilder()
                                .log(log)
                                .name("ESM")
                                .resource(esmModel.getResource())
                                .validateModel(false)
                                .build()))
                .injectContexts(ImmutableMap.of("esmUtils", esmUtils))
                .build();
    }

    @Test
    void testTransferObjectTypeNotMappingToItself() throws Exception {
        TransferObjectType transferObjectTypeWithMappingTargetingItself = newTransferObjectTypeBuilder()
                .withName("transferObjectTypeMappingInvalidTargetType")
                .build();
        transferObjectTypeWithMappingTargetingItself.setMapping(newMappingBuilder().withTarget(transferObjectTypeWithMappingTargetingItself).withFilter(newLogicalExpressionTypeBuilder().withExpression("logicalExpr").withDialect(JQL).build()).build());

        Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(transferObjectTypeWithMappingTargetingItself)).build();
        esmModel.addContent(model);

        runEpsilon(ImmutableList.of(
                "MappingNotTargetingItself|Mapping of TransferObjectType " + transferObjectTypeWithMappingTargetingItself.getName() + " must not target itself",
                "TransferObjectTypeMappingCanOnlyTargetEntityType|Mapping of TransferObjectType " + transferObjectTypeWithMappingTargetingItself.getName() + " must target an EntityType"
                ),
                Collections.emptyList());
    }

    @Test
    void testTransferObjectTypeMappingCanOnlyTargetEntityType() throws Exception {
        //TransferObjectTypeMappingCanOnlyTargetEntityType
        TransferObjectType invalidTarget = newTransferObjectTypeBuilder()
                .withName("transferObjectType")
                .build();
        TransferObjectType transferObjectTypeMappingInvalidTarget = newTransferObjectTypeBuilder()
                .withName("transferObjectTypeMappingInvalidTargetType")
                .withMapping(newMappingBuilder().withTarget(invalidTarget).withFilter(newLogicalExpressionTypeBuilder().withExpression("logicalExpr").withDialect(JQL).build()).build())
                .build();

        Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(invalidTarget, transferObjectTypeMappingInvalidTarget)).build();
        esmModel.addContent(model);

        runEpsilon(ImmutableList.of("TransferObjectTypeMappingCanOnlyTargetEntityType|Mapping of TransferObjectType " + transferObjectTypeMappingInvalidTarget.getName() + " must target an EntityType"),
                Collections.emptyList());
    }

    @Test
    void testNoPropertyInDataMemberOrRelationOfUnmappedTransferObjectOrEntityType() throws Exception {
        EntityType entityType = newEntityTypeBuilder().withName("entityType")
                .withAbstract_(false)
                .build();

        StringType stringType = newStringTypeBuilder().withName("stringType").withMaxLength(255).build();
        DataMember dataMember = newDataMemberBuilder().withName("transferAttribute")
                .withProperty(true).withRequired(false).withIdentifier(false)
                .withDataType(stringType)
                .withGetterExpression(newDataExpressionTypeBuilder().withDialect(JQL).withExpression("").build())
                .withSetterExpression(newAttributeSelectorTypeBuilder().withExpression("").withDialect(JQL).build())
                .withDefaultExpression(newDataExpressionTypeBuilder().withExpression("").withDialect(JQL).build())
                .build();

        TransferObjectType targetMappedTransferObjectType = newTransferObjectTypeBuilder().withName("targetMappedTransferObjectType")
                .withMapping(newMappingBuilder().withTarget(entityType).withFilter(newLogicalExpressionTypeBuilder().withExpression("expr").withDialect(JQL).build()).build())
                .build();

        OneWayRelationMember oneWayRelation = newOneWayRelationMemberBuilder().withName("oneWayRelation")
                .withProperty(true).withContainment(false).withLower(1).withUpper(1)
                .withTarget(targetMappedTransferObjectType)
                .withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("expr").withDialect(JQL).build())
                .withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").withDialect(JQL).build())
                .withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").withDialect(JQL).build())
                .withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").withDialect(JQL).build())
                .build();

        TransferObjectType transferObjectTypeWithoutMapping = newTransferObjectTypeBuilder().withName("TransferObjectTypeWithoutMapping")
                .withAttributes(dataMember)
                .withRelations(oneWayRelation)
                .build();

        Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(transferObjectTypeWithoutMapping, stringType)).build();
        esmModel.addContent(model);

        runEpsilon(ImmutableList.of(
                "NoPropertyInDataMemberOfUnmappedTransferObjectOrEntityType|Property field of DataMember " + dataMember.getName() + " can only be true if it belongs to a Mapped TransferObjectType",
                "NoPropertyInRelationOfUnmappedTransferObjectOrEntityType|Property field of OneWayRelationMember " + oneWayRelation.getName() + " can only be true if it belongs to a Mapped TransferObjectType"),
                Collections.emptyList());
    }

    private void runEpsilon(Collection<String> expectedErrors, Collection<String> expectedWarnings) throws Exception {
        try {
            EsmEpsilonValidator.validateEsm(log,
                    esmModel,
                    EsmEpsilonValidator.calculateEsmValidationScriptURI(),
                    expectedErrors,
                    expectedWarnings);
        } catch (EvlScriptExecutionException ex) {
            logger.error("EVL failed", ex);
            logger.error("\u001B[31m - expected errors: {}\u001B[0m", expectedErrors);
            logger.error("\u001B[31m - unexpected errors: {}\u001B[0m", ex.getUnexpectedErrors());
            logger.error("\u001B[31m - errors not found: {}\u001B[0m", ex.getErrorsNotFound());
            logger.error("\u001B[33m - expected warnings: {}\u001B[0m", expectedWarnings);
            logger.error("\u001B[33m - unexpected warnings: {}\u001B[0m", ex.getUnexpectedWarnings());
            logger.error("\u001B[33m - warnings not found: {}\u001B[0m", ex.getWarningsNotFound());
            throw ex;
        }
    }
}


