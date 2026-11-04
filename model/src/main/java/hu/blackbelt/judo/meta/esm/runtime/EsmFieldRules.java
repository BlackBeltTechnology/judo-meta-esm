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

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.AccessType;
import hu.blackbelt.judo.meta.esm.accesspoint.AccesspointPackage;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorKind;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.NamespacePackage;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationPackage;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.operation.Parameter;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.ConnectorFeature;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RangeType;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.StructurePackage;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.BinaryType;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.DateType;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.esm.type.TimeType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.meta.esm.ui.ActionGroup;
import hu.blackbelt.judo.meta.esm.ui.BooleanWidget;
import hu.blackbelt.judo.meta.esm.ui.ConfirmationType;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.PerformableAction;
import hu.blackbelt.judo.meta.esm.ui.RelationColumn;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TextWidget;
import hu.blackbelt.judo.meta.esm.ui.TitleFrom;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.ui.UiPackage;
import hu.blackbelt.judo.meta.esm.ui.Widget;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EStructuralFeature;

/**
 * Declarative per-(EClass, feature) rule table: candidates, applicability, editability, clearability,
 * labels and value conversion. Lookup walks the element class and its supertypes breadth-first; the most
 * specific registration wins.
 * <p>
 * Feature names are either structural feature names of the class or virtual feature names (see
 * {@link VirtualFeature}). Rules are registered once, at class initialisation, by the area registrars
 * ({@link EsmCandidates#register()}); the table is immutable afterwards.
 * <p>
 * Package-private implementation detail; the public API is the static facade on {@link EsmUtils}.
 * <p>
 * <b>Field metadata</b> (merged from the former EsmFieldMetadata):
 * Field metadata: applicability (the Designer shows the field) and editability (the Designer enables it),
 * transcribed from the {@code esm.odesign} properties view: page/group {@code preconditionExpression}s for
 * applicability, widget {@code isEnabledExpression}s for editability. Each registration names the odesign
 * widget or group it comes from.
 * <p>
 * Not transcribed, because they depend on the Sirius selection rather than the element: the Column/Filter
 * label, name and icon conditions ({@code input.getOriginalSelection()}), the inherited-operation fault list
 * condition ({@code getDiagramElementName}), creation-dialog widgets, and display-only labels.
 * <p>
 * Package-private implementation detail; the public API is the static facade on {@link EsmUtils}.
 */
final class EsmFieldRules {

    /** Rule for one (EClass, feature). Every part is optional; absent parts fall back to defaults. */
    static final class FieldRule {

        final EClass eClass;
        final String feature;
        Function<EObject, List<?>> candidates;
        Predicate<EObject> applicable;
        String applicableText = "";
        Predicate<EObject> editable;
        Boolean unsettable;
        BiFunction<EObject, Object, String> label;
        BiFunction<EObject, Object, Object> featureValue;

        FieldRule(EClass eClass, String feature) {
            this.eClass = eClass;
            this.feature = feature;
        }

        /** Candidates for the element, as registered; null when the rule declares none. */
        Function<EObject, List<?>> candidates() {
            return candidates;
        }
    }

    /** Fluent registration of one rule. */
    static final class Registration {

        private final FieldRule rule;

        private Registration(FieldRule rule) {
            this.rule = rule;
        }

        @SuppressWarnings("unchecked")
        <T extends EObject> Registration candidates(java.lang.Class<T> type, Function<T, List<?>> candidates) {
            rule.candidates = self -> type.isInstance(self) ? candidates.apply((T) self) : List.of();
            return this;
        }

        @SuppressWarnings("unchecked")
        <T extends EObject> Registration applicable(java.lang.Class<T> type, Predicate<T> applicable, String text) {
            rule.applicable = self -> type.isInstance(self) && applicable.test((T) self);
            rule.applicableText = text == null ? "" : text;
            return this;
        }

