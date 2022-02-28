package hu.blackbelt.judo.meta.esm;

import com.google.common.collect.ImmutableList;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.AccessType;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.ClaimType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.ModelBuilder;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.PackageBuilder;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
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
    void testClaimAttributesAreMembersOfPrincipal() throws Exception {
        log.info("Testing constraint: ClaimAttributesAreMembersOfPrincipal");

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
        
        DataMember id1 = newDataMemberBuilder()
                .withName("id")
                .withDataType(numeric)
                .withMemberType(MemberType.STORED)
                .withRequired(true)
                .withIdentifier(true)
                .build();
        useDataMember(id1)
            .withBinding(id1)
            .build();
        useEntityType(entity)
            .withAttributes(id1)
            .build();
        
        final EntityType entity2 = newEntityTypeBuilder()
                .withName("entity2")
                .build();
        useEntityType(entity2)
            .withMapping(newMappingBuilder().withTarget(entity2).build())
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
                .withClaims(newClaimBuilder().withAttribute(id).withClaimType(ClaimType.EMAIL).build())
                .withPrincipal(entity)
                .withAnonymous(true)
                .withManaged(false)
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
                null);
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
        useEntityType(entity)
            .withAttributes(id)
            .build();
        
        final TransferObjectType ap = newTransferObjectTypeBuilder()
                .withName("AP")
                .build();
        
        ActorType actor = newActorTypeBuilder()
                .withName("actor")
                .withPrincipal(ap)
                .withAnonymous(false)
                .withRealm("  ")
                .withManaged(false)
                .build();
        useTransferObjectType(ap)
            .withActorType(actor)
            .build();

        final Model model = newModelBuilder()
                .withName("model")
                .withElements(Arrays.asList(entity, ap, actor, numeric))
                .build();

        esmModel.addContent(model);
        runEpsilon(ImmutableList.of("RealmIsDefinedIfNotAnonymous|Realm must be defined for non anonymous actor type: actor"),
                null);
    }

    @Test
    void testGetterMustBeSetIfTypeIsDerived() throws Exception {
        log.info("Testing constraints: GetterMustBeSetIfTypeIsDerived, ManagedActorsUsernameOrEmailClaimIsSpecified");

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
                .withIdentifier(true)
                .build();
        useDataMember(id)
            .withBinding(id)
            .build();
        useEntityType(entity)
            .withAttributes(id)
            .build();

        DataMember idAttribute = newDataMemberBuilder().withName("id").withDataType(numeric).withIdentifier(true).build();
        idAttribute.setBinding(idAttribute);
        EntityType mappedEntity = newEntityTypeBuilder().withName("mappedE")
                .withAttributes(idAttribute)
                .build();
        mappedEntity.setMappedEntity(mappedEntity);
        
        final TransferObjectType ap = newTransferObjectTypeBuilder()
                .withName("AP")
                .withMapping(newMappingBuilder().withTarget(mappedEntity).build())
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
                .withElements(Arrays.asList(entity, ap, actor, numeric, mappedEntity))
                .build();

        esmModel.addContent(model);
        runEpsilon(ImmutableList.of("GetterMustBeSetIfTypeIsDerived|Getter expression must be set if access: entity1 is derived.",
                                "GetterMustBeSetIfTypeIsDerived|Getter expression must be set if access: entity2 is derived.",
                                "ManagedActorsUsernameOrEmailClaimIsSpecified|Managed actor: actor must have a USERNAME or an EMAIL claim specified.",
                                "AtLeastOneClaimAttributeIsIdentifier|At least one claim of actor type: actor must reference an identifier"),
                null);
    }
    
    @Test
    void testAllClaimsAreReferencingDifferentAttributes() throws Exception {
        log.info("Testing constraints: AllClaimsAreReferencingDifferentAttributes, OnlyOneEmailClaimIsDefined, OnlyOneUsernameClaimIsDefined");

        final EntityType entity = newEntityTypeBuilder()
                .withName("entity")
                .build();
        useEntityType(entity)
                .withMapping(newMappingBuilder().withTarget(entity).build())
                .build();
        StringType str = newStringTypeBuilder()
                .withName("numeric")
                .withMaxLength(256)
                .build();
        DataMember email = newDataMemberBuilder()
                .withName("email")
                .withDataType(str)
                .withMemberType(MemberType.STORED)
                .withRequired(true)
                .withIdentifier(true)
                .build();
        useDataMember(email)
            .withBinding(email)
            .build();
        DataMember username = newDataMemberBuilder()
                .withName("username")
                .withDataType(str)
                .withMemberType(MemberType.STORED)
                .withRequired(true)
                .build();
        useDataMember(username)
            .withBinding(username)
            .build();
        useEntityType(entity)
            .withAttributes(email,username)
            .build();
        
        DataMember emailMapping = newDataMemberBuilder()
                .withName("email")
                .withDataType(str)
                .withMemberType(MemberType.MAPPED)
                .withRequired(true)
                .build();
        useDataMember(emailMapping)
            .withBinding(email)
            .build();
        DataMember usernameMapping = newDataMemberBuilder()
                .withName("id")
                .withDataType(str)
                .withMemberType(MemberType.MAPPED)
                .withRequired(true)
                .build();
        useDataMember(usernameMapping)
            .withBinding(username)
            .build();

        final TransferObjectType ap = newTransferObjectTypeBuilder()
                .withName("AP")
                .withMapping(newMappingBuilder().withTarget(entity).build())
                .withAttributes(emailMapping, usernameMapping)
                .build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor")
                .withPrincipal(ap)
                .withAnonymous(true)
                .withClaims(newClaimBuilder().withClaimType(ClaimType.EMAIL).withAttribute(emailMapping).build(),
                        newClaimBuilder().withClaimType(ClaimType.UNDEFINED).withAttribute(emailMapping).build(),
                        newClaimBuilder().withClaimType(ClaimType.USERNAME).withAttribute(usernameMapping).build())
                .build();
        useTransferObjectType(ap)
                .withActorType(actor)
                .build();
        
        final Model model = newModelBuilder()
                .withName("model")
                .withElements(Arrays.asList(entity, ap, actor, str))
                .build();

        esmModel.addContent(model);
        runEpsilon(ImmutableList.of(
                "AllClaimsAreReferencingDifferentAttributes|EMAIL and UNDEFINED claims of actor type: model must reference different attributes, but the following attributes are referenced by more than one claims: AP.email",
                "ClaimOfMappedActorIsValidMapped|Claim attribute: id of mapped actor: model must be mapped to identifier or derived."),
                null);
    }
    
    @Test
    void testOnlyOneUsernameAndEmailClaimIsDefined() throws Exception {
        log.info("Testing constraints: OnlyOneEmailClaimIsDefined, OnlyOneUsernameClaimIsDefined");

        final EntityType entity = newEntityTypeBuilder()
                .withName("entity")
                .build();
        useEntityType(entity)
                .withMapping(newMappingBuilder().withTarget(entity).build())
                .build();
        StringType str = newStringTypeBuilder()
                .withName("numeric")
                .withMaxLength(256)
                .build();
        DataMember name = newDataMemberBuilder()
                .withName("id")
                .withDataType(str)
                .withMemberType(MemberType.STORED)
                .withRequired(true)
                .withIdentifier(true)
                .build();
        useDataMember(name)
            .withBinding(name)
            .build();
        DataMember email = newDataMemberBuilder()
                .withName("email")
                .withDataType(str)
                .withMemberType(MemberType.STORED)
                .withRequired(true)
                .withIdentifier(true)
                .build();
        useDataMember(email)
            .withBinding(email)
            .build();
        DataMember name2 = newDataMemberBuilder()
                .withName("id2")
                .withDataType(str)
                .withMemberType(MemberType.STORED)
                .withRequired(true)
                .withIdentifier(true)
                .build();
        useDataMember(name2)
            .withBinding(name2)
            .build();
        DataMember email2 = newDataMemberBuilder()
                .withName("email2")
                .withDataType(str)
                .withMemberType(MemberType.STORED)
                .withRequired(true)
                .withIdentifier(true)
                .build();
        useDataMember(email2)
            .withBinding(email2)
            .build();
        useEntityType(entity)
            .withAttributes(name, email, name2, email2)
            .build();
        
        DataMember nameMapping = newDataMemberBuilder()
                .withName("id")
                .withDataType(str)
                .withMemberType(MemberType.MAPPED)
                .withRequired(true)
                .build();
        useDataMember(nameMapping)
            .withBinding(name)
            .build();
        DataMember emailMapping = newDataMemberBuilder()
                .withName("email")
                .withDataType(str)
                .withMemberType(MemberType.MAPPED)
                .withRequired(true)
                .build();
        useDataMember(emailMapping)
            .withBinding(email)
            .build();
        
        DataMember nameMapping2 = newDataMemberBuilder()
                .withName("id2")
                .withDataType(str)
                .withMemberType(MemberType.MAPPED)
                .withRequired(true)
                .build();
        useDataMember(nameMapping2)
            .withBinding(name2)
            .build();
        DataMember emailMapping2 = newDataMemberBuilder()
                .withName("email2")
                .withDataType(str)
                .withMemberType(MemberType.MAPPED)
                .withRequired(true)
                .build();
        useDataMember(emailMapping2)
            .withBinding(email2)
            .build();
        final TransferObjectType ap = newTransferObjectTypeBuilder()
                .withName("AP")
                .withMapping(newMappingBuilder().withTarget(entity).build())
                .withAttributes(emailMapping, nameMapping, emailMapping2, nameMapping2)
                .build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor")
                .withPrincipal(ap)
                .withAnonymous(true)
                .withClaims(newClaimBuilder().withClaimType(ClaimType.EMAIL).withAttribute(emailMapping).build(),
                        newClaimBuilder().withClaimType(ClaimType.EMAIL).withAttribute(nameMapping).build(),
                        newClaimBuilder().withClaimType(ClaimType.USERNAME).withAttribute(emailMapping2).build(),
                        newClaimBuilder().withClaimType(ClaimType.USERNAME).withAttribute(nameMapping2).build())
                .build();
        useTransferObjectType(ap)
                .withActorType(actor)
                .build();
        
        final Model model = newModelBuilder()
                .withName("model")
                .withElements(Arrays.asList(entity, ap, actor, str))
                .build();

        esmModel.addContent(model);
        runEpsilon(ImmutableList.of("OnlyOneEmailClaimIsDefined|Only one EMAIL claim can be defined, but actor type actor has more than one: AP.email, AP.id",
                "OnlyOneUsernameClaimIsDefined|Only one USERNAME claim can be defined, but actor type actor has more than one: AP.email2, AP.id2"),
                null);
    }
    
       @Test
        void testPrincipalHasNoRelationsAndOperations() throws Exception {
            log.info("Testing critique: PrincipalHasNoRelationsAndOperations");

            final EntityType entity = newEntityTypeBuilder()
                    .withName("entity")
                    .build();
            useEntityType(entity)
                    .withMapping(newMappingBuilder().withTarget(entity).build())
                    .build();
            StringType str = newStringTypeBuilder()
                    .withName("numeric")
                    .withMaxLength(256)
                    .build();
            DataMember email = newDataMemberBuilder()
                    .withName("email")
                    .withDataType(str)
                    .withMemberType(MemberType.STORED)
                    .withRequired(true)
                    .withIdentifier(true)
                    .build();
            useDataMember(email)
                .withBinding(email)
                .build();
            useEntityType(entity)
                .withAttributes(email)
                .build();
            DataMember emailMapping = newDataMemberBuilder()
                    .withName("email")
                    .withDataType(str)
                    .withMemberType(MemberType.MAPPED)
                    .withRequired(true)
                    .build();
            useDataMember(emailMapping)
                .withBinding(email)
                .build();
            final TransferObjectType ap = newTransferObjectTypeBuilder()
                    .withName("AP")
                    .withMapping(newMappingBuilder().withTarget(entity).build())
                    .withAttributes(emailMapping)
                    .build();

            ActorType actor = newActorTypeBuilder()
                    .withName("actor")
                    .withPrincipal(ap)
                    .withAnonymous(true)
                    .withClaims(newClaimBuilder().withClaimType(ClaimType.EMAIL).withAttribute(emailMapping).build())
                    .build();
            useTransferObjectType(ap)
                    .withActorType(actor)
                    .build();
            
            final EntityType target = newEntityTypeBuilder()
                    .withName("target")
                    .build();
            useEntityType(target)
                    .withMapping(newMappingBuilder().withTarget(target).build())
                    .build();
            final TransferObjectType targetMapping = newTransferObjectTypeBuilder()
                    .withName("targetMapping")
                    .withMapping(newMappingBuilder().withTarget(target).build())
                    .build();
            
            OneWayRelationMember relation = newOneWayRelationMemberBuilder()
                    .withName("target")
                    .withLower(1)
                    .withUpper(1)
                    .withTarget(target)
                    .build();
            relation.setBinding(relation);
            useEntityType(entity).withRelations(relation).build();
            
            OneWayRelationMember relationMapping = newOneWayRelationMemberBuilder()
                    .withName("target")
                    .withRelationKind(RelationKind.AGGREGATION)
                    .withMemberType(MemberType.MAPPED)
                    .withLower(1)
                    .withUpper(1)
                    .withTarget(targetMapping)
                    .build();
            relationMapping.setBinding(relation);
            useTransferObjectType(ap).withRelations(relationMapping).build();
            
            final Model model = newModelBuilder()
                    .withName("model")
                    .withElements(Arrays.asList(entity, target, targetMapping, ap, actor, str))
                    .build();

            esmModel.addContent(model);
            runEpsilon(Collections.emptyList(),
                    ImmutableList.of("PrincipalHasNoRelationsAndOperations|Principal of actor actor should not have relations and operations."));
        }


    @Test
    void testAccessTargetMustBeMapped() throws Exception {
        log.info("Testing constraint: AccessTargetMustBeMapped");

        final EntityType entity = newEntityTypeBuilder()
                .withName("entity")
                .build();
        useEntityType(entity)
                .withMapping(newMappingBuilder().withTarget(entity).build())
                .build();

        final TransferObjectType transferObjectType = newTransferObjectTypeBuilder()
                .withName("transfer")
                .build();

        StringType str = newStringTypeBuilder()
                .withName("string")
                .withMaxLength(256)
                .build();

        DataMember email = newDataMemberBuilder()
                .withName("email")
                .withDataType(str)
                .withMemberType(MemberType.STORED)
                .withRequired(true)
                .withIdentifier(true)
                .build();
        useDataMember(email)
                .withBinding(email)
                .build();
        useEntityType(entity)
                .withAttributes(email)
                .build();

        DataMember emailMapping = newDataMemberBuilder()
                .withName("email")
                .withDataType(str)
                .withMemberType(MemberType.MAPPED)
                .withRequired(true)
                .build();
        useDataMember(emailMapping)
                .withBinding(email)
                .build();

        final TransferObjectType ap = newTransferObjectTypeBuilder()
                .withName("AP")
                .withAttributes(emailMapping)
                .withMapping(newMappingBuilder().withTarget(entity).build())
                .build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor")
                .withClaims(newClaimBuilder().withAttribute(emailMapping).withClaimType(ClaimType.EMAIL).build())
                .withPrincipal(ap)
                .withAnonymous(true)
                .withManaged(false)
                .build();

        useTransferObjectType(ap)
                .withActorType(actor)
                .build();

        Access access1 = newAccessBuilder()
                .withName("entity1")
                .withLower(0)
                .withUpper(-1)
                .withTarget(transferObjectType)
                .withAccessType(AccessType.ALL)
                .withGetterExpression("")
                .build();

        useActorType(actor).withAccesses(access1).build();

        final Model model = newModelBuilder()
                .withName("model")
                .withElements(Arrays.asList(entity, ap, actor, str, entity, transferObjectType))
                .build();

        esmModel.addContent(model);
        runEpsilon(ImmutableList.of("AccessTargetMustBeMapped|Access target have to be mapped : entity1."),
                null);
    }
}
