package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.expression.util.builder.ExpressionBuilders.newAttributeSelectorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.expression.util.builder.ExpressionBuilders.newDataExpressionTypeBuilder;
import static hu.blackbelt.judo.meta.esm.expression.util.builder.ExpressionBuilders.newLogicalExpressionTypeBuilder;
import static hu.blackbelt.judo.meta.esm.expression.util.builder.ExpressionBuilders.newReferenceExpressionTypeBuilder;
import static hu.blackbelt.judo.meta.esm.expression.util.builder.ExpressionBuilders.newReferenceSelectorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newDataMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newGeneralizationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newMappingBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newOneWayRelationMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newStaticDataBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newStaticNavigationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newTransferObjectTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newTwoWayRelationMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntitySequenceBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newInvariantConstraintBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;

import java.util.Collection;
import java.util.Collections;

import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.collect.ImmutableList;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntitySequence;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.Generalization;
import hu.blackbelt.judo.meta.esm.structure.InvariantConstraint;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.StaticData;
import hu.blackbelt.judo.meta.esm.structure.StaticNavigation;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.type.StringType;

public class EsmValidationStructureTest {

	private static final Logger logger = LoggerFactory.getLogger(EsmValidationNamespaceTest.class);
	private final String createdSourceModelName = "urn:esm.judo-meta-esm";
	private EsmModel esmModel;
	private Log log = new Slf4jLog();

	@BeforeEach
	void setUp() {
		esmModel = EsmModel.buildEsmModel().uri(URI.createURI(createdSourceModelName)).name("test").build();
	}

	private void runEpsilon(Collection<String> expectedErrors, Collection<String> expectedWarnings) throws Exception {
		try {
			EsmEpsilonValidator.validateEsm(log, esmModel, EsmEpsilonValidator.calculateEsmValidationScriptURI(),
					expectedErrors, expectedWarnings);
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

	@Test
	void testEntityTypeNamesAreUnique() throws Exception {
		log.info("Testing critique: EntityTypeNamesAreUnique");

		EntityType entity1 = newEntityTypeBuilder().withName("entity").build();
		entity1.setMapping(newMappingBuilder().withTarget(entity1).build());
		EntityType entity2 = newEntityTypeBuilder().withName("Entity").build();
		entity2.setMapping(newMappingBuilder().withTarget(entity2).build());

		Package p1 = newPackageBuilder().withName("pkg1").withElements(entity1).build();
		Package p2 = newPackageBuilder().withName("pkg2").withElements(entity2).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(p1, p2)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(),
				ImmutableList.of("EntityTypeNamesAreUnique|Entity type name is not unique: entity",
						"EntityTypeNamesAreUnique|Entity type name is not unique: Entity"));
	}

	@Test
	void testInheritanceIsNotRecursive() throws Exception {
		log.info("Testing constraint: InheritanceIsNotRecursive");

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
		runEpsilon(ImmutableList.of("InheritanceIsNotRecursive|Entity type E1 is recursive",
				"InheritanceIsNotRecursive|Entity type E2 is recursive",
				"InheritanceIsNotRecursive|Entity type E3 is recursive"), Collections.emptyList());
	}

	@Test
	void testTargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer() throws Exception {
		log.info("Testing constraint: TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer");

		EntityType E1 = newEntityTypeBuilder().withName("E1").build();
		E1.setMapping(newMappingBuilder().withTarget(E1).build());
		TransferObjectType T1 = newTransferObjectTypeBuilder().withName("T1").build();

		EntityType E2 = newEntityTypeBuilder().withName("E2").build();
		E2.setMapping(newMappingBuilder().withTarget(E2).build());
		TransferObjectType T2 = newTransferObjectTypeBuilder().withName("T2").build();

		E1.getGeneralizations().add(newGeneralizationBuilder().withTarget(T1).build());
		T2.getGeneralizations().add(newGeneralizationBuilder().withTarget(E2).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(E1, E2, T1, T2)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer|Type of generalization target: T1 doesn't match type of the container: E1",
				"GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping|Transfer object type: T2 must have mapping, because its generalization: E2 has one"),
				Collections.emptyList());
	}

