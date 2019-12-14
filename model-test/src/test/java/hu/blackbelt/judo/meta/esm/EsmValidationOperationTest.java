package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newAccessPointBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newExposedServiceBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newUnboundOperationBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newBoundOperationBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newParameterBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newTransferObjectTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newMappingBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newGeneralizationBuilder;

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
import hu.blackbelt.judo.meta.esm.accesspoint.AccessPoint;
import hu.blackbelt.judo.meta.esm.accesspoint.ExposedService;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.BoundOperation;
import hu.blackbelt.judo.meta.esm.operation.UnboundOperation;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;

public class EsmValidationOperationTest {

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

	//unboundOperation.evl
	
	@Test
	void testUnboundOperationNamesAreUnique() throws Exception {
		log.info("Testing critique: UnboundOperationNamesAreUnique");

		UnboundOperation uo1 = newUnboundOperationBuilder().withName("uo").build();
		UnboundOperation uo2 = newUnboundOperationBuilder().withName("uo").build();

		Package p1 = newPackageBuilder().withName("pkg1").withElements(uo1).build();
		Package p2 = newPackageBuilder().withName("pkg2").withElements(uo2).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(p1, p2)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(),
				ImmutableList.of("UnboundOperationNamesAreUnique|Unbound operation name is not unique: uo",
						"UnboundOperationNamesAreUnique|Unbound operation name is not unique: uo"));
	}

	//boundOperation.evl
	
	@Test
	void testContainerIsMapped() throws Exception {
		log.info("Testing constraint: ContainerIsMapped");

		BoundOperation operation = newBoundOperationBuilder().withName("operation").build();

		TransferObjectType to = newTransferObjectTypeBuilder().withName("to").withOperations(operation).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(to)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"ContainerIsMapped|Container of bound operation: operation must have mapping."),
				Collections.emptyList());
	}
	
	@Test
	void testOverridingWithValidInputTarget() throws Exception {
		log.info("Testing constraint: OverridingWithValidInputTarget");

		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());
		EntityType wrongTarget = newEntityTypeBuilder().withName("wrongTarget").build();
		wrongTarget.setMapping(newMappingBuilder().withTarget(wrongTarget).build());
		
		BoundOperation operation = newBoundOperationBuilder().withName("operation")
				.withInput(newParameterBuilder().withName("input").withTarget(target).build())
				.build();

		BoundOperation overriden = newBoundOperationBuilder().withName("operation")
				.withInput(newParameterBuilder().withName("input").withTarget(wrongTarget).build())
				.build();

		TransferObjectType parent = newTransferObjectTypeBuilder().withName("parent").withOperations(operation)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();
		
		TransferObjectType child = newTransferObjectTypeBuilder().withName("child").withOperations(overriden)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();
		
		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(parent,child,mapping, target, wrongTarget)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"OverridingWithValidInputTarget|"
				+ "Overriding of bound operation: operation of transfer object type: child cannot change the input parameter."),
				Collections.emptyList());
	}
	
	@Test
	void testOverridingWithoutInput() throws Exception {
		log.info("Testing constraint: OverridingWithoutInput");

		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());
		
		BoundOperation operation = newBoundOperationBuilder().withName("operation")
				.withInput(newParameterBuilder().withName("input").withTarget(target).build())
				.build();

		BoundOperation overriden = newBoundOperationBuilder().withName("operation")
				.build();

		TransferObjectType parent = newTransferObjectTypeBuilder().withName("parent").withOperations(operation)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();
		
		TransferObjectType child = newTransferObjectTypeBuilder().withName("child").withOperations(overriden)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();
		
		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(parent,child,mapping, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"OverridingWithoutInput|"
				+ "Overriding of bound operation: operation of transfer object type: child must have an input parameter, because the overriden has one."),
				Collections.emptyList());
	}
	
	@Test
	void testOverridingWithValidOutputTarget() throws Exception {
		log.info("Testing constraint: OverridingWithValidOutputTarget");

		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());
		EntityType wrongTarget = newEntityTypeBuilder().withName("wrongTarget").build();
		wrongTarget.setMapping(newMappingBuilder().withTarget(wrongTarget).build());
		
		BoundOperation operation = newBoundOperationBuilder().withName("operation")
				.withOutput(newParameterBuilder().withName("output").withTarget(target).build())
				.build();

		BoundOperation overriden = newBoundOperationBuilder().withName("operation")
				.withOutput(newParameterBuilder().withName("output").withTarget(wrongTarget).build())
				.build();

		TransferObjectType parent = newTransferObjectTypeBuilder().withName("parent").withOperations(operation)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();
		
		TransferObjectType child = newTransferObjectTypeBuilder().withName("child").withOperations(overriden)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();
		
		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(parent,child,mapping, target, wrongTarget)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"OverridingWithValidOutputTarget|"
				+ "Overriding of bound operation: operation of transfer object type: child cannot change the output parameter."),
				Collections.emptyList());
	}
	
	@Test
	void testOverridingWithoutOutput() throws Exception {
		log.info("Testing constraint: OverridingWithoutOutput");

		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());
		
		BoundOperation operation = newBoundOperationBuilder().withName("operation")
				.withOutput(newParameterBuilder().withName("output").withTarget(target).build())
				.build();

		BoundOperation overriden = newBoundOperationBuilder().withName("operation")
				.build();

		TransferObjectType parent = newTransferObjectTypeBuilder().withName("parent").withOperations(operation)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();
		
		TransferObjectType child = newTransferObjectTypeBuilder().withName("child").withOperations(overriden)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();
		
		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(parent,child,mapping, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"OverridingWithoutOutput|"
				+ "Overriding of bound operation: operation of transfer object type: child must have an output parameter, because the overriden has one."),
				Collections.emptyList());
	}
	
	@Test
	void testOverridingWithoutFaults() throws Exception {
		log.info("Testing constraint: OverridingWithoutFaults");

		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());
		
		BoundOperation operation = newBoundOperationBuilder().withName("operation")
				.withFaults(newParameterBuilder().withName("fault").withTarget(target).build())
				.build();

		BoundOperation overriden = newBoundOperationBuilder().withName("operation")
				.build();

		TransferObjectType parent = newTransferObjectTypeBuilder().withName("parent").withOperations(operation)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();
		
		TransferObjectType child = newTransferObjectTypeBuilder().withName("child").withOperations(overriden)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();
		
		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(parent,child,mapping, target)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"OverridingWithoutFaults|"
				+ "Overriding of bound operation: operation of transfer object type: child must have fault parameter(s), because the overriden has fault parameter(s)."),
				Collections.emptyList());
	}
	
	@Test
	void testOverridingWithValidFaults() throws Exception {
		log.info("Testing constraint: OverridingWithValidFaults");

		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		EntityType target = newEntityTypeBuilder().withName("target").build();
		target.setMapping(newMappingBuilder().withTarget(target).build());
		EntityType target2 = newEntityTypeBuilder().withName("wrongTarget").build();
		target2.setMapping(newMappingBuilder().withTarget(target2).build());
		
		BoundOperation operation = newBoundOperationBuilder().withName("operation")
				.withFaults(ImmutableList.of(newParameterBuilder().withName("fault1").withTarget(target).build(),
						newParameterBuilder().withName("fault2").withTarget(target2).build()))
				.build();

		BoundOperation overriden = newBoundOperationBuilder().withName("operation")
				.withFaults(ImmutableList.of(newParameterBuilder().withName("fault1").withTarget(target).build()))
				.build();

		TransferObjectType parent = newTransferObjectTypeBuilder().withName("parent").withOperations(operation)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();
		
		TransferObjectType child = newTransferObjectTypeBuilder().withName("child").withOperations(overriden)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();
		
		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(parent,child,mapping, target, target2)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"OverridingWithValidFaults|"
				+ "Overriding of bound operation: operation of transfer object type: child cannot change the fault parameters."),
				Collections.emptyList());
	}
	
	@Test
	void testInheritedBoundOperationHasNoImplementation() throws Exception {
		log.info("Testing constraint: InheritedBoundOperationHasNoImplementation");

		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		
		BoundOperation operation = newBoundOperationBuilder().withName("operation")
				.withBody("implementation")
				.build();

		BoundOperation overriden = newBoundOperationBuilder().withName("operation")
				.build();

		TransferObjectType parent = newTransferObjectTypeBuilder().withName("parent").withOperations(operation)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();
		
		TransferObjectType child = newTransferObjectTypeBuilder().withName("child").withOperations(overriden)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();
		
		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(parent,child,mapping)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"InheritedBoundOperationHasNoImplementation|Bases of bound operation: operation (in: child) cannot have implementation, if operation doesn't have one."),
				Collections.emptyList());
	}
}
