package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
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
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.StaticNavigation;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Integration tests for ESM validation (structure rules).
 *
 * <p>This test class validates structure validation rules using both EVL and Java validators
 * via parameterized tests. Each test runs twice - once with EVL and once with Java validation.</p>
 *
 * @see AbstractEsmValidationTest
 * @see ValidatorType
 */
@Slf4j
public class EsmValidationStructureTest extends AbstractEsmValidationTest {

    /**
     * Helper method to decorate an entity type with an ID attribute.
     */
    private static void decorateWithIdAttribute(
        EntityType entityType,
        NumericType numericType
    ) {
        DataMember id = newDataMemberBuilder()
            .withName("id")
            .withDataType(numericType)
            .withIdentifier(true)
            .build();
        id.setBinding(id);
        useEntityType(entityType).withAttributes(id).build();
    }

    @ParameterizedTest(name = "testEntityTypeNamesAreUnique [{0}]")
    @EnumSource(ValidatorType.class)
    void testEntityTypeNamesAreUnique(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing critique: EntityTypeNamesAreUnique [{}]", type);

        EntityType entity1 = newEntityTypeBuilder().withName("entity").build();
        entity1.setMapping(newMappingBuilder().withTarget(entity1).build());
        EntityType entity2 = newEntityTypeBuilder().withName("Entity").build();
        entity2.setMapping(newMappingBuilder().withTarget(entity2).build());

        Package p1 = newPackageBuilder()
            .withName("pkg1")
            .withElements(entity1)
            .build();
        Package p2 = newPackageBuilder()
            .withName("pkg2")
            .withElements(entity2)
            .build();

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();
        decorateWithIdAttribute(entity1, numeric);
        decorateWithIdAttribute(entity2, numeric);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(p1, p2, numeric))
            .build();

