package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newGeneralizationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newTransferObjectTypeBuilder;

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
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;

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
		EntityType entity2 = newEntityTypeBuilder().withName("Entity").build();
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
		EntityType E2 = newEntityTypeBuilder().withName("E2").build();
		EntityType E3 = newEntityTypeBuilder().withName("E3").build();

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
	void testTargetOfGeneralizationMustMatchGeneralizationContainer() throws Exception {
		log.info("Testing constraint: TargetOfGeneralizationMustMatchGeneralizationContainer");

		EntityType E1 = newEntityTypeBuilder().withName("E1").build();
		TransferObjectType T1 = newTransferObjectTypeBuilder().withName("T1").build();
		
		EntityType E2 = newEntityTypeBuilder().withName("E2").build();
		TransferObjectType T2 = newTransferObjectTypeBuilder().withName("T2").build();

		E1.getGeneralizations().add(newGeneralizationBuilder().withTarget(T1).build());
		T2.getGeneralizations().add(newGeneralizationBuilder().withTarget(E2).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(E1, E2, T1, T2)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"TargetOfGeneralizationMustMatchGeneralizationContainer|Type of generalization target: T1 doesn't match type of the container: E1",
				"TargetOfGeneralizationMustMatchGeneralizationContainer|Type of generalization target: E2 doesn't match type of the container: T2"),
				Collections.emptyList());
	}
}
