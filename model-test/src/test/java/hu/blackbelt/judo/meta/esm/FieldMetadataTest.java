package hu.blackbelt.judo.meta.esm;

/*-
 * #%L
 * Judo :: Esm :: Model :: Test
 * %%
 * Copyright (C) 2018 - 2026 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.judo.meta.esm.accesspoint.AccesspointFactory;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorKind;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.operation.OperationPackage;
import hu.blackbelt.judo.meta.esm.operation.Parameter;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.ConnectorFeature;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RangeType;
import hu.blackbelt.judo.meta.esm.structure.StructurePackage;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.BooleanWidget;
import hu.blackbelt.judo.meta.esm.ui.ConfirmationType;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TextWidget;
import hu.blackbelt.judo.meta.esm.ui.UiPackage;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tasks 2.6–2.7: applicability and editability transcribed from the Designer, and the metadata functions. */
class FieldMetadataTest {

    private static DataMember entityAttribute(AuthoringFixture f, String name) {
        return (DataMember) f.rootEntity.getAttributes().stream().filter(a -> name.equals(a.getName())).findFirst().orElseThrow();
    }

    // ---------------------------------------------------------------- attributes and relations

    @Test
    void entityAttributeGroupsFollowMemberType() {
        AuthoringFixture f = new AuthoringFixture();
        DataMember attr = entityAttribute(f, "title"); // STORED
        assertFalse(EsmUtils.isFeatureApplicable(attr, "getterExpression"));
        assertTrue(EsmUtils.isFeatureApplicable(attr, "identifier"));
        assertTrue(EsmUtils.isFeatureApplicable(attr, "defaultExpression"));
        assertTrue(EsmUtils.isFeatureApplicable(attr, "required"));
        EsmUtils.setValue(attr, "memberType", MemberType.DERIVED);
        assertTrue(EsmUtils.isFeatureApplicable(attr, "getterExpression"));
        assertFalse(EsmUtils.isFeatureApplicable(attr, "identifier"));
        assertFalse(EsmUtils.isFeatureEditable(attr, "required"));
        assertTrue(EsmUtils.isFeatureApplicable(attr, "dataType"), "basic group: always");
    }

    @Test
    void notApplicableWritesNameTheCondition() {
        AuthoringFixture f = new AuthoringFixture();
        DataMember attr = entityAttribute(f, "title");
        var result = EsmUtils.setValue(attr, "getterExpression", "self.x");
        assertTrue(result.isRejected());
        assertTrue(result.rejection().get().contains("memberType=DERIVED"), result.rejection().get());
    }

    @Test
    void transferObjectAttributeGroups() {
        AuthoringFixture f = new AuthoringFixture();
        // f.flag is MAPPED with a stored binding: editable (not read-only)
        assertFalse(f.flag.isReadOnly());
        assertFalse(EsmUtils.isFeatureApplicable(f.flag, "binding"), "MappedGroup: read-only mapped members");
        assertTrue(EsmUtils.isFeatureApplicable(f.flag, "defaultExpression"), "MappedWithDefaultGroup");
        assertFalse(EsmUtils.isFeatureApplicable(f.flag, "required"));
        DataMember transientAttr = AuthoringFixture.transientAttribute(f.root, "tmp", f.stringType);
        assertTrue(EsmUtils.isFeatureApplicable(transientAttr, "required"));
        assertTrue(EsmUtils.isFeatureApplicable(transientAttr, "defaultExpression"));
        assertFalse(EsmUtils.isFeatureApplicable(transientAttr, "binding"));
    }

    @Test
    void entityRelationGroups() {
        AuthoringFixture f = new AuthoringFixture();
        OneWayRelationMember rel = (OneWayRelationMember) f.rootEntity.getRelations().get(0); // STORED, 0..*
        assertTrue(EsmUtils.isFeatureApplicable(rel, "reverseCascadeDelete"));
        assertFalse(EsmUtils.isFeatureEditable(rel, "reverseCascadeDelete"), "to-many");
        rel.setUpper(1);
        assertTrue(EsmUtils.isFeatureEditable(rel, "reverseCascadeDelete"));
        assertFalse(EsmUtils.isFeatureEditable(rel, "rangeExpression"));
        rel.setRangeType(RangeType.DERIVED);
        assertTrue(EsmUtils.isFeatureEditable(rel, "rangeExpression"));
        assertFalse(EsmUtils.isFeatureApplicable(rel, "getterExpression"));
        rel.setMemberType(MemberType.DERIVED);
        assertTrue(EsmUtils.isFeatureApplicable(rel, "getterExpression"));
        assertFalse(EsmUtils.isFeatureApplicable(rel, "rangeType"));
    }

