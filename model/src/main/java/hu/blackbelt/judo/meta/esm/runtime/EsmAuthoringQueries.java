package hu.blackbelt.judo.meta.esm.runtime;

/*-
 * #%L
 * Judo :: Esm :: Model :: Eclipse plugin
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

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.AccesspointFactory;
import hu.blackbelt.judo.meta.esm.accesspoint.AccesspointPackage;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorKind;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.Claim;
import hu.blackbelt.judo.meta.esm.accesspoint.impl.ActorTypeImpl;
import hu.blackbelt.judo.meta.esm.measure.DurationType;
import hu.blackbelt.judo.meta.esm.measure.DurationUnit;
import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.MeasureDefinitionTerm;
import hu.blackbelt.judo.meta.esm.measure.MeasuredType;
import hu.blackbelt.judo.meta.esm.measure.Unit;
import hu.blackbelt.judo.meta.esm.namespace.Annotation;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.namespace.Namespace;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.namespace.impl.PackageImpl;
import hu.blackbelt.judo.meta.esm.operation.InheritedOperationReference;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationFactory;
import hu.blackbelt.judo.meta.esm.operation.OperationReference;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.operation.Parameter;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.StructureFactory;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.impl.EntityTypeImpl;
import hu.blackbelt.judo.meta.esm.structure.impl.TransferObjectTypeImpl;
import hu.blackbelt.judo.meta.esm.type.BinaryType;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.DataType;
import hu.blackbelt.judo.meta.esm.type.DateType;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.PasswordType;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TimeType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.meta.esm.ui.AbstractColumnReference;
import hu.blackbelt.judo.meta.esm.ui.AbstractFilterReference;
import hu.blackbelt.judo.meta.esm.ui.ActionGroup;
import hu.blackbelt.judo.meta.esm.ui.Column;
import hu.blackbelt.judo.meta.esm.ui.Component;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.RelationColumn;
import hu.blackbelt.judo.meta.esm.ui.DataFilter;
import hu.blackbelt.judo.meta.esm.ui.Filter;
import hu.blackbelt.judo.meta.esm.ui.FilterOperationType;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.Layout;
import hu.blackbelt.judo.meta.esm.ui.MenuItem;
import hu.blackbelt.judo.meta.esm.ui.MenuItemAccess;
import hu.blackbelt.judo.meta.esm.ui.MenuItemGroup;
import hu.blackbelt.judo.meta.esm.ui.MenuItemOperation;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.PerformableAction;
import hu.blackbelt.judo.meta.esm.ui.ReferenceField;
import hu.blackbelt.judo.meta.esm.ui.SwitchView;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import hu.blackbelt.judo.meta.esm.ui.Tabular;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.ui.UiFactory;
import hu.blackbelt.judo.meta.esm.ui.UiPackage;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;
import hu.blackbelt.judo.meta.esm.ui.Widget;
import hu.blackbelt.judo.meta.esm.accesspoint.ClaimType;
import hu.blackbelt.judo.meta.esm.measure.MeasureFactory;
import hu.blackbelt.judo.meta.esm.namespace.MimeType;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceFactory;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.TypeFactory;
import hu.blackbelt.judo.meta.esm.type.TypePackage;
import hu.blackbelt.judo.meta.esm.ui.ActionButton;
import hu.blackbelt.judo.meta.esm.ui.Divider;
import hu.blackbelt.judo.meta.esm.ui.Icon;
import hu.blackbelt.judo.meta.esm.ui.Placeholder;
import hu.blackbelt.judo.meta.esm.ui.Stepper;
import hu.blackbelt.judo.meta.esm.ui.Stretch;
import hu.blackbelt.judo.meta.esm.ui.TabBar;
import hu.blackbelt.judo.meta.esm.ui.TextField;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.resource.Resource;
import java.lang.Class;
import java.util.*;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.ECollections;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.UniqueEList;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;

/**
 * Total, deterministic variants of existing {@link EsmUtils} queries, used by the authoring API only
 * (change add-esmutils-authoring-api). The originals stay unchanged because EVL and the Designer depend on them;
 * these copies never throw on incomplete elements (unbound fields, detached elements), keep declaration order,
 * and exclude bindings already used where the authoring rules require it.
 */
final class EsmAuthoringQueries {

    private EsmAuthoringQueries() {
    }

