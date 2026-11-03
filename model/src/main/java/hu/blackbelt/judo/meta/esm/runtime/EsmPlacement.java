package hu.blackbelt.judo.meta.esm.runtime;

/*-
 * #%L
 * Judo :: Esm :: Model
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

import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.PageKind;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.PlacementRole;
import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.ActionGroup;
import hu.blackbelt.judo.meta.esm.ui.Column;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.DataFilter;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.ReferenceField;
import hu.blackbelt.judo.meta.esm.ui.RelationColumn;
import hu.blackbelt.judo.meta.esm.ui.Tabular;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;

/**
 * Feature placement behind {@code EsmUtils.getFeatureSource / getPlaceableFeatures / getPlacementRoles /
 * placeFeature}: one rule for which transfer-object features can be placed where, transcribed from the
 * Designer tree tools ("Create widget...", "Create column...", "Create filter...", "Create operations...").
 * <ul>
 * <li>FIELD in a page container: non-query attributes ({@code addDataField}), non-query relations
 * ({@code addTabularReferenceField}) and operations ({@code addOperationForm}; on a form page STATIC only)
 * of the page TO that are not yet shown anywhere in the page ({@code getMissingElementsFromView/Form}).</li>
 * <li>ACTION in an action group: operations of the page TO not yet in the page.</li>
 * <li>COLUMN / FILTER in a tabular: non-query attributes of the columns / filters owner without a column /
 * filter; RELATION_COLUMN: one-way composition or aggregation relations with upper != 1 without a relation
 * column. Columns of an embedded table only when it is shown as a table ({@code isTable}).</li>
 * <li>TABLE_ACTION / ROW_ACTION / BULK_ACTION: {@code availableOperationsForTable / ...TableRow /
 * availableBulkOperationsForTable}.</li>
 * </ul>
 * "Already placed" compares members by identity (operation forms by operation name, which is what they
 * store). All queries are read-only and total.
 * <p>
 * Package-private implementation detail; the public API is the static facade on {@link EsmUtils}.
 */
final class EsmPlacement {

    private EsmPlacement() {
    }

    // ---------------------------------------------------------------- feature source

    /** The TO whose members can be placed into the container: row TO for tabulars, page TO otherwise. */
    static TransferObjectType featureSource(EObject container) {
        if (container == null) {
            return null;
        }
        if (container instanceof Tabular tabular) {
            return EsmUtils.getRowTransferObject(tabular);
        }
        return EsmUtils.getPageOwner(container);
    }

    // ---------------------------------------------------------------- already placed (total includesFeature)

    /** Whether the page that contains the element already shows the feature (identity; operations by name). */
    static boolean placedInPage(EObject element, Object feature) {
        EObject page = EsmUtils.getPage(element);
        if (page == null) {
            return false;
        }
        TreeIterator<EObject> it = page.eAllContents();
        while (it.hasNext()) {
            EObject e = it.next();
            if (e instanceof Tabular && e != page) {
                // the columns of an embedded table show the relation target's members, not the page's
                if (shows(e, feature)) {
                    return true;
                }
                it.prune();
                continue;
            }
            if (e instanceof Column) {
                continue;
            }
            if (shows(e, feature)) {
                return true;
            }
        }
        return false;
    }

    /** Whether a single widget is bound to the feature. Never throws on unbound widgets. */
    private static boolean shows(EObject widget, Object feature) {
        if (widget instanceof DataField field) {
            return field.getDataFeature() != null && field.getDataFeature().getMember() == feature;
        }
        if (widget instanceof ReferenceField field) {
            return field.getRelationFeature() != null && field.getRelationFeature().getMember() == feature;
        }
        if (widget instanceof OperationForm form && feature instanceof Operation operation) {
            return operation.getName() != null && operation.getName().equalsIgnoreCase(form.getOperation());
        }
        return false;
    }

    private static boolean hasColumn(Tabular tabular, DataFeature attribute) {
        return tabular.getColumns().stream().anyMatch(c ->
            c instanceof DataColumn column && column.getDataFeature() != null && column.getDataFeature().getMember() == attribute);
    }

