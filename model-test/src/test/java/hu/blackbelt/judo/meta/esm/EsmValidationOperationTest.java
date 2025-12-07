package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newParameterBuilder;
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
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Integration tests for ESM validation (operation rules).
 *
 * <p>This test class validates operation validation rules using both EVL and Java validators
 * via parameterized tests. Each test runs twice - once with EVL and once with Java validation.</p>
 *
 * @see AbstractEsmValidationTest
 * @see ValidatorType
 */
@Slf4j
public class EsmValidationOperationTest extends AbstractEsmValidationTest {

    /**
     * Helper method to decorate entity type with ID attribute.
     */
    private static void decorateWithIdAttribute(
        EntityType entityType,
        NumericType type
    ) {
        DataMember id = newDataMemberBuilder()
            .withName(entityType.getName() + "ID")
            .withDataType(type)
            .withIdentifier(true)
            .build();
        id.setBinding(id);
        useEntityType(entityType).withAttributes(id).build();
    }

    @ParameterizedTest(
        name = "testAbstractOperationBelongsToAbstractEntityType [{0}]"
    )
    @EnumSource(ValidatorType.class)
    void testAbstractOperationBelongsToAbstractEntityType(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: AbstractOperationBelongsToAbstractEntityType [{}]",
            type
        );

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(7)
            .withScale(0)
            .build();

        EntityType entityType = newEntityTypeBuilder()
            .withName("entityType")
            .build();
        entityType.setMapping(
            newMappingBuilder().withTarget(entityType).build()
        );
        decorateWithIdAttribute(entityType, numeric);

