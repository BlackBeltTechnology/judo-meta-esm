package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newBoundOperationBuilder;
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
import hu.blackbelt.judo.meta.esm.operation.BoundOperation;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.DataMemberType;
import hu.blackbelt.judo.meta.esm.structure.EntitySequence;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.Generalization;
import hu.blackbelt.judo.meta.esm.structure.InvariantConstraint;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationMemberType;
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
		runEpsilon(ImmutableList.of("InheritanceIsNotRecursive|Type E1 is recursive",
				"InheritanceIsNotRecursive|Type E2 is recursive",
				"InheritanceIsNotRecursive|Type E3 is recursive"), Collections.emptyList());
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
		DataMember property1 = newDataMemberBuilder().withName("member").withDataType(str).withDefaultExpression("")
				.withGetterExpression("").build();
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
		runEpsilon(ImmutableList.of("InheritingNamedElementsOfTheSameNameIsNotAllowed|"
				+ "Type: entityType has inherited named elements of the same name."), Collections.emptyList());
	}

	@Test
	void testInheritingNamedElementsOfTheSameNameIsNotAllowedTransferObjectType() throws Exception {
		log.info("Testing constraint: InheritingNamedElementsOfTheSameNameIsNotAllowed");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
		DataMember property1 = newDataMemberBuilder().withName("member").withDataType(str).withDefaultExpression("")
				.withGetterExpression("").build();
		TransferObjectType parent1 = newTransferObjectTypeBuilder().withName("parent1").withAttributes(property1)
				.build();

		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();
		EntityType entityType1 = newEntityTypeBuilder().withName("entityType1").build();
		entityType1.setMapping(newMappingBuilder().withTarget(entityType1).build());
		target.setMapping(newMappingBuilder().withTarget(entityType1).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("member").withDefaultExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withGetterExpression("").withRangeExpression("").withTarget(target).build();

		TransferObjectType parent2 = newTransferObjectTypeBuilder().withName("parent2").withRelations(relation).build();
		EntityType entityType2 = newEntityTypeBuilder().withName("entityType2").build();
		entityType2.setMapping(newMappingBuilder().withTarget(entityType2).build());
		parent2.setMapping(newMappingBuilder().withTarget(entityType2).build());
		
		Generalization gen1 = newGeneralizationBuilder().withTarget(parent1).build();
		Generalization gen2 = newGeneralizationBuilder().withTarget(parent2).build();

		TransferObjectType type = newTransferObjectTypeBuilder().withName("type")
				.withGeneralizations(ImmutableList.of(gen1, gen2)).build();
		type.setMapping(newMappingBuilder().withTarget(entityType2).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(type, parent1, parent2, str, target, entityType1, entityType2))
				.build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("InheritingNamedElementsOfTheSameNameIsNotAllowed|"
				+ "Type: type has inherited named elements of the same name."), Collections.emptyList());
	}

	// dataMember.evl
	@Test
	void testInheritedNamesAndOwnDataMemberNameAreUnique() throws Exception {
		log.info("Testing constraint: InheritedNamesAndOwnDataMemberNameAreUnique");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember member1 = newDataMemberBuilder().withName("member1").withDataType(str).withDefaultExpression("")
				.withGetterExpression("").build();
		member1.setBinding(member1);
		EntityType grandParent = newEntityTypeBuilder().withName("grandParent").withAttributes(member1).build();
		grandParent.setMapping(newMappingBuilder().withTarget(grandParent).build());

		DataMember member2 = newDataMemberBuilder().withName("member2").withDataType(str).withDefaultExpression("")
				.withGetterExpression("").build();
		member2.setBinding(member2);
		EntityType parent = newEntityTypeBuilder().withName("parent").withAttributes(member2).build();
		parent.setMapping(newMappingBuilder().withTarget(parent).build());

		DataMember member3 = newDataMemberBuilder().withName("member1").withDataType(str).withDefaultExpression("")
				.withGetterExpression("").build();
		member3.setBinding(member3);

		DataMember member4 = newDataMemberBuilder().withName("member2").withDataType(str).withDefaultExpression("")
				.withGetterExpression("").build();
		member4.setBinding(member4);

		EntityType child = newEntityTypeBuilder().withName("child").withAttributes(ImmutableList.of(member3, member4))
				.build();
		child.setMapping(newMappingBuilder().withTarget(child).build());

		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());
		parent.getGeneralizations().add(newGeneralizationBuilder().withTarget(grandParent).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(grandParent, parent, child)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"InheritedNamesAndOwnDataMemberNameAreUnique|"
						+ "Data member: member1 (in: child) has the same name as inherited content(s) of type: child",
				"InheritedNamesAndOwnDataMemberNameAreUnique|"
						+ "Data member: member2 (in: child) has the same name as inherited content(s) of type: child"),
				Collections.emptyList());
	}

	// dataMember.evl: kind = property
	@Test
	void testGetterIsNotEmptyIfDataMemberTypeIsProperty() throws Exception {
		log.info("Testing constraint: GetterIsNotEmptyIfDataMemberTypeIsProperty");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember member1 = newDataMemberBuilder().withName("member1").withDataType(str)
				.withDataMemberType(DataMemberType.PROPERTY).withDefaultExpression("").withGetterExpression("").build();
		member1.setBinding(member1);
		DataMember member2 = newDataMemberBuilder().withName("member2").withDataType(str)
				.withDataMemberType(DataMemberType.PROPERTY).withDefaultExpression("").build();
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
	void testCannotHaveBindingIfKindIsPropertyDataMember() throws Exception {
		log.info("Testing constraint: CannotHaveBindingIfKindIsProperty");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember member1 = newDataMemberBuilder().withName("member1").withDataType(str)
				.withDataMemberType(DataMemberType.PROPERTY).withDefaultExpression("").withGetterExpression("exp").build();
		DataMember member2 = newDataMemberBuilder().withName("member2").withDataType(str)
				.withDataMemberType(DataMemberType.PROPERTY).withDefaultExpression("").withGetterExpression("exp").build();
		member1.setBinding(member2);
		member2.setBinding(member1);

		EntityType entityType = newEntityTypeBuilder().withName("entityType")
				.withAttributes(ImmutableList.of(member1, member2)).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(), ImmutableList.of(
				"BindingIsSelfIfTypeIsPropertyAndOwnerIsEntityType|Data member: member1 (in entity type: entityType) must bind itself, if type is property.",
				"BindingIsSelfIfTypeIsPropertyAndOwnerIsEntityType|Data member: member2 (in entity type: entityType) must bind itself, if type is property.")
				);
	}

	@Test
	void testContainerHasMappingIfTypeIsProperty() throws Exception {
		log.info("Testing constraint: ContainerHasMappingIfTypeIsProperty");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember member = newDataMemberBuilder().withName("member").withDataType(str)
				.withDataMemberType(DataMemberType.PROPERTY).withDefaultExpression("").withGetterExpression("getter").build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withAttributes(member).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, str)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("ContainerHasMappingIfTypeIsProperty|Data member: member cannot be property, because the container: transferObjectType does not have mapping."),
				Collections.emptyList());
	}

	// dataMember.evl: kind = bound
	@Test
	void testContainerIsNotEntityTypeIfTypeIsBound() throws Exception {
		log.info("Testing constraint: ContainerIsNotEntityTypeIfTypeIsBound");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str).withDataMemberType(DataMemberType.BOUND)
				.withDefaultExpression("").withGetterExpression("").build();

		DataMember attribute = newDataMemberBuilder().withName("attribute").withDataType(str)
				.withDataMemberType(DataMemberType.ATTRIBUTE).withDefaultExpression("").withGetterExpression("").build();
		attribute.setBinding(attribute);

		bound.setBinding(attribute);

		EntityType parent = newEntityTypeBuilder().withName("parent").withAttributes(attribute).build();
		parent.setMapping(newMappingBuilder().withTarget(parent).build());

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withAttributes(bound).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		entityType.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str, parent)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("ContainerIsNotEntityTypeIfTypeIsBound|Type of data member: bound (in: entityType) cannot be bound if the container is entity type."),
				Collections.emptyList());
	}

	@Test
	void testBindingIsDefinedIfTypeIsBoundDataMember() throws Exception {
		log.info("Testing constraint: BindingIsDefinedIfTypeIsBound");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str).withDataMemberType(DataMemberType.BOUND)
				.withDefaultExpression("").withGetterExpression("").build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withAttributes(bound).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, str)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("BindingIsDefinedIfTypeIsBound|"
				+ "Data member: bound (in: transferObjectType) must have binding, if data member type is bound.",
				"ContainerHasMappingIfTypeIsBound|Container of data member: bound (in: transferObjectType) must have mapping, if binding is defined."),
				Collections.emptyList());
	}

	// dataMember.evl: kind = attribute
	@Test
	void testBindingIsSelfIfKindIsAttribute() throws Exception {
		log.info("Testing constraint: BindingIsSelfIfKindIsAttribute");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember attribute1 = newDataMemberBuilder().withName("attribute1").withDataType(str)
				.withDataMemberType(DataMemberType.ATTRIBUTE).withDefaultExpression("").withGetterExpression("").build();

		DataMember attribute2 = newDataMemberBuilder().withName("attribute2").withDataType(str)
				.withDataMemberType(DataMemberType.ATTRIBUTE).withDefaultExpression("").withGetterExpression("").build();
		attribute2.setBinding(attribute2);

		attribute1.setBinding(attribute2);

		EntityType parent = newEntityTypeBuilder().withName("parent").withAttributes(attribute2).build();
		parent.setMapping(newMappingBuilder().withTarget(parent).build());

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withAttributes(attribute1).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		entityType.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str, parent)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(),
				ImmutableList.of("BindingIsSelfIfTypeIsAttributeAndOwnerIsEntityType|Binding of data member: attribute1 (in: entityType) must be itself, if type is attribute."));
	}

	// dataMember.evl: binding is defined
	@Test
	void testContainerHasMappingIfTypeIsBound() throws Exception {
		log.info("Testing constraint: ContainerHasMappingIfTypeIsBound");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str).withDataMemberType(DataMemberType.BOUND)
				.withDefaultExpression("").withGetterExpression("").build();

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

		DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str).withDataMemberType(DataMemberType.BOUND)
				.withDefaultExpression("").withGetterExpression("").build();

		DataMember attribute = newDataMemberBuilder().withName("attribute").withDataType(str)
				.withDataMemberType(DataMemberType.ATTRIBUTE).withDefaultExpression("").withGetterExpression("").build();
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
		log.info("Testing constraint: BindingDataTypeIsValid");

		StringType str1 = newStringTypeBuilder().withName("str1").withMaxLength(256).build();
		StringType str2 = newStringTypeBuilder().withName("str2").withMaxLength(128).build();

		DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str1).withDataMemberType(DataMemberType.BOUND)
				.withDefaultExpression("").withGetterExpression("").build();

		DataMember attribute = newDataMemberBuilder().withName("attribute").withDataType(str2)
				.withDataMemberType(DataMemberType.ATTRIBUTE).withDefaultExpression("").withGetterExpression("").build();
		attribute.setBinding(attribute);

		bound.setBinding(attribute);

		EntityType entityType1 = newEntityTypeBuilder().withName("entityType").withAttributes(attribute).build();
		entityType1.setMapping(newMappingBuilder().withTarget(entityType1).build());

		TransferObjectType transferObject = newTransferObjectTypeBuilder().withName("transferObject")
				.withMapping(newMappingBuilder().withTarget(entityType1).build()).withAttributes(bound).build();

		Model m = newModelBuilder().withName("M")
				.withElements(ImmutableList.of(entityType1, str1, str2, transferObject)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("BindingDataTypeIsValid|"
				+ "Data type of data member: bound (in: transferObject) must match the data type of its binding: attribute"),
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
				ImmutableList.of("StaticDataNamesAreUnique|Static data name is not unique: data",
						"StaticDataNamesAreUnique|Static data name is not unique: Data"));
	}

	@Test
	void testStaticDataGetterCannotBeEmpty() throws Exception {
		log.info("Testing constraint: StaticDataGetterCannotBeEmpty");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
		StaticData staticData1 = newStaticDataBuilder().withName("data").withDataType(str).withGetterExpression("")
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
				.withTarget(transferTarget)
				.withLower(-2).withUpper(1).build();

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation").withDefaultExpression("")
				.withGetterExpression("").withRangeExpression("").withLower(-2).withUpper(1).withContainment(true)
				.withAggregation(true)
				.withTarget(target).build();

		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, statNav, target, transferTarget, mapping)).build();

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
				.withTarget(transferTarget)
				.withLower(2).withUpper(1).build();

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation").withDefaultExpression("")
				.withGetterExpression("").withRangeExpression("").withLower(2).withUpper(1).withTarget(target).build();

		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, statNav, target, transferTarget, mapping)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"LowerMustBeLessOrEqualToUpper|Lower (2) must be less or equal to upper (1) of attribute: statNav",
				"LowerMustBeLessOrEqualToUpper|Lower (2) must be less or equal to upper (1) of attribute: relation"),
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
				.withTarget(transferTarget)
				.withLower(0).withUpper(0).build();

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation").withDefaultExpression("")
				.withGetterExpression("").withRangeExpression("").withLower(0).withUpper(0).withContainment(true).withAggregation(true)
				.withTarget(target).build();

		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, statNav, target, transferTarget, mapping)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("CardinalityUpperIsAtLeastOne|Invalid upper attribute of statNav",
						"CardinalityUpperIsAtLeastOne|Invalid upper attribute of relation"),
				Collections.emptyList());
	}

	// staticNavigation.evl
	@Test
	void testStaticNavigationNamesAreUnique() throws Exception {
		log.info("Testing critique: StaticNavigationNamesAreUnique");

		TransferObjectType transferTarget1 = newTransferObjectTypeBuilder().withName("transferTarget1").build();
		EntityType mapping1 = newEntityTypeBuilder().withName("mapping1").build();
		mapping1.setMapping(newMappingBuilder().withTarget(mapping1).build());
		transferTarget1.setMapping(newMappingBuilder().withTarget(mapping1).build());
		
		StaticNavigation staticNavigation1 = newStaticNavigationBuilder().withName("navigation")
				.withTarget(transferTarget1)
				.withGetterExpression("exp").build();
		
		Package p1 = newPackageBuilder().withName("p1").withElements(ImmutableList.of(staticNavigation1,transferTarget1,mapping1)).build();

		TransferObjectType transferTarget2 = newTransferObjectTypeBuilder().withName("transferTarget2").build();
		EntityType mapping2 = newEntityTypeBuilder().withName("mapping2").build();
		mapping2.setMapping(newMappingBuilder().withTarget(mapping2).build());
		transferTarget2.setMapping(newMappingBuilder().withTarget(mapping2).build());
		
		StaticNavigation staticNavigation2 = newStaticNavigationBuilder().withName("Navigation")
				.withTarget(transferTarget2)
				.withGetterExpression("exp").build();
		Package p2 = newPackageBuilder().withName("p2").withElements(ImmutableList.of(staticNavigation2, transferTarget2,mapping2)).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(p1, p2)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(),
				ImmutableList.of("StaticNavigationNamesAreUnique|Static navigation name is not unique: navigation",
						"StaticNavigationNamesAreUnique|Static navigation name is not unique: Navigation"));
	}

	@Test
	void testStaticNavigationGetterCannotBeEmpty() throws Exception {
		log.info("Testing constraint: StaticNavigationGetterCannotBeEmpty");

		TransferObjectType transferTarget = newTransferObjectTypeBuilder().withName("transferTarget").build();
		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		transferTarget.setMapping(newMappingBuilder().withTarget(mapping).build());
		
		StaticNavigation staticNavigation = newStaticNavigationBuilder().withName("navigation")
				.withTarget(transferTarget)
				.withGetterExpression("").build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(staticNavigation, transferTarget, mapping)).build();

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

		OneWayRelationMember r1 = newOneWayRelationMemberBuilder().withName("relation1").withDefaultExpression("")
				.withRangeExpression("").withGetterExpression("").withTarget(target1).build();
		r1.setBinding(r1);

		EntityType grandParent = newEntityTypeBuilder().withName("grandParent").withRelations(r1).build();
		grandParent.setMapping(newMappingBuilder().withTarget(grandParent).build());

		OneWayRelationMember r2 = newOneWayRelationMemberBuilder().withName("Relation2").withDefaultExpression("")
				.withRangeExpression("").withGetterExpression("").withTarget(target2).build();
		r2.setBinding(r2);

		EntityType parent = newEntityTypeBuilder().withName("parent").withRelations(r2).build();
		parent.setMapping(newMappingBuilder().withTarget(parent).build());

		OneWayRelationMember r3 = newOneWayRelationMemberBuilder().withName("relation1").withDefaultExpression("")
				.withRangeExpression("").withGetterExpression("").withTarget(target3).build();
		r3.setBinding(r3);

		OneWayRelationMember r4 = newOneWayRelationMemberBuilder().withName("Relation2").withDefaultExpression("")
				.withRangeExpression("").withGetterExpression("").withTarget(target4).build();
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
								+ "Relation: relation1 has the same name as inherited content(s) of type: child",
						"InheritedNamesAndOwnRelationNameAreUnique|"
								+ "Relation: Relation2 has the same name as inherited content(s) of type: child"),
				Collections.emptyList());
	}

	@Test
	void testRelationFeautureOfEntityTypeTargetsEntityType() throws Exception {
		log.info("Testing constraint: RelationFeautureOfEntityTypeTargetsEntityType");

		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		
		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(mapping).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation").withDefaultExpression("")
				.withGetterExpression("").withRangeExpression("").withTarget(target).build();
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

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation").withDefaultExpression("")
				.withGetterExpression("").withRangeExpression("").withTarget(target).withReverseCascadeDelete(true)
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
				.withRelationMemberType(RelationMemberType.RELATION).withReverseCascadeDelete(true).withDefaultExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withGetterExpression("")
				.withRangeExpression("").withTarget(target).build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withRelations(relation).build();
		transferObjectType.setMapping(newMappingBuilder().withTarget(target).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("ReverseCascadeDeleteIsFalseIfContainerIsTransferObjectType|"
				+ "Relation feature: relation (in: transferObjectType) cannot be reverse cascade delete, because container is transfer object type and not entity type."),
				Collections.emptyList());
	}