    /**
     * Gets the owner transfer object from a visual element.
     * <p>
     * Total: returns null instead of throwing when the element is detached or its page/actor is missing.
     *
     * @param visualElement the visual element
     * @return the owning transfer object type, or null
     */
    static TransferObjectType getOwnerTransferObject(
        VisualElement visualElement
    ) {
        if (visualElement instanceof Component || visualElement instanceof TableOperation) {
            EObject page = EsmUtils.getPage(visualElement);
            return page != null && page.eContainer() instanceof TransferObjectType owner ? owner : null;
        } else if (visualElement instanceof MenuItem) {
            // MenuItemOperation is a MenuItem as well
            return visualElement.eContainer() instanceof ActorType actorType ? actorType.getPrincipal() : null;
        }
        return null;
    }

    /**
     * Gets data members of a specific type from a visual element's owner.
     *
     * @param visualElement the visual element
     * @param dataType the data type class to filter by
     * @return list of matching data members
     */
    static List<DataMember> getTypedDataMembers(
        VisualElement visualElement,
        java.lang.Class<? extends DataType> dataType
    ) {
        UniqueEList<DataMember> elist = new UniqueEList<DataMember>();
        if (visualElement == null || dataType == null) {
            return elist;
        }

        DataMember dm = null;
        if (
            visualElement instanceof DataField dataField &&
            dataField.getDataFeature() != null
        ) {
            dm = dataField.getDataFeature().getMember();
        }
        final String excludedName = dm != null ? dm.getName() : null;

        TransferObjectType transfer = getOwnerTransferObject(visualElement);
        if (transfer != null) {
            transfer
                .getAllAttributes()
                .stream()
                .filter(a -> dataType.isInstance(a.getDataType()))
                .filter(a -> excludedName == null || !excludedName.equals(a.getName()))
                .filter(DataMember.class::isInstance)
                .map(DataMember.class::cast)
                .forEach(elist::add);
        }

        // Inside a row operation the row's transfer object is in scope as well (for every Tabular kind; for a
        // TransferObjectTable page it is the page TO itself, which the UniqueEList de-duplicates).
        // Table (non-row) operations rely on the owner's attributes collected above.
        TransferObjectType rowTransfer = EsmUtils.getRowOperationTransferObject(visualElement);
        if (rowTransfer != null) {
            rowTransfer
                .getAllAttributes()
                .stream()
                .filter(a -> dataType.isInstance(a.getDataType()))
                .filter(DataMember.class::isInstance)
                .map(DataMember.class::cast)
                .forEach(elist::add);
        }

        return elist;
    }

    /**
     * Gets boolean data members from a visual element's owner.
     */
    static List<DataMember> getBooleanDataMembers(
        VisualElement visualElement
    ) {
        return getTypedDataMembers(visualElement, BooleanType.class);
    }

    /**
     * Gets numeric data members from a visual element's owner.
     */
    static List<DataMember> getNumericDataMembers(
        VisualElement visualElement
    ) {
        return getTypedDataMembers(visualElement, NumericType.class);
    }

    /**
     * Gets date data members from a visual element's owner.
     */
    static List<DataMember> getDateDataMembers(
        VisualElement visualElement
    ) {
        return getTypedDataMembers(visualElement, DateType.class);
    }

    /**
     * Gets timestamp data members from a visual element's owner.
     */
    static List<DataMember> getTimestampDataMembers(
        VisualElement visualElement
    ) {
        return getTypedDataMembers(visualElement, TimestampType.class);
    }

    /**
     * Gets time data members from a visual element's owner.
     */
    static List<DataMember> getTimeDataMembers(
        VisualElement visualElement
    ) {
        return getTypedDataMembers(visualElement, TimeType.class);
    }

    /**
     * Gets available operations for a table (non-bulk table actions).
     * <p>
     * TransferObjectTable: STATIC operations of the page TO. TabularReferenceField: operations of the page TO
     * that are neither ABSTRACT nor INITIALIZER. Operations already used as non-bulk table actions are excluded.
     * Deterministic (declaration order of {@code getAllOperations}) and total (empty on incomplete tabulars).
     */
    static List<Operation> availableOperationsForTable(Tabular tabular) {
        List<Operation> ret = new UniqueEList<>();
        if (tabular == null) {
            return ret;
        }
        Set<Operation> existingOps = EsmUtils.getPlacedOperations(tabular.getTableOperations(), false);
        TransferObjectType owner = EsmUtils.getPageOwner(tabular);
        if (owner == null) {
            return ret;
        }

        if (tabular instanceof TransferObjectTable) {
            owner
                .getAllOperations()
                .stream()
                .filter(o -> o.getOperationType() == OperationType.STATIC)
                .filter(o -> !existingOps.contains(o))
                .forEach(ret::add);
        }
        if (tabular instanceof TabularReferenceField) {
            owner
                .getAllOperations()
                .stream()
                .filter(o -> o.getOperationType() != OperationType.ABSTRACT)
                .filter(o -> o.getOperationType() != OperationType.INITIALIZER)
                .filter(o -> !existingOps.contains(o))
                .forEach(ret::add);
        }
        return ret;
    }

