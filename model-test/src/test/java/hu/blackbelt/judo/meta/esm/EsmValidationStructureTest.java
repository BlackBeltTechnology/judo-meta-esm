package hu.blackbelt.judo.meta.esm;

import com.google.common.collect.ImmutableList;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.accesspoint.AccessPoint;
import hu.blackbelt.judo.meta.esm.accesspoint.ExposedGraph;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationModifier;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.DataMemberType;
import hu.blackbelt.judo.meta.esm.structure.EntitySequence;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.Generalization;
import hu.blackbelt.judo.meta.esm.structure.InvariantConstraint;
import hu.blackbelt.judo.meta.esm.structure.Mapping;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationMemberType;
import hu.blackbelt.judo.meta.esm.structure.StaticData;
import hu.blackbelt.judo.meta.esm.structure.StaticNavigation;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Collection;
import java.util.Collections;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newAccessPointBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newExposedGraphBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.*;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newNumericTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;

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
			Assertions.assertTrue(esmModel.isValid());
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

	// entityType.evl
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
				ImmutableList.of("EntityTypeNamesAreUnique|There are two or more entity types of the same name: entity",
						"EntityTypeNamesAreUnique|There are two or more entity types of the same name: Entity"));
	}

	@Test
	void testInheritanceIsNotRecursiveEntityType() throws Exception {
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
		runEpsilon(ImmutableList.of("InheritanceIsNotRecursive|E1 is recursive",
				"InheritanceIsNotRecursive|E2 is recursive",
				"InheritanceIsNotRecursive|E3 is recursive"),
				Collections.emptyList());
	}

	@Test
	void testInheritanceIsNotRecursiveTransferObjectType() throws Exception {
		log.info("Testing constraint: InheritanceIsNotRecursive");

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
				"InheritanceIsNotRecursive|E3 is recursive"),
				Collections.emptyList());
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
	void testInheritedOperationAndSequenceNamesAreUnique() throws Exception {
		log.info("Testing constraint: InheritedOperationAndSequenceNamesAreUnique");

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

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, entityType2, entityType3))
				.build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"InheritingNamedElementsOfTheSameNameIsNotAllowed|entityType3 is inheriting named elements of the same name."),
				Collections.emptyList());
	}

	@Test
	void testInheritedOperationAndConstraintNamesAreUnique() throws Exception {
		log.info("Testing constraint: InheritedOperationAndConstraintNamesAreUnique");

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

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, entityType2, entityType3))
				.build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"InheritingNamedElementsOfTheSameNameIsNotAllowed|entityType3 is inheriting named elements of the same name."),
				Collections.emptyList());
	}

	// generalization.evl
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

	// class.evl
	@Test
	void testInheritingNamedElementsOfTheSameNameIsNotAllowedEntityType() throws Exception {
		log.info("Testing constraint: InheritingNamedElementsOfTheSameNameIsNotAllowed");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
		DataMember property1 = newDataMemberBuilder().withName("member").withDataType(str)
				.build();
		property1.setBinding(property1);
		EntityType parent1 = newEntityTypeBuilder().withName("parent1").withAttributes(property1).build();
		parent1.setMapping(newMappingBuilder().withTarget(parent1).build());

		EntitySequence sequence1 = newEntitySequenceBuilder().withName("member").build();
		EntityType parent2 = newEntityTypeBuilder().withName("parent2").withSequences(sequence1).build();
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
		runEpsilon(ImmutableList.of("InheritingNamedElementsOfTheSameNameIsNotAllowed|entityType is inheriting named elements of the same name."), Collections.emptyList());
	}

	@Test
	void testInheritingNamedElementsOfTheSameNameIsNotAllowedTransferObjectType() throws Exception {
		log.info("Testing constraint: InheritingNamedElementsOfTheSameNameIsNotAllowed");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
		DataMember property1 = newDataMemberBuilder().withName("member").withDataType(str)
				.build();
		TransferObjectType parent1 = newTransferObjectTypeBuilder().withName("parent1").withAttributes(property1)
				.build();

		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();
		EntityType entityType1 = newEntityTypeBuilder().withName("entityType1").build();
		entityType1.setMapping(newMappingBuilder().withTarget(entityType1).build());
		target.setMapping(newMappingBuilder().withTarget(entityType1).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("member")
				.withCreateable(false).withDeleteable(false).withUpdateable(false)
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

		Model m = newModelBuilder().withName("M")
				.withElements(ImmutableList.of(type, parent1, parent2, str, target, entityType1, entityType2)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("InheritingNamedElementsOfTheSameNameIsNotAllowed|type is inheriting named elements of the same name."), Collections.emptyList());
	}

	// dataMember.evl
	@Test
	void testInheritedNamesAndOwnDataMemberNameAreUnique() throws Exception {
		log.info("Testing constraint: InheritedNamesAndOwnDataMemberNameAreUnique");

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

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(grandParent, parent, child, str)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"InheritedNamesAndOwnAttributeNamesAreUnique|"
						+ "Data feature: child.member1 has the same name as inherited content(s)",
				"InheritedNamesAndOwnAttributeNamesAreUnique|"
						+ "Data feature: child.member2 has the same name as inherited content(s)"),
				Collections.emptyList());
	}

	// dataMember.evl: kind = property
	@Test
	void testGetterIsNotEmptyIfDataMemberTypeIsProperty() throws Exception {
		log.info("Testing constraint: GetterIsNotEmptyIfDataMemberTypeIsProperty");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember member1 = newDataMemberBuilder().withName("member1").withDataType(str)
				.withDataMemberType(DataMemberType.PROPERTY).build();
		member1.setBinding(member1);
		DataMember member2 = newDataMemberBuilder().withName("member2").withDataType(str)
				.withDataMemberType(DataMemberType.PROPERTY).build();
		member2.setBinding(member2);

		EntityType entityType = newEntityTypeBuilder().withName("entityType")
				.withAttributes(ImmutableList.of(member1, member2)).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"GetterIsNotEmptyIfDataMemberTypeIsProperty|Getter of data member: member1 (in: entityType) cannot be empty, if type is property.",
				"GetterIsNotEmptyIfDataMemberTypeIsProperty|Getter of data member: member2 (in: entityType) cannot be empty, if type is property."),
				Collections.emptyList());
	}

	@Test
	void testNotIdentifierIfTypeIsProperty() throws Exception {
		log.info("Testing critique: NotIdentifierIfTypeIsProperty");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember member1 = newDataMemberBuilder().withName("member1").withDataType(str)
				.withDataMemberType(DataMemberType.PROPERTY).withIdentifier(true)
				.withGetterExpression("exp").build();
		member1.setBinding(member1);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withAttributes(ImmutableList.of(member1))
				.build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(), ImmutableList.of(
				"NotIdentifierIfTypeIsProperty|Data member: member1 (in: entityType) cannot be identifier if type is property."));
	}

	@Test
	void testBindingIsSelfIfTypeIsPropertyAndOwnerIsEntityType() throws Exception {
		log.info("Testing critique: BindingIsSelfIfTypeIsPropertyAndOwnerIsEntityType");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember member1 = newDataMemberBuilder().withName("member1").withDataType(str)
				.withDataMemberType(DataMemberType.PROPERTY).withGetterExpression("exp")
				.build();
		DataMember member2 = newDataMemberBuilder().withName("member2").withDataType(str)
				.withDataMemberType(DataMemberType.PROPERTY).withGetterExpression("exp")
				.build();
		member1.setBinding(member2);
		member2.setBinding(member1);

		EntityType entityType = newEntityTypeBuilder().withName("entityType")
				.withAttributes(ImmutableList.of(member1, member2)).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(), ImmutableList.of(
				"BindingIsSelfIfTypeIsPropertyAndOwnerIsEntityType|Data member: member1 (in entity type: entityType) must bind itself, if type is property.",
				"BindingIsSelfIfTypeIsPropertyAndOwnerIsEntityType|Data member: member2 (in entity type: entityType) must bind itself, if type is property."));
	}

	@Test
	void testCannotHaveBindingIfTypeIsPropertyAndOwnerIsTransferObjectType() throws Exception {
		log.info("Testing critique: CannotHaveBindingIfTypeIsPropertyAndOwnerIsTransferObjectType");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember member1 = newDataMemberBuilder().withName("member1").withDataType(str)
				.withDataMemberType(DataMemberType.PROPERTY).withGetterExpression("expr")
				.build();
		DataMember member2 = newDataMemberBuilder().withName("member2").withDataType(str)
				.withDataMemberType(DataMemberType.PROPERTY).withGetterExpression("expr")
				.build();
		member1.setBinding(member2);

		EntityType target = newEntityTypeBuilder().withName("target").withAttributes(member2).build();
		target.setMapping(newMappingBuilder().withTarget(target).build());
		
		TransferObjectType type = newTransferObjectTypeBuilder().withName("type")
				.withMapping(newMappingBuilder().withTarget(target).build())
				.withAttributes(ImmutableList.of(member1))
				.build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(type, str, target)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(), ImmutableList.of(
				"CannotHaveBindingIfTypeIsPropertyAndOwnerIsTransferObjectType|Data member: member1 (in transfer object type: type) cannot have binding, if type is property.",
				"BindingIsSelfIfTypeIsPropertyAndOwnerIsEntityType|Data member: member2 (in entity type: target) must bind itself, if type is property."));
	}

	@Test
	void testContainerHasMappingIfTypeIsProperty() throws Exception {
		log.info("Testing constraint: ContainerHasMappingIfTypeIsProperty");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember member = newDataMemberBuilder().withName("member").withDataType(str)
				.withDataMemberType(DataMemberType.PROPERTY).withGetterExpression("getter")
				.build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withAttributes(member).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, str)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"ContainerHasMappingIfTypeIsProperty|Data member: member cannot be property, because the container: transferObjectType does not have mapping."),
				Collections.emptyList());
	}

	// dataMember.evl: kind = bound
	@Test
	void testContainerIsNotEntityTypeIfTypeIsBound() throws Exception {
		log.info("Testing constraint: ContainerIsNotEntityTypeIfTypeIsBound");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str)
				.withDataMemberType(DataMemberType.BOUND).build();

		DataMember attribute = newDataMemberBuilder().withName("attribute").withDataType(str)
				.withDataMemberType(DataMemberType.ATTRIBUTE)
				.build();
		attribute.setBinding(attribute);

		bound.setBinding(attribute);

		EntityType parent = newEntityTypeBuilder().withName("parent").withAttributes(attribute).build();
		parent.setMapping(newMappingBuilder().withTarget(parent).build());

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withAttributes(bound).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		entityType.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str, parent)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"ContainerIsNotEntityTypeIfTypeIsBound|Type of data member: bound (in: entityType) cannot be bound if the container is entity type."),
				Collections.emptyList());
	}

	@Test
	void testNotIdentifierIfTypeIsBound() throws Exception {
		log.info("Testing critique: NotIdentifierIfTypeIsBound");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember member1 = newDataMemberBuilder().withName("member1").withDataType(str)
				.withDataMemberType(DataMemberType.BOUND).withIdentifier(true)
				.withGetterExpression("exp").build();
		member1.setBinding(member1);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withAttributes(ImmutableList.of(member1))
				.build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"NotIdentifierIfTypeIsBound|Data member: member1 (in: entityType) cannot be identifier if type is bound.",
				"ContainerIsNotEntityTypeIfTypeIsBound|Type of data member: member1 (in: entityType) cannot be bound if the container is entity type."),
				Collections.emptyList());
	}

	@Test
	void testBindingIsDefinedIfTypeIsBoundDataMember() throws Exception {
		log.info("Testing constraint: BindingIsDefinedIfTypeIsBound");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str)
				.withDataMemberType(DataMemberType.BOUND).build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withAttributes(bound).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, str)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("BindingIsDefinedIfTypeIsBound|"
				+ "Data member: bound (in: transferObjectType) must have binding, if data member type is bound."),
				Collections.emptyList());
	}

	// dataMember.evl: kind = attribute
	@Test
	void testBindingIsSelfIfKindIsAttributeAndOwnerIsEntityType() throws Exception {
		log.info("Testing constraint: BindingIsSelfIfKindIsAttribute");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember attribute1 = newDataMemberBuilder().withName("attribute1").withDataType(str)
				.withDataMemberType(DataMemberType.ATTRIBUTE)
				.build();

		DataMember attribute2 = newDataMemberBuilder().withName("attribute2").withDataType(str)
				.withDataMemberType(DataMemberType.ATTRIBUTE)
				.build();
		attribute2.setBinding(attribute2);

		attribute1.setBinding(attribute2);

		EntityType parent = newEntityTypeBuilder().withName("parent").withAttributes(attribute2).build();
		parent.setMapping(newMappingBuilder().withTarget(parent).build());

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withAttributes(attribute1).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		entityType.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str, parent)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(), ImmutableList.of(
				"BindingIsSelfIfTypeIsAttributeAndOwnerIsEntityType|Binding of data member: attribute1 (in: entityType) must be itself, if type is attribute."));
	}

	@Test
	void testContainerIsEntityTypeIfAttributeIsIdentifier() throws Exception {
		log.info("Testing critique: ContainerIsEntityTypeIfAttributeIsIdentifier");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember attribute = newDataMemberBuilder().withName("attribute").withDataType(str)
				.withDataMemberType(DataMemberType.ATTRIBUTE).withIdentifier(true)
				.build();

		TransferObjectType type = newTransferObjectTypeBuilder().withName("type").withAttributes(attribute).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(type, str)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(), ImmutableList.of(
				"ContainerIsEntityTypeIfAttributeIsIdentifier|Container should be entity type if data member: attribute is identifier."));
	}

	@Test
	void testCannotHaveBindingIfTypeIsAttributeAndOwnerIsTransferObjectType() throws Exception {
		log.info("Testing critique: CannotHaveBindingIfTypeIsAttributeAndOwnerIsTransferObjectType");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember attribute = newDataMemberBuilder().withName("attribute").withDataType(str)
				.withDataMemberType(DataMemberType.ATTRIBUTE)
				.build();
		attribute.setBinding(attribute);

		TransferObjectType type = newTransferObjectTypeBuilder().withName("type").withAttributes(attribute).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(type, str)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(), ImmutableList.of(
				"CannotHaveBindingIfTypeIsAttributeAndOwnerIsTransferObjectType|Data member: attribute (in transfer object type: type) cannot have binding, if type is attribute."));
	}

	// dataMember.evl: binding is defined
	@Test
	void testContainerHasMappingIfTypeIsBound() throws Exception {
		log.info("Testing constraint: ContainerHasMappingIfTypeIsBound");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str)
				.withDataMemberType(DataMemberType.BOUND).build();

		bound.setBinding(bound);

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withAttributes(bound).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, str)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"ContainerHasMappingIfTypeIsBound|Container of data member: bound (in: transferObjectType) must have mapping, if binding is defined."),
				Collections.emptyList());
	}

	@Test
	void testBindingIsValidDataMember() throws Exception {
		log.info("Testing constraint: BindingIsValid");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str)
				.withDataMemberType(DataMemberType.BOUND).build();

		DataMember attribute = newDataMemberBuilder().withName("attribute").withDataType(str)
				.withDataMemberType(DataMemberType.ATTRIBUTE)
				.build();
		attribute.setBinding(attribute);

		bound.setBinding(attribute);

		EntityType entityType1 = newEntityTypeBuilder().withName("entityType").build();
		entityType1.setMapping(newMappingBuilder().withTarget(entityType1).build());

		EntityType entityType2 = newEntityTypeBuilder().withName("entityType2").withAttributes(attribute).build();
		entityType2.setMapping(newMappingBuilder().withTarget(entityType2).build());

		TransferObjectType transferObject = newTransferObjectTypeBuilder().withName("transferObject")
				.withMapping(newMappingBuilder().withTarget(entityType1).build()).withAttributes(bound).build();

		Model m = newModelBuilder().withName("M")
				.withElements(ImmutableList.of(entityType1, entityType2, str, transferObject)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("BindingIsValid|"
						+ "Binding of data member: bound (in: transferObject) must match the container's mapping."),
				Collections.emptyList());
	}

	@Test
	void testBindingDataTypeIsValid() throws Exception {
		log.info("Testing constraint: BindingDataTypeIsValid, BindingIsRequiredIfBoundAttributeIsRequired");

		StringType str1 = newStringTypeBuilder().withName("str1").withMaxLength(256).build();
		StringType str2 = newStringTypeBuilder().withName("str2").withMaxLength(128).build();

		DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str1)
				.withDataMemberType(DataMemberType.BOUND).build();

		DataMember attribute = newDataMemberBuilder().withName("attribute").withDataType(str2)
				.withDataMemberType(DataMemberType.ATTRIBUTE)
				.build();
		attribute.setBinding(attribute);

		bound.setBinding(attribute);
		
		DataMember boundRequired = newDataMemberBuilder().withName("boundRequired").withDataType(str1)
				.withDataMemberType(DataMemberType.BOUND).build();

		DataMember attributeRequired = newDataMemberBuilder().withName("attributeRequired").withDataType(str1)
				.withRequired(true)
				.withDataMemberType(DataMemberType.ATTRIBUTE)
				.build();
		attributeRequired.setBinding(attributeRequired);

		boundRequired.setBinding(attributeRequired);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withAttributes(ImmutableList.of(attribute,attributeRequired)).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		TransferObjectType transferObject = newTransferObjectTypeBuilder().withName("transferObject")
				.withMapping(newMappingBuilder().withTarget(entityType).build()).withAttributes(ImmutableList.of(bound,boundRequired)).build();

		Model m = newModelBuilder().withName("M")
				.withElements(ImmutableList.of(entityType, str1, str2, transferObject)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("BindingDataTypeIsValid|Data type of data member: bound (in: transferObject) must match the data type of its binding: attribute",
				"BindingIsRequiredIfBoundAttributeIsRequired|Data member: boundRequired (in: transferObject) must be required if bound attribute is required"),
				Collections.emptyList());
	}

	// staticData.evl
	@Test
	void testStaticDataNamesAreUnique() throws Exception {
		log.info("Testing critique: StaticDataNamesAreUnique");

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
						"StaticDataNamesAreUnique|There are two or more static data of the same name: Data"));
	}

	@Test
	void testStaticDataGetterCannotBeEmpty() throws Exception {
		log.info("Testing constraint: StaticDataGetterCannotBeEmpty");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
		StaticData staticData1 = newStaticDataBuilder().withName("data").withDataType(str)
				.withGetterExpression("")
				.build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(str, staticData1)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList
						.of("StaticDataGetterCannotBeEmpty|Getter expression of static data: data cannot be empty."),
				Collections.emptyList());
	}

	// referenceTypedElement.evl
	@Test
	void testCardinalityLowerIsGreaterThanOrEqualToZero() throws Exception {
		log.info("Testing constraint: CardinalityLowerIsGreaterThanOrEqualToZero");

		TransferObjectType transferTarget = newTransferObjectTypeBuilder().withName("transferTarget").build();
		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		transferTarget.setMapping(newMappingBuilder().withTarget(mapping).build());

		StaticNavigation statNav = newStaticNavigationBuilder().withName("statNav").withGetterExpression("exp")
				.withTarget(transferTarget).withLower(-2).withUpper(1).build();

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withLower(-2).withUpper(1).withContainment(true)
				.withAggregation(true).withTarget(target).build();

		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M")
				.withElements(ImmutableList.of(entityType, statNav, target, transferTarget, mapping)).build();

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

		Model m = newModelBuilder().withName("M")
				.withElements(ImmutableList.of(entityType, statNav, target, transferTarget, mapping)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"LowerMustBeLessOrEqualToUpper|Lower (2) must be less or equal to upper (1)",
				"LowerMustBeLessOrEqualToUpper|Lower (2) must be less or equal to upper (1)"),
				Collections.emptyList());
	}

	@Test
	void testCardinalityUpperIsAtLeastOne() throws Exception {
		log.info("Testing constraint: CardinalityUpperIsAtLeastOne");

		TransferObjectType transferTarget = newTransferObjectTypeBuilder().withName("transferTarget").build();
		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		transferTarget.setMapping(newMappingBuilder().withTarget(mapping).build());

		StaticNavigation statNav = newStaticNavigationBuilder().withName("statNav").withGetterExpression("exp")
				.withTarget(transferTarget).withLower(0).withUpper(0).build();

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withLower(0).withUpper(0).withContainment(true)
				.withAggregation(true).withTarget(target).build();

		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M")
				.withElements(ImmutableList.of(entityType, statNav, target, transferTarget, mapping)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("CardinalityUpperIsAtLeastOne|Invalid upper attribute: 0",
				"CardinalityUpperIsAtLeastOne|Invalid upper attribute: 0"), Collections.emptyList());
	}

	@Test
	void testStaticNavigationGetterCannotBeEmpty() throws Exception {
		log.info("Testing constraint: StaticNavigationGetterCannotBeEmpty");

		TransferObjectType transferTarget = newTransferObjectTypeBuilder().withName("transferTarget").build();
		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		transferTarget.setMapping(newMappingBuilder().withTarget(mapping).build());

		StaticNavigation staticNavigation = newStaticNavigationBuilder().withName("navigation")
				.withGetterExpression("")
				.withTarget(transferTarget).build();

		Model m = newModelBuilder().withName("M")
				.withElements(ImmutableList.of(staticNavigation, transferTarget, mapping)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"StaticNavigationGetterCannotBeEmpty|Getter expression of static navigation: navigation cannot be empty."),
				Collections.emptyList());
	}

	// relationFeature.evl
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

		Model m = newModelBuilder().withName("M")
				.withElements(ImmutableList.of(grandParent, parent, child, target1, target2, target3, target4)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of(
						"InheritedNamesAndOwnRelationNameAreUnique|"
								+ "Relation: child.relation1 has the same name as inherited content(s)",
						"InheritedNamesAndOwnRelationNameAreUnique|"
								+ "Relation: child.Relation2 has the same name as inherited content(s)"),
				Collections.emptyList());
	}

	@Test
	void testRelationFeautureOfEntityTypeTargetsEntityType() throws Exception {
		log.info("Testing constraint: RelationFeautureOfEntityTypeTargetsEntityType");

		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());

		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(mapping).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withTarget(target).build();
		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target, mapping)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("RelationFeautureOfEntityTypeTargetsEntityType|"
				+ "Target of relation feature: relation must be entity type, because its container is entity type."),
				Collections.emptyList());
	}

	@Test
	void testCascadeDeleteOnlyAllowedIfUpperCardinalityIsOne() throws Exception {
		log.info("Testing constraint: CascadeDeleteOnlyAllowedIfUpperCardinalityIsOne");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withTarget(target).withReverseCascadeDelete(true)
				.withUpper(2).build();
		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("CascadeDeleteOnlyAllowedIfUpperCardinalityIsOne|"
				+ "Cascade delete behavior only allowed on endpoints if their upper cardinality is 1: relation"),
				Collections.emptyList());
	}

	@Test
	void testReverseCascadeDeleteIsFalseIfContainerIsTransferObjectType() throws Exception {
		log.info("Testing constraint: ReverseCascadeDeleteIsFalseIfContainerIsTransferObjectType");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.RELATION).withReverseCascadeDelete(true)
				.withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withTarget(target).build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withRelations(relation).build();
		transferObjectType.setMapping(newMappingBuilder().withTarget(target).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("ReverseCascadeDeleteIsFalseIfContainerIsTransferObjectType|"
				+ "Relation feature: relation (in: transferObjectType) cannot be reverse cascade delete, because container is transfer object type and not entity type."),
				Collections.emptyList());
	}

	// oneWayRelationMember.evl: kind = property
	@Test
	void testReverseCascadeDeleteIsFalseIfTypeIsProperty() throws Exception {
		log.info("Testing constraint: ReverseCascadeDeleteIsFalseIfTypeIsProperty");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.PROPERTY).withReverseCascadeDelete(true)
				.withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withGetterExpression("get").withTarget(target).build();
		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"ReverseCascadeDeleteIsFalseIfTypeIsProperty|One way relation member: relation (in: entityType) cannot be reverse cascade delete, if type is property."),
				Collections.emptyList());
	}

	@Test
	void testContainmentIsFalseIfTypeIsProperty() throws Exception {
		log.info("Testing constraint: ContainmentIsFalseIfTypeIsProperty");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.PROPERTY).withContainment(true)
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withGetterExpression("get")
				.withTarget(target).build();
		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"ContainmentIsFalseIfTypeIsProperty|One way relation member: relation (in: entityType) cannot be containment, if type is property."),
				Collections.emptyList());
	}

	@Test
	void testGetterIsNotEmptyIfOneWayRelationMemberTypeIsProperty() throws Exception {
		log.info("Testing constraint: GetterIsNotEmptyIfKindIsProperty");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.PROPERTY)
				.withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withTarget(target).build();
		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("GetterIsNotEmptyIfTypeIsProperty|"
				+ "Getter of one way relation: relation (in: entityType) cannot be empty, if type is property."),
				Collections.emptyList());
	}

	@Test
	void testBindingIsSelfIfKindIsPropertyAndOwnerIsEntityType() throws Exception {
		log.info("Testing critique: BindingIsSelfIfKindIsPropertyAndOwnerIsEntityType");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.PROPERTY)
				.withGetterExpression("exp").withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withTarget(target).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(), ImmutableList.of("BindingIsSelfIfTypeIsPropertyAndOwnerIsEntityType|"
				+ "One way relation member: relation (in entity type: entityType) must bind itself, if type is property."));
	}

	@Test
	void testBindingIsNotSetIfKindIsPropertyAndOwnerIsTransferObjectType() throws Exception {
		log.info("Testing critique: BindingIsNotSetIfKindIsPropertyAndOwnerIsTransferObjectType");

		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();
		EntityType entityType1 = newEntityTypeBuilder().withName("mapping1").build();
		entityType1.setMapping(newMappingBuilder().withTarget(entityType1).build());
		target.setMapping(newMappingBuilder().withTarget(entityType1).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.PROPERTY)
				.withGetterExpression("exp").withTarget(target).withCreateable(false)
				.withDeleteable(false).withUpdateable(false).build();
		relation.setBinding(relation);

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withRelations(ImmutableList.of(relation)).build();
		EntityType entityType2 = newEntityTypeBuilder().withName("mapping2").build();
		entityType2.setMapping(newMappingBuilder().withTarget(entityType2).build());
		transferObjectType.setMapping(newMappingBuilder().withTarget(entityType2).build());

		Model m = newModelBuilder().withName("M")
				.withElements(ImmutableList.of(transferObjectType, target, entityType1, entityType2)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(), ImmutableList.of(
				"BindingIsNotSetIfTypeIsPropertyAndOwnerIsTransferObjectType|Binding of one way relation member: relation (in: transferObjectType) cannot be set, if type is property and owner is not entity type."));
	}

	@Test
	void testContainerHasMappingIfTypeIsPropertyAndOwnerIsTransferObjectType() throws Exception {
		log.info("Testing constraint: ContainerHasMappingIfTypeIsPropertyAndOwnerIsTransferObjectType");

		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();
		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
		target.setMapping(newMappingBuilder().withTarget(entityType).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.PROPERTY)
				.withGetterExpression("exp").withTarget(target).withCreateable(false)
				.withDeleteable(false).withUpdateable(false).build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withRelations(ImmutableList.of(relation)).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, target, entityType)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("ContainerHasMappingIfTypeIsPropertyAndOwnerIsTransferObjectType|"
				+ "Container: transferObjectType must have mapping, because its one way relation member: relation is property."),
				Collections.emptyList());
	}

	// oneWayRelationMember.evl: kind = relation

	@Test
	void testOwnerMustBeMappedIfAggregationIsFalse() throws Exception {
		log.info("Testing constraint: OwnerMustBeMappedIfAggregationIsFalse");

		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();

		EntityType targetOfTarget = newEntityTypeBuilder().withName("targetOfTarget").build();
		targetOfTarget.setMapping(newMappingBuilder().withTarget(targetOfTarget).build());

		target.setMapping(newMappingBuilder().withTarget(targetOfTarget).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation").withContainment(false)
				.withRelationMemberType(RelationMemberType.RELATION)
				.withTarget(target).withCreateable(false).withDeleteable(false)
				.withUpdateable(false).build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withRelations(ImmutableList.of(relation)).build();

		Model m = newModelBuilder().withName("M")
				.withElements(ImmutableList.of(transferObjectType, target, targetOfTarget)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"OwnerMustBeMappedIfAggregationIsFalse|Transfer object type owner of one way relation member: relation (in: transferObjectType) must be mapped because aggregation is false."),
				Collections.emptyList());
	}

	@Test
	void testBindingIsSelfIfKindIsRelationAndOwnerIsEntityType() throws Exception {
		log.info("Testing constraint: BindingIsSelfIfKindIsRelationAndOwnerIsEntityType");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.RELATION)
				.withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withTarget(target).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(), ImmutableList.of("BindingIsSelfIfTypeIsRelationAndOwnerIsEntityType|"
				+ "One way relation member: relation (in entity type: entityType) must bind itself, if type is relation."));
	}

	// oneWayRelationMember.evl: kind = bound
	@Test
	void testBindingIsDefinedIfKindIsBoundOneWayRelationMember() throws Exception {
		log.info("Testing constraint: BindingIsSetIfOneWayRelationMemberTypeIsBound");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember bound = newOneWayRelationMemberBuilder().withName("bound")
				.withRelationMemberType(RelationMemberType.BOUND)
				.withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withTarget(target).build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withRelations(bound).build();
		transferObjectType.setMapping(newMappingBuilder().withTarget(target).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, target)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("BindingIsSetIfOneWayRelationMemberTypeIsBound|"
						+ "Binding of one way relation: bound (in: transferObjectType) must be set, if type is bound."),
				Collections.emptyList());
	}

	@Test
	void testNotCreateableIfBindingIsProperty() throws Exception {
		log.info("Testing constraint: NotCreateableIfBindingIsProperty");

	}

	@Test
	void testContainerHasMappingIfTypeIsBoundOneWayRelationMember() throws Exception {
		log.info("Testing constraint: ContainerHasMappingIfTypeIsBound");

		TransferObjectType transferObject = newTransferObjectTypeBuilder().withName("transferObject").build();
		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());
		OneWayRelationMember binding = newOneWayRelationMemberBuilder().withName("binding")
				.withRelationMemberType(RelationMemberType.RELATION)
				.withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withTarget(target).build();
		binding.setBinding(binding);

		entityType.getRelations().add(binding);

		OneWayRelationMember bound = newOneWayRelationMemberBuilder().withName("bound")
				.withRelationMemberType(RelationMemberType.BOUND)
				.withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withTarget(target).build();

		bound.setBinding(binding);

		transferObject.getRelations().add(bound);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObject, entityType, target))
				.build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"ContainerHasMappingIfTypeIsBound|Container of one way relation member: bound (in: transferObject) must have mapping, if binding is defined."),
				Collections.emptyList());
	}

	@Test
	void testBindingIsValidOneWayRelationMember() throws Exception {
		log.info("Testing constraint: BindingIsValid");

		TransferObjectType transferObject = newTransferObjectTypeBuilder().withName("transferObject").build();
		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
		transferObject.setMapping(newMappingBuilder().withTarget(entityType).build());

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());
		OneWayRelationMember binding = newOneWayRelationMemberBuilder().withName("binding")
				.withRelationMemberType(RelationMemberType.RELATION)
				.withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withTarget(target).build();
		binding.setBinding(binding);

		EntityType wrongTarget = newEntityTypeBuilder().withName("wrongTarget").build();
		wrongTarget.setMapping(newMappingBuilder().withTarget(wrongTarget).build());
		wrongTarget.getRelations().add(binding);

		OneWayRelationMember bound = newOneWayRelationMemberBuilder().withName("bound")
				.withRelationMemberType(RelationMemberType.BOUND)
				.withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withTarget(target).build();

		transferObject.getRelations().add(bound);
		bound.setBinding(binding);

		Model m = newModelBuilder().withName("M")
				.withElements(ImmutableList.of(transferObject, entityType, target, wrongTarget)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("BindingIsValid|"
				+ "Binding of one way relation member: bound (in: transferObject) must match the container's mapping."),
				Collections.emptyList());
	}

	@Test
	void testBindingTargetIsValid() throws Exception {
		log.info("Testing constraint: BindingTargetIsValid");

		TransferObjectType transferObject = newTransferObjectTypeBuilder().withName("transferObject").build();
		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
		transferObject.setMapping(newMappingBuilder().withTarget(entityType).build());

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());
		OneWayRelationMember binding = newOneWayRelationMemberBuilder().withName("binding")
				.withRelationMemberType(RelationMemberType.RELATION)
				.withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withTarget(target).build();
		binding.setBinding(binding);

		entityType.getRelations().add(binding);

		EntityType wrongTarget = newEntityTypeBuilder().withName("wrongTarget").build();
		wrongTarget.setMapping(newMappingBuilder().withTarget(wrongTarget).build());

		OneWayRelationMember bound = newOneWayRelationMemberBuilder().withName("bound")
				.withRelationMemberType(RelationMemberType.BOUND)
				.withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withTarget(wrongTarget).build();

		transferObject.getRelations().add(bound);
		bound.setBinding(binding);

		Model m = newModelBuilder().withName("M")
				.withElements(ImmutableList.of(transferObject, entityType, target, wrongTarget)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"BindingTargetIsValid|Target of binding of one way relation member: bound (in: transferObject) must be type of or supertype of the mapping's target of the target of the one way relation member."),
				Collections.emptyList());
	}

	@Test
	void testCardinalityMatchesBindingCardinality() throws Exception {
		log.info("Testing constraint: CardinalityMatchesBindingCardinality");

		TransferObjectType transferObject = newTransferObjectTypeBuilder().withName("transferObject").build();
		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
		transferObject.setMapping(newMappingBuilder().withTarget(entityType).build());

		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();
		EntityType targetMapping = newEntityTypeBuilder().withName("targetMapping").build();
		targetMapping.setMapping(newMappingBuilder().withTarget(targetMapping).build());
		target.setMapping(newMappingBuilder().withTarget(targetMapping).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("bound")
				.withRelationMemberType(RelationMemberType.RELATION)
				.withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withTarget(targetMapping).build();

		OneWayRelationMember transferRelation = newOneWayRelationMemberBuilder().withName("binding")
				.withRelationMemberType(RelationMemberType.BOUND)
				.withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withUpper(6)
				.withLower(2)
				.withTarget(target).build();

		transferObject.getRelations().add(transferRelation);
		transferRelation.setBinding(relation);
		entityType.getRelations().add(relation);
		relation.setBinding(relation);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObject, entityType, target, targetMapping))
				.build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"CardinalityMatchesBindingCardinality|Cardinality upper and lower of one way relation member: binding (in: transferObject) must match the cardinality of its binding."),
				Collections.emptyList());
	}

	@Test
	void testContainerIsNotEntityTypeIfTypeIsBoundOneWayRelationMember() throws Exception {
		log.info("Testing constraint: ContainerIsNotEntityTypeIfTypeIsBound");

		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());
		OneWayRelationMember binding = newOneWayRelationMemberBuilder().withName("binding")
				.withRelationMemberType(RelationMemberType.RELATION)
				.withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withTarget(target).build();
		binding.setBinding(binding);

		entityType.getRelations().add(binding);

		OneWayRelationMember bound = newOneWayRelationMemberBuilder().withName("bound")
				.withRelationMemberType(RelationMemberType.BOUND)
				.withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withTarget(target).build();

		entityType.getRelations().add(bound);
		bound.setBinding(binding);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"ContainerIsNotEntityTypeIfTypeIsBound|Type of one way relation member: bound (in: entityType) cannot be bound if the container is entity type."),
				Collections.emptyList());
	}

	@Test
	void testNotContainmentAndNotReverseCascadeDelete() throws Exception {
		log.info("Testing constraint: NotContainmentAndNotReverseCascadeDelete");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.RELATION).withReverseCascadeDelete(true)
				.withContainment(true).withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withGetterExpression("get").withTarget(target)
				.build();
		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"NotContainmentAndNotReverseCascadeDelete|One way relation member: relation (in: entityType) cannot be containment, if reverse cascade delete is true."),
				ImmutableList.of(
						"AggregationIsTrueIfContainmentIsTrue|One way relation member: relation (in: entityType) must be aggregation, if containment is true."));
	}
	
	// twoWayRelationMember.evl
	@Test
	void testPartnerIsNotSelf() throws Exception {
		log.info("Testing constraint: PartnerIsNotSelf");

		EntityType thisType = newEntityTypeBuilder().withName("this").build();
		thisType.setMapping(newMappingBuilder().withTarget(thisType).build());

		EntityType thatType = newEntityTypeBuilder().withName("that").build();
		thatType.setMapping(newMappingBuilder().withTarget(thatType).build());

		TwoWayRelationMember thisRelation = newTwoWayRelationMemberBuilder().withName("thisRelation")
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
				.withTarget(otherType).build();

		TwoWayRelationMember thatRelation = newTwoWayRelationMemberBuilder().withName("thatRelation")
				.withTarget(thisType).build();

		thisType.getRelations().add(thisRelation);
		thatType.getRelations().add(thatRelation);

		thisRelation.setPartner(thatRelation);
		thatRelation.setPartner(thisRelation);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(thisType, thatType, otherType)).build();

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
				.withTarget(thatType).withLower(2).withUpper(-1)
				.build();

		TwoWayRelationMember thatRelation = newTwoWayRelationMemberBuilder().withName("thatRelation")
				.withTarget(thisType).withLower(2).withUpper(-1)
				.build();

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

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(thisType, thatType, mapping)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"TwoWayRelationMemberContainerIsEntityType|Container of two way relation member: thatRelation must be entity type",
				"RelationFeautureOfEntityTypeTargetsEntityType|Target of relation feature: thisRelation must be entity type, because its container is entity type."),
				Collections.emptyList());
	}
	
	@Test
	void testAggregationOnBothSidesAreNotAllowed() throws Exception {
		log.info("Testing constraint: AggregationOnBothSidesAreNotAllowed");

		EntityType thisType = newEntityTypeBuilder().withName("this").build();
		thisType.setMapping(newMappingBuilder().withTarget(thisType).build());

		EntityType thatType = newEntityTypeBuilder().withName("that").build();
		thatType.setMapping(newMappingBuilder().withTarget(thatType).build());

		TwoWayRelationMember thisRelation = newTwoWayRelationMemberBuilder().withName("thisRelation")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withAggregation(true)
				.withTarget(thatType).build();

		TwoWayRelationMember thatRelation = newTwoWayRelationMemberBuilder().withName("thatRelation")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withAggregation(true)
				.withTarget(thisType).build();

		thisType.getRelations().add(thisRelation);
		thatType.getRelations().add(thatRelation);

		thisRelation.setPartner(thatRelation);
		thatRelation.setPartner(thisRelation);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(thisType, thatType)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"AggregationOnBothSidesAreNotAllowed|Partner relation of two way relation member: thisRelation(in: this) cannot be aggregation.",
				"AggregationOnBothSidesAreNotAllowed|Partner relation of two way relation member: thatRelation(in: that) cannot be aggregation."),
				Collections.emptyList());
	}

	// entitySequence.evl
	@Test
	void testInheritedAndOwnSequenceNameIsUniqueInEntityType() throws Exception {
		log.info("Testing constraint: InheritedAndOwnSequenceNameIsUniqueInEntityType");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
		DataMember property1 = newDataMemberBuilder().withName("member1").withDataType(str)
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

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, parent1, parent2, str))
				.build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("InheritedAndOwnSequenceNameIsUniqueInEntityType|"
				+ "Entity sequence: entityType.Member1 has the same name as inherited content(s)"),
				Collections.emptyList());
	}

	// sequence.evl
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
				ImmutableList.of(
						"ValidInitialValue|Initial value of sequence: sequence must be greater than or equal to zero"),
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
		runEpsilon(ImmutableList.of("ValidIncrement|Increment of sequence: sequence must be greater than zero"),
				Collections.emptyList());
	}

	@Test
	void testValidMaximumValue() throws Exception {
		log.info("Testing constraint: ValidMaximumValue");

		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		EntitySequence sequence = newEntitySequenceBuilder().withName("sequence").withInitialValue(2).withIncrement(5)
				.withMaximumValue(6).build();

		EntitySequence sequence2 = newEntitySequenceBuilder().withName("sequence2").withInitialValue(2).withIncrement(5)
				.build();

		entityType.getSequences().add(sequence);
		entityType.getSequences().add(sequence2);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"ValidMaximumValue|Maximum value of sequence: sequence must be greater than or equal to the sum of initial value and increment"),
				Collections.emptyList());
	}

	// constraint.evl
	@Test
	void testInheritedAndOwnConstraintNameIsUniqueInEntityType() throws Exception {
		log.info("Testing constraint: InheritedAndOwnConstraintNameIsUniqueInEntityType");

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

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, parent1, parent2, str))
				.build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("InheritedAndOwnConstraintNameIsUniqueInEntityType|"
						+ "Constraint: entityType.member has the same name as inherited content(s)"),
				Collections.emptyList());
	}

	// transferObjectType.evl
	@Test
	void testTransferObjectTypeNamesAreUnique() throws Exception {
		log.info("Testing critique: TransferObjectTypeNamesAreUnique");

		TransferObjectType to1 = newTransferObjectTypeBuilder().withName("to").build();
		TransferObjectType to2 = newTransferObjectTypeBuilder().withName("to").build();

		Package p1 = newPackageBuilder().withName("pkg1").withElements(to1).build();
		Package p2 = newPackageBuilder().withName("pkg2").withElements(to2).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(p1, p2)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(),
				ImmutableList.of("TransferObjectTypeNamesAreUnique|There are two or more transfer object types of the same name: to",
						"TransferObjectTypeNamesAreUnique|There are two or more transfer object types of the same name: to"));
	}

	@Test
	void testOperationInheritanceInEntityType() throws Exception {
		log.info("Testing constraint: InheritedStaticOperationParametersAreValid,"
				+ "InheritedNonStaticOperationParametersAreValid,"
				+ "InheritedStaticAndNonStaticOperationNamesAreUnique,"
				+ "NeedToOverrideMultipleNonStaticOperationImplementations,"
				+ "NeedToOverrideMultipleStaticOperationImplementations");

		TransferObjectType targetType = newTransferObjectTypeBuilder().withName("targetType").build();
		
		Operation static1 = newOperationBuilder().withName("static")
				.withModifier(OperationModifier.STATIC)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();

		Operation static2 = newOperationBuilder().withName("static")
				.withModifier(OperationModifier.STATIC)
				.withBinding("")
				.withOutput(newParameterBuilder().withName("output").withTarget(targetType).build())
				.build();
		
		Operation operation1 = newOperationBuilder().withName("operation")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();

		Operation operation2 = newOperationBuilder().withName("operation")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withOutput(newParameterBuilder().withName("output").withTarget(targetType).build())
				.build();
		
		Operation static3 = newOperationBuilder().withName("unique")
				.withModifier(OperationModifier.STATIC)
				.withBinding("")
				.withOutput(newParameterBuilder().withName("output").withTarget(targetType).build())
				.build();
		
		Operation operation3 = newOperationBuilder().withName("unique")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();
		
		Operation staticToOverride1 = newOperationBuilder().withName("staticToOverride")
				.withModifier(OperationModifier.STATIC)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();

		Operation staticToOverride2 = newOperationBuilder().withName("staticToOverride")
				.withModifier(OperationModifier.STATIC)
				.withBinding("")
				.withInput(newParameterBuilder().withName("output").withTarget(targetType).build())
				.build();
		
		Operation operationToOverride1 = newOperationBuilder().withName("operationToOverride")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();

		Operation operationToOverride2 = newOperationBuilder().withName("operationToOverride")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();
		
		Operation directOperation1 = newOperationBuilder().withName("direct")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();

		Operation directOperation2 = newOperationBuilder().withName("direct")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();
		
		Operation staticDirect1 = newOperationBuilder().withName("staticDirect")
				.withModifier(OperationModifier.STATIC)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();

		Operation staticDirect2 = newOperationBuilder().withName("staticDirect")
				.withModifier(OperationModifier.STATIC)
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
		
		Model m = newModelBuilder().withName("M")
				.withElements(ImmutableList.of(child1, child2, grandParent1, grandParent2, parent1, parent2, parent3, targetType))
				.build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("InheritedStaticOperationParametersAreValid|Inherited static operations of child2 must have the same parameters.",
				"InheritedNonStaticOperationParametersAreValid|Inherited operations of child2 must have the same parameters.",
				"InheritedStaticAndNonStaticOperationNamesAreUnique|child2 is inheriting static and non static operations of the same name.",
				"NeedToOverrideMultipleNonStaticOperationImplementations|Operations in child2 must be implemented, because more than one implementations of the same operations are inherited",
				"NeedToOverrideMultipleStaticOperationImplementations|Static operations in child2 must be implemented, because more than one implementations of the same operations are inherited"),
				Collections.emptyList());
	}

	@Test
	void testOperationInheritanceInTransferObjectType() throws Exception {
		log.info("Testing constraint: InheritedStaticOperationParametersAreValid,"
				+ "InheritedNonStaticOperationParametersAreValid,"
				+ "InheritedStaticAndNonStaticOperationNamesAreUnique,"
				+ "NeedToOverrideMultipleNonStaticOperationImplementations,"
				+ "NeedToOverrideMultipleStaticOperationImplementations");

		TransferObjectType targetType = newTransferObjectTypeBuilder().withName("targetType").build();
		
		Operation static1 = newOperationBuilder().withName("static")
				.withModifier(OperationModifier.STATIC)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();

		Operation static2 = newOperationBuilder().withName("static")
				.withModifier(OperationModifier.STATIC)
				.withBinding("")
				.withOutput(newParameterBuilder().withName("output").withTarget(targetType).build())
				.build();
		
		Operation operation1 = newOperationBuilder().withName("operation")
				.withModifier(OperationModifier.NONE)
				.withBound(true)
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();
		
		Operation operation1binding = newOperationBuilder().withName("operation1binding")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();
		
		operation1.setBinding(operation1binding.getFQName());
		
		Operation operation2 = newOperationBuilder().withName("operation")
				.withModifier(OperationModifier.NONE)
				.withBound(true)
				.withOutput(newParameterBuilder().withName("output").withTarget(targetType).build())
				.build();
		
		Operation operation2binding = newOperationBuilder().withName("operation2binding")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withOutput(newParameterBuilder().withName("output").withTarget(targetType).build())
				.build();
		
		operation2.setBinding(operation2binding.getFQName());
		
		Operation static3 = newOperationBuilder().withName("unique")
				.withModifier(OperationModifier.STATIC)
				.withBinding("")
				.withOutput(newParameterBuilder().withName("output").withTarget(targetType).build())
				.build();
		
		Operation operation3 = newOperationBuilder().withName("unique")
				.withModifier(OperationModifier.NONE)
				.withBound(true)
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();
		
		Operation operation3binding = newOperationBuilder().withName("operation3binding")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();
		
		operation3.setBinding(operation3binding.getFQName());
		
		Operation staticToOverride1 = newOperationBuilder().withName("staticToOverride")
				.withModifier(OperationModifier.STATIC)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();

		Operation staticToOverride2 = newOperationBuilder().withName("staticToOverride")
				.withModifier(OperationModifier.STATIC)
				.withBinding("")
				.withInput(newParameterBuilder().withName("output").withTarget(targetType).build())
				.build();
		
		Operation operationToOverride1 = newOperationBuilder().withName("operationToOverride")
				.withModifier(OperationModifier.NONE)
				.withBound(true)
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();
		
		Operation operationToOverride1binding = newOperationBuilder().withName("operationToOverride1binding")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();
		
		operationToOverride1.setBinding(operationToOverride1binding.getFQName());

		Operation operationToOverride2 = newOperationBuilder().withName("operationToOverride")
				.withModifier(OperationModifier.NONE)
				.withBound(true)
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();
		
		Operation operationToOverride2binding = newOperationBuilder().withName("operationToOverride2binding")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();
		
		operationToOverride2.setBinding(operationToOverride2binding.getFQName());
		
		Operation directOperation1 = newOperationBuilder().withName("direct")
				.withModifier(OperationModifier.NONE)
				.withBound(true)
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();
		
		Operation directOperation1binding = newOperationBuilder().withName("directOperation1binding")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();
		
		directOperation1.setBinding(directOperation1binding.getFQName());
		
		Operation directOperation2 = newOperationBuilder().withName("direct")
				.withModifier(OperationModifier.NONE)
				.withBound(true)
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();
		
		Operation directOperation2binding = newOperationBuilder().withName("directOperation2binding")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();
		
		directOperation2.setBinding(directOperation2binding.getFQName());
		
		Operation staticDirect1 = newOperationBuilder().withName("staticDirect")
				.withModifier(OperationModifier.STATIC)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(targetType).build())
				.build();

		Operation staticDirect2 = newOperationBuilder().withName("staticDirect")
				.withModifier(OperationModifier.STATIC)
				.withBinding("")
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
		
		Model m = newModelBuilder().withName("M")
				.withElements(ImmutableList.of(child1, child2, grandParent1, grandParent2, parent1, parent2, parent3, targetType,
											childTO1, childTO2, grandParentTO1, grandParentTO2, parentTO1, parentTO2, parentTO3))
				.build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("InheritedStaticOperationParametersAreValid|Inherited static operations of childTO2 must have the same parameters.",
				"InheritedNonStaticOperationParametersAreValid|Inherited operations of childTO2 must have the same parameters.",
				"InheritedStaticAndNonStaticOperationNamesAreUnique|childTO2 is inheriting static and non static operations of the same name.",
				"NeedToOverrideMultipleNonStaticOperationImplementations|Operations in childTO2 must be implemented, because more than one implementations of the same operations are inherited",
				"NeedToOverrideMultipleStaticOperationImplementations|Static operations in childTO2 must be implemented, because more than one implementations of the same operations are inherited"),
				Collections.emptyList());
	}
	
	@Test
	void testAllRequiredFeaturesHaveBindingIfCreatable() throws Exception {
		log.info("Testing constraint: AllRequiredFeaturesHaveBindingIfCreatable");
	
		NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
		
		EntityType order = newEntityTypeBuilder().withName("order").build();
		Mapping m1 = newMappingBuilder().withTarget(order).build();
		order.setMapping(m1);
		
		EntityType orderDetailBase = newEntityTypeBuilder().withName("orderDetailBase").build();
		Mapping m2 = newMappingBuilder().withTarget(orderDetailBase).build();
		orderDetailBase.setMapping(m2);
		
		Generalization g1 = newGeneralizationBuilder().withTarget(orderDetailBase).build();
		EntityType orderDetail = newEntityTypeBuilder().withName("orderDetail")
				.withGeneralizations(g1).build();
		Mapping m3 = newMappingBuilder().withTarget(orderDetail).build();
		orderDetail.setMapping(m3);
		
		EntityType product = newEntityTypeBuilder().withName("product").build();
		Mapping m4 = newMappingBuilder().withTarget(product).build();
		product.setMapping(m4);
		
		Mapping m5 = newMappingBuilder().withTarget(order).build();
		TransferObjectType orderInfo = newTransferObjectTypeBuilder()
				.withName("orderInfo")
				.withMapping(m5)
				.build();
		
		Mapping m7 = newMappingBuilder().withTarget(orderDetail).build();
		TransferObjectType orderItem = newTransferObjectTypeBuilder()
				.withName("orderItem")
				.withMapping(m7)
				.build();
		
		DataMember unitPrice = newDataMemberBuilder().withName("unitPrice").withDataType(numeric).withRequired(true).build();
		unitPrice.setBinding(unitPrice);
		orderDetailBase.getAttributes().add(unitPrice);
		
		DataMember quantity = newDataMemberBuilder().withName("quantity").withDataType(numeric).withRequired(true).build();
		quantity.setBinding(quantity);
		orderDetail.getAttributes().add(quantity);
		
		OneWayRelationMember details = newOneWayRelationMemberBuilder().withName("details").withTarget(orderDetail)
				.withContainment(true).withAggregation(true).build();
		details.setBinding(details);
		order.getRelations().add(details);
		
		OneWayRelationMember products = newOneWayRelationMemberBuilder().withName("products").withTarget(product).withContainment(false)
				.withLower(1).withUpper(1).build();
		products.setBinding(products);
		orderDetail.getRelations().add(products);
		
		OneWayRelationMember items = newOneWayRelationMemberBuilder().withName("items").withTarget(orderItem).withAggregation(true)
				.withRelationMemberType(RelationMemberType.BOUND)
				.withCreateable(true)
				.build();
		items.setBinding(details);
		orderInfo.getRelations().add(items);
		
    	Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(
    			numeric, order, orderDetail, product, orderInfo, orderItem, orderDetailBase
    			)).build();
    	
		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("AllRequiredFeaturesHaveBindingIfCreatable|orderItem is used by create operation and excludes required features: unitPrice, quantity, products"),
				Collections.emptyList());
	}
	
	@Test
	void testBoundAggregationOnBothSidesAreNotAllowed() throws Exception {
		log.info("Testing constraint: AggregationOnBothSidesAreNotAllowed");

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

		OneWayRelationMember thisBound = newOneWayRelationMemberBuilder().withName("thisBound").withAggregation(true)
				.withBinding(thisRelation)
				.withTarget(thatTransfer)
				.withRelationMemberType(RelationMemberType.BOUND)
				.build();
		thisTransfer.getRelations().add(thisBound);
		
		OneWayRelationMember thatBound = newOneWayRelationMemberBuilder().withName("thatBound").withAggregation(true)
				.withBinding(thatRelation)
				.withTarget(thisTransfer)
				.withRelationMemberType(RelationMemberType.BOUND)
				.build();
		thatTransfer.getRelations().add(thatBound);
		
		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(thisType, thatType, thisTransfer, thatTransfer)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of(
						"AggregationOnBothSidesAreNotAllowed|Aggregation: thisBound between two transfer objects is not allowed if the aggregations are are bound to two way relation partners.",
						"AggregationOnBothSidesAreNotAllowed|Aggregation: thatBound between two transfer objects is not allowed if the aggregations are are bound to two way relation partners."),
				Collections.emptyList());
	}
}
