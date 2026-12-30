package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newParameterBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.*;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorKind;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.ClaimType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.*;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.*;
import org.slf4j.Logger;

@Slf4j
public class EsmValidationUITest {

    private final String createdSourceModelName = "urn:esm.judo-meta-esm";
    private EsmModel esmModel;

    @BeforeEach
    void setUp() {
        esmModel = EsmModel.buildEsmModel()
            .uri(URI.createURI(createdSourceModelName))
            .build();
    }

    private void runEpsilon(
        Collection<String> expectedErrors,
        Collection<String> expectedWarnings
    ) throws Exception {
        try {
            log.debug("ESM diagnostics: {}", esmModel.getDiagnosticsAsString());
            Assertions.assertTrue(esmModel.isValid());
            try (
                BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)
            ) {
                EsmEpsilonValidator.validateEsm(
                    bufferedLog,
                    esmModel,
                    EsmEpsilonValidator.calculateEsmValidationScriptURI(),
                    expectedErrors,
                    expectedWarnings
                );
            }
        } catch (EvlScriptExecutionException ex) {
            log.error("EVL failed", ex);
            log.error(
                "\u001B[31m - expected errors: {}\u001B[0m",
                expectedErrors
            );
            log.error(
                "\u001B[31m - unexpected errors: {}\u001B[0m",
                ex.getUnexpectedErrors()
            );
            log.error(
                "\u001B[31m - errors not found: {}\u001B[0m",
                ex.getErrorsNotFound()
            );
            log.error(
                "\u001B[33m - expected warnings: {}\u001B[0m",
                expectedWarnings
            );
            log.error(
                "\u001B[33m - unexpected warnings: {}\u001B[0m",
                ex.getUnexpectedWarnings()
            );
            log.error(
                "\u001B[33m - warnings not found: {}\u001B[0m",
                ex.getWarningsNotFound()
            );
            throw ex;
        }
    }

    @Test
    void testForms() throws Exception {
        log.info("Testing constraint: DataFeatureInTableIsValid");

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

        OneWayRelationMember relation0 = newOneWayRelationMemberBuilder()
            .withName("relation0")
            .withTarget(parent)
            .build();
        relation0.setBinding(relation0);
        other.getRelations().add(relation0);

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

        DataColumn col = newDataColumnBuilder()
            .withName("dataCol")
            .withDataFeature(attribute3)
            .withLabel("attribute")
            .build();
        RelationColumn col2 = newRelationColumnBuilder()
            .withName("dataCol2")
            .withRelationFeature(relation3)
            .withDataFeatureOfRelationFeature(attribute0)
            .withLabel("relation 3")
            .build();
        RelationColumn col3 = newRelationColumnBuilder()
            .withName("dataCol3")
            .withRelationFeature(relation2)
            .withDataFeatureOfRelationFeature(attribute2)
            .withLabel("relation 2")
            .build();
        RelationColumn col4 = newRelationColumnBuilder()
            .withName("dataCol4")
            .withRelationFeature(relation2)
            .withDataFeatureOfRelationFeature(attribute2)
            .withLabel("relation 2")
            .build();

        RelationColumn col5 = newRelationColumnBuilder()
            .withName("dataCol5")
            .withRelationFeature(relation1)
            .withDataFeatureOfRelationFeature(attribute0)
            .withLabel("relation 1")
            .build();

        table.getColumns().addAll(List.of(col, col2, col3, col4, col5));

        DataColumn colOfParent = newDataColumnBuilder()
            .withName("dataCol")
            .withDataFeature(attribute0)
            .withLabel("attribute")
            .build();
        RelationColumn colOfParent2 = newRelationColumnBuilder()
            .withName("dataCol2")
            .withRelationFeature(relation0)
            .withDataFeatureOfRelationFeature(attribute1)
            .withLabel("relation 0")
            .build();

        TabularReferenceField refField = newTabularReferenceFieldBuilder()
            .withName("refField")
            .withLabel("refField")
            .withRelationFeature(relation3)
            .withColumns(colOfParent, colOfParent2)
            .build();

        TabularReferenceField refField2 = newTabularReferenceFieldBuilder()
            .withName("refField_2")
            .withLabel("refField")
            .withRelationFeature(relation2)
            .withColumns(colOfParent, colOfParent2)
            .build();

        TabularReferenceField refField3 = newTabularReferenceFieldBuilder()
            .withName("refField_3")
            .withLabel("refField")
            .withRelationFeature(relation3)
            .withColumns(colOfParent, colOfParent2)
            .build();

        group2.getComponents().addAll(List.of(refField, refField2));

        TransferObjectView viewOfOther = newTransferObjectViewBuilder()
            .withName("viewOfOther")
            .build();

        viewOfOther.getComponents().add(refField3);
        other.setView(viewOfOther);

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

        runEpsilon(
            ImmutableList.of(
                "OperationIsValid|Operation: operation3 of operation form M::entityType::form::opForm must belong to the root type: entityType",
                "DataFeatureInTableIsValid|Attribute: attribute3 of data column M::entityType::table::attribute3 must belong to the root type: entityType",
                "DataFeatureIsValid|Attribute: attribute3 of data field M::entityType::view::group1::dataField must belong to the root type: entityType",
                "RelationFeatureIsValid|Reference: relation3 of reference field M::entityType::view::group1::group2::refField must belong to the root type: entityType",
                "RelationFeatureInTableIsValid|Reference: relation3 of relation column M::entityType::table::relation3 must belong to the root type: entityType",
                "DataFeatureInTableReferenceIsValid|Attribute: attribute0 of data column M::other::viewOfOther::refField_3::attribute0 must belong to a reference of the root type: other",
                "RelationFeatureInTableReferenceIsValid|Reference: relation0 of relation column M::other::viewOfOther::refField_3::relation0 must belong to a reference of the root type: other",
                "DataFeatureOfRelationFeatureIsValid|'dataFeatureOfRelationFeature': M::other.attribute0 must belong to the type of the target of the 'relationFeature' M::parent",
                "DataFeatureOfRelationFeatureIsValid|'dataFeatureOfRelationFeature': M::entityType.attribute2 must belong to the type of the target of the 'relationFeature' M::other",
                "DataFeatureOfRelationFeatureIsValid|'dataFeatureOfRelationFeature': M::entityType.attribute2 must belong to the type of the target of the 'relationFeature' M::other",
                "NamedElementIsUniqueInItsContainer|Named element relation2 is not unique in its container",
                "NamedElementIsUniqueInItsContainer|Named element relation2 is not unique in its container",
                "RelationFeatureIsAggregatedOrComposition|Relation: relation3 must be an aggregation or composition relation in column M::entityType::table::relation3. Association relations are not allowed because they cause N+1 select problems on the frontend.",
                "RelationFeatureIsAggregatedOrComposition|Relation: relation1 must be an aggregation or composition relation in column M::entityType::table::relation1. Association relations are not allowed because they cause N+1 select problems on the frontend.",
                "RelationFeatureIsAggregatedOrComposition|Relation: relation0 must be an aggregation or composition relation in column M::other::viewOfOther::refField_3::relation0. Association relations are not allowed because they cause N+1 select problems on the frontend.",
                "RelationFeatureIsAggregatedOrComposition|Relation: relation2 must be an aggregation or composition relation in column M::entityType::table::relation2. Association relations are not allowed because they cause N+1 select problems on the frontend.",
                "RelationFeatureIsAggregatedOrComposition|Relation: relation2 must be an aggregation or composition relation in column M::entityType::table::relation2. Association relations are not allowed because they cause N+1 select problems on the frontend."
            ),
            ImmutableList.of(
                "AtLeastOneActorIsDefined|At least one Actor should be defined."
            )
        );
    }

    @Test
    void testRelationColumnValidations() throws Exception {
        log.info(
            "Testing constraints: RelationFeatureIsCollection, RelationFeatureIsAggregatedOrComposition, RelationColumnHasLabel"
        );

        StringType str = newStringTypeBuilder()
            .withName("str")
            .withMaxLength(256)
            .build();

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        DataMember targetAttr = newDataMemberBuilder()
            .withName("targetAttr")
            .withDataType(str)
            .withIdentifier(true)
            .build();
        targetAttr.setBinding(targetAttr);
        target.getAttributes().add(targetAttr);

        EntityType entity = newEntityTypeBuilder().withName("entity").build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        DataMember entityAttr = newDataMemberBuilder()
            .withName("entityAttr")
            .withDataType(str)
            .withIdentifier(true)
            .build();
        entityAttr.setBinding(entityAttr);
        entity.getAttributes().add(entityAttr);

        DataMember entityAttr2 = newDataMemberBuilder()
            .withName("entityAttr2")
            .withDataType(str)
            .build();
        entityAttr2.setBinding(entityAttr2);
        entity.getAttributes().add(entityAttr2);

        // Single-valued relation (upper=1) with AGGREGATION - triggers RelationFeatureIsCollection
        OneWayRelationMember singleValuedRelation =
            newOneWayRelationMemberBuilder()
                .withName("singleValued")
                .withTarget(target)
                .withUpper(1)
                .withRelationKind(RelationKind.AGGREGATION)
                .build();
        singleValuedRelation.setBinding(singleValuedRelation);
        entity.getRelations().add(singleValuedRelation);

        // Multi-valued relation (upper=-1) with ASSOCIATION - triggers RelationFeatureIsAggregated
        OneWayRelationMember associationRelation =
            newOneWayRelationMemberBuilder()
                .withName("association")
                .withTarget(target)
                .withUpper(-1)
                .withRelationKind(RelationKind.ASSOCIATION)
                .build();
        associationRelation.setBinding(associationRelation);
        entity.getRelations().add(associationRelation);

        // Multi-valued relation (upper=-1) with AGGREGATION - valid relation for RelationColumn (no errors)
        OneWayRelationMember validRelation =
            newOneWayRelationMemberBuilder()
                .withName("validRelation")
                .withTarget(target)
                .withUpper(-1)
                .withRelationKind(RelationKind.AGGREGATION)
                .build();
        validRelation.setBinding(validRelation);
        entity.getRelations().add(validRelation);

        TransferObjectTable table = newTransferObjectTableBuilder()
            .withName("table")
            .build();
        entity.setTable(table);

        // RelationColumn with single-valued relation - triggers RelationFeatureIsCollection
        RelationColumn colSingleValued = newRelationColumnBuilder()
            .withName("singleValued")
            .withRelationFeature(singleValuedRelation)
            .withDataFeatureOfRelationFeature(targetAttr)
            .withLabel("single valued")
            .build();

        // RelationColumn with association relation - triggers RelationFeatureIsAggregatedOrComposition
        RelationColumn colAssociation = newRelationColumnBuilder()
            .withName("association")
            .withRelationFeature(associationRelation)
            .withDataFeatureOfRelationFeature(targetAttr)
            .withLabel("association")
            .build();

        // DataColumn without label - triggers DataColumnHasLabel critique
        DataColumn colNoLabel = newDataColumnBuilder()
            .withName("entityAttr2")
            .withDataFeature(entityAttr2)
            .build();

        // RelationColumn without label - triggers RelationColumnHasLabel critique
        RelationColumn colRelNoLabel = newRelationColumnBuilder()
            .withName("validRelation")
            .withRelationFeature(validRelation)
            .withDataFeatureOfRelationFeature(targetAttr)
            .build();

        table
            .getColumns()
            .addAll(
                List.of(
                    colSingleValued,
                    colAssociation,
                    colNoLabel,
                    colRelNoLabel
                )
            );

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(entity, target, str))
            .build();

        esmModel.addContent(m);

        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(
                EsmUtils.getNamespaceElementFQName(r.getTarget())
            );
        });

        runEpsilon(
            ImmutableList.of(
                "RelationFeatureIsCollection|Relation: singleValued must be a collection (upper > 1) to display as tags in column M::entity::table::singleValued",
                "RelationFeatureIsAggregatedOrComposition|Relation: association must be an aggregation or composition relation in column M::entity::table::association. Association relations are not allowed because they cause N+1 select problems on the frontend."
            ),
            ImmutableList.of(
                "AtLeastOneActorIsDefined|At least one Actor should be defined.",
                "DataColumnHasLabel|Data column should have a label defined (M::entity::table::entityAttr2)",
                "RelationColumnHasLabel|Relation column should have a label defined (M::entity::table::validRelation)"
            )
        );
    }

    @Test
    void testWidgets() throws Exception {
        log.info(
            "Testing constraint: DataFeatureIsMappedToOneDataField, OperationIsMappedToOneOperationForm, RelationFeatureIsMappedToOneReferenceField"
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
        useEntityType(e1).withMappedEntity(e1).build();
        final EntityType e2 = newEntityTypeBuilder()
            .withName(ENTITY_TYPE_NAME_2)
            .withCreateable(false)
            .withUpdateable(false)
            .withDeleteable(false)
            .build();
        useEntityType(e2).withMappedEntity(e2).build();

        Operation op1 = newOperationBuilder()
            .withName("operation1")
            .withBinding("")
            .withOperationType(OperationType.STATIC)
            .withCustomImplementation(false)
            .withBody("//todo")
            .build();
        useEntityType(e1).withOperations(op1).build();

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
        useEntityType(e1).withRelations(relation1).build();

        DataMember attribute1 = newDataMemberBuilder()
            .withName("attribute1")
            .withMemberType(MemberType.STORED)
            .withDataType(str)
            .withIdentifier(true)
            .build();
        attribute1.setBinding(attribute1);
        useEntityType(e1).withAttributes(attribute1).build();

        DataMember attribute = newDataMemberBuilder()
            .withName("attribute")
            .withMemberType(MemberType.STORED)
            .withDataType(str)
            .withIdentifier(true)
            .build();
        attribute.setBinding(attribute);
        useEntityType(e2).withAttributes(attribute).build();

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
        useEntityType(e1).withForm(form).build();

        final Model model = newModelBuilder()
            .withName(MODEL_NAME)
            .withElements(e1, e2, str)
            .build();

        esmModel.addContent(model);

        runEpsilon(
            ImmutableList.of(
                "WidgetNameIsUniqueInContainer|Widget attribute1Field name is not unique in container: Model::E1::E1Form.",
                "WidgetNameIsUniqueInContainer|Widget operation1 name is not unique in container: Model::E1::E1Form.",
                "WidgetNameIsUniqueInContainer|Widget relation1 name is not unique in container: Model::E1::E1Form."
            ),
            null
        );
    }

    @Test
    void testConfirmationTypeAndEnabledBy() throws Exception {
        log.info(
            "Testing constraint: ConfirmationConditionIsSet, ConfirmationConditionIsValid, ConfirmationConditionIsBooleanType, ConfirmationMessageIsSetForConditional, ConfirmationMessageIsSetForMandatory, EnabledByIsValid, EnabledByIsBooleanType"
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
        useEntityType(e1).withMappedEntity(e1).build();
        final EntityType e2 = newEntityTypeBuilder()
            .withName(ENTITY_TYPE_NAME_2)
            .build();
        useEntityType(e2).withMappedEntity(e2).build();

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
        useEntityType(e1).withOperations(op1, op2, op3, op4, op5).build();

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
        useEntityType(e1).withRelations(relation1).build();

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
        useEntityType(e1).withAttributes(attribute1, boolAttribute).build();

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
        useEntityType(e2).withAttributes(attribute2, boolAttribute2).build();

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
        useEntityType(e1).withView(view).build();

        final Model model = newModelBuilder()
            .withName(MODEL_NAME)
            .withElements(e1, e2, str, booleanType)
            .build();

        esmModel.addContent(model);

        runEpsilon(
            ImmutableList.of(
                "ConfirmationConditionIsSet|Confirmation condition must be set, because confirmation type is CONDITIONAL (operation: E1.operation1 of operation form: Model::E1::E1View::operation1)",
                "ConfirmationConditionIsBooleanType|Confirmation condition must be a boolean attribute of the root type (operation: E1.operation4 of operation form: Model::E1::E1View::operation4)",
                "ConfirmationMessageIsSetForConditional|Confirmation message must be set, because confirmation type is CONDITIONAL (operation: E1.operation1 of operation form: Model::E1::E1View::operation1)",
                "ConfirmationConditionIsValid|Confirmation condition must be an attribute of the root type (operation: E1.operation4 of operation form: Model::E1::E1View::operation4)",
                "ConfirmationConditionIsValid|Confirmation condition must be an attribute of the root type (operation: E1.operation3 of operation form: Model::E1::E1View::operation3)",
                "ConfirmationMessageIsSetForMandatory|Confirmation message must be set, because confirmation type is MANDATORY (operation: E1.operation5 of operation form: Model::E1::E1View::operation5)",
                "ConfirmationConditionIsBooleanType|Confirmation condition must be a boolean attribute of the root type (operation: E1.operation2 of operation form: Model::E1::E1View::operation2)",
                "EnabledByIsValid|Enabled By condition must be an attribute of the root type: E1 (component: Model::E1::E1View::attributeField)",
                "EnabledByIsBooleanType|Enabled By condition must be a boolean attribute of the root type: E1 (component: Model::E1::E1View::relation1)",
                "EnabledByIsBooleanType|Enabled By condition must be a boolean attribute of the root type: E1 (component: Model::E1::E1View::attributeField)",
                "EnabledByIsValid|Enabled By condition must be an attribute of the root type: E1 (component: Model::E1::E1View::enablerField)"
            ),
            null
        );
    }

    @Test
    void testExposedTransferObjectTableHasColumns() throws Exception {
        log.info("Testing constraints: ExposedTransferObjectTableHasColumns");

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
        useEntityType(entity)
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .withAttributes(name)
            .build();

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
        runEpsilon(
            ImmutableList.of(
                "ExposedTransferObjectTableHasColumns|Columns are not defined for the viewable table of object. (actor.objects)"
            ),
            null
        );
    }

    @Test
    void testPinnedColumnHasWidth() throws Exception {
        log.info("Testing constraint: PinnedColumnHasWidth");

        StringType str = newStringTypeBuilder().withName("string").withMaxLength(256).build();
        DataMember left = newDataMemberBuilder().withName("left").withDataType(str).withMemberType(MemberType.STORED).build();
        useDataMember(left).withBinding(left).build();
        DataMember right = newDataMemberBuilder().withName("right").withDataType(str).withMemberType(MemberType.STORED).build();
        useDataMember(right).withBinding(right).build();
        DataMember plain = newDataMemberBuilder().withName("plain").withDataType(str).withMemberType(MemberType.STORED).build();
        useDataMember(plain).withBinding(plain).build();

        final EntityType entity = newEntityTypeBuilder().withName("entity").build();
        useEntityType(entity)
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .withAttributes(left, right, plain)
            .withTable(
                newTransferObjectTableBuilder()
                    .withName("table")
                    .withColumns(
                        newDataColumnBuilder().withLabel("left").withDataFeature(left)
                            .withPinned(ColumnPin.LEFT).withWidth("200").build(),
                        newDataColumnBuilder().withLabel("right").withDataFeature(right)
                            .withPinned(ColumnPin.RIGHT).build(),
                        newDataColumnBuilder().withLabel("plain").withDataFeature(plain).build()
                    )
                    .build()
            )
            .build();

        final Model model = newModelBuilder()
            .withName("M")
            .withElements(Arrays.asList(entity, str))
            .build();

        esmModel.addContent(model);
        runEpsilon(
            ImmutableList.of(
                "PinnedColumnHasWidth|Pinned column M::entity::table::right must have a width."
            ),
            null
        );
    }

    @Test
    void testOperationInputTargetHasTableOrTableColumns() throws Exception {
        log.info(
            "Testing constraints: MappedInputTargetTableIsDefined, MappedInputTargetHasAttributes, MappedInputTargetTableHasColumn"
        );

        // Mapped entity without table
        EntityType entity1 = newEntityTypeBuilder().withName("entity1").build();
        useEntityType(entity1)
            .withMapping(newMappingBuilder().withTarget(entity1).build())
            .withForm(
                newTransferObjectFormBuilder().withName("entity1Form").build()
            )
            .build();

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

        // Mapped entity with table withoutAttribute
        EntityType entity2 = newEntityTypeBuilder().withName("entity2").build();
        useEntityType(entity2)
            .withMapping(newMappingBuilder().withTarget(entity2).build())
            .withTable(
                newTransferObjectTableBuilder()
                    .withName("entity2Table")
                    .withLabel("entity2Table")
                    .build()
            )
            .build();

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

        // Mapped entity with table withAttributes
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
        useEntityType(entity3)
            .withMapping(newMappingBuilder().withTarget(entity3).build())
            .withAttributes(name)
            .withTable(
                newTransferObjectTableBuilder()
                    .withName("entity3Table")
                    .withLabel("entity3Table")
                    .build()
            )
            .build();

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
        useEntityType(entityWithOperations)
            .withMapping(
                newMappingBuilder().withTarget(entityWithOperations).build()
            )
            .withView(
                newTransferObjectViewBuilder()
                    .withName("entityWithOperationsView")
                    .withLabel("entityWithOperationsView")
                    .withComponents(opForm1, opForm2, opForm3)
                    .build()
            )
            .withOperations(operation1, operation2, operation3)
            .build();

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
        runEpsilon(
            ImmutableList.of(
                "MappedInputTargetTableIsDefined|Mapped input of operation: entityWithOperations.operation1 should have a table defined.",
                "MappedInputTargetTableHasColumn|Columns are not defined for mapped input target's table: entityWithOperations.operation3",
                "MappedInputTargetHasAttributes|Attributes are not defined for mapped input target: entityWithOperations.operation2"
            ),
            null
        );
    }

    @Test
    void testEmptyTables() throws Exception {
        log.info(
            "Testing constraints: ExposedTableTargetHasAttributes, MappedInputTargetHasAttributes, ExposedTableTargetHasAttributes"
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

        runEpsilon(
            ImmutableList.of(
                "ExposedTableTargetHasAttributes|Columns are not defined for the viewable table of E1",
                "ExposedTableTargetHasAttributes|Columns are not defined for viewable table: E1.e2s"
            ),
            null
        );
    }

    @Test
    void testTitleAttributeIsSet() throws Exception {
        log.info(
            "Testing constraints: TitleAttributeIsSetWhenTitleFromIsAttribute"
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
        useEntityType(entity)
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .withAttributes(name)
            .build();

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
        runEpsilon(
            ImmutableList.of(
                "ExposedTransferObjectTableHasColumns|Columns are not defined for the viewable table of object. (actor.objects)",
                "TitleAttributeIsSetWhenTitleFromIsAttribute|The Title Attribute has to be set for model::object::view"
            ),
            null
        );
    }

    // OperationTable Validations

    // TransferObjectTable contains non-static table operations
    // TransferObjectTable contains static row action

    @Test
    void testTransferObjectTableContainsNotAcceptableTableOperations()
        throws Exception {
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
        useEntityType(a)
            .withMapping(newMappingBuilder().withTarget(a).build())
            .withAttributes(attrNameA)
            .withOperations(operationA)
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
        runEpsilon(
            ImmutableList.of(
                "TransferObjectTableHasStaticTableOperation|In table \"TATable\", the operation \"mappedAOperation\" must be STATIC.",
                "TransferObjectTableHasStaticTableOperation|In table \"TATable\", the operation \"instanceAOperation\" must be STATIC.",
                "TabularHasInstanceOrMappedRowOperation|For the tabular \"TATable\", the row operation \"staticAOperationForRow\" must be of type INSTANCE or MAPPED."
            ),
            null
        );
    }

    @Test
    void testTransferObjectTableContainsNotAcceptableBULKTableOperations()
        throws Exception {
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
        useEntityType(a)
            .withMapping(newMappingBuilder().withTarget(a).build())
            .withAttributes(attrNameA)
            .withOperations(operationA)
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
        runEpsilon(
            ImmutableList.of(
                "TabularBulkTableOperationDoesntHaveInputAndOutput|For the tabular \"TATable\", the BULK table operation \"instanceAOperationWithInput\" should not have input or output parameter.",
                "TabularHasInstanceOrMappedBulkTableOperation|For the tabular \"TATable\", the BULK table operation \"staticAOperation\" must be of type INSTANCE or MAPPED."
            ),
            null
        );
    }

    @Test
    void testTabularReferenceFieldContainsNotAcceptableTableOperations()
        throws Exception {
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
        useEntityType(b)
            .withMapping(newMappingBuilder().withTarget(b).build())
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
        useEntityType(a)
            .withMapping(newMappingBuilder().withTarget(a).build())
            .withAttributes(attrNameA)
            .withRelations(bs)
            .withOperations(operationA)
            .build();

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
            .withMapping(newMappingBuilder().withTarget(b).build()) // <<mapping>>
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
        runEpsilon(
            ImmutableList.of(
                "TabularHasInstanceOrMappedRowOperation|For the tabular \"bs\", the row operation \"staticAOperationForRow\" must be of type INSTANCE or MAPPED.",
                "TabularHasInstanceOrMappedRowOperation|For the tabular \"bs\", the row operation \"staticBOperationForRow\" must be of type INSTANCE or MAPPED."
            ),
            null
        );
    }

    @Test
    void testTabularReferenceFieldContainsNotAcceptableBULKTableOperations()
        throws Exception {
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
        useEntityType(b)
            .withMapping(newMappingBuilder().withTarget(b).build())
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
        useEntityType(a)
            .withMapping(newMappingBuilder().withTarget(a).build())
            .withAttributes(attrNameA)
            .withRelations(bs)
            .withOperations(operationA)
            .build();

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
            .withMapping(newMappingBuilder().withTarget(b).build()) // <<mapping>>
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
        runEpsilon(
            ImmutableList.of(
                "TabularBulkTableOperationDoesntHaveInputAndOutput|For the tabular \"bs\", the BULK table operation \"instanceAOperationWithInput\" should not have input or output parameter.",
                "TabularBulkTableOperationDoesntHaveInputAndOutput|For the tabular \"bs\", the BULK table operation \"instanceBOperationWithInput\" should not have input or output parameter.",
                "TabularHasInstanceOrMappedBulkTableOperation|For the tabular \"bs\", the BULK table operation \"staticAOperation\" must be of type INSTANCE or MAPPED.",
                "TabularHasInstanceOrMappedBulkTableOperation|For the tabular \"bs\", the BULK table operation \"staticBOperation\" must be of type INSTANCE or MAPPED."
            ),
            null
        );
    }

    @Test
    void testOnlyOneFloatingActionButtonPerPageOrForm() throws Exception {
        log.info(
            "Testing constraint: OnlyOneFloatingActionButtonPerPageOrForm"
        );

        StringType str = newStringTypeBuilder()
            .withName("String")
            .withMaxLength(124)
            .build();

        DataMember attrName = newDataMemberBuilder()
            .withName("attrName")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .build();
        Operation operation1 = newOperationBuilder()
            .withName("operation1")
            .withOperationType(OperationType.INSTANCE)
            .withBody("// no body")
            .withBinding("")
            .build();
        Operation operation2 = newOperationBuilder()
            .withName("operation2")
            .withOperationType(OperationType.INSTANCE)
            .withBody("// no body")
            .withBinding("")
            .build();

        EntityType entity = newEntityTypeBuilder()
            .withName("Entity")
            .withAttributes(attrName)
            .withOperations(operation1, operation2)
            .build();
        useEntityType(entity)
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();

        OperationForm opForm1 = newOperationFormBuilder()
            .withName(operation1.getName())
            .withOperation(operation1.getName())
            .withLabel("Op1")
            .build();
        OperationForm opForm2 = newOperationFormBuilder()
            .withName(operation2.getName())
            .withOperation(operation2.getName())
            .withLabel("Op2")
            .build();

        ActionGroup actionGroup1 = newActionGroupBuilder()
            .withName("actionGroup1")
            .withLabel("Actions 1")
            .withIsFloatingActionButton(true)
            .withActions(opForm1)
            .build();

        ActionGroup actionGroup2 = newActionGroupBuilder()
            .withName("actionGroup2")
            .withLabel("Actions 2")
            .withIsFloatingActionButton(true)
            .withActions(opForm2)
            .build();

        Group group = newGroupBuilder()
            .withName("group")
            .withLabel("Group")
            .withComponents(actionGroup2)
            .build();

        entity.setView(
            newTransferObjectViewBuilder()
                .withName("EntityView")
                .withComponents(
                    newDataFieldBuilder()
                        .withName("attrName")
                        .withDataFeature(attrName)
                        .build(),
                    actionGroup1,
                    group
                )
                .build()
        );

        ActorType actor = newActorTypeBuilder()
            .withName("Actor")
            .withKind(ActorKind.HUMAN)
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(Arrays.asList(entity, actor, str))
            .build();

        esmModel.addContent(model);
        runEpsilon(
            ImmutableList.of(
                "OnlyOneFloatingActionButtonPerPageOrForm|Only one ActionGroup can have isFloatingActionButton set per page/form. (Model::Entity::EntityView::actionGroup1)",
                "OnlyOneFloatingActionButtonPerPageOrForm|Only one ActionGroup can have isFloatingActionButton set per page/form. (Model::Entity::EntityView::group::actionGroup2)"
            ),
            null
        );
    }

    @Test
    void testOperationMustBeStaticInForm() throws Exception {
        log.info("Testing constraint: OperationMustBeStaticInForm");

        StringType str = newStringTypeBuilder()
            .withName("String")
            .withMaxLength(124)
            .build();

        DataMember attrName = newDataMemberBuilder()
            .withName("attrName")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .build();

        // Instance operation - should NOT be allowed in TransferObjectForm
        Operation instanceOperation = newOperationBuilder()
            .withName("instanceOperation")
            .withOperationType(OperationType.INSTANCE)
            .withBody("// no body")
            .withBinding("")
            .build();

        // Static operation - should be allowed in TransferObjectForm
        Operation staticOperation = newOperationBuilder()
            .withName("staticOperation")
            .withOperationType(OperationType.STATIC)
            .withBody("// no body")
            .withBinding("")
            .build();

        EntityType entity = newEntityTypeBuilder()
            .withName("Entity")
            .withAttributes(attrName)
            .withOperations(instanceOperation, staticOperation)
            .build();
        useEntityType(entity)
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();

        // OperationForm with instance operation in TransferObjectForm - should fail validation
        OperationForm opFormInstance = newOperationFormBuilder()
            .withName("opFormInstance")
            .withOperation(instanceOperation.getName())
            .withLabel("Instance Op")
            .build();

        // OperationForm with static operation in TransferObjectForm - should pass validation
        OperationForm opFormStatic = newOperationFormBuilder()
            .withName("opFormStatic")
            .withOperation(staticOperation.getName())
            .withLabel("Static Op")
            .build();

        // OperationForm with instance operation in TransferObjectView - should pass validation
        OperationForm opFormInstanceInView = newOperationFormBuilder()
            .withName("opFormInstanceInView")
            .withOperation(instanceOperation.getName())
            .withLabel("Instance Op In View")
            .build();

        entity.setForm(
            newTransferObjectFormBuilder()
                .withName("EntityForm")
                .withComponents(
                    newDataFieldBuilder()
                        .withName("attrName")
                        .withDataFeature(attrName)
                        .build(),
                    opFormInstance,
                    opFormStatic
                )
                .build()
        );

        entity.setView(
            newTransferObjectViewBuilder()
                .withName("EntityView")
                .withComponents(
                    newDataFieldBuilder()
                        .withName("attrNameView")
                        .withDataFeature(attrName)
                        .build(),
                    opFormInstanceInView
                )
                .build()
        );

        ActorType actor = newActorTypeBuilder()
            .withName("Actor")
            .withKind(ActorKind.HUMAN)
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(Arrays.asList(entity, actor, str))
            .build();

        esmModel.addContent(model);

        runEpsilon(
            ImmutableList.of(
                "OperationMustBeStaticInForm|Operation: instanceOperation of operation form Model::Entity::EntityForm::opFormInstance must be a static operation when used in a TransferObjectForm"
            ),
            null
        );
    }

    @Test
    void testActionButtonOnViewMustBeVirtual() throws Exception {
        log.info("Testing constraint: ActionButtonOnViewMustBeVirtual");

        StringType str = newStringTypeBuilder()
            .withName("String")
            .withMaxLength(124)
            .build();

        DataMember attrName = newDataMemberBuilder()
            .withName("attrName")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .build();

        EntityType entity = newEntityTypeBuilder()
            .withName("Entity")
            .withAttributes(attrName)
            .build();
        useEntityType(entity)
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();

        ActionButton virtualButton = newActionButtonBuilder()
            .withName("virtualBtn")
            .withLabel("Virtual")
            .withAction(Action.VIRTUAL)
            .build();

        ActionButton submitButton = newActionButtonBuilder()
            .withName("submitBtn")
            .withLabel("Submit")
            .withAction(Action.SUBMIT)
            .build();

        entity.setView(
            newTransferObjectViewBuilder()
                .withName("EntityView")
                .withComponents(
                    newDataFieldBuilder()
                        .withName("attrName")
                        .withDataFeature(attrName)
                        .build(),
                    virtualButton,
                    submitButton
                )
                .build()
        );

        ActorType actor = newActorTypeBuilder()
            .withName("Actor")
            .withKind(ActorKind.HUMAN)
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(Arrays.asList(entity, actor, str))
            .build();

        esmModel.addContent(model);
        runEpsilon(
            ImmutableList.of(
                "ActionButtonOnViewMustBeVirtual|Action button on a view page must have action type VIRTUAL. (Model::Entity::EntityView::submitBtn)"
            ),
            null
        );
    }

    @Test
    void testHiddenByAndRequiredByValidation() throws Exception {
        log.info(
            "Testing constraints: HiddenByIsValid, HiddenByIsBooleanType, RequiredByIsValid, RequiredByIsBooleanType"
        );

        StringType str = newStringTypeBuilder()
            .withName("string")
            .withMaxLength(8)
            .build();
        BooleanType booleanType = newBooleanTypeBuilder()
            .withName("bool")
            .build();

        final EntityType e1 = newEntityTypeBuilder()
            .withName("E1")
            .build();
        useEntityType(e1).withMappedEntity(e1).build();

        final EntityType e2 = newEntityTypeBuilder()
            .withName("E2")
            .build();
        useEntityType(e2).withMappedEntity(e2).build();

        DataMember boolAttr = newDataMemberBuilder()
            .withName("flag")
            .withMemberType(MemberType.STORED)
            .withDataType(booleanType)
            .build();
        boolAttr.setBinding(boolAttr);
        DataMember strAttr = newDataMemberBuilder()
            .withName("name")
            .withMemberType(MemberType.STORED)
            .withDataType(str)
            .withIdentifier(true)
            .build();
        strAttr.setBinding(strAttr);
        useEntityType(e1).withAttributes(strAttr, boolAttr).build();

        DataMember e2Attr = newDataMemberBuilder()
            .withName("otherAttr")
            .withMemberType(MemberType.STORED)
            .withDataType(booleanType)
            .build();
        e2Attr.setBinding(e2Attr);
        DataMember e2Id = newDataMemberBuilder()
            .withName("id")
            .withMemberType(MemberType.STORED)
            .withDataType(str)
            .withIdentifier(true)
            .build();
        e2Id.setBinding(e2Id);
        useEntityType(e2).withAttributes(e2Id, e2Attr).build();

        // DataField with hiddenBy pointing to wrong type (string, not boolean)
        DataField fieldHiddenByWrongType = newDataFieldBuilder()
            .withName("nameField")
            .withDataFeature(strAttr)
            .withHiddenBy(strAttr)
            .build();

        // DataField with hiddenBy pointing to attribute from wrong entity
        DataField fieldHiddenByWrongPlace = newDataFieldBuilder()
            .withName("flagField")
            .withDataFeature(boolAttr)
            .withHiddenBy(e2Attr)
            .build();

        // DataField with requiredBy pointing to wrong type (string, not boolean)
        DataField fieldRequiredByWrongType = newDataFieldBuilder()
            .withName("nameField2")
            .withDataFeature(strAttr)
            .withRequiredBy(strAttr)
            .build();

        // DataField with requiredBy pointing to attribute from wrong entity
        DataField fieldRequiredByWrongPlace = newDataFieldBuilder()
            .withName("flagField2")
            .withDataFeature(boolAttr)
            .withRequiredBy(e2Attr)
            .build();

        TransferObjectView view = newTransferObjectViewBuilder()
            .withName("E1View")
            .withFrame(false)
            .withComponents(
                fieldHiddenByWrongType,
                fieldHiddenByWrongPlace,
                fieldRequiredByWrongType,
                fieldRequiredByWrongPlace
            )
            .build();
        useEntityType(e1).withView(view).build();

        final Model model = newModelBuilder()
            .withName("Model")
            .withElements(e1, e2, str, booleanType)
            .build();

        esmModel.addContent(model);

        runEpsilon(
            ImmutableList.of(
                "HiddenByIsBooleanType|Hidden By condition must be a boolean attribute of the root type: E1 (component: Model::E1::E1View::nameField)",
                "HiddenByIsValid|Hidden By condition must be an attribute of the root type: E1 (component: Model::E1::E1View::flagField)",
                "RequiredByIsBooleanType|Required By condition must be a boolean attribute of the root type: E1 (component: Model::E1::E1View::nameField2)",
                "RequiredByIsValid|Required By condition must be an attribute of the root type: E1 (component: Model::E1::E1View::flagField2)"
            ),
            null
        );
    }

    @Test
    void testMenuItemAccessValidation() throws Exception {
        log.info(
            "Testing constraints: MenuItemAccessHasAccess, MenuItemAccessAccessHasTarget"
        );

        StringType str = newStringTypeBuilder()
            .withName("str")
            .withMaxLength(256)
            .build();

        final EntityType entity = newEntityTypeBuilder()
            .withName("entity")
            .build();
        useEntityType(entity)
            .withMapping(newMappingBuilder().withTarget(entity).build())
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

        // MenuItemAccess without access reference (not hidden, so triggers MenuItemAccessHasAccess)
        hu.blackbelt.judo.meta.esm.ui.MenuItemAccess menuItemNoAccess = newMenuItemAccessBuilder()
            .withName("menuNoAccess")
            .withHidden(false)
            .withLabel("No Access")
            .build();

        ActorType actor = newActorTypeBuilder()
            .withName("actor")
            .withPrincipal(ap)
            .withAnonymous(true)
            .withClaims(newClaimBuilder().withClaimType(ClaimType.EMAIL).withAttribute(emailMapping).build())
            .withMenuItems(menuItemNoAccess)
            .build();
        useTransferObjectType(ap)
            .withActorType(actor)
            .build();

        final Model model = newModelBuilder()
            .withName("model")
            .withElements(Arrays.asList(entity, ap, actor, str))
            .build();

        esmModel.addContent(model);
        runEpsilon(
            ImmutableList.of(
                "MenuItemAccessHasAccess|MenuItemAccess: menuNoAccess must have an access reference defined."
            ),
            null
        );
    }

}
