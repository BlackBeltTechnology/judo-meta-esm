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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.operation.Parameter;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.EditResult;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.VirtualFeature;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.StructurePackage;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.Group;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Tasks 2.1–2.5: setValue / addValue / removeValue with the Designer's follow-on changes. */
class FieldEditingTest {

    private static String serialise(AuthoringFixture f) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        f.esmModel.getResource().save(out, null);
        return out.toString();
    }

    private static OneWayRelationMember entityRows(AuthoringFixture f) {
        return (OneWayRelationMember) f.rootEntity.getRelations().get(0);
    }

    private static DataMember entityAttribute(AuthoringFixture f, String name) {
        return (DataMember) f.rootEntity.getAttributes().stream().filter(a -> name.equals(a.getName())).findFirst().orElseThrow();
    }

    // ---------------------------------------------------------------- 2.1

    @Test
    void plainFieldListsOnlyItsChange() {
        AuthoringFixture f = new AuthoringFixture();
        Group group = EsmUtils.addGroup(f.root.getView());
        EditResult result = EsmUtils.setValue(group, "label", "Customer");
        assertTrue(result.applied());
        assertEquals("Customer", group.getLabel());
        assertEquals(1, result.changes().size());
        assertSame(group, result.changes().get(0).element());
        assertEquals("label", result.changes().get(0).feature());
        assertEquals("Customer", result.changes().get(0).newValue());

        EditResult again = EsmUtils.setValue(group, "label", "Customer");
        assertFalse(again.applied());
        assertFalse(again.isRejected());
    }

    @Test
    void valueOutsideTheCandidatesIsRejectedAndTheModelUnchanged() throws Exception {
        AuthoringFixture f = new AuthoringFixture();
        String before = serialise(f);
        EditResult result = EsmUtils.setValue(f.titleField, "hiddenBy", f.title); // not boolean
        assertTrue(result.isRejected());
        assertTrue(result.rejection().get().contains("flag"), result.rejection().get()); // lists the allowed labels
        assertEquals(before, serialise(f));
        assertTrue(EsmUtils.setValue(f.titleField, "noSuchFeature", 1).isRejected());
        assertTrue(EsmUtils.setValue(f.titleField, "label", 42).isRejected(), "type mismatch");
        assertEquals(before, serialise(f));
    }

    @Test
    void readOnlyFieldsAreRejected() throws Exception {
        AuthoringFixture f = new AuthoringFixture();
        TransferObjectType sub = EsmTestFixture.mappedTo(f.p, "Sub", f.rootEntity);
        EsmUtils.addSuperType(sub, f.root);
        EsmUtils.fixTransferUi(sub);
        EsmUtils.addDataField(sub.getView(), f.title);
        assertTrue(f.title.getInherited() != null);
        String before = serialise(f);
        EditResult inherited = EsmUtils.setValue(f.title.getInherited(), "name", "renamed");
        assertTrue(inherited.isRejected());
        assertTrue(inherited.rejection().get().contains("not editable"), inherited.rejection().get());
        assertEquals(before, serialise(f));

        // composition is disabled by the Designer on a derived relation
        OneWayRelationMember rel = entityRows(f);
        rel.setMemberType(MemberType.DERIVED);
        String derived = serialise(f);
        EditResult composition = EsmUtils.setValue(rel, "composition", true);
        assertTrue(composition.isRejected(), composition.toString());
        assertEquals(derived, serialise(f));
    }

    @Test
    void clearingRespectsUnsettable() {
        AuthoringFixture f = new AuthoringFixture();
        EsmUtils.setValue(f.titleField, "hiddenBy", f.flag);
        assertSame(f.flag, f.titleField.getHiddenBy());
        EditResult cleared = EsmUtils.setValue(f.titleField, "hiddenBy", null);
        assertTrue(cleared.applied(), cleared.toString());
        assertNull(f.titleField.getHiddenBy());
        assertTrue(EsmUtils.setValue(f.titleField, "dataFeature", null).isRejected(), "a bound widget is never unbound");
        assertTrue(EsmUtils.setValue(f.rows, "cardinality", null).isRejected(), "virtual features cannot be cleared");
    }

    // ---------------------------------------------------------------- 2.2

    @Test
    void attributeMemberTypeDerivedClearsRequired() {
        AuthoringFixture f = new AuthoringFixture();
        DataMember title = entityAttribute(f, "title");
        title.setRequired(true);
        EditResult result = EsmUtils.setValue(title, "memberType", MemberType.DERIVED);
        assertTrue(result.applied(), result.toString());
        assertEquals(MemberType.DERIVED, title.getMemberType());
        assertFalse(title.isRequired());

        title.setRequired(true);
        EsmUtils.setValue(title, "memberType", MemberType.STORED);
        assertTrue(title.isRequired(), "only DERIVED clears required");
    }

    @Test
    void entityRelationMemberTypeDerived() {
        AuthoringFixture f = new AuthoringFixture();
        OneWayRelationMember rel = entityRows(f);
        rel.setLower(1);
        rel.setUpper(1);
        rel.setReverseCascadeDelete(true);
        EsmUtils.setValue(rel, "memberType", MemberType.DERIVED);
        assertEquals(MemberType.DERIVED, rel.getMemberType());
        assertFalse(rel.isReverseCascadeDelete());
        assertEquals(RelationKind.ASSOCIATION, rel.getRelationKind());
        assertEquals(0, rel.getLower());
    }

    @Test
    void transferObjectRelationMemberType() {
        AuthoringFixture f = new AuthoringFixture();
        f.rows.setRelationKind(RelationKind.ASSOCIATION);
        f.rows.setLower(1);
        EsmUtils.setValue(f.rows, "memberType", MemberType.TRANSIENT);
        assertEquals(RelationKind.AGGREGATION, f.rows.getRelationKind());
        assertEquals(1, f.rows.getLower(), "TRANSIENT keeps lower");
        EsmUtils.setValue(f.rows, "memberType", MemberType.DERIVED);
        assertEquals(0, f.rows.getLower());
    }

    @Test
    void transferObjectAttributeDataTypeClearsBinding() {
        AuthoringFixture f = new AuthoringFixture();
        assertTrue(f.flag.getBinding() != null);
        EditResult result = EsmUtils.setValue(f.flag, "dataType", f.stringType);
        assertTrue(result.applied(), result.toString());
        assertSame(f.stringType, f.flag.getDataType());
        assertNull(f.flag.getBinding());
    }

    @Test
    void entityAttributeDataTypeIsPurified() {
        AuthoringFixture f = new AuthoringFixture();
        DataMember count = entityAttribute(f, "count");
        EditResult result = EsmUtils.setValue(count, "dataType", f.stringType);
        assertTrue(result.applied(), result.toString());
        assertSame(f.stringType, count.getDataType());
        // the mapped TO attribute is fixed up by purifyAttribute as in the Designer
        assertSame(count, f.count.getBinding());
    }

    // ---------------------------------------------------------------- 2.3

    @Test
    void virtualFeaturesPerClass() {
        List<String> names = EsmUtils
            .getVirtualFeatures(StructurePackage.Literals.ONE_WAY_RELATION_MEMBER)
            .stream()
            .map(VirtualFeature::name)
            .toList();
        assertTrue(names.containsAll(List.of("cardinality", "composition", "aggregation")), names.toString());
        assertTrue(EsmUtils.getVirtualFeatures(StructurePackage.Literals.ENTITY_TYPE).isEmpty());
    }

    @Test
    void cardinalityCandidatesAndValue() {
        AuthoringFixture f = new AuthoringFixture();
        assertEquals(Optional.of(List.of("0..1", "1..1", "0..*")), EsmUtils.getCandidates(f.rows, "cardinality"));
        assertEquals(Optional.of("0..*"), EsmUtils.getValue(f.rows, "cardinality"));
        f.rows.setMemberType(MemberType.DERIVED);
        assertEquals(Optional.of(List.of("0..1", "0..*")), EsmUtils.getCandidates(f.rows, "cardinality"));
    }

    @Test
    void transferObjectRelationToManyBecomesAggregation() {
        AuthoringFixture f = new AuthoringFixture();
        f.rows.setRelationKind(RelationKind.ASSOCIATION);
        EsmUtils.setValue(f.rows, "cardinality", "0..1");
        assertEquals(0, f.rows.getLower());
        assertEquals(1, f.rows.getUpper());
        assertEquals(RelationKind.ASSOCIATION, f.rows.getRelationKind());
        EsmUtils.setValue(f.rows, "cardinality", "0..*");
        assertEquals(-1, f.rows.getUpper());
        assertEquals(RelationKind.AGGREGATION, f.rows.getRelationKind());
    }

    @Test
    void entityRelationToManyClearsReverseCascadeDelete() {
        AuthoringFixture f = new AuthoringFixture();
        OneWayRelationMember rel = entityRows(f);
        rel.setUpper(1);
        rel.setReverseCascadeDelete(true);
        EsmUtils.setValue(rel, "cardinality", "1..1");
        assertTrue(rel.isReverseCascadeDelete(), "only 0..* clears reverseCascadeDelete");
        EsmUtils.setValue(rel, "cardinality", "0..*");
        assertFalse(rel.isReverseCascadeDelete());
    }

    @Test
    void parameterCardinalityHasNoToMany() {
        AuthoringFixture f = new AuthoringFixture();
        Parameter input = EsmUtils.setInput(f.rootStatic, f.row);
        assertEquals(Optional.of(List.of("0..1", "1..1")), EsmUtils.getCandidates(input, "cardinality"));
        assertTrue(EsmUtils.setValue(input, "cardinality", "0..*").isRejected());
    }

    @Test
    void compositionAndAggregation() {
        AuthoringFixture f = new AuthoringFixture();
        OneWayRelationMember rel = entityRows(f);
        rel.setRelationKind(RelationKind.ASSOCIATION);
        rel.setReverseCascadeDelete(true);
        EditResult composition = EsmUtils.setValue(rel, "composition", true);
        assertTrue(composition.applied(), composition.toString());
        assertEquals(RelationKind.COMPOSITION, rel.getRelationKind());
        assertEquals(MemberType.STORED, rel.getMemberType());
        assertFalse(rel.isReverseCascadeDelete());
        EsmUtils.setValue(rel, "composition", false);
        assertEquals(RelationKind.ASSOCIATION, rel.getRelationKind());
        assertTrue(EsmUtils.setValue(rel, "aggregation", true).isRejected(), "aggregation is for transfer-object relations");

        assertEquals(Optional.of(true), EsmUtils.getValue(f.rows, "aggregation"));
        EsmUtils.setValue(f.rows, "aggregation", false);
        assertEquals(RelationKind.ASSOCIATION, f.rows.getRelationKind());
        EsmUtils.setValue(f.rows, "aggregation", true);
        assertEquals(RelationKind.AGGREGATION, f.rows.getRelationKind());
        assertTrue(EsmUtils.setValue(f.rows, "composition", true).isRejected(), "composition is for entity relations");
    }

    @Test
    void featuresAsOptional() {
        AuthoringFixture f = new AuthoringFixture();
        assertEquals(Optional.empty(), EsmUtils.getValue(f.rootStatic, "featuresAsOptional"), "no input");
        assertTrue(EsmUtils.setValue(f.rootStatic, "featuresAsOptional", true).isRejected());
        TransferObjectType unmapped = AuthoringFixture.transferObject(f.p, "Input");
        Parameter input = EsmUtils.setInput(f.rootStatic, unmapped);
        EditResult result = EsmUtils.setValue(f.rootStatic, "featuresAsOptional", !input.isWrapAsOptional());
        assertTrue(result.applied(), result.toString());
        assertEquals(Optional.of(input.isWrapAsOptional()), EsmUtils.getValue(f.rootStatic, "featuresAsOptional"));
        boolean before = input.isWrapAsOptional();
        // mapped input types: the Designer disables the field
        Parameter mapped = EsmUtils.setInput(f.rootInstance, f.row);
        boolean mappedBefore = mapped.isWrapAsOptional();
        assertTrue(EsmUtils.setValue(f.rootInstance, "featuresAsOptional", !mappedBefore).isRejected());
        assertEquals(mappedBefore, mapped.isWrapAsOptional());
        assertEquals(before, input.isWrapAsOptional());
    }

    // ---------------------------------------------------------------- 2.4

    @Test
    void iconNullBecomesEmptyString() {
        AuthoringFixture f = new AuthoringFixture();
        EsmUtils.setValue(f.titleField, "iconName", "home");
        assertEquals("home", f.titleField.getIconName());
        EditResult result = EsmUtils.setValue(f.titleField, "iconName", null);
        assertTrue(result.applied(), result.toString());
        assertEquals("", f.titleField.getIconName());
    }

    @Test
    void operationFormTargetStoresTheOperationName() {
        AuthoringFixture f = new AuthoringFixture();
        hu.blackbelt.judo.meta.esm.ui.OperationForm pageForm = EsmUtils.addOperationForm(f.root.getView(), f.rootStatic);
        EditResult result = EsmUtils.setValue(pageForm, "operation", f.rootInstance);
        assertTrue(result.applied(), result.toString());
        assertEquals("rootInstance", pageForm.getOperation());
        EsmUtils.setValue(pageForm, "operation", "rootStatic"); // by stored name
        assertEquals("rootStatic", pageForm.getOperation());
        assertTrue(EsmUtils.setValue(pageForm, "operation", "noSuchOp").isRejected());
    }

    @Test
    void tableOperationFormsCannotBeRetargeted() {
        AuthoringFixture f = new AuthoringFixture();
        Operation other = AuthoringFixture.operation(f.row, "otherRowOp", OperationType.INSTANCE);
        EditResult result = EsmUtils.setValue(f.rowActionForm, "operation", other);
        assertTrue(result.isRejected(), "the Designer hides the operation of table-operation forms");
        assertTrue(result.rejection().get().contains("not in a table operation"), result.rejection().get());
        assertEquals("rowOp", f.rowActionForm.getOperation());
        assertSame(f.rowOp, f.rowAction.getOperation());
    }

    // ---------------------------------------------------------------- 2.5

    @Test
    void superTypesUseTheWiringFunctions() throws Exception {
        AuthoringFixture f = new AuthoringFixture();
        EntityType base = EsmTestFixture.entity(f.p, "Base");
        EditResult added = EsmUtils.addValue(f.rootEntity, "superTypes", base);
        assertTrue(added.applied(), added.toString());
        assertEquals(Optional.of(List.of(base)), EsmUtils.getValue(f.rootEntity, "superTypes"));

        String before = serialise(f);
        EditResult duplicate = EsmUtils.addValue(f.rootEntity, "superTypes", base);
        assertFalse(duplicate.applied());
        assertFalse(duplicate.isRejected());
        assertEquals(before, serialise(f));

        assertTrue(EsmUtils.addValue(base, "superTypes", f.rootEntity).isRejected(), "cycle");
        assertTrue(EsmUtils.addValue(f.rootEntity, "superTypes", f.root).isRejected(), "entity from transfer object");
        assertEquals(before, serialise(f));

        assertTrue(EsmUtils.removeValue(f.rootEntity, "superTypes", base).applied());
        assertEquals(Optional.of(List.of()), EsmUtils.getValue(f.rootEntity, "superTypes"));
        assertFalse(EsmUtils.removeValue(f.rootEntity, "superTypes", base).applied());
    }

    @Test
    void faultsByType() {
        AuthoringFixture f = new AuthoringFixture();
        TransferObjectType error = AuthoringFixture.transferObject(f.p, "Error");
        EditResult added = EsmUtils.addValue(f.rootStatic, "faults", error);
        assertTrue(added.applied(), added.toString());
        assertEquals(1, f.rootStatic.getFaults().size());
        assertEquals(1, f.rootStatic.getFaults().get(0).getLower());
        assertFalse(EsmUtils.addValue(f.rootStatic, "faults", error).applied(), "duplicate");
        assertTrue(EsmUtils.addValue(f.rootStatic, "faults", f.rootEntity).isRejected(), "entities are not fault types");
        assertTrue(EsmUtils.removeValue(f.rootStatic, "faults", error).applied());
        assertTrue(f.rootStatic.getFaults().isEmpty());
    }

    @Test
    void referenceListsAddAndRemove() {
        AuthoringFixture f = new AuthoringFixture();
        List<?> candidates = EsmUtils.getCandidates(f.rowsField, "additionalMaskFeatures").orElseThrow();
        assertFalse(candidates.isEmpty());
        Object first = candidates.get(0);
        assertTrue(EsmUtils.addValue(f.rowsField, "additionalMaskFeatures", first).applied());
        assertTrue(f.rowsField.getAdditionalMaskFeatures().contains(first));
        assertFalse(EsmUtils.addValue(f.rowsField, "additionalMaskFeatures", first).applied(), "duplicate");
        assertTrue(EsmUtils.addValue(f.rowsField, "additionalMaskFeatures", f.title).isRejected(), "not a row attribute");
        assertTrue(EsmUtils.removeValue(f.rowsField, "additionalMaskFeatures", first).applied());
        assertTrue(f.rowsField.getAdditionalMaskFeatures().isEmpty());
        assertTrue(EsmUtils.addValue(f.root, "attributes", f.title).isRejected(), "containment lists are created, not added");
        assertTrue(EsmUtils.setValue(f.rowsField, "additionalMaskFeatures", first).isRejected(), "many-valued");
    }
}
