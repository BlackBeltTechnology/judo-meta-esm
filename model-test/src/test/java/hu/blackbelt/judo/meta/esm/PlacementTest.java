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
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.PageKind;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.PlacementRole;
import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.junit.jupiter.api.Test;

/** Tasks 3.2–3.4: feature source, placeable features, roles, placeFeature and the page-subset fill. */
class PlacementTest {

    private static String serialise(AuthoringFixture f) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        f.esmModel.getResource().save(out, null);
        return out.toString();
    }

    @Test
    void featureSource() {
        AuthoringFixture f = new AuthoringFixture();
        assertSame(f.row, EsmUtils.getFeatureSource(f.rowsField), "embedded table: relation target");
        assertSame(f.root, EsmUtils.getFeatureSource(f.root.getTable()), "table page: page TO");
        assertSame(f.root, EsmUtils.getFeatureSource(EsmUtils.addGroup(f.root.getView())));
        assertEquals(null, EsmUtils.getFeatureSource(hu.blackbelt.judo.meta.esm.ui.UiFactory.eINSTANCE.createGroup()));
    }

    @Test
    void attributeInAViewGroupIsAField() {
        AuthoringFixture f = new AuthoringFixture();
        Group group = EsmUtils.addGroup(f.root.getView());
        DataMember fresh = AuthoringFixture.transientAttribute(f.root, "fresh", f.stringType);
        assertEquals(List.of(PlacementRole.FIELD), EsmUtils.getPlacementRoles(group, fresh));
        assertTrue(EsmUtils.getPlaceableFeatures(group).contains(fresh));
        assertEquals(List.of(), EsmUtils.getPlacementRoles(group, f.title), "already shown in the view (titleField)");
        assertFalse(EsmUtils.getPlaceableFeatures(group).contains(f.title));
    }

    @Test
    void columnAlreadyPresentStaysPlaceableAsFilter() {
        AuthoringFixture f = new AuthoringFixture();
        // the embedded table was created with columns and filters for the row TO's attributes
        assertEquals(List.of(), EsmUtils.getPlacementRoles(f.rowsField, f.rowName));
        DataMember fresh = AuthoringFixture.transientAttribute(f.row, "fresh", f.stringType);
        List<PlacementRole> before = EsmUtils.getPlacementRoles(f.rowsField, fresh);
        assertEquals(List.of(PlacementRole.COLUMN, PlacementRole.FILTER), before);
        assertTrue(EsmUtils.placeFeature(f.rowsField, fresh, PlacementRole.COLUMN).isPresent());
        List<PlacementRole> after = EsmUtils.getPlacementRoles(f.rowsField, fresh);
        assertFalse(after.contains(PlacementRole.COLUMN));
        assertTrue(after.contains(PlacementRole.FILTER));
    }

    @Test
    void inheritedMemberWithTheSameNameIsComparedByIdentity() {
        AuthoringFixture f = new AuthoringFixture();
        TransferObjectType sub = EsmTestFixture.mappedTo(f.p, "Sub", f.rootEntity);
        EsmUtils.addSuperType(sub, f.root);
        EsmUtils.fixTransferUi(sub);
        DataMember local = AuthoringFixture.transientAttribute(sub, "title", f.stringType);
        List<DataFeature> titles = sub.getAllAttributes().stream().filter(a -> "title".equals(a.getName())).toList();
        assertTrue(titles.contains(local));
        assertTrue(EsmUtils.placeFeature(sub.getView(), local, PlacementRole.FIELD).isPresent());
        for (DataFeature other : titles) {
            if (other != local) {
                assertEquals(List.of(PlacementRole.FIELD), EsmUtils.getPlacementRoles(sub.getView(), other), "inherited title");
            }
        }
        assertEquals(List.of(), EsmUtils.getPlacementRoles(sub.getView(), local));
    }

    @Test
    void instanceOperationOnATablePage() {
        AuthoringFixture f = new AuthoringFixture();
        Operation op = AuthoringFixture.operation(f.root, "archive", OperationType.INSTANCE);
        List<PlacementRole> roles = EsmUtils.getPlacementRoles(f.root.getTable(), op);
        assertTrue(roles.contains(PlacementRole.ROW_ACTION), roles.toString());
        assertTrue(roles.contains(PlacementRole.BULK_ACTION), roles.toString());
        assertFalse(roles.contains(PlacementRole.TABLE_ACTION));
        assertEquals(PlacementRole.ROW_ACTION, roles.get(0), "default role first");
        assertEquals(List.of(PlacementRole.TABLE_ACTION), EsmUtils.getPlacementRoles(f.root.getTable(), AuthoringFixture.operation(f.root, "create", OperationType.STATIC)));
    }

    @Test
    void rowActionPlacement() {
        AuthoringFixture f = new AuthoringFixture();
        Operation op = AuthoringFixture.operation(f.root, "archive", OperationType.INSTANCE);
        Optional<EObject> placed = EsmUtils.placeFeature(f.root.getTable(), op, PlacementRole.ROW_ACTION);
        TableOperation action = (TableOperation) placed.orElseThrow();
        assertTrue(f.root.getTable().getRowOperations().contains(action));
        assertSame(op, action.getOperation());
        assertEquals("archive", action.getOperationForm().getOperation());
        assertFalse(EsmUtils.getPlacementRoles(f.root.getTable(), op).contains(PlacementRole.ROW_ACTION), "now placed");
    }

    @Test
    void fieldPlacementUsesTheCreators() {
        AuthoringFixture f = new AuthoringFixture();
        Group group = EsmUtils.addGroup(f.root.getView());
        DataMember fresh = AuthoringFixture.transientAttribute(f.root, "fresh", f.stringType);
        DataField field = (DataField) EsmUtils.placeFeature(group, fresh, PlacementRole.FIELD).orElseThrow();
        assertSame(fresh, field.getDataFeature().getMember());
        assertTrue(group.getComponents().contains(field));
        assertTrue(EsmUtils.placeFeature(group, f.rootStatic, PlacementRole.FIELD).isPresent(), "operation form in a view");
    }

    @Test
    void illegalRoleLeavesTheModelUnchanged() throws Exception {
        AuthoringFixture f = new AuthoringFixture();
        String before = serialise(f);
        assertTrue(EsmUtils.placeFeature(f.rowsField, f.rowName, PlacementRole.ROW_ACTION).isEmpty());
        assertTrue(EsmUtils.placeFeature(f.rowsField, f.rowName, PlacementRole.COLUMN).isEmpty(), "column exists");
        assertTrue(EsmUtils.placeFeature(f.root.getView(), f.title, PlacementRole.FIELD).isEmpty(), "already placed");
        assertTrue(EsmUtils.placeFeature(f.root.getForm(), f.rootInstance, PlacementRole.FIELD).isEmpty(), "forms: STATIC only");
        assertTrue(EsmUtils.placeFeature(f.rowsField, f.rowName, null).isEmpty());
        assertEquals(before, serialise(f));
    }

    // ---------------------------------------------------------------- 3.4

    /** Structural signature of a page: class, name and bound member of every element, in containment order. */
    private static List<String> signature(EObject page) {
        List<String> result = new ArrayList<>();
        page.eAllContents().forEachRemaining(e -> {
            StringBuilder sb = new StringBuilder(e.eClass().getName());
            EStructuralFeature name = e.eClass().getEStructuralFeature("name");
            if (name != null) {
                sb.append(' ').append(e.eGet(name));
            }
            result.add(sb.toString());
        });
        return result;
    }

    @Test
    void subsetFillEqualsTheFullFillPerPage() {
        AuthoringFixture full = new AuthoringFixture();
        EsmUtils.addFeaturesToRepresentations(full.root);
        for (PageKind kind : PageKind.values()) {
            AuthoringFixture subset = new AuthoringFixture();
            List<String> viewBefore = signature(subset.root.getView());
            List<String> formBefore = signature(subset.root.getForm());
            List<String> tableBefore = signature(subset.root.getTable());
            EsmUtils.addFeaturesToRepresentations(subset.root, Set.of(kind));
            assertEquals(kind == PageKind.VIEW ? signature(full.root.getView()) : viewBefore, signature(subset.root.getView()), kind + ": view");
            assertEquals(kind == PageKind.FORM ? signature(full.root.getForm()) : formBefore, signature(subset.root.getForm()), kind + ": form");
            assertEquals(kind == PageKind.TABLE ? signature(full.root.getTable()) : tableBefore, signature(subset.root.getTable()), kind + ": table");
        }
        AuthoringFixture all = new AuthoringFixture();
        EsmUtils.addFeaturesToRepresentations(all.root, Set.of(PageKind.values()));
        assertEquals(signature(full.root.getView()), signature(all.root.getView()));
        assertEquals(signature(full.root.getTable()), signature(all.root.getTable()));
    }
}