    @Test
    void inheritedReferencesAreReadOnly() {
        AuthoringFixture f = new AuthoringFixture();
        TransferObjectType sub = EsmTestFixture.mappedTo(f.p, "Sub", f.rootEntity);
        EsmUtils.addSuperType(sub, f.root);
        EsmUtils.fixTransferUi(sub);
        EsmUtils.addDataField(sub.getView(), f.title);
        assertFalse(EsmUtils.isFeatureEditable(f.title.getInherited(), "member"));
        assertTrue(EsmUtils.isFeatureEditable(f.title, "name"), "the member itself stays editable");
    }

    // ---------------------------------------------------------------- operations

    @Test
    void operationBodyAndBinding() {
        AuthoringFixture f = new AuthoringFixture();
        assertTrue(f.rootStatic.isCustomImplementation(), "default");
        assertFalse(EsmUtils.isFeatureEditable(f.rootStatic, "body"));
        f.rootStatic.setCustomImplementation(false);
        assertTrue(EsmUtils.isFeatureEditable(f.rootStatic, "body"));
        f.rootStatic.setCustomImplementation(true);
        assertFalse(EsmUtils.isFeatureEditable(f.rootStatic, "body"));
        assertFalse(EsmUtils.isFeatureApplicable(f.rootStatic, "binding"), "binding: MAPPED operations only");
        assertEquals("operationType=MAPPED in a transfer object",
            EsmUtils.getApplicabilityCondition(OperationPackage.Literals.OPERATION, "binding"));
    }

    @Test
    void inputParameterRange() {
        AuthoringFixture f = new AuthoringFixture();
        Parameter unmapped = EsmUtils.setInput(f.rootStatic, AuthoringFixture.transferObject(f.p, "In"));
        assertFalse(EsmUtils.isFeatureEditable(unmapped, "rangeType"));
        Parameter mapped = EsmUtils.setInput(f.rootInstance, f.row);
        assertTrue(EsmUtils.isFeatureEditable(mapped, "rangeType"));
        assertFalse(EsmUtils.isFeatureEditable(mapped, "rangeExpression"));
    }

    // ---------------------------------------------------------------- actors

    @Test
    void actorRealmAndTheme() {
        AuthoringFixture f = new AuthoringFixture();
        ActorType actor = AccesspointFactory.eINSTANCE.createActorType();
        actor.setName("actor");
        f.p.getElements().add(actor);
        actor.setKind(ActorKind.SYSTEM);
        assertFalse(EsmUtils.isFeatureApplicable(actor, "primaryColor"));
        assertFalse(EsmUtils.isFeatureApplicable(actor, "applicationTitle"));
        actor.setKind(ActorKind.HUMAN);
        assertTrue(EsmUtils.isFeatureApplicable(actor, "primaryColor"));
        actor.setAnonymous(true);
        assertTrue(EsmUtils.isFeatureApplicable(actor, "anonymous"));
        assertFalse(EsmUtils.isFeatureApplicable(actor, "realm"));
        actor.setAnonymous(false);
        assertTrue(EsmUtils.isFeatureApplicable(actor, "realm"));
        assertFalse(EsmUtils.isFeatureEditable(actor, "managed"), "managed needs a mapped principal");
    }

    // ---------------------------------------------------------------- widgets

    @Test
    void dataFieldGroupsFollowTheBoundType() {
        AuthoringFixture f = new AuthoringFixture();
        DataField title = f.titleField; // String
        assertTrue(EsmUtils.isFeatureApplicable(title, "textWidget"));
        assertFalse(EsmUtils.isFeatureApplicable(title, "booleanWidget"));
        assertFalse(EsmUtils.isFeatureApplicable(title, "minValueBy"));
        title.setTextWidget(TextWidget.INPUT);
        title.setTextMultiLine(false);
        assertTrue(EsmUtils.isFeatureEditable(title, "textMask"));
        title.setTextMultiLine(true);
        assertFalse(EsmUtils.isFeatureEditable(title, "textMask"));

        DataField flag = EsmUtils.addDataField(f.root.getView(), f.flag);
        assertTrue(EsmUtils.isFeatureApplicable(flag, "booleanWidget"));
        flag.setBooleanWidget(BooleanWidget.CHECKBOX);
        assertTrue(EsmUtils.isFeatureEditable(flag, "valueLabelPlacement"));
        DataField count = EsmUtils.addDataField(f.root.getView(), f.count);
        assertTrue(EsmUtils.isFeatureApplicable(count, "minValueBy"));
        assertTrue(EsmUtils.isFeatureApplicable(count, "formatValue"));
    }

