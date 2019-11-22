package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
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
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.DataMemberKind;
import hu.blackbelt.judo.meta.esm.structure.EntitySequence;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.Generalization;
import hu.blackbelt.judo.meta.esm.structure.InvariantConstraint;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationMemberKind;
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

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("member").withDefaultExpression("")
				.withContainment(true).withCreateable(false).withDeleteable(false).withUpdateable(false)
				.withGetterExpression("").withRangeExpression("").withTarget(target).build();

		TransferObjectType parent2 = newTransferObjectTypeBuilder().withName("parent2").withRelations(relation).build();

		Generalization gen1 = newGeneralizationBuilder().withTarget(parent1).build();
		Generalization gen2 = newGeneralizationBuilder().withTarget(parent2).build();

		TransferObjectType type = newTransferObjectTypeBuilder().withName("type")
				.withGeneralizations(ImmutableList.of(gen1, gen2)).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(type, parent1, parent2, str, target))
				.build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("InheritingNamedElementsOfTheSameNameIsNotAllowed|"
				+ "Type: type has inherited named elements of the same name."), Collections.emptyList());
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

	@Test
	void testGetterIsNotEmptyIfDataMemberKindIsProperty() throws Exception {
		log.info("Testing constraint: GetterIsNotEmptyIfDataMemberKindIsProperty");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember member1 = newDataMemberBuilder().withName("member1").withDataType(str)
				.withKind(DataMemberKind.PROPERTY).withDefaultExpression("").withGetterExpression("").build();
		DataMember member2 = newDataMemberBuilder().withName("member2").withDataType(str)
				.withKind(DataMemberKind.PROPERTY).withDefaultExpression("").build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType")
				.withAttributes(ImmutableList.of(member1, member2)).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"GetterIsNotEmptyIfDataMemberKindIsProperty|Getter of data member: member1 (in: entityType) cannot be empty, if kind is property.",
				"GetterIsNotEmptyIfDataMemberKindIsProperty|Getter of data member: member2 (in: entityType) cannot be empty, if kind is property."),
				Collections.emptyList());
	}

	@Test
	void testNotBoundIfContainerIsEntityType() throws Exception {
		log.info("Testing constraint: NotBoundIfContainerIsEntityType");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str).withKind(DataMemberKind.BOUND)
				.withDefaultExpression("").withGetterExpression("").build();

		DataMember attribute = newDataMemberBuilder().withName("attribute").withDataType(str)
				.withKind(DataMemberKind.ATTRIBUTE).withDefaultExpression("").withGetterExpression("").build();
		attribute.setBinding(attribute);

		bound.setBinding(attribute);

		EntityType parent = newEntityTypeBuilder().withName("parent").withAttributes(attribute).build();
		parent.setMapping(newMappingBuilder().withTarget(parent).build());

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withAttributes(bound).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		entityType.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str, parent)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("NotBoundIfContainerIsEntityType|"
				+ "Kind of data member: bound (in: entityType) cannot be bound if the container is entity type."),
				Collections.emptyList());
	}

	@Test
	void testBindingIsDefinedIfKindIsBound() throws Exception {
		log.info("Testing constraint: BindingIsDefinedIfKindIsBound");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str).withKind(DataMemberKind.BOUND)
				.withDefaultExpression("").withGetterExpression("").build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withAttributes(bound).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, str)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("BindingIsDefinedIfKindIsBound|"
				+ "Data member: bound (in: transferObjectType) must have binding, if data member kind is bound."),
				Collections.emptyList());
	}

	@Test
	void testBindingIsSelfIfAttributeOrIdentifierAndContainerIsEntityType() throws Exception {
		log.info("Testing constraint: BindingIsSelfIfAttributeOrIdentifierAndContainerIsEntityType");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember attribute1 = newDataMemberBuilder().withName("attribute1").withDataType(str)
				.withKind(DataMemberKind.ATTRIBUTE).withDefaultExpression("").withGetterExpression("").build();

		DataMember attribute2 = newDataMemberBuilder().withName("attribute2").withDataType(str)
				.withKind(DataMemberKind.ATTRIBUTE).withDefaultExpression("").withGetterExpression("").build();
		attribute2.setBinding(attribute2);

		attribute1.setBinding(attribute2);

		EntityType parent = newEntityTypeBuilder().withName("parent").withAttributes(attribute2).build();
		parent.setMapping(newMappingBuilder().withTarget(parent).build());

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withAttributes(attribute1).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		entityType.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, str, parent)).build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("BindingIsSelfIfKindIsAttribute|"
						+ "Binding of data member: attribute1 (in: entityType) must be itself, if kind is attribute."),
				Collections.emptyList());
	}

	@Test
	void testContainerHasMappingIfKindIsBinding() throws Exception {
		log.info("Testing constraint: ContainerHasMappingIfKindIsBinding");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str).withKind(DataMemberKind.BOUND)
				.withDefaultExpression("").withGetterExpression("").build();

		bound.setBinding(bound);

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withAttributes(bound).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, str)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"ContainerHasMappingIfKindIsBinding|Container of data member: bound (in: transferObjectType) must have mapping, if binding is defined."),
				Collections.emptyList());
	}

	@Test
	void testBindingIsValid() throws Exception {
		log.info("Testing constraint: BindingIsValid");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str).withKind(DataMemberKind.BOUND)
				.withDefaultExpression("").withGetterExpression("").build();

		DataMember attribute = newDataMemberBuilder().withName("attribute").withDataType(str)
				.withKind(DataMemberKind.ATTRIBUTE).withDefaultExpression("").withGetterExpression("").build();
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

		DataMember bound = newDataMemberBuilder().withName("bound").withDataType(str1).withKind(DataMemberKind.BOUND)
				.withDefaultExpression("").withGetterExpression("").build();

		DataMember attribute = newDataMemberBuilder().withName("attribute").withDataType(str2)
				.withKind(DataMemberKind.ATTRIBUTE).withDefaultExpression("").withGetterExpression("").build();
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

	@Test
	void testDataMemberIsNotPropertyIfContainerDoesNotHaveMapping() throws Exception {
		log.info("Testing constraint: DataMemberIsNotPropertyIfContainerDoesNotHaveMapping");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		DataMember member = newDataMemberBuilder().withName("member").withDataType(str)
				.withKind(DataMemberKind.PROPERTY).withDefaultExpression("").withGetterExpression("getter").build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withAttributes(member).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, str)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("DataMemberIsNotPropertyIfContainerDoesNotHaveMapping|"
				+ "Data member: member cannot be property, because the container: transferObjectType does not have mapping."),
				Collections.emptyList());
	}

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

		StaticNavigation statNav = newStaticNavigationBuilder().withName("statNav").withGetterExpression("exp")
				.withLower(-2).withUpper(1).build();

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation").withDefaultExpression("")
				.withGetterExpression("").withRangeExpression("").withLower(-2).withUpper(1).withContainment(true)
				.withTarget(target).build();

		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, statNav, target)).build();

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

		StaticNavigation statNav = newStaticNavigationBuilder().withName("statNav").withGetterExpression("exp")
				.withLower(2).withUpper(1).build();

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation").withDefaultExpression("")
				.withGetterExpression("").withRangeExpression("").withLower(2).withUpper(1).withTarget(target).build();

		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, statNav, target)).build();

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

		StaticNavigation statNav = newStaticNavigationBuilder().withName("statNav").withGetterExpression("exp")
				.withLower(0).withUpper(0).build();

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation").withDefaultExpression("")
				.withGetterExpression("").withRangeExpression("").withLower(0).withUpper(0).withContainment(true)
				.withTarget(target).build();

		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, statNav, target)).build();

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
				.withGetterExpression("exp").build();
		Package p1 = newPackageBuilder().withName("p1").withElements(staticNavigation1).build();

		StaticNavigation staticNavigation2 = newStaticNavigationBuilder().withName("Navigation")
				.withGetterExpression("exp").build();
		Package p2 = newPackageBuilder().withName("p2").withElements(staticNavigation2).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(p1, p2)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(),
				ImmutableList.of("StaticNavigationNamesAreUnique|Static navigation name is not unique: navigation",
						"StaticNavigationNamesAreUnique|Static navigation name is not unique: Navigation"));
	}

	@Test
	void testStaticNavigationGetterCannotBeEmpty() throws Exception {
		log.info("Testing constraint: StaticNavigationGetterCannotBeEmpty");

		StaticNavigation staticNavigation1 = newStaticNavigationBuilder().withName("navigation")
				.withGetterExpression("").build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(staticNavigation1)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"StaticNavigationGetterCannotBeEmpty|Getter expression of static navigation: navigation cannot be empty."),
				Collections.emptyList());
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

		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation").withDefaultExpression("")
				.withGetterExpression("").withRangeExpression("").withTarget(target).build();
		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("RelationFeautureOfEntityTypeTargetsEntityType|"
				+ "Target of relation feature: relation must be entity type"), Collections.emptyList());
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
	void testGetterIsNotEmptyIfOneWayRelationMemberKindIsProperty() throws Exception {
		log.info("Testing constraint: GetterIsNotEmptyIfOneWayRelationMemberKindIsProperty");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withKind(RelationMemberKind.PROPERTY).withDefaultExpression("").withGetterExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withRangeExpression("")
				.withTarget(target).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("GetterIsNotEmptyIfKindIsProperty|"
				+ "Getter of one way relation: relation (in: entityType) cannot be empty, if kind is property."),
				Collections.emptyList());
	}

	@Test
	void testContainmentIsFalseIfKindIsProperty() throws Exception {
		log.info("Testing constraint: ContainmentIsFalseIfKindIsProperty");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withKind(RelationMemberKind.PROPERTY).withContainment(true).withDefaultExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withGetterExpression("get")
				.withRangeExpression("").withTarget(target).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("ContainmentIsFalseIfKindIsProperty|"
				+ "One way relation member: relation (in: entityType) cannot be containment, if kind is property."),
				Collections.emptyList());
	}

	@Test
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
	}

	@Test
	void testReverseCascadeDeleteIsFalseIfKindIsProperty() throws Exception {
		log.info("Testing constraint: ReverseCascadeDeleteIsFalseIfKindIsProperty");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withKind(RelationMemberKind.PROPERTY).withReverseCascadeDelete(true).withDefaultExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withGetterExpression("get")
				.withRangeExpression("").withTarget(target).build();

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("ReverseCascadeDeleteIsFalseIfKindIsProperty|"
				+ "One way relation member: relation (in: entityType) cannot be reverse cascade delete, if kind is property."),
				Collections.emptyList());
	}

	@Test
	void testNotContainmentAndNotReverseCascadeDeleteIfKindIsNotProperty() throws Exception {
		log.info("Testing constraint: NotContainmentAndNotReverseCascadeDeleteIfKindIsNotProperty");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withKind(RelationMemberKind.RELATION).withReverseCascadeDelete(true).withContainment(true)
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withDefaultExpression("")
				.withGetterExpression("get").withRangeExpression("").withTarget(target).build();
		relation.setBinding(relation);

		EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(relation).build();

		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("NotContainmentAndNotReverseCascadeDeleteIfKindIsNotProperty|"
				+ "Both containment and reverse cascade delete of one way relation member: relation (in: entityType) cannot be true."),
				Collections.emptyList());
	}

	@Test
	void testReverseCascadeDeleteIsFalseIfContainerIsTransferObjectType() throws Exception {
		log.info("Testing constraint: ReverseCascadeDeleteIsFalseIfContainerIsTransferObjectType");

		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());

		OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
				.withKind(RelationMemberKind.PROPERTY).withReverseCascadeDelete(true).withDefaultExpression("")
				.withCreateable(false).withDeleteable(false).withUpdateable(false).withGetterExpression("get")
				.withRangeExpression("").withTarget(target).build();

		TransferObjectType transferObjectType = newTransferObjectTypeBuilder().withName("transferObjectType")
				.withRelations(relation).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("ReverseCascadeDeleteIsFalseIfContainerIsTransferObjectType|"
				+ "Relation feature: relation (in: transferObjectType) cannot be reverse cascade delete, because container is transfer object type and not entity type."),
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

		thisType.getRelations().add(thisRelation);
		thatType.getRelations().add(thatRelation);

		thisRelation.setPartner(thatRelation);
		thatRelation.setPartner(thisRelation);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(thisType, thatType)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"TwoWayRelationMemberContainerIsEntityType|Container of two way relation member: thatRelation must be entity type",
				"RelationFeautureOfEntityTypeTargetsEntityType|Target of relation feature: thisRelation must be entity type"),
				Collections.emptyList());
	}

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
}