        @SuppressWarnings("unchecked")
        <T extends EObject> Registration editable(java.lang.Class<T> type, Predicate<T> editable) {
            rule.editable = self -> type.isInstance(self) && editable.test((T) self);
            return this;
        }

        Registration unsettable() {
            rule.unsettable = Boolean.TRUE;
            return this;
        }

        Registration label(BiFunction<EObject, Object, String> label) {
            rule.label = label;
            return this;
        }

        Registration featureValue(BiFunction<EObject, Object, Object> featureValue) {
            rule.featureValue = featureValue;
            return this;
        }
    }

    private static final Map<EClass, Map<String, FieldRule>> RULES = new LinkedHashMap<>();
    private static volatile boolean initialized;

    private EsmFieldRules() {
    }

    /**
     * Registers (or extends) the rule for {@code feature} on {@code eClass}. Only called from the registrars
     * during initialisation.
     */
    static Registration register(EClass eClass, String feature) {
        FieldRule rule = RULES
            .computeIfAbsent(eClass, k -> new LinkedHashMap<>())
            .computeIfAbsent(feature, k -> new FieldRule(eClass, feature));
        return new Registration(rule);
    }

    private static void ensureInitialized() {
        if (!initialized) {
            synchronized (EsmFieldRules.class) {
                if (!initialized) {
                    EsmCandidates.register();
                    EsmFieldEditor.register();
                    registerMetadata();
                    initialized = true;
                }
            }
        }
    }

    /**
     * The rule for {@code feature} on {@code eClass}, merged over the class and its supertypes: each part
     * (candidates, applicability, editability, clearability, label, value conversion) comes from the most
     * specific class that defines it. Empty when no class in the hierarchy has a rule for the feature.
     */
    static Optional<FieldRule> lookup(EClass eClass, String feature) {
        if (eClass == null || feature == null) {
            return Optional.empty();
        }
        ensureInitialized();
        FieldRule merged = null;
        for (EClass candidate : hierarchy(eClass)) {
            Map<String, FieldRule> rules = RULES.get(candidate);
            FieldRule rule = rules == null ? null : rules.get(feature);
            if (rule == null) {
                continue;
            }
            if (merged == null) {
                merged = new FieldRule(rule.eClass, feature);
            }
            if (merged.candidates == null) {
                merged.candidates = rule.candidates;
            }
            if (merged.applicable == null && rule.applicable != null) {
                merged.applicable = rule.applicable;
                merged.applicableText = rule.applicableText;
            }
            if (merged.editable == null) {
                merged.editable = rule.editable;
            }
            if (merged.unsettable == null) {
                merged.unsettable = rule.unsettable;
            }
            if (merged.label == null) {
                merged.label = rule.label;
            }
            if (merged.featureValue == null) {
                merged.featureValue = rule.featureValue;
            }
        }
        return Optional.ofNullable(merged);
    }

    /** Every (class, feature) that has a rule, in registration order. */
    static Map<EClass, Set<String>> registeredFeatures() {
        ensureInitialized();
        Map<EClass, Set<String>> result = new LinkedHashMap<>();
        RULES.forEach((k, v) -> result.put(k, Collections.unmodifiableSet(v.keySet())));
        return Collections.unmodifiableMap(result);
    }

    /** The class followed by its supertypes, breadth-first, without duplicates. */
    static List<EClass> hierarchy(EClass eClass) {
        List<EClass> result = new java.util.ArrayList<>();
        Set<EClass> seen = new HashSet<>();
        Deque<EClass> queue = new ArrayDeque<>();
        queue.add(eClass);
        while (!queue.isEmpty()) {
            EClass current = queue.poll();
            if (seen.add(current)) {
                result.add(current);
                queue.addAll(current.getESuperTypes());
            }
        }
        return result;
    }

    // ---------------------------------------------------------------- field metadata


