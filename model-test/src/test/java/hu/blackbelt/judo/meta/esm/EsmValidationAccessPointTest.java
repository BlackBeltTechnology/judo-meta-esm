package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newActorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newGeneralizationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newMappingBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newTransferObjectTypeBuilder;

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
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.Realm;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;

public class EsmValidationAccessPointTest {

	private static final Logger logger = LoggerFactory.getLogger(EsmValidationAccessPointTest.class);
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
    void testCustomRealmIsValid() throws Exception {
        log.info("Testing constraint: CustomRealmIsValid");

		EntityType E1 = newEntityTypeBuilder().withName("E1").build();
		E1.setMapping(newMappingBuilder().withTarget(E1).build());
		TransferObjectType T1 = newTransferObjectTypeBuilder().withName("T1").build();
		T1.setMapping(newMappingBuilder().withTarget(E1).build());
		
		ActorType A1 = newActorTypeBuilder().withRealm(Realm.CUSTOM).withCustomRealm("").build();
		T1.setActorType(A1);

		EntityType E2 = newEntityTypeBuilder().withName("E2").build();
		E2.setMapping(newMappingBuilder().withTarget(E2).build());
		ActorType A2 = newActorTypeBuilder().withRealm(Realm.CUSTOM).withCustomRealm("").build();
		E2.setActorType(A2);
		
		TransferObjectType T2 = newTransferObjectTypeBuilder().withName("T2").build();
		ActorType A3 = newActorTypeBuilder().withRealm(Realm.CUSTOM).withCustomRealm("").build();
		T2.setActorType(A3);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(E1, E2, T1, T2)).build();

		esmModel.addContent(m);
		runEpsilon(ImmutableList.of(
				"CustomRealmIsValid|Realm name must be defined if realm is CUSTOM of Transfer Object Type: T1",
				"CustomRealmIsValid|Realm name must be defined if realm is CUSTOM of Transfer Object Type: E2",
				"CustomRealmIsValid|Realm name must be defined if realm is CUSTOM of Transfer Object Type: T2"),
				Collections.emptyList());
    }
}