/*	@Test
	void testTargetIsMappedIfCreateableOrUpdateableOrDeleteable() throws Exception {
		log.info("Testing constraint: TargetIsMappedIfCreateableAndContainment");

		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();
		EntityType targetMapping = newEntityTypeBuilder().withName("targetMapping").build();
		targetMapping.setMapping(newMappingBuilder().withTarget(targetMapping).build());
		target.setMapping(newMappingBuilder().withTarget(targetMapping).build());

		OneWayRelationMember relation1 = newOneWayRelationMemberBuilder().withName("relation1")
				.withRelationMemberType(RelationMemberType.RELATION).withReverseCascadeDelete(false).withContainment(true)
				.withCreateable(true).withDeleteable(false).withUpdateable(false).withDefaultExpression("")
				.withGetterExpression("get").withRangeExpression("").withTarget(target).build();
		relation1.setBinding(relation1);

		OneWayRelationMember relation2 = newOneWayRelationMemberBuilder().withName("relation2")
				.withRelationMemberType(RelationMemberType.RELATION).withReverseCascadeDelete(false).withContainment(true)
				.withCreateable(false).withDeleteable(false).withUpdateable(true).withDefaultExpression("")
				.withGetterExpression("get").withRangeExpression("").withTarget(target).build();
		relation2.setBinding(relation2);

		OneWayRelationMember relation3 = newOneWayRelationMemberBuilder().withName("relation3")
				.withRelationMemberType(RelationMemberType.RELATION).withReverseCascadeDelete(false).withContainment(true)
				.withCreateable(false).withDeleteable(true).withUpdateable(false).withDefaultExpression("")
				.withGetterExpression("get").withRangeExpression("").withTarget(target).build();
		relation3.setBinding(relation3);

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withRelations(ImmutableList.of(relation1, relation2, relation3)).build();
		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		transferObjectType.setMapping(newMappingBuilder().withTarget(mapping).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, target, targetMapping, mapping)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"TargetIsMappedIfCreateable|Owner and target of relation feature: relation1 (in: transferObjectType) must be mapped, if createable.",
				"TargetIsMappedIfUpdateable|Owner and target of relation feature: relation2 (in: transferObjectType) must be mapped, if updateable.",
				"TargetIsMappedIfDeleteable|Owner and target of relation feature: relation3 (in: transferObjectType) must be mapped, if deleteable.",
				"NotCreateableIfOwnerIsTransferObjectTypeAndKindIsRelation|One way relation member: relation1 (in: transferObjectType) cannot be createable if owner is transfer object type and kind is relation.",
				"NotDeleteableIfOwnerIsTransferObjectTypeAndKindIsRelation|One way relation member: relation3 (in: transferObjectType) cannot be deleteable if owner is transfer object type and kind is relation.",
				"NotUpdateableIfOwnerIsTransferObjectTypeAndKindIsRelation|One way relation member: relation2 (in: transferObjectType) cannot be updateable if owner is transfer object type and kind is relation."),
				Collections.emptyList());
	}*/

	// oneWayRelationMember.evl: kind = property
	@Test
	void testReverseCascadeDeleteIsFalseIfTypeIsProperty() throws Exception {
		log.info("Testing constraint: ReverseCascadeDeleteIsFalseIfTypeIsProperty");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.PROPERTY).withReverseCascadeDelete(true).withDefaultExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withGetterExpression("get")
				.withRangeExpression("").withTarget(target).build();
		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("ReverseCascadeDeleteIsFalseIfTypeIsProperty|One way relation member: relation (in: entityType) cannot be reverse cascade delete, if type is property."),
				Collections.emptyList());
	}

	@Test
	void testContainmentIsFalseIfTypeIsProperty() throws Exception {
		log.info("Testing constraint: ContainmentIsFalseIfTypeIsProperty");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.PROPERTY).withContainment(true).withDefaultExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withGetterExpression("get")
				.withRangeExpression("").withTarget(target).build();
		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("ContainmentIsFalseIfTypeIsProperty|One way relation member: relation (in: entityType) cannot be containment, if type is property."),
				Collections.emptyList());
	}

	@Test
	void testGetterIsNotEmptyIfOneWayRelationMemberTypeIsProperty() throws Exception {
		log.info("Testing constraint: GetterIsNotEmptyIfKindIsProperty");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.PROPERTY).withDefaultExpression("").withGetterExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withRangeExpression("")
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
		log.info("Testing constraint: BindingIsSelfIfKindIsPropertyAndOwnerIsEntityType");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.PROPERTY).withDefaultExpression("").withGetterExpression("exp")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withRangeExpression("")
				.withTarget(target).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(),
				ImmutableList.of("BindingIsSelfIfTypeIsPropertyAndOwnerIsEntityType|"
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
				.withRelationMemberType(RelationMemberType.PROPERTY).withDefaultExpression("").withGetterExpression("exp")
				.withRangeExpression("").withTarget(target).withCreateable(false).withDeleteable(false)
				.withUpdateable(false).build();
		relation.setBinding(relation);

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withRelations(ImmutableList.of(relation)).build();
		EntityType entityType2 = newEntityTypeBuilder().withName("mapping2").build();
		entityType2.setMapping(newMappingBuilder().withTarget(entityType2).build());
		transferObjectType.setMapping(newMappingBuilder().withTarget(entityType2).build());


		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, target, entityType1, entityType2))
				.build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(),
				ImmutableList.of("BindingIsNotSetIfTypeIsPropertyAndOwnerIsTransferObjectType|Binding of one way relation member: relation (in: transferObjectType) cannot be set, if type is property and owner is not entity type."));
	}

	@Test
	void testNotCreateableIfOneWayRelationMemberTypeIsProperty() throws Exception {
		log.info("Testing constraint: NotCreateableIfOneWayRelationMemberTypeIsProperty");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.PROPERTY).withDefaultExpression("").withGetterExpression("exp")
				.withCreateable(true).withDeleteable(false).withUpdateable(false).withRangeExpression("")
				.withTarget(target).build();
		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(),
				ImmutableList.of("NotCreateableIfOneWayRelationMemberTypeIsProperty|"
				+ "One way relation member: relation (in: entityType) cannot be createable, if type is property.")
				);
	}

	@Test
	void testContainerHasMappingIfTypeIsPropertyAndOwnerIsTransferObjectType() throws Exception {
		log.info("Testing constraint: ContainerHasMappingIfTypeIsPropertyAndOwnerIsTransferObjectType");

		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();
		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
		target.setMapping(newMappingBuilder().withTarget(entityType).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.PROPERTY).withDefaultExpression("").withGetterExpression("exp")
				.withRangeExpression("").withTarget(target).withCreateable(false).withDeleteable(false)
				.withUpdateable(false).build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withRelations(ImmutableList.of(relation)).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("ContainerHasMappingIfTypeIsPropertyAndOwnerIsTransferObjectType|"
				+ "Container: transferObjectType must have mapping, because its one way relation member: relation is property."),
				Collections.emptyList());
	}

	// oneWayRelationMember.evl: kind = relation