    /** Widget types whose name is computed from the bound feature (or operation). */
    static final Set<EClass> DERIVED_NAME = Set.of(
        UiPackage.Literals.DATA_FIELD,
        UiPackage.Literals.REFERENCE_FIELD,
        UiPackage.Literals.OPERATION_FORM,
        UiPackage.Literals.DATA_COLUMN,
        UiPackage.Literals.DATA_FILTER,
        UiPackage.Literals.RELATION_COLUMN
    );

    /** Of {@link #DERIVED_NAME}: types that keep a manually set name and derive it only when empty. */
    static final Set<EClass> NAME_FALLBACK = Set.of(
        UiPackage.Literals.DATA_FIELD,
        UiPackage.Literals.REFERENCE_FIELD,
        UiPackage.Literals.OPERATION_FORM
    );


    // ---------------------------------------------------------------- registration

    static void registerMetadata() {
        registerAttributes();
        registerRelations();
        registerOperations();
        registerAccessPoints();
        registerWidgets();
        registerViews();
    }

    private static <T extends EObject> void applicable(EClass eClass, String feature, Class<T> type, Predicate<T> p, String text) {
        EsmFieldRules.register(eClass, feature).applicable(type, p, text);
    }

    private static <T extends EObject> void editable(EClass eClass, String feature, Class<T> type, Predicate<T> p) {
        EsmFieldRules.register(eClass, feature).editable(type, p);
    }

    private static boolean inEntity(EObject member) {
        return member.eContainer() instanceof EntityType;
    }

    /** A non-query member of a transfer object (not an entity): the TransferObjectAttribute/Relation pages. */
    private static boolean inTransferObject(EObject member) {
        return member.eContainer() instanceof TransferObjectType && !(member.eContainer() instanceof EntityType);
    }

    private static boolean mappedReadOnly(DataMember m) {
        return m.getMemberType() == MemberType.MAPPED && m.isReadOnly();
    }

    private static boolean mappedReadOnly(RelationFeature r) {
        return r.getMemberType() == MemberType.MAPPED && r.isReadOnly();
    }

    private static void registerAttributes() {
        EClass dataMember = StructurePackage.Literals.DATA_MEMBER;
        // EntityAttribute::DerivedGroup (memberType=DERIVED) / ::StoredGroup (memberType=STORED); queries
        // (PrimitveQuery::BasicGroup) always show their getter expression
        applicable(dataMember, "getterExpression", DataMember.class,
            m -> !inEntity(m) || m.isIsQuery() || m.getMemberType() == MemberType.DERIVED, "memberType=DERIVED");
        applicable(dataMember, "identifier", DataMember.class,
            m -> !inEntity(m) || m.isIsQuery() || m.getMemberType() == MemberType.STORED, "memberType=STORED");
        // TransferObjectAttribute::TransientGroup (TRANSIENT) / ::MappedGroup (MAPPED, read-only) /
        // ::MappedWithDefaultGroup (MAPPED, editable)
        applicable(dataMember, "required", DataMember.class,
            m -> m.isIsQuery() ? true : inEntity(m) ? m.getMemberType() == MemberType.STORED
                : !inTransferObject(m) || m.getMemberType() == MemberType.TRANSIENT || mappedReadOnly(m),
            "entity: memberType=STORED; transfer object: memberType=TRANSIENT, or MAPPED and read-only");
        applicable(dataMember, "defaultExpression", DataMember.class,
            m -> m.isIsQuery() ? true : inEntity(m) ? m.getMemberType() == MemberType.STORED
                : !inTransferObject(m) || m.getMemberType() == MemberType.TRANSIENT ||
                    (m.getMemberType() == MemberType.MAPPED && !m.isReadOnly()),
            "entity: memberType=STORED; transfer object: memberType=TRANSIENT, or MAPPED and editable");
        applicable(dataMember, "binding", DataMember.class,
            m -> !inTransferObject(m) || m.isIsQuery() || mappedReadOnly(m), "memberType=MAPPED and read-only");
        // EntityAttribute::StoredGroup::Required: disabled for DERIVED
        editable(dataMember, "required", DataMember.class, m -> !inEntity(m) || m.getMemberType() != MemberType.DERIVED);
        // TransferObjectAttribute::TransientGroup::Binding: enabled for MAPPED read-only members
        editable(dataMember, "binding", DataMember.class, m -> !inTransferObject(m) || mappedReadOnly(m));
    }

