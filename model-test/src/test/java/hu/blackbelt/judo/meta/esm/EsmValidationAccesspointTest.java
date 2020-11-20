package hu.blackbelt.judo.meta.esm;

import com.google.common.collect.ImmutableList;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.AccessType;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.ModelBuilder;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.PackageBuilder;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.util.builder.StringTypeBuilder;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newNumericTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;

public class EsmValidationAccesspointTest {

    private static final Logger logger = LoggerFactory.getLogger(EsmValidationAccesspointTest.class);
    private final String createdSourceModelName = "urn:esm.judo-meta-esm";
    // private ExecutionContext executionContext;
    // EsmModelResourceSupport esmModelSupport;
    private EsmModel esmModel;
    private Log log = new Slf4jLog();
    // private EsmUtils esmUtils;

    @BeforeEach
    void setUp() {
        esmModel = EsmModel.buildEsmModel().uri(URI.createURI(createdSourceModelName)).name("test").build();
    }

    private void runEpsilon(Collection<String> expectedErrors, Collection<String> expectedWarnings) throws Exception {
        try {
        	logger.debug("ESM diagnostics: {}", esmModel.getDiagnosticsAsString());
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
    void testAtLeastOneClaimAttributeIsIdentifier() throws Exception {
        log.info("Testing constraint: AtLeastOneClaimAttributeIsIdentifier");

        final EntityType entity = newEntityTypeBuilder()
                .withName("entity")
                .build();
        useEntityType(entity)
        	.withMapping(newMappingBuilder().withTarget(entity).build())
        	.build();

        NumericType numeric = newNumericTypeBuilder()
        		.withName("numeric")
        		.withPrecision(2)
        		.withScale(1)
        		.build();
        
        DataMember id = newDataMemberBuilder()
        		.withName("id")
        		.withDataType(numeric)
        		.withMemberType(MemberType.STORED)
        		.withRequired(true)
        		.withIdentifier(false)
        		.build();
        useDataMember(id)
        	.withBinding(id)
        	.build();
        useEntityType(entity)
        	.withAttributes(id)
        	.build();
    	
        ActorType actor = newActorTypeBuilder()
        		.withName("actor")
        		.withClaims(newClaimBuilder().withAttribute(id).build())
        		.withAnonymous(true)
        		.withPrincipal(entity)
        		.build();
    	useTransferObjectType(entity)
    		.withActorType(actor)
    		.build();

        final Model model = newModelBuilder()
        		.withName("model")
                .withElements(Arrays.asList(entity, numeric, actor))
                .build();

        esmModel.addContent(model);
        runEpsilon(ImmutableList.of("AtLeastOneClaimAttributeIsIdentifier|At least one claim of actor type: actor must reference an identifier"),
                Collections.emptyList());
    }
    
    @Test
    void testClaimAttributesAreMembersOfPrincipal() throws Exception {
        log.info("Testing constraint: ClaimAttributesAreMembersOfPrincipal");

        final EntityType entity = newEntityTypeBuilder()
                .withName("entity")
                .build();
        useEntityType(entity)
        	.withMapping(newMappingBuilder().withTarget(entity).build())
        	.build();
        
        final EntityType entity2 = newEntityTypeBuilder()
                .withName("entity2")
                .build();
        useEntityType(entity2)
        	.withMapping(newMappingBuilder().withTarget(entity2).build())
        	.build();

        NumericType numeric = newNumericTypeBuilder()
        		.withName("numeric")
        		.withPrecision(2)
        		.withScale(1)
        		.build();
        
        DataMember id = newDataMemberBuilder()
        		.withName("id")
        		.withDataType(numeric)
        		.withMemberType(MemberType.STORED)
        		.withRequired(true)
        		.withIdentifier(true)
        		.build();
        useDataMember(id)
        	.withBinding(id)
        	.build();
        useEntityType(entity2)
        	.withAttributes(id)
        	.build();
    	
        ActorType actor = newActorTypeBuilder()
        		.withName("actor")
        		.withClaims(newClaimBuilder().withAttribute(id).build())
        		.withPrincipal(entity)
        		.withAnonymous(true)
        		.build();
    	useTransferObjectType(entity)
    		.withActorType(actor)
    		.build();

        final Model model = newModelBuilder()
        		.withName("model")
                .withElements(Arrays.asList(entity, entity2, numeric, actor))
                .build();

        esmModel.addContent(model);
        runEpsilon(ImmutableList.of("ClaimAttributesAreMembersOfPrincipal|Attributes referenced by claims must be members of the principal of actor type: actor"),
                Collections.emptyList());
    }
    
    @Test
    void testRealmIsDefinedIfNotAnonymous() throws Exception {
        log.info("Testing constraint: RealmIsDefinedIfNotAnonymous");

        final EntityType entity = newEntityTypeBuilder()
                .withName("entity")
                .build();
        useEntityType(entity)
        	.withMapping(newMappingBuilder().withTarget(entity).build())
        	.build();
        
        final TransferObjectType ap = newTransferObjectTypeBuilder()
                .withName("AP")
                .build();
    	
        ActorType actor = newActorTypeBuilder()
        		.withName("actor")
        		.withPrincipal(ap)
        		.withAnonymous(false)
        		.withRealm("  ")
        		.build();
    	useTransferObjectType(ap)
    		.withActorType(actor)
    		.build();

        final Model model = newModelBuilder()
        		.withName("model")
                .withElements(Arrays.asList(entity, ap, actor))
                .build();

        esmModel.addContent(model);
        runEpsilon(ImmutableList.of("RealmIsDefinedIfNotAnonymous|Realm must be defined for non anonymous actor type: actor"),
                Collections.emptyList());
    }

	@Test
	void testGetterMustBeSetIfTypeIsDerived() throws Exception {
		log.info("Testing constraint: GetterMustBeSetIfTypeIsDerived");

		final EntityType entity = newEntityTypeBuilder()
				.withName("entity")
				.build();
		useEntityType(entity)
				.withMapping(newMappingBuilder().withTarget(entity).build())
				.build();

		final TransferObjectType ap = newTransferObjectTypeBuilder()
				.withName("AP")
				.build();

		ActorType actor = newActorTypeBuilder()
				.withName("actor")
				.withPrincipal(ap)
				.withAnonymous(true)
				.build();
		useTransferObjectType(ap)
				.withActorType(actor)
				.build();

		Access access1 = newAccessBuilder()
				.withName("entity1")
				.withLower(0)
				.withUpper(-1)
				.withTarget(entity)
				.withAccessType(AccessType.DERIVED)
				.withGetterExpression("")
				.build();
		Access access2 = newAccessBuilder()
				.withName("entity2")
				.withLower(0)
				.withUpper(-1)
				.withTarget(entity)
				.withAccessType(AccessType.DERIVED)
				.build();

		useActorType(actor).withAccesses(access1,access2).build();

		final Model model = newModelBuilder()
				.withName("model")
				.withElements(Arrays.asList(entity, ap, actor))
				.build();

		esmModel.addContent(model);
		runEpsilon(ImmutableList.of("GetterMustBeSetIfTypeIsDerived|Getter expression must be set if access: entity1 is derived.",
								"GetterMustBeSetIfTypeIsDerived|Getter expression must be set if access: entity2 is derived."),
				Collections.emptyList());
	}
}