    @Test
    void operationFormConfirmation() {
        AuthoringFixture f = new AuthoringFixture();
        OperationForm pageForm = EsmUtils.addOperationForm(f.root.getView(), f.rootStatic);
        pageForm.setConfirmationType(ConfirmationType.NONE);
        assertFalse(EsmUtils.isFeatureEditable(pageForm, "confirmationMessage"));
        assertFalse(EsmUtils.isFeatureApplicable(pageForm, "confirmationCondition"));
        pageForm.setConfirmationType(ConfirmationType.CONDITIONAL);
        assertTrue(EsmUtils.isFeatureEditable(pageForm, "confirmationMessage"));
        assertTrue(EsmUtils.isFeatureApplicable(pageForm, "confirmationCondition"));

        // table-operation forms: no operation / hooks / action container; confirmation condition always shown
        assertFalse(EsmUtils.isFeatureApplicable(f.rowActionForm, "operation"));
        assertFalse(EsmUtils.isFeatureApplicable(f.rowActionForm, "actionContainer"));
        assertTrue(EsmUtils.isFeatureApplicable(f.rowActionForm, "confirmationCondition"));
        assertTrue(EsmUtils.isFeatureApplicable(f.rowActionForm, "tooltipText"));
        assertFalse(EsmUtils.isFeatureEditable(f.rowAction, "isBulk"), "display only");
    }

    @Test
    void conditionalWidgetFieldsInsideTableOperations() {
        AuthoringFixture f = new AuthoringFixture();
        assertTrue(EsmUtils.isFeatureEditable(f.titleField, "requiredBy"));
        assertTrue(EsmUtils.isUnsettable(f.titleField, "hiddenBy"));
        assertFalse(EsmUtils.isUnsettable(f.titleField, "dataFeature"));
    }

    @Test
    void tabularFieldsFollowTheRelation() {
        AuthoringFixture f = new AuthoringFixture(); // rows: 0..*, AGGREGATION
        assertTrue(EsmUtils.isFeatureEditable(f.rowsField, "rowsPerPage"));
        assertTrue(EsmUtils.isFeatureEditable(f.rowsField, "isInlineEditable"));
        assertTrue(EsmUtils.isFeatureEditable(f.rowsField, "smallTable"));
        assertFalse(EsmUtils.isFeatureEditable(f.rowsField, "autocompleteRows"));
    }

    @Test
    void viewDependentFields() {
        AuthoringFixture f = new AuthoringFixture();
        f.root.getView().setOpenInDialog(false);
        assertFalse(EsmUtils.isFeatureEditable(f.root.getView(), "dialogSize"));
        f.root.getView().setOpenInDialog(true);
        assertTrue(EsmUtils.isFeatureEditable(f.root.getView(), "dialogSize"));
    }

    // ---------------------------------------------------------------- 2.7 metadata functions

    @Test
    void derivedNames() {
        assertTrue(EsmUtils.hasDerivedName(UiPackage.Literals.DATA_FIELD));
        assertTrue(EsmUtils.hasDerivedName(UiPackage.Literals.TABULAR_REFERENCE_FIELD));
        assertTrue(EsmUtils.hasDerivedName(UiPackage.Literals.DATA_COLUMN));
        assertFalse(EsmUtils.hasDerivedName(UiPackage.Literals.GROUP));
        assertTrue(EsmUtils.isNameFallback(UiPackage.Literals.DATA_FIELD));
        assertFalse(EsmUtils.isNameFallback(UiPackage.Literals.DATA_COLUMN));
    }

    @Test
    void connectorFeatures() {
        List<ConnectorFeature> to = EsmUtils.getConnectorFeatures(StructurePackage.Literals.TRANSFER_OBJECT_TYPE);
        assertTrue(to.stream().anyMatch(c -> c.feature().equals("mappedEntity") && c.targetType() == StructurePackage.Literals.ENTITY_TYPE));
        assertTrue(EsmUtils.getConnectorFeatures(StructurePackage.Literals.ENTITY_TYPE).stream().noneMatch(c -> c.feature().equals("mappedEntity")));
        assertTrue(EsmUtils.getConnectorFeatures(OperationPackage.Literals.OPERATION).stream().anyMatch(c -> c.feature().equals("faults")));
    }

    @Test
    void connectorsAreSetThroughTheirWiringFunctions() {
        AuthoringFixture f = new AuthoringFixture();
        TransferObjectType unmapped = AuthoringFixture.transferObject(f.p, "Free");
        var result = EsmUtils.setValue(unmapped, "mappedEntity", f.rowEntity);
        assertTrue(result.applied(), result.toString());
        assertTrue(unmapped.isMapped());
        assertEquals(f.rowEntity, unmapped.getMapping().getTarget());
        var input = EsmUtils.setValue(f.rootStatic, "inputType", f.row);
        assertTrue(input.applied(), input.toString());
        assertEquals(f.row, f.rootStatic.getInput().getTarget());
    }

    @Test
    void missingRequiredFeatures() {
        AuthoringFixture f = new AuthoringFixture();
        DataMember fresh = AuthoringFixture.transientAttribute(f.root, "fresh", f.stringType);
        assertEquals(List.of(), EsmUtils.getMissingRequiredFeatures(fresh));
        Parameter input = EsmUtils.setInput(f.rootStatic, f.row);
        input.setTarget(null);
        assertTrue(EsmUtils.getMissingRequiredFeatures(input).contains("target"), EsmUtils.getMissingRequiredFeatures(input).toString());
        assertEquals(List.of(), EsmUtils.getMissingRequiredFeatures(f.titleField), "derived names are ignored");
    }
}