    private static boolean entityOneWay(RelationFeature r) {
        return inEntity(r) && r instanceof OneWayRelationMember && !r.isIsQuery();
    }

    private static void registerRelations() {
        EClass relation = StructurePackage.Literals.RELATION_FEATURE;
        // OneWayRelation::DerivedGroup (DERIVED) / ::StoredGroup (STORED); TwoWayRelation::SourceGroup is unconditional
        applicable(relation, "getterExpression", RelationFeature.class,
            r -> !entityOneWay(r) || r.getMemberType() == MemberType.DERIVED, "memberType=DERIVED");
        applicable(relation, "reverseCascadeDelete", RelationFeature.class,
            r -> !entityOneWay(r) || r.getMemberType() == MemberType.STORED, "memberType=STORED");
        // entity: OneWayRelation::StoredGroup; transfer object: TransferObjectRelation::TransientGroup (TRANSIENT)
        // / ::MappedWithDefaultGroup (MAPPED, editable)
        for (String f : List.of("defaultExpression", "rangeType", "rangeExpression")) {
            applicable(relation, f, RelationFeature.class,
                r -> entityOneWay(r) ? r.getMemberType() == MemberType.STORED
                    : !inTransferObject(r) || r.isIsQuery() || r.getMemberType() == MemberType.TRANSIENT ||
                        (r.getMemberType() == MemberType.MAPPED && !r.isReadOnly()),
                "entity: memberType=STORED; transfer object: memberType=TRANSIENT, or MAPPED and editable");
        }
        // TransferObjectRelation::MappedGroup: binding of MAPPED read-only relations
        applicable(relation, "binding", RelationFeature.class,
            r -> !inTransferObject(r) || r.isIsQuery() || mappedReadOnly(r), "memberType=MAPPED and read-only");
        // OneWayRelation::StoredGroup::RangeExpression: enabled for rangeType=DERIVED
        editable(relation, "rangeExpression", RelationFeature.class, r -> r.getRangeType() == RangeType.DERIVED);
        // OneWayRelation::StoredGroup::ReverseCascadeDelete: not for compositions, single-valued only
        editable(relation, "reverseCascadeDelete", RelationFeature.class, r -> !r.isComposition() && r.getUpper() == 1);
        // OneWayRelation::CRUDGroup::Createable: target not abstract, not a derived one-way relation
        editable(relation, "createable", RelationFeature.class,
            r -> !(r.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.Class t && t.isAbstract()) &&
                !(r instanceof OneWayRelationMember o && o.getMemberType() == MemberType.DERIVED));
        // TransferObjectRelation::MappedGroup::Binding
        editable(relation, "binding", RelationFeature.class, r -> !inTransferObject(r) || r.getMemberType() == MemberType.MAPPED);
        // TransferObjectRelation::MappedGroup::StaticCreate
        editable(relation, "staticCreateAccess", RelationFeature.class,
            r -> !r.isComposition() &&
                (r.getRelationKind() == RelationKind.ASSOCIATION || r.getRelationKind() == RelationKind.AGGREGATION) &&
                (r.getMemberType() == MemberType.STORED ||
                    (r.getMemberType() == MemberType.MAPPED && r instanceof OneWayRelationMember o &&
                        o.getBinding() != null && o.getBinding().getMemberType() == MemberType.STORED)));
        // TransferObjectType::FilterGroup: mapped transfer objects only
        applicable(StructurePackage.Literals.TRANSFER_OBJECT_TYPE, "filter", TransferObjectType.class,
            TransferObjectType::isMapped, "mapped");
        // EntityType::CRUDGroup::Createable: not for abstract entities
        editable(StructurePackage.Literals.ENTITY_TYPE, "createable", EntityType.class, e -> !e.isAbstract());
    }

