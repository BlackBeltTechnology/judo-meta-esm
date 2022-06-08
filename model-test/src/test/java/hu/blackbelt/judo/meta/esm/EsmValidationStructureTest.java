package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newAccessBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newActorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newParameterBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newDataMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntitySequenceBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newGeneralizationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newInvariantConstraintBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newMappingBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newOneWayRelationMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newStaticDataBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newStaticNavigationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newTransferObjectTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newTwoWayRelationMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.useEntityType;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.*;

import java.util.Collection;
import java.util.Collections;

import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.collect.ImmutableList;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorKind;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntitySequence;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.Generalization;
import hu.blackbelt.judo.meta.esm.structure.InvariantConstraint;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RangeType;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.StaticData;
import hu.blackbelt.judo.meta.esm.structure.StaticNavigation;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;

public class EsmValidationStructureTest {

    private static final Logger logger = LoggerFactory.getLogger(EsmValidationStructureTest.class);
    private final String createdSourceModelName = "urn:esm.judo-meta-esm";
    private EsmModel esmModel;

    @BeforeEach
    void setUp() {
        esmModel = EsmModel.buildEsmModel().uri(URI.createURI(createdSourceModelName)).name("test").build();
    }

    private void runEpsilon(Collection<String> expectedErrors, Collection<String> expectedWarnings) throws Exception {
        try {
            logger.debug("ESM diagnostics: {}", esmModel.getDiagnosticsAsString());
            Assertions.assertTrue(esmModel.isValid());
            try (Log log = new BufferedSlf4jLogger(logger)) {
                EsmEpsilonValidator.validateEsm(log, esmModel, EsmEpsilonValidator.calculateEsmValidationScriptURI(),
                                                expectedErrors, expectedWarnings);
            }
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

    // entityType.evl
    @Test
    void testEntityTypeNamesAreUnique() throws Exception {
        logger.info("Testing critique: EntityTypeNamesAreUnique");

        EntityType entity1 = newEntityTypeBuilder().withName("entity").build();
        entity1.setMapping(newMappingBuilder().withTarget(entity1).build());
        EntityType entity2 = newEntityTypeBuilder().withName("Entity").build();
        entity2.setMapping(newMappingBuilder().withTarget(entity2).build());

        Package p1 = newPackageBuilder().withName("pkg1").withElements(entity1).build();
        Package p2 = newPackageBuilder().withName("pkg2").withElements(entity2).build();
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entity1, numeric);
        decorateWithIdAttribute(entity2, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(p1, p2, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(Collections.emptyList(),
                ImmutableList.of("EntityTypeNamesAreUnique|There are two or more entity types of the same name: entity",
                        "EntityTypeNamesAreUnique|There are two or more entity types of the same name: Entity",
                        "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    @Test
    void testInheritanceIsNotRecursiveEntityType() throws Exception {
        logger.info("Testing constraint: InheritanceIsNotRecursive");

        EntityType E1 = newEntityTypeBuilder().withName("E1").build();
        E1.setMapping(newMappingBuilder().withTarget(E1).build());
        EntityType E2 = newEntityTypeBuilder().withName("E2").build();
        E2.setMapping(newMappingBuilder().withTarget(E2).build());
        EntityType E3 = newEntityTypeBuilder().withName("E3").build();
        E3.setMapping(newMappingBuilder().withTarget(E3).build());

        E1.getGeneralizations().add(newGeneralizationBuilder().withTarget(E2).build());
        E2.getGeneralizations().add(newGeneralizationBuilder().withTarget(E1).build());
        E3.getGeneralizations().add(newGeneralizationBuilder().withTarget(E3).build());

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(E1, E2, E3)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("InheritanceIsNotRecursive|E1 is recursive",
                "InheritanceIsNotRecursive|E2 is recursive",
                "InheritanceIsNotRecursive|E3 is recursive"), null);
    }

    @Test
    void testInheritanceIsNotRecursiveTransferObjectType() throws Exception {
        logger.info("Testing constraint: InheritanceIsNotRecursive");

        TransferObjectType E1 = newTransferObjectTypeBuilder().withName("E1").build();
        TransferObjectType E2 = newTransferObjectTypeBuilder().withName("E2").build();
        TransferObjectType E3 = newTransferObjectTypeBuilder().withName("E3").build();

        E1.getGeneralizations().add(newGeneralizationBuilder().withTarget(E2).build());
        E2.getGeneralizations().add(newGeneralizationBuilder().withTarget(E1).build());
        E3.getGeneralizations().add(newGeneralizationBuilder().withTarget(E3).build());

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(E1, E2, E3)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("InheritanceIsNotRecursive|E1 is recursive",
                "InheritanceIsNotRecursive|E2 is recursive",
                "InheritanceIsNotRecursive|E3 is recursive"), null);
    }

    @Test
    void testEntityTypeHasMapping() throws Exception {
        logger.info("Testing constraint: EntityTypeHasMapping");

        EntityType entityType = newEntityTypeBuilder().withName("entityType").build();

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(
                ImmutableList.of("EntityTypeHasMapping|"
                        + "Entity type: entityType must have mapping with a target pointing to the entity type"), null);
    }
    
    @Test
    void testEntityTypeMustBeAbstractIfAnOperationIsAbstract() throws Exception {
        logger.info("Testing constraint: EntityTypeMustBeAbstractIfAnOperationIsAbstract");

        EntityType entityType1 = newEntityTypeBuilder().withName("entityType1").withAbstract_(true).build();
        entityType1.setMapping(newMappingBuilder().withTarget(entityType1).build());
        EntityType entityType2 = newEntityTypeBuilder().withName("entityType2").build();
        entityType2.setMapping(newMappingBuilder().withTarget(entityType2).build());
        EntityType entityType3 = newEntityTypeBuilder().withName("entityType3").build();
        entityType3.setMapping(newMappingBuilder().withTarget(entityType3).build());
        
        entityType3.getGeneralizations().add(newGeneralizationBuilder().withTarget(entityType2).build());
        entityType2.getGeneralizations().add(newGeneralizationBuilder().withTarget(entityType1).build());
        
        Operation abstractOp = newOperationBuilder().withName("operation")
                .withOperationType(OperationType.ABSTRACT)
                .withCustomImplementation(false)
                .withBinding("")
                .withBody("").build();
        entityType1.getOperations().add(abstractOp);
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType1, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType1, entityType2, entityType3, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(
                ImmutableList.of("EntityTypeMustBeAbstractIfAnOperationIsAbstract|"
                        + "Entity type: entityType2 must be abstract if it has abstract operations: operation",
                        "EntityTypeMustBeAbstractIfAnOperationIsAbstract|Entity type: entityType3 must be abstract if it has abstract operations: operation"), null);
    }

    @Test
    void testAbstractTypeHasImplementation() throws Exception {
        logger.info("Testing constraint: RequiredAbstractTypeHasNonAbstractSubType");
        logger.info("Testing critique: AbstractTypeHasNonAbstractSubType");

        EntityType entityType0 = newEntityTypeBuilder().withName("entityType0").withAbstract_(true).build();
        entityType0.setMapping(newMappingBuilder().withTarget(entityType0).build());

        EntityType entityType1 = newEntityTypeBuilder().withName("entityType1").withAbstract_(true).build();
        entityType1.setMapping(newMappingBuilder().withTarget(entityType1).build());
        TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("entityInfo1").withMappedEntity(entityType1).build();

        EntityType entityType2 = newEntityTypeBuilder().withName("entityType2").withAbstract_(true).build();
        entityType2.setMapping(newMappingBuilder().withTarget(entityType2).build());
        TransferObjectType transferObjectType2 = newTransferObjectTypeBuilder().withName("entityInfo2").withMappedEntity(entityType2).build();

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("entity").withLower(1).withUpper(1).withTarget(entityType2).build();
        relation.setBinding(relation);
        EntityType entityType3 = newEntityTypeBuilder().withName("entityType3")
                .withRelations(relation)
                .build();
        entityType3.setMapping(newMappingBuilder().withTarget(entityType3).build());


        OneWayRelationMember mapping = newOneWayRelationMemberBuilder().withName("entity").withTarget(transferObjectType2).withMemberType(MemberType.MAPPED)
                .withBinding(relation).withLower(1).withUpper(1).build();
        TransferObjectType transferObjectType3 = newTransferObjectTypeBuilder().withName("entityInfo3").withMappedEntity(entityType3)
                .withRelations(mapping).build();

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType1, entityType2, entityType3, transferObjectType, transferObjectType2, transferObjectType3)).build();

        esmModel.addContent(m);
        runEpsilon(
                ImmutableList.of("RequiredAbstractTypeHasNonAbstractSubType|Required abstract type: entityType2 must have a non abstract sub type.",
                        "RequiredAbstractTypeHasNonAbstractSubType|Required abstract type: entityInfo2 must have a non abstract sub type."),
                ImmutableList.of("AbstractTypeHasNonAbstractSubType|Abstract type: entityType1 should have a non abstract sub type.",
                        "AbstractTypeHasNonAbstractSubType|Abstract type: entityInfo1 should have a non abstract sub type.",
                        "AbstractTypeHasNonAbstractSubType|Abstract type: entityInfo2 should have a non abstract sub type.",
                        "AbstractTypeHasNonAbstractSubType|Abstract type: entityType2 should have a non abstract sub type.",
                        "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    @Test
    void testInheritedOperationAndSequenceNamesAreUnique() throws Exception {
        logger.info("Testing constraint: InheritedOperationAndSequenceNamesAreUnique");

        Operation bo = newOperationBuilder().withName("bo").withBinding("").build();
        EntitySequence es = newEntitySequenceBuilder().withName("bo").build();

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withOperations(bo).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        EntityType entityType2 = newEntityTypeBuilder().withName("entityType2").withSequences(es).build();
        entityType2.setMapping(newMappingBuilder().withTarget(entityType2).build());

        EntityType entityType3 = newEntityTypeBuilder().withName("entityType3").build();
        entityType3.setMapping(newMappingBuilder().withTarget(entityType3).build());

        entityType3.getGeneralizations().add(newGeneralizationBuilder().withTarget(entityType).build());
        entityType3.getGeneralizations().add(newGeneralizationBuilder().withTarget(entityType2).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        decorateWithIdAttribute(entityType2, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, entityType2, entityType3, numeric))
                .build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "InheritingNamedElementsOfTheSameNameIsNotAllowed|entityType3 is inheriting named elements of the same name."), null);
    }

    @Test
    void testInheritedOperationAndConstraintNamesAreUnique() throws Exception {
        logger.info("Testing constraint: InheritedOperationAndConstraintNamesAreUnique");

        Operation op = newOperationBuilder().withName("o").withBinding("").build();
        InvariantConstraint ic = newInvariantConstraintBuilder().withName("o").withExpression("exp").build();

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withOperations(op).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        EntityType entityType2 = newEntityTypeBuilder().withName("entityType2").withConstraints(ic).build();
        entityType2.setMapping(newMappingBuilder().withTarget(entityType2).build());

        EntityType entityType3 = newEntityTypeBuilder().withName("entityType3").build();
        entityType3.setMapping(newMappingBuilder().withTarget(entityType3).build());

        entityType3.getGeneralizations().add(newGeneralizationBuilder().withTarget(entityType).build());
        entityType3.getGeneralizations().add(newGeneralizationBuilder().withTarget(entityType2).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        decorateWithIdAttribute(entityType2, numeric);
        decorateWithIdAttribute(entityType3, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, entityType2, entityType3, numeric))
                .build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "InheritingNamedElementsOfTheSameNameIsNotAllowed|entityType3 is inheriting named elements of the same name."), null);
    }

    // generalization.evl
    @Test
    void testTargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer() throws Exception {
        logger.info("Testing constraint: TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer");

        EntityType E1 = newEntityTypeBuilder().withName("E1").build();
        E1.setMapping(newMappingBuilder().withTarget(E1).build());
        TransferObjectType T1 = newTransferObjectTypeBuilder().withName("T1").build();

        EntityType E2 = newEntityTypeBuilder().withName("E2").build();
        E2.setMapping(newMappingBuilder().withTarget(E2).build());
        TransferObjectType T2 = newTransferObjectTypeBuilder().withName("T2").build();

        E1.getGeneralizations().add(newGeneralizationBuilder().withTarget(T1).build());
        T2.getGeneralizations().add(newGeneralizationBuilder().withTarget(E2).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(E1, numeric);
        decorateWithIdAttribute(E2, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(E1, E2, T1, T2, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer|Type of generalization target: T1 doesn't match type of the container: E1",
                "GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping|Transfer object type: T2 must have mapping, because its generalization: E2 has one"), null);
    }

    @Test
    void testGeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping() throws Exception {
        logger.info("Testing constraint: GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping");

        EntityType E1 = newEntityTypeBuilder().withName("E1").build();
        E1.setMapping(newMappingBuilder().withTarget(E1).build());

        TransferObjectType T1 = newTransferObjectTypeBuilder().withName("T1")
                .withMapping(newMappingBuilder().withTarget(E1)).build();
        TransferObjectType T2 = newTransferObjectTypeBuilder().withName("T2").build();

        T2.getGeneralizations().add(newGeneralizationBuilder().withTarget(T1).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(E1, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(E1, T1, T2, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(
                ImmutableList.of("GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping|"
                        + "Transfer object type: T2 must have mapping, because its generalization: T1 has one"), null);
    }

    @Test
    void testMappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject() throws Exception {
        logger.info("Testing constraint: MappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject");

        EntityType correctEntityType1 = newEntityTypeBuilder().withName("correctEntityType1").build();
        correctEntityType1.setMapping(newMappingBuilder().withTarget(correctEntityType1).build());
        EntityType correctEntityType2 = newEntityTypeBuilder().withName("correctEntityType2").build();
        correctEntityType2.setMapping(newMappingBuilder().withTarget(correctEntityType2).build());

        correctEntityType2.getGeneralizations().add(newGeneralizationBuilder().withTarget(correctEntityType1).build());

        TransferObjectType correctTransferObjectType1 = newTransferObjectTypeBuilder()
                .withName("correctTransferObjectType1").withMapping(newMappingBuilder().withTarget(correctEntityType1))
                .build();
        TransferObjectType correctTransferObjectType2 = newTransferObjectTypeBuilder()
                .withName("correctTransferObjectType2").withMapping(newMappingBuilder().withTarget(correctEntityType2))
                .build();

        correctTransferObjectType2.getGeneralizations()
                .add(newGeneralizationBuilder().withTarget(correctTransferObjectType1).build());

        EntityType correctEntityType3 = newEntityTypeBuilder().withName("correctEntityType3").build();
        correctEntityType3.setMapping(newMappingBuilder().withTarget(correctEntityType3).build());

        TransferObjectType correctTransferObjectType3 = newTransferObjectTypeBuilder()
                .withName("correctTransferObjectType3").withMapping(newMappingBuilder().withTarget(correctEntityType3))
                .build();
        TransferObjectType correctTransferObjectType4 = newTransferObjectTypeBuilder()
                .withName("correctTransferObjectType4").withMapping(newMappingBuilder().withTarget(correctEntityType3))
                .build();

        correctTransferObjectType4.getGeneralizations()
                .add(newGeneralizationBuilder().withTarget(correctTransferObjectType3).build());

        EntityType wrongEntityType1 = newEntityTypeBuilder().withName("wrongEntityType1").build();
        wrongEntityType1.setMapping(newMappingBuilder().withTarget(wrongEntityType1).build());

        EntityType wrongEntityType2 = newEntityTypeBuilder().withName("wrongEntityType2").build();
        wrongEntityType2.setMapping(newMappingBuilder().withTarget(wrongEntityType2).build());

        TransferObjectType wrongTransferObjectType1 = newTransferObjectTypeBuilder()
                .withName("wrongTransferObjectType1").withMapping(newMappingBuilder().withTarget(wrongEntityType1))
                .build();
        TransferObjectType wrongTransferObjectType2 = newTransferObjectTypeBuilder()
                .withName("wrongTransferObjectType2").withMapping(newMappingBuilder().withTarget(wrongEntityType2))
                .build();

        wrongTransferObjectType2.getGeneralizations()
                .add(newGeneralizationBuilder().withTarget(wrongTransferObjectType1).build());

        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(correctEntityType1, numeric);
        decorateWithIdAttribute(correctEntityType3, numeric);
        decorateWithIdAttribute(wrongEntityType1, numeric);
        decorateWithIdAttribute(wrongEntityType2, numeric);
        
        Model m = newModelBuilder().withName("M")
                .withElements(ImmutableList.of(correctEntityType1, correctEntityType2, correctTransferObjectType1,
                        correctTransferObjectType2, correctEntityType3, correctTransferObjectType3,
                        correctTransferObjectType4, wrongEntityType1, wrongEntityType2, wrongTransferObjectType1,
                        wrongTransferObjectType2, numeric))
                .build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("MappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject|"
                + "Mapping of generalized transfer object type: wrongTransferObjectType2 must match the mapping of generalization: wrongTransferObjectType1"), null);
    }

    // class.evl
    @Test
    void testInheritingNamedElementsOfTheSameNameIsNotAllowedEntityType() throws Exception {
        logger.info("Testing constraint: InheritingNamedElementsOfTheSameNameIsNotAllowed");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
        DataMember property1 = newDataMemberBuilder().withName("member").withDataType(str)
                .withIdentifier(true)
                .build();
        property1.setBinding(property1);
        EntityType parent1 = newEntityTypeBuilder().withName("parent1").withAttributes(property1).build();
        parent1.setMapping(newMappingBuilder().withTarget(parent1).build());

        EntitySequence sequence1 = newEntitySequenceBuilder().withName("member").build();
        
        DataMember property2 = newDataMemberBuilder().withName("id").withDataType(str)
                .withIdentifier(true)
                .build();
        property2.setBinding(property2);
        
        EntityType parent2 = newEntityTypeBuilder().withName("parent2").withSequences(sequence1).withAttributes(property2).build();
        parent2.setMapping(newMappingBuilder().withTarget(parent2).build());

        Generalization gen1 = newGeneralizationBuilder().withTarget(parent1).build();
        Generalization gen2 = newGeneralizationBuilder().withTarget(parent2).build();

        EntitySequence sequence2 = newEntitySequenceBuilder().withName("sequence2").build();
        EntityType entityType = newEntityTypeBuilder().withName("entityType")
                .withGeneralizations(ImmutableList.of(gen1, gen2)).withSequences(sequence2).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, parent1, parent2, str))
                .build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("InheritingNamedElementsOfTheSameNameIsNotAllowed|entityType is inheriting named elements of the same name."), null);
    }

    @Test
    void testInheritingNamedElementsOfTheSameNameIsNotAllowedTransferObjectType() throws Exception {
        logger.info("Testing constraint: InheritingNamedElementsOfTheSameNameIsNotAllowed");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
        DataMember property1 = newDataMemberBuilder().withName("member").withDataType(str).withMemberType(MemberType.TRANSIENT).build();
        TransferObjectType parent1 = newTransferObjectTypeBuilder().withName("parent1").withAttributes(property1)
                .build();

        TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();
        EntityType entityType1 = newEntityTypeBuilder().withName("entityType1").build();
        entityType1.setMapping(newMappingBuilder().withTarget(entityType1).build());
        target.setMapping(newMappingBuilder().withTarget(entityType1).build());

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("member")
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withMemberType(MemberType.TRANSIENT)
                .withRelationKind(RelationKind.AGGREGATION)
                .withTarget(target).build();

        TransferObjectType parent2 = newTransferObjectTypeBuilder().withName("parent2").withRelations(relation).build();
        EntityType entityType2 = newEntityTypeBuilder().withName("entityType2").build();
        entityType2.setMapping(newMappingBuilder().withTarget(entityType2).build());
        parent2.setMapping(newMappingBuilder().withTarget(entityType2).build());

        Generalization gen1 = newGeneralizationBuilder().withTarget(parent1).build();
        Generalization gen2 = newGeneralizationBuilder().withTarget(parent2).build();

        TransferObjectType type = newTransferObjectTypeBuilder().withName("type")
                .withGeneralizations(ImmutableList.of(gen1, gen2)).build();
        type.setMapping(newMappingBuilder().withTarget(entityType2).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType1, numeric);
        decorateWithIdAttribute(entityType2, numeric);
        
        Model m = newModelBuilder().withName("M")
                .withElements(ImmutableList.of(type, parent1, parent2, str, target, entityType1, entityType2, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of("InheritingNamedElementsOfTheSameNameIsNotAllowed|type is inheriting named elements of the same name."), null);
    }

    // dataMember.evl
    @Test
    void testInheritedNamesAndOwnDataMemberNameAreUnique() throws Exception {
        logger.info("Testing constraint: InheritedNamesAndOwnDataMemberNameAreUnique");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

        DataMember member1 = newDataMemberBuilder().withName("member1").withDataType(str)
                .build();
        member1.setBinding(member1);
        EntityType grandParent = newEntityTypeBuilder().withName("grandParent").withAttributes(member1).build();
        grandParent.setMapping(newMappingBuilder().withTarget(grandParent).build());

        DataMember member2 = newDataMemberBuilder().withName("member2").withDataType(str)
                .build();
        member2.setBinding(member2);
        EntityType parent = newEntityTypeBuilder().withName("parent").withAttributes(member2).build();
        parent.setMapping(newMappingBuilder().withTarget(parent).build());

        DataMember member3 = newDataMemberBuilder().withName("member1").withDataType(str)
                .build();
        member3.setBinding(member3);

        DataMember member4 = newDataMemberBuilder().withName("member2").withDataType(str)
                .build();
        member4.setBinding(member4);

        EntityType child = newEntityTypeBuilder().withName("child").withAttributes(ImmutableList.of(member3, member4))
                .build();
        child.setMapping(newMappingBuilder().withTarget(child).build());

        child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());
        parent.getGeneralizations().add(newGeneralizationBuilder().withTarget(grandParent).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(grandParent, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(grandParent, parent, child, str, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "InheritedNamesAndOwnAttributeNamesAreUnique|"
                        + "Data feature: child.member1 has the same name as inherited content(s)",
                "InheritedNamesAndOwnAttributeNamesAreUnique|"
                        + "Data feature: child.member2 has the same name as inherited content(s)"), null);
    }

    // dataMember.evl: kind = property
    @Test
    void testGetterIsNotEmptyIfDataMemberTypeIsProperty() throws Exception {
        logger.info("Testing constraint: GetterIsNotEmptyIfDataMemberTypeIsProperty");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

        DataMember member1 = newDataMemberBuilder().withName("member1").withDataType(str)
                .withMemberType(MemberType.DERIVED).build();
        member1.setBinding(member1);
        DataMember member2 = newDataMemberBuilder().withName("member2").withDataType(str)
                .withMemberType(MemberType.DERIVED).build();
        member2.setBinding(member2);

        EntityType entityType = newEntityTypeBuilder().withName("entityType")
                .withAttributes(ImmutableList.of(member1, member2)).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "GetterIsNotEmptyIfTypeIsDerived|Getter of derived data member: member1 (in: entityType) cannot be empty.",
                "GetterIsNotEmptyIfTypeIsDerived|Getter of derived data member: member2 (in: entityType) cannot be empty."), null);
    }