    /**
     * Gets available operations for table rows: INSTANCE or MAPPED operations of the row TO not yet used as row
     * actions. Deterministic and total.
     */
    static List<Operation> availableOperationsForTableRow(
        Tabular tabular
    ) {
        List<Operation> ret = new UniqueEList<>();
        if (tabular == null) {
            return ret;
        }
        Set<Operation> existingOps = EsmUtils.getPlacedOperations(tabular.getRowOperations(), null);
        TransferObjectType rowOwner = EsmUtils.getRowTransferObject(tabular);
        if (rowOwner == null) {
            return ret;
        }
        rowOwner
            .getAllOperations()
            .stream()
            .filter(
                o ->
                    o.getOperationType() == OperationType.INSTANCE ||
                    o.getOperationType() == OperationType.MAPPED
            )
            .filter(o -> !existingOps.contains(o))
            .forEach(ret::add);
        return ret;
    }

    /**
     * Gets available bulk operations for a table: INSTANCE or MAPPED operations of the row TO without input and
     * output, not yet used as bulk actions. Deterministic and total.
     */
    static List<Operation> availableBulkOperationsForTable(
        Tabular tabular
    ) {
        List<Operation> ret = new UniqueEList<>();
        if (tabular == null) {
            return ret;
        }
        Set<Operation> existingOps = EsmUtils.getPlacedOperations(tabular.getTableOperations(), true);
        TransferObjectType rowOwner = EsmUtils.getRowTransferObject(tabular);
        if (rowOwner == null) {
            return ret;
        }
        rowOwner
            .getAllOperations()
            .stream()
            .filter(
                o ->
                    o.getOperationType() == OperationType.INSTANCE ||
                    o.getOperationType() == OperationType.MAPPED
            )
            .filter(o -> o.getInput() == null && o.getOutput() == null)
            .filter(o -> !existingOps.contains(o))
            .forEach(ret::add);
        return ret;
    }

    /**
     * Gets available condition attributes for an operation form.
     */
    static List<DataFeature> getAvailableConditionAttributes(
        OperationForm operationForm
    ) {
        List<DataFeature> ret = new UniqueEList<>();
        if (operationForm == null) {
            return ret;
        }
        if (
            operationForm.eContainer() instanceof TableOperation tableOperation &&
            tableOperation.isIsBulk()
        ) {
            return ret;
        }

        OperationReference opRef;
        try {
            opRef = operationForm.getOperationReference();
        } catch (RuntimeException e) {
            opRef = null; // detached form or page without transfer object
        }
        if (
            opRef == null ||
            opRef.getMember() == null ||
            !(opRef.getMember().eContainer() instanceof TransferObjectType transfer)
        ) {
            return ret;
        }

        ret.addAll(
            transfer
                .getAllAttributes()
                .stream()
                .filter(a -> (a.getDataType() instanceof BooleanType))
                .collect(Collectors.toList())
        );

        return ret;
    }

