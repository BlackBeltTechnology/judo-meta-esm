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
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import hu.blackbelt.judo.meta.esm.ui.UiFactory;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Task 1.3: availableOperationsFor* are deterministic and total. */
class AvailableOperationsTest {

    private static List<Operation> instanceOps(AuthoringFixture f, int n) {
        List<Operation> ops = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Operation op = EsmUtils.createOperation(f.row, null);
            op.setName("op" + i);
            op.setOperationType(OperationType.INSTANCE);
            ops.add(op);
        }
        return ops;
    }

    @Test
    void rowOperationsInDeclarationOrderExcludingPlaced() {
        AuthoringFixture f = new AuthoringFixture();
        List<Operation> ops = instanceOps(f, 20);

        List<Operation> first = EsmAuthoringQueries.availableOperationsForTableRow(f.rowsField);
        assertEquals(ops, first, "declaration order, rowOp already placed");
        for (int i = 0; i < 5; i++) {
            assertEquals(first, EsmAuthoringQueries.availableOperationsForTableRow(f.rowsField));
        }
        assertEquals(ops, EsmAuthoringQueries.availableBulkOperationsForTable(f.rowsField).subList(1, 21));
    }

    @Test
    void tableOperationsDependOnTabularKind() {
        AuthoringFixture f = new AuthoringFixture();

        // rootStatic is already a table action of the embedded table
        assertEquals(List.of(f.rootInstance), EsmAuthoringQueries.availableOperationsForTable(f.rowsField));
        assertEquals(List.of(f.rootStatic), EsmAuthoringQueries.availableOperationsForTable(f.root.getTable()));
        assertEquals(List.of(), EsmAuthoringQueries.availableOperationsForTableRow(f.root.getTable()));
    }

    @Test
    void incompleteTableOperationsAreTolerated() {
        AuthoringFixture f = new AuthoringFixture();
        TableOperation empty = UiFactory.eINSTANCE.createTableOperation();
        f.rowsField.getRowOperations().add(empty);
        TableOperation formOnly = UiFactory.eINSTANCE.createTableOperation();
        formOnly.setOperationForm(UiFactory.eINSTANCE.createOperationForm());
        f.rowsField.getTableOperations().add(formOnly);

        assertEquals(List.of(), EsmAuthoringQueries.availableOperationsForTableRow(f.rowsField));
        assertEquals(List.of(f.rootInstance), EsmAuthoringQueries.availableOperationsForTable(f.rowsField));
    }

    @Test
    void embeddedTableWithoutRelationOrDetachedReturnsEmpty() {
        AuthoringFixture f = new AuthoringFixture();
        f.rowsField.setRelationFeature(null);

        assertTrue(EsmAuthoringQueries.availableOperationsForTableRow(f.rowsField).isEmpty());
        assertTrue(EsmAuthoringQueries.availableBulkOperationsForTable(f.rowsField).isEmpty());
        assertTrue(EsmAuthoringQueries.availableOperationsForTable(UiFactory.eINSTANCE.createTabularReferenceField()).isEmpty());
        assertTrue(EsmAuthoringQueries.availableOperationsForTableRow(null).isEmpty());
    }
}
