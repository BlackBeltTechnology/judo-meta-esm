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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.PlacementRole;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Change place-owner-operations-as-table-actions: the page owner's operations are placeable as table actions of an
 * embedded table, as the Designer's "Create operations..." tool offers them.
 */
class OwnerTableActionTest {

    /** 1.1: owner operations are listed after the row type's features, with exactly the table-action role. */
    @Test
    void ownerOperationIsListedAsTableActionOnly() {
        AuthoringFixture f = new AuthoringFixture();
        List<Object> placeable = EsmUtils.getPlaceableFeatures(f.rowsField);
        assertTrue(placeable.contains(f.rootInstance), placeable.toString());
        assertEquals(List.of(PlacementRole.TABLE_ACTION), EsmUtils.getPlacementRoles(f.rowsField, f.rootInstance));
        int lastRowFeature = placeable.stream().filter(p -> !f.root.getAllOperations().contains(p))
            .mapToInt(placeable::indexOf).max().orElse(-1);
        assertTrue(lastRowFeature < placeable.indexOf(f.rootInstance), "owner operations come after the row type's features");
        assertEquals(placeable.size(), placeable.stream().distinct().count(), "no duplicates");
    }

    /** 1.1: ABSTRACT and INITIALIZER owner operations are not offered, as in the Designer. */
    @Test
    void abstractAndInitializerOwnerOperationsAreNotListed() {
        AuthoringFixture f = new AuthoringFixture();
        Operation abstractOp = AuthoringFixture.operation(f.root, "abstractOp", OperationType.ABSTRACT);
        Operation initializerOp = AuthoringFixture.operation(f.root, "initializerOp", OperationType.INITIALIZER);
        List<Object> placeable = EsmUtils.getPlaceableFeatures(f.rowsField);
        assertFalse(placeable.contains(abstractOp));
        assertFalse(placeable.contains(initializerOp));
    }

    /** 1.2: an owner operation already placed as a table action is no longer listed. */
    @Test
    void placedOwnerOperationIsNoLongerListed() {
        AuthoringFixture f = new AuthoringFixture();
        assertFalse(EsmUtils.getPlaceableFeatures(f.rowsField).contains(f.rootStatic), "fixture already placed rootStatic");
        assertTrue(EsmUtils.placeFeature(f.rowsField, f.rootInstance, PlacementRole.TABLE_ACTION).isPresent());
        assertFalse(EsmUtils.getPlaceableFeatures(f.rowsField).contains(f.rootInstance));
    }

    /** 1.2: the row type's features keep their roles. */
    @Test
    void rowTypeFeaturesAreUnchanged() {
        AuthoringFixture f = new AuthoringFixture();
        Operation rowBulk = AuthoringFixture.operation(f.row, "rowBulk", OperationType.INSTANCE);
        List<Object> placeable = EsmUtils.getPlaceableFeatures(f.rowsField);
        assertTrue(placeable.contains(rowBulk));
        List<PlacementRole> roles = EsmUtils.getPlacementRoles(f.rowsField, rowBulk);
        assertTrue(roles.contains(PlacementRole.ROW_ACTION), roles.toString());
        assertFalse(roles.contains(PlacementRole.TABLE_ACTION), roles.toString());
    }

    /** 1.3: placing equals the Designer's addOperationFormToTableActions; the form takes the owner's booleans. */
    @Test
    void placingAnOwnerOperationEqualsTheDesignerTool() {
        AuthoringFixture f = new AuthoringFixture();
        int before = f.rowsField.getTableOperations().size();
        TableOperation placed = (TableOperation) EsmUtils.placeFeature(f.rowsField, f.rootInstance, PlacementRole.TABLE_ACTION).orElseThrow();
        assertEquals(before + 1, f.rowsField.getTableOperations().size());
        assertSame(placed, f.rowsField.getTableOperations().get(before), "appended");

        AuthoringFixture d = new AuthoringFixture();
        TableOperation designer = EsmUtils.addOperationFormToTableActions(d.rowsField, d.rootInstance, false);
        assertSame(f.rootInstance, placed.getOperation());
        assertFalse(placed.isIsBulk());
        assertEquals(designer.getName(), placed.getName());
        assertEquals(designer.getLabel(), placed.getLabel());
        assertEquals(designer.getOperationForm().getName(), placed.getOperationForm().getName());
        assertEquals(designer.getOperationForm().getOperation(), placed.getOperationForm().getOperation());
        assertEquals(designer.getOperationForm().getLabel(), placed.getOperationForm().getLabel());
        assertEquals(designer.getOperationForm().getIconName(), placed.getOperationForm().getIconName());

        List<String> hiddenBy = EsmUtils.getCandidateLabels(placed.getOperationForm(), "hiddenBy");
        assertTrue(hiddenBy.stream().anyMatch(l -> l.endsWith("flag")), "owner boolean: " + hiddenBy);
        assertTrue(EsmUtils.setValue(placed.getOperationForm(), "hiddenBy", EsmUtils.findCandidateByLabel(
            placed.getOperationForm(), "hiddenBy", hiddenBy.stream().filter(l -> l.endsWith("flag")).findFirst().orElseThrow()).orElseThrow()).applied());
        assertTrue(EsmUtils.getCandidateLabels(placed.getOperationForm(), "enabledBy").stream().anyMatch(l -> l.endsWith("flag")));
    }

    /** 1.4: the feature source and the table page listing are unchanged. */
    @Test
    void featureSourceAndTablePageAreUnchanged() {
        AuthoringFixture f = new AuthoringFixture();
        assertSame(f.row, EsmUtils.getFeatureSource(f.rowsField));
        List<Object> tablePage = EsmUtils.getPlaceableFeatures(f.root.getTable());
        assertTrue(tablePage.stream().allMatch(p ->
            f.root.getAllAttributes().contains(p) || f.root.getAllRelations().contains(p) || f.root.getAllOperations().contains(p)
        ), "table page lists only its own TO's features: " + tablePage);
    }
}
