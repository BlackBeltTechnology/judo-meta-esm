package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newNumericTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;

/*-
 * #%L
 * Judo :: Esm :: Model :: Test
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import com.google.common.collect.ImmutableList;
import hu.blackbelt.judo.meta.esm.accesspoint.*;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import java.util.Arrays;
import java.util.Collections;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Integration tests for ESM validation (access point rules).
 *
 * <p>This test class validates access point validation rules using both EVL and Java validators
 * via parameterized tests. Each test runs twice - once with EVL and once with Java validation.</p>
 *
 * @see AbstractEsmValidationTest
 * @see ValidatorType
 */
@Slf4j
public class EsmValidationAccesspointTest extends AbstractEsmValidationTest {

    @ParameterizedTest(name = "testClaimAttributesAreMembersOfPrincipal [{0}]")
    @EnumSource(ValidatorType.class)
    void testClaimAttributesAreMembersOfPrincipal(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: ClaimAttributesAreMembersOfPrincipal [{}]",
            type
        );

        final EntityType entity = newEntityTypeBuilder()
            .withName("entity")
            .build();
        useEntityType(entity)
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();

        DataMember id1 = newDataMemberBuilder()
            .withName("id")
            .withDataType(numeric)
            .withMemberType(MemberType.STORED)
            .withRequired(true)
            .withIdentifier(true)
            .build();
        useDataMember(id1).withBinding(id1).build();
        useEntityType(entity).withAttributes(id1).build();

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
        useDataMember(id).withBinding(id).build();
        useEntityType(entity2).withAttributes(id).build();

        ActorType actor = newActorTypeBuilder()
            .withName("actor")
            .withClaims(
                newClaimBuilder()
                    .withAttribute(id)
                    .withClaimType(ClaimType.EMAIL)
                    .build()
            )
            .withPrincipal(entity)
            .withAnonymous(true)
            .withManaged(false)
            .build();
        useTransferObjectType(entity).withActorType(actor).build();