    private static boolean hasRelationColumn(Tabular tabular, RelationFeature relation) {
        return tabular.getColumns().stream().anyMatch(c ->
            c instanceof RelationColumn column && column.getRelationFeature() != null && column.getRelationFeature().getMember() == relation);
    }

    private static boolean hasFilter(Tabular tabular, DataFeature attribute) {
        return tabular.getFilters().stream().anyMatch(f ->
            f instanceof DataFilter filter && filter.getDataFeature() != null && filter.getDataFeature().getMember() == attribute);
    }

    private static boolean columnsAllowed(Tabular tabular) {
        return !(tabular instanceof TabularReferenceField field) || safeIsTable(field);
    }

    private static boolean safeIsTable(TabularReferenceField field) {
        try {
            return field.isTable();
        } catch (RuntimeException e) {
            return false;
        }
    }

    // ---------------------------------------------------------------- roles

    /** Legal roles for placing the feature into the container, default role first; empty when none. */
    static List<PlacementRole> roles(EObject container, Object feature) {
        List<PlacementRole> roles = new ArrayList<>();
        TransferObjectType source = featureSource(container);
        if (source == null || feature == null) {
            return roles;
        }
        if (container instanceof Tabular tabular) {
            if (feature instanceof DataFeature attribute && !attribute.isIsQuery() && source.getAllAttributes().contains(attribute)) {
                if (columnsAllowed(tabular) && !hasColumn(tabular, attribute)) {
                    roles.add(PlacementRole.COLUMN);
                }
                if (!hasFilter(tabular, attribute)) {
                    roles.add(PlacementRole.FILTER);
                }
            } else if (feature instanceof RelationFeature relation && source.getAllRelations().contains(relation)) {
                if (
                    columnsAllowed(tabular) &&
                    relation instanceof OneWayRelationMember oneWay &&
                    (oneWay.isComposition() || oneWay.getRelationKind() == RelationKind.AGGREGATION) &&
                    relation.getUpper() != 1 &&
                    !hasRelationColumn(tabular, relation)
                ) {
                    roles.add(PlacementRole.RELATION_COLUMN);
                }
            } else if (feature instanceof Operation operation) {
                if (EsmAuthoringQueries.availableOperationsForTable(tabular).contains(operation)) {
                    roles.add(PlacementRole.TABLE_ACTION);
                }
                if (EsmAuthoringQueries.availableOperationsForTableRow(tabular).contains(operation)) {
                    roles.add(PlacementRole.ROW_ACTION);
                }
                if (EsmAuthoringQueries.availableBulkOperationsForTable(tabular).contains(operation)) {
                    roles.add(PlacementRole.BULK_ACTION);
                }
            }
            return roles;
        }
        if (container instanceof ActionGroup) {
            if (feature instanceof Operation operation && source.getAllOperations().contains(operation) && !placedInPage(container, operation)) {
                roles.add(PlacementRole.ACTION);
            }
            return roles;
        }
        if (container instanceof Container) {
            boolean formPage = EsmUtils.getPage(container) instanceof TransferObjectForm;
            boolean placeable = false;
            if (feature instanceof DataFeature attribute) {
                placeable = !attribute.isIsQuery() && source.getAllAttributes().contains(attribute);
            } else if (feature instanceof RelationFeature relation) {
                placeable = !relation.isIsQuery() && source.getAllRelations().contains(relation);
            } else if (feature instanceof Operation operation) {
                placeable = source.getAllOperations().contains(operation) &&
                    (!formPage || operation.getOperationType() == OperationType.STATIC);
            }
            if (placeable && !placedInPage(container, feature)) {
                roles.add(PlacementRole.FIELD);
            }
        }
        return roles;
    }