    private static void registerOperations() {
        EClass operation = OperationPackage.Literals.OPERATION;
        // Operation::TransferObjectMappedGroup: binding of MAPPED transfer-object operations
        applicable(operation, "binding", Operation.class,
            o -> !(o.eContainer() instanceof EntityType) && o.getOperationType() == OperationType.MAPPED,
            "operationType=MAPPED in a transfer object");
        // operationBody: disabled with a custom implementation
        editable(operation, "body", Operation.class, o -> !o.isCustomImplementation());
        EClass parameter = OperationPackage.Literals.PARAMETER;
        // Operation::InputGroup::RangeType: enabled for a mapped input type
        editable(parameter, "rangeType", Parameter.class,
            p -> p.getTarget() instanceof TransferObjectType t && t.isMapped());
        // Operation::InputGroup::RangeExpression: enabled for rangeType=DERIVED
        editable(parameter, "rangeExpression", Parameter.class, p -> p.getRangeType() == RangeType.DERIVED);
    }

    private static void registerAccessPoints() {
        EClass access = AccesspointPackage.Literals.ACCESS;
        // Access::BasicGroup::GetterExpression: derived accesses only
        editable(access, "getterExpression", Access.class, a -> a.getAccessType() == AccessType.DERIVED);
        // Access::CRUDGroup::Createable: not for abstract targets
        editable(access, "createable", Access.class,
            a -> !(a.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.Class t && t.isAbstract()));

        EClass actor = AccesspointPackage.Literals.ACTOR_TYPE;
        // ActorType::AnonymousGroup / ::RealmGroup
        applicable(actor, "anonymous", ActorType.class, ActorType::isEffectiveAnonymous, "effectively anonymous");
        for (String realm : List.of("realm", "managed", "claims", "supportGuestAccess")) {
            applicable(actor, realm, ActorType.class, a -> !a.isEffectiveAnonymous(), "not anonymous");
        }
        // ActorType::RealmGroup::Anonymous / ::Managed
        editable(actor, "anonymous", ActorType.class, a -> a.getPrincipal() == null || !a.getPrincipal().isMapped());
        editable(actor, "managed", ActorType.class, a -> a.getPrincipal() != null && a.getPrincipal().isMapped());
        // ActorType::ThemeGroup and the theme pickers: human actors only
        for (String theme : List.of(
            "defaultLanguage", "applicationLogo", "applicationTitle", "applicationBackgroundImage", "menuOrientation",
            "applicationIcon", "primaryColor", "secondaryColor", "textPrimaryColor", "textSecondaryColor",
            "backgroundColor", "subtitleColor", "paperBackgroundColor"
        )) {
            applicable(actor, theme, ActorType.class, a -> a.getKind() == ActorKind.HUMAN, "kind=HUMAN");
        }
    }

    private static Primitive boundType(DataField field) {
        return field.getDataFeature() != null && field.getDataFeature().getMember() != null
            ? field.getDataFeature().getMember().getDataType()
            : null;
    }

    private static boolean notInTableOperation(EObject element) {
        return !(element.eContainer() instanceof TableOperation);
    }