        esmModel.addContent(m);
        runValidation(
            null,
            ImmutableList.of(
                "EntityTypeNamesAreUnique",
                "EntityTypeNamesAreUnique",
                "AtLeastOneActorIsDefined"
            )
        );
    }

    @ParameterizedTest(name = "testEntityTypeHasMapping [{0}]")
    @EnumSource(ValidatorType.class)
    void testEntityTypeHasMapping(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: EntityTypeHasMapping [{}]", type);

        EntityType entityType = newEntityTypeBuilder()
            .withName("entityType")
            .build();

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();
        decorateWithIdAttribute(entityType, numeric);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(entityType, numeric))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of("EntityTypeHasMapping"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(
        name = "testEntityTypeMustBeAbstractIfAnOperationIsAbstract [{0}]"
    )
    @EnumSource(ValidatorType.class)
    void testEntityTypeMustBeAbstractIfAnOperationIsAbstract(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: EntityTypeMustBeAbstractIfAnOperationIsAbstract [{}]",
            type
        );

        EntityType entityType1 = newEntityTypeBuilder()
            .withName("entityType1")
            .withAbstract_(true)
            .build();
        entityType1.setMapping(
            newMappingBuilder().withTarget(entityType1).build()
        );
        EntityType entityType2 = newEntityTypeBuilder()
            .withName("entityType2")
            .build();
        entityType2.setMapping(
            newMappingBuilder().withTarget(entityType2).build()
        );
        EntityType entityType3 = newEntityTypeBuilder()
            .withName("entityType3")
            .build();
        entityType3.setMapping(
            newMappingBuilder().withTarget(entityType3).build()
        );

        entityType3
            .getGeneralizations()
            .add(newGeneralizationBuilder().withTarget(entityType2).build());
        entityType2
            .getGeneralizations()
            .add(newGeneralizationBuilder().withTarget(entityType1).build());

        Operation abstractOp = newOperationBuilder()
            .withName("operation")
            .withOperationType(OperationType.ABSTRACT)
            .withCustomImplementation(false)
            .withBinding("")
            .withBody("")
            .build();
        entityType1.getOperations().add(abstractOp);

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();
        decorateWithIdAttribute(entityType1, numeric);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(
                ImmutableList.of(entityType1, entityType2, entityType3, numeric)
            )
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of(
                "EntityTypeMustBeAbstractIfAnOperationIsAbstract",
                "EntityTypeMustBeAbstractIfAnOperationIsAbstract"
            ),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(name = "testValidEntityTypePassesValidation [{0}]")
    @EnumSource(ValidatorType.class)
    void testValidEntityTypePassesValidation(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing valid EntityType model [{}]", type);

        EntityType entityType = newEntityTypeBuilder()
            .withName("ValidEntity")
            .build();
        entityType.setMapping(
            newMappingBuilder().withTarget(entityType).build()
        );

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();
        decorateWithIdAttribute(entityType, numeric);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(entityType, numeric))
            .build();

        esmModel.addContent(m);
        // Should pass with no errors (only the AtLeastOneActorIsDefined warning from ModelValidations)
        runValidation(null, ImmutableList.of("AtLeastOneActorIsDefined"));
    }

    // ==================== DataFeature Validations ====================

    @ParameterizedTest(name = "testInheritedNamesAndOwnAttributeNamesAreUnique [{0}]")
    @EnumSource(ValidatorType.class)
    void testInheritedNamesAndOwnAttributeNamesAreUnique(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: InheritedNamesAndOwnAttributeNamesAreUnique [{}]",
            type
        );

        // Create parent entity with an attribute
        EntityType parent = newEntityTypeBuilder()
            .withName("Parent")
            .build();
        parent.setMapping(newMappingBuilder().withTarget(parent).build());

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();

        DataMember parentAttr = newDataMemberBuilder()
            .withName("sharedName")
            .withDataType(numeric)
            .build();
        parentAttr.setBinding(parentAttr);
        useEntityType(parent).withAttributes(parentAttr).build();
        decorateWithIdAttribute(parent, numeric);

        // Create child entity that inherits from parent and has attribute with same name
        EntityType child = newEntityTypeBuilder()
            .withName("Child")
            .build();
        child.setMapping(newMappingBuilder().withTarget(child).build());
        child.getGeneralizations().add(
            newGeneralizationBuilder().withTarget(parent).build()
        );

        // Add attribute with same name (case-insensitive) as inherited attribute
        DataMember childAttr = newDataMemberBuilder()
            .withName("SharedName")
            .withDataType(numeric)
            .build();
        childAttr.setBinding(childAttr);
        useEntityType(child).withAttributes(childAttr).build();

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(parent, child, numeric))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of("InheritedNamesAndOwnAttributeNamesAreUnique"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    // ==================== QueryFeature Validations ====================

    @ParameterizedTest(name = "testQueryMustHaveInputParameter [{0}]")
    @EnumSource(ValidatorType.class)
    void testQueryMustHaveInputParameter(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: QueryMustHaveInputParameter [{}]", type);

        // Create entity type
        EntityType entity = newEntityTypeBuilder()
            .withName("entity")
            .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();
        decorateWithIdAttribute(entity, numeric);

        // Create transfer object type with a query relation that has no input
        TransferObjectType tot = newTransferObjectTypeBuilder()
            .withName("QueryTOT")
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();

        // Create a query relation without input parameter
        OneWayRelationMember queryRelation = newOneWayRelationMemberBuilder()
            .withName("queryWithoutInput")
            .withTarget(tot)
            .withMemberType(MemberType.DERIVED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withIsQuery(true)
            .withGetterExpression("self")
            .withLower(0)
            .withUpper(-1)
            .build();
        useTransferObjectType(tot).withRelations(queryRelation).build();

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(entity, tot, numeric))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of("QueryMustHaveInputParameter"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    // ==================== StaticNavigation Validations ====================

    @ParameterizedTest(name = "testStaticNavigationGetterCannotBeEmpty [{0}]")
    @EnumSource(ValidatorType.class)
    void testStaticNavigationGetterCannotBeEmpty(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: StaticNavigationGetterCannotBeEmpty [{}]",
            type
        );

        // Create entity and mapped transfer object type
        EntityType entity = newEntityTypeBuilder()
            .withName("entity")
            .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();
        decorateWithIdAttribute(entity, numeric);

        TransferObjectType tot = newTransferObjectTypeBuilder()
            .withName("MappedTOT")
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();

        // Create static navigation with empty getter expression
        StaticNavigation staticNav = newStaticNavigationBuilder()
            .withName("emptyGetterNav")
            .withTarget(tot)
            .withGetterExpression("")
            .withLower(0)
            .withUpper(-1)
            .build();

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(entity, tot, staticNav, numeric))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of("StaticNavigationGetterCannotBeEmpty"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(name = "testStaticNavigationTargetIsMappedTransferObjectType [{0}]")
    @EnumSource(ValidatorType.class)
    void testStaticNavigationTargetIsMappedTransferObjectType(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: StaticNavigationTargetIsMappedTransferObejctType [{}]",
            type
        );

        // Create entity for ID attribute
        EntityType entity = newEntityTypeBuilder()
            .withName("entity")
            .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();
        decorateWithIdAttribute(entity, numeric);

        // Create unmapped transfer object type (no mapping)
        TransferObjectType unmappedTot = newTransferObjectTypeBuilder()
            .withName("UnmappedTOT")
            .build();

        // Create static navigation targeting unmapped TOT
        StaticNavigation staticNav = newStaticNavigationBuilder()
            .withName("navToUnmapped")
            .withTarget(unmappedTot)
            .withGetterExpression("self")
            .withLower(0)
            .withUpper(-1)
            .build();

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(entity, unmappedTot, staticNav, numeric))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of("StaticNavigationTargetIsMappedTransferObejctType"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    // ==================== ReferenceTypedElement Validations ====================

    @ParameterizedTest(name = "testNoTransientRelationInCreatableAndUpdateableType [{0}]")
    @EnumSource(ValidatorType.class)
    void testNoTransientRelationInCreatableAndUpdateableType(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing critique: NoTransientRelationInCreatableAndUpdateableType [{}]",
            type
        );

        // Create entity with a stored relation for binding
        EntityType entity = newEntityTypeBuilder()
            .withName("entity")
            .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();
        decorateWithIdAttribute(entity, numeric);

        // Create entity relation for binding
        OneWayRelationMember entityRelation = newOneWayRelationMemberBuilder()
            .withName("entityRelation")
            .withTarget(entity)
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .build();
        entityRelation.setBinding(entityRelation);
        useEntityType(entity).withRelations(entityRelation).build();

        // Create TOT with transient relation
        TransferObjectType targetTot = newTransferObjectTypeBuilder()
            .withName("TargetTOT")
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();

        // Add mapped relation to entity relation
        OneWayRelationMember mappedRelation = newOneWayRelationMemberBuilder()
            .withName("mappedRelation")
            .withTarget(targetTot)
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .build();
        mappedRelation.setBinding(entityRelation);
        useTransferObjectType(targetTot).withRelations(mappedRelation).build();

        // Add transient relation to targetTot
        OneWayRelationMember transientRelation = newOneWayRelationMemberBuilder()
            .withName("transientRelation")
            .withTarget(targetTot)
            .withMemberType(MemberType.TRANSIENT)
            .withRelationKind(RelationKind.AGGREGATION)
            .withLower(0)
            .withUpper(-1)
            .build();
        useTransferObjectType(targetTot).withRelations(transientRelation).build();

        // Create TOT with creatable relation pointing to targetTot
        TransferObjectType containerTot = newTransferObjectTypeBuilder()
            .withName("ContainerTOT")
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();

        OneWayRelationMember creatableRelation = newOneWayRelationMemberBuilder()
            .withName("creatableRef")
            .withTarget(targetTot)
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withCreateable(true)
            .withLower(0)
            .withUpper(1)
            .build();
        creatableRelation.setBinding(entityRelation);
        useTransferObjectType(containerTot).withRelations(creatableRelation).build();

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(entity, targetTot, containerTot, numeric))
            .build();

        esmModel.addContent(m);
        runValidation(
            null,
            ImmutableList.of(
                "NoTransientRelationInCreatableAndUpdateableType",
                "AtLeastOneActorIsDefined"
            )
        );
    }

    @ParameterizedTest(name = "testEntityTypeDerivedRelationCannotBeAggregation [{0}]")
    @EnumSource(ValidatorType.class)
    void testEntityTypeDerivedRelationCannotBeAggregation(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: EntityTypeDerivedRelationCannotBeAggregation [{}]",
            type
        );

        // Create entity type
        EntityType entity = newEntityTypeBuilder()
            .withName("entity")
            .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();
        decorateWithIdAttribute(entity, numeric);

        // Create target entity for the relation
        EntityType targetEntity = newEntityTypeBuilder()
            .withName("targetEntity")
            .build();
        targetEntity.setMapping(newMappingBuilder().withTarget(targetEntity).build());
        decorateWithIdAttribute(targetEntity, numeric);

        // Create derived relation in EntityType with AGGREGATION (violation)
        OneWayRelationMember derivedRelation = newOneWayRelationMemberBuilder()
            .withName("derivedAggregation")
            .withTarget(targetEntity)
            .withMemberType(MemberType.DERIVED)
            .withRelationKind(RelationKind.AGGREGATION)  // Violation: cannot use AGGREGATION
            .withGetterExpression("self")
            .withLower(0)
            .withUpper(-1)
            .build();
        derivedRelation.setBinding(derivedRelation);
        useEntityType(entity).withRelations(derivedRelation).build();

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(entity, targetEntity, numeric))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of("EntityTypeDerivedRelationCannotBeAggregation"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(name = "testEntityTypeStoredRelationCannotBeAggregation [{0}]")
    @EnumSource(ValidatorType.class)
    void testEntityTypeStoredRelationCannotBeAggregation(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: EntityTypeStoredRelationCannotBeAggregation [{}]",
            type
        );

        // Create entity type
        EntityType entity = newEntityTypeBuilder()
            .withName("entity")
            .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();
        decorateWithIdAttribute(entity, numeric);

        // Create target entity for the relation
        EntityType targetEntity = newEntityTypeBuilder()
            .withName("targetEntity")
            .build();
        targetEntity.setMapping(newMappingBuilder().withTarget(targetEntity).build());
        decorateWithIdAttribute(targetEntity, numeric);

        // Create stored relation in EntityType with AGGREGATION (violation)
        OneWayRelationMember storedRelation = newOneWayRelationMemberBuilder()
            .withName("storedAggregation")
            .withTarget(targetEntity)
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.AGGREGATION)  // Violation: cannot use AGGREGATION
            .withLower(0)
            .withUpper(-1)
            .build();
        storedRelation.setBinding(storedRelation);
        useEntityType(entity).withRelations(storedRelation).build();

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(entity, targetEntity, numeric))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of("EntityTypeStoredRelationCannotBeAggregation"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(name = "testNoTransientAttributeInCreatableAndUpdateableType [{0}]")
    @EnumSource(ValidatorType.class)
    void testNoTransientAttributeInCreatableAndUpdateableType(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing critique: NoTransientAttributeInCreatableAndUpdateableType [{}]",
            type
        );

        // Create entity with a stored relation for binding
        EntityType entity = newEntityTypeBuilder()
            .withName("entity")
            .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();
        decorateWithIdAttribute(entity, numeric);

        StringType stringType = newStringTypeBuilder()
            .withName("string")
            .withMaxLength(256)
            .build();

        // Create entity relation for binding
        OneWayRelationMember entityRelation = newOneWayRelationMemberBuilder()
            .withName("entityRelation")
            .withTarget(entity)
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .build();
        entityRelation.setBinding(entityRelation);
        useEntityType(entity).withRelations(entityRelation).build();

        // Create TOT with transient attribute
        TransferObjectType targetTot = newTransferObjectTypeBuilder()
            .withName("TargetTOT")
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();

        // Add transient attribute to targetTot
        DataMember transientAttr = newDataMemberBuilder()
            .withName("transientAttr")
            .withDataType(stringType)
            .withMemberType(MemberType.TRANSIENT)
            .build();
        useTransferObjectType(targetTot).withAttributes(transientAttr).build();

        // Create TOT with updateable relation pointing to targetTot
        TransferObjectType containerTot = newTransferObjectTypeBuilder()
            .withName("ContainerTOT")
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();

        OneWayRelationMember updateableRelation = newOneWayRelationMemberBuilder()
            .withName("updateableRef")
            .withTarget(targetTot)
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withUpdateable(true)
            .withLower(0)
            .withUpper(1)
            .build();
        updateableRelation.setBinding(entityRelation);
        useTransferObjectType(containerTot).withRelations(updateableRelation).build();

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(entity, targetTot, containerTot, numeric, stringType))
            .build();

        esmModel.addContent(m);
        runValidation(
            null,
            ImmutableList.of(
                "NoTransientAttributeInCreatableAndUpdateableType",
                "AtLeastOneActorIsDefined"
            )
        );
    }
}