    /** Every feature of the source with at least one role, in declaration order (attributes, relations, operations). */
    static List<Object> placeableFeatures(EObject container) {
        TransferObjectType source = featureSource(container);
        List<Object> result = new ArrayList<>();
        if (source == null) {
            return result;
        }
        Set<Object> features = new LinkedHashSet<>();
        features.addAll(source.getAllAttributes());
        features.addAll(source.getAllRelations());
        features.addAll(source.getAllOperations());
        if (container instanceof TabularReferenceField tabular) {
            // the Designer's "Create operations..." tool on an embedded table also offers the page owner's
            // operations as table actions (availableOperationsForTable); after the row type's features
            features.addAll(EsmAuthoringQueries.availableOperationsForTable(tabular));
        }
        for (Object feature : features) {
            if (!roles(container, feature).isEmpty()) {
                result.add(feature);
            }
        }
        return result;
    }

    // ---------------------------------------------------------------- placing

    /** Places the feature with the existing creators; empty (model unchanged) for an illegal combination. */
    static Optional<EObject> place(EObject container, Object feature, PlacementRole role) {
        if (role == null || !roles(container, feature).contains(role)) {
            return Optional.empty();
        }
        EObject created = switch (role) {
            case FIELD -> {
                Container c = (Container) container;
                if (feature instanceof DataFeature attribute) {
                    yield EsmUtils.addDataField(c, attribute);
                } else if (feature instanceof RelationFeature relation) {
                    yield EsmUtils.addTabularReferenceField(c, relation);
                } else {
                    yield EsmUtils.addOperationForm(c, (Operation) feature);
                }
            }
            case ACTION -> EsmUtils.addOperationFormToActionGroup((ActionGroup) container, (Operation) feature);
            case COLUMN -> EsmUtils.addDataColumn((Tabular) container, (DataFeature) feature);
            case FILTER -> EsmUtils.addDataFilter((Tabular) container, (DataFeature) feature);
            case RELATION_COLUMN -> EsmUtils.addRelationColumn((Tabular) container, (RelationFeature) feature);
            case TABLE_ACTION -> EsmUtils.addOperationFormToTableActions((Tabular) container, (Operation) feature, false);
            case BULK_ACTION -> EsmUtils.addOperationFormToTableActions((Tabular) container, (Operation) feature, true);
            case ROW_ACTION -> EsmUtils.addOperationFormToTableRowActions((Tabular) container, (Operation) feature);
        };
        return Optional.ofNullable(created);
    }

    // ---------------------------------------------------------------- page subset fill

    /**
     * Fills the selected pages exactly as {@code addFeaturesToRepresentations(TransferObjectType)} fills them,
     * including its order and its column-then-filter check (the filter check sees the column just added).
     */
    static boolean fill(TransferObjectType to, Set<PageKind> pages) {
        if (pages == null || pages.isEmpty()) {
            return true;
        }
        boolean view = pages.contains(PageKind.VIEW) && to.getView() != null;
        boolean form = pages.contains(PageKind.FORM) && to.getForm() != null;
        boolean table = pages.contains(PageKind.TABLE) && to.getTable() != null;
        for (DataFeature attr : to.getAllAttributes()) {
            if (!attr.isIsQuery()) {
                if (view && !to.getView().includesFeature(attr)) {
                    EsmUtils.addDataField(to.getView(), attr);
                }
                if (form && !to.getForm().includesFeature(attr)) {
                    EsmUtils.addDataField(to.getForm(), attr);
                }
                if (table && !to.getTable().includesFeature(attr)) {
                    EsmUtils.addDataColumn(to.getTable(), attr);
                }
                if (table && !to.getTable().includesFeature(attr)) {
                    EsmUtils.addDataFilter(to.getTable(), attr);
                }
            }
        }
        for (RelationFeature rel : to.getAllRelations()) {
            if (!rel.isIsQuery()) {
                if (view && !to.getView().includesFeature(rel)) {
                    EsmUtils.addTabularReferenceField(to.getView(), rel);
                }
                if (form && !to.getForm().includesFeature(rel)) {
                    EsmUtils.addTabularReferenceField(to.getForm(), rel);
                }
            }
        }
        for (Operation op : to.getAllOperations()) {
            if (view && !to.getView().includesFeature(op)) {
                EsmUtils.addOperationForm(to.getView(), op);
            }
        }
        return true;
    }
}
