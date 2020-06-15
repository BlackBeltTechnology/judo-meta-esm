package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newParameterBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newDataMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newOneWayRelationMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newGeneralizationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newMappingBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newTransferObjectTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;

import java.util.Collection;
import java.util.Collections;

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
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationModifier;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.StringType;

public class EsmValidationOperationTest {

	private static final Logger logger = LoggerFactory.getLogger(EsmValidationOperationTest.class);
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

	@Test
	void testAbstractOperationBelongsToAbstractEntityType() throws Exception {
		log.info("Testing constraint: AbstractOperationBelongsToAbstractEntityType");
		
		EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
		
		Operation operation = newOperationBuilder().withName("operation")
				.withModifier(OperationModifier.ABSTRACT).withCustomImplementation(false).withBinding("")
				.build();
		entityType.getOperations().add(operation);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("AbstractOperationBelongsToAbstractEntityType|Container (entityType) of abstract operation: operation must be an abstract entity type"),
				Collections.emptyList());
	}
	
	@Test
	void testAbstractOperationIsValid() throws Exception {
		log.info("Testing constraint: AbstractOperationIsValid,AbstractOperationCannotHaveImplementation, OperationInEntityTypeIsNotBound");
		
		EntityType grandParent = newEntityTypeBuilder().withName("grandParent").withAbstract_(true).build();
		grandParent.setMapping(newMappingBuilder().withTarget(grandParent).build());
		
		Operation nonAbstract1 = newOperationBuilder().withName("operation1")
				.withModifier(OperationModifier.NONE).withCustomImplementation(true)
				.withBody("implementation")
				.withBinding("").build();
		grandParent.getOperations().add(nonAbstract1);
		
		EntityType parent1 = newEntityTypeBuilder().withName("parent1").withAbstract_(true).build();
		parent1.setMapping(newMappingBuilder().withTarget(parent1).build());
		parent1.getGeneralizations().add(newGeneralizationBuilder().withTarget(grandParent).build());
		
		EntityType parent2 = newEntityTypeBuilder().withName("parent2").withAbstract_(true).build();
		parent2.setMapping(newMappingBuilder().withTarget(parent2).build());
		
		Operation nonAbstract2 = newOperationBuilder().withName("operation2")
				.withModifier(OperationModifier.NONE).withCustomImplementation(true)
				.withBody("implementation")
				.withBinding("").build();
		parent2.getOperations().add(nonAbstract2);

		EntityType child = newEntityTypeBuilder().withName("child").withAbstract_(true).build();
		child.setMapping(newMappingBuilder().withTarget(child).build());
		child.getGeneralizations().addAll(ImmutableList.of(
				newGeneralizationBuilder().withTarget(parent1).build(),
				newGeneralizationBuilder().withTarget(parent2).build()));
		
		Operation abstract1 = newOperationBuilder().withName("operation1")
				.withModifier(OperationModifier.ABSTRACT).withCustomImplementation(false)
				.withBody("implementation")
				.withBinding("").build();
		child.getOperations().add(abstract1);
		Operation abstract2 = newOperationBuilder().withName("operation2")
				.withModifier(OperationModifier.ABSTRACT).withCustomImplementation(false)
				.withBody("implementation")
				.withBinding("").build();
		child.getOperations().add(abstract2);
		Operation abstract3 = newOperationBuilder().withName("operation3")
				.withModifier(OperationModifier.ABSTRACT).withCustomImplementation(true)
				.withBinding("").build();
		child.getOperations().add(abstract3);
		Operation abstract4 = newOperationBuilder().withName("operation4")
				.withModifier(OperationModifier.ABSTRACT).withCustomImplementation(false)
				.withBinding("")
				.withBody("body").build();
		child.getOperations().add(abstract4);
		Operation abstract5 = newOperationBuilder().withName("operation5")
				.withModifier(OperationModifier.ABSTRACT).withCustomImplementation(false)
				.withBinding("op")
				.withBody("").build();
		child.getOperations().add(abstract5);


		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(
					grandParent,parent1,parent2,child)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("AbstractOperationIsValid|Operation: operation1 (in: child) cannot be abstract, if it has non abstract bases.",
				"AbstractOperationIsValid|Operation: operation2 (in: child) cannot be abstract, if it has non abstract bases.",
				"OperationInEntityTypeIsNotBound|Operation: child.operation5 cannot be bound"),
				ImmutableList.of("AbstractOperationCannotHaveImplementation|Abstract operation: operation4 should not have implementation",
						"AbstractOperationCannotHaveImplementation|Abstract operation: operation3 should not have implementation"));
	}
	
	@Test
	void testOperationInEntityTypeIsValid() throws Exception {
		log.info("Testing constraint: NonAbstractOperationHasImplementation,OperationInEntityTypeIsNotBound");
		
		EntityType entity = newEntityTypeBuilder().withName("entity").withAbstract_(true).build();
		entity.setMapping(newMappingBuilder().withTarget(entity).build());
		
		Operation operation1 = newOperationBuilder().withName("operation1")
				.withModifier(OperationModifier.NONE).withCustomImplementation(false).withBinding("").withBody("").build();
		entity.getOperations().add(operation1);
		
		Operation operation2 = newOperationBuilder().withName("operation2")
				.withModifier(OperationModifier.NONE).withCustomImplementation(true)
				.withBody("implementation")
				.withBound(true).withBinding("op").build();
		entity.getOperations().add(operation2);
		
		Operation staticOp = newOperationBuilder().withName("static")
				.withModifier(OperationModifier.STATIC).withCustomImplementation(true)
				.withBody("implementation")
				.withBound(true).withBinding("op").build();
		entity.getOperations().add(staticOp);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(
					entity)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("NonAbstractOperationHasImplementation|Non abstract operation: operation1 must have implementation",
				"OperationInEntityTypeIsNotBound|Operation: entity.operation2 cannot be bound",
				"OperationInEntityTypeIsNotBound|Operation: entity.static cannot be bound"),
				Collections.emptyList());
	}
	
	@Test
	void testOperationInTransferObjectTypeIsValid() throws Exception {
		log.info("Testing constraint: UnmappedTransferObjectTypeHasStaticOperations,MappedTransferObjectTypeHasStaticOrBoundOperations");
		
		TransferObjectType unmapped = newTransferObjectTypeBuilder().withName("unmapped").build();
		
		Operation operation1 = newOperationBuilder().withName("operation1")
				.withModifier(OperationModifier.NONE).withCustomImplementation(true).withBinding("").build();
		unmapped.getOperations().add(operation1);
		Operation operation2 = newOperationBuilder().withName("operation2")
				.withModifier(OperationModifier.ABSTRACT).withCustomImplementation(true).withBinding("").build();
		unmapped.getOperations().add(operation2);
		
		EntityType entity = newEntityTypeBuilder().withName("entity").build();
		entity.setMapping(newMappingBuilder().withTarget(entity).build());
		TransferObjectType mapped = newTransferObjectTypeBuilder().withName("mapped").withMapping(newMappingBuilder().withTarget(entity).build()).build();
		
		Operation operation3 = newOperationBuilder().withName("operation3")
				.withModifier(OperationModifier.NONE).withCustomImplementation(true).withBinding("").withBound(true).build();
		mapped.getOperations().add(operation3);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(
					unmapped,mapped,entity)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("UnmappedTransferObjectTypeHasStaticOperations|Operation: unmapped.operation1 must be static in unmapped transfer object type",
				"UnmappedTransferObjectTypeHasStaticOperations|Operation: unmapped.operation2 must be static in unmapped transfer object type",
				"BindingOfNonStaticOperationIsValid|Binding of non static operation: mapped.operation3 must be the name of a non static operation in the mapping of the referencing transfer object type"),
				ImmutableList.of(
						"AbstractOperationCannotHaveImplementation|Abstract operation: operation2 should not have implementation"
						));
	}
	
	@Test
	void testBindingIsValid() throws Exception {
		log.info("Testing constraint: StaticBindingIsValid,NonStaticBindingIsValid");
		
		TransferObjectType type1 = newTransferObjectTypeBuilder().withName("type1").build();
		TransferObjectType type2 = newTransferObjectTypeBuilder().withName("type2").build();
		
		EntityType other = newEntityTypeBuilder().withName("other").withAbstract_(true).build();
		other.setMapping(newMappingBuilder().withTarget(other).build());
		
		TransferObjectType unmapped = newTransferObjectTypeBuilder().withName("unmapped").build();
		
		EntityType entity = newEntityTypeBuilder().withName("entity").withAbstract_(true).build();
		entity.setMapping(newMappingBuilder().withTarget(entity).build());
		
		TransferObjectType mapped = newTransferObjectTypeBuilder().withName("mapped").withMapping(newMappingBuilder().withTarget(entity).build()).build();
		
		Operation op1 = newOperationBuilder().withName("operation1")
				.withModifier(OperationModifier.ABSTRACT).withCustomImplementation(false)
				.withBinding("").build();
		other.getOperations().add(op1);
		
		Operation bound1 = newOperationBuilder().withName("bound1")
				.withModifier(OperationModifier.STATIC)
				.withBound(true)
				.withBinding(op1.getFQName()).build();
		mapped.getOperations().add(bound1);
		
		Operation op2 = newOperationBuilder()
				.withName("operation2")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(type1).build())
				.withCustomImplementation(true)
				.withBody("implementation")
				.build();
		other.getOperations().add(op2);
		
		Operation bound2 = newOperationBuilder()
				.withName("bound2")
				.withModifier(OperationModifier.NONE)
				.withBound(true)
				.withBinding("operation2")
				.withInput(newParameterBuilder().withName("input").withLower(2).withUpper(3).withTarget(type1).build())
				.build();
		mapped.getOperations().add(bound2);
		
		Operation op2a = newOperationBuilder()
				.withName("operation2a")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(type1).build())
				.withCustomImplementation(true)
				.withBody("implementation")
				.build();
		entity.getOperations().add(op2a);
		
		Operation bound2a = newOperationBuilder()
				.withName("bound2a")
				.withModifier(OperationModifier.NONE)
				.withBound(true)
				.withBinding("operation2a")
				.withInput(newParameterBuilder().withName("input").withLower(2).withUpper(3).withTarget(type1).build())
				.build();
		mapped.getOperations().add(bound2a);
		
		Operation op2b = newOperationBuilder()
				.withName("operation2b")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withOutput(newParameterBuilder().withName("output").withTarget(type1).build())
				.withCustomImplementation(true)
				.withBody("implementation")
				.build();
		entity.getOperations().add(op2b);
		
		Operation bound2b = newOperationBuilder()
				.withName("bound2b")
				.withModifier(OperationModifier.NONE)
				.withBound(true)
				.withBinding("operation2b")
				.withOutput(newParameterBuilder().withName("output").withTarget(type2).build())
				.build();
		mapped.getOperations().add(bound2b);
		
		Operation op2c = newOperationBuilder()
				.withName("operation2c")
				.withModifier(OperationModifier.NONE)
				.withBinding("")
				.withFaults(newParameterBuilder().withName("fault").withTarget(type1).build())
				.withCustomImplementation(true)
				.withBody("implementation")
				.build();
		entity.getOperations().add(op2c);
		
		Operation bound2c = newOperationBuilder()
				.withName("bound2c")
				.withModifier(OperationModifier.NONE)
				.withBound(true)
				.withBinding("operation2c")
				.withFaults(ImmutableList.of(newParameterBuilder().withName("fault").withTarget(type1).build(),
							newParameterBuilder().withName("fault2").withTarget(type2).build()))
				.build();
		mapped.getOperations().add(bound2c);
		
		Operation op2d = newOperationBuilder()
				.withName("operation2d")
				.withModifier(OperationModifier.STATIC)
				.withBinding("")
				.withCustomImplementation(true)
				.withBody("implementation")
				.build();
		entity.getOperations().add(op2d);
		
		Operation bound2d = newOperationBuilder()
				.withName("bound2d")
				.withModifier(OperationModifier.NONE)
				.withBound(true)
				.withBinding("operation2d")
				.build();
		mapped.getOperations().add(bound2d);

		Operation op3a = newOperationBuilder()
				.withName("operation3a")
				.withModifier(OperationModifier.STATIC)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(type1).build())
				.withCustomImplementation(true)
				.withBody("implementation")
				.build();
		unmapped.getOperations().add(op3a);
		
		Operation bound3a = newOperationBuilder()
				.withName("bound3a")
				.withModifier(OperationModifier.STATIC)
				.withBound(true)
				.withBinding(op3a.getFQName())
				.withInput(newParameterBuilder().withName("input").withLower(2).withUpper(3).withTarget(type1).build())
				.build();
		mapped.getOperations().add(bound3a);
		
		Operation op3b = newOperationBuilder()
				.withName("operation3b")
				.withModifier(OperationModifier.STATIC)
				.withBinding("")
				.withOutput(newParameterBuilder().withName("output").withTarget(type1).build())
				.withCustomImplementation(true)
				.withBody("implementation")
				.build();
		unmapped.getOperations().add(op3b);
		
		Operation bound3b = newOperationBuilder()
				.withName("bound3b")
				.withModifier(OperationModifier.STATIC)
				.withBound(true)
				.withBinding(op3b.getFQName())
				.withOutput(newParameterBuilder().withName("output").withTarget(type2).build())
				.build();
		mapped.getOperations().add(bound3b);
		
		Operation op3c = newOperationBuilder()
				.withName("operation3c")
				.withModifier(OperationModifier.STATIC)
				.withBinding("")
				.withFaults(newParameterBuilder().withName("fault").withTarget(type1).build())
				.withCustomImplementation(true)
				.withBody("implementation")
				.build();
		unmapped.getOperations().add(op3c);
		
		Operation bound3c = newOperationBuilder()
				.withName("bound3c")
				.withModifier(OperationModifier.STATIC)
				.withBound(true)
				.withBinding(op3c.getFQName())
				.withFaults(ImmutableList.of(newParameterBuilder().withName("fault").withTarget(type1).build(),
							newParameterBuilder().withName("fault2").withTarget(type2).build()))
				.build();
		mapped.getOperations().add(bound3c);
		
		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(mapped,entity,unmapped,other,type1,type2)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"BindingOfNonStaticOperationIsValid|Binding of non static operation: mapped.bound2 must be the name of a non static operation in the mapping of the referencing transfer object type",
				"BindingParametersOfNonStaticOperationAreValid|Binding of operation: bound2a must match the parameters of its binding",
				"BindingParametersOfNonStaticOperationAreValid|Binding of operation: bound2c must match the parameters of its binding",
				"BindingParametersOfNonStaticOperationAreValid|Binding of operation: bound2b must match the parameters of its binding",
				"BindingOfStaticOperationIsValid|Binding of static operation: mapped.bound1 must be the FQ name of a static operation in a transfer object type",
				"BindingOfNonStaticOperationIsValid|Binding of non static operation: mapped.bound2d must be the name of a non static operation in the mapping of the referencing transfer object type",
				"BindingOfStaticOperationIsValid|Binding of static operation: mapped.bound3a must be the FQ name of a static operation in a transfer object type",
				"BindingOfStaticOperationIsValid|Binding of static operation: mapped.bound3b must be the FQ name of a static operation in a transfer object type",
				"BindingOfStaticOperationIsValid|Binding of static operation: mapped.bound3c must be the FQ name of a static operation in a transfer object type"),
				Collections.emptyList());
	}
	
	@Test
	void testOverridingWithValidParameters() throws Exception {
		log.info("Testing constraint: OverridingWithValidInputTarget");

		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		
		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());
		
		EntityType wrongTarget = newEntityTypeBuilder().withName("wrongTarget").build();
		wrongTarget.setMapping(newMappingBuilder().withTarget(wrongTarget).build());

		Operation operation1 = newOperationBuilder().withName("operation1").withModifier(OperationModifier.NONE)
				.withInput(newParameterBuilder().withName("input").withTarget(target).build())
				.withBinding("")
				.build();

		Operation overriden1 = newOperationBuilder().withName("operation1").withModifier(OperationModifier.NONE)
				.withInput(newParameterBuilder().withName("input").withTarget(wrongTarget).build())
				.withBinding("")
				.build();
		
		Operation operation2 = newOperationBuilder().withName("operation2").withModifier(OperationModifier.NONE)
				.withOutput(newParameterBuilder().withName("output").withTarget(target).build())
				.withBinding("")
				.build();

		Operation overriden2 = newOperationBuilder().withName("operation2").withModifier(OperationModifier.NONE)
				.withOutput(newParameterBuilder().withName("output").withTarget(wrongTarget).build())
				.withBinding("")
				.build();
		
		Operation operation3 = newOperationBuilder().withName("operation3").withModifier(OperationModifier.NONE)
				.withInput(newParameterBuilder().withName("input").withTarget(target).build())
				.withBinding("")
				.build();

		Operation overriden3 = newOperationBuilder().withName("operation3").withModifier(OperationModifier.NONE)
				.withInput(newParameterBuilder().withName("input").withTarget(target).withUpper(2).build())
				.withBinding("")
				.build();
		
		Operation operation4 = newOperationBuilder().withName("operation4").withModifier(OperationModifier.NONE)
				.withOutput(newParameterBuilder().withName("output").withTarget(target).build())
				.withBinding("")
				.build();

		Operation overriden4 = newOperationBuilder().withName("operation4").withModifier(OperationModifier.NONE)
				.withOutput(newParameterBuilder().withName("output").withTarget(target).withLower(3).withUpper(4).build())
				.withBinding("")
				.build();
		
		Operation operation5 = newOperationBuilder().withName("operation5").withModifier(OperationModifier.NONE)
				.withInput(newParameterBuilder().withName("input").withTarget(target).build())
				.withBinding("")
				.build();

		Operation overriden5 = newOperationBuilder().withName("operation5").withModifier(OperationModifier.NONE)
				.withBinding("")
				.build();
		
		Operation operation6 = newOperationBuilder().withName("operation6").withModifier(OperationModifier.NONE)
				.withOutput(newParameterBuilder().withName("output").withTarget(target).build())
				.withBinding("")
				.build();

		Operation overriden6 = newOperationBuilder().withName("operation6").withModifier(OperationModifier.NONE)
				.withBinding("")
				.build();
		
		Operation operation7 = newOperationBuilder().withName("operation7").withModifier(OperationModifier.NONE)
				.withFaults(ImmutableList.of(newParameterBuilder().withName("fault1").withTarget(target).build(),
						newParameterBuilder().withName("fault2").withTarget(target).build()))
				.withBinding("")
				.build();

		Operation overriden7 = newOperationBuilder().withName("operation7").withModifier(OperationModifier.NONE)
				.withFaults(ImmutableList.of(newParameterBuilder().withName("fault1").withTarget(target).build(),
						newParameterBuilder().withName("fault2").withTarget(wrongTarget).build()))
				.withBinding("")
				.build();
		
		Operation operation8 = newOperationBuilder().withName("operation8").withModifier(OperationModifier.NONE)
				.withFaults(ImmutableList.of(newParameterBuilder().withName("fault1")
							.withUpper(5).withTarget(target).build()))
				.withBinding("")
				.build();

		Operation overriden8 = newOperationBuilder().withName("operation8").withModifier(OperationModifier.NONE)
				.withFaults(ImmutableList.of(newParameterBuilder().withName("fault1").withTarget(target).build()))
				.withBinding("")
				.build();
		
		Operation staticOp = newOperationBuilder().withName("static").withModifier(OperationModifier.STATIC)
				.withInput(newParameterBuilder().withName("input").withTarget(target).build())
				.withBinding("")
				.build();

		Operation overridenStatic = newOperationBuilder().withName("static").withModifier(OperationModifier.STATIC)
				.withInput(newParameterBuilder().withName("input").withTarget(wrongTarget).build())
				.withBinding("")
				.build();

		EntityType parent = newEntityTypeBuilder().withName("parent")
				.withOperations(ImmutableList.of(operation1, operation2, operation3, operation4, operation5, operation6, operation7, operation8, staticOp))
				.build();
		parent.setMapping(newMappingBuilder().withTarget(parent).build());

		EntityType child = newEntityTypeBuilder().withName("child")
				.withOperations(ImmutableList.of(overriden1, overriden1, overriden2, overriden3, overriden4, overriden5, overriden6, overriden7, overriden8, overridenStatic))
				.build();
		child.setMapping(newMappingBuilder().withTarget(child).build());
		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(parent,child,mapping, target, wrongTarget)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"OverridingNonStaticOperationWithValidParameters|Overloading operation: child.operation1 is not allowed.",
				"OverridingNonStaticOperationWithValidParameters|Overloading operation: child.operation2 is not allowed.",
				"OverridingNonStaticOperationWithValidParameters|Overloading operation: child.operation3 is not allowed.",
				"OverridingNonStaticOperationWithValidParameters|Overloading operation: child.operation4 is not allowed.",
				"OverridingNonStaticOperationWithValidParameters|Overloading operation: child.operation5 is not allowed.",
				"OverridingNonStaticOperationWithValidParameters|Overloading operation: child.operation6 is not allowed.",
				"OverridingNonStaticOperationWithValidParameters|Overloading operation: child.operation7 is not allowed.",
				"OverridingNonStaticOperationWithValidParameters|Overloading operation: child.operation8 is not allowed.",
				"OverridingStaticOperationWithValidParameters|Overloading operation: child.static is not allowed."),
				Collections.emptyList());
	}
	
	@Test
	void testInheritedNamesAndOperationNameAreUnique() throws Exception {
		log.info("Testing constraint: InheritedBoundOperationHasNoImplementation");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
		
		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		Operation binding = newOperationBuilder().withName("binding").withModifier(OperationModifier.NONE)
				.withBinding("")
				.build();
		mapping.getOperations().add(binding);
		
		Operation staticBinding = newOperationBuilder().withName("staticBinding").withModifier(OperationModifier.STATIC)
				.withBinding("")
				.build();
		mapping.getOperations().add(staticBinding);

		Operation operation = newOperationBuilder().withName("operation").withModifier(OperationModifier.NONE)
				.withBound(true).withBinding("binding")
				.build();
		
		DataMember attribute = newDataMemberBuilder().withName("static").withDataType(str).withMemberType(MemberType.TRANSIENT).build();
		
		Operation staticOp1 = newOperationBuilder().withName("static").withModifier(OperationModifier.STATIC)
				.withBinding(staticBinding.getFQName())
				.build();
		Operation staticOp2 = newOperationBuilder().withName("operation").withModifier(OperationModifier.STATIC)
				.withBinding(staticBinding.getFQName())
				.build();

		TransferObjectType parent = newTransferObjectTypeBuilder().withName("parent").withOperations(operation)
				.withAttributes(attribute)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();

		TransferObjectType child = newTransferObjectTypeBuilder().withName("child").withOperations(ImmutableList.of(staticOp1,staticOp2))
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();

		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(parent,child,mapping,str)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"InheritedNamesAndOwnStaticOperationNameAreUnique|Static operation: child.static has the same name as inherited content(s)",
				"InheritedNamesAndOwnStaticOperationNameAreUnique|Static operation: child.operation has the same name as inherited content(s)"),
				Collections.emptyList());
	}
	
	@Test
	void testInitializerOperationIsValid() throws Exception {
		log.info("Testing constraint: InitializerOperationIsValid");

		TransferObjectType type = newTransferObjectTypeBuilder().withName("type").build();
		
		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		Operation initOne = newOperationBuilder().withName("initOne").withModifier(OperationModifier.NONE)
				.withInitializer(true)
				.withCustomImplementation(false)
				.withBinding("")
				.build();
		mapping.getOperations().add(initOne);
		
		Operation initOneStatic = newOperationBuilder().withName("initOneStatic").withModifier(OperationModifier.STATIC)
				.withInitializer(true)
				.withInput(newParameterBuilder().withName("input").withTarget(type).build())
				.withBinding("")
				.withCustomImplementation(false)
				.build();
		mapping.getOperations().add(initOneStatic);
		
		TransferObjectType transferObject = newTransferObjectTypeBuilder().withName("transfer").withMapping(newMappingBuilder().withTarget(mapping)).build();
		
		Operation initTwo = newOperationBuilder().withName("initTwo").withModifier(OperationModifier.NONE)
				.withBound(true)
				.withBinding("initOne")
				.withInitializer(true)
				.withCustomImplementation(false)
				.build();
		transferObject.getOperations().add(initTwo);
		
		Operation initTwoStatic = newOperationBuilder().withName("initTwoStatic").withModifier(OperationModifier.STATIC)
				.withBinding("")
				.withInput(newParameterBuilder().withName("input").withTarget(type).build())
				.withInitializer(true)
				.withCustomImplementation(false)
				.build();
		transferObject.getOperations().add(initTwoStatic);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(mapping,type,transferObject)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"InitializerOperationIsValid|Initializer operation: mapping.initOne must be static without input.",
				"InitializerOperationIsValid|Initializer operation: mapping.initOneStatic must be static without input.",
				"InitializerOperationIsValid|Initializer operation: transfer.initTwoStatic must be static without input.",
				"InitializerOperationIsValid|Initializer operation: transfer.initTwo must be static without input.",
				"NonAbstractOperationHasImplementation|Non abstract operation: initTwo must have implementation",
				"NonAbstractOperationHasImplementation|Non abstract operation: initTwoStatic must have implementation",
				"NonAbstractOperationHasImplementation|Non abstract operation: initOneStatic must have implementation",
				"NonAbstractOperationHasImplementation|Non abstract operation: initOne must have implementation"),
				Collections.emptyList());
	}
	
	@Test
	void testOperationNameIsValid() throws Exception {
		log.info("Testing constraints: OperationNameIsNotSetter, OperationNameIsNotGetter");
		
		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
		
		EntityType parent = newEntityTypeBuilder().withName("parent").build();
		parent.setMapping(newMappingBuilder().withTarget(parent).build());
		
		DataMember attribute1 = newDataMemberBuilder().withName("Attribute1").withDataType(str).build();
		attribute1.setBinding(attribute1);
		parent.getAttributes().add(attribute1);
		
		OneWayRelationMember relation1 = newOneWayRelationMemberBuilder().withName("relation1").withTarget(parent).build();
		relation1.setBinding(relation1);
		parent.getRelations().add(relation1);
		
		EntityType entityType = newEntityTypeBuilder().withName("entityType").withGeneralizations(newGeneralizationBuilder().withTarget(parent)).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
		
		DataMember attribute2 = newDataMemberBuilder().withName("attribute2").withDataType(str).build();
		attribute2.setBinding(attribute2);
		entityType.getAttributes().add(attribute2);
		
		OneWayRelationMember relation2 = newOneWayRelationMemberBuilder().withName("Relation2").withTarget(entityType).build();
		relation2.setBinding(relation2);
		entityType.getRelations().add(relation2);
		
		Operation operation1 = newOperationBuilder().withName("getRelation1")
				.withModifier(OperationModifier.NONE)
				.withCustomImplementation(false).withBinding("")
				.withBody("// to do")
				.build();
		
		Operation operation2 = newOperationBuilder().withName("getRelation2")
				.withModifier(OperationModifier.NONE)
				.withCustomImplementation(false).withBinding("")
				.withBody("// to do")
				.build();
		
		Operation operation3 = newOperationBuilder().withName("setRelation1")
				.withModifier(OperationModifier.NONE)
				.withCustomImplementation(false).withBinding("")
				.withBody("// to do")
				.build();
		
		Operation operation4 = newOperationBuilder().withName("setRelation2")
				.withModifier(OperationModifier.NONE)
				.withCustomImplementation(false).withBinding("")
				.withBody("// to do")
				.build();
		
		Operation operation5 = newOperationBuilder().withName("getattribute1")
				.withModifier(OperationModifier.NONE)
				.withCustomImplementation(false).withBinding("")
				.withBody("// to do")
				.build();
		
		Operation operation6 = newOperationBuilder().withName("getAttribute2")
				.withModifier(OperationModifier.NONE)
				.withCustomImplementation(false).withBinding("")
				.withBody("// to do")
				.build();
		
		Operation operation7 = newOperationBuilder().withName("setAttribute1")
				.withModifier(OperationModifier.NONE)
				.withCustomImplementation(false).withBinding("")
				.withBody("// to do")
				.build();
		
		Operation operation8 = newOperationBuilder().withName("SETATTRIBUTE2")
				.withModifier(OperationModifier.NONE)
				.withCustomImplementation(false).withBinding("")
				.withBody("// to do")
				.build();
		
		entityType.getOperations().addAll(ImmutableList.of(operation1,operation2,operation3,operation4,operation5,operation6,operation7,operation8));

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, parent, str)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of("OperationNameIsNotSetter|Name of operation setRelation1 cannot be an attribute or relation setter.",
				"OperationNameIsNotSetter|Name of operation SETATTRIBUTE2 cannot be an attribute or relation setter.",
				"OperationNameIsNotGetter|Name of operation getattribute1 cannot be an attribute or relation getter.",
				"OperationNameIsNotSetter|Name of operation setAttribute1 cannot be an attribute or relation setter.",
				"OperationNameIsNotGetter|Name of operation getRelation1 cannot be an attribute or relation getter.",
				"OperationNameIsNotSetter|Name of operation setRelation2 cannot be an attribute or relation setter.",
				"OperationNameIsNotGetter|Name of operation getAttribute2 cannot be an attribute or relation getter.",
				"OperationNameIsNotGetter|Name of operation getRelation2 cannot be an attribute or relation getter."),
				Collections.emptyList());
	}
}
