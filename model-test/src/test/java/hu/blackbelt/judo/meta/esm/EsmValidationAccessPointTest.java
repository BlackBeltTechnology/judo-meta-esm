package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newAccessPointBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newExposedServiceBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newExposedGraphBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newUnboundOperationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;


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
import hu.blackbelt.judo.meta.esm.accesspoint.ExposedGraph;
import hu.blackbelt.judo.meta.esm.accesspoint.ExposedService;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.UnboundOperation;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;

public class EsmValidationAccessPointTest {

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
	void testAccessPointNamesAreUnique() throws Exception {
		log.info("Testing critique: AccessPointNamesAreUnique");

		AccessPoint ap1 = newAccessPointBuilder().withName("ap").build();
		AccessPoint ap2 = newAccessPointBuilder().withName("ap").build();

		Package p1 = newPackageBuilder().withName("pkg1").withElements(ap1).build();
		Package p2 = newPackageBuilder().withName("pkg2").withElements(ap2).build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(p1, p2)).build();

		esmModel.addContent(m);
		runEpsilon(Collections.emptyList(),
				ImmutableList.of("AccessPointNamesAreUnique|Access point name is not unique: ap",
						"AccessPointNamesAreUnique|Access point name is not unique: ap"));
	}

	@Test
	void testAccessPointUnboundOperationsAreUnique() throws Exception {
		log.info("Testing constraint: AccessPointUnboundOperationsAreUnique");

		UnboundOperation operation = newUnboundOperationBuilder().withName("operation").build();

		ExposedService es1 = newExposedServiceBuilder().withOperation(operation).build();
		ExposedService es2 = newExposedServiceBuilder().withOperation(operation).build();

		AccessPoint ap1 = newAccessPointBuilder().withName("ap1").withExposedServices(ImmutableList.of(es1, es2))
				.build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(ap1)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"AccessPointUnboundOperationsAreUnique|Exposed services of access point ap1 are referencing to the same unbound operation."),
				Collections.emptyList());
	}
	
	@Test
	void testTargetIsMapped() throws Exception {
		log.info("Testing constraint: TargetIsMapped");

		TransferObjectType target = newTransferObjectTypeBuilder().withName("target").build();
		ExposedGraph eg = newExposedGraphBuilder().withName("eg").withTarget(target).withGetterExpression("expression").build();
		
		AccessPoint ap1 = newAccessPointBuilder().withName("ap1").withExposedGraphs(eg)
				.build();

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(ap1)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"TargetIsMapped|Target of exposed graph: eg must be mapped."),
				Collections.emptyList());
	}
}
