package hu.blackbelt.judo.meta.esm.runtime;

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

import hu.blackbelt.judo.meta.esm.AuthoringFixture;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.UiFactory;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Task 1.2: null-safe owner lookup and row-TO members for every Tabular kind (0017, 0018). */
class TypedDataMembersTest {

    @Test
    void unboundDataFieldDoesNotThrow() {
        AuthoringFixture f = new AuthoringFixture();
        DataField unbound = UiFactory.eINSTANCE.createDataField();
        f.root.getView().getComponents().add(unbound);

        assertEquals(List.of(f.flag), EsmAuthoringQueries.getBooleanDataMembers(unbound));
    }

    @Test
    void detachedElementsReturnEmpty() {
        DataField detached = UiFactory.eINSTANCE.createDataField();
        OperationForm detachedForm = UiFactory.eINSTANCE.createOperationForm();

        assertTrue(EsmAuthoringQueries.getBooleanDataMembers(detached).isEmpty());
        assertTrue(EsmAuthoringQueries.getBooleanDataMembers(detachedForm).isEmpty());
        assertNull(EsmAuthoringQueries.getOwnerTransferObject(detached));
        assertTrue(EsmAuthoringQueries.getBooleanDataMembers(null).isEmpty());
    }

    @Test
    void rowActionOfEmbeddedTableIncludesRootAndRowMembers() {
        AuthoringFixture f = new AuthoringFixture();

        assertEquals(List.of(f.flag, f.rowFlag), EsmAuthoringQueries.getBooleanDataMembers(f.rowActionForm));
        assertEquals(List.of(f.due, f.rowDue), EsmAuthoringQueries.getDateDataMembers(f.rowActionForm));
    }

    @Test
    void tableActionOfEmbeddedTableOnlyIncludesRootMembers() {
        AuthoringFixture f = new AuthoringFixture();

        assertEquals(List.of(f.flag), EsmAuthoringQueries.getBooleanDataMembers(f.tableActionForm));
    }

    @Test
    void rowActionOfTablePageHasNoDuplicates() {
        AuthoringFixture f = new AuthoringFixture();

        assertSame(f.root, EsmAuthoringQueries.getOwnerTransferObject(f.tableRowActionForm));
        assertEquals(List.of(f.flag), EsmAuthoringQueries.getBooleanDataMembers(f.tableRowActionForm));
    }

    @Test
    void embeddedTableWithoutRelationDoesNotThrow() {
        AuthoringFixture f = new AuthoringFixture();
        f.rowsField.setRelationFeature(null);

        assertEquals(List.of(f.flag), EsmAuthoringQueries.getBooleanDataMembers(f.rowActionForm));
    }

    @Test
    void dataFieldExcludesItsOwnMember() {
        AuthoringFixture f = new AuthoringFixture();
        DataField dueField = EsmUtils.addDataField(f.root.getView(), f.due);
        DataMember otherDate = AuthoringFixture.transientAttribute(f.root, "start", f.dateType);

        assertEquals(List.of(otherDate), EsmAuthoringQueries.getDateDataMembers(dueField));
    }
}