        Operation operation = newOperationBuilder()
            .withName("operation")
            .withOperationType(OperationType.ABSTRACT)
            .withCustomImplementation(false)
            .withBinding("")
            .build();
        entityType.getOperations().add(operation);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(entityType, numeric))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of("AbstractOperationBelongsToAbstractEntityType"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(name = "testAbstractOperationIsValid [{0}]")
    @EnumSource(ValidatorType.class)
    void testAbstractOperationIsValid(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: AbstractOperationIsValid [{}]", type);

        EntityType grandParent = newEntityTypeBuilder()
            .withName("grandParent")
            .withAbstract_(true)
            .build();
        grandParent.setMapping(
            newMappingBuilder().withTarget(grandParent).build()
        );

        Operation nonAbstract1 = newOperationBuilder()
            .withName("operation1")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .withBinding("")
            .build();
        grandParent.getOperations().add(nonAbstract1);

        EntityType parent1 = newEntityTypeBuilder()
            .withName("parent1")
            .withAbstract_(true)
            .build();
        parent1.setMapping(newMappingBuilder().withTarget(parent1).build());
        parent1
            .getGeneralizations()
            .add(newGeneralizationBuilder().withTarget(grandParent).build());

        EntityType parent2 = newEntityTypeBuilder()
            .withName("parent2")
            .withAbstract_(true)
            .build();
        parent2.setMapping(newMappingBuilder().withTarget(parent2).build());

        Operation nonAbstract2 = newOperationBuilder()
            .withName("operation2")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .withBinding("")
            .build();
        parent2.getOperations().add(nonAbstract2);

        EntityType child = newEntityTypeBuilder()
            .withName("child")
            .withAbstract_(true)
            .build();
        child.setMapping(newMappingBuilder().withTarget(child).build());
        child
            .getGeneralizations()
            .addAll(
                ImmutableList.of(
                    newGeneralizationBuilder().withTarget(parent1).build(),
                    newGeneralizationBuilder().withTarget(parent2).build()
                )
            );

        Operation abstract1 = newOperationBuilder()
            .withName("operation1")
            .withOperationType(OperationType.ABSTRACT)
            .withCustomImplementation(false)
            .withBody("//todo")
            .withBinding("")
            .build();
        child.getOperations().add(abstract1);

        Operation abstract2 = newOperationBuilder()
            .withName("operation2")
            .withOperationType(OperationType.ABSTRACT)
            .withCustomImplementation(false)
            .withBody("//todo")
            .withBinding("")
            .build();
        child.getOperations().add(abstract2);

        Operation abstract3 = newOperationBuilder()
            .withName("operation3")
            .withOperationType(OperationType.ABSTRACT)
            .withCustomImplementation(true)
            .withBinding("")
            .build();
        child.getOperations().add(abstract3);

        Operation abstract4 = newOperationBuilder()
            .withName("operation4")
            .withOperationType(OperationType.ABSTRACT)
            .withCustomImplementation(false)
            .withBinding("")
            .withBody("//todo")
            .build();
        child.getOperations().add(abstract4);

        Operation abstract5 = newOperationBuilder()
            .withName("operation5")
            .withOperationType(OperationType.ABSTRACT)
            .withCustomImplementation(false)
            .withBinding("op")
            .withBody("")
            .build();
        child.getOperations().add(abstract5);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(
                ImmutableList.of(grandParent, parent1, parent2, child)
            )
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of(
                "AbstractOperationIsValid",
                "AbstractOperationIsValid"
            ),
            ImmutableList.of(
                "AbstractOperationCannotHaveImplementation",
                "BindingIsNotDefinedIfAbstract",
                "AbstractTypeHasNonAbstractSubType",
                "AbstractTypeHasNonAbstractSubType",
                "AbstractTypeHasNonAbstractSubType",
                "AbstractTypeHasNonAbstractSubType",
                "AtLeastOneActorIsDefined"
            )
        );
    }

    @ParameterizedTest(name = "testOperationInEntityTypeIsValid [{0}]")
    @EnumSource(ValidatorType.class)
    void testOperationInEntityTypeIsValid(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: InstanceOperationHasImplementation [{}]",
            type
        );

        EntityType entity = newEntityTypeBuilder()
            .withName("entity")
            .withAbstract_(true)
            .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        Operation operation1 = newOperationBuilder()
            .withName("operation1")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBinding("")
            .withBody("")
            .build();
        entity.getOperations().add(operation1);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(entity))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of("InstanceOperationHasImplementation"),
            ImmutableList.of(
                "AbstractTypeHasNonAbstractSubType",
                "AtLeastOneActorIsDefined"
            )
        );
    }

    @ParameterizedTest(name = "testOperationInTransferObjectTypeIsValid [{0}]")
    @EnumSource(ValidatorType.class)
    void testOperationInTransferObjectTypeIsValid(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraints: UnmappedTransferObjectTypeHasStaticOperations, BindingOfMappedOperationIsValid [{}]",
            type
        );

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(7)
            .withScale(0)
            .build();

        TransferObjectType unmapped = newTransferObjectTypeBuilder()
            .withName("unmapped")
            .build();

        Operation operation1 = newOperationBuilder()
            .withName("operation1")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(true)
            .withBinding("")
            .withBody("")
            .build();
        unmapped.getOperations().add(operation1);

        Operation operation2 = newOperationBuilder()
            .withName("operation2")
            .withOperationType(OperationType.ABSTRACT)
            .withCustomImplementation(true)
            .withBinding("")
            .withBody("")
            .build();
        unmapped.getOperations().add(operation2);

        EntityType entity = newEntityTypeBuilder().withName("entity").build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());
        decorateWithIdAttribute(entity, numeric);

        TransferObjectType mapped = newTransferObjectTypeBuilder()
            .withName("mapped")
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();

        Operation operation3 = newOperationBuilder()
            .withName("operation3")
            .withOperationType(OperationType.MAPPED)
            .withCustomImplementation(true)
            .withBinding("")
            .build();
        mapped.getOperations().add(operation3);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(unmapped, mapped, entity, numeric))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of(
                "UnmappedTransferObjectTypeHasStaticOperations",
                "UnmappedTransferObjectTypeHasStaticOperations",
                "BindingOfMappedOperationIsValid",
                "AbstractOperationBelongsToEntityType"
            ),
            ImmutableList.of(
                "MappedOperationShouldNotHaveImplementation",
                "AtLeastOneActorIsDefined"
            )
        );
    }

    @ParameterizedTest(name = "testBindingIsValid [{0}]")
    @EnumSource(ValidatorType.class)
    void testBindingIsValid(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: BindingOfMappedOperationIsValid [{}]",
            type
        );

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(7)
            .withScale(0)
            .build();

        EntityType entityType = newEntityTypeBuilder()
            .withName("entityType")
            .build();
        entityType.setMapping(
            newMappingBuilder().withTarget(entityType).build()
        );
        decorateWithIdAttribute(entityType, numeric);

        Operation entityOperation = newOperationBuilder()
            .withName("entityOperation")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .withBinding("")
            .build();
        entityType.getOperations().add(entityOperation);

        TransferObjectType transferObjectType = newTransferObjectTypeBuilder()
            .withName("transferObjectType")
            .withMapping(newMappingBuilder().withTarget(entityType).build())
            .build();

        Operation mappedOperation = newOperationBuilder()
            .withName("mappedOperation")
            .withOperationType(OperationType.MAPPED)
            .withCustomImplementation(false)
            .withBinding("entityOperation")
            .build();
        transferObjectType.getOperations().add(mappedOperation);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(
                ImmutableList.of(entityType, numeric, transferObjectType)
            )
            .build();

        esmModel.addContent(m);
        runValidation(null, null); // Should pass validation
    }

    @ParameterizedTest(name = "testOverridingWithValidParameters [{0}]")
    @EnumSource(ValidatorType.class)
    void testOverridingWithValidParameters(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: OverridingOperationWithValidParameters [{}]",
            type
        );

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(7)
            .withScale(0)
            .build();

        EntityType paramType1 = newEntityTypeBuilder()
            .withName("paramType1")
            .build();
        paramType1.setMapping(
            newMappingBuilder().withTarget(paramType1).build()
        );
        decorateWithIdAttribute(paramType1, numeric);

        EntityType paramType2 = newEntityTypeBuilder()
            .withName("paramType2")
            .build();
        paramType2.setMapping(
            newMappingBuilder().withTarget(paramType2).build()
        );
        decorateWithIdAttribute(paramType2, numeric);

        EntityType parent = newEntityTypeBuilder()
            .withName("parent")
            .withAbstract_(true)
            .build();
        parent.setMapping(newMappingBuilder().withTarget(parent).build());

        Operation parentOperation = newOperationBuilder()
            .withName("operation")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .withBinding("")
            .withInput(
                newParameterBuilder()
                    .withName("param1")
                    .withTarget(paramType1)
                    .build()
            )
            .build();
        parent.getOperations().add(parentOperation);

        EntityType child = newEntityTypeBuilder().withName("child").build();
        child.setMapping(newMappingBuilder().withTarget(child).build());
        child
            .getGeneralizations()
            .add(newGeneralizationBuilder().withTarget(parent).build());
        decorateWithIdAttribute(child, numeric);

        Operation childOperation = newOperationBuilder()
            .withName("operation")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .withBinding("")
            .withInput(
                newParameterBuilder()
                    .withName("param2")
                    .withTarget(paramType2)
                    .build()
            )
            .build();
        child.getOperations().add(childOperation);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(
                ImmutableList.of(parent, child, paramType1, paramType2, numeric)
            )
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of("OverridingOperationWithValidParameters"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(
        name = "testInheritedNamesAndOperationNameAreUnique [{0}]"
    )
    @EnumSource(ValidatorType.class)
    void testInheritedNamesAndOperationNameAreUnique(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: InheritedNamesAndOwnNonStaticOperationNameAreUnique [{}]",
            type
        );

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(7)
            .withScale(0)
            .build();

        // Parent has an ATTRIBUTE named "sharedName" that gets inherited
        EntityType parent = newEntityTypeBuilder()
            .withName("parent")
            .withAbstract_(true)
            .build();
        parent.setMapping(newMappingBuilder().withTarget(parent).build());

        DataMember parentAttr = newDataMemberBuilder()
            .withName("sharedName")
            .withDataType(numeric)
            .withIdentifier(true)
            .build();
        parentAttr.setBinding(parentAttr);
        parent.getAttributes().add(parentAttr);

        // Child has an OPERATION with same name as parent's attribute
        EntityType child = newEntityTypeBuilder().withName("child").build();
        child.setMapping(newMappingBuilder().withTarget(child).build());
        child
            .getGeneralizations()
            .add(newGeneralizationBuilder().withTarget(parent).build());

        Operation childOperation = newOperationBuilder()
            .withName("sharedName")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .withBinding("")
            .build();
        child.getOperations().add(childOperation);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(parent, child, numeric))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of(
                "InheritedNamesAndOwnNonStaticOperationNameAreUnique"
            ),
            null // Don't check warnings
        );
    }

    @ParameterizedTest(name = "testInitializerOperationIsValid [{0}]")
    @EnumSource(ValidatorType.class)
    void testInitializerOperationIsValid(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: InitializerOperationIsValid [{}]", type);

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(7)
            .withScale(0)
            .build();

        EntityType entityType = newEntityTypeBuilder()
            .withName("entityType")
            .build();
        entityType.setMapping(
            newMappingBuilder().withTarget(entityType).build()
        );
        decorateWithIdAttribute(entityType, numeric);

        TransferObjectType paramType = newTransferObjectTypeBuilder()
            .withName("paramType")
            .withMapping(newMappingBuilder().withTarget(entityType).build())
            .build();

        TransferObjectType transferObjectType = newTransferObjectTypeBuilder()
            .withName("transferObjectType")
            .build();

        Operation operation = newOperationBuilder()
            .withName("initOp")
            .withOperationType(OperationType.STATIC)
            .withInitializer(true)
            .withCustomImplementation(false)
            .withBody("//todo")
            .withBinding("")
            .withInput(
                newParameterBuilder()
                    .withName("param")
                    .withTarget(paramType)
                    .build()
            )
            .build();
        transferObjectType.getOperations().add(operation);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(
                ImmutableList.of(
                    transferObjectType,
                    paramType,
                    entityType,
                    numeric
                )
            )
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of("InitializerOperationIsValid"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(name = "testOperationNameIsValid [{0}]")
    @EnumSource(ValidatorType.class)
    void testOperationNameIsValid(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraints: OperationNameIsNotGetter, OperationNameIsNotSetter [{}]",
            type
        );

        StringType str = newStringTypeBuilder()
            .withName("str")
            .withMaxLength(256)
            .build();

        EntityType entityType = newEntityTypeBuilder()
            .withName("entityType")
            .build();
        entityType.setMapping(
            newMappingBuilder().withTarget(entityType).build()
        );

        // Add an attribute named "Name" so getName/setName match getter/setter pattern
        DataMember nameAttr = newDataMemberBuilder()
            .withName("Name")
            .withDataType(str)
            .withIdentifier(true)
            .build();
        nameAttr.setBinding(nameAttr);
        entityType.getAttributes().add(nameAttr);

        Operation getter = newOperationBuilder()
            .withName("getName")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .withBinding("")
            .build();
        entityType.getOperations().add(getter);

        Operation setter = newOperationBuilder()
            .withName("setName")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .withBinding("")
            .build();
        entityType.getOperations().add(setter);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(entityType, str))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of(
                "OperationNameIsNotGetter",
                "OperationNameIsNotSetter"
            ),
            null // Don't check warnings
        );
    }

    @ParameterizedTest(
        name = "testStaticOperationIsNotOverridenByNonStaticOperation [{0}]"
    )
    @EnumSource(ValidatorType.class)
    void testStaticOperationIsNotOverridenByNonStaticOperation(
        ValidatorType type
    ) throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: StaticOperationIsNotOverridenByNonStaticOperation [{}]",
            type
        );

        TransferObjectType parent = newTransferObjectTypeBuilder()
            .withName("parent")
            .build();

        Operation staticOperation = newOperationBuilder()
            .withName("operation")
            .withOperationType(OperationType.STATIC)
            .withCustomImplementation(false)
            .withBody("//todo")
            .withBinding("")
            .build();
        parent.getOperations().add(staticOperation);

        TransferObjectType child = newTransferObjectTypeBuilder()
            .withName("child")
            .build();
        child
            .getGeneralizations()
            .add(newGeneralizationBuilder().withTarget(parent).build());

        Operation instanceOperation = newOperationBuilder()
            .withName("operation")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .withBinding("")
            .build();
        child.getOperations().add(instanceOperation);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(parent, child))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of(
                "StaticOperationIsNotOverridenByNonStaticOperation",
                "UnmappedTransferObjectTypeHasStaticOperations"
            ),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(name = "testQueryParameterTypeShouldBeFlat [{0}]")
    @EnumSource(ValidatorType.class)
    void testQueryParameterTypeShouldBeFlat(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing critique: QueryParameterTypeShouldBeFlat [{}]", type);

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(7)
            .withScale(0)
            .build();

        EntityType entityType = newEntityTypeBuilder()
            .withName("entityType")
            .build();
        entityType.setMapping(
            newMappingBuilder().withTarget(entityType).build()
        );
        decorateWithIdAttribute(entityType, numeric);

        // Create parameter type with a relation (non-flat)
        TransferObjectType queryParam = newTransferObjectTypeBuilder()
            .withName("queryParam")
            .build();

        // Add a relation to make the parameter non-flat
        OneWayRelationMember relation = newOneWayRelationMemberBuilder()
            .withName("paramRelation")
            .withTarget(queryParam)
            .withLower(0)
            .withUpper(-1)
            .withMemberType(MemberType.TRANSIENT)
            .withRelationKind(RelationKind.AGGREGATION)
            .build();
        queryParam.getRelations().add(relation);

        // Create a DataMember with input - this triggers the guard
        DataMember queryAttribute = newDataMemberBuilder()
            .withName("queryAttribute")
            .withDataType(numeric)
            .withMemberType(MemberType.DERIVED)
            .withGetterExpression("1")
            .withInput(queryParam)
            .build();

        TransferObjectType system = newTransferObjectTypeBuilder()
            .withName("system")
            .withAttributes(queryAttribute)
            .build();

        Model m = newModelBuilder()
            .withName("M")
            .withElements(
                ImmutableList.of(entityType, numeric, queryParam, system)
            )
            .build();

        esmModel.addContent(m);
        runValidation(
            null, // Don't check errors
            ImmutableList.of(
                "QueryParameterTypeShouldBeFlat",
                "AtLeastOneActorIsDefined"
            )
        );
    }
}