    @Test
    void testNotIdentifierIfTypeIsProperty() throws Exception {
        logger.info("Testing critique: NotIdentifierIfTypeIsProperty");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

        DataMember member1 = newDataMemberBuilder().withName("member1").withDataType(str)
                .withMemberType(MemberType.DERIVED).withIdentifier(true)
                .withGetterExpression("exp").build();
        member1.setBinding(member1);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withAttributes(ImmutableList.of(member1))
                .build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str)).build();

        esmModel.addContent(m);
        runEpsilon(Collections.emptyList(), ImmutableList.of(
                "NotIdentifierIfTypeIsDerived|Derived data member: member1 (in: entityType) cannot be identifier.",
                "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    @Test
    void testBindingIsSelfIfTypeIsPropertyAndOwnerIsEntityType() throws Exception {
        logger.info("Testing critique: BindingIsSelfIfTypeIsPropertyAndOwnerIsEntityType");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

        DataMember member1 = newDataMemberBuilder().withName("member1").withDataType(str)
                .withMemberType(MemberType.DERIVED).withGetterExpression("exp")
                .build();
        DataMember member2 = newDataMemberBuilder().withName("member2").withDataType(str)
                .withMemberType(MemberType.DERIVED).withGetterExpression("exp")
                .build();
        member1.setBinding(member2);
        member2.setBinding(member1);

        EntityType entityType = newEntityTypeBuilder().withName("entityType")
                .withAttributes(ImmutableList.of(member1, member2)).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(Collections.emptyList(), ImmutableList.of(
                "BindingIsSelfIfDerivedAndOwnerIsEntityType|Derived data member: member1 (in entity type: entityType) must bind itself.",
                "BindingIsSelfIfDerivedAndOwnerIsEntityType|Derived data member: member2 (in entity type: entityType) must bind itself.",
                "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    // dataMember.evl: kind = bound
    @Test
    void testContainerIsNotEntityTypeIfTypeIsBound() throws Exception {
        logger.info("Testing constraint: ContainerIsNotEntityTypeIfTypeIsBound");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

        DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str)
                .withMemberType(MemberType.MAPPED).build();

        DataMember attribute = newDataMemberBuilder().withName("attribute").withDataType(str)
                .withMemberType(MemberType.STORED)
                .build();
        attribute.setBinding(attribute);

        bound.setBinding(attribute);

        EntityType parent = newEntityTypeBuilder().withName("parent").withAttributes(attribute).build();
        parent.setMapping(newMappingBuilder().withTarget(parent).build());

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withAttributes(bound).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        entityType.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(parent, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str, parent, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "ContainerIsNotEntityTypeIfMapped|Entity type cannot contain mapped data member: bound (in: entityType)."), null);
    }

//    @Test
    void testNotIdentifierIfTypeIsBound() throws Exception {
        logger.info("Testing critique: NotIdentifierIfTypeIsBound");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

        DataMember member1 = newDataMemberBuilder().withName("member1").withDataType(str)
                .withMemberType(MemberType.MAPPED).withIdentifier(true)
                .withGetterExpression("exp").build();
        member1.setBinding(member1);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withAttributes(ImmutableList.of(member1))
                .build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "NotIdentifierIfBound|Bound data member: member1 (in: entityType) cannot be identifier.",
                "ContainerIsNotEntityTypeIfBound|Entity type cannot contain bound data member: member1 (in: entityType)."), null);
    }

//    @Test
    void testBindingIsDefinedIfTypeIsBoundDataMember() throws Exception {
        logger.info("Testing constraint: BindingIsDefinedIfTypeIsBound");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

        DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str)
                .withMemberType(MemberType.MAPPED).build();

        TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
                .withAttributes(bound).build();

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, str)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("BindingIsDefinedIfBound|"
                + "Bound data member: bound (in: transferObjectType) must have binding."), null);
    }

    // dataMember.evl: kind = attribute
    @Test
    void testBindingIsSelfIfKindIsAttributeAndOwnerIsEntityType() throws Exception {
        logger.info("Testing constraint: BindingIsSelfIfKindIsAttribute");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

        DataMember attribute1 = newDataMemberBuilder().withName("attribute1").withDataType(str)
                .withMemberType(MemberType.STORED)
                .build();

        DataMember attribute2 = newDataMemberBuilder().withName("attribute2").withDataType(str)
                .withMemberType(MemberType.STORED)
                .build();
        attribute2.setBinding(attribute2);

        attribute1.setBinding(attribute2);

        EntityType parent = newEntityTypeBuilder().withName("parent").withAttributes(attribute2).build();
        parent.setMapping(newMappingBuilder().withTarget(parent).build());

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withAttributes(attribute1).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        entityType.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(parent, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str, parent, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(Collections.emptyList(), ImmutableList.of(
                "BindingIsSelfIfStored|Stored data member: attribute1 (in: entityType) should bind itself.",
                "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    @Test
    void testContainerIsEntityTypeIfAttributeIsIdentifier() throws Exception {
        logger.info("Testing critique: ContainerIsEntityTypeIfAttributeIsIdentifier");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

        DataMember attribute = newDataMemberBuilder().withName("attribute").withDataType(str)
                .withMemberType(MemberType.STORED).withIdentifier(true)
                .build();

        TransferObjectType type = newTransferObjectTypeBuilder().withName("type").withAttributes(attribute).build();

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(type, str)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "ContainerIsEntityTypeIfStored|Container of stored data member: attribute must be in entity type."), null);
    }

    // dataMember.evl: binding is defined
    @Test
    void testContainerHasMappingIfBound() throws Exception {
        logger.info("Testing constraint: ContainerHasMappingIfBound");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

        DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str)
                .withMemberType(MemberType.MAPPED).build();

        bound.setBinding(bound);

        TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
                .withAttributes(bound).build();

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, str)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "ContainerHasMappingIfMapped|Container of mapped data member: bound (in: transferObjectType) must have mapping."), null);
    }

    @Test
    void testBindingIsValidDataMember() throws Exception {
        logger.info("Testing constraint: BindingIsValid");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

        DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str)
                .withMemberType(MemberType.MAPPED).build();
        
        DataMember bound2 = newDataMemberBuilder().withName("bound2").withDataType(str)
                .withMemberType(MemberType.MAPPED).build();
        
        DataMember bound3 = newDataMemberBuilder().withName("bound3").withDataType(str)
                .withMemberType(MemberType.MAPPED).build();

        DataMember attribute = newDataMemberBuilder().withName("attribute").withDataType(str)
                .withMemberType(MemberType.STORED)
                .build();
        attribute.setBinding(attribute);
        
        DataMember attribute2 = newDataMemberBuilder().withName("attribute2").withDataType(str)
                .withMemberType(MemberType.STORED)
                .build();
        attribute2.setBinding(attribute2);

        bound.setBinding(attribute);
        bound2.setBinding(attribute2);
        bound3.setBinding(attribute2);

        EntityType entityType1 = newEntityTypeBuilder().withName("entityType").withAttributes(attribute2).build();
        entityType1.setMapping(newMappingBuilder().withTarget(entityType1).build());

        EntityType entityType2 = newEntityTypeBuilder().withName("entityType2").withAttributes(attribute).build();
        entityType2.setMapping(newMappingBuilder().withTarget(entityType2).build());

        TransferObjectType transferObject = newTransferObjectTypeBuilder().withName("transferObject")
                .withMapping(newMappingBuilder().withTarget(entityType1).build())
                .withAttributes(bound,bound2,bound3)
                .build();

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType1, numeric);
        decorateWithIdAttribute(entityType2, numeric);
        
        Model m = newModelBuilder().withName("M")
                .withElements(ImmutableList.of(entityType1, entityType2, str, transferObject, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(
                ImmutableList.of("BindingIsValid|"
                        + "Binding of data member: bound (in: transferObject) must match the container's mapping.",
                        "BindingIsNotMappedByOtherMappedAttribute|Binding: attribute2 (in: entityType) of mapped data member: bound2 (in: transferObject) is mapped by other mapped data members.",
                        "BindingIsNotMappedByOtherMappedAttribute|Binding: attribute2 (in: entityType) of mapped data member: bound3 (in: transferObject) is mapped by other mapped data members."), null);
    }

    @Test
    void testBindingDataTypeIsValid() throws Exception {
        logger.info("Testing constraint: BindingDataTypeIsValid, BindingIsRequiredIfBoundAttributeIsRequired");

        StringType str1 = newStringTypeBuilder().withName("str1").withMaxLength(256).build();
        StringType str2 = newStringTypeBuilder().withName("str2").withMaxLength(128).build();

        DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str1)
                .withMemberType(MemberType.MAPPED).build();

        DataMember attribute = newDataMemberBuilder().withName("attribute").withDataType(str2)
                .withMemberType(MemberType.STORED)
                .build();
        attribute.setBinding(attribute);

        bound.setBinding(attribute);
        
        DataMember boundRequired = newDataMemberBuilder().withName("boundRequired").withDataType(str1)
                .withMemberType(MemberType.MAPPED).build();

        DataMember attributeRequired = newDataMemberBuilder().withName("attributeRequired").withDataType(str1)
                .withRequired(true)
                .withMemberType(MemberType.STORED)
                .build();
        attributeRequired.setBinding(attributeRequired);

        boundRequired.setBinding(attributeRequired);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withAttributes(ImmutableList.of(attribute,attributeRequired)).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        TransferObjectType transferObject = newTransferObjectTypeBuilder().withName("transferObject")
                .withMapping(newMappingBuilder().withTarget(entityType).build()).withAttributes(ImmutableList.of(bound,boundRequired)).build();

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        
        Model m = newModelBuilder().withName("M")
                .withElements(ImmutableList.of(entityType, str1, str2, transferObject, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("BindingDataTypeIsValid|Data type of data member: bound (in: transferObject) must match the data type of its binding: attribute",
                "MappedAttributeRequiredMatchesBindingRequired|Required flag of data member: boundRequired (in: transferObject) must match the required flag of its binding"), null);
    }

    // staticData.evl
    @Test
    void testStaticDataNamesAreUnique() throws Exception {
        logger.info("Testing critique: StaticDataNamesAreUnique");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
        StaticData staticData1 = newStaticDataBuilder().withName("data").withDataType(str).withGetterExpression("exp")
                .build();
        Package p1 = newPackageBuilder().withName("p1").withElements(staticData1).build();

        StaticData staticData2 = newStaticDataBuilder().withName("Data").withDataType(str).withGetterExpression("exp")
                .build();
        Package p2 = newPackageBuilder().withName("p2").withElements(staticData2).build();

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(str, p1, p2)).build();

        esmModel.addContent(m);
        runEpsilon(Collections.emptyList(),
                ImmutableList.of("StaticDataNamesAreUnique|There are two or more static data of the same name: data",
                        "StaticDataNamesAreUnique|There are two or more static data of the same name: Data",
                        "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    @Test
    void testStaticDataGetterCannotBeEmpty() throws Exception {
        logger.info("Testing constraint: StaticDataGetterCannotBeEmpty");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
        StaticData staticData1 = newStaticDataBuilder().withName("data").withDataType(str)
                .withGetterExpression("")
                .build();

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(str, staticData1)).build();

        esmModel.addContent(m);
        runEpsilon(
                ImmutableList
                        .of("StaticDataGetterCannotBeEmpty|Getter expression of static data: data cannot be empty."), null);
    }

    // referenceTypedElement.evl
    @Test
    void testCardinalityLowerIsGreaterThanOrEqualToZero() throws Exception {
        logger.info("Testing constraint: CardinalityLowerIsGreaterThanOrEqualToZero");

        TransferObjectType transferTarget = newTransferObjectTypeBuilder().withName("transferTarget").build();
        EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
        mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
        transferTarget.setMapping(newMappingBuilder().withTarget(mapping).build());

        StaticNavigation statNav = newStaticNavigationBuilder().withName("statNav").withGetterExpression("exp")
                .withTarget(transferTarget).withLower(-2).withUpper(1).build();

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
                .withLower(-2).withUpper(1).withRelationKind(RelationKind.COMPOSITION)
                .withTarget(target).build();

        relation.setBinding(relation);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        decorateWithIdAttribute(target, numeric);
        decorateWithIdAttribute(mapping, numeric);
        
        Model m = newModelBuilder().withName("M")
                .withElements(ImmutableList.of(entityType, statNav, target, transferTarget, mapping, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(
                ImmutableList.of(
                        "CardinalityLowerIsGreaterThanOrEqualToZero|"
                                + "Lower attribute of: statNav must be greater than or equal to zero",
                        "CardinalityLowerIsGreaterThanOrEqualToZero|"
                                + "Lower attribute of: relation must be greater than or equal to zero"), null);
    }

    @Test
    void testLowerMustBeLessOrEqualToUpper() throws Exception {
        logger.info("Testing constraint: LowerMustBeLessOrEqualToUpper");

        TransferObjectType transferTarget = newTransferObjectTypeBuilder().withName("transferTarget").build();
        EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
        mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
        transferTarget.setMapping(newMappingBuilder().withTarget(mapping).build());
        StaticNavigation statNav = newStaticNavigationBuilder().withName("statNav").withGetterExpression("exp")
                .withTarget(transferTarget).withLower(2).withUpper(1).build();

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
                .withLower(2).withUpper(1).withTarget(target).build();

        relation.setBinding(relation);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        decorateWithIdAttribute(target, numeric);
        decorateWithIdAttribute(mapping, numeric);
        
        Model m = newModelBuilder().withName("M")
                .withElements(ImmutableList.of(entityType, statNav, target, transferTarget, mapping, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of(
                "LowerMustBeLessOrEqualToUpper|Lower (2) must be less or equal to upper (1)",
                "LowerMustBeLessOrEqualToUpper|Lower (2) must be less or equal to upper (1)"), null);
    }

    @Test
    void testCardinalityUpperIsAtLeastOne() throws Exception {
        logger.info("Testing constraint: CardinalityUpperIsAtLeastOne");

        TransferObjectType transferTarget = newTransferObjectTypeBuilder().withName("transferTarget").build();
        EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
        mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
        transferTarget.setMapping(newMappingBuilder().withTarget(mapping).build());

        StaticNavigation statNav = newStaticNavigationBuilder().withName("statNav").withGetterExpression("exp")
                .withTarget(transferTarget).withLower(0).withUpper(0).build();

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
                .withLower(0).withUpper(0).withRelationKind(RelationKind.COMPOSITION).withTarget(target).build();

        relation.setBinding(relation);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(target, numeric);
        decorateWithIdAttribute(entityType, numeric);
        decorateWithIdAttribute(mapping, numeric);
        
        Model m = newModelBuilder().withName("M")
                .withElements(ImmutableList.of(entityType, statNav, target, transferTarget, mapping, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of("CardinalityUpperIsAtLeastOne|Invalid upper attribute: 0",
                "CardinalityUpperIsAtLeastOne|Invalid upper attribute: 0"), null);
    }

    @Test
    void testStaticNavigationGetterCannotBeEmpty() throws Exception {
        logger.info("Testing constraint: StaticNavigationGetterCannotBeEmpty");

        TransferObjectType transferTarget = newTransferObjectTypeBuilder().withName("transferTarget").build();
        EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
        mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
        transferTarget.setMapping(newMappingBuilder().withTarget(mapping).build());

        StaticNavigation staticNavigation = newStaticNavigationBuilder().withName("navigation")
                .withGetterExpression("")
                .withTarget(transferTarget).build();

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(mapping, numeric);
        
        Model m = newModelBuilder().withName("M")
                .withElements(ImmutableList.of(staticNavigation, transferTarget, mapping, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "StaticNavigationGetterCannotBeEmpty|Getter expression of static navigation: navigation cannot be empty."), null);
    }

    // relationFeature.evl
    @Test
    void testInheritedNamesAndOwnRelationNameAreUnique() throws Exception {
        logger.info("Testing constraint: InheritedNamesAndOwnRelationNameAreUnique");

        EntityType target1 = newEntityTypeBuilder().withName("target1").build();
        target1.setMapping(newMappingBuilder().withTarget(target1).build());
        EntityType target2 = newEntityTypeBuilder().withName("target2").build();
        target2.setMapping(newMappingBuilder().withTarget(target2).build());
        EntityType target3 = newEntityTypeBuilder().withName("target3").build();
        target3.setMapping(newMappingBuilder().withTarget(target3).build());
        EntityType target4 = newEntityTypeBuilder().withName("target4").build();
        target4.setMapping(newMappingBuilder().withTarget(target4).build());

        OneWayRelationMember r1 = newOneWayRelationMemberBuilder().withName("relation1")
                .withTarget(target1).build();
        r1.setBinding(r1);

        EntityType grandParent = newEntityTypeBuilder().withName("grandParent").withRelations(r1).build();
        grandParent.setMapping(newMappingBuilder().withTarget(grandParent).build());

        OneWayRelationMember r2 = newOneWayRelationMemberBuilder().withName("Relation2")
                .withTarget(target2).build();
        r2.setBinding(r2);

        EntityType parent = newEntityTypeBuilder().withName("parent").withRelations(r2).build();
        parent.setMapping(newMappingBuilder().withTarget(parent).build());

        OneWayRelationMember r3 = newOneWayRelationMemberBuilder().withName("relation1")
                .withTarget(target3).build();
        r3.setBinding(r3);

        OneWayRelationMember r4 = newOneWayRelationMemberBuilder().withName("Relation2")
                .withTarget(target4).build();
        r4.setBinding(r4);

        EntityType child = newEntityTypeBuilder().withName("child").withRelations(ImmutableList.of(r3, r4)).build();
        child.setMapping(newMappingBuilder().withTarget(child).build());

        child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());
        parent.getGeneralizations().add(newGeneralizationBuilder().withTarget(grandParent).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(target1, numeric);
        decorateWithIdAttribute(target2, numeric);
        decorateWithIdAttribute(target3, numeric);
        decorateWithIdAttribute(target4, numeric);
        decorateWithIdAttribute(grandParent, numeric);
        
        Model m = newModelBuilder().withName("M")
                .withElements(ImmutableList.of(grandParent, parent, child, target1, target2, target3, target4, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(
                ImmutableList.of(
                        "InheritedNamesAndOwnRelationNameAreUnique|"
                                + "Relation: child.relation1 has the same name as inherited content(s)",
                        "InheritedNamesAndOwnRelationNameAreUnique|"
                                + "Relation: child.Relation2 has the same name as inherited content(s)"), null);
    }

    @Test
    void testRelationOfEntityTypeTargetsEntityType() throws Exception {
        logger.info("Testing constraint: RelationOfEntityTypeTargetsEntityType");
        logger.info("Testing constraint: RelationOfTransferObjectTypeTargetsTransferObjectType");

        EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
        mapping.setMapping(newMappingBuilder().withTarget(mapping).build());

        TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(mapping).build());

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
                .withTarget(target).build();
        relation.setBinding(relation);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
        
        OneWayRelationMember relation2 = newOneWayRelationMemberBuilder().withName("relation").withMemberType(MemberType.TRANSIENT)
                .withRelationKind(RelationKind.AGGREGATION).withTarget(entityType).build();
        target.getRelations().add(relation2);

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        decorateWithIdAttribute(mapping, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target, mapping, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of("RelationOfEntityTypeTargetsEntityType|"
                + "Target of relation: relation must be entity type, because its container is entity type."), null);
    }

    @Test
    void testReverseCascadeDeleteCardinalityIsValid() throws Exception {
        logger.info("Testing constraint: ReverseCascadeDeleteCardinalityIsValid");

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
                .withTarget(target).withReverseCascadeDelete(true)
                .withUpper(2).build();
        relation.setBinding(relation);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        decorateWithIdAttribute(target, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of("ReverseCascadeDeleteCardinalityIsValid|"
                + "Cascade delete behavior only allowed on endpoints if their upper cardinality is 1: relation"), null);
    }

    @Test
    void testReverseCascadeDeleteContainerIsValid() throws Exception {
        logger.info("Testing constraint: ReverseCascadeDeleteContainerIsValid");

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
                .withMemberType(MemberType.TRANSIENT).withReverseCascadeDelete(true)
                .withRelationKind(RelationKind.AGGREGATION)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withLower(0).withUpper(1)
                .withTarget(target).build();

        TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
                .withRelations(relation).build();
        transferObjectType.setMapping(newMappingBuilder().withTarget(target).build());

        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(target, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, target, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of("ReverseCascadeDeleteContainerIsValid|"
                + "Relation feature: relation (in: transferObjectType) cannot be reverse cascade delete, because container is transfer object type and not entity type."), null);
    }

    // oneWayRelationMember.evl: kind = property
    @Test
    void testNotReverseCascadeDeleteIfDerived() throws Exception {
        logger.info("Testing constraint: NotReverseCascadeDeleteIfDerived");

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
                .withMemberType(MemberType.DERIVED).withReverseCascadeDelete(true)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withLower(0).withUpper(1)
                .withGetterExpression("get").withTarget(target).build();
        relation.setBinding(relation);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        decorateWithIdAttribute(target, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of(
                "NotReverseCascadeDeleteIfDerived|Derived relation: relation (in: entityType) cannot be reverse cascade delete."), null);
    }

    @Test
    void testNotCompositionIfDerived() throws Exception {
        logger.info("Testing constraint: NotCompositionIfDerived");

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.COMPOSITION).withDeleteable(false).withUpdateable(false).withGetterExpression("get")
                .withTarget(target).build();
        relation.setBinding(relation);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        decorateWithIdAttribute(target, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of(
                "NotCompositionIfDerived|Derived one way relation: relation (in: entityType) cannot be composition."), null);
    }

    @Test
    void testGetterIsNotEmptyIfDerived() throws Exception {
        logger.info("Testing constraint: GetterIsNotEmptyIfDerived");

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
                .withMemberType(MemberType.DERIVED)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(target).build();
        relation.setBinding(relation);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        decorateWithIdAttribute(target, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of("GetterIsNotEmptyIfDerived|"
                + "Getter of derived one way relation: relation (in: entityType) cannot be empty."), null);
    }

    @Test
    void testBindingIsSelfIfDerivedAndOwnerIsEntityType() throws Exception {
        logger.info("Testing critique: BindingIsSelfIfDerivedAndOwnerIsEntityType");

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
                .withMemberType(MemberType.DERIVED)
                .withGetterExpression("exp").withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(target).build();

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(target, numeric);
        decorateWithIdAttribute(entityType, numeric);
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(Collections.emptyList(), ImmutableList.of("BindingIsSelfIfDerivedAndOwnerIsEntityType|"
                + "Derived one way relation: relation (in entity type: entityType) must bind itself.",
                "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    @Test
    void testBindingIsSelfIfStoredAndOwnerIsEntityType() throws Exception {
        logger.info("Testing constraint: BindingIsSelfIfStoredAndOwnerIsEntityType");

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
                .withMemberType(MemberType.STORED)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(target).build();

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        decorateWithIdAttribute(target, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(Collections.emptyList(),
                ImmutableList.of("BindingIsSelfIfStored|Stored one way relation: relation (in entity type: entityType) must bind itself.",
                        "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    // oneWayRelationMember.evl: kind = bound
    @Test
    void testBindingIsSetIfBound() throws Exception {
        logger.info("Testing constraint: BindingIsSetIfBound");

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember bound = newOneWayRelationMemberBuilder().withName("bound")
                .withMemberType(MemberType.MAPPED)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(target).build();

        TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
                .withRelations(bound).build();
        transferObjectType.setMapping(newMappingBuilder().withTarget(target).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(target, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, target, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(
                ImmutableList.of("BindingIsSetIfMapped|Binding of mapped one way relation: bound (in: transferObjectType) must be set."), null);
    }

    @Test
    void testContainerHasMappingIfTypeIsBoundOneWayRelationMember() throws Exception {
        logger.info("Testing constraint: ContainerHasMappingIfTypeIsBound");

        TransferObjectType transferObject = newTransferObjectTypeBuilder().withName("transferObject").build();
        EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());
        OneWayRelationMember binding = newOneWayRelationMemberBuilder().withName("binding")
                .withMemberType(MemberType.STORED)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(target).build();
        binding.setBinding(binding);

        entityType.getRelations().add(binding);

        OneWayRelationMember bound = newOneWayRelationMemberBuilder().withName("bound")
                .withMemberType(MemberType.MAPPED)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(target).build();

        bound.setBinding(binding);

        transferObject.getRelations().add(bound);
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        decorateWithIdAttribute(target, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObject, entityType, target, numeric))
                .build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of(
                "ContainerHasMappingIfMapped|Container of mapped one way relation: bound (in: transferObject) must have mapping.",
                "AggregationIfContainerIsUnmapped|Unmapped transfer object type: transferObject can only have aggregation kind relations. bound is not aggregation."), null);
    }

    @Test
    void testBindingIsValid() throws Exception {
        logger.info("Testing constraint: BindingIsValid");

        TransferObjectType transferObject = newTransferObjectTypeBuilder().withName("transferObject").build();
        EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
        transferObject.setMapping(newMappingBuilder().withTarget(entityType).build());

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());
        OneWayRelationMember binding = newOneWayRelationMemberBuilder().withName("binding")
                .withMemberType(MemberType.STORED)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(target).build();
        binding.setBinding(binding);

        OneWayRelationMember binding2 = newOneWayRelationMemberBuilder().withName("binding2")
                .withMemberType(MemberType.STORED)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(target).build();
        binding2.setBinding(binding2);
        entityType.getRelations().add(binding2);
        
        EntityType wrongTarget = newEntityTypeBuilder().withName("wrongTarget").build();
        wrongTarget.setMapping(newMappingBuilder().withTarget(wrongTarget).build());
        wrongTarget.getRelations().add(binding);

        OneWayRelationMember bound = newOneWayRelationMemberBuilder().withName("bound")
                .withMemberType(MemberType.MAPPED)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(target).build();
        
        OneWayRelationMember bound2 = newOneWayRelationMemberBuilder().withName("bound2")
                .withMemberType(MemberType.MAPPED)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(target).build();
        
        OneWayRelationMember bound3 = newOneWayRelationMemberBuilder().withName("bound3")
                .withMemberType(MemberType.MAPPED)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(target).build();

        transferObject.getRelations().add(bound);
        bound.setBinding(binding);
        transferObject.getRelations().add(bound2);
        bound2.setBinding(binding2);
        transferObject.getRelations().add(bound3);
        bound3.setBinding(binding2);

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        decorateWithIdAttribute(target, numeric);
        decorateWithIdAttribute(wrongTarget, numeric);
        
        Model m = newModelBuilder().withName("M")
                .withElements(ImmutableList.of(transferObject, entityType, target, wrongTarget, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of("BindingIsValid|Binding of one way relation: bound (in: transferObject) must match the container's mapping.",
                "BindingIsNotMappedByOtherMappedRelation|Binding: binding2 (in: entityType) of mapped one way relation: bound2 (in: transferObject) is mapped by other mapped relations.",
                "BindingIsNotMappedByOtherMappedRelation|Binding: binding2 (in: entityType) of mapped one way relation: bound3 (in: transferObject) is mapped by other mapped relations."), null);
    }

    @Test
    void testBindingTargetIsValid() throws Exception {
        logger.info("Testing constraint: BindingTargetIsValid");

        TransferObjectType transferObject = newTransferObjectTypeBuilder().withName("transferObject").build();
        EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
        transferObject.setMapping(newMappingBuilder().withTarget(entityType).build());

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());
        OneWayRelationMember binding = newOneWayRelationMemberBuilder().withName("binding")
                .withMemberType(MemberType.STORED)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(target).build();
        binding.setBinding(binding);

        entityType.getRelations().add(binding);

        EntityType wrongTarget = newEntityTypeBuilder().withName("wrongTarget").build();
        wrongTarget.setMapping(newMappingBuilder().withTarget(wrongTarget).build());

        OneWayRelationMember bound = newOneWayRelationMemberBuilder().withName("bound")
                .withMemberType(MemberType.MAPPED)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(wrongTarget).build();

        transferObject.getRelations().add(bound);
        bound.setBinding(binding);

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        decorateWithIdAttribute(target, numeric);
        decorateWithIdAttribute(wrongTarget, numeric);
        
        Model m = newModelBuilder().withName("M")
                .withElements(ImmutableList.of(transferObject, entityType, target, wrongTarget, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of(
                "BindingTargetIsValid|Binding of one way relation: bound (in: transferObject) must reference the type of or supertype of the mapping of the relation's target."), null);
    }

    @Test
    void testCardinalityMatchesBindingCardinality() throws Exception {
        logger.info("Testing constraint: CardinalityMatchesBindingCardinality");

        TransferObjectType transferObject = newTransferObjectTypeBuilder().withName("transferObject").build();
        EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
        transferObject.setMapping(newMappingBuilder().withTarget(entityType).build());

        TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();
        EntityType targetMapping = newEntityTypeBuilder().withName("targetMapping").build();
        targetMapping.setMapping(newMappingBuilder().withTarget(targetMapping).build());
        target.setMapping(newMappingBuilder().withTarget(targetMapping).build());

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("bound")
                .withMemberType(MemberType.STORED)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(targetMapping).build();

        OneWayRelationMember transferRelation = newOneWayRelationMemberBuilder().withName("binding")
                .withMemberType(MemberType.MAPPED)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withUpper(6)
                .withLower(2)
                .withTarget(target).build();

        transferObject.getRelations().add(transferRelation);
        transferRelation.setBinding(relation);
        entityType.getRelations().add(relation);
        relation.setBinding(relation);

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        decorateWithIdAttribute(targetMapping, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObject, entityType, target, targetMapping, numeric))
                .build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of(
                "CardinalityMatchesBindingCardinality|Cardinality of mapped one way relation: binding (in: transferObject) must match the cardinality of its binding."), null);
    }

    @Test
    void testContainerIsNotEntityTypeIfBound() throws Exception {
        logger.info("Testing constraint: ContainerIsNotEntityTypeIfBound");

        EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());
        OneWayRelationMember binding = newOneWayRelationMemberBuilder().withName("binding")
                .withMemberType(MemberType.STORED)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(target).build();
        binding.setBinding(binding);

        entityType.getRelations().add(binding);

        OneWayRelationMember bound = newOneWayRelationMemberBuilder().withName("bound")
                .withMemberType(MemberType.MAPPED)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(target).build();

        entityType.getRelations().add(bound);
        bound.setBinding(binding);

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        decorateWithIdAttribute(target, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of(
                "ContainerIsNotEntityTypeIfMapped|One way relation: bound (in entity type: entityType) cannot be mapped."), null);
    }

    @Test
    void testNotContainmentAndNotReverseCascadeDelete() throws Exception {
        logger.info("Testing constraint: NotContainmentAndNotReverseCascadeDelete");

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
                .withMemberType(MemberType.STORED).withReverseCascadeDelete(true)
                .withRelationKind(RelationKind.COMPOSITION).withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withGetterExpression("get").withTarget(target)
                .withLower(0).withUpper(1)
                .build();
        relation.setBinding(relation);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        decorateWithIdAttribute(target, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of(
                "NotContainmentAndNotReverseCascadeDelete|Reverse cascade delete one way relation: relation (in: entityType) cannot be containment."), null);
    }
    
    // twoWayRelationMember.evl
    @Test
    void testPartnerIsNotSelf() throws Exception {
        logger.info("Testing constraint: PartnerIsNotSelf");

        EntityType thisType = newEntityTypeBuilder().withName("this").build();
        thisType.setMapping(newMappingBuilder().withTarget(thisType).build());

        EntityType thatType = newEntityTypeBuilder().withName("that").build();
        thatType.setMapping(newMappingBuilder().withTarget(thatType).build());

        TwoWayRelationMember thisRelation = newTwoWayRelationMemberBuilder().withName("thisRelation")
                .withTarget(thatType).build();

        thisType.getRelations().add(thisRelation);

        thisRelation.setPartner(thisRelation);

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(thisType, numeric);
        decorateWithIdAttribute(thatType, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(thisType, thatType, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(
                ImmutableList.of("PartnerIsNotSelf|Self partner relation found: thisRelation",
                        "ValidPartnerType|Invalid partner relation: thisRelation of relation: thisRelation"), null);
    }

    @Test
    void testValidPartnerRelations() throws Exception {
        logger.info("Testing constraint: ValidPartnerRelations");

        EntityType thisType = newEntityTypeBuilder().withName("this").build();
        thisType.setMapping(newMappingBuilder().withTarget(thisType).build());

        EntityType thatType = newEntityTypeBuilder().withName("that").build();
        thatType.setMapping(newMappingBuilder().withTarget(thatType).build());

        TwoWayRelationMember thisRelation = newTwoWayRelationMemberBuilder().withName("thisRelation")
                .withTarget(thatType).build();

        TwoWayRelationMember thatRelation = newTwoWayRelationMemberBuilder().withName("thatRelation")
                .withTarget(thisType).build();

        TwoWayRelationMember otherRelation = newTwoWayRelationMemberBuilder().withName("otherRelation")
                .withTarget(thatType).build();

        thisType.getRelations().add(thisRelation);
        thisType.getRelations().add(otherRelation);
        thatType.getRelations().add(thatRelation);

        thisRelation.setPartner(thatRelation);
        thatRelation.setPartner(otherRelation);
        otherRelation.setPartner(thisRelation);

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(thisType, numeric);
        decorateWithIdAttribute(thatType, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(thisType, thatType, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(
                ImmutableList.of("ValidPartnerRelations|Opposite partner relation of thatRelation must be thisRelation",
                        "ValidPartnerRelations|Opposite partner relation of thisRelation must be otherRelation",
                        "ValidPartnerType|Invalid partner relation: thisRelation of relation: otherRelation",
                        "ValidPartnerRelations|Opposite partner relation of otherRelation must be thatRelation"), null);
    }

    @Test
    void testValidPartnerType() throws Exception {
        logger.info("Testing constraint: ValidPartnerType");

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        
        EntityType thisType = newEntityTypeBuilder().withName("this").build();
        thisType.setMapping(newMappingBuilder().withTarget(thisType).build());
        decorateWithIdAttribute(thisType, numeric);
        EntityType thatType = newEntityTypeBuilder().withName("that").build();
        thatType.setMapping(newMappingBuilder().withTarget(thatType).build());
        decorateWithIdAttribute(thatType, numeric);
        EntityType otherType = newEntityTypeBuilder().withName("other").build();
        otherType.setMapping(newMappingBuilder().withTarget(otherType).build());
        decorateWithIdAttribute(otherType, numeric);
        TwoWayRelationMember thisRelation = newTwoWayRelationMemberBuilder().withName("thisRelation")
                .withTarget(otherType).build();

        TwoWayRelationMember thatRelation = newTwoWayRelationMemberBuilder().withName("thatRelation")
                .withTarget(thisType).build();

        thisType.getRelations().add(thisRelation);
        thatType.getRelations().add(thatRelation);

        thisRelation.setPartner(thatRelation);
        thatRelation.setPartner(thisRelation);

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(thisType, thatType, otherType, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(
                ImmutableList.of("ValidPartnerType|Invalid partner relation: thisRelation of relation: thatRelation",
                        "ValidPartnerType|Invalid partner relation: thatRelation of relation: thisRelation"), null);
    }

    @Test
    void testAtLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound() throws Exception {
        logger.info("Testing critique: AtLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound");

        EntityType thisType = newEntityTypeBuilder().withName("this").build();
        thisType.setMapping(newMappingBuilder().withTarget(thisType).build());

        EntityType thatType = newEntityTypeBuilder().withName("that").build();
        thatType.setMapping(newMappingBuilder().withTarget(thatType).build());

        TwoWayRelationMember thisRelation = newTwoWayRelationMemberBuilder().withName("thisRelation")
                .withTarget(thatType).withLower(2).withUpper(-1)
                .build();

        TwoWayRelationMember thatRelation = newTwoWayRelationMemberBuilder().withName("thatRelation")
                .withTarget(thisType).withLower(2).withUpper(-1)
                .build();

        thisType.getRelations().add(thisRelation);
        thatType.getRelations().add(thatRelation);

        thisRelation.setPartner(thatRelation);
        thatRelation.setPartner(thisRelation);

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(thisType, numeric);
        decorateWithIdAttribute(thatType, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(thisType, thatType, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(Collections.emptyList(), ImmutableList.of(
                "AtLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound|"
                        + "At least one reference of a bidirectional association should have lower bound with zero: thisRelation or thatRelation",
                "AtLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound|"
                        + "At least one reference of a bidirectional association should have lower bound with zero: thatRelation or thisRelation",
                "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    @Test
    void testTwoWayRelationContainerIsEntityType() throws Exception {
        logger.info("Testing constraint: TwoWayRelationContainerIsEntityType");

        EntityType thisType = newEntityTypeBuilder().withName("this").build();
        thisType.setMapping(newMappingBuilder().withTarget(thisType).build());

        TransferObjectType thatType = newTransferObjectTypeBuilder().withName("that").build();

        TwoWayRelationMember thisRelation = newTwoWayRelationMemberBuilder().withName("thisRelation")
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(thatType).build();

        TwoWayRelationMember thatRelation = newTwoWayRelationMemberBuilder().withName("thatRelation")
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withTarget(thisType).build();

        EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
        mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
        thatType.setMapping(newMappingBuilder().withTarget(mapping).build());

        thisType.getRelations().add(thisRelation);
        thatType.getRelations().add(thatRelation);

        thisRelation.setPartner(thatRelation);
        thatRelation.setPartner(thisRelation);

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(thisType, numeric);
        decorateWithIdAttribute(mapping, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(thisType, thatType, mapping, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of(
                "TwoWayRelationContainerIsEntityType|Container of bidirectional association: thatRelation must be entity type",
                "RelationOfEntityTypeTargetsEntityType|"
                + "Target of relation: thisRelation must be entity type, because its container is entity type."), null);
    }
    
    @Test
    void testTwoWayRelationIsNotComposition() throws Exception {
        logger.info("Testing constraint: TwoWayRelationIsNotComposition");

        EntityType e1 = newEntityTypeBuilder().withName("e1").build();
        e1.setMapping(newMappingBuilder().withTarget(e1).build());
        EntityType e2 = newEntityTypeBuilder().withName("e2").build();
        e2.setMapping(newMappingBuilder().withTarget(e2).build());

        TwoWayRelationMember r1 = newTwoWayRelationMemberBuilder().withName("thisRelation")
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withRelationKind(RelationKind.COMPOSITION)
                .withLower(0).withUpper(1)
                .withTarget(e2).build();

        TwoWayRelationMember r2 = newTwoWayRelationMemberBuilder().withName("thatRelation")
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withLower(0).withUpper(1)
                .withTarget(e1).build();
        
        r1.setPartner(r2);
        r2.setPartner(r1);
        
        e1.getRelations().add(r1);
        e2.getRelations().add(r2);

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(e1, numeric);
        decorateWithIdAttribute(e2, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(e1, e2, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of("TwoWayRelationIsNotComposition|Bidirectional association: thisRelation(in: e1) cannot be composition."), null);
    }
    
    @Test
    void testAggregationOnBothSidesAreNotAllowed() throws Exception {
        logger.info("Testing constraint: AggregationOnBothSidesAreNotAllowed");

        EntityType thisType = newEntityTypeBuilder().withName("this").build();
        thisType.setMapping(newMappingBuilder().withTarget(thisType).build());

        EntityType thatType = newEntityTypeBuilder().withName("that").build();
        thatType.setMapping(newMappingBuilder().withTarget(thatType).build());

        TwoWayRelationMember thisRelation = newTwoWayRelationMemberBuilder().withName("thisRelation")
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withRelationKind(RelationKind.AGGREGATION)
                .withTarget(thatType).build();

        TwoWayRelationMember thatRelation = newTwoWayRelationMemberBuilder().withName("thatRelation")
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withRelationKind(RelationKind.AGGREGATION)
                .withTarget(thisType).build();

        thisType.getRelations().add(thisRelation);
        thatType.getRelations().add(thatRelation);

        thisRelation.setPartner(thatRelation);
        thatRelation.setPartner(thisRelation);

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(thisType, numeric);
        decorateWithIdAttribute(thatType, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(thisType, thatType, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of(
                "AggregationOnBothSidesAreNotAllowed|Partner of bidirectional association: thatRelation(in: that) cannot be aggregation.",
                "AggregationOnBothSidesAreNotAllowed|Partner of bidirectional association: thisRelation(in: this) cannot be aggregation."), null);
    }

    // entitySequence.evl
    @Test
    void testInheritedAndOwnSequenceNameIsUniqueInEntityType() throws Exception {
        logger.info("Testing constraint: InheritedAndOwnSequenceNameIsUniqueInEntityType");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
        DataMember property1 = newDataMemberBuilder().withName("member1").withDataType(str).withIdentifier(true)
                .build();
        property1.setBinding(property1);

        EntityType parent1 = newEntityTypeBuilder().withName("parent1").withAttributes(property1).build();
        parent1.setMapping(newMappingBuilder().withTarget(parent1).build());

        EntitySequence sequence1 = newEntitySequenceBuilder().withName("sequence1").build();
        EntityType parent2 = newEntityTypeBuilder().withName("parent2").withSequences(sequence1).build();
        parent2.setMapping(newMappingBuilder().withTarget(parent2).build());

        Generalization gen1 = newGeneralizationBuilder().withTarget(parent1).build();
        Generalization gen2 = newGeneralizationBuilder().withTarget(parent2).build();

        EntitySequence sequence2 = newEntitySequenceBuilder().withName("Member1").build();
        EntityType entityType = newEntityTypeBuilder().withName("entityType")
                .withGeneralizations(ImmutableList.of(gen1, gen2)).withSequences(sequence2).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(parent1, numeric);
        decorateWithIdAttribute(parent2, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, parent1, parent2, str, numeric))
                .build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("InheritedAndOwnSequenceNameIsUniqueInEntityType|"
                + "Entity sequence: entityType.Member1 has the same name as inherited content(s)"), null);
    }

    // sequence.evl
    @Test
    void testValidInitialValue() throws Exception {
        logger.info("Testing constraint: ValidInitialValue");

        EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        EntitySequence sequence = newEntitySequenceBuilder().withName("sequence").withInitialValue(-5).build();

        entityType.getSequences().add(sequence);
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(
                ImmutableList.of(
                        "ValidInitialValue|Initial value of sequence: sequence must be greater than or equal to zero"), null);
    }

    @Test
    void testValidIncrement() throws Exception {
        logger.info("Testing constraint: ValidIncrement");

        EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        EntitySequence sequence = newEntitySequenceBuilder().withName("sequence").withIncrement(0).build();

        entityType.getSequences().add(sequence);

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("ValidIncrement|Increment of sequence: sequence must be greater than zero"), null);
    }

    @Test
    void testValidMaximumValue() throws Exception {
        logger.info("Testing constraint: ValidMaximumValue");

        EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        EntitySequence sequence = newEntitySequenceBuilder().withName("sequence").withInitialValue(2).withIncrement(5)
                .withMaximumValue(6).build();

        EntitySequence sequence2 = newEntitySequenceBuilder().withName("sequence2").withInitialValue(2).withIncrement(5)
                .build();

        entityType.getSequences().add(sequence);
        entityType.getSequences().add(sequence2);

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(entityType, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "ValidMaximumValue|Maximum value of sequence: sequence must be greater than or equal to the sum of initial value and increment"), null);
    }

    // constraint.evl
    @Test
    void testInheritedAndOwnConstraintNameIsUniqueInEntityType() throws Exception {
        logger.info("Testing constraint: InheritedAndOwnConstraintNameIsUniqueInEntityType");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
        DataMember property1 = newDataMemberBuilder().withName("member").withDataType(str).build();
        property1.setBinding(property1);

        EntityType parent1 = newEntityTypeBuilder().withName("parent1").withAttributes(property1).build();
        parent1.setMapping(newMappingBuilder().withTarget(parent1).build());

        InvariantConstraint constraint1 = newInvariantConstraintBuilder().withName("constraint").withExpression("")
                .build();
        EntityType parent2 = newEntityTypeBuilder().withName("parent2").withConstraints(constraint1).build();
        parent2.setMapping(newMappingBuilder().withTarget(parent2).build());

        Generalization gen1 = newGeneralizationBuilder().withTarget(parent1).build();
        Generalization gen2 = newGeneralizationBuilder().withTarget(parent2).build();

        InvariantConstraint constraint2 = newInvariantConstraintBuilder().withName("member").withExpression("").build();
        EntityType entityType = newEntityTypeBuilder().withName("entityType")
                .withGeneralizations(ImmutableList.of(gen1, gen2)).withConstraints(constraint2).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(parent1, numeric);
        decorateWithIdAttribute(parent2, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, parent1, parent2, str, numeric))
                .build();

        esmModel.addContent(m);
        runEpsilon(
                ImmutableList.of("InheritedAndOwnConstraintNameIsUniqueInEntityType|"
                        + "Constraint: entityType.member has the same name as inherited content(s)"), null);
    }

    // transferObjectType.evl
    @Test
    void testTransferObjectTypeNamesAreUnique() throws Exception {
        logger.info("Testing critique: TransferObjectTypeNamesAreUnique");

        TransferObjectType to1 = newTransferObjectTypeBuilder().withName("to").build();
        TransferObjectType to2 = newTransferObjectTypeBuilder().withName("to").build();

        Package p1 = newPackageBuilder().withName("pkg1").withElements(to1).build();
        Package p2 = newPackageBuilder().withName("pkg2").withElements(to2).build();

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(p1, p2)).build();

        esmModel.addContent(m);
        runEpsilon(Collections.emptyList(),
                ImmutableList.of("TransferObjectTypeNamesAreUnique|There are two or more transfer object types of the same name: to",
                        "TransferObjectTypeNamesAreUnique|There are two or more transfer object types of the same name: to",
                        "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    @Test
    void testOperationInheritanceInEntityType() throws Exception {
        logger.info("Testing constraint: InheritedStaticOperationParametersAreValid,"
                + "InheritedNonStaticOperationParametersAreValid,"
                + "InheritedStaticAndNonStaticOperationNamesAreUnique,"
                + "NeedToOverrideMultipleNonStaticOperationImplementations,"
                + "NeedToOverrideMultipleStaticOperationImplementations");

        TransferObjectType targetType = newTransferObjectTypeBuilder()
                .withName("targetType")
                .build();
        
        Operation static1 = newOperationBuilder().withName("static")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();

        Operation static2 = newOperationBuilder().withName("static")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withOutput(newParameterBuilder().withName("output").withTarget(targetType).build())
                .build();
        
        Operation operation1 = newOperationBuilder().withName("operation")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();

        Operation operation2 = newOperationBuilder().withName("operation")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withOutput(newParameterBuilder().withName("output").withTarget(targetType).build())
                .build();
        
        Operation static3 = newOperationBuilder().withName("unique")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withOutput(newParameterBuilder().withName("output").withTarget(targetType).build())
                .build();
        
        Operation operation3 = newOperationBuilder().withName("unique")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();
        
        Operation staticToOverride1 = newOperationBuilder().withName("staticToOverride")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();

        Operation staticToOverride2 = newOperationBuilder().withName("staticToOverride")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withInput(newParameterBuilder().withName("output").withTarget(targetType).build())
                .build();
        
        Operation operationToOverride1 = newOperationBuilder().withName("operationToOverride")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();

        Operation operationToOverride2 = newOperationBuilder().withName("operationToOverride")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();
        
        Operation directOperation1 = newOperationBuilder().withName("direct")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();

        Operation directOperation2 = newOperationBuilder().withName("direct")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();
        
        Operation staticDirect1 = newOperationBuilder().withName("staticDirect")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();

        Operation staticDirect2 = newOperationBuilder().withName("staticDirect")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();

        EntityType grandParent2 = newEntityTypeBuilder().withName("grandParent2").withOperations(ImmutableList.of(static1,operation1,static3,staticToOverride1,operationToOverride1)).build();
        grandParent2.setMapping(newMappingBuilder().withTarget(grandParent2).build());
        
        EntityType grandParent1 = newEntityTypeBuilder().withName("grandParent1").withOperations(ImmutableList.of(directOperation1,staticDirect1)).build();
        grandParent1.setMapping(newMappingBuilder().withTarget(grandParent1).build());
        
        EntityType parent1 = newEntityTypeBuilder().withName("parent1").withOperations(ImmutableList.of(directOperation2,staticDirect2)).build();
        parent1.setMapping(newMappingBuilder().withTarget(parent1).build());
        parent1.getGeneralizations().add(newGeneralizationBuilder().withTarget(grandParent1).build());
        
        EntityType parent2 = newEntityTypeBuilder().withName("parent2").build();
        parent2.setMapping(newMappingBuilder().withTarget(parent2).build());
        parent2.getGeneralizations().add(newGeneralizationBuilder().withTarget(grandParent2).build());
        
        EntityType parent3 = newEntityTypeBuilder().withName("parent3").withOperations(ImmutableList.of(static2,operation2,operation3,staticToOverride2,operationToOverride2)).build();
        parent3.setMapping(newMappingBuilder().withTarget(parent3).build());
        
        EntityType child1 = newEntityTypeBuilder().withName("child1").build();
        child1.setMapping(newMappingBuilder().withTarget(child1).build());
        child1.getGeneralizations().addAll(ImmutableList.of(
                newGeneralizationBuilder().withTarget(parent1).build()));

        EntityType child2 = newEntityTypeBuilder().withName("child2").build();
        child2.setMapping(newMappingBuilder().withTarget(child2).build());
        child2.getGeneralizations().addAll(ImmutableList.of(
                newGeneralizationBuilder().withTarget(parent2).build(),
                newGeneralizationBuilder().withTarget(parent3).build()));
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(grandParent1, numeric);
        decorateWithIdAttribute(grandParent2, numeric);
        decorateWithIdAttribute(parent3, numeric);
        
        Model m = newModelBuilder().withName("M")
                .withElements(ImmutableList.of(child1, child2, grandParent1, grandParent2, parent1, parent2, parent3, targetType, numeric))
                .build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("InheritedStaticOperationParametersAreValid|Inherited static operations of child2 must have the same parameters.",
                "InheritedNonStaticOperationParametersAreValid|Inherited operations of child2 must have the same parameters.",
                "InheritedStaticAndNonStaticOperationNamesAreUnique|child2 is inheriting static and non static operations of the same name.",
                "NeedToOverrideMultipleNonStaticOperationImplementations|Operations in child2 must be implemented, because more than one implementations of the same operations are inherited: operationToOverride, operation",
                "NeedToOverrideMultipleStaticOperationImplementations|Static operations in child2 must be implemented, because more than one implementations of the same operations are inherited"), null);
    }

    @Test
    void testOperationInheritanceInTransferObjectType() throws Exception {
        logger.info("Testing constraint: InheritedStaticOperationParametersAreValid, "
                + "InheritedNonStaticOperationParametersAreValid, "
                + "InheritedStaticAndNonStaticOperationNamesAreUnique, "
                + "NeedToOverrideMultipleNonStaticOperationImplementations, "
                + "NeedToOverrideMultipleStaticOperationImplementations, "
                + "MappedOperationShouldNotHaveImplementation, "
                + "MappedOperationIsValid");

        TransferObjectType targetType = newTransferObjectTypeBuilder()
                .withName("targetType")
                .build();
        
        Operation static1 = newOperationBuilder().withName("static")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withBody("")
                .withCustomImplementation(true)
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();

        Operation static2 = newOperationBuilder().withName("static")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withBody("")
                .withCustomImplementation(true)
                .withOutput(newParameterBuilder().withName("output").withTarget(targetType).build())
                .build();
        
        Operation operation1 = newOperationBuilder().withName("operation")
                .withOperationType(OperationType.MAPPED)
                .withBody("")
                .withCustomImplementation(false)
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();
        
        Operation operation1binding = newOperationBuilder().withName("operation1binding")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withBody("")
                .withCustomImplementation(true)
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();
        
        operation1.setBinding(operation1binding.getFQName());
        
        Operation operation2 = newOperationBuilder().withName("operation")
                .withOperationType(OperationType.MAPPED)
                .withBody("")
                .withCustomImplementation(false)
                .withOutput(newParameterBuilder().withName("output").withTarget(targetType).build())
                .build();
        
        Operation operation2binding = newOperationBuilder().withName("operation2binding")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withBody("")
                .withCustomImplementation(true)
                .withOutput(newParameterBuilder().withName("output").withTarget(targetType).build())
                .build();
        
        operation2.setBinding(operation2binding.getFQName());
        
        Operation static3 = newOperationBuilder().withName("unique")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withBody("")
                .withCustomImplementation(true)
                .withOutput(newParameterBuilder().withName("output").withTarget(targetType).build())
                .build();
        
        Operation operation3 = newOperationBuilder().withName("unique")
                .withOperationType(OperationType.MAPPED)
                .withBody("")
                .withCustomImplementation(false)
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();
        
        Operation operation3binding = newOperationBuilder().withName("operation3binding")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withBody("")
                .withCustomImplementation(true)
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();
        
        operation3.setBinding(operation3binding.getFQName());
        
        Operation staticToOverride1 = newOperationBuilder().withName("staticToOverride")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withBody("")
                .withCustomImplementation(true)
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();

        Operation staticToOverride2 = newOperationBuilder().withName("staticToOverride")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withBody("")
                .withCustomImplementation(true)
                .withInput(newParameterBuilder().withName("output").withTarget(targetType).build())
                .build();
        
        Operation operationToOverride1 = newOperationBuilder().withName("operationToOverride")
                .withOperationType(OperationType.MAPPED)
                .withBody("")
                .withCustomImplementation(false)
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();
        
        Operation operationToOverride1binding = newOperationBuilder().withName("operationToOverride1binding")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withBody("")
                .withCustomImplementation(true)
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();
        
        operationToOverride1.setBinding(operationToOverride1binding.getFQName());

        Operation operationToOverride2 = newOperationBuilder().withName("operationToOverride")
                .withOperationType(OperationType.MAPPED)
                .withBody("")
                .withCustomImplementation(false)
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();
        
        Operation operationToOverride2binding = newOperationBuilder().withName("operationToOverride2binding")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withBody("")
                .withCustomImplementation(true)
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();
        
        operationToOverride2.setBinding(operationToOverride2binding.getFQName());
        
        Operation directOperation1 = newOperationBuilder().withName("direct")
                .withOperationType(OperationType.MAPPED)
                .withBody("//todo")
                .withCustomImplementation(false)
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();
        
        Operation directOperation1binding = newOperationBuilder().withName("directOperation1binding")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withBody("")
                .withCustomImplementation(true)
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();
        
        directOperation1.setBinding(directOperation1binding.getFQName());
        
        Operation directOperation2 = newOperationBuilder().withName("direct")
                .withOperationType(OperationType.MAPPED)
                .withBody("")
                .withCustomImplementation(true)
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();
        
        Operation directOperation2binding = newOperationBuilder().withName("directOperation2binding")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withBody("")
                .withCustomImplementation(true)
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();
        
        directOperation2.setBinding(directOperation2binding.getFQName());
        
        Operation staticDirect1 = newOperationBuilder().withName("staticDirect")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withBody("")
                .withCustomImplementation(true)
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();

        Operation staticDirect2 = newOperationBuilder().withName("staticDirect")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withBody("")
                .withCustomImplementation(true)
                .withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
                .build();

        EntityType grandParent2 = newEntityTypeBuilder().withName("grandParent2").withOperations(ImmutableList.of(operation1binding,operationToOverride1binding)).build();
        grandParent2.setMapping(newMappingBuilder().withTarget(grandParent2).build());
        
        EntityType grandParent1 = newEntityTypeBuilder().withName("grandParent1").withOperations(ImmutableList.of(directOperation1binding)).build();
        grandParent1.setMapping(newMappingBuilder().withTarget(grandParent1).build());
        
        EntityType parent1 = newEntityTypeBuilder().withName("parent1").withOperations(ImmutableList.of(directOperation2binding)).build();
        parent1.setMapping(newMappingBuilder().withTarget(parent1).build());
        parent1.getGeneralizations().add(newGeneralizationBuilder().withTarget(grandParent1).build());
        
        EntityType parent2 = newEntityTypeBuilder().withName("parent2").build();
        parent2.setMapping(newMappingBuilder().withTarget(parent2).build());
        parent2.getGeneralizations().add(newGeneralizationBuilder().withTarget(grandParent2).build());
        
        EntityType parent3 = newEntityTypeBuilder().withName("parent3").withOperations(ImmutableList.of(operation3binding,operation2binding,operationToOverride2binding)).build();
        parent3.setMapping(newMappingBuilder().withTarget(parent3).build());
        
        EntityType child1 = newEntityTypeBuilder().withName("child1").build();
        child1.setMapping(newMappingBuilder().withTarget(child1).build());
        child1.getGeneralizations().addAll(ImmutableList.of(
                newGeneralizationBuilder().withTarget(parent1).build()));

        EntityType child2 = newEntityTypeBuilder().withName("child2").build();
        child2.setMapping(newMappingBuilder().withTarget(child2).build());
        child2.getGeneralizations().addAll(ImmutableList.of(
                newGeneralizationBuilder().withTarget(parent2).build(),
                newGeneralizationBuilder().withTarget(parent3).build()));
        
        TransferObjectType grandParentTO2 = newTransferObjectTypeBuilder().withName("grandParentTO2").withOperations(ImmutableList.of(static1,operation1,static3,staticToOverride1,operationToOverride1)).build();
        grandParentTO2.setMapping(newMappingBuilder().withTarget(grandParent2).build());
        
        TransferObjectType grandParentTO1 = newTransferObjectTypeBuilder().withName("grandParentTO1").withOperations(ImmutableList.of(directOperation1,staticDirect1)).build();
        grandParentTO1.setMapping(newMappingBuilder().withTarget(grandParent1).build());
        
        TransferObjectType parentTO1 = newTransferObjectTypeBuilder().withName("parentTO1").withOperations(ImmutableList.of(directOperation2,staticDirect2)).build();
        parentTO1.setMapping(newMappingBuilder().withTarget(parent1).build());
        parentTO1.getGeneralizations().add(newGeneralizationBuilder().withTarget(grandParentTO1).build());
        
        TransferObjectType parentTO2 = newTransferObjectTypeBuilder().withName("parentTO2").build();
        parentTO2.setMapping(newMappingBuilder().withTarget(parent2).build());
        parentTO2.getGeneralizations().add(newGeneralizationBuilder().withTarget(grandParentTO2).build());
        
        TransferObjectType parentTO3 = newTransferObjectTypeBuilder().withName("parentTO3").withOperations(ImmutableList.of(static2,operation2,operation3,staticToOverride2,operationToOverride2)).build();
        parentTO3.setMapping(newMappingBuilder().withTarget(parent3).build());
        
        TransferObjectType childTO1 = newTransferObjectTypeBuilder().withName("childTO1").build();
        childTO1.setMapping(newMappingBuilder().withTarget(child1).build());
        childTO1.getGeneralizations().addAll(ImmutableList.of(
                newGeneralizationBuilder().withTarget(parentTO1).build()));

        TransferObjectType childTO2 = newTransferObjectTypeBuilder().withName("childTO2").build();
        childTO2.setMapping(newMappingBuilder().withTarget(child2).build());
        childTO2.getGeneralizations().addAll(ImmutableList.of(
                newGeneralizationBuilder().withTarget(parentTO2).build(),
                newGeneralizationBuilder().withTarget(parentTO3).build()));
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(grandParent1, numeric);
        decorateWithIdAttribute(grandParent2, numeric);
        decorateWithIdAttribute(parent3, numeric);
        
        Model m = newModelBuilder().withName("M")
                .withElements(ImmutableList.of(child1, child2, grandParent1, grandParent2, parent1, parent2, parent3, targetType,
                                            childTO1, childTO2, grandParentTO1, grandParentTO2, parentTO1, parentTO2, parentTO3, numeric))
                .build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("InheritedStaticOperationParametersAreValid|Inherited static operations of childTO2 must have the same parameters.",
                "InheritedNonStaticOperationParametersAreValid|Inherited operations of childTO2 must have the same parameters.",
                "InheritedStaticAndNonStaticOperationNamesAreUnique|childTO2 is inheriting static and non static operations of the same name.",
                "NeedToOverrideMultipleNonStaticOperationImplementations|Operations in childTO2 must be implemented, because more than one implementations of the same operations are inherited: operationToOverride, operation",
                "NeedToOverrideMultipleStaticOperationImplementations|Static operations in childTO2 must be implemented, because more than one implementations of the same operations are inherited",
                "MappedOperationIsValid|Mapped operation: parentTO1.direct cannot override inherited operations."),
                ImmutableList.of("MappedOperationShouldNotHaveImplementation|Mapped operation: parentTO1.direct should not have implementation.",
                        "MappedOperationShouldNotHaveImplementation|Mapped operation: grandParentTO1.direct should not have implementation.",
                        "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    @Test
    void testAllRequiredFeaturesHaveBindingIfCreatable() throws Exception {
        logger.info("Testing constraint: AllRequiredFeaturesHaveBindingIfCreatable");
    
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        
        EntityType order = newEntityTypeBuilder().withName("order").build();
        order.setMapping(newMappingBuilder().withTarget(order).build());
        
        EntityType orderDetailBase = newEntityTypeBuilder().withName("orderDetailBase").build();
        orderDetailBase.setMapping(newMappingBuilder().withTarget(orderDetailBase).build());
        
        EntityType orderDetail = newEntityTypeBuilder().withName("orderDetail")
                .withGeneralizations(newGeneralizationBuilder().withTarget(orderDetailBase).build()).build();
        orderDetail.setMapping(newMappingBuilder().withTarget(orderDetail).build());
        
        EntityType product = newEntityTypeBuilder().withName("product").build();
        product.setMapping(newMappingBuilder().withTarget(product).build());
        
        DataMember unitPrice = newDataMemberBuilder().withName("unitPrice").withDataType(numeric).withRequired(true).build();
        unitPrice.setBinding(unitPrice);
        orderDetailBase.getAttributes().add(unitPrice);
        
        DataMember quantity = newDataMemberBuilder().withName("quantity").withDataType(numeric).withRequired(true).build();
        quantity.setBinding(quantity);
        orderDetail.getAttributes().add(quantity);
        
        OneWayRelationMember details = newOneWayRelationMemberBuilder().withName("details").withTarget(orderDetail)
                .withRelationKind(RelationKind.COMPOSITION).build();
        details.setBinding(details);
        order.getRelations().add(details);
        
        OneWayRelationMember details2 = newOneWayRelationMemberBuilder().withName("details2").withTarget(orderDetail)
                .withRelationKind(RelationKind.COMPOSITION).build();
        details2.setBinding(details2);
        order.getRelations().add(details2);
        
        OneWayRelationMember products = newOneWayRelationMemberBuilder().withName("products").withTarget(product)
                .withLower(1).withUpper(1).build();
        products.setBinding(products);
        orderDetail.getRelations().add(products);
        
        TransferObjectType orderInfo = newTransferObjectTypeBuilder()
                .withName("orderInfo")
                .withMapping(newMappingBuilder().withTarget(order).build())
                .build();
        
        TransferObjectType orderItem1 = newTransferObjectTypeBuilder()
                .withName("orderItem1")
                .withMapping(newMappingBuilder().withTarget(orderDetail).build())
                .build();
        
        TransferObjectType orderItem2 = newTransferObjectTypeBuilder()
                .withName("orderItem2")
                .withMapping(newMappingBuilder().withTarget(orderDetail).build())
                .build();
        
        OneWayRelationMember items = newOneWayRelationMemberBuilder().withName("items").withTarget(orderItem1)
                .withRelationKind(RelationKind.AGGREGATION)
                .withMemberType(MemberType.MAPPED)
                .withCreateable(true)
                .build();
        items.setBinding(details);
        orderInfo.getRelations().add(items);
        
        OneWayRelationMember items2 = newOneWayRelationMemberBuilder().withName("items2").withTarget(orderItem2)
                .withRelationKind(RelationKind.AGGREGATION)
                .withMemberType(MemberType.MAPPED)
                .withCreateable(true)
                .build();
        items2.setBinding(details2);
        orderInfo.getRelations().add(items2);
        
        DataMember q = newDataMemberBuilder().withName("quantity").withDataType(numeric)
                .withRequired(true)
                .withMemberType(MemberType.MAPPED)
                .build();
        orderItem2.getAttributes().add(q);
    
        decorateWithIdAttribute(order, numeric);
        decorateWithIdAttribute(orderDetailBase, numeric);
        decorateWithIdAttribute(product, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(
                numeric, order, orderDetail, product, orderInfo, orderItem1, orderItem2, orderDetailBase
                )).build();
        
        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of(
                "AllRequiredFeaturesHaveBindingIfCreatable|orderItem1 is used by create operation and excludes required features: unitPrice, quantity, products",
                "BindingIsDefinedIfMapped|Mapped data member: quantity (in: orderItem2) must have binding."), null);
    }
    
    @Test
    void testBoundAggregationOnBothSidesAreNotAllowed() throws Exception {
        logger.info("Testing constraint: AggregationOnBothSidesAreNotAllowed");

        EntityType thisType = newEntityTypeBuilder().withName("this").build();
        thisType.setMapping(newMappingBuilder().withTarget(thisType).build());

        EntityType thatType = newEntityTypeBuilder().withName("that").build();
        thatType.setMapping(newMappingBuilder().withTarget(thatType).build());

        TwoWayRelationMember thisRelation = newTwoWayRelationMemberBuilder().withName("thisRelation")
                .withTarget(thatType).build();

        TwoWayRelationMember thatRelation = newTwoWayRelationMemberBuilder().withName("thatRelation")
                .withTarget(thisType).build();

        thisType.getRelations().add(thisRelation);
        thatType.getRelations().add(thatRelation);

        thisRelation.setPartner(thatRelation);
        thatRelation.setPartner(thisRelation);
        
        TransferObjectType thisTransfer = newTransferObjectTypeBuilder().withName("thisTransfer")
                .withMapping(newMappingBuilder().withTarget(thisType).build()).build();
        TransferObjectType thatTransfer = newTransferObjectTypeBuilder().withName("thatTransfer")
                .withMapping(newMappingBuilder().withTarget(thatType).build()).build();

        OneWayRelationMember thisBound = newOneWayRelationMemberBuilder().withName("thisBound")
                .withRelationKind(RelationKind.AGGREGATION)
                .withBinding(thisRelation)
                .withTarget(thatTransfer)
                .withMemberType(MemberType.MAPPED)
                .build();
        thisTransfer.getRelations().add(thisBound);
        
        OneWayRelationMember thatBound = newOneWayRelationMemberBuilder().withName("thatBound")
                .withRelationKind(RelationKind.AGGREGATION)
                .withBinding(thatRelation)
                .withTarget(thisTransfer)
                .withMemberType(MemberType.MAPPED)
                .build();
        thatTransfer.getRelations().add(thatBound);
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(thisType, numeric);
        decorateWithIdAttribute(thatType, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(thisType, thatType, thisTransfer, thatTransfer, numeric)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(
                ImmutableList.of(
                        "AggregationOnBothSidesAreNotAllowed|Circular aggregation found on relation: M::thisTransfer.thisBound <-> M::thatTransfer.thatBound referencing the same bidirectional association",
                        "AggregationOnBothSidesAreNotAllowed|Circular aggregation found on relation: M::thatTransfer.thatBound <-> M::thisTransfer.thisBound referencing the same bidirectional association"), null);
    }
    
    @Test
    void testTargetIsNotAbstractIfCreateable() throws Exception {
        logger.info("Testing constraint: TargetIsNotAbstractIfCreateable");
        
        EntityType order = newEntityTypeBuilder().withName("order").build();
        order.setMapping(newMappingBuilder().withTarget(order).build());
        
        EntityType orderDetail = newEntityTypeBuilder().withName("orderDetail").withAbstract_(true).build();
        orderDetail.setMapping(newMappingBuilder().withTarget(orderDetail).build());

        TransferObjectType orderInfo = newTransferObjectTypeBuilder()
                .withName("orderInfo")
                .withMapping(newMappingBuilder().withTarget(order).build())
                .build();
        
        TransferObjectType orderItem = newTransferObjectTypeBuilder()
                .withName("orderItem")
                .withMapping(newMappingBuilder().withTarget(orderDetail).build())
                .build();

        EntityType orderDetailImpl = newEntityTypeBuilder().withName("orderDetailImpl")
                .withGeneralizations(newGeneralizationBuilder().withTarget(orderDetail).build()).build();
        orderDetailImpl.setMapping(newMappingBuilder().withTarget(orderDetailImpl).build());

        TransferObjectType orderInfoImpl = newTransferObjectTypeBuilder()
                .withName("orderInfoImpl")
                .withGeneralizations(newGeneralizationBuilder().withTarget(orderItem).build())
                .withMapping(newMappingBuilder().withTarget(orderDetailImpl).build())
                .build();
        
        OneWayRelationMember details = newOneWayRelationMemberBuilder().withName("details").withTarget(orderDetail)
                .withRelationKind(RelationKind.COMPOSITION).build();
        details.setBinding(details);
        order.getRelations().add(details);
        
        OneWayRelationMember items = newOneWayRelationMemberBuilder().withName("items").withTarget(orderItem)
                .withRelationKind(RelationKind.AGGREGATION)
                .withMemberType(MemberType.MAPPED)
                .withCreateable(true)
                .build();
        items.setBinding(details);
        orderInfo.getRelations().add(items);
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(order, numeric);
        decorateWithIdAttribute(orderDetail, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(
                order, orderDetail, orderInfo, orderItem, numeric, orderDetailImpl, orderInfoImpl)).build();
        
        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of(
                "TargetIsNotAbstractIfCreateable|Creatable relation's (items) target must be mapped to non abstract entity type: orderDetail"), null);
    }
    
    @Test
    void testNotRequiredIfDerived() throws Exception {
        logger.info("Testing constraint: NotRequiredIfDerived");
        
        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
        
        EntityType order = newEntityTypeBuilder().withName("order").build();
        order.setMapping(newMappingBuilder().withTarget(order).build());
        
        EntityType orderDetail = newEntityTypeBuilder().withName("orderDetail").build();
        orderDetail.setMapping(newMappingBuilder().withTarget(orderDetail).build());
        
        DataMember member1 = newDataMemberBuilder().withName("name").withDataType(str)
                .withMemberType(MemberType.STORED).build();
        
        DataMember member2 = newDataMemberBuilder().withName("nameToUpperCase").withDataType(str)
                .withRequired(true)
                .withMemberType(MemberType.DERIVED).withGetterExpression("self.name.toUpperCase()")
                .build();
        
        member1.setBinding(member1);
        member2.setBinding(member2);
        
        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
                .withMemberType(MemberType.DERIVED)
                .withCreateable(false).withDeleteable(false).withUpdateable(false)
                .withLower(1).withUpper(1)
                .withGetterExpression("M::orderDetail.head").withTarget(orderDetail).build();
        relation.setBinding(relation);

        useEntityType(order).withAttributes(member1,member2).withRelations(relation).build();
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(order, numeric);
        decorateWithIdAttribute(orderDetail, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(
                order, orderDetail, str, numeric)).build();
        
        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of(
                "DerivedRelationIsSingleOrCollection|Derived relation relation in order can not be required.",
                "DerivedDataMemberCannotBeRequired|Derived data member: nameToUpperCase in: order cannot be required."), null);
    }
    
    @Test
    void testAnyAndDerivedRangeValidation() throws Exception {
        logger.info("Testing: DerivedRangeHasRangeExpression, AnyRangeIsExposedByHumanActor");
        
        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
        
        EntityType order = newEntityTypeBuilder().withName("order").build();
        order.setMapping(newMappingBuilder().withTarget(order).build());
        
        EntityType orderDetail = newEntityTypeBuilder().withName("orderDetail").build();
        orderDetail.setMapping(newMappingBuilder().withTarget(orderDetail).build());
        
        OneWayRelationMember relation1 = newOneWayRelationMemberBuilder().withName("relation1")
                .withMemberType(MemberType.STORED)
                .withRangeType(RangeType.DERIVED)
                .withCreateable(true).withDeleteable(true).withUpdateable(true)
                .withLower(0).withUpper(-1)
                .withTarget(orderDetail).build();
        relation1.setBinding(relation1);
        
        OneWayRelationMember relation2 = newOneWayRelationMemberBuilder().withName("relation2")
                .withMemberType(MemberType.STORED)
                .withRangeType(RangeType.ANY)
                .withCreateable(true).withDeleteable(true).withUpdateable(true)
                .withLower(0).withUpper(-1)
                .withTarget(orderDetail).build();
        relation2.setBinding(relation2);

        useEntityType(order).withRelations(relation1, relation2).build();
        
        Access access1 = newAccessBuilder().withName("orders").withCreateable(true).withUpdateable(true).withTarget(order).withUpper(-1).build();
        ActorType actor = newActorTypeBuilder().withName("human").withKind(ActorKind.HUMAN).withAccesses(access1).build();
        
        Access access2 = newAccessBuilder().withName("orders").withCreateable(true).withUpdateable(true).withTarget(order).withUpper(-1).build();
        ActorType systemActor = newActorTypeBuilder().withName("system").withKind(ActorKind.SYSTEM).withAccesses(access2).build();
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        decorateWithIdAttribute(order, numeric);
        decorateWithIdAttribute(orderDetail, numeric);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(
                order, orderDetail, str, numeric, actor, systemActor)).build();
        
        esmModel.addContent(m);
        
        runEpsilon(ImmutableList.of(
                "DerivedRangeHasRangeExpression|Derived range expression: order.relation1 must be defined."),
                ImmutableList.of(
                        "AnyRangeIsExposedByHumanActor|Reference with 'any' range type: order.relation2 is exposed by both HUMAN and SYSTEM actors."));
    }

    @Test
    void testQueryMustHaveInputParameter() throws Exception {
        logger.info("Testing constraint: QueryMustHaveInputParameter");

        NumericType integerType = newNumericTypeBuilder().withName("Integer").withPrecision(9).withScale(0).build();
        BooleanType booleanType = newBooleanTypeBuilder().withName("Boolean").build();

        TransferObjectType personAdultInputType = newTransferObjectTypeBuilder()
                .withName("PersonAdultInput")
                .withAttributes(newDataMemberBuilder()
                        .withName("age")
                        .withDataType(integerType)
                        .withMemberType(MemberType.TRANSIENT)
                        .build())
                .build();

        EntityType personType = newEntityTypeBuilder()
                .withName("Person")
                .withAttributes(newDataMemberBuilder()
                        .withName("age")
                        .withDataType(integerType)
                        .withMemberType(MemberType.STORED)
                        .build())
                .withAttributes(newDataMemberBuilder()
                        .withName("adult")
                        .withDataType(booleanType)
                        .withIsQuery(true)
                        .withMemberType(MemberType.DERIVED)
                        .withGetterExpression("self.age > input.age")
                        .build())
                .build();
        useEntityType(personType).withMapping(newMappingBuilder().withTarget(personType).build()).build();

        TransferObjectType access = newTransferObjectTypeBuilder()
                .withName("Access")
                .withRelations(newOneWayRelationMemberBuilder()
                        .withName("adults")
                        .withTarget(personType)
                        .withLower(0).withUpper(-1)
                        .withIsQuery(true)
                        .withMemberType(MemberType.DERIVED)
                        .withRelationKind(RelationKind.AGGREGATION)
                        .withGetterExpression("M::Person!filter(p | p.age > input.age)")
                        .build())
                .build();

        Model m = newModelBuilder()
                .withName("M")
                .withElements(integerType, booleanType, personType, personAdultInputType, access)
                .build();
        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "QueryMustBeAssociation|Query relation Access.adults must be derived association.",
                "QueryMustHaveInputParameter|Query Person.adult must have input parameter.",
                "QueryMustHaveInputParameter|Query Access.adults must have input parameter."), null);
    }

    @Test
    void testQueryMustBeAssociation() throws Exception {
        logger.info("Testing constraint: QueryMustBeAssociation");

        StringType stringType = newStringTypeBuilder().withName("String").withMaxLength(255).build();

        TransferObjectType ballQueryInput = newTransferObjectTypeBuilder()
                .withName("BallQueryInput")
                .withAttributes(newDataMemberBuilder()
                        .withName("color")
                        .withDataType(stringType)
                        .withMemberType(MemberType.TRANSIENT)
                        .build())
                .build();

        EntityType ballType = newEntityTypeBuilder()
                .withName("Ball")
                .withAttributes(newDataMemberBuilder()
                        .withName("color")
                        .withDataType(stringType)
                        .withMemberType(MemberType.STORED)
                        .build())
                .build();
        useEntityType(ballType).withMapping(newMappingBuilder().withTarget(ballType).build()).build();

        EntityType boxType = newEntityTypeBuilder()
                .withName("Box")
                .withRelations(newOneWayRelationMemberBuilder()
                        .withName("balls")
                        .withTarget(ballType)
                        .withLower(0).withUpper(-1)
                        .withMemberType(MemberType.STORED)
                        .withRelationKind(RelationKind.COMPOSITION)
                        .build())
                .withRelations(newOneWayRelationMemberBuilder()
                        .withName("ballsMatchingColor")
                        .withTarget(ballType)
                        .withLower(0).withUpper(-1)
                        .withIsQuery(true)
                        .withInput(ballQueryInput)
                        .withMemberType(MemberType.DERIVED)
                        .withRelationKind(RelationKind.AGGREGATION)
                        .withGetterExpression("self.balls!filter(b | b.color == input.color)")
                        .build())
                .withRelations(newOneWayRelationMemberBuilder()
                        .withName("ballsNotMatchingColor")
                        .withTarget(ballType)
                        .withLower(0).withUpper(-1)
                        .withIsQuery(true)
                        .withInput(ballQueryInput)
                        .withMemberType(MemberType.STORED)
                        .withRelationKind(RelationKind.ASSOCIATION)
                        .withGetterExpression("self.balls!filter(b | b.color <> input.color)")
                        .build())
                .build();
        useEntityType(boxType).withMapping(newMappingBuilder().withTarget(boxType).build()).build();

        Model m = newModelBuilder()
                .withName("M")
                .withElements(stringType, ballQueryInput, ballType, boxType)
                .build();
        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "QueryMustBeAssociation|Query relation Box.ballsNotMatchingColor must be derived association.",
                "QueryMustBeAssociation|Query relation Box.ballsMatchingColor must be derived association."), null);
    }

    private static void decorateWithIdAttribute(EntityType entityType, NumericType type) {
        DataMember id = newDataMemberBuilder()
                .withName(entityType.getName() + "ID")
                .withDataType(type)
                .withIdentifier(true)
                .build();
        id.setBinding(id);
        useEntityType(entityType).withAttributes(id).build();
    }
}