/*	@Test
	void testContainmentIfOwnerIsMappedAndTargetIsNotMapped() throws Exception {
		log.info("Testing constraint: ContainmentIfOwnerIsMappedAndTargetIsNotMapped");

		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.RELATION).withDefaultExpression("").withGetterExpression("")
				.withRangeExpression("").withTarget(target).withCreateable(false).withDeleteable(false)
				.withUpdateable(false).build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withRelations(ImmutableList.of(relation)).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		transferObjectType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, target, entityType))
				.build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(),
				ImmutableList.of(
				"ContainmentIfOwnerIsMappedAndTargetIsNotMapped|One way relation member: relation (in: transferObjectType) must be aggregation, if target is not mapped."));
	}*/

	@Test
	void testOwnerMustBeMappedIfAggregationIsFalse() throws Exception {
		log.info("Testing constraint: OwnerMustBeMappedIfAggregationIsFalse");

		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();

		EntityType targetOfTarget = newEntityTypeBuilder().withName("targetOfTarget").build();
		targetOfTarget.setMapping(newMappingBuilder().withTarget(targetOfTarget).build());

		target.setMapping(newMappingBuilder().withTarget(targetOfTarget).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation").withContainment(false)
				.withRelationMemberType(RelationMemberType.RELATION).withDefaultExpression("").withGetterExpression("")
				.withRangeExpression("").withTarget(target).withCreateable(false).withDeleteable(false)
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
				.withRelationMemberType(RelationMemberType.RELATION).withDefaultExpression("").withGetterExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withRangeExpression("")
				.withTarget(target).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(),
				ImmutableList.of("BindingIsSelfIfTypeIsRelationAndOwnerIsEntityType|"
				+ "One way relation member: relation (in entity type: entityType) must bind itself, if type is relation."));
	}

	@Test
	void testNotCreateableIfOwnerIsTransferObjectTypeAndKindIsRelation() throws Exception {
		log.info("Testing constraint: NotCreateableIfOwnerIsTransferObjectTypeAndKindIsRelation");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.RELATION).withDefaultExpression("").withGetterExpression("")
				.withCreateable(true).withDeleteable(false).withUpdateable(false).withRangeExpression("")
				.withTarget(target).build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withRelations(relation).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		transferObjectType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"NotCreateableIfOwnerIsTransferObjectTypeAndTypeIsRelation|One way relation member: relation (in: transferObjectType) cannot be createable if owner is transfer object type and type is relation."
				),
				Collections.emptyList());
	}

	@Test
	void testNotUpdateableIfOwnerIsTransferObjectTypeAndTypeIsRelation() throws Exception {
		log.info("Testing constraint: NotUpdateableIfOwnerIsTransferObjectTypeAndTypeIsRelation");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.RELATION).withDefaultExpression("").withGetterExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(true).withRangeExpression("")
				.withTarget(target).build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withRelations(relation).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		transferObjectType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"NotUpdateableIfOwnerIsTransferObjectTypeAndTypeIsRelation|One way relation member: relation (in: transferObjectType) cannot be updateable if owner is transfer object type and type is relation."),
				Collections.emptyList());
	}

	@Test
	void testNotDeleteableIfOwnerIsTransferObjectTypeAndKindIsRelation() throws Exception {
		log.info("Testing constraint: NotDeleteableIfOwnerIsTransferObjectTypeAndKindIsRelation");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.RELATION).withDefaultExpression("").withGetterExpression("")
				.withCreateable(false).withDeleteable(true).withUpdateable(false).withRangeExpression("")
				.withTarget(target).build();
		relation.setBinding(relation);

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withRelations(relation).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		transferObjectType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("NotDeleteableIfOwnerIsTransferObjectTypeAndTypeIsRelation|"
				+ "One way relation member: relation (in: transferObjectType) cannot be deleteable if owner is transfer object type and type is relation."),
				ImmutableList.of("BindingIsNotDefinedIfOwnerIsNotEntityTypeAndTypeIsRelation|One way relation member: relation (in: transferObjectType) cannot have binding, because its container is a transfer object type."));
	}

	// oneWayRelationMember.evl: kind = bound
	@Test
	void testBindingIsDefinedIfKindIsBoundOneWayRelationMember() throws Exception {
		log.info("Testing constraint: BindingIsSetIfOneWayRelationMemberTypeIsBound");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember bound = newOneWayRelationMemberBuilder().withName("bound")
				.withRelationMemberType(RelationMemberType.BOUND).withDefaultExpression("").withGetterExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withRangeExpression("")
				.withTarget(target).build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withRelations(bound).build();
		transferObjectType.setMapping(newMappingBuilder().withTarget(target).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType)).build();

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
				.withRelationMemberType(RelationMemberType.RELATION).withDefaultExpression("").withGetterExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withRangeExpression("")
				.withTarget(target).build();
		binding.setBinding(binding);

		entityType.getRelations().add(binding);

		OneWayRelationMember bound = newOneWayRelationMemberBuilder().withName("bound")
				.withRelationMemberType(RelationMemberType.BOUND).withDefaultExpression("").withGetterExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withRangeExpression("")
				.withTarget(target).build();

		bound.setBinding(binding);

		transferObject.getRelations().add(bound);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObject, entityType, target))
				.build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"ContainerHasMappingIfTypeIsBound|Container of one way relation member: bound (in: transferObject) must have mapping, if binding is defined."
				/*"OwnerMustBeMappedIfAggregationIsFalse|Transfer object type owner of relation feature: bound (in: transferObject) must be mapped because aggregation is false."*/),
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
				.withRelationMemberType(RelationMemberType.RELATION).withDefaultExpression("").withGetterExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withRangeExpression("")
				.withTarget(target).build();
		binding.setBinding(binding);

		EntityType wrongTarget = newEntityTypeBuilder().withName("wrongTarget").build();
		wrongTarget.setMapping(newMappingBuilder().withTarget(wrongTarget).build());
		wrongTarget.getRelations().add(binding);

		OneWayRelationMember bound = newOneWayRelationMemberBuilder().withName("bound")
				.withRelationMemberType(RelationMemberType.BOUND).withDefaultExpression("").withGetterExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withRangeExpression("")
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
				.withRelationMemberType(RelationMemberType.RELATION).withDefaultExpression("").withGetterExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withRangeExpression("")
				.withTarget(target).build();
		binding.setBinding(binding);

		entityType.getRelations().add(binding);

		EntityType wrongTarget = newEntityTypeBuilder().withName("wrongTarget").build();
		wrongTarget.setMapping(newMappingBuilder().withTarget(wrongTarget).build());

		OneWayRelationMember bound = newOneWayRelationMemberBuilder().withName("bound")
				.withRelationMemberType(RelationMemberType.BOUND).withDefaultExpression("").withGetterExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withRangeExpression("")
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
		
		OneWayRelationMember bound = newOneWayRelationMemberBuilder().withName("bound")
				.withRelationMemberType(RelationMemberType.RELATION).withDefaultExpression("").withGetterExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withRangeExpression("")
				.withTarget(targetMapping).build();

		OneWayRelationMember binding = newOneWayRelationMemberBuilder().withName("binding")
				.withRelationMemberType(RelationMemberType.BOUND).withDefaultExpression("").withGetterExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withRangeExpression("").withUpper(6)
				.withLower(2).withTarget(targetMapping).build();

		transferObject.getRelations().add(binding);
		binding.setBinding(bound);
		entityType.getRelations().add(bound);
		bound.setBinding(bound);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObject, entityType, target))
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
				.withRelationMemberType(RelationMemberType.RELATION).withDefaultExpression("").withGetterExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withRangeExpression("")
				.withTarget(target).build();
		binding.setBinding(binding);

		entityType.getRelations().add(binding);

		OneWayRelationMember bound = newOneWayRelationMemberBuilder().withName("bound")
				.withRelationMemberType(RelationMemberType.BOUND).withDefaultExpression("").withGetterExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withRangeExpression("")
				.withTarget(target).build();

		entityType.getRelations().add(bound);
		bound.setBinding(binding);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"ContainerIsNotEntityTypeIfTypeIsBound|Type of one way relation member: bound (in: entityType) cannot be bound if the container is entity type."),
				Collections.emptyList());
	}

	// oneWayRelationMember.evl: containment = true
	/*@Test
	void testDefaultAndRangeIsNotSetIfContainment() throws Exception {
		log.info("Testing constraint: DefaultAndRangeIsNotSetIfContainment");

		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();

		OneWayRelationMember relation1 = newOneWayRelationMemberBuilder().withName("relation1").withContainment(true)
				.withDefaultExpression("exp").withGetterExpression("").withRangeExpression("").withTarget(target)
				.withCreateable(false).withDeleteable(false).withUpdateable(false).build();

		OneWayRelationMember relation2 = newOneWayRelationMemberBuilder().withName("relation2").withContainment(true)
				.withDefaultExpression("").withGetterExpression("").withRangeExpression("exp").withTarget(target)
				.withCreateable(false).withDeleteable(false).withUpdateable(false).build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withRelations(ImmutableList.of(relation1, relation2)).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"DefaultAndRangeIsNotSetIfContainment|Default and range expression of one way relation member: relation1 (in: transferObjectType) must not be set if containment is true.",
				"DefaultAndRangeIsNotSetIfContainment|Default and range expression of one way relation member: relation2 (in: transferObjectType) must not be set if containment is true."),
				Collections.emptyList());
	}*/

	@Test
	void testNotContainmentAndNotReverseCascadeDelete() throws Exception {
		log.info("Testing constraint: NotContainmentAndNotReverseCascadeDelete");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withRelationMemberType(RelationMemberType.RELATION).withReverseCascadeDelete(true).withContainment(true)
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withDefaultExpression("")
				.withGetterExpression("get").withRangeExpression("").withTarget(target).build();
		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("NotContainmentAndNotReverseCascadeDelete|One way relation member: relation (in: entityType) cannot be containment, if reverse cascade delete is true."),
				ImmutableList.of("AggregationIsTrueIfContainmentIsTrue|One way relation member: relation (in: entityType) must be aggregation, if containment is true."));
	}