        final Model model = newModelBuilder()
            .withName("model")
            .withElements(Arrays.asList(entity, entity2, numeric, actor))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of("ClaimAttributesAreMembersOfPrincipal"),
            null
        );
    }

    @ParameterizedTest(name = "testRealmIsDefinedIfNotAnonymous [{0}]")
    @EnumSource(ValidatorType.class)
    void testRealmIsDefinedIfNotAnonymous(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: RealmIsDefinedIfNotAnonymous [{}]", type);

        final EntityType entity = newEntityTypeBuilder()
            .withName("entity")
            .build();
        useEntityType(entity)
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();

        DataMember id = newDataMemberBuilder()
            .withName("id")
            .withDataType(numeric)
            .withMemberType(MemberType.STORED)
            .withRequired(true)
            .withIdentifier(true)
            .build();
        useDataMember(id).withBinding(id).build();
        useEntityType(entity).withAttributes(id).build();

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
        useTransferObjectType(ap).withActorType(actor).build();

        final Model model = newModelBuilder()
            .withName("model")
            .withElements(Arrays.asList(entity, ap, actor, numeric))
            .build();

        esmModel.addContent(model);
        runValidation(ImmutableList.of("RealmIsDefinedIfNotAnonymous"), null);
    }

    @ParameterizedTest(name = "testGetterMustBeSetIfTypeIsDerived [{0}]")
    @EnumSource(ValidatorType.class)
    void testGetterMustBeSetIfTypeIsDerived(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: GetterMustBeSetIfTypeIsDerived [{}]",
            type
        );

        final EntityType entity = newEntityTypeBuilder()
            .withName("entity")
            .build();
        useEntityType(entity)
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();
        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();
        DataMember id = newDataMemberBuilder()
            .withName("id")
            .withDataType(numeric)
            .withMemberType(MemberType.STORED)
            .withRequired(true)
            .withIdentifier(true)
            .build();
        useDataMember(id).withBinding(id).build();
        useEntityType(entity).withAttributes(id).build();

        DataMember idAttribute = newDataMemberBuilder()
            .withName("id")
            .withDataType(numeric)
            .withIdentifier(true)
            .build();
        idAttribute.setBinding(idAttribute);
        EntityType mappedEntity = newEntityTypeBuilder()
            .withName("mappedE")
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
        useTransferObjectType(ap).withActorType(actor).build();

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

        useActorType(actor).withAccesses(access1, access2).build();

        final Model model = newModelBuilder()
            .withName("model")
            .withElements(
                Arrays.asList(entity, ap, actor, numeric, mappedEntity)
            )
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of(
                "GetterMustBeSetIfTypeIsDerived",
                "GetterMustBeSetIfTypeIsDerived",
                "ManagedActorsUsernameOrEmailClaimIsSpecified",
                "AtLeastOneClaimAttributeIsIdentifier"
            ),
            null
        );
    }

    @ParameterizedTest(
        name = "testAllClaimsAreReferencingDifferentAttributes [{0}]"
    )
    @EnumSource(ValidatorType.class)
    void testAllClaimsAreReferencingDifferentAttributes(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: AllClaimsAreReferencingDifferentAttributes [{}]",
            type
        );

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
        useDataMember(email).withBinding(email).build();
        DataMember username = newDataMemberBuilder()
            .withName("username")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .withRequired(true)
            .build();
        useDataMember(username).withBinding(username).build();
        useEntityType(entity).withAttributes(email, username).build();

        DataMember emailMapping = newDataMemberBuilder()
            .withName("email")
            .withDataType(str)
            .withMemberType(MemberType.MAPPED)
            .withRequired(true)
            .build();
        useDataMember(emailMapping).withBinding(email).build();
        DataMember usernameMapping = newDataMemberBuilder()
            .withName("id")
            .withDataType(str)
            .withMemberType(MemberType.MAPPED)
            .withRequired(true)
            .build();
        useDataMember(usernameMapping).withBinding(username).build();

        final TransferObjectType ap = newTransferObjectTypeBuilder()
            .withName("AP")
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .withAttributes(emailMapping, usernameMapping)
            .build();

        ActorType actor = newActorTypeBuilder()
            .withName("actor")
            .withPrincipal(ap)
            .withAnonymous(true)
            .withClaims(
                newClaimBuilder()
                    .withClaimType(ClaimType.EMAIL)
                    .withAttribute(emailMapping)
                    .build(),
                newClaimBuilder()
                    .withClaimType(ClaimType.UNDEFINED)
                    .withAttribute(emailMapping)
                    .build(),
                newClaimBuilder()
                    .withClaimType(ClaimType.USERNAME)
                    .withAttribute(usernameMapping)
                    .build()
            )
            .build();
        useTransferObjectType(ap).withActorType(actor).build();

        final Model model = newModelBuilder()
            .withName("model")
            .withElements(Arrays.asList(entity, ap, actor, str))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of(
                "AllClaimsAreReferencingDifferentAttributes",
                "ClaimOfMappedActorIsValidMapped"
            ),
            null
        );
    }

    @ParameterizedTest(name = "testOnlyOneUsernameAndEmailClaimIsDefined [{0}]")
    @EnumSource(ValidatorType.class)
    void testOnlyOneUsernameAndEmailClaimIsDefined(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraints: OnlyOneEmailClaimIsDefined, OnlyOneUsernameClaimIsDefined [{}]",
            type
        );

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
        useDataMember(name).withBinding(name).build();
        DataMember email = newDataMemberBuilder()
            .withName("email")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .withRequired(true)
            .withIdentifier(true)
            .build();
        useDataMember(email).withBinding(email).build();
        DataMember name2 = newDataMemberBuilder()
            .withName("id2")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .withRequired(true)
            .withIdentifier(true)
            .build();
        useDataMember(name2).withBinding(name2).build();
        DataMember email2 = newDataMemberBuilder()
            .withName("email2")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .withRequired(true)
            .withIdentifier(true)
            .build();
        useDataMember(email2).withBinding(email2).build();
        useEntityType(entity)
            .withAttributes(name, email, name2, email2)
            .build();

        DataMember nameMapping = newDataMemberBuilder()
            .withName("id")
            .withDataType(str)
            .withMemberType(MemberType.MAPPED)
            .withRequired(true)
            .build();
        useDataMember(nameMapping).withBinding(name).build();
        DataMember emailMapping = newDataMemberBuilder()
            .withName("email")
            .withDataType(str)
            .withMemberType(MemberType.MAPPED)
            .withRequired(true)
            .build();
        useDataMember(emailMapping).withBinding(email).build();

        DataMember nameMapping2 = newDataMemberBuilder()
            .withName("id2")
            .withDataType(str)
            .withMemberType(MemberType.MAPPED)
            .withRequired(true)
            .build();
        useDataMember(nameMapping2).withBinding(name2).build();
        DataMember emailMapping2 = newDataMemberBuilder()
            .withName("email2")
            .withDataType(str)
            .withMemberType(MemberType.MAPPED)
            .withRequired(true)
            .build();
        useDataMember(emailMapping2).withBinding(email2).build();
        final TransferObjectType ap = newTransferObjectTypeBuilder()
            .withName("AP")
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .withAttributes(
                emailMapping,
                nameMapping,
                emailMapping2,
                nameMapping2
            )
            .build();

        ActorType actor = newActorTypeBuilder()
            .withName("actor")
            .withPrincipal(ap)
            .withAnonymous(true)
            .withClaims(
                newClaimBuilder()
                    .withClaimType(ClaimType.EMAIL)
                    .withAttribute(emailMapping)
                    .build(),
                newClaimBuilder()
                    .withClaimType(ClaimType.EMAIL)
                    .withAttribute(nameMapping)
                    .build(),
                newClaimBuilder()
                    .withClaimType(ClaimType.USERNAME)
                    .withAttribute(emailMapping2)
                    .build(),
                newClaimBuilder()
                    .withClaimType(ClaimType.USERNAME)
                    .withAttribute(nameMapping2)
                    .build()
            )
            .build();
        useTransferObjectType(ap).withActorType(actor).build();

        final Model model = newModelBuilder()
            .withName("model")
            .withElements(Arrays.asList(entity, ap, actor, str))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of(
                "OnlyOneEmailClaimIsDefined",
                "OnlyOneUsernameClaimIsDefined"
            ),
            null
        );
    }

    @ParameterizedTest(name = "testPrincipalHasNoRelationsAndOperations [{0}]")
    @EnumSource(ValidatorType.class)
    void testPrincipalHasNoRelationsAndOperations(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing critique: PrincipalHasNoRelationsAndOperations [{}]",
            type
        );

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
        useDataMember(email).withBinding(email).build();
        useEntityType(entity).withAttributes(email).build();
        DataMember emailMapping = newDataMemberBuilder()
            .withName("email")
            .withDataType(str)
            .withMemberType(MemberType.MAPPED)
            .withRequired(true)
            .build();
        useDataMember(emailMapping).withBinding(email).build();
        final TransferObjectType ap = newTransferObjectTypeBuilder()
            .withName("AP")
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .withAttributes(emailMapping)
            .build();

        ActorType actor = newActorTypeBuilder()
            .withName("actor")
            .withPrincipal(ap)
            .withAnonymous(true)
            .withClaims(
                newClaimBuilder()
                    .withClaimType(ClaimType.EMAIL)
                    .withAttribute(emailMapping)
                    .build()
            )
            .build();
        useTransferObjectType(ap).withActorType(actor).build();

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
            .withElements(
                Arrays.asList(entity, target, targetMapping, ap, actor, str)
            )
            .build();

        esmModel.addContent(model);
        runValidation(
            Collections.emptyList(),
            ImmutableList.of("PrincipalHasNoRelationsAndOperations")
        );
    }

    @ParameterizedTest(name = "testDerivedAccessIsSingleOrCollection_InvalidLower [{0}]")
    @EnumSource(ValidatorType.class)
    void testDerivedAccessIsSingleOrCollection_InvalidLower(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: DerivedAccessIsSingleOrCollection (invalid lower) [{}]",
            type
        );

        final EntityType entity = newEntityTypeBuilder()
            .withName("entity")
            .build();
        useEntityType(entity)
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();

        DataMember id = newDataMemberBuilder()
            .withName("id")
            .withDataType(numeric)
            .withMemberType(MemberType.STORED)
            .withRequired(true)
            .withIdentifier(true)
            .build();
        useDataMember(id).withBinding(id).build();
        useEntityType(entity).withAttributes(id).build();

        DataMember idAttribute = newDataMemberBuilder()
            .withName("id")
            .withDataType(numeric)
            .withIdentifier(true)
            .build();
        idAttribute.setBinding(idAttribute);
        EntityType mappedEntity = newEntityTypeBuilder()
            .withName("mappedE")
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
        useTransferObjectType(ap).withActorType(actor).build();

        // Create derived access with lower = 1 (violation - should be 0)
        Access access = newAccessBuilder()
            .withName("derivedAccess")
            .withLower(1)  // Violation: derived access must have lower = 0
            .withUpper(-1)
            .withTarget(entity)
            .withAccessType(AccessType.DERIVED)
            .withGetterExpression("self")
            .build();

        useActorType(actor).withAccesses(access).build();

        final Model model = newModelBuilder()
            .withName("model")
            .withElements(
                Arrays.asList(entity, ap, actor, numeric, mappedEntity)
            )
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of(
                "DerivedAccessIsSingleOrCollection",
                "ManagedActorsUsernameOrEmailClaimIsSpecified",
                "AtLeastOneClaimAttributeIsIdentifier"
            ),
            null
        );
    }

    @ParameterizedTest(name = "testDerivedAccessIsSingleOrCollection_InvalidUpper [{0}]")
    @EnumSource(ValidatorType.class)
    void testDerivedAccessIsSingleOrCollection_InvalidUpper(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: DerivedAccessIsSingleOrCollection (invalid upper) [{}]",
            type
        );

        final EntityType entity = newEntityTypeBuilder()
            .withName("entity")
            .build();
        useEntityType(entity)
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();

        DataMember id = newDataMemberBuilder()
            .withName("id")
            .withDataType(numeric)
            .withMemberType(MemberType.STORED)
            .withRequired(true)
            .withIdentifier(true)
            .build();
        useDataMember(id).withBinding(id).build();
        useEntityType(entity).withAttributes(id).build();

        DataMember idAttribute = newDataMemberBuilder()
            .withName("id")
            .withDataType(numeric)
            .withIdentifier(true)
            .build();
        idAttribute.setBinding(idAttribute);
        EntityType mappedEntity = newEntityTypeBuilder()
            .withName("mappedE")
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
        useTransferObjectType(ap).withActorType(actor).build();

        // Create derived access with upper = 5 (violation - should be 1 or -1)
        Access access = newAccessBuilder()
            .withName("derivedAccess")
            .withLower(0)
            .withUpper(5)  // Violation: derived access must have upper = 1 or -1
            .withTarget(entity)
            .withAccessType(AccessType.DERIVED)
            .withGetterExpression("self")
            .build();

        useActorType(actor).withAccesses(access).build();

        final Model model = newModelBuilder()
            .withName("model")
            .withElements(
                Arrays.asList(entity, ap, actor, numeric, mappedEntity)
            )
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of(
                "DerivedAccessIsSingleOrCollection",
                "ManagedActorsUsernameOrEmailClaimIsSpecified",
                "AtLeastOneClaimAttributeIsIdentifier"
            ),
            null
        );
    }

    @ParameterizedTest(name = "testAccessTargetMustBeMapped [{0}]")
    @EnumSource(ValidatorType.class)
    void testAccessTargetMustBeMapped(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: AccessTargetMustBeMapped [{}]", type);

        final EntityType entity = newEntityTypeBuilder()
            .withName("entity")
            .build();
        useEntityType(entity)
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();

        final TransferObjectType transferObjectType =
            newTransferObjectTypeBuilder().withName("transfer").build();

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
        useDataMember(email).withBinding(email).build();
        useEntityType(entity).withAttributes(email).build();

        DataMember emailMapping = newDataMemberBuilder()
            .withName("email")
            .withDataType(str)
            .withMemberType(MemberType.MAPPED)
            .withRequired(true)
            .build();
        useDataMember(emailMapping).withBinding(email).build();

        final TransferObjectType ap = newTransferObjectTypeBuilder()
            .withName("AP")
            .withAttributes(emailMapping)
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();

        ActorType actor = newActorTypeBuilder()
            .withName("actor")
            .withClaims(
                newClaimBuilder()
                    .withAttribute(emailMapping)
                    .withClaimType(ClaimType.EMAIL)
                    .build()
            )
            .withPrincipal(ap)
            .withAnonymous(true)
            .withManaged(false)
            .build();

        useTransferObjectType(ap).withActorType(actor).build();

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
            .withElements(
                Arrays.asList(entity, ap, actor, str, transferObjectType)
            )
            .build();

        esmModel.addContent(model);
        runValidation(ImmutableList.of("AccessTargetMustBeMapped"), null);
    }
}