	@Test
	void testGeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping() throws Exception {
		log.info("Testing constraint: GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping");

		EntityType E1 = newEntityTypeBuilder().withName("E1").build();
		E1.setMapping(newMappingBuilder().withTarget(E1).build());

		TransferObjectType T1 = newTransferObjectTypeBuilder().withName("T1")
				.withMapping(newMappingBuilder().withTarget(E1)).build();
		TransferObjectType T2 = newTransferObjectTypeBuilder().withName("T2").build();

		T2.getGeneralizations().add(newGeneralizationBuilder().withTarget(T1).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(E1, T1, T2)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping|"
						+ "Transfer object type: T2 must have mapping, because its generalization: T1 has one"),
				Collections.emptyList());
	}
	
	@Test
	void testInheritingNamedElementsOfTheSameNameIsNotAllowedEntityType() throws Exception {
		log.info("Testing constraint: InheritingNamedElementsOfTheSameNameIsNotAllowed");
		
		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
		DataMember property1 = newDataMemberBuilder().withName("member").withDataType(str)
				.withDefaultExpression(newDataExpressionTypeBuilder().withExpression("").build())
				.withGetterExpression(newDataExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newAttributeSelectorTypeBuilder().withExpression("").build()).build();
		EntityType parent1 = newEntityTypeBuilder().withName("parent1").withAttributes(property1).build();
		parent1.setMapping(newMappingBuilder().withTarget(parent1).build());
		
		EntitySequence sequence1 = newEntitySequenceBuilder().withName("member").build();
		EntityType parent2 = newEntityTypeBuilder().withName("parent2").withSequences(sequence1).build();
		parent2.setMapping(newMappingBuilder().withTarget(parent2).build());
		
		Generalization gen1 = newGeneralizationBuilder().withTarget(parent1).build();
		Generalization gen2 = newGeneralizationBuilder().withTarget(parent2).build();
		
		EntitySequence sequence2 = newEntitySequenceBuilder().withName("sequence2").build();
		EntityType entityType = newEntityTypeBuilder().withName("entityType")
				.withGeneralizations(ImmutableList.of(gen1,gen2))
				.withSequences(sequence2)
				.build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
		
		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, parent1, parent2, str))
				.build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("InheritingNamedElementsOfTheSameNameIsNotAllowed|"
						+ "Type: entityType has inherited named elements of the same name."),
				Collections.emptyList());
	}
	
	@Test
	void testInheritingNamedElementsOfTheSameNameIsNotAllowedTransferObjectType() throws Exception {
		log.info("Testing constraint: InheritingNamedElementsOfTheSameNameIsNotAllowed");
		
		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
		DataMember property1 = newDataMemberBuilder().withName("member").withDataType(str)
				.withDefaultExpression(newDataExpressionTypeBuilder().withExpression("").build())
				.withGetterExpression(newDataExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newAttributeSelectorTypeBuilder().withExpression("").build()).build();
		TransferObjectType parent1 = newTransferObjectTypeBuilder().withName("parent1").withAttributes(property1).build();
		
		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("member")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build()).withTarget(target)
				.build();
		
		TransferObjectType parent2 = newTransferObjectTypeBuilder().withName("parent2").withRelations(relation).build();
		
		Generalization gen1 = newGeneralizationBuilder().withTarget(parent1).build();
		Generalization gen2 = newGeneralizationBuilder().withTarget(parent2).build();
		
		TransferObjectType type = newTransferObjectTypeBuilder().withName("type")
				.withGeneralizations(ImmutableList.of(gen1,gen2))
				.build();
		
		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(type, parent1, parent2, str,target))
				.build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("InheritingNamedElementsOfTheSameNameIsNotAllowed|"
						+ "Type: type has inherited named elements of the same name."),
				Collections.emptyList());
	}

	@Test
	void testMappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject() throws Exception {
		log.info("Testing constraint: MappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject");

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

		Model m = newModelBuilder().withName("M")
				.withElements(ImmutableList.of(correctEntityType1, correctEntityType2, correctTransferObjectType1,
						correctTransferObjectType2, correctEntityType3, correctTransferObjectType3,
						correctTransferObjectType4, wrongEntityType1, wrongEntityType2, wrongTransferObjectType1,
						wrongTransferObjectType2))
				.build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("MappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject|"
				+ "Mapping of generalized transfer object type: wrongTransferObjectType2 must match the mapping of generalization: wrongTransferObjectType1"),
				Collections.emptyList());
	}

	@Test
	void testInheritedNamesAndOwnDataMemberNameAreUnique() throws Exception {
		log.info("Testing constraint: InheritedNamesAndOwnDataMemberNameAreUnique");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		EntityType grandParent = newEntityTypeBuilder().withName("grandParent")
				.withAttributes(newDataMemberBuilder().withName("member1").withDataType(str)
						.withDefaultExpression(newDataExpressionTypeBuilder().withExpression("").build())
						.withGetterExpression(newDataExpressionTypeBuilder().withExpression("").build())
						.withSetterExpression(newAttributeSelectorTypeBuilder().withExpression("").build()).build())
				.build();
		grandParent.setMapping(newMappingBuilder().withTarget(grandParent).build());

		EntityType parent = newEntityTypeBuilder().withName("parent")
				.withAttributes(newDataMemberBuilder().withName("member2").withDataType(str)
						.withDefaultExpression(newDataExpressionTypeBuilder().withExpression("").build())
						.withGetterExpression(newDataExpressionTypeBuilder().withExpression("").build())
						.withSetterExpression(newAttributeSelectorTypeBuilder().withExpression("").build()).build())
				.build();
		parent.setMapping(newMappingBuilder().withTarget(parent).build());

		EntityType child = newEntityTypeBuilder().withName("child")
				.withAttributes(
						ImmutableList.of(
								newDataMemberBuilder().withName("member1").withDataType(str)
										.withDefaultExpression(
												newDataExpressionTypeBuilder().withExpression("").build())
										.withGetterExpression(newDataExpressionTypeBuilder().withExpression("").build())
										.withSetterExpression(
												newAttributeSelectorTypeBuilder().withExpression("").build())
										.build(),
								newDataMemberBuilder().withName("member2").withDataType(str)
										.withDefaultExpression(
												newDataExpressionTypeBuilder().withExpression("").build())
										.withGetterExpression(newDataExpressionTypeBuilder().withExpression("").build())
										.withSetterExpression(
												newAttributeSelectorTypeBuilder().withExpression("").build())
										.build()))
				.build();
		child.setMapping(newMappingBuilder().withTarget(child).build());

		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());
		parent.getGeneralizations().add(newGeneralizationBuilder().withTarget(grandParent).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(grandParent, parent, child)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of(
						"InheritedNamesAndOwnDataMemberNameAreUnique|"
								+ "Data member: member1 has the same name as inherited content(s) of type: child",
						"InheritedNamesAndOwnDataMemberNameAreUnique|"
								+ "Data member: member2 has the same name as inherited content(s) of type: child"),
				Collections.emptyList());
	}

	@Test
	void testGetterIsNotEmptyIfDataMemberIsProperty() throws Exception {
		log.info("Testing constraint: GetterIsNotEmptyIfDataMemberIsProperty");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType")
				.withAttributes(newDataMemberBuilder().withName("member").withDataType(str).withProperty(true)
						.withDefaultExpression(newDataExpressionTypeBuilder().withExpression("").build())
						.withGetterExpression(newDataExpressionTypeBuilder().withExpression("").build())
						.withSetterExpression(newAttributeSelectorTypeBuilder().withExpression("").build()).build())
				.build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType,str)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("GetterIsNotEmptyIfDataMemberIsProperty|"
						+ "Getter of data member: member in entityType cannot be empty, because property is true."),
				Collections.emptyList());
	}

	@Test
	void testDataMemberIsNotPropertyIfContainerDoesNotHaveMapping() throws Exception {
		log.info("Testing constraint: DataMemberIsNotPropertyIfContainerDoesNotHaveMapping");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withAttributes(newDataMemberBuilder().withName("member").withDataType(str).withProperty(true)
						.withDefaultExpression(newDataExpressionTypeBuilder().withExpression("").build())
						.withGetterExpression(newDataExpressionTypeBuilder().withExpression("getter").build())
						.withSetterExpression(newAttributeSelectorTypeBuilder().withExpression("").build()).build())
				.build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType,str)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("DataMemberIsNotPropertyIfContainerDoesNotHaveMapping|"
				+ "Property of data member: member cannot be true, because the container: transferObjectType does not have mapping."),
				Collections.emptyList());
	}

	@Test
	void testSetterIsNotEmptyWhenDefaultIsNotEmptyInDataMember() throws Exception {
		log.info("Testing constraint: SetterIsNotEmptyWhenDefaultIsNotEmptyInDataMember");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withAttributes(
						ImmutableList.of(
								newDataMemberBuilder().withName("member1").withDataType(str).withProperty(true)
										.withDefaultExpression(
												newDataExpressionTypeBuilder().withExpression("getter").build())
										.withGetterExpression(
												newDataExpressionTypeBuilder().withExpression("exp").build())
										.withSetterExpression(
												newAttributeSelectorTypeBuilder().withExpression("").build())
										.build(),
								newDataMemberBuilder().withName("member2").withDataType(str)
										.withDefaultExpression(
												newDataExpressionTypeBuilder().withExpression("").build())
										.withGetterExpression(newDataExpressionTypeBuilder().withExpression("").build())
										.withSetterExpression(
												newAttributeSelectorTypeBuilder().withExpression("").build())
										.build()))
				.withMapping(newMappingBuilder().withTarget(entityType).build()).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, str, entityType))
				.build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("SetterIsNotEmptyIfDefaultIsNotEmptyInDataMember|"
						+ "Setter of data member: member1 cannot be empty, because the getter is not empty."),
				Collections.emptyList());
	}

	@Test
	void testStaticDataNamesAreUnique() throws Exception {
		log.info("Testing critique: StaticDataNamesAreUnique");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
		StaticData staticData1 = newStaticDataBuilder().withName("data").withDataType(str)
				.withGetterExpression(newDataExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newAttributeSelectorTypeBuilder().withExpression("").build()).build();
		Package p1 = newPackageBuilder().withName("p1").withElements(staticData1).build();

		StaticData staticData2 = newStaticDataBuilder().withName("Data").withDataType(str)
				.withGetterExpression(newDataExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newAttributeSelectorTypeBuilder().withExpression("").build()).build();
		Package p2 = newPackageBuilder().withName("p2").withElements(staticData2).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(str, p1, p2)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(),
				ImmutableList.of("StaticDataNamesAreUnique|Static data name is not unique: data",
						"StaticDataNamesAreUnique|Static data name is not unique: Data"));
	}

	@Test
	void testEntityTypeHasMapping() throws Exception {
		log.info("Testing constraint: EntityTypeHasMapping");

		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("EntityTypeHasMapping|"
						+ "Entity type: entityType must have mapping with a target pointing to the entity type"),
				Collections.emptyList());
	}

	@Test
	void testCardinalityLowerIsGreaterThanOrEqualToZero() throws Exception {
		log.info("Testing constraint: CardinalityLowerIsGreaterThanOrEqualToZero");

		StaticNavigation statNav = newStaticNavigationBuilder().withName("statNav")
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build()).withLower(-2)
				.withUpper(1).build();

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build()).withLower(-2)
				.withUpper(1).withTarget(newEntityTypeBuilder().withName("target").build()).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, statNav)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of(
						"CardinalityLowerIsGreaterThanOrEqualToZero|"
								+ "Lower attribute of: statNav must be greater than or equal to zero",
						"CardinalityLowerIsGreaterThanOrEqualToZero|"
								+ "Lower attribute of: relation must be greater than or equal to zero"),
				Collections.emptyList());
	}

	@Test
	void testLowerMustBeLessOrEqualToUpper() throws Exception {
		log.info("Testing constraint: LowerMustBeLessOrEqualToUpper");

		StaticNavigation statNav = newStaticNavigationBuilder().withName("statNav")
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build()).withLower(2)
				.withUpper(1).build();

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build()).withLower(2)
				.withUpper(1).withTarget(newEntityTypeBuilder().withName("target").build()).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, statNav)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"LowerMustBeLessOrEqualToUpper|" + "Lower (2) must be less or equal to upper (1) of attribute: statNav",
				"LowerMustBeLessOrEqualToUpper|"
						+ "Lower (2) must be less or equal to upper (1) of attribute: relation"),
				Collections.emptyList());
	}

	@Test
	void testCardinalityUpperIsAtLeastOne() throws Exception {
		log.info("Testing constraint: CardinalityUpperIsAtLeastOne");

		StaticNavigation statNav = newStaticNavigationBuilder().withName("statNav")
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build()).withLower(0)
				.withUpper(0).build();

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build()).withLower(0)
				.withUpper(0).withTarget(newEntityTypeBuilder().withName("target").build()).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, statNav)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("CardinalityUpperIsAtLeastOne|" + "Invalid upper attribute of statNav",
						"CardinalityUpperIsAtLeastOne|" + "Invalid upper attribute of relation"),
				Collections.emptyList());
	}

	@Test
	void testStaticNavigationNamesAreUnique() throws Exception {
		log.info("Testing critique: StaticNavigationNamesAreUnique");

		StaticNavigation staticNavigation1 = newStaticNavigationBuilder().withName("navigation")
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build()).build();
		Package p1 = newPackageBuilder().withName("p1").withElements(staticNavigation1).build();

		StaticNavigation staticNavigation2 = newStaticNavigationBuilder().withName("Navigation")
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build()).build();
		Package p2 = newPackageBuilder().withName("p2").withElements(staticNavigation2).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(p1, p2)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(),
				ImmutableList.of("StaticNavigationNamesAreUnique|Static navigation name is not unique: navigation",
						"StaticNavigationNamesAreUnique|Static navigation name is not unique: Navigation"));
	}

	@Test
	void testInheritedNamesAndOwnRelationNameAreUnique() throws Exception {
		log.info("Testing constraint: InheritedNamesAndOwnRelationNameAreUnique");

		EntityType target1 = newEntityTypeBuilder().withName("target1").build();
		target1.setMapping(newMappingBuilder().withTarget(target1).build());
		EntityType target2 = newEntityTypeBuilder().withName("target2").build();
		target2.setMapping(newMappingBuilder().withTarget(target2).build());
		EntityType target3 = newEntityTypeBuilder().withName("target3").build();
		target3.setMapping(newMappingBuilder().withTarget(target3).build());
		EntityType target4 = newEntityTypeBuilder().withName("target4").build();
		target4.setMapping(newMappingBuilder().withTarget(target4).build());

		EntityType grandParent = newEntityTypeBuilder().withName("grandParent")
				.withRelations(newOneWayRelationMemberBuilder().withName("relation1")
						.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
						.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
						.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
						.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build())
						.withTarget(target1).build())
				.build();
		grandParent.setMapping(newMappingBuilder().withTarget(grandParent).build());

		EntityType parent = newEntityTypeBuilder().withName("parent")
				.withRelations(newOneWayRelationMemberBuilder().withName("Relation2")
						.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
						.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
						.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
						.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build())
						.withTarget(target2).build())
				.build();
		parent.setMapping(newMappingBuilder().withTarget(parent).build());

		EntityType child = newEntityTypeBuilder().withName("child")
				.withRelations(ImmutableList.of(
						newOneWayRelationMemberBuilder().withName("relation1")
								.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
								.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
								.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
								.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build())
								.withTarget(target3).build(),
						newOneWayRelationMemberBuilder().withName("Relation2")
								.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
								.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
								.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
								.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build())
								.withTarget(target4).build()))
				.build();
		child.setMapping(newMappingBuilder().withTarget(child).build());

		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());
		parent.getGeneralizations().add(newGeneralizationBuilder().withTarget(grandParent).build());

		Model m = newModelBuilder().withName("M")
				.withElements(ImmutableList.of(grandParent, parent, child, target1, target2, target3, target4)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of(
						"InheritedNamesAndOwnRelationNameAreUnique|"
								+ "Relation: relation1 has the same name as inherited content(s) of type: child",
						"InheritedNamesAndOwnRelationNameAreUnique|"
								+ "Relation: Relation2 has the same name as inherited content(s) of type: child"),
				Collections.emptyList());
	}

	@Test
	void testRelationFeautureOfEntityTypeTargetsEntityType() throws Exception {
		log.info("Testing constraint: RelationFeautureOfEntityTypeTargetsEntityType");

		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build()).withTarget(target)
				.build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType,target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("RelationFeautureOfEntityTypeTargetsEntityType|"
				+ "Target of relation feature: relation must be entity type"), Collections.emptyList());
	}

	@Test
	void testCascadeDeleteOnlyAllowedIfUpperCardinalityIsOne() throws Exception {
		log.info("Testing constraint: CascadeDeleteOnlyAllowedIfUpperCardinalityIsOne");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build()).withTarget(target)
				.withReverseCascadeDelete(true).withUpper(2).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType,target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("CascadeDeleteOnlyAllowedIfUpperCardinalityIsOne|"
				+ "Cascade delete behavior only allowed on endpoints if their upper cardinality is 1: relation"),
				Collections.emptyList());
	}

	@Test
	void testGetterIsNotEmptyIfOneWayRelationMemberIsProperty() throws Exception {
		log.info("Testing constraint: GetterIsNotEmptyIfOneWayRelationMemberIsProperty");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation").withProperty(true)
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build()).withTarget(target)
				.build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType,target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("GetterIsNotEmptyIfOneWayRelationMemberIsProperty|"
				+ "Getter of one way relation: relation in entityType cannot be empty, because property is true"),
				Collections.emptyList());
	}

	@Test
	void testContainmentIsFalseIfPropertyIsTrue() throws Exception {
		log.info("Testing constraint: ContainmentIsFalseIfPropertyIsTrue");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation").withProperty(true)
				.withContainment(true)
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("get").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build()).withTarget(target)
				.build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType,target)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("ContainmentIsFalseIfPropertyIsTrue|"
						+ "One way relation member: relation cannot be containment if property is true"),
				Collections.emptyList());
	}
	
	@Test
	void testDefaultAndSetterIsNotSetIfContainment() throws Exception {
		log.info("Testing constraint: DefaultAndSetterIsNotSetIfContainment");

		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();

		OneWayRelationMember relation1 = newOneWayRelationMemberBuilder().withName("relation1")
				.withContainment(true)
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("exp").build())
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("exp").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build()).withTarget(target)
				.build();
		
		OneWayRelationMember relation2 = newOneWayRelationMemberBuilder().withName("relation2")
				.withContainment(true)
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("exp").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("exp").build()).withTarget(target)
				.build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("entityType").withRelations(ImmutableList.of(relation1,relation2)).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, target)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("DefaultAndSetterIsNotSetIfContainment|Default and setter expression of one way relation member: relation1 must not be set if containment is true.",
						"DefaultAndSetterIsNotSetIfContainment|Default and setter expression of one way relation member: relation2 must not be set if containment is true."),
				Collections.emptyList());
	}

	@Test
	void testReverseCascadeDeleteIsFalseIfPropertyIsTrue() throws Exception {
		log.info("Testing constraint: ReverseCascadeDeleteIsFalseIfPropertyIsTrue");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation").withProperty(true)
				.withReverseCascadeDelete(true)
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("get").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build()).withTarget(target)
				.build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType,target)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("ReverseCascadeDeleteIsFalseIfPropertyIsTrue|"
						+ "One way relation member: relation cannot be reverse cascade delete if property is true"),
				Collections.emptyList());
	}

	@Test
	void testNotContainmentAndNotReverseCascadeDeleteIfNotProperty() throws Exception {
		log.info("Testing constraint: NotContainmentAndNotReverseCascadeDeleteIfNotProperty");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation").withProperty(false)
				.withReverseCascadeDelete(true).withContainment(true)
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("get").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build()).withTarget(target)
				.build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("NotContainmentAndNotReverseCascadeDeleteIfNotProperty|"
				+ "Both containment and reverse cascade delete of one way relation member: relation in entity type: entityType cannot be true if property is false"),
				Collections.emptyList());
	}
	
	@Test
	void testReverseCascadeDeleteIsFalseIfContainerIsTransferObjectType() throws Exception {
		log.info("Testing constraint: ReverseCascadeDeleteIsFalseIfContainerIsTransferObjectType");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation").withProperty(false)
				.withReverseCascadeDelete(true)
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("get").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build()).withTarget(target)
				.build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType").withRelations(relation).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("ReverseCascadeDeleteIsFalseIfContainerIsTransferObjectType|"
				+ "One way relation member: relation in: transferObjectType cannot be reverse cascade delete"),
				Collections.emptyList());
	}

	@Test
	void testDefaultIsEmptyIfSetterIsEmptyInOneWayRelationMember() throws Exception {
		log.info("Testing constraint: DefaultIsEmptyIfSetterIsEmptyInOneWayRelationMember");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());
		
		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("default").build())
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build()).withTarget(target)
				.build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType,target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("DefaultIsEmptyIfSetterIsEmptyInOneWayRelationMember|"
				+ "Default expression of one way relation member: relation in type: entityType must be empty if setter is empty"),
				Collections.emptyList());
	}

	@Test
	void testRangeIsEmptyIfSetterIsEmptyInOneWayRelationMember() throws Exception {
		log.info("Testing constraint: RangeIsEmptyIfSetterIsEmptyInOneWayRelationMember");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withGetterExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newReferenceSelectorTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("range").build())
				.withTarget(target).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType,target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("RangeIsEmptyIfSetterIsEmptyInOneWayRelationMember|"
				+ "Range expression of one way relation member: relation in type: entityType must be empty if setter is empty"),
				Collections.emptyList());
	}

	@Test
	void testPartnerIsNotSelf() throws Exception {
		log.info("Testing constraint: PartnerIsNotSelf");

		EntityType thisType = newEntityTypeBuilder().withName("this").build();
		thisType.setMapping(newMappingBuilder().withTarget(thisType).build());

		EntityType thatType = newEntityTypeBuilder().withName("that").build();
		thatType.setMapping(newMappingBuilder().withTarget(thatType).build());

		TwoWayRelationMember thisRelation = newTwoWayRelationMemberBuilder().withName("thisRelation")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withTarget(thatType).build();

		thisType.getRelations().add(thisRelation);

		thisRelation.setPartner(thisRelation);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(thisType, thatType)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("PartnerIsNotSelf|Self partner relation found: thisRelation",
						"ValidPartnerType|Invalid partner type: thisRelation for thisRelation"),
				Collections.emptyList());
	}

	@Test
	void testValidPartnerRelations() throws Exception {
		log.info("Testing constraint: ValidPartnerRelations");

		EntityType thisType = newEntityTypeBuilder().withName("this").build();
		thisType.setMapping(newMappingBuilder().withTarget(thisType).build());

		EntityType thatType = newEntityTypeBuilder().withName("that").build();
		thatType.setMapping(newMappingBuilder().withTarget(thatType).build());

		TwoWayRelationMember thisRelation = newTwoWayRelationMemberBuilder().withName("thisRelation")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withTarget(thatType).build();

		TwoWayRelationMember thatRelation = newTwoWayRelationMemberBuilder().withName("thatRelation")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withTarget(thisType).build();

		TwoWayRelationMember otherRelation = newTwoWayRelationMemberBuilder().withName("otherRelation")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withTarget(thatType).build();

		thisType.getRelations().add(thisRelation);
		thisType.getRelations().add(otherRelation);
		thatType.getRelations().add(thatRelation);

		thisRelation.setPartner(thatRelation);
		thatRelation.setPartner(otherRelation);
		otherRelation.setPartner(thisRelation);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(thisType, thatType)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("ValidPartnerRelations|Opposite partner relation of thatRelation must be thisRelation",
						"ValidPartnerRelations|Opposite partner relation of thisRelation must be otherRelation",
						"ValidPartnerType|Invalid partner type: thisRelation for otherRelation",
						"ValidPartnerRelations|Opposite partner relation of otherRelation must be thatRelation"),
				Collections.emptyList());
	}

	@Test
	void testValidPartnerType() throws Exception {
		log.info("Testing constraint: ValidPartnerType");

		EntityType thisType = newEntityTypeBuilder().withName("this").build();
		thisType.setMapping(newMappingBuilder().withTarget(thisType).build());

		EntityType thatType = newEntityTypeBuilder().withName("that").build();
		thatType.setMapping(newMappingBuilder().withTarget(thatType).build());

		EntityType otherType = newEntityTypeBuilder().withName("other").build();
		otherType.setMapping(newMappingBuilder().withTarget(otherType).build());

		TwoWayRelationMember thisRelation = newTwoWayRelationMemberBuilder().withName("thisRelation")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withTarget(otherType).build();

		TwoWayRelationMember thatRelation = newTwoWayRelationMemberBuilder().withName("thatRelation")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withTarget(thisType).build();

		thisType.getRelations().add(thisRelation);
		thatType.getRelations().add(thatRelation);

		thisRelation.setPartner(thatRelation);
		thatRelation.setPartner(thisRelation);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(thisType, thatType)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("ValidPartnerType|Invalid partner type: thatRelation for thisRelation",
						"ValidPartnerType|Invalid partner type: thisRelation for thatRelation"),
				Collections.emptyList());
	}

	@Test
	void testAtLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound() throws Exception {
		log.info("Testing critique: AtLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound");

		EntityType thisType = newEntityTypeBuilder().withName("this").build();
		thisType.setMapping(newMappingBuilder().withTarget(thisType).build());

		EntityType thatType = newEntityTypeBuilder().withName("that").build();
		thatType.setMapping(newMappingBuilder().withTarget(thatType).build());

		TwoWayRelationMember thisRelation = newTwoWayRelationMemberBuilder().withName("thisRelation")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withTarget(thatType).withLower(2).withUpper(-1).build();

		TwoWayRelationMember thatRelation = newTwoWayRelationMemberBuilder().withName("thatRelation")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withTarget(thisType).withLower(2).withUpper(-1).build();

		thisType.getRelations().add(thisRelation);
		thatType.getRelations().add(thatRelation);

		thisRelation.setPartner(thatRelation);
		thatRelation.setPartner(thisRelation);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(thisType, thatType)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(), ImmutableList.of(
				"AtLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound|"
						+ "At least one reference of a bidirectional association should have lower bound with zero: thisRelation or thatRelation",
				"AtLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound|"
						+ "At least one reference of a bidirectional association should have lower bound with zero: thatRelation or thisRelation"));
	}
	
	@Test
	void testTwoWayRelationMemberContainerIsEntityType() throws Exception {
		log.info("Testing constraint: TwoWayRelationMemberContainerIsEntityType");

		EntityType thisType = newEntityTypeBuilder().withName("this").build();
		thisType.setMapping(newMappingBuilder().withTarget(thisType).build());

		TransferObjectType thatType = newTransferObjectTypeBuilder().withName("that").build();

		TwoWayRelationMember thisRelation = newTwoWayRelationMemberBuilder().withName("thisRelation")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withTarget(thatType).build();

		TwoWayRelationMember thatRelation = newTwoWayRelationMemberBuilder().withName("thatRelation")
				.withDefaultExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withRangeExpression(newReferenceExpressionTypeBuilder().withExpression("").build())
				.withTarget(thisType).build();

		thisType.getRelations().add(thisRelation);
		thatType.getRelations().add(thatRelation);

		thisRelation.setPartner(thatRelation);
		thatRelation.setPartner(thisRelation);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(thisType, thatType)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("TwoWayRelationMemberContainerIsEntityType|Container of two way relation member: thatRelation must be entity type",
						"RelationFeautureOfEntityTypeTargetsEntityType|Target of relation feature: thisRelation must be entity type"),
				Collections.emptyList());
	}
	
	@Test
	void testInheritedAndOwnSequenceNameIsUniqueInEntityType() throws Exception {
		log.info("Testing constraint: InheritedAndOwnSequenceNameIsUniqueInEntityType");
		
		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
		DataMember property1 = newDataMemberBuilder().withName("member1").withDataType(str)
				.withDefaultExpression(newDataExpressionTypeBuilder().withExpression("").build())
				.withGetterExpression(newDataExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newAttributeSelectorTypeBuilder().withExpression("").build()).build();
		EntityType parent1 = newEntityTypeBuilder().withName("parent1").withAttributes(property1).build();
		parent1.setMapping(newMappingBuilder().withTarget(parent1).build());
		
		EntitySequence sequence1 = newEntitySequenceBuilder().withName("sequence1").build();
		EntityType parent2 = newEntityTypeBuilder().withName("parent2").withSequences(sequence1).build();
		parent2.setMapping(newMappingBuilder().withTarget(parent2).build());
		
		Generalization gen1 = newGeneralizationBuilder().withTarget(parent1).build();
		Generalization gen2 = newGeneralizationBuilder().withTarget(parent2).build();
		
		EntitySequence sequence2 = newEntitySequenceBuilder().withName("Member1").build();
		EntityType entityType = newEntityTypeBuilder().withName("entityType")
				.withGeneralizations(ImmutableList.of(gen1,gen2))
				.withSequences(sequence2)
				.build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
		
		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, parent1, parent2, str))
				.build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("InheritedAndOwnSequenceNameIsUniqueInEntityType|"
						+ "Entity sequence: Member1 has the same name as inherited content(s) of entity type: entityType"),
				Collections.emptyList());
	}
	
	@Test
	void testValidInitialValue() throws Exception {
		log.info("Testing constraint: ValidInitialValue");
		
		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
		
		EntitySequence sequence = newEntitySequenceBuilder().withName("sequence").withInitialValue(-5).build();
		
		entityType.getSequences().add(sequence);
	
		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("ValidInitialValue|Initial value of sequence: sequence must be greater than or equal to zero"),
				Collections.emptyList());
	}
	
	@Test
	void testValidIncrement() throws Exception {
		log.info("Testing constraint: ValidIncrement");
		
		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
		
		EntitySequence sequence = newEntitySequenceBuilder().withName("sequence").withIncrement(0).build();
		
		entityType.getSequences().add(sequence);
	
		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("ValidIncrement|Increment of sequence: sequence must be greater than zero"),
				Collections.emptyList());
	}
	
	@Test
	void testValidMaximumValue() throws Exception {
		log.info("Testing constraint: ValidMaximumValue");
		
		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
		
		EntitySequence sequence = newEntitySequenceBuilder().withName("sequence")
				.withInitialValue(2)
				.withIncrement(5)
				.withMaximumValue(6)
				.build();
		
		EntitySequence sequence2 = newEntitySequenceBuilder().withName("sequence2")
				.withInitialValue(2)
				.withIncrement(5)
				.build();
		
		entityType.getSequences().add(sequence);
		entityType.getSequences().add(sequence2);
	
		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("ValidMaximumValue|Maximum value of sequence: sequence must be greater than or equal to the sum of initial value and increment"),
				Collections.emptyList());
	}
	
	@Test
	void testInheritedAndOwnConstraintNameIsUniqueInEntityType() throws Exception {
		log.info("Testing constraint: InheritedAndOwnConstraintNameIsUniqueInEntityType");
		
		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
		DataMember property1 = newDataMemberBuilder().withName("member").withDataType(str)
				.withDefaultExpression(newDataExpressionTypeBuilder().withExpression("").build())
				.withGetterExpression(newDataExpressionTypeBuilder().withExpression("").build())
				.withSetterExpression(newAttributeSelectorTypeBuilder().withExpression("").build()).build();
		EntityType parent1 = newEntityTypeBuilder().withName("parent1").withAttributes(property1).build();
		parent1.setMapping(newMappingBuilder().withTarget(parent1).build());
		
		InvariantConstraint constraint1 = newInvariantConstraintBuilder().withName("constraint")
				.withExpression(newLogicalExpressionTypeBuilder().withExpression("").build()).build();
		EntityType parent2 = newEntityTypeBuilder().withName("parent2").withConstraints(constraint1).build();
		parent2.setMapping(newMappingBuilder().withTarget(parent2).build());
		
		Generalization gen1 = newGeneralizationBuilder().withTarget(parent1).build();
		Generalization gen2 = newGeneralizationBuilder().withTarget(parent2).build();
		
		InvariantConstraint constraint2 = newInvariantConstraintBuilder().withName("member")
				.withExpression(newLogicalExpressionTypeBuilder().withExpression("").build()).build();
		EntityType entityType = newEntityTypeBuilder().withName("entityType")
				.withGeneralizations(ImmutableList.of(gen1,gen2))
				.withConstraints(constraint2)
				.build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
		
		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, parent1, parent2, str))
				.build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("InheritedAndOwnConstraintNameIsUniqueInEntityType|"
						+ "Constraint: member has the same name as inherited content(s) of entity type: entityType"),
				Collections.emptyList());
	}
}
