package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newParameterBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.*;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;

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
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.*;
import java.util.Arrays;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Integration tests for ESM validation (UI rules).
 *
 * <p>This test class validates UI validation rules using both EVL and Java validators
 * via parameterized tests. Each test runs twice - once with EVL and once with Java validation.</p>
 *
 * @see AbstractEsmValidationTest
 * @see ValidatorType
 */
@Slf4j
public class EsmValidationUITest extends AbstractEsmValidationTest {

    @ParameterizedTest(name = "testForms [{0}]")
    @EnumSource(ValidatorType.class)
    void testForms(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: DataFeatureInTableIsValid [{}]", type);

        StringType str = newStringTypeBuilder()
            .withName("str")
            .withMaxLength(256)
            .build();

        EntityType other = newEntityTypeBuilder().withName("other").build();
        other.setMapping(newMappingBuilder().withTarget(other).build());

        DataMember attribute0 = newDataMemberBuilder()
            .withName("attribute0")
            .withDataType(str)
            .withIdentifier(true)
            .build();
        attribute0.setBinding(attribute0);
        other.getAttributes().add(attribute0);

        EntityType parent = newEntityTypeBuilder().withName("parent").build();
        parent.setMapping(newMappingBuilder().withTarget(parent).build());

        EntityType entityType = newEntityTypeBuilder()
            .withName("entityType")
            .withGeneralizations(newGeneralizationBuilder().withTarget(parent))
            .build();
        entityType.setMapping(
            newMappingBuilder().withTarget(entityType).build()
        );

        DataMember attribute1 = newDataMemberBuilder()
            .withName("attribute1")
            .withDataType(str)
            .withIdentifier(true)
            .build();
        attribute1.setBinding(attribute1);
        parent.getAttributes().add(attribute1);

        OneWayRelationMember relation1 = newOneWayRelationMemberBuilder()
            .withName("relation1")
            .withTarget(other)
            .build();
        relation1.setBinding(relation1);
        parent.getRelations().add(relation1);

        DataMember attribute2 = newDataMemberBuilder()
            .withName("attribute2")
            .withDataType(str)
            .build();
        attribute2.setBinding(attribute2);
        entityType.getAttributes().add(attribute2);

        OneWayRelationMember relation2 = newOneWayRelationMemberBuilder()
            .withName("relation2")
            .withTarget(other)
            .build();
        relation2.setBinding(relation2);
        entityType.getRelations().add(relation2);

        DataMember attribute3 = newDataMemberBuilder()
            .withName("attribute3")
            .withDataType(str)
            .build();
        attribute3.setBinding(attribute3);
        other.getAttributes().add(attribute3);

        OneWayRelationMember relation3 = newOneWayRelationMemberBuilder()
            .withName("relation3")
            .withTarget(parent)
            .build();
        relation3.setBinding(relation3);
        other.getRelations().add(relation3);

        Operation operation1 = newOperationBuilder()
            .withName("operation1")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBinding("")
            .withBody("// to do")
            .build();

        Operation operation2 = newOperationBuilder()
            .withName("operation2")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBinding("")
            .withBody("// to do")
            .build();

        entityType
            .getOperations()
            .addAll(ImmutableList.of(operation1, operation2));

        Operation operation3 = newOperationBuilder()
            .withName("operation3")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBinding("")
            .withBody("// to do")
            .build();

        Operation operation4 = newOperationBuilder()
            .withName("operation4")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBinding("")
            .withBody("// to do")
            .build();

        other.getOperations().addAll(ImmutableList.of(operation3, operation4));

        TransferObjectTable table = newTransferObjectTableBuilder()
            .withName("table")
            .build();
        TransferObjectView view = newTransferObjectViewBuilder()
            .withName("view")
            .build();
        TransferObjectForm form = newTransferObjectFormBuilder()
            .withName("form")
            .build();

        entityType.setForm(form);
        entityType.setTable(table);
        entityType.setView(view);

        Group group1 = newGroupBuilder()
            .withName("group1")
            .withFrame(false)
            .build();
        Group group2 = newGroupBuilder()
            .withName("group2")
            .withFrame(false)
            .build();

        view.getComponents().add(group1);
        group1.getComponents().add(group2);

        OperationForm opForm = newOperationFormBuilder()
            .withName("opForm")
            .withOperation("operation3")
            .withLabel("button")
            .build();
        form.getComponents().add(opForm);

        DataField dataField = newDataFieldBuilder()
            .withName("dataField")
            .withDataFeature(attribute3)
            .withLabel("attribute")
            .build();
        group1.getComponents().add(dataField);

        TabularReferenceField refField = newTabularReferenceFieldBuilder()
            .withName("refField")
            .withLabel("refField")
            .withRelationFeature(relation3)
            .build();
        group2.getComponents().add(refField);

        DataColumn col = newDataColumnBuilder()
            .withName("dataCol")
            .withDataFeature(attribute3)
            .withLabel("attribute")
            .build();
        table.getColumns().add(col);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(entityType, parent, str, other))
            .build();