    private static void registerWidgets() {
        EClass dataField = UiPackage.Literals.DATA_FIELD;
        // VisualElement::DataField::<Type> groups: by the exact type of the bound attribute (oclIsTypeOf)
        for (String f : List.of("textWidget", "textMultiLine", "textMask", "isTypeAheadField", "textCountCharacters")) {
            applicable(dataField, f, DataField.class, d -> boundType(d) != null && boundType(d).eClass() == hu.blackbelt.judo.meta.esm.type.TypePackage.Literals.STRING_TYPE, "dataType=StringType");
        }
        applicable(dataField, "enumWidget", DataField.class, d -> boundType(d) instanceof EnumerationType, "dataType=EnumerationType");
        for (String f : List.of("booleanWidget", "valueLabelPlacement")) {
            applicable(dataField, f, DataField.class, d -> boundType(d) instanceof BooleanType, "dataType=BooleanType");
        }
        applicable(dataField, "formatValue", DataField.class, d -> boundType(d) instanceof NumericType, "dataType=NumericType");
        for (String f : List.of("minValueBy", "maxValueBy")) {
            applicable(dataField, f, DataField.class,
                d -> boundType(d) instanceof NumericType || boundType(d) instanceof DateType ||
                    boundType(d) instanceof TimeType || boundType(d) instanceof TimestampType,
                "dataType=NumericType|DateType|TimeType|TimestampType");
            // VisualElement::DataField::<Type>::Min/MaxValueBy: isWidgetNotInTableOperation
            editable(dataField, f, DataField.class, EsmFieldRules::notInTableOperation);
        }
        // VisualElement::DataField::String::Mask
        editable(dataField, "textMask", DataField.class, d -> !d.isTextMultiLine() && d.getTextWidget() == TextWidget.INPUT);
        // VisualElement::PropertiesGroup::ValueLabelPlacement
        editable(dataField, "valueLabelPlacement", DataField.class,
            d -> d.getBooleanWidget() == BooleanWidget.CHECKBOX || d.getBooleanWidget() == BooleanWidget.SWITCH);
        // VisualElement::PropertiesGroup::RequiredBy: isWidgetNotInTableOperation
        editable(UiPackage.Literals.WIDGET, "requiredBy", Widget.class, EsmFieldRules::notInTableOperation);

        EClass form = UiPackage.Literals.OPERATION_FORM;
        // VisualElement::OperationForm group (isNotInTableOperation); table-operation forms show only the
        // TableOperation::OperationForm fields (confirmation, navigation, tooltip)
        for (String f : List.of("operation", "generateVisualPropertiesHook", "generateActionsHook")) {
            applicable(form, f, OperationForm.class, EsmFieldRules::notInTableOperation, "not in a table operation");
        }
        // VisualElement::OperationForm::ConfirmationCondition group: confirmationType=CONDITIONAL (table and menu
        // operations show it unconditionally)
        applicable(form, "confirmationCondition", OperationForm.class,
            o -> !notInTableOperation(o) || o.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.MenuItemOperation ||
                o.getConfirmationType() == ConfirmationType.CONDITIONAL,
            "confirmationType=CONDITIONAL");
        // TableOperation::OperationForm::ConfirmationCondition: not for bulk actions
        editable(form, "confirmationCondition", OperationForm.class,
            o -> !(o.eContainer() instanceof TableOperation t && t.isIsBulk()));
        // *::OperationForm::ConfirmationMessage
        editable(form, "confirmationMessage", OperationForm.class, o -> o.getConfirmationType() != ConfirmationType.NONE);
        // VisualElement::PerformableAction group (isNotInTableOperation) and ::ActionContainer
        applicable(UiPackage.Literals.PERFORMABLE_ACTION, "actionContainer", PerformableAction.class,
            EsmFieldRules::notInTableOperation, "not in a table operation");
        editable(UiPackage.Literals.PERFORMABLE_ACTION, "actionContainer", PerformableAction.class,
            a -> a.isPerformable() && !(a instanceof ActionGroup g && g.isIsFloatingActionButton()));
        // VisualElement::ActionGroup::Alignment
        editable(UiPackage.Literals.ACTION_GROUP, "alignment", ActionGroup.class, ActionGroup::isIsFloatingActionButton);
        // TableOperation::Bulk: display only
        editable(UiPackage.Literals.TABLE_OPERATION, "isBulk", TableOperation.class, t -> false);

        // Names computed by getter overrides (DataColumnImpl / DataFilterImpl / RelationColumnImpl.getName); a write
        // has no visible effect and the Designer offers no widget for them
        editable(UiPackage.Literals.DATA_COLUMN, "name", DataColumn.class, c -> false);
        editable(UiPackage.Literals.DATA_FILTER, "name", hu.blackbelt.judo.meta.esm.ui.DataFilter.class, c -> false);
        editable(UiPackage.Literals.RELATION_COLUMN, "name", RelationColumn.class, c -> false);
        // TwoWayRelationMemberImpl.getMemberType always returns STORED; no Designer widget
        editable(StructurePackage.Literals.TWO_WAY_RELATION_MEMBER, "memberType",
            hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember.class, r -> false);

        // VisualElement::DataColumn::Sort: not for binary attributes
        editable(UiPackage.Literals.DATA_COLUMN, "sort", DataColumn.class,
            c -> !(c.getDataFeature() != null && c.getDataFeature().getMember() != null &&
                c.getDataFeature().getMember().getDataType() instanceof BinaryType));
        // VisualElement::RelationColumn::DataFeatureOfRelationFeature
        editable(UiPackage.Literals.RELATION_COLUMN, "dataFeatureOfRelationFeature", RelationColumn.class,
            c -> c.getRelationFeature() != null);

        EClass tabular = UiPackage.Literals.TABULAR_REFERENCE_FIELD;
        // VisualElement::TabluarReference::AutocompleteRows / IsInlineEditable / RowsPerPage / SmallTable / ButtonStyle
        editable(tabular, "autocompleteRows", TabularReferenceField.class, t -> upper(t) == 1);
        editable(tabular, "isInlineEditable", TabularReferenceField.class, t -> upper(t) == -1);
        editable(tabular, "rowsPerPage", TabularReferenceField.class, t -> upper(t) == -1);
        editable(tabular, "smallTable", TabularReferenceField.class,
            // AQL reads relationKind on the reference itself: only a directly bound relation (not an inherited
            // reference) can enable it
            t -> upper(t) == -1 && t.getRelationFeature() instanceof RelationFeature r &&
                (r.getRelationKind() == RelationKind.AGGREGATION || r.getRelationKind() == RelationKind.COMPOSITION));
        editable(tabular, "buttonStyle", TabularReferenceField.class, TabularReferenceField::isButton);
    }