    /**
     * Gets available aggregated/composition collection relations for a RelationColumn.
     * Only returns OneWayRelationMember relations that are aggregation or composition
     * and are collections (upper != 1), to avoid N+1 select problems from associations.
     */
    static List<RelationFeature> getAvailableRelationColumnMembers(
        RelationColumn relationColumn
    ) {
        UniqueEList<RelationFeature> elist = new UniqueEList<RelationFeature>();
        if (relationColumn != null && relationColumn.eContainer() instanceof Tabular) {
            Tabular tabular = (Tabular) relationColumn.eContainer();
            TransferObjectType transfer = EsmUtils.getRowTransferObject(tabular);
            // relations already shown by another relation column of the same tabular (the column's own
            // binding stays selectable)
            Set<RelationFeature> used = tabular
                .getColumns()
                .stream()
                .filter(c -> c instanceof RelationColumn && c != relationColumn)
                .map(c -> ((RelationColumn) c).getRelationFeature())
                .filter(Objects::nonNull)
                .map(RelationFeatureReference::getMember)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
            if (transfer != null) {
                elist.addAll(
                    getAllRelationFeatures(transfer)
                        .stream()
                        .filter(r -> r instanceof OneWayRelationMember)
                        .filter(r -> {
                            OneWayRelationMember owrm = (OneWayRelationMember) r;
                            return owrm.isComposition() ||
                                   owrm.getRelationKind() == RelationKind.AGGREGATION;
                        })
                        .filter(r -> r.getUpper() != 1)
                        .filter(r -> !used.contains(r))
                        .collect(Collectors.toList())
                );
            }
        }
        return elist;
    }

    /**
     * Add super types of a given type recursively to a list.
     *
     * @param type            class
     * @param foundSuperTypes list that super types added to
     */
    private static void addSuperTypes(
        final hu.blackbelt.judo.meta.esm.structure.Class type,
        final EList<hu.blackbelt.judo.meta.esm.structure.Class> foundSuperTypes
    ) {
        final Set<hu.blackbelt.judo.meta.esm.structure.Class> newSuperTypes =
            type
                .getGeneralizations()
                .stream()
                .map(g -> (hu.blackbelt.judo.meta.esm.structure.Class) g.getTarget())
                .filter(s -> !foundSuperTypes.contains(s))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        foundSuperTypes.addAll(newSuperTypes);
        newSuperTypes.forEach(s -> addSuperTypes(s, foundSuperTypes));
    }

    /**
     * Get list of all super types of a given type. The given
     * type is included in case of circular references.
     *
     * @param type class
     * @return list of super types
     */
    static EList<
        hu.blackbelt.judo.meta.esm.structure.Class
    > getAllSuperTypes(final hu.blackbelt.judo.meta.esm.structure.Class type) {
        final EList<
            hu.blackbelt.judo.meta.esm.structure.Class
        > foundSuperTypes = new UniqueEList<>();
        addSuperTypes(type, foundSuperTypes);
        return foundSuperTypes;
    }

    /**
     * Get list of all relation features of a given type, including inherited relation features.
     *
     * @param type class
     * @return list of own and inherited relation features
     */
    static EList<RelationFeature> getAllRelationFeatures(
        final hu.blackbelt.judo.meta.esm.structure.Class type
    ) {
        EList<RelationFeature> relationFeatures = new UniqueEList<>();
        relationFeatures.addAll(type.getRelations());
        relationFeatures.addAll(
            getAllSuperTypes(type)
                .stream()
                .flatMap(e -> e.getRelations().stream())
                .collect(Collectors.toCollection(LinkedHashSet::new))
        );
        return relationFeatures;
    }

    /**
     * Get list of all data members of a given type, including inherited data members.
     *
     * @param type class
     * @return list of own and inherited data members
     */
    static EList<DataMember> getAllDataMembers(
        final hu.blackbelt.judo.meta.esm.structure.Class type
    ) {
        EList<DataMember> dataMembers = new UniqueEList<>();
        dataMembers.addAll(
            type
                .getAttributes()
                .stream()
                .filter(a -> a instanceof DataMember)
                .map(a -> (DataMember) a)
                .collect(Collectors.toCollection(LinkedHashSet::new))
        );
        dataMembers.addAll(
            getAllSuperTypes(type)
                .stream()
                .flatMap(e -> e.getAttributes().stream())
                .filter(a -> a instanceof DataMember)
                .map(a -> (DataMember) a)
                .collect(Collectors.toCollection(LinkedHashSet::new))
        );
        return dataMembers;
    }

    /**
     * Gets available data features for a RelationColumn's display attribute.
     * Returns the data members of the relation target type.
     */
    static List<DataMember> getAvailableRelationColumnDataFeatures(
        RelationColumn relationColumn
    ) {
        UniqueEList<DataMember> elist = new UniqueEList<DataMember>();
        if (relationColumn.getRelationFeature() != null) {
            RelationFeature relFeature = relationColumn.getRelationFeature().getMember();
            if (relFeature != null && relFeature.getTarget() != null) {
                elist.addAll(getAllDataMembers(relFeature.getTarget()));
            }
        }
        return elist;
    }
}
