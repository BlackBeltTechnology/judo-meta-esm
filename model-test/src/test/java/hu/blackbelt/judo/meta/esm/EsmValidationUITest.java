package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newAccessBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newActorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newClaimBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newDataMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newGeneralizationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newMappingBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newOneWayRelationMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newTransferObjectTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.useDataMember;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.useEntityType;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.useTransferObjectType;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newBooleanTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newDataColumnBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newDataFieldBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newGroupBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newOperationFormBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTabularReferenceFieldBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectFormBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectTableBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectViewBuilder;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.ui.*;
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
import hu.blackbelt.judo.meta.esm.accesspoint.AccessType;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorKind;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.ClaimType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RangeType;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.StringType;

public class EsmValidationUITest {

    private static final Logger logger = LoggerFactory.getLogger(EsmValidationUITest.class);
    private final String createdSourceModelName = "urn:esm.judo-meta-esm";
    // private ExecutionContext executionContext;
    // EsmModelResourceSupport esmModelSupport;
    private EsmModel esmModel;
    private Log log = new Slf4jLog();
    private EsmUtils esmUtils;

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
    void testForms() throws Exception {
        log.info("Testing constraint: DataFeatureInTableIsValid");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

        EntityType other = newEntityTypeBuilder().withName("other").build();
        other.setMapping(newMappingBuilder().withTarget(other).build());
        
        DataMember attribute0 = newDataMemberBuilder().withName("attribute0").withDataType(str).withIdentifier(true).build();
        attribute0.setBinding(attribute0);
        other.getAttributes().add(attribute0);

        EntityType parent = newEntityTypeBuilder().withName("parent").build();
        parent.setMapping(newMappingBuilder().withTarget(parent).build());

        EntityType entityType = newEntityTypeBuilder().withName("entityType")
                .withGeneralizations(newGeneralizationBuilder().withTarget(parent)).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        DataMember attribute1 = newDataMemberBuilder().withName("attribute1").withDataType(str).withIdentifier(true).build();
        attribute1.setBinding(attribute1);
        parent.getAttributes().add(attribute1);

        OneWayRelationMember relation1 = newOneWayRelationMemberBuilder().withName("relation1").withTarget(other)
                .build();
        relation1.setBinding(relation1);
        parent.getRelations().add(relation1);

        DataMember attribute2 = newDataMemberBuilder().withName("attribute2").withDataType(str).build();
        attribute2.setBinding(attribute2);
        entityType.getAttributes().add(attribute2);

        OneWayRelationMember relation2 = newOneWayRelationMemberBuilder().withName("relation2").withTarget(other)
                .build();
        relation2.setBinding(relation2);
        entityType.getRelations().add(relation2);

        DataMember attribute3 = newDataMemberBuilder().withName("attribute3").withDataType(str).build();
        attribute3.setBinding(attribute3);
        other.getAttributes().add(attribute3);

        OneWayRelationMember relation3 = newOneWayRelationMemberBuilder().withName("relation3").withTarget(parent)
                .build();
        relation3.setBinding(relation3);
        other.getRelations().add(relation3);

        Operation operation1 = newOperationBuilder().withName("operation1").withOperationType(OperationType.INSTANCE)
                .withCustomImplementation(false).withBinding("").withBody("// to do").build();

        Operation operation2 = newOperationBuilder().withName("operation2").withOperationType(OperationType.INSTANCE)
                .withCustomImplementation(false).withBinding("").withBody("// to do").build();

        entityType.getOperations().addAll(ImmutableList.of(operation1, operation2));

        Operation operation3 = newOperationBuilder().withName("operation3").withOperationType(OperationType.INSTANCE)
                .withCustomImplementation(false).withBinding("").withBody("// to do").build();

        Operation operation4 = newOperationBuilder().withName("operation4").withOperationType(OperationType.INSTANCE)
                .withCustomImplementation(false).withBinding("").withBody("// to do").build();

        other.getOperations().addAll(ImmutableList.of(operation3, operation4));

        TransferObjectTable table = newTransferObjectTableBuilder().withName("table").build();
        TransferObjectView view = newTransferObjectViewBuilder().withName("view").build();
        TransferObjectForm form = newTransferObjectFormBuilder().withName("form").build();

        entityType.setForm(form);
        entityType.setTable(table);
        entityType.setView(view);

        Group group1 = newGroupBuilder().withName("group1").withFrame(false).build();
        Group group2 = newGroupBuilder().withName("group2").withFrame(false).build();

        view.getComponents().add(group1);
        group1.getComponents().add(group2);

        OperationForm opForm = newOperationFormBuilder().withName("opForm").withOperation("operation3").build();
        form.getComponents().add(opForm);

        DataField dataField = newDataFieldBuilder().withName("dataField").withDataFeature(attribute3).build();
        group1.getComponents().add(dataField);

        TabularReferenceField refField = newTabularReferenceFieldBuilder().withName("refField")
                .withRelationFeature(relation3).build();
        group2.getComponents().add(refField);

        DataColumn col = newDataColumnBuilder().withName("dataCol").withDataFeature(attribute3).build();
        table.getColumns().add(col);

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, parent, str, other))
                .build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of(
                "OperationIsValid|Operation: operation3 of operation form M::entityType::form::operation3 must belong to the root type: entityType",
                "DataFeatureInTableIsValid|Attribute: attribute3 of data column M::entityType::table::attribute3 must belong to the root type: entityType",
                "DataFeatureIsValid|Attribute: attribute3 of data field M::entityType::view::group1::attribute3 must belong to the root type: entityType",
                "RelationFeatureIsValid|Reference: relation3 of reference field M::entityType::view::group1::group2::relation3 must belong to the root type: entityType"),
                ImmutableList.of(
                        "RelationFeatureTargetShouldHaveTableIfTargetDefinedTabular|Relation feature of target defined tabular: relation3 should reference a transfer object type with table.",
                        "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    @Test
    void testWidgets() throws Exception {
        log.info("Testing constraint: DataFeatureIsMappedToOneDataField, OperationIsMappedToOneOperationForm, RelationFeatureIsMappedToOneReferenceField");
        
        StringType str = newStringTypeBuilder().withName("string").withMaxLength(8).build();
        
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
        
        Operation op1 = newOperationBuilder().withName("operation1").withBinding("").withOperationType(OperationType.INSTANCE).withCustomImplementation(false)
                .withBody("//todo").build();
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
        
        TabularReferenceField tabular1 = newTabularReferenceFieldBuilder().withName(relation1.getName())
                .withLabel(relation1.getName().toUpperCase()).withRelationFeature(relation1).withCol(12)
                .withColumns(newDataColumnBuilder().withName(attribute.getName())
                    .withVisible(true).withDataFeature(attribute).build())
                .withTargetDefinedTabular(false).build();
        TabularReferenceField tabular2 = newTabularReferenceFieldBuilder().withName(relation1.getName())
                .withLabel(relation1.getName().toUpperCase()).withRelationFeature(relation1).withCol(12)
                .withColumns(newDataColumnBuilder().withName(attribute.getName())
                    .withVisible(true).withDataFeature(attribute).build())
                .withTargetDefinedTabular(false).build();
        
        DataField dataField1 = newDataFieldBuilder().withName(attribute1.getName()+ "Field").withDataFeature(attribute1).build();
        DataField dataField2 = newDataFieldBuilder().withName(attribute1.getName()+ "Field").withDataFeature(attribute1).build();
        
        OperationForm opForm1 = newOperationFormBuilder().withName(op1.getName()).withOperation(op1.getName()).build();
        OperationForm opForm2 = newOperationFormBuilder().withName(op1.getName()).withOperation(op1.getName()).build();
        
        TransferObjectForm form = newTransferObjectFormBuilder()
                .withName(e1.getName() + "Form")
                .withFrame(false)
                .withComponents(dataField1,
                        newGroupBuilder().withName("g1").withComponents(
                                newGroupBuilder().withName("g2").withComponents(
                                        dataField2,
                                        tabular1
                                        ).build(),
                                opForm1,
                                tabular2
                                ).build(),
                        opForm2)
                .build();
        useEntityType(e1).withForm(form).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(e1, e2, str).build();
        
        esmModel.addContent(model);
        
        runEpsilon(ImmutableList.of(
                "DataFeatureIsMappedToOneDataField|Attribute: attribute1 of data field Model::E1::E1Form::g1::g2::attribute1 is referenced by other data fields.",
                "DataFeatureIsMappedToOneDataField|Attribute: attribute1 of data field Model::E1::E1Form::attribute1 is referenced by other data fields.",
                "RelationFeatureIsMappedToOneReferenceField|Reference: relation1 of reference field Model::E1::E1Form::g1::g2::relation1 is referenced by other reference fields.",
                "OperationIsMappedToOneOperationForm|Operation: E1.operation1 of operation form Model::E1::E1Form::g1::operation1 is referenced by other operation forms.",
                "RelationFeatureIsMappedToOneReferenceField|Reference: relation1 of reference field Model::E1::E1Form::g1::relation1 is referenced by other reference fields.",
                "OperationIsMappedToOneOperationForm|Operation: E1.operation1 of operation form Model::E1::E1Form::operation1 is referenced by other operation forms."),
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    @Test
    void testConfirmationTypeAndEnabledBy() throws Exception {
        log.info("Testing constraint: ConfirmationConditionIsSet, ConfirmationConditionIsValid, ConfirmationConditionIsBooleanType, ConfirmationMessageIsSetForConditional, ConfirmationMessageIsSetForMandatory, EnabledByIsValid, EnabledByIsBooleanType");

        StringType str = newStringTypeBuilder().withName("string").withMaxLength(8).build();
        BooleanType booleanType = newBooleanTypeBuilder().withName("bool").build();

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

        Operation op1 = newOperationBuilder().withName("operation1").withBinding("").withOperationType(OperationType.INSTANCE).withCustomImplementation(false)
                .withBody("//todo").build();
        Operation op2 = newOperationBuilder().withName("operation2").withBinding("").withOperationType(OperationType.INSTANCE).withCustomImplementation(false)
                .withBody("//todo").build();
        Operation op3 = newOperationBuilder().withName("operation3").withBinding("").withOperationType(OperationType.INSTANCE).withCustomImplementation(false)
                .withBody("//todo").build();
        Operation op4 = newOperationBuilder().withName("operation4").withBinding("").withOperationType(OperationType.INSTANCE).withCustomImplementation(false)
                .withBody("//todo").build();
        Operation op5 = newOperationBuilder().withName("operation5").withBinding("").withOperationType(OperationType.INSTANCE).withCustomImplementation(false)
                .withBody("//todo").build();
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

        TabularReferenceField tabular1 = newTabularReferenceFieldBuilder().withName(relation1.getName())
                .withLabel(relation1.getName().toUpperCase()).withRelationFeature(relation1).withCol(12)
                .withColumns(newDataColumnBuilder().withName(attribute2.getName())
                        .withVisible(true).withDataFeature(attribute2).build())
                .withTargetDefinedTabular(false)
                .withEnabledBy(attribute1) //wrong type
                .build();

        DataField dataField1 = newDataFieldBuilder().withName(attribute1.getName()+ "Field").withDataFeature(attribute1).withEnabledBy(attribute2).build(); //wrong type, wrong place
        DataField dataField2 = newDataFieldBuilder().withName(boolAttribute.getName()+ "Field").withDataFeature(boolAttribute).withEnabledBy(boolAttribute2).build(); //wrong place

        OperationForm opForm1 = newOperationFormBuilder().withName(op1.getName()).withOperation(op1.getName())
                .withEnabledBy(boolAttribute)
                .withConfirmationType(ConfirmationType.CONDITIONAL) //no condition and message defined
                .build();
        OperationForm opForm2 = newOperationFormBuilder().withName(op2.getName()).withOperation(op2.getName())
                .withEnabledBy(boolAttribute)
                .withConfirmationType(ConfirmationType.CONDITIONAL)
                .withConfirmationCondition(attribute1) //wrong condition type
                .withConfirmationMessage("are you sure?")
                .build();
        OperationForm opForm3 = newOperationFormBuilder().withName(op3.getName()).withOperation(op3.getName())
                .withEnabledBy(boolAttribute)
                .withConfirmationType(ConfirmationType.CONDITIONAL)
                .withConfirmationCondition(boolAttribute2) //wrong condition place
                .withConfirmationMessage("are you sure?")
                .build();
        OperationForm opForm4 = newOperationFormBuilder().withName(op4.getName()).withOperation(op4.getName())
                .withEnabledBy(boolAttribute)
                .withConfirmationType(ConfirmationType.CONDITIONAL)
                .withConfirmationCondition(attribute2) //wrong condition place and type
                .withConfirmationMessage("are you sure?")
                .build();

        OperationForm opForm5 = newOperationFormBuilder().withName(op5.getName()).withOperation(op5.getName())
                .withEnabledBy(boolAttribute)
                .withConfirmationType(ConfirmationType.MANDATORY) //no confirmation message
                .build();

        TransferObjectView view = newTransferObjectViewBuilder()
                .withName(e1.getName() + "View")
                .withFrame(false)
                .withComponents(dataField1, dataField2, tabular1, opForm1, opForm2, opForm3, opForm4, opForm5)
                .build();
        useEntityType(e1).withView(view).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(e1, e2, str, booleanType).build();

        esmModel.addContent(model);

        runEpsilon(ImmutableList.of(
                "ConfirmationConditionIsSet|Confirmation condition must be set, because confirmation type is CONDITIONAL (operation: E1.operation1 of operation form: Model::E1::E1View::operation1)",
                "ConfirmationConditionIsBooleanType|Confirmation condition must be a boolean attribute of the root type (operation: E1.operation4 of operation form: Model::E1::E1View::operation4)",
                "ConfirmationMessageIsSetForConditional|Confirmation message must be set, because confirmation type is CONDITIONAL (operation: E1.operation1 of operation form: Model::E1::E1View::operation1)",
                "ConfirmationConditionIsValid|Confirmation condition must be an attribute of the root type (operation: E1.operation4 of operation form: Model::E1::E1View::operation4)",
                "ConfirmationConditionIsValid|Confirmation condition must be an attribute of the root type (operation: E1.operation3 of operation form: Model::E1::E1View::operation3)",
                "ConfirmationMessageIsSetForMandatory|Confirmation message must be set, because confirmation type is MANDATORY (operation: E1.operation5 of operation form: Model::E1::E1View::operation5)",
                "ConfirmationConditionIsBooleanType|Confirmation condition must be a boolean attribute of the root type (operation: E1.operation2 of operation form: Model::E1::E1View::operation2)",
                "EnabledByIsValid|Enabled By condition must be an attribute of the root type: E1 (component: Model::E1::E1View::attribute)",
                "EnabledByIsBooleanType|Enabled By condition must be a boolean attribute of the root type: E1 (component: Model::E1::E1View::relation1)",
                "EnabledByIsBooleanType|Enabled By condition must be a boolean attribute of the root type: E1 (component: Model::E1::E1View::attribute)",
                "EnabledByIsValid|Enabled By condition must be an attribute of the root type: E1 (component: Model::E1::E1View::enabler)"),

                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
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
        useDataMember(name)
            .withBinding(name)
            .build();
        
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
        useDataMember(nameMapping)
            .withBinding(name)
            .build();

        final TransferObjectType object = newTransferObjectTypeBuilder()
                .withName("object")
                .withMapping(newMappingBuilder().withTarget(entity).build())
                .withTable(newTransferObjectTableBuilder().withName("table").build())
                .withAttributes(nameMapping)
                .build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor")
                .withKind(ActorKind.HUMAN)
                .withAccesses(newAccessBuilder()
                        .withName("objects")
                        .withLower(0)
                        .withUpper(-1)
                        .withTarget(object)
                        .build())
                .build();
        
        final Model model = newModelBuilder()
                .withName("model")
                .withElements(Arrays.asList(entity, object, actor, str))
                .build();

        esmModel.addContent(model);
        runEpsilon(ImmutableList.of("ExposedTransferObjectTableHasColumns|Columns are not defined for the viewable table of object. (actor.objects)"),
                Collections.emptyList());
    }
}