        esmModel.addContent(m);

        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(
                EsmUtils.getNamespaceElementFQName(r.getTarget())
            );
        });

        runValidation(
            ImmutableList.of(
                "OperationIsValid",
                "DataFeatureInTableIsValid",
                "DataFeatureIsValid",
                "RelationFeatureIsValid"
            ),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(name = "testWidgets [{0}]")
    @EnumSource(ValidatorType.class)
    void testWidgets(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: WidgetNameIsUniqueInContainer [{}]",
            type
        );

        StringType str = newStringTypeBuilder()
            .withName("string")
            .withMaxLength(8)
            .build();

        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ENTITY_TYPE_NAME_2 = "E2";

        final EntityType e1 = newEntityTypeBuilder()
            .withName(ENTITY_TYPE_NAME_1)
            .withCreateable(false)
            .withUpdateable(false)
            .withDeleteable(false)
            .build();
        e1.setMapping(newMappingBuilder().withTarget(e1).build());
        final EntityType e2 = newEntityTypeBuilder()
            .withName(ENTITY_TYPE_NAME_2)
            .withCreateable(false)
            .withUpdateable(false)
            .withDeleteable(false)
            .build();
        e2.setMapping(newMappingBuilder().withTarget(e2).build());

        Operation op1 = newOperationBuilder()
            .withName("operation1")
            .withBinding("")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .build();
        e1.getOperations().add(op1);

        OneWayRelationMember relation1 = newOneWayRelationMemberBuilder()
            .withName("relation1")
            .withLower(0)
            .withUpper(-1)
            .withTarget(e2)
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withCreateable(true)
            .build();
        relation1.setBinding(relation1);
        e1.getRelations().add(relation1);

        DataMember attribute1 = newDataMemberBuilder()
            .withName("attribute1")
            .withMemberType(MemberType.STORED)
            .withDataType(str)
            .withIdentifier(true)
            .build();
        attribute1.setBinding(attribute1);
        e1.getAttributes().add(attribute1);

        DataMember attribute = newDataMemberBuilder()
            .withName("attribute")
            .withMemberType(MemberType.STORED)
            .withDataType(str)
            .withIdentifier(true)
            .build();
        attribute.setBinding(attribute);
        e2.getAttributes().add(attribute);

        TabularReferenceField tabular1 = newTabularReferenceFieldBuilder()
            .withName(relation1.getName())
            .withLabel(relation1.getName().toUpperCase())
            .withRelationFeature(relation1)
            .withCol(12)
            .withColumns(
                newDataColumnBuilder()
                    .withName(attribute.getName())
                    .withVisible(true)
                    .withDataFeature(attribute)
                    .build()
            )
            .build();

        TabularReferenceField tabular2 = newTabularReferenceFieldBuilder()
            .withName(relation1.getName())
            .withLabel(relation1.getName().toUpperCase())
            .withRelationFeature(relation1)
            .withCol(12)
            .withColumns(
                newDataColumnBuilder()
                    .withName(attribute.getName())
                    .withVisible(true)
                    .withDataFeature(attribute)
                    .build()
            )
            .build();

        DataField dataField1 = newDataFieldBuilder()
            .withName(attribute1.getName() + "Field")
            .withDataFeature(attribute1)
            .build();
        DataField dataField2 = newDataFieldBuilder()
            .withName(attribute1.getName() + "Field")
            .withDataFeature(attribute1)
            .build();

        OperationForm opForm1 = newOperationFormBuilder()
            .withName(op1.getName())
            .withOperation(op1.getName())
            .build();
        OperationForm opForm2 = newOperationFormBuilder()
            .withName(op1.getName())
            .withOperation(op1.getName())
            .build();

        TransferObjectForm form = newTransferObjectFormBuilder()
            .withName(e1.getName() + "Form")
            .withFrame(false)
            .withComponents(
                dataField1,
                newGroupBuilder()
                    .withName("g1")
                    .withComponents(
                        newGroupBuilder()
                            .withName("g2")
                            .withComponents(dataField2, tabular1)
                            .build(),
                        opForm1,
                        tabular2
                    )
                    .build(),
                opForm2
            )
            .build();
        e1.setForm(form);

        final Model model = newModelBuilder()
            .withName(MODEL_NAME)
            .withElements(e1, e2, str)
            .build();

        esmModel.addContent(model);

        runValidation(
            ImmutableList.of(
                "WidgetNameIsUniqueInContainer",
                "WidgetNameIsUniqueInContainer",
                "WidgetNameIsUniqueInContainer"
            ),
            null
        );
    }

    @ParameterizedTest(name = "testConfirmationTypeAndEnabledBy [{0}]")
    @EnumSource(ValidatorType.class)
    void testConfirmationTypeAndEnabledBy(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraints: ConfirmationConditionIsSet, EnabledByIsValid [{}]",
            type
        );

        StringType str = newStringTypeBuilder()
            .withName("string")
            .withMaxLength(8)
            .build();
        BooleanType booleanType = newBooleanTypeBuilder()
            .withName("bool")
            .build();

        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ENTITY_TYPE_NAME_2 = "E2";

        final EntityType e1 = newEntityTypeBuilder()
            .withName(ENTITY_TYPE_NAME_1)
            .build();
        e1.setMapping(newMappingBuilder().withTarget(e1).build());
        final EntityType e2 = newEntityTypeBuilder()
            .withName(ENTITY_TYPE_NAME_2)
            .build();
        e2.setMapping(newMappingBuilder().withTarget(e2).build());

        Operation op1 = newOperationBuilder()
            .withName("operation1")
            .withBinding("")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .build();
        Operation op2 = newOperationBuilder()
            .withName("operation2")
            .withBinding("")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .build();
        Operation op3 = newOperationBuilder()
            .withName("operation3")
            .withBinding("")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .build();
        Operation op4 = newOperationBuilder()
            .withName("operation4")
            .withBinding("")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .build();
        Operation op5 = newOperationBuilder()
            .withName("operation5")
            .withBinding("")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .build();
        e1.getOperations().addAll(Arrays.asList(op1, op2, op3, op4, op5));

        OneWayRelationMember relation1 = newOneWayRelationMemberBuilder()
            .withName("relation1")
            .withLower(0)
            .withUpper(-1)
            .withTarget(e2)
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withCreateable(true)
            .build();
        relation1.setBinding(relation1);
        e1.getRelations().add(relation1);

        DataMember boolAttribute = newDataMemberBuilder()
            .withName("enabler")
            .withMemberType(MemberType.STORED)
            .withDataType(booleanType)
            .build();
        boolAttribute.setBinding(boolAttribute);
        DataMember attribute1 = newDataMemberBuilder()
            .withName("attribute")
            .withMemberType(MemberType.STORED)
            .withDataType(str)
            .withIdentifier(true)
            .build();
        attribute1.setBinding(attribute1);
        e1.getAttributes().addAll(Arrays.asList(attribute1, boolAttribute));

        DataMember boolAttribute2 = newDataMemberBuilder()
            .withName("enabler")
            .withMemberType(MemberType.STORED)
            .withDataType(booleanType)
            .build();
        boolAttribute2.setBinding(boolAttribute2);
        DataMember attribute2 = newDataMemberBuilder()
            .withName("attribute")
            .withMemberType(MemberType.STORED)
            .withDataType(str)
            .withIdentifier(true)
            .build();
        attribute2.setBinding(attribute2);
        e2.getAttributes().addAll(Arrays.asList(attribute2, boolAttribute2));

        TabularReferenceField tabular1 = newTabularReferenceFieldBuilder()
            .withName(relation1.getName())
            .withLabel(relation1.getName().toUpperCase())
            .withRelationFeature(relation1)
            .withCol(12)
            .withColumns(
                newDataColumnBuilder()
                    .withName(attribute2.getName())
                    .withVisible(true)
                    .withDataFeature(attribute2)
                    .build()
            )
            .withEnabledBy(attribute1) //wrong type
            .build();

        DataField dataField1 = newDataFieldBuilder()
            .withName(attribute1.getName() + "Field")
            .withDataFeature(attribute1)
            .withEnabledBy(attribute2)
            .build(); //wrong type, wrong place
        DataField dataField2 = newDataFieldBuilder()
            .withName(boolAttribute.getName() + "Field")
            .withDataFeature(boolAttribute)
            .withEnabledBy(boolAttribute2)
            .build(); //wrong place

        OperationForm opForm1 = newOperationFormBuilder()
            .withName(op1.getName())
            .withOperation(op1.getName())
            .withEnabledBy(boolAttribute)
            .withConfirmationType(ConfirmationType.CONDITIONAL) //no condition and message defined
            .build();
        OperationForm opForm2 = newOperationFormBuilder()
            .withName(op2.getName())
            .withOperation(op2.getName())
            .withEnabledBy(boolAttribute)
            .withConfirmationType(ConfirmationType.CONDITIONAL)
            .withConfirmationCondition(attribute1) //wrong condition type
            .withConfirmationMessage("are you sure?")
            .build();
        OperationForm opForm3 = newOperationFormBuilder()
            .withName(op3.getName())
            .withOperation(op3.getName())
            .withEnabledBy(boolAttribute)
            .withConfirmationType(ConfirmationType.CONDITIONAL)
            .withConfirmationCondition(boolAttribute2) //wrong condition place
            .withConfirmationMessage("are you sure?")
            .build();
        OperationForm opForm4 = newOperationFormBuilder()
            .withName(op4.getName())
            .withOperation(op4.getName())
            .withEnabledBy(boolAttribute)
            .withConfirmationType(ConfirmationType.CONDITIONAL)
            .withConfirmationCondition(attribute2) //wrong condition place and type
            .withConfirmationMessage("are you sure?")
            .build();

        OperationForm opForm5 = newOperationFormBuilder()
            .withName(op5.getName())
            .withOperation(op5.getName())
            .withEnabledBy(boolAttribute)
            .withConfirmationType(ConfirmationType.MANDATORY) //no confirmation message
            .build();

        TransferObjectView view = newTransferObjectViewBuilder()
            .withName(e1.getName() + "View")
            .withFrame(false)
            .withComponents(
                dataField1,
                dataField2,
                tabular1,
                opForm1,
                opForm2,
                opForm3,
                opForm4,
                opForm5
            )
            .build();
        e1.setView(view);

        final Model model = newModelBuilder()
            .withName(MODEL_NAME)
            .withElements(e1, e2, str, booleanType)
            .build();

        esmModel.addContent(model);

        runValidation(
            ImmutableList.of(
                "ConfirmationConditionIsSet",
                "ConfirmationConditionIsBooleanType",
                "ConfirmationMessageIsSetForConditional",
                "ConfirmationConditionIsValid",
                "ConfirmationConditionIsValid",
                "ConfirmationMessageIsSetForMandatory",
                "ConfirmationConditionIsBooleanType",
                "EnabledByIsValid",
                "EnabledByIsBooleanType",
                "EnabledByIsBooleanType",
                "EnabledByIsValid"
            ),
            null
        );
    }

    @ParameterizedTest(name = "testExposedTransferObjectTableHasColumns [{0}]")
    @EnumSource(ValidatorType.class)
    void testExposedTransferObjectTableHasColumns(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: ExposedTransferObjectTableHasColumns [{}]",
            type
        );

        StringType str = newStringTypeBuilder()
            .withName("numeric")
            .withMaxLength(256)
            .build();
        DataMember name = newDataMemberBuilder()
            .withName("id")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .build();
        useDataMember(name).withBinding(name).build();

        final EntityType entity = newEntityTypeBuilder()
            .withName("entity")
            .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());
        entity.getAttributes().add(name);

        DataMember nameMapping = newDataMemberBuilder()
            .withName("id")
            .withDataType(str)
            .withMemberType(MemberType.MAPPED)
            .build();
        useDataMember(nameMapping).withBinding(name).build();

        final TransferObjectType object = newTransferObjectTypeBuilder()
            .withName("object")
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .withTable(
                newTransferObjectTableBuilder().withName("table").build()
            )
            .withAttributes(nameMapping)
            .build();

        ActorType actor = newActorTypeBuilder()
            .withName("actor")
            .withKind(ActorKind.HUMAN)
            .withAccesses(
                newAccessBuilder()
                    .withName("objects")
                    .withLower(0)
                    .withUpper(-1)
                    .withTarget(object)
                    .build()
            )
            .build();

        final Model model = newModelBuilder()
            .withName("model")
            .withElements(Arrays.asList(entity, object, actor, str))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of("ExposedTransferObjectTableHasColumns"),
            null
        );
    }

    @ParameterizedTest(
        name = "testOperationInputTargetHasTableOrTableColumns [{0}]"
    )
    @EnumSource(ValidatorType.class)
    void testOperationInputTargetHasTableOrTableColumns(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraints: MappedInputTargetTableIsDefined [{}]",
            type
        );

        // Mapped entity without table
        EntityType entity1 = newEntityTypeBuilder().withName("entity1").build();
        entity1.setMapping(newMappingBuilder().withTarget(entity1).build());
        entity1.setForm(
            newTransferObjectFormBuilder().withName("entity1Form").build()
        );

        Operation operation1 = newOperationBuilder()
            .withName("operation1")
            .withOperationType(OperationType.STATIC)
            .withInput(
                newParameterBuilder()
                    .withName("input")
                    .withTarget(entity1)
                    .build()
            )
            .withCustomImplementation(false)
            .withBody("// ignored")
            .withBinding("")
            .build();

        OperationForm opForm1 = newOperationFormBuilder()
            .withName(operation1.getName())
            .withOperation(operation1.getName())
            .withLabel("OP1")
            .build();

        // Mapped entity with table without Attribute
        EntityType entity2 = newEntityTypeBuilder().withName("entity2").build();
        entity2.setMapping(newMappingBuilder().withTarget(entity2).build());
        entity2.setTable(
            newTransferObjectTableBuilder()
                .withName("entity2Table")
                .withLabel("entity2Table")
                .build()
        );

        Operation operation2 = newOperationBuilder()
            .withName("operation2")
            .withOperationType(OperationType.STATIC)
            .withInput(
                newParameterBuilder()
                    .withName("input")
                    .withTarget(entity2)
                    .build()
            )
            .withCustomImplementation(false)
            .withBody("// ignored")
            .withBinding("")
            .build();

        OperationForm opForm2 = newOperationFormBuilder()
            .withName(operation2.getName())
            .withOperation(operation2.getName())
            .withLabel("OP2")
            .build();

        // Mapped entity with table with Attributes
        StringType str = newStringTypeBuilder()
            .withName("String")
            .withMaxLength(256)
            .build();
        DataMember name = newDataMemberBuilder()
            .withName("name")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .build();
        useDataMember(name).withBinding(name).build();

        EntityType entity3 = newEntityTypeBuilder().withName("entity3").build();
        entity3.setMapping(newMappingBuilder().withTarget(entity3).build());
        entity3.getAttributes().add(name);
        entity3.setTable(
            newTransferObjectTableBuilder()
                .withName("entity3Table")
                .withLabel("entity3Table")
                .build()
        );

        Operation operation3 = newOperationBuilder()
            .withName("operation3")
            .withOperationType(OperationType.STATIC)
            .withInput(
                newParameterBuilder()
                    .withName("input")
                    .withTarget(entity3)
                    .build()
            )
            .withCustomImplementation(false)
            .withBody("// ignored")
            .withBinding("")
            .build();

        OperationForm opForm3 = newOperationFormBuilder()
            .withName(operation3.getName())
            .withOperation(operation3.getName())
            .withLabel("OP3")
            .build();

        EntityType entityWithOperations = newEntityTypeBuilder()
            .withName("entityWithOperations")
            .build();
        entityWithOperations.setMapping(
            newMappingBuilder().withTarget(entityWithOperations).build()
        );
        entityWithOperations.setView(
            newTransferObjectViewBuilder()
                .withName("entityWithOperationsView")
                .withLabel("entityWithOperationsView")
                .withComponents(opForm1, opForm2, opForm3)
                .build()
        );
        entityWithOperations
            .getOperations()
            .addAll(Arrays.asList(operation1, operation2, operation3));

        ActorType actor = newActorTypeBuilder()
            .withName("actor")
            .withKind(ActorKind.HUMAN)
            .build();

        final Model model = newModelBuilder()
            .withName("model")
            .withElements(
                Arrays.asList(
                    str,
                    entity1,
                    entity2,
                    entity3,
                    entityWithOperations,
                    actor
                )
            )
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of(
                "MappedInputTargetTableIsDefined",
                "MappedInputTargetTableHasColumn",
                "MappedInputTargetHasAttributes"
            ),
            null
        );
    }

    @ParameterizedTest(name = "testEmptyTables [{0}]")
    @EnumSource(ValidatorType.class)
    void testEmptyTables(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: ExposedTableTargetHasAttributes [{}]",
            type
        );

        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ENTITY_TYPE_NAME_2 = "E2";
        final String ACTOR_TYPE_NAME = "Actor";

        StringType string = newStringTypeBuilder()
            .withName("string")
            .withMaxLength(256)
            .build();

        ActorType actor = newActorTypeBuilder()
            .withName(ACTOR_TYPE_NAME)
            .withRealm("sandbox")
            .build();

        final EntityType e1 = newEntityTypeBuilder()
            .withName(ENTITY_TYPE_NAME_1)
            .withCreateable(false)
            .withUpdateable(false)
            .withDeleteable(false)
            .build();
        e1.setMappedEntity(e1);
        final EntityType e2 = newEntityTypeBuilder()
            .withName(ENTITY_TYPE_NAME_2)
            .withCreateable(false)
            .withUpdateable(false)
            .withDeleteable(false)
            .build();
        e2.setMappedEntity(e2);

        OneWayRelationMember relation = newOneWayRelationMemberBuilder()
            .withName("e2s")
            .withTarget(e2)
            .withUpper(-1)
            .build();
        relation.setBinding(relation);

        useEntityType(e1).withRelations(relation).build();

        Access access1 = newAccessBuilder()
            .withName("e1")
            .withTarget(e1)
            .withLower(0)
            .withUpper(-1)
            .withCreateable(true)
            .build();

        useActorType(actor).withAccesses(access1).build();

        TransferObjectForm form1 = newTransferObjectFormBuilder()
            .withName("formE1")
            .withComponents(
                newGroupBuilder().withName("empty").withLabel("empty").build()
            )
            .build();
        TransferObjectView view1 = newTransferObjectViewBuilder()
            .withName("viewE1")
            .withComponents(
                newGroupBuilder()
                    .withName("empty")
                    .withLabel("empty")
                    .withComponents(
                        newTabularReferenceFieldBuilder()
                            .withName("tableWithNoColumns")
                            .withRelationFeature(relation)
                            .build()
                    )
                    .build()
            )
            .build();
        TransferObjectTable table1 = newTransferObjectTableBuilder()
            .withName("table1")
            .build();

        TransferObjectForm form2 = newTransferObjectFormBuilder()
            .withName("formE2")
            .withComponents(
                newGroupBuilder().withName("empty").withLabel("empty").build()
            )
            .build();
        TransferObjectView view2 = newTransferObjectViewBuilder()
            .withName("viewE2")
            .withComponents(
                newGroupBuilder().withName("empty").withLabel("empty").build()
            )
            .build();
        TransferObjectTable table2 = newTransferObjectTableBuilder()
            .withName("table2")
            .build();

        useEntityType(e1)
            .withView(view1)
            .withForm(form1)
            .withTable(table1)
            .build();
        useEntityType(e2)
            .withView(view2)
            .withForm(form2)
            .withTable(table2)
            .build();

        final Model model = newModelBuilder()
            .withName(MODEL_NAME)
            .withElements(actor, e1, string, e2)
            .build();

        esmModel.addContent(model);

        runValidation(
            ImmutableList.of(
                "ExposedTableTargetHasAttributes",
                "ExposedTableTargetHasAttributes"
            ),
            null
        );
    }

    @ParameterizedTest(name = "testTitleAttributeIsSet [{0}]")
    @EnumSource(ValidatorType.class)
    void testTitleAttributeIsSet(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: TitleAttributeIsSetWhenTitleFromIsAttribute [{}]",
            type
        );

        StringType str = newStringTypeBuilder()
            .withName("numeric")
            .withMaxLength(256)
            .build();
        DataMember name = newDataMemberBuilder()
            .withName("id")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .build();
        useDataMember(name).withBinding(name).build();

        final EntityType entity = newEntityTypeBuilder()
            .withName("entity")
            .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());
        entity.getAttributes().add(name);

        DataMember nameMapping = newDataMemberBuilder()
            .withName("id")
            .withDataType(str)
            .withMemberType(MemberType.MAPPED)
            .build();
        useDataMember(nameMapping).withBinding(name).build();

        final TransferObjectType object = newTransferObjectTypeBuilder()
            .withName("object")
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .withTable(
                newTransferObjectTableBuilder().withName("table").build()
            )
            .withView(
                newTransferObjectViewBuilder()
                    .withName("view")
                    .withTitleFrom(TitleFrom.ATTRIBUTE)
                    .build()
            )
            .withAttributes(nameMapping)
            .build();

        ActorType actor = newActorTypeBuilder()
            .withName("actor")
            .withKind(ActorKind.HUMAN)
            .withAccesses(
                newAccessBuilder()
                    .withName("objects")
                    .withLower(0)
                    .withUpper(-1)
                    .withTarget(object)
                    .build()
            )
            .build();

        final Model model = newModelBuilder()
            .withName("model")
            .withElements(Arrays.asList(entity, object, actor, str))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of(
                "ExposedTransferObjectTableHasColumns",
                "TitleAttributeIsSetWhenTitleFromIsAttribute"
            ),
            null
        );
    }

    @ParameterizedTest(
        name = "testTransferObjectTableContainsNotAcceptableTableOperations [{0}]"
    )
    @EnumSource(ValidatorType.class)
    void testTransferObjectTableContainsNotAcceptableTableOperations(
        ValidatorType type
    ) throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraints: TransferObjectTableHasStaticTableOperation [{}]",
            type
        );

        StringType str = newStringTypeBuilder()
            .withName("String")
            .withMaxLength(124)
            .build();

        DataMember attrNameA = newDataMemberBuilder()
            .withName("attrName")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .build();
        Operation operationA = newOperationBuilder()
            .withName("operationA")
            .withOperationType(OperationType.INSTANCE)
            .withBody("// no body")
            .withBinding("")
            .build();

        EntityType a = newEntityTypeBuilder()
            .withName("A")
            .withAttributes(attrNameA)
            .withOperations(operationA)
            .build();
        a.setMapping(newMappingBuilder().withTarget(a).build());

        DataMember attrNameTA = newDataMemberBuilder()
            .withName("attrName")
            .withDataType(str)
            .withMemberType(MemberType.MAPPED)
            .withBinding(attrNameA)
            .build();
        Operation mappedAOperationTA = newOperationBuilder()
            .withName("mappedAOperation")
            .withOperationType(OperationType.MAPPED)
            .withBinding("operationA")
            .build();
        Operation instanceAOperationTA = newOperationBuilder()
            .withName("instanceAOperation")
            .withOperationType(OperationType.INSTANCE)
            .withBinding("")
            .withBody("// no body")
            .build();
        Operation staticAOperationTA = newOperationBuilder()
            .withName("staticAOperation")
            .withOperationType(OperationType.STATIC)
            .withBinding("")
            .withBody("// no body")
            .build();

        TransferObjectType ta = newTransferObjectTypeBuilder()
            .withName("TA")
            .withMapping(newMappingBuilder().withTarget(a).build())
            .withAttributes(attrNameTA)
            .withOperations(
                mappedAOperationTA,
                instanceAOperationTA,
                staticAOperationTA
            )
            .build();

        ActorType actor = newActorTypeBuilder()
            .withName("Actor")
            .withKind(ActorKind.HUMAN)
            .withAccesses(
                newAccessBuilder()
                    .withName("as")
                    .withTarget(ta)
                    .withLower(0)
                    .withUpper(-1)
                    .build()
            )
            .build();

        // UI
        OperationForm mappedAOperationTAForm = newOperationFormBuilder()
            .withName(mappedAOperationTA.getName())
            .withOperation(mappedAOperationTA.getName())
            .withLabel("mappedAOperationTA")
            .build();
        OperationForm instanceAOperationTAForm = newOperationFormBuilder()
            .withName(instanceAOperationTA.getName())
            .withOperation(instanceAOperationTA.getName())
            .withLabel("instanceAOperationTA")
            .build();
        OperationForm staticAOperationTAForm = newOperationFormBuilder()
            .withName(staticAOperationTA.getName())
            .withOperation(staticAOperationTA.getName())
            .withLabel("staticAOperationTB")
            .build();

        OperationForm mappedAOperationTAFormForRow = newOperationFormBuilder()
            .withName(mappedAOperationTA.getName() + "ForRow")
            .withOperation(mappedAOperationTA.getName())
            .withLabel("mappedAOperationTAForRow")
            .build();
        OperationForm instanceAOperationTAFormForRow = newOperationFormBuilder()
            .withName(instanceAOperationTA.getName() + "ForRow")
            .withOperation(instanceAOperationTA.getName())
            .withLabel("instanceAOperationTAForRow")
            .build();
        OperationForm staticAOperationTAFormForRow = newOperationFormBuilder()
            .withName(staticAOperationTA.getName() + "ForRow")
            .withOperation(staticAOperationTA.getName())
            .withLabel("staticAOperationTAForRow")
            .build();

        // B Form and Table
        ta.setView(
            newTransferObjectViewBuilder()
                .withName("TAView")
                .withComponents(
                    newDataFieldBuilder()
                        .withName("attrName")
                        .withDataFeature(attrNameTA)
                        .build()
                )
                .build()
        );
        ta.setTable(
            newTransferObjectTableBuilder()
                .withName("TATable")
                .withColumns(
                    newDataColumnBuilder()
                        .withName("attrName")
                        .withDataFeature(attrNameTA)
                        .build()
                )
                .withTableOperations(
                    newTableOperationBuilder()
                        .withName("mappedAOperationTATableOp")
                        .withOperation(mappedAOperationTA)
                        .withOperationForm(mappedAOperationTAForm)
                        .build(),
                    newTableOperationBuilder()
                        .withName("instanceAOperationTATableOp")
                        .withOperation(instanceAOperationTA)
                        .withOperationForm(instanceAOperationTAForm)
                        .build(),
                    newTableOperationBuilder()
                        .withName("staticAOperationTATableOp")
                        .withOperation(staticAOperationTA)
                        .withOperationForm(staticAOperationTAForm)
                        .build()
                )
                .withRowOperations(
                    newTableOperationBuilder()
                        .withName("mappedAOperationTATableOpForRow")
                        .withOperation(mappedAOperationTA)
                        .withOperationForm(mappedAOperationTAFormForRow)
                        .build(),
                    newTableOperationBuilder()
                        .withName("instanceAOperationTATableOpForRow")
                        .withOperation(instanceAOperationTA)
                        .withOperationForm(instanceAOperationTAFormForRow)
                        .build(),
                    newTableOperationBuilder()
                        .withName("staticAOperationTATableOpForRow")
                        .withOperation(staticAOperationTA)
                        .withOperationForm(staticAOperationTAFormForRow)
                        .build()
                )
                .build()
        );

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(Arrays.asList(a, ta, actor, str))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of(
                "TransferObjectTableHasStaticTableOperation",
                "TransferObjectTableHasStaticTableOperation",
                "TabularHasInstanceOrMappedRowOperation"
            ),
            null
        );
    }

    @ParameterizedTest(
        name = "testTransferObjectTableContainsNotAcceptableBULKTableOperations [{0}]"
    )
    @EnumSource(ValidatorType.class)
    void testTransferObjectTableContainsNotAcceptableBULKTableOperations(
        ValidatorType type
    ) throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraints: TabularBulkTableOperationDoesntHaveInputAndOutput [{}]",
            type
        );

        StringType str = newStringTypeBuilder()
            .withName("String")
            .withMaxLength(124)
            .build();

        DataMember attrInput = newDataMemberBuilder()
            .withName("attr")
            .withDataType(str)
            .withMemberType(MemberType.TRANSIENT)
            .build();
        TransferObjectType input = newTransferObjectTypeBuilder()
            .withName("Input")
            .withAttributes(attrInput)
            .build();

        DataMember attrNameA = newDataMemberBuilder()
            .withName("attrName")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .build();
        Operation operationA = newOperationBuilder()
            .withName("operationA")
            .withOperationType(OperationType.INSTANCE)
            .withBody("// no body")
            .withBinding("")
            .build();

        EntityType a = newEntityTypeBuilder()
            .withName("A")
            .withAttributes(attrNameA)
            .withOperations(operationA)
            .build();
        a.setMapping(newMappingBuilder().withTarget(a).build());

        DataMember attrNameTA = newDataMemberBuilder()
            .withName("attrName")
            .withDataType(str)
            .withMemberType(MemberType.MAPPED)
            .withBinding(attrNameA)
            .build();
        Operation mappedAOperationTA = newOperationBuilder()
            .withName("mappedAOperation")
            .withOperationType(OperationType.MAPPED)
            .withBinding("operationA")
            .build();
        Operation instanceAOperationTA = newOperationBuilder()
            .withName("instanceAOperation")
            .withOperationType(OperationType.INSTANCE)
            .withBinding("")
            .withBody("// no body")
            .build();
        Operation staticAOperationTA = newOperationBuilder()
            .withName("staticAOperation")
            .withOperationType(OperationType.STATIC)
            .withBinding("")
            .withBody("// no body")
            .build();
        Operation instanceAOperationWithInputTA = newOperationBuilder()
            .withName("instanceAOperationWithInput")
            .withOperationType(OperationType.INSTANCE)
            .withBinding("")
            .withInput(
                newParameterBuilder()
                    .withInput(input)
                    .withTarget(input)
                    .withName("input")
                    .build()
            )
            .withBody("// no body")
            .build();

        TransferObjectType ta = newTransferObjectTypeBuilder()
            .withName("TA")
            .withMapping(newMappingBuilder().withTarget(a).build())
            .withAttributes(attrNameTA)
            .withOperations(
                mappedAOperationTA,
                instanceAOperationTA,
                staticAOperationTA,
                instanceAOperationWithInputTA
            )
            .build();

        ActorType actor = newActorTypeBuilder()
            .withName("Actor")
            .withKind(ActorKind.HUMAN)
            .withAccesses(
                newAccessBuilder()
                    .withName("as")
                    .withTarget(ta)
                    .withLower(0)
                    .withUpper(-1)
                    .build()
            )
            .build();

        // UI
        OperationForm mappedAOperationTAForm = newOperationFormBuilder()
            .withName(mappedAOperationTA.getName())
            .withOperation(mappedAOperationTA.getName())
            .withLabel("mappedAOperationTA")
            .build();
        OperationForm instanceAOperationTAForm = newOperationFormBuilder()
            .withName(instanceAOperationTA.getName())
            .withOperation(instanceAOperationTA.getName())
            .withLabel("instanceAOperationTA")
            .build();
        OperationForm instanceAOperationWithInputTAForm =
            newOperationFormBuilder()
                .withName(instanceAOperationWithInputTA.getName())
                .withOperation(instanceAOperationWithInputTA.getName())
                .withLabel("instanceAOperationWithInputTA")
                .build();
        OperationForm staticAOperationTAForm = newOperationFormBuilder()
            .withName(staticAOperationTA.getName())
            .withOperation(staticAOperationTA.getName())
            .withLabel("staticAOperationTA")
            .build();

        input.setForm(
            newTransferObjectFormBuilder().withName("InputForm").build()
        );
        input.setTable(
            newTransferObjectTableBuilder()
                .withName("InputTable")
                .withColumns(
                    newDataColumnBuilder()
                        .withName("attr")
                        .withDataFeature(attrInput)
                        .build()
                )
                .build()
        );

        // B View and Table
        ta.setView(
            newTransferObjectViewBuilder()
                .withName("TAView")
                .withComponents(
                    newDataFieldBuilder()
                        .withName("attrName")
                        .withDataFeature(attrNameTA)
                        .build()
                )
                .build()
        );
        ta.setTable(
            newTransferObjectTableBuilder()
                .withName("TATable")
                .withColumns(
                    newDataColumnBuilder()
                        .withName("attrName")
                        .withDataFeature(attrNameTA)
                        .build()
                )
                .withTableOperations(
                    newTableOperationBuilder()
                        .withName("mappedAOperationTATableOp")
                        .withOperation(mappedAOperationTA)
                        .withOperationForm(mappedAOperationTAForm)
                        .withIsBulk(true)
                        .build(),
                    newTableOperationBuilder()
                        .withName("instanceAOperationTATableOp")
                        .withOperation(instanceAOperationTA)
                        .withOperationForm(instanceAOperationTAForm)
                        .withIsBulk(true)
                        .build(),
                    newTableOperationBuilder()
                        .withName("instanceAOperationWithInputTA")
                        .withOperation(instanceAOperationWithInputTA)
                        .withOperationForm(instanceAOperationWithInputTAForm)
                        .withIsBulk(true)
                        .build(),
                    newTableOperationBuilder()
                        .withName("staticAOperationTATableOp")
                        .withOperation(staticAOperationTA)
                        .withOperationForm(staticAOperationTAForm)
                        .withIsBulk(true)
                        .build()
                )
                .build()
        );

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(Arrays.asList(a, ta, input, actor, str))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of(
                "TabularBulkTableOperationDoesntHaveInputAndOutput",
                "TabularHasInstanceOrMappedBulkTableOperation"
            ),
            null
        );
    }

    @ParameterizedTest(
        name = "testTabularReferenceFieldContainsNotAcceptableTableOperations [{0}]"
    )
    @EnumSource(ValidatorType.class)
    void testTabularReferenceFieldContainsNotAcceptableTableOperations(
        ValidatorType type
    ) throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraints: TabularHasInstanceOrMappedRowOperation [{}]",
            type
        );

        StringType str = newStringTypeBuilder()
            .withName("String")
            .withMaxLength(124)
            .build();

        DataMember attrNameB = newDataMemberBuilder()
            .withName("attrName")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .build();
        Operation operationB = newOperationBuilder()
            .withName("operationB")
            .withOperationType(OperationType.INSTANCE)
            .withBody("// no body")
            .withBinding("")
            .build();
        EntityType b = newEntityTypeBuilder()
            .withName("B")
            .withAttributes(attrNameB)
            .withOperations(operationB)
            .build();
        b.setMapping(newMappingBuilder().withTarget(b).build());

        DataMember attrNameA = newDataMemberBuilder()
            .withName("attrName")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .build();
        Operation operationA = newOperationBuilder()
            .withName("operationA")
            .withOperationType(OperationType.INSTANCE)
            .withBody("// no body")
            .withBinding("")
            .build();
        OneWayRelationMember bs = newOneWayRelationMemberBuilder()
            .withName("bs")
            .withTarget(b)
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(-1)
            .build();

        EntityType a = newEntityTypeBuilder()
            .withName("A")
            .withAttributes(attrNameA)
            .withOperations(operationA)
            .withRelations(bs)
            .build();
        a.setMapping(newMappingBuilder().withTarget(a).build());

        DataMember attrNameTB = newDataMemberBuilder()
            .withName("attrName")
            .withDataType(str)
            .withMemberType(MemberType.MAPPED)
            .withBinding(attrNameB)
            .build();
        Operation mappedBOperationTB = newOperationBuilder()
            .withName("mappedBOperation")
            .withOperationType(OperationType.MAPPED)
            .withBinding("operationB")
            .build();
        Operation instanceBOperationTB = newOperationBuilder()
            .withName("instanceBOperation")
            .withOperationType(OperationType.INSTANCE)
            .withBinding("")
            .withBody("// no body")
            .build();
        Operation staticBOperationTB = newOperationBuilder()
            .withName("staticBOperation")
            .withOperationType(OperationType.STATIC)
            .withBinding("")
            .withBody("// no body")
            .build();
        TransferObjectType tb = newTransferObjectTypeBuilder()
            .withName("TB")
            .withMapping(newMappingBuilder().withTarget(b).build())
            .withAttributes(attrNameTB)
            .withOperations(
                mappedBOperationTB,
                instanceBOperationTB,
                staticBOperationTB
            )
            .build();

        DataMember attrNameTA = newDataMemberBuilder()
            .withName("attrName")
            .withDataType(str)
            .withMemberType(MemberType.MAPPED)
            .withBinding(attrNameA)
            .build();
        Operation mappedAOperationTA = newOperationBuilder()
            .withName("mappedAOperation")
            .withOperationType(OperationType.MAPPED)
            .withBinding("operationA")
            .build();
        Operation instanceAOperationTA = newOperationBuilder()
            .withName("instanceAOperation")
            .withOperationType(OperationType.INSTANCE)
            .withBinding("")
            .withBody("// no body")
            .build();
        Operation staticAOperationTA = newOperationBuilder()
            .withName("staticAOperation")
            .withOperationType(OperationType.STATIC)
            .withBinding("")
            .withBody("// no body")
            .build();

        OneWayRelationMember tbs = newOneWayRelationMemberBuilder()
            .withName("bs")
            .withTarget(tb)
            .withBinding(bs)
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.AGGREGATION)
            .withLower(0)
            .withUpper(-1)
            .build();
        TransferObjectType ta = newTransferObjectTypeBuilder()
            .withName("TA")
            .withMapping(newMappingBuilder().withTarget(a).build())
            .withAttributes(attrNameTA)
            .withOperations(
                mappedAOperationTA,
                instanceAOperationTA,
                staticAOperationTA
            )
            .withRelations(tbs)
            .build();

        ActorType actor = newActorTypeBuilder()
            .withName("Actor")
            .withKind(ActorKind.HUMAN)
            .withAccesses(
                newAccessBuilder()
                    .withName("as")
                    .withTarget(ta)
                    .withLower(0)
                    .withUpper(-1)
                    .build()
            )
            .build();

        // UI
        OperationForm mappedBOperationTBForm = newOperationFormBuilder()
            .withName(mappedBOperationTB.getName())
            .withOperation(mappedBOperationTB.getName())
            .withLabel("mappedBOperationTB")
            .build();
        OperationForm instanceBOperationTBForm = newOperationFormBuilder()
            .withName(instanceBOperationTB.getName())
            .withOperation(instanceBOperationTB.getName())
            .withLabel("instanceBOperationTB")
            .build();
        OperationForm staticBOperationTBForm = newOperationFormBuilder()
            .withName(staticBOperationTB.getName())
            .withOperation(staticBOperationTB.getName())
            .withLabel("staticBOperationTB")
            .build();

        OperationForm mappedBOperationTBFormForRow = newOperationFormBuilder()
            .withName(mappedBOperationTB.getName() + "ForRow")
            .withOperation(mappedBOperationTB.getName())
            .withLabel("mappedBOperationTBForRow")
            .build();
        OperationForm instanceBOperationTBFormForRow = newOperationFormBuilder()
            .withName(instanceBOperationTB.getName() + "ForRow")
            .withOperation(instanceBOperationTB.getName())
            .withLabel("instanceBOperationTBForRow")
            .build();
        OperationForm staticBOperationTBFormForRow = newOperationFormBuilder()
            .withName(staticBOperationTB.getName() + "ForRow")
            .withOperation(staticBOperationTB.getName())
            .withLabel("staticBOperationTBForRow")
            .build();

        OperationForm mappedAOperationTAForm = newOperationFormBuilder()
            .withName(mappedAOperationTA.getName())
            .withOperation(mappedAOperationTA.getName())
            .withLabel("mappedAOperationTA")
            .build();
        OperationForm instanceAOperationTAForm = newOperationFormBuilder()
            .withName(instanceAOperationTA.getName())
            .withOperation(instanceAOperationTA.getName())
            .withLabel("instanceAOperationTA")
            .build();
        OperationForm staticAOperationTAForm = newOperationFormBuilder()
            .withName(staticAOperationTA.getName())
            .withOperation(staticAOperationTA.getName())
            .withLabel("staticAOperationTB")
            .build();

        OperationForm mappedAOperationTAFormForRow = newOperationFormBuilder()
            .withName(mappedAOperationTA.getName() + "ForRow")
            .withOperation(mappedAOperationTA.getName())
            .withLabel("mappedAOperationTAForRow")
            .build();
        OperationForm instanceAOperationTAFormForRow = newOperationFormBuilder()
            .withName(instanceAOperationTA.getName() + "ForRow")
            .withOperation(instanceAOperationTA.getName())
            .withLabel("instanceAOperationTAForRow")
            .build();
        OperationForm staticAOperationTAFormForRow = newOperationFormBuilder()
            .withName(staticAOperationTA.getName() + "ForRow")
            .withOperation(staticAOperationTA.getName())
            .withLabel("staticAOperationTAForRow")
            .build();

        // B Form and Table
        tb.setView(
            newTransferObjectViewBuilder()
                .withName("TBView")
                .withComponents(
                    newDataFieldBuilder()
                        .withName("attrName")
                        .withDataFeature(attrNameTB)
                        .build()
                )
                .build()
        );
        tb.setTable(
            newTransferObjectTableBuilder()
                .withName("TBTable")
                .withColumns(
                    newDataColumnBuilder()
                        .withName("attrName")
                        .withDataFeature(attrNameTB)
                        .build()
                )
                .build()
        );
        ta.setView(
            newTransferObjectViewBuilder()
                .withName("TAView")
                .withComponents(
                    newDataFieldBuilder()
                        .withName("attrName")
                        .withDataFeature(attrNameTA)
                        .build(),
                    newTabularReferenceFieldBuilder()
                        .withName("bs")
                        .withRelationFeature(tbs)
                        .withColumns(
                            newDataColumnBuilder()
                                .withName("attrName")
                                .withDataFeature(attrNameTB)
                                .build()
                        )
                        // TableOperations
                        .withTableOperations(
                            newTableOperationBuilder()
                                .withName("mappedAOperationTATableOp")
                                .withOperation(mappedAOperationTA)
                                .withOperationForm(mappedAOperationTAForm)
                                .build(),
                            newTableOperationBuilder()
                                .withName("instanceAOperationTATableOp")
                                .withOperation(instanceAOperationTA)
                                .withOperationForm(instanceAOperationTAForm)
                                .build(),
                            newTableOperationBuilder()
                                .withName("staticAOperationTATableOp")
                                .withOperation(staticAOperationTA)
                                .withOperationForm(staticAOperationTAForm)
                                .build(),
                            newTableOperationBuilder()
                                .withName("mappedBOperationTBTableOp")
                                .withOperation(mappedBOperationTB)
                                .withOperationForm(mappedBOperationTBForm)
                                .build(),
                            newTableOperationBuilder()
                                .withName("instanceBOperationTBTableOp")
                                .withOperation(instanceBOperationTB)
                                .withOperationForm(instanceBOperationTBForm)
                                .build(),
                            newTableOperationBuilder()
                                .withName("staticBOperationTBTableOp")
                                .withOperation(staticBOperationTB)
                                .withOperationForm(staticBOperationTBForm)
                                .build()
                        )
                        .withRowOperations(
                            newTableOperationBuilder()
                                .withName("mappedAOperationTATableOpForRow")
                                .withOperation(mappedAOperationTA)
                                .withOperationForm(mappedAOperationTAFormForRow)
                                .build(),
                            newTableOperationBuilder()
                                .withName("instanceAOperationTATableOpForRow")
                                .withOperation(instanceAOperationTA)
                                .withOperationForm(
                                    instanceAOperationTAFormForRow
                                )
                                .build(),
                            newTableOperationBuilder()
                                .withName("staticAOperationTATableOpForRow")
                                .withOperation(staticAOperationTA)
                                .withOperationForm(staticAOperationTAFormForRow)
                                .build(),
                            newTableOperationBuilder()
                                .withName("mappedBOperationTBTableOpForRow")
                                .withOperation(mappedBOperationTB)
                                .withOperationForm(mappedBOperationTBFormForRow)
                                .build(),
                            newTableOperationBuilder()
                                .withName("instanceBOperationTBTableOpForRow")
                                .withOperation(instanceBOperationTB)
                                .withOperationForm(
                                    instanceBOperationTBFormForRow
                                )
                                .build(),
                            newTableOperationBuilder()
                                .withName("staticBOperationTBTableOpForRow")
                                .withOperation(staticBOperationTB)
                                .withOperationForm(staticBOperationTBFormForRow)
                                .build()
                        )
                        .build()
                )
                .build()
        );
        ta.setTable(
            newTransferObjectTableBuilder()
                .withName("TATable")
                .withColumns(
                    newDataColumnBuilder()
                        .withName("attrName")
                        .withDataFeature(attrNameTA)
                        .build()
                )
                .build()
        );

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(Arrays.asList(a, b, ta, tb, actor, str))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of(
                "TabularHasInstanceOrMappedRowOperation",
                "TabularHasInstanceOrMappedRowOperation"
            ),
            null
        );
    }

    @ParameterizedTest(
        name = "testTabularReferenceFieldContainsNotAcceptableBULKTableOperations [{0}]"
    )
    @EnumSource(ValidatorType.class)
    void testTabularReferenceFieldContainsNotAcceptableBULKTableOperations(
        ValidatorType type
    ) throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraints: TabularBulkTableOperationDoesntHaveInputAndOutput [{}]",
            type
        );

        StringType str = newStringTypeBuilder()
            .withName("String")
            .withMaxLength(124)
            .build();

        DataMember attrNameB = newDataMemberBuilder()
            .withName("attrName")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .build();
        Operation operationB = newOperationBuilder()
            .withName("operationB")
            .withOperationType(OperationType.INSTANCE)
            .withBody("// no body")
            .withBinding("")
            .build();
        EntityType b = newEntityTypeBuilder()
            .withName("B")
            .withAttributes(attrNameB)
            .withOperations(operationB)
            .build();
        b.setMapping(newMappingBuilder().withTarget(b).build());

        DataMember attrInput = newDataMemberBuilder()
            .withName("attr")
            .withDataType(str)
            .withMemberType(MemberType.TRANSIENT)
            .build();
        TransferObjectType input = newTransferObjectTypeBuilder()
            .withName("Input")
            .withAttributes(attrInput)
            .build();

        DataMember attrNameA = newDataMemberBuilder()
            .withName("attrName")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .build();
        Operation operationA = newOperationBuilder()
            .withName("operationA")
            .withOperationType(OperationType.INSTANCE)
            .withBody("// no body")
            .withBinding("")
            .build();
        OneWayRelationMember bs = newOneWayRelationMemberBuilder()
            .withName("bs")
            .withTarget(b)
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(-1)
            .build();

        EntityType a = newEntityTypeBuilder()
            .withName("A")
            .withAttributes(attrNameA)
            .withOperations(operationA)
            .withRelations(bs)
            .build();
        a.setMapping(newMappingBuilder().withTarget(a).build());

        DataMember attrNameTB = newDataMemberBuilder()
            .withName("attrName")
            .withDataType(str)
            .withMemberType(MemberType.MAPPED)
            .withBinding(attrNameB)
            .build();
        Operation mappedBOperationTB = newOperationBuilder()
            .withName("mappedBOperation")
            .withOperationType(OperationType.MAPPED)
            .withBinding("operationB")
            .build();
        Operation instanceBOperationTB = newOperationBuilder()
            .withName("instanceBOperation")
            .withOperationType(OperationType.INSTANCE)
            .withBinding("")
            .withBody("// no body")
            .build();
        Operation staticBOperationTB = newOperationBuilder()
            .withName("staticBOperation")
            .withOperationType(OperationType.STATIC)
            .withBinding("")
            .withBody("// no body")
            .build();
        Operation instanceBOperationWithInputTB = newOperationBuilder()
            .withName("instanceBOperationWithInput")
            .withOperationType(OperationType.INSTANCE)
            .withBinding("")
            .withInput(
                newParameterBuilder()
                    .withInput(input)
                    .withTarget(input)
                    .withName("input")
                    .build()
            )
            .withBody("// no body")
            .build();
        TransferObjectType tb = newTransferObjectTypeBuilder()
            .withName("TB")
            .withMapping(newMappingBuilder().withTarget(b).build())
            .withAttributes(attrNameTB)
            .withOperations(
                mappedBOperationTB,
                instanceBOperationTB,
                staticBOperationTB,
                instanceBOperationWithInputTB
            )
            .build();

        DataMember attrNameTA = newDataMemberBuilder()
            .withName("attrName")
            .withDataType(str)
            .withMemberType(MemberType.MAPPED)
            .withBinding(attrNameA)
            .build();
        Operation mappedAOperationTA = newOperationBuilder()
            .withName("mappedAOperation")
            .withOperationType(OperationType.MAPPED)
            .withBinding("operationA")
            .build();
        Operation instanceAOperationTA = newOperationBuilder()
            .withName("instanceAOperation")
            .withOperationType(OperationType.INSTANCE)
            .withBinding("")
            .withBody("// no body")
            .build();
        Operation staticAOperationTA = newOperationBuilder()
            .withName("staticAOperation")
            .withOperationType(OperationType.STATIC)
            .withBinding("")
            .withBody("// no body")
            .build();
        Operation instanceAOperationWithInputTA = newOperationBuilder()
            .withName("instanceAOperationWithInput")
            .withOperationType(OperationType.INSTANCE)
            .withBinding("")
            .withInput(
                newParameterBuilder()
                    .withInput(input)
                    .withTarget(input)
                    .withName("input")
                    .build()
            )
            .withBody("// no body")
            .build();

        OneWayRelationMember tbs = newOneWayRelationMemberBuilder()
            .withName("bs")
            .withTarget(tb)
            .withBinding(bs)
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.AGGREGATION)
            .withLower(0)
            .withUpper(-1)
            .build();
        TransferObjectType ta = newTransferObjectTypeBuilder()
            .withName("TA")
            .withMapping(newMappingBuilder().withTarget(a).build())
            .withAttributes(attrNameTA)
            .withOperations(
                mappedAOperationTA,
                instanceAOperationTA,
                staticAOperationTA,
                instanceAOperationWithInputTA
            )
            .withRelations(tbs)
            .build();

        ActorType actor = newActorTypeBuilder()
            .withName("Actor")
            .withKind(ActorKind.HUMAN)
            .withAccesses(
                newAccessBuilder()
                    .withName("as")
                    .withTarget(ta)
                    .withLower(0)
                    .withUpper(-1)
                    .build()
            )
            .build();

        // UI
        OperationForm mappedBOperationTBForm = newOperationFormBuilder()
            .withName(mappedBOperationTB.getName())
            .withOperation(mappedBOperationTB.getName())
            .withLabel("mappedBOperationTB")
            .build();
        OperationForm instanceBOperationTBForm = newOperationFormBuilder()
            .withName(instanceBOperationTB.getName())
            .withOperation(instanceBOperationTB.getName())
            .withLabel("instanceBOperationTB")
            .build();
        OperationForm instanceBOperationWithInputTBForm =
            newOperationFormBuilder()
                .withName(instanceBOperationWithInputTB.getName())
                .withOperation(instanceBOperationWithInputTB.getName())
                .withLabel("instanceAOperationWithInputTB")
                .build();
        OperationForm staticBOperationTBForm = newOperationFormBuilder()
            .withName(staticBOperationTB.getName())
            .withOperation(staticBOperationTB.getName())
            .withLabel("staticBOperationTB")
            .build();

        OperationForm mappedAOperationTAForm = newOperationFormBuilder()
            .withName(mappedAOperationTA.getName())
            .withOperation(mappedAOperationTA.getName())
            .withLabel("mappedAOperationTA")
            .build();
        OperationForm instanceAOperationTAForm = newOperationFormBuilder()
            .withName(instanceAOperationTA.getName())
            .withOperation(instanceAOperationTA.getName())
            .withLabel("instanceAOperationTA")
            .build();
        OperationForm instanceAOperationWithInputTAForm =
            newOperationFormBuilder()
                .withName(instanceAOperationWithInputTA.getName())
                .withOperation(instanceAOperationWithInputTA.getName())
                .withLabel("instanceAOperationWithInputTA")
                .build();
        OperationForm staticAOperationTAForm = newOperationFormBuilder()
            .withName(staticAOperationTA.getName())
            .withOperation(staticAOperationTA.getName())
            .withLabel("staticAOperationTA")
            .build();

        input.setForm(
            newTransferObjectFormBuilder().withName("InputForm").build()
        );
        input.setTable(
            newTransferObjectTableBuilder()
                .withName("InputTable")
                .withColumns(
                    newDataColumnBuilder()
                        .withName("attr")
                        .withDataFeature(attrInput)
                        .build()
                )
                .build()
        );

        // B View and Table
        tb.setView(
            newTransferObjectViewBuilder()
                .withName("TBView")
                .withComponents(
                    newDataFieldBuilder()
                        .withName("attrName")
                        .withDataFeature(attrNameTB)
                        .build()
                )
                .build()
        );
        tb.setTable(
            newTransferObjectTableBuilder()
                .withName("TBTable")
                .withColumns(
                    newDataColumnBuilder()
                        .withName("attrName")
                        .withDataFeature(attrNameTB)
                        .build()
                )
                .build()
        );
        ta.setView(
            newTransferObjectViewBuilder()
                .withName("TAView")
                .withComponents(
                    newDataFieldBuilder()
                        .withName("attrName")
                        .withDataFeature(attrNameTA)
                        .build(),
                    newTabularReferenceFieldBuilder()
                        .withName("bs")
                        .withRelationFeature(tbs)
                        .withColumns(
                            newDataColumnBuilder()
                                .withName("attrName")
                                .withDataFeature(attrNameTB)
                                .build()
                        )
                        // TableOperations
                        .withTableOperations(
                            newTableOperationBuilder()
                                .withName("mappedAOperationTATable")
                                .withOperation(mappedAOperationTA)
                                .withOperationForm(mappedAOperationTAForm)
                                .withIsBulk(true)
                                .build(),
                            newTableOperationBuilder()
                                .withName("instanceAOperationTATable")
                                .withOperation(instanceAOperationTA)
                                .withOperationForm(instanceAOperationTAForm)
                                .withIsBulk(true)
                                .build(),
                            newTableOperationBuilder()
                                .withName("instanceAOperationWithInputTA")
                                .withOperation(instanceAOperationWithInputTA)
                                .withOperationForm(
                                    instanceAOperationWithInputTAForm
                                )
                                .withIsBulk(true)
                                .build(),
                            newTableOperationBuilder()
                                .withName("staticAOperationTATable")
                                .withOperation(staticAOperationTA)
                                .withOperationForm(staticAOperationTAForm)
                                .withIsBulk(true)
                                .build(),
                            newTableOperationBuilder()
                                .withName("mappedBOperationTBTable")
                                .withOperation(mappedBOperationTB)
                                .withOperationForm(mappedBOperationTBForm)
                                .withIsBulk(true)
                                .build(),
                            newTableOperationBuilder()
                                .withName("instanceBOperationTBTable")
                                .withOperation(instanceBOperationTB)
                                .withOperationForm(instanceBOperationTBForm)
                                .withIsBulk(true)
                                .build(),
                            newTableOperationBuilder()
                                .withName("instanceAOperationWithInputTB")
                                .withOperation(instanceBOperationWithInputTB)
                                .withOperationForm(
                                    instanceBOperationWithInputTBForm
                                )
                                .withIsBulk(true)
                                .build(),
                            newTableOperationBuilder()
                                .withName("staticBOperationTBTable")
                                .withOperation(staticBOperationTB)
                                .withOperationForm(staticBOperationTBForm)
                                .withIsBulk(true)
                                .build()
                        )
                        .build()
                )
                .build()
        );
        ta.setTable(
            newTransferObjectTableBuilder()
                .withName("TATable")
                .withColumns(
                    newDataColumnBuilder()
                        .withName("attrName")
                        .withDataFeature(attrNameTA)
                        .build()
                )
                .build()
        );

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(Arrays.asList(a, b, ta, tb, input, actor, str))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of(
                "TabularBulkTableOperationDoesntHaveInputAndOutput",
                "TabularBulkTableOperationDoesntHaveInputAndOutput",
                "TabularHasInstanceOrMappedBulkTableOperation",
                "TabularHasInstanceOrMappedBulkTableOperation"
            ),
            null
        );
    }
}
