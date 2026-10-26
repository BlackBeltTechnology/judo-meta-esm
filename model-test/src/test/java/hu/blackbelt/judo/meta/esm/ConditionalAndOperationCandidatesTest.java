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

import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.UiFactory;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Task 1.7: conditional-member candidates (0017) and operation-form candidates per context. */
class ConditionalAndOperationCandidatesTest {

    @Test
    void hiddenByOnRowActionIncludesRowMembers() {
        AuthoringFixture f = new AuthoringFixture();

        assertEquals(Optional.of(List.of(f.flag, f.rowFlag)), EsmUtils.getCandidates(f.rowActionForm, "hiddenBy"));
        assertEquals(Optional.of(List.of(f.flag, f.rowFlag)), EsmUtils.getCandidates(f.rowActionForm, "enabledBy"));
        assertEquals(Optional.of(List.of(f.flag, f.rowFlag)), EsmUtils.getCandidates(f.rowActionForm, "requiredBy"));
        assertEquals(Optional.of(List.of(f.flag)), EsmUtils.getCandidates(f.tableActionForm, "hiddenBy"));
        assertEquals(Optional.of(List.of(f.flag)), EsmUtils.getCandidates(f.titleField, "hiddenBy"));
    }

    @Test
    void valueBoundsFollowTheBoundDataType() {
        AuthoringFixture f = new AuthoringFixture();
        DataMember start = AuthoringFixture.transientAttribute(f.root, "start", f.dateType);
        DataField dueField = EsmUtils.addDataField(f.root.getView(), f.due);
        DataField countField = EsmUtils.addDataField(f.root.getView(), f.count);
        DataField unbound = UiFactory.eINSTANCE.createDataField();
        f.root.getView().getComponents().add(unbound);

        assertEquals(Optional.of(List.of(start)), EsmUtils.getCandidates(dueField, "minValueBy"));
        assertEquals(Optional.of(List.of(start)), EsmUtils.getCandidates(dueField, "maxValueBy"));
        assertEquals(Optional.of(List.of()), EsmUtils.getCandidates(countField, "minValueBy"));
        assertEquals(Optional.of(List.of()), EsmUtils.getCandidates(f.titleField, "minValueBy"));
        assertEquals(Optional.of(List.of()), EsmUtils.getCandidates(unbound, "minValueBy"));
    }

    @Test
    void rowActionOffersRowInstanceOperationsIncludingItsOwn() {
        AuthoringFixture f = new AuthoringFixture();
        Operation rowOp2 = AuthoringFixture.operation(f.row, "rowOp2", OperationType.INSTANCE);
        AuthoringFixture.operation(f.row, "rowStatic", OperationType.STATIC);

        assertEquals(List.of(f.rowOp, rowOp2), EsmUtils.getOperationCandidates(f.rowActionForm));
        assertEquals(Optional.of(List.of(f.rowOp, rowOp2)), EsmUtils.getCandidates(f.rowActionForm, "operation"));
    }

    @Test
    void bulkActionOffersRowInstanceOperationsWithoutParameters() {
        AuthoringFixture f = new AuthoringFixture();
        Operation rowOp2 = AuthoringFixture.operation(f.row, "rowOp2", OperationType.INSTANCE);
        Operation withOutput = AuthoringFixture.operation(f.row, "withOutput", OperationType.INSTANCE);
        EsmUtils.setOutput(withOutput, f.row);
        OperationForm bulk = EsmUtils.addOperationFormToTableActions(f.rowsField, rowOp2, true).getOperationForm();

        assertEquals(List.of(f.rowOp, rowOp2), EsmUtils.getOperationCandidates(bulk));
    }

    @Test
    void tableActionsDependOnTabularKind() {
        AuthoringFixture f = new AuthoringFixture();
        OperationForm pageTableAction = EsmUtils
            .addOperationFormToTableActions(f.root.getTable(), f.rootStatic, false)
            .getOperationForm();

        assertEquals(List.of(f.rootStatic, f.rootInstance), EsmUtils.getOperationCandidates(f.tableActionForm));
        assertEquals(List.of(f.rootStatic), EsmUtils.getOperationCandidates(pageTableAction));
    }

    @Test
    void pageFormsExcludeOperationsAlreadyOnThePage() {
        AuthoringFixture f = new AuthoringFixture();
        OperationForm first = EsmUtils.addOperationForm(f.root.getView(), f.rootInstance);

        assertEquals(List.of(f.rootStatic, f.rootInstance), EsmUtils.getOperationCandidates(first));

        EsmUtils.addOperationForm(f.root.getView(), f.rootStatic);
        assertEquals(List.of(f.rootInstance), EsmUtils.getOperationCandidates(first));
    }

    @Test
    void formPageOnlyOffersStaticOperations() {
        AuthoringFixture f = new AuthoringFixture();
        OperationForm onForm = EsmUtils.addOperationForm(f.root.getForm(), f.rootStatic);

        assertEquals(List.of(f.rootStatic), EsmUtils.getOperationCandidates(onForm));
    }

    @Test
    void featureValueIsTheOperationName() {
        AuthoringFixture f = new AuthoringFixture();

        assertEquals("rootStatic", EsmUtils.getFeatureValue(f.tableActionForm, "operation", f.rootStatic));
        assertEquals("already", EsmUtils.getFeatureValue(f.tableActionForm, "operation", "already"));
    }

    @Test
    void detachedOrIncompleteFormsHaveNoCandidates() {
        AuthoringFixture f = new AuthoringFixture();
        OperationForm detached = UiFactory.eINSTANCE.createOperationForm();
        f.rowsField.setRelationFeature(null);

        assertEquals(List.of(), EsmUtils.getOperationCandidates(detached));
        assertEquals(List.of(), EsmUtils.getOperationCandidates(null));
        assertEquals(List.of(), EsmUtils.getOperationCandidates(f.rowActionForm));
        assertEquals(Optional.of(List.of(f.flag)), EsmUtils.getCandidates(f.rowActionForm, "hiddenBy"));
    }
}