    private static int upper(TabularReferenceField field) {
        return field.getRelationFeature() != null && field.getRelationFeature().getMember() != null
            ? field.getRelationFeature().getMember().getUpper()
            : 0;
    }

    private static void registerViews() {
        EClass view = UiPackage.Literals.TRANSFER_OBJECT_VIEW;
        // TransferObjectView::Main::DialogSize / ::TitleAttribute
        editable(view, "dialogSize", TransferObjectView.class, TransferObjectView::isOpenInDialog);
        editable(view, "titleAttribute", TransferObjectView.class, v -> v.getTitleFrom() == TitleFrom.ATTRIBUTE);
    }

    // ---------------------------------------------------------------- queries

    /** Whether the Designer shows the field for the element in its current state. Total. */
    static boolean isFeatureApplicable(EObject self, String name) {
        if (self == null || name == null) {
            return false;
        }
        if (EsmFieldEditor.isVirtual(self, name)) {
            return EsmFieldEditor.virtualApplicable(self, name);
        }
        boolean exists = self.eClass().getEStructuralFeature(name) != null ||
            (EsmFieldEditor.SUPER_TYPES.equals(name) && self instanceof hu.blackbelt.judo.meta.esm.structure.Class);
        if (!exists) {
            return false;
        }
        Optional<EsmFieldRules.FieldRule> rule = EsmFieldRules.lookup(self.eClass(), name);
        if (rule.isEmpty() || rule.get().applicable == null) {
            return true;
        }
        try {
            return rule.get().applicable.test(self);
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** Whether the Designer enables the field: applicable, not inherited, rule-enabled, changeable. Total. */
    static boolean isFeatureEditable(EObject self, String name) {
        return isFeatureApplicable(self, name) && EsmFieldEditor.isEditable(self, name);
    }

    /** The applicability condition of a field as text, or empty when it always applies. */
    static String getApplicabilityCondition(EClass type, String name) {
        return EsmFieldRules
            .lookup(type, name)
            .filter(r -> r.applicable != null)
            .map(r -> r.applicableText)
            .orElse("");
    }

    static boolean hasDerivedName(EClass type) {
        return type != null && DERIVED_NAME.stream().anyMatch(c -> c.isSuperTypeOf(type));
    }

    static boolean isNameFallback(EClass type) {
        return type != null && NAME_FALLBACK.stream().anyMatch(c -> c.isSuperTypeOf(type));
    }

    /** Fields set from one side that create or replace helper objects, with the wiring function used. */
    static List<ConnectorFeature> getConnectorFeatures(EClass type) {
        List<ConnectorFeature> result = new ArrayList<>();
        if (type == null) {
            return result;
        }
        if (StructurePackage.Literals.TRANSFER_OBJECT_TYPE.isSuperTypeOf(type) && !StructurePackage.Literals.ENTITY_TYPE.isSuperTypeOf(type)) {
            result.add(new ConnectorFeature("mappedEntity", StructurePackage.Literals.ENTITY_TYPE, "setMapping / removeMapping"));
        }
        if (StructurePackage.Literals.CLASS.isSuperTypeOf(type)) {
            result.add(new ConnectorFeature(EsmFieldEditor.SUPER_TYPES, StructurePackage.Literals.CLASS, "addSuperType / removeSuperType"));
        }
        if (AccesspointPackage.Literals.ACTOR_TYPE.isSuperTypeOf(type)) {
            result.add(new ConnectorFeature("principal", StructurePackage.Literals.TRANSFER_OBJECT_TYPE, "setPrincipal"));
        }
        if (OperationPackage.Literals.OPERATION.isSuperTypeOf(type)) {
            result.add(new ConnectorFeature("inputType", StructurePackage.Literals.TRANSFER_OBJECT_TYPE, "setInput"));
            result.add(new ConnectorFeature("outputType", StructurePackage.Literals.TRANSFER_OBJECT_TYPE, "setOutput"));
            result.add(new ConnectorFeature("faults", StructurePackage.Literals.TRANSFER_OBJECT_TYPE, "addFault / removeFault"));
        }
        if (StructurePackage.Literals.ONE_WAY_RELATION_MEMBER.isSuperTypeOf(type)) {
            result.add(new ConnectorFeature("target", StructurePackage.Literals.CLASS, "createOneWayRelation"));
        }
        return result;
    }

    /**
     * Required features (lower bound at least one) that are unset. Ignores derived and non-changeable features,
     * derived widget names, and features the runtime API fills itself (names of named elements created by the
     * API, which are always unique and set).
     */
    static List<String> getMissingRequiredFeatures(EObject self) {
        List<String> result = new ArrayList<>();
        if (self == null) {
            return result;
        }
        for (EStructuralFeature feature : self.eClass().getEAllStructuralFeatures()) {
            if (feature.getLowerBound() < 1 || feature.isDerived() || !feature.isChangeable() || feature.isTransient()) {
                continue;
            }
            // containment lists (enum members, units, ...) are filled by creating children, not by setting a field;
            // the Designer's creators leave them empty too
            if (feature instanceof org.eclipse.emf.ecore.EReference reference && reference.isContainment() && reference.isMany()) {
                continue;
            }
            if (feature == NamespacePackage.Literals.NAMED_ELEMENT__NAME && hasDerivedName(self.eClass())) {
                continue;
            }
            if (!isFeatureApplicable(self, feature.getName())) {
                continue;
            }
            Object value = self.eGet(feature);
            boolean missing = value == null ||
                (value instanceof Collection<?> c && c.isEmpty()) ||
                (value instanceof String s && s.isBlank() && feature.getEType().getInstanceClass() == String.class &&
                    feature == NamespacePackage.Literals.NAMED_ELEMENT__NAME);
            if (missing) {
                result.add(feature.getName());
            }
        }
        return result;
    }
}