/*	@Test
	void testBindingIsContainmentIfCreateableOrUpdateableOrDeleteableAndAggregation() throws Exception {
		log.info("Testing constraint: BindingIsContainmentIfCreateableAndAggregation");
		log.info("Testing constraint: BindingIsContainmentIfUpdateableAndAggregation");
		log.info("Testing constraint: BindingIsContainmentIfDeleteableAndAggregation");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember binding1 = newOneWayRelationMemberBuilder().withName("binding1")
				.withRelationMemberType(RelationMemberType.RELATION).withContainment(false).withCreateable(false)
				.withDeleteable(false).withUpdateable(false).withDefaultExpression("").withGetterExpression("")
				.withRangeExpression("").withTarget(target).build();
		binding1.setBinding(binding1);

		OneWayRelationMember binding2 = newOneWayRelationMemberBuilder().withName("binding2")
				.withRelationMemberType(RelationMemberType.RELATION).withContainment(false).withCreateable(false)
				.withDeleteable(false).withUpdateable(false).withDefaultExpression("").withGetterExpression("")
				.withRangeExpression("").withTarget(target).build();
		binding2.setBinding(binding2);

		OneWayRelationMember binding3 = newOneWayRelationMemberBuilder().withName("binding3")
				.withRelationMemberType(RelationMemberType.RELATION).withContainment(false).withCreateable(false)
				.withDeleteable(false).withUpdateable(false).withDefaultExpression("").withGetterExpression("")
				.withRangeExpression("").withTarget(target).build();
		binding3.setBinding(binding3);

		EntityType owner = newEntityTypeBuilder().withName("owner")
				.withRelations(ImmutableList.of(binding1, binding2, binding3)).build();
		owner.setMapping(newMappingBuilder().withTarget(owner).build());

		OneWayRelationMember relation1 = newOneWayRelationMemberBuilder().withName("relation1")
				.withRelationMemberType(RelationMemberType.BOUND).withAggregation(true).withCreateable(true).withDeleteable(false)
				.withUpdateable(false).withDefaultExpression("").withGetterExpression("").withRangeExpression("")
				.withTarget(target).build();
		relation1.setBinding(binding1);

		OneWayRelationMember relation2 = newOneWayRelationMemberBuilder().withName("relation2")
				.withRelationMemberType(RelationMemberType.BOUND).withAggregation(true).withCreateable(false).withDeleteable(true)
				.withUpdateable(false).withDefaultExpression("").withGetterExpression("").withRangeExpression("")
				.withTarget(target).build();
		relation2.setBinding(binding2);

		OneWayRelationMember relation3 = newOneWayRelationMemberBuilder().withName("relation3")
				.withRelationMemberType(RelationMemberType.BOUND).withAggregation(true).withCreateable(false).withDeleteable(false)
				.withUpdateable(true).withDefaultExpression("").withGetterExpression("").withRangeExpression("")
				.withTarget(target).build();
		relation3.setBinding(binding3);

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withRelations(ImmutableList.of(relation1, relation2, relation3)).build();

		transferObjectType.setMapping(newMappingBuilder().withTarget(owner).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(owner, target, transferObjectType))
				.build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("BindingIsContainmentIfCreateableAndAggregation|"
				+ "Binding of aggregation one way relation member: relation1 (in: transferObjectType) must be containment.",
				"BindingIsContainmentIfDeleteableAndAggregation|"
						+ "Binding of aggregation one way relation member: relation2 (in: transferObjectType) must be containment.",
				"BindingIsContainmentIfUpdateableAndAggregation|"
						+ "Binding of aggregation one way relation member: relation3 (in: transferObjectType) must be containment."),
				Collections.emptyList());
	}*/

	// twoWayRelationMember.evl
	@Test
	void testPartnerIsNotSelf() throws Exception {
		log.info("Testing constraint: PartnerIsNotSelf");

		EntityType thisType = newEntityTypeBuilder().withName("this").build();
		thisType.setMapping(newMappingBuilder().withTarget(thisType).build());

		EntityType thatType = newEntityTypeBuilder().withName("that").build();
		thatType.setMapping(newMappingBuilder().withTarget(thatType).build());

		TwoWayRelationMember thisRelation = newTwoWayRelationMemberBuilder().withName("thisRelation")
				.withDefaultExpression("").withRangeExpression("").withTarget(thatType).build();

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
				.withDefaultExpression("").withRangeExpression("").withTarget(thatType).build();

		TwoWayRelationMember thatRelation = newTwoWayRelationMemberBuilder().withName("thatRelation")
				.withDefaultExpression("").withRangeExpression("").withTarget(thisType).build();

		TwoWayRelationMember otherRelation = newTwoWayRelationMemberBuilder().withName("otherRelation")
				.withDefaultExpression("").withRangeExpression("").withTarget(thatType).build();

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
				.withDefaultExpression("").withRangeExpression("").withTarget(otherType).build();

		TwoWayRelationMember thatRelation = newTwoWayRelationMemberBuilder().withName("thatRelation")
				.withDefaultExpression("").withRangeExpression("").withTarget(thisType).build();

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
				.withDefaultExpression("").withRangeExpression("").withTarget(thatType).withLower(2).withUpper(-1)
				.build();

		TwoWayRelationMember thatRelation = newTwoWayRelationMemberBuilder().withName("thatRelation")
				.withDefaultExpression("").withRangeExpression("").withTarget(thisType).withLower(2).withUpper(-1)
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
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withDefaultExpression("")
				.withRangeExpression("").withTarget(thatType).build();

		TwoWayRelationMember thatRelation = newTwoWayRelationMemberBuilder().withName("thatRelation")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withDefaultExpression("")
				.withRangeExpression("").withTarget(thisType).build();
		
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

	// entitySequence.evl
	@Test
	void testInheritedAndOwnSequenceNameIsUniqueInEntityType() throws Exception {
		log.info("Testing constraint: InheritedAndOwnSequenceNameIsUniqueInEntityType");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
		DataMember property1 = newDataMemberBuilder().withName("member1").withDataType(str).withDefaultExpression("")
				.withGetterExpression("").build();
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
				+ "Entity sequence: Member1 has the same name as inherited content(s) of entity type: entityType"),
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
		DataMember property1 = newDataMemberBuilder().withName("member").withDataType(str).withDefaultExpression("")
				.withGetterExpression("").build();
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
						+ "Constraint: member has the same name as inherited content(s) of entity type: entityType"),
				Collections.emptyList());
	}
	
	//transferObjectType.evl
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
				ImmutableList.of("TransferObjectTypeNamesAreUnique|Transfer object type name is not unique: to",
						"TransferObjectTypeNamesAreUnique|Transfer object type name is not unique: to"));
	}
	
	@Test
	void testBoundOperationInheritanceIsValid() throws Exception {
		log.info("Testing constraint: BoundOperationInheritanceIsValid");
		
		EntityType parentMapping1 = newEntityTypeBuilder().withName("parentMapping1").build();
		parentMapping1.setMapping(newMappingBuilder().withTarget(parentMapping1).build());
		EntityType parentMapping2 = newEntityTypeBuilder().withName("parentMapping2").build();
		parentMapping2.setMapping(newMappingBuilder().withTarget(parentMapping2).build());
		
		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		mapping.getGeneralizations().add(newGeneralizationBuilder().withTarget(parentMapping1).build());
		mapping.getGeneralizations().add(newGeneralizationBuilder().withTarget(parentMapping2).build());
		
		BoundOperation operation1 = newBoundOperationBuilder().withName("operation")
				.build();

		BoundOperation operation2 = newBoundOperationBuilder().withName("operation")
				.build();
		
		BoundOperation overriden = newBoundOperationBuilder().withName("operation")
				.build();

		TransferObjectType parent1 = newTransferObjectTypeBuilder().withName("parent1").withOperations(operation1)
				.withMapping(newMappingBuilder().withTarget(parentMapping1).build())
				.build();
		
		TransferObjectType parent2 = newTransferObjectTypeBuilder().withName("parent2").withOperations(operation2)
				.withMapping(newMappingBuilder().withTarget(parentMapping2).build())
				.build();
		
		TransferObjectType child = newTransferObjectTypeBuilder().withName("child").withOperations(overriden)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();
		
		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent1).build());
		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent2).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(parent1,parent2,child,mapping,parentMapping1,parentMapping2)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"BoundOperationInheritanceIsValid|"
				+ "Transfer object type: child is inheriting operation(s) having the same name from unrelated transfer object types."),
				Collections.emptyList());
	}
	
	@Test
	void testNeedToOverrideMultipleOperationImplementations() throws Exception {
		log.info("Testing constraint: NeedToOverrideMultipleOperationImplementations");
		
		EntityType baseMapping = newEntityTypeBuilder().withName("baseMapping").build();
		baseMapping.setMapping(newMappingBuilder().withTarget(baseMapping).build());
		
		EntityType parentMapping1 = newEntityTypeBuilder().withName("parentMapping1").build();
		parentMapping1.setMapping(newMappingBuilder().withTarget(parentMapping1).build());
		EntityType parentMapping2 = newEntityTypeBuilder().withName("parentMapping2").build();
		parentMapping2.setMapping(newMappingBuilder().withTarget(parentMapping2).build());
		
		parentMapping1.getGeneralizations().add(newGeneralizationBuilder().withTarget(baseMapping).build());
		parentMapping2.getGeneralizations().add(newGeneralizationBuilder().withTarget(baseMapping).build());
		
		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		mapping.getGeneralizations().add(newGeneralizationBuilder().withTarget(parentMapping1).build());
		mapping.getGeneralizations().add(newGeneralizationBuilder().withTarget(parentMapping2).build());
		
		BoundOperation operation0 = newBoundOperationBuilder().withName("operation")
				.build();
		
		BoundOperation operation1 = newBoundOperationBuilder().withName("operation")
				.withBody("implementation")
				.build();

		BoundOperation operation2 = newBoundOperationBuilder().withName("operation")
				.withBody("implementation")
				.build();
		
		BoundOperation overriden = newBoundOperationBuilder().withName("operation")
				.build();

		TransferObjectType base = newTransferObjectTypeBuilder().withName("base").withOperations(operation0)
				.withMapping(newMappingBuilder().withTarget(baseMapping).build()).build();
		
		TransferObjectType parent1 = newTransferObjectTypeBuilder().withName("parent1").withOperations(operation1)
				.withMapping(newMappingBuilder().withTarget(parentMapping1).build())
				.build();
		
		TransferObjectType parent2 = newTransferObjectTypeBuilder().withName("parent2").withOperations(operation2)
				.withMapping(newMappingBuilder().withTarget(parentMapping2).build())
				.build();
		parent1.getGeneralizations().add(newGeneralizationBuilder().withTarget(base).build());
		parent2.getGeneralizations().add(newGeneralizationBuilder().withTarget(base).build());
		
		TransferObjectType child = newTransferObjectTypeBuilder().withName("child").withOperations(overriden)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();
		
		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent1).build());
		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent2).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(base,parent1,parent2,child,mapping,parentMapping1,parentMapping2)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"NeedToOverrideMultipleOperationImplementations|"
				+ "Transfer object type: child has inherited operations without implementation, but their bases have more than one implementation.",
				"InheritedBoundOperationHasNoImplementation|Bases of bound operation: operation (in: child) cannot have implementation, if operation doesn't have one."),
				Collections.emptyList());
	}
}
