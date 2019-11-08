package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.expression.util.builder.ExpressionBuilders.newAttributeSelectorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.expression.util.builder.ExpressionBuilders.newDataExpressionTypeBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newDataMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newGeneralizationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newMappingBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newStaticDataBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newTransferObjectTypeBuilder;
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
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.StaticData;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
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
		runEpsilon(ImmutableList.of(
				"InheritedNamesAndOwnDataMemberNameAreUnique|"
						+ "Data member: member1 has the same name as inherited content(s) of entity type: child",
				"InheritedNamesAndOwnDataMemberNameAreUnique|"
						+ "Data member: member2 has the same name as inherited content(s) of entity type: child"),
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

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType)).build();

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

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(transferObjectType)).build();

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
		log.info("Testing constraint: StaticDataNamesAreUnique");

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

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType))
				.build();

		esmModel.addContent(m);
		runEpsilon(
				ImmutableList.of("EntityTypeHasMapping|"
						+ "Entity type: entityType must have mapping with a target pointing to the entity type"),
				Collections.emptyList());
	}
	
}
