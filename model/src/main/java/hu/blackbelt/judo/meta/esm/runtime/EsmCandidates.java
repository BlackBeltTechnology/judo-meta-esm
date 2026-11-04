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

import hu.blackbelt.judo.meta.esm.accesspoint.AccessType;
import hu.blackbelt.judo.meta.esm.accesspoint.AccesspointPackage;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorKind;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamespacePackage;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.RangeType;
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.type.TypePackage;
import hu.blackbelt.judo.meta.esm.ui.Action;
import hu.blackbelt.judo.meta.esm.ui.ActionGroupAlignment;
import hu.blackbelt.judo.meta.esm.ui.BooleanWidget;
import hu.blackbelt.judo.meta.esm.ui.CheckboxSelection;
import hu.blackbelt.judo.meta.esm.ui.ColumnSort;
import hu.blackbelt.judo.meta.esm.ui.ConfirmationType;
import hu.blackbelt.judo.meta.esm.ui.DialogSize;
import hu.blackbelt.judo.meta.esm.ui.EnumWidget;
import hu.blackbelt.judo.meta.esm.ui.Fit;
import hu.blackbelt.judo.meta.esm.ui.Horizontal;
import hu.blackbelt.judo.meta.esm.ui.Layout;
import hu.blackbelt.judo.meta.esm.ui.MenuItem;
import hu.blackbelt.judo.meta.esm.ui.MenuOrientation;
import hu.blackbelt.judo.meta.esm.ui.PerformableAction;
import hu.blackbelt.judo.meta.esm.ui.Placement;
import hu.blackbelt.judo.meta.esm.ui.Stretch;
import hu.blackbelt.judo.meta.esm.ui.TabOrientation;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TextWidget;
import hu.blackbelt.judo.meta.esm.ui.TitleFrom;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.Vertical;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.Claim;
import hu.blackbelt.judo.meta.esm.accesspoint.ClaimType;
import hu.blackbelt.judo.meta.esm.operation.Parameter;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.measure.MeasurePackage;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationPackage;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.StructurePackage;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.structure.DataFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.DataType;
import hu.blackbelt.judo.meta.esm.type.DateType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.TimeType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.meta.esm.ui.Column;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.DataFilter;
import hu.blackbelt.judo.meta.esm.ui.Filter;
import hu.blackbelt.judo.meta.esm.ui.ReferenceField;
import hu.blackbelt.judo.meta.esm.ui.RelationColumn;
import hu.blackbelt.judo.meta.esm.ui.MenuItemOperation;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import hu.blackbelt.judo.meta.esm.ui.Tabular;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.UiPackage;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;
import hu.blackbelt.judo.meta.esm.ui.Widget;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EEnumLiteral;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EStructuralFeature;

/**
 * Candidate (allowed value) rules behind {@code EsmUtils.getCandidates} and the per-field
 * {@code get*Candidates} functions. Read-only and total: never modifies the model, never throws on
 * incomplete elements.
 * <p>
 * Package-private implementation detail; the public API is the static facade on {@link EsmUtils}.
 */
final class EsmCandidates {

    private EsmCandidates() {
    }

    /** Registers every candidate rule in {@link EsmFieldRules}. Called once by the rule table. */
    static void register() {
        registerConditionalMembers();
        registerOperationForm();
        registerFeatureBindings();
        registerStructural();
        registerEnums();
        registerExisting();
    }

    // --- enum attributes: Designer order and context subsets ---------------------------------------------

    private static void literals(EClass owner, String feature, Object... values) {
        List<Object> list = List.of(values);
        EsmFieldRules.register(owner, feature).candidates(EObject.class, self -> list);
    }

    private static void registerEnums() {
        // context subsets
        EsmFieldRules
            .register(StructurePackage.Literals.DATA_MEMBER, "memberType")
            .candidates(DataMember.class, EsmCandidates::attributeMemberTypes);
        EsmFieldRules
            .register(StructurePackage.Literals.RELATION_FEATURE, "memberType")
            .candidates(RelationFeature.class, EsmCandidates::relationMemberTypes);
        EsmFieldRules
            .register(StructurePackage.Literals.RELATION_FEATURE, "relationKind")
            .candidates(
                RelationFeature.class,
                r -> r.eContainer() instanceof EntityType
                    ? List.of(RelationKind.ASSOCIATION, RelationKind.COMPOSITION)
                    : List.of(RelationKind.ASSOCIATION, RelationKind.AGGREGATION)
            );
        EsmFieldRules
            .register(OperationPackage.Literals.OPERATION, "operationType")
            .candidates(Operation.class, EsmCandidates::operationTypes);

        // Designer literal order (differs from declaration order or excludes literals)
        literals(AccesspointPackage.Literals.ACTOR_TYPE, "kind", ActorKind.HUMAN, ActorKind.SYSTEM);
        literals(AccesspointPackage.Literals.ACTOR_TYPE, "menuOrientation", MenuOrientation.VERTICAL, MenuOrientation.HORIZONTAL);
        literals(AccesspointPackage.Literals.ACCESS, "accessType", AccessType.ALL, AccessType.DERIVED);
        literals(OperationPackage.Literals.PARAMETER, "rangeType", RangeType.ANY, RangeType.DERIVED);
        literals(StructurePackage.Literals.RELATION_FEATURE, "rangeType", RangeType.ANY, RangeType.DERIVED);
        literals(UiPackage.Literals.OPERATION_FORM, "confirmationType", ConfirmationType.NONE, ConfirmationType.CONDITIONAL, ConfirmationType.MANDATORY);
        literals(UiPackage.Literals.ACTION_GROUP, "alignment", ActionGroupAlignment.TOP_LEFT, ActionGroupAlignment.TOP_RIGHT, ActionGroupAlignment.BOTTOM_LEFT, ActionGroupAlignment.BOTTOM_RIGHT);
        literals(UiPackage.Literals.DATA_FIELD, "enumWidget", EnumWidget.RADIO, EnumWidget.COMBO, EnumWidget.TOGGLE_BUTTONBAR);
        literals(UiPackage.Literals.DATA_FIELD, "textWidget", TextWidget.TEXT, TextWidget.INPUT);
        literals(UiPackage.Literals.DATA_FIELD, "booleanWidget", BooleanWidget.CHECKBOX, BooleanWidget.SWITCH, BooleanWidget.COMBO);
        literals(UiPackage.Literals.DATA_FIELD, "valueLabelPlacement", Placement.DEFAULT, Placement.START, Placement.END, Placement.TOP, Placement.BOTTOM);
        literals(UiPackage.Literals.ACTION_BUTTON, "action", Action.SUBMIT, Action.CANCEL, Action.VIRTUAL);
        Object[] dialogSizes = {DialogSize.UNDEFINED, DialogSize.XS, DialogSize.SM, DialogSize.MD, DialogSize.LG, DialogSize.XL};
        literals(UiPackage.Literals.TRANSFER_OBJECT_VIEW, "dialogSize", dialogSizes);
        literals(UiPackage.Literals.TRANSFER_OBJECT_FORM, "dialogSize", dialogSizes);
        literals(UiPackage.Literals.TRANSFER_OBJECT_TABLE, "selectorDialogSize", dialogSizes);
        literals(UiPackage.Literals.TABULAR_REFERENCE_FIELD, "selectorDialogSize", dialogSizes);
        literals(UiPackage.Literals.TABULAR, "checkboxSelection", CheckboxSelection.ENABLED, CheckboxSelection.DISABLED, CheckboxSelection.AUTO);
        literals(UiPackage.Literals.COLUMN, "sort", ColumnSort.NONE, ColumnSort.ASC, ColumnSort.DESC);
        literals(UiPackage.Literals.COMPONENT, "stretch", Stretch.NONE, Stretch.HORIZONTAL, Stretch.VERTICAL, Stretch.BOTH);
        literals(UiPackage.Literals.FILTER, "stretch", Stretch.NONE, Stretch.HORIZONTAL, Stretch.VERTICAL, Stretch.BOTH);
        literals(UiPackage.Literals.COMPONENT, "fit", Fit.LOOSE, Fit.TIGHT);
        literals(UiPackage.Literals.FILTER, "fit", Fit.LOOSE, Fit.TIGHT);
        literals(UiPackage.Literals.SWITCH_VIEW, "orientation", TabOrientation.HORIZONTAL, TabOrientation.VERTICAL);
        literals(UiPackage.Literals.TRANSFER_OBJECT_VIEW, "titleFrom", TitleFrom.LABEL, TitleFrom.ATTRIBUTE);
        literals(UiPackage.Literals.CONTAINER, "layout", Layout.HORIZONTAL, Layout.VERTICAL);
        literals(UiPackage.Literals.CONTAINER, "horizontal", Horizontal.LEFT, Horizontal.RIGHT, Horizontal.CENTER, Horizontal.SPACE_BETWEEN, Horizontal.SPACE_AROUND);
        literals(UiPackage.Literals.CONTAINER, "vertical", Vertical.TOP, Vertical.BOTTOM, Vertical.CENTER, Vertical.SPACE_BETWEEN, Vertical.SPACE_AROUND);
        // ClaimType, TimestampType/TimeType.baseUnit, DurationUnit.unitType: all literals in declaration order
        // (the dispatcher default)
    }

    /**
     * memberType of an attribute: entity attributes STORED, DERIVED; transfer-object attributes MAPPED (+ DERIVED,
     * TRANSIENT in advanced mode) when the TO is mapped, TRANSIENT (+ DERIVED in advanced mode) otherwise.
     */
    static List<MemberType> attributeMemberTypes(DataMember member) {
        EObject owner = member.eContainer();
        if (owner instanceof EntityType) {
            return List.of(MemberType.STORED, MemberType.DERIVED);
        }
        if (!(owner instanceof TransferObjectType to)) {
            return List.of();
        }
        boolean advanced = isAdvanced(member);
        if (to.isMapped()) {
            return advanced ? List.of(MemberType.MAPPED, MemberType.DERIVED, MemberType.TRANSIENT) : List.of(MemberType.MAPPED);
        }
        return advanced ? List.of(MemberType.TRANSIENT, MemberType.DERIVED) : List.of(MemberType.TRANSIENT);
    }

    /**
     * memberType of a relation: entity relations STORED, DERIVED; transfer-object relations MAPPED, DERIVED,
     * TRANSIENT when the TO is mapped, DERIVED, TRANSIENT otherwise.
     */
    static List<MemberType> relationMemberTypes(RelationFeature relation) {
        EObject owner = relation.eContainer();
        if (owner instanceof EntityType) {
            return List.of(MemberType.STORED, MemberType.DERIVED);
        }
        if (!(owner instanceof TransferObjectType to)) {
            return List.of();
        }
        return to.isMapped()
            ? List.of(MemberType.MAPPED, MemberType.DERIVED, MemberType.TRANSIENT)
            : List.of(MemberType.DERIVED, MemberType.TRANSIENT);
    }

    /**
     * operationType: entity operations INSTANCE, (ABSTRACT in advanced mode,) STATIC, INITIALIZER; mapped
     * transfer objects INSTANCE, MAPPED, STATIC, INITIALIZER; unmapped transfer objects STATIC, INITIALIZER.
     */
    static List<OperationType> operationTypes(Operation operation) {
        EObject owner = operation.eContainer();
        if (owner instanceof EntityType) {
            return isAdvanced(operation)
                ? List.of(OperationType.INSTANCE, OperationType.ABSTRACT, OperationType.STATIC, OperationType.INITIALIZER)
                : List.of(OperationType.INSTANCE, OperationType.STATIC, OperationType.INITIALIZER);
        }
        if (!(owner instanceof TransferObjectType to)) {
            return List.of();
        }
        return to.isMapped()
            ? List.of(OperationType.INSTANCE, OperationType.MAPPED, OperationType.STATIC, OperationType.INITIALIZER)
            : List.of(OperationType.STATIC, OperationType.INITIALIZER);
    }

    private static boolean isAdvanced(EObject element) {
        Model model = EsmUtils.getModel(element);
        return model != null && model.isAdvanced();
    }

    // --- existing EsmUtils candidate functions reachable through the dispatcher -----------------------

    private static void registerExisting() {
        EsmFieldRules
            .register(StructurePackage.Literals.PRIMITIVE_TYPED_ELEMENT, "dataType")
            .candidates(EObject.class, EsmUtils::getSortedPrimitives)
            .label((self, c) -> fqName(c));
        EsmFieldRules
            .register(StructurePackage.Literals.DATA_MEMBER, "binding")
            .candidates(DataMember.class, m -> m.eContainer() instanceof EntityType ? List.of(m) : EsmUtils.getAttributeBindingCandidates(m));
        EsmFieldRules
            .register(StructurePackage.Literals.ONE_WAY_RELATION_MEMBER, "binding")
            .candidates(RelationFeature.class, r -> r.eContainer() instanceof EntityType ? List.of(r) : EsmUtils.getRelationBindingCandidates(r));
        EsmFieldRules
            .register(OperationPackage.Literals.OPERATION, "binding")
            .candidates(Operation.class, EsmCandidates::operationBindings);
        EsmFieldRules
            .register(StructurePackage.Literals.REFERENCE_TYPED_ELEMENT, "staticCreateAccess")
            .candidates(ReferenceTypedElement.class, EsmUtils::getAvaliableStaticCreateAccess)
            .unsettable();
        EsmFieldRules
            .register(UiPackage.Literals.PERFORMABLE_ACTION, "actionContainer")
            .candidates(PerformableAction.class, EsmUtils::getAvaliableActionContainers)
            .unsettable();
        EsmFieldRules
            .register(UiPackage.Literals.OPERATION_FORM, "postCallAccessNavigation")
            .candidates(OperationForm.class, EsmUtils::getSelectableOutputNavigationAccesses);
        EsmFieldRules
            .register(UiPackage.Literals.MENU_ITEM, "menuGroup")
            .candidates(MenuItem.class, EsmUtils::getSelectableMenuItemGroups)
            .unsettable();
        EsmFieldRules
            .register(UiPackage.Literals.MENU_ITEM_OPERATION, "targetAccess")
            .candidates(MenuItemOperation.class, EsmUtils::getSelectableMenuItemOperationAccesses);
        EsmFieldRules
            .register(UiPackage.Literals.MENU_ITEM_OPERATION, "targetTransferObjectType")
            .candidates(MenuItemOperation.class, EsmUtils::getSelectableMenuItemOperationTransferObjects);
        EsmFieldRules
            .register(UiPackage.Literals.MENU_ITEM_OPERATION, "targetOperation")
            .candidates(MenuItemOperation.class, EsmUtils::getSelectableMenuItemOperations);
        EsmFieldRules
            .register(UiPackage.Literals.DATA_FILTER, "defaultOperation")
            .candidates(DataFilter.class, f -> List.copyOf(EsmUtils.getFilterOperationCandidates(f)));
        EsmFieldRules
            .register(UiPackage.Literals.TABULAR_REFERENCE_FIELD, "representationComponent")
            .candidates(TabularReferenceField.class, EsmUtils::getRepresentationTypes);
        EsmFieldRules
            .register(UiPackage.Literals.TRANSFER_OBJECT_TABLE, "representationComponent")
            .candidates(TransferObjectTable.class, EsmUtils::getRepresentationTypes);
        EsmFieldRules
            .register(UiPackage.Literals.TABULAR, "additionalMaskFeatures")
            .candidates(Tabular.class, EsmUtils::getTabularSelectableAttributes);
        EsmFieldRules
            .register(UiPackage.Literals.TRANSFER_OBJECT_VIEW, "additionalMaskFeatures")
            .candidates(TransferObjectView.class, EsmUtils::getTransferObjectViewSelectableAttributes);
        EsmFieldRules
            .register(NamespacePackage.Literals.ANNOTATION, "className")
            .candidates(
                EObject.class,
                self -> EsmUtils
                    .getNamedMetaClasses(self)
                    .stream()
                    .map(EClass::getInstanceClassName)
                    .filter(Objects::nonNull)
                    .sorted()
                    .toList()
            )
            .unsettable();
        EsmFieldRules
            .register(NamespacePackage.Literals.NAMED_ELEMENT, "appliedAnnotations")
            .candidates(EObject.class, EsmUtils::getApplicableAnnotations);
        EsmFieldRules
            .register(TypePackage.Literals.BINARY_TYPE, "mimeTypes")
            .candidates(
                EObject.class,
                self -> {
                    Model model = EsmUtils.getModel(self);
                    return model == null ? List.of() : List.copyOf(model.getMimeTypes());
                }
            );
    }

    /**
     * Names of the mapped entity's operations compatible with a transfer-object operation, sorted by name, with
     * the current binding first. Empty for operations of unmapped transfer objects and entities.
     */
    static List<String> operationBindings(Operation operation) {
        if (
            operation.eContainer() instanceof EntityType ||
            !(operation.eContainer() instanceof TransferObjectType to) ||
            !to.isMapped() ||
            !(to.getMapping().getTarget() instanceof EntityType entity)
        ) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        String current = operation.getBinding();
        if (current != null && !current.isEmpty()) {
            result.add(current);
        }
        entity
            .getAllOperations()
            .stream()
            .filter(o -> o.isOperationCompatible(operation))
            .filter(o -> EsmUtils.parametersAreCompatible(operation, o))
            .map(Operation::getName)
            .filter(Objects::nonNull)
            .sorted()
            .forEach(result::add);
        return result;
    }

    // --- structural references --------------------------------------------------------------------------

    /** Virtual feature for the supertypes of a class (backed by {@code generalizations[].target}). */
    static final String SUPER_TYPES = "superTypes";

    private static void registerStructural() {
        EsmFieldRules
            .register(StructurePackage.Literals.CLASS, SUPER_TYPES)
            .candidates(hu.blackbelt.judo.meta.esm.structure.Class.class, EsmCandidates::superTypeCandidates)
            .label((self, c) -> fqName(c));
        EsmFieldRules
            .register(StructurePackage.Literals.TRANSFER_OBJECT_TYPE, "mappedEntity")
            .candidates(TransferObjectType.class, EsmCandidates::mappingCandidates)
            .unsettable()
            .label((self, c) -> fqName(c));
        for (String feature : List.of("inputType", "outputType")) {
            EsmFieldRules
                .register(OperationPackage.Literals.OPERATION, feature)
                .candidates(Operation.class, op -> operationParameterTypes(op, feature))
                .unsettable()
                .label((self, c) -> fqName(c));
        }
        EsmFieldRules
            .register(OperationPackage.Literals.PARAMETER, "target")
            .candidates(Parameter.class, EsmCandidates::parameterTargetCandidates)
            .label((self, c) -> fqName(c));
        EsmFieldRules
            .register(StructurePackage.Literals.QUERY_FEATURE, "input")
            .candidates(EObject.class, EsmCandidates::parameterTypes)
            .unsettable()
            .label((self, c) -> fqName(c));
        EsmFieldRules
            .register(StructurePackage.Literals.RELATION_FEATURE, "target")
            .candidates(RelationFeature.class, EsmCandidates::relationTargets)
            .label((self, c) -> fqName(c));
        EsmFieldRules
            .register(AccesspointPackage.Literals.ACCESS, "target")
            .candidates(
                EObject.class,
                self -> transferObjects(self).stream().filter(TransferObjectType::isMapped).toList()
            )
            .label((self, c) -> fqName(c));
        EsmFieldRules
            .register(AccesspointPackage.Literals.ACTOR_TYPE, "principal")
            .candidates(ActorType.class, EsmCandidates::principalCandidates)
            .unsettable()
            .label((self, c) -> fqName(c));
        EsmFieldRules
            .register(MeasurePackage.Literals.MEASURED_TYPE, "storeUnit")
            .candidates(EObject.class, EsmCandidates::units);
        EsmFieldRules
            .register(MeasurePackage.Literals.MEASURE_DEFINITION_TERM, "unit")
            .candidates(EObject.class, EsmCandidates::units);
        EsmFieldRules
            .register(UiPackage.Literals.TRANSFER_OBJECT_VIEW, "titleAttribute")
            .candidates(
                TransferObjectView.class,
                view -> view.eContainer() instanceof TransferObjectType owner ? List.copyOf(owner.getAllAttributes()) : List.of()
            )
            .unsettable();
        EsmFieldRules
            .register(UiPackage.Literals.OPERATION_FORM, "confirmationCondition")
            .candidates(OperationForm.class, EsmCandidates::confirmationConditions);
        EsmFieldRules
            .register(AccesspointPackage.Literals.CLAIM, "attribute")
            .candidates(Claim.class, EsmCandidates::claimAttributes);
    }

    /**
     * Claim attributes: data members of the actor's principal, not referenced by another non-USERNAME claim. For
     * the identifier claim (USERNAME, else EMAIL) of a mapped principal only identifier-capable members: not
     * transient, stored members must be identifiers, mapped members bound to a stored member must be bound to an
     * identifier. Mirrors the actor type EVL.
     */
    static List<DataMember> claimAttributes(Claim claim) {
        if (!(claim.eContainer() instanceof ActorType actor) || actor.getPrincipal() == null) {
            return List.of();
        }
        boolean identifierClaim = actor.getPrincipal().isMapped() && actor.getIdentifierClaim() == claim;
        Set<DataMember> usedByOthers = new HashSet<>();
        if (claim.getClaimType() != ClaimType.USERNAME) {
            for (Claim other : actor.getClaims()) {
                if (other != claim && other.getClaimType() != ClaimType.USERNAME && other.getAttribute() != null) {
                    usedByOthers.add(other.getAttribute());
                }
            }
        }
        return actor
            .getPrincipal()
            .getAllAttributes()
            .stream()
            .filter(DataMember.class::isInstance)
            .map(DataMember.class::cast)
            .filter(m -> !usedByOthers.contains(m) || m == claim.getAttribute())
            .filter(m -> !identifierClaim || isIdentifierCapable(m))
            .toList();
    }

    private static boolean isIdentifierCapable(DataMember member) {
        if (member.getMemberType() == MemberType.TRANSIENT) {
            return false;
        }
        if (member.getMemberType() == MemberType.STORED) {
            return member.isIdentifier();
        }
        if (
            member.getMemberType() == MemberType.MAPPED &&
            member.getBinding() instanceof DataMember binding &&
            binding.getMemberType() == MemberType.STORED
        ) {
            return binding.isIdentifier();
        }
        return true;
    }

    /**
     * Whether the parameters of the operation must keep matching other operations: it is MAPPED with a binding,
     * or it shares its name with a non-static operation of a supertype or subtype (override). Its parameter types
     * are then changed through the base operation, not here.
     */
    static boolean isParameterLocked(Operation operation) {
        if (operation.getOperationType() == OperationType.MAPPED && operation.getBinding() != null && !operation.getBinding().isEmpty()) {
            return true;
        }
        if (
            operation.getOperationType() == OperationType.STATIC ||
            !(operation.eContainer() instanceof hu.blackbelt.judo.meta.esm.structure.Class owner) ||
            operation.getName() == null
        ) {
            return false;
        }
        for (hu.blackbelt.judo.meta.esm.structure.Class superType : EsmAuthoringQueries.getAllSuperTypes(owner)) {
            if (superType instanceof TransferObjectType superTo && sameNameNonStatic(superTo, operation)) {
                return true;
            }
        }
        for (EObject o : EsmUtils.getAllInstancesOf(owner, StructurePackage.Literals.TRANSFER_OBJECT_TYPE)) {
            TransferObjectType other = (TransferObjectType) o;
            if (other != owner && EsmAuthoringQueries.getAllSuperTypes(other).contains(owner) && sameNameNonStatic(other, operation)) {
                return true;
            }
            // an entity operation that a mapped transfer-object operation is bound to
            if (owner instanceof EntityType && !(other instanceof EntityType) && other.isMapped()) {
                for (Operation toOperation : other.getOperations()) {
                    if (
                        toOperation.getOperationType() == OperationType.MAPPED &&
                        safeResolveBinding(other, toOperation).filter(b -> b == operation).isPresent()
                    ) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static Optional<Operation> safeResolveBinding(TransferObjectType owner, Operation operation) {
        try {
            return EsmUtils.resolveBindingOfOperation(owner, operation);
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    private static boolean sameNameNonStatic(TransferObjectType type, Operation operation) {
        return type
            .getOperations()
            .stream()
            .anyMatch(o -> o != operation && o.getOperationType() != OperationType.STATIC && operation.getName().equals(o.getName()));
    }

    /** Input/output type candidates: transfer objects, or only the current one when the parameters are locked. */
    static List<TransferObjectType> operationParameterTypes(Operation operation, String feature) {
        if (isParameterLocked(operation)) {
            Object current = operation.eGet(operation.eClass().getEStructuralFeature(feature));
            return current instanceof TransferObjectType to ? List.of(to) : List.of();
        }
        return transferObjects(operation);
    }

    /** Parameter target candidates: as {@link #operationParameterTypes} for the owning operation. */
    static List<TransferObjectType> parameterTargetCandidates(Parameter parameter) {
        if (parameter.eContainer() instanceof Operation operation && isParameterLocked(operation)) {
            return parameter.getTarget() instanceof TransferObjectType to ? List.of(to) : List.of();
        }
        return transferObjects(parameter);
    }

    /**
     * Classes that can be added as supertype: the same layer (entities for entities, transfer objects for
     * transfer objects), excluding the class itself and its descendants (no cycles). A mapped transfer object
     * supertype is only offered when the class is mapped to the same entity or one of its subtypes. Current
     * supertypes are included. Mirrors the checks of {@link EsmUtils#addSuperType} and the generalization EVL.
     */
    static List<hu.blackbelt.judo.meta.esm.structure.Class> superTypeCandidates(hu.blackbelt.judo.meta.esm.structure.Class self) {
        boolean entity = self instanceof EntityType;
        List<hu.blackbelt.judo.meta.esm.structure.Class> result = new ArrayList<>();
        for (EObject o : EsmUtils.getAllInstancesOf(self, StructurePackage.Literals.CLASS)) {
            hu.blackbelt.judo.meta.esm.structure.Class candidate = (hu.blackbelt.judo.meta.esm.structure.Class) o;
            if (candidate == self || (candidate instanceof EntityType) != entity) {
                continue;
            }
            if (EsmAuthoringQueries.getAllSuperTypes(candidate).contains(self)) {
                continue; // descendant: would create a cycle
            }
            if (!entity && candidate instanceof TransferObjectType superTo && superTo.isMapped()) {
                TransferObjectType sub = (TransferObjectType) self;
                hu.blackbelt.judo.meta.esm.structure.Class superEntity = superTo.getMapping().getTarget();
                if (
                    !sub.isMapped() ||
                    sub.getMapping().getTarget() == null ||
                    !(sub.getMapping().getTarget() == superEntity ||
                        EsmAuthoringQueries.getAllSuperTypes(sub.getMapping().getTarget()).contains(superEntity))
                ) {
                    continue;
                }
            }
            result.add(candidate);
        }
        return result;
    }

    /** Entities a transfer object can be mapped to; an entity is only mapped to itself. */
    static List<EntityType> mappingCandidates(TransferObjectType self) {
        if (self instanceof EntityType entity) {
            return List.of(entity);
        }
        return EsmUtils
            .getAllInstancesOf(self, StructurePackage.Literals.ENTITY_TYPE)
            .stream()
            .map(EntityType.class::cast)
            .toList();
    }

    /** Transfer object types that are not entities, in model order. */
    static List<TransferObjectType> transferObjects(EObject self) {
        return EsmUtils
            .getAllInstancesOf(self, StructurePackage.Literals.TRANSFER_OBJECT_TYPE)
            .stream()
            .filter(o -> !(o instanceof EntityType))
            .map(TransferObjectType.class::cast)
            .toList();
    }

    /** Operation input/output/fault types and query inputs: transfer object types (not entities). */
    static List<TransferObjectType> parameterTypes(EObject self) {
        return transferObjects(self);
    }

    /**
     * Relation targets: entities for entity relations (no abstract entity for compositions), transfer objects for
     * transfer-object relations. A two-way relation can only target its partner's owner. A mapped transfer-object
     * relation can only target mapped transfer objects whose entity is the binding's target or one of its
     * supertypes. Mirrors the relation EVL.
     */
    static List<? extends hu.blackbelt.judo.meta.esm.structure.Class> relationTargets(RelationFeature self) {
        if (self instanceof TwoWayRelationMember twoWay && twoWay.getPartner() != null) {
            return twoWay.getPartner().eContainer() instanceof hu.blackbelt.judo.meta.esm.structure.Class owner
                ? List.of(owner)
                : List.of();
        }
        if (self.eContainer() instanceof EntityType) {
            boolean composition = self.getRelationKind() == RelationKind.COMPOSITION;
            return EsmUtils
                .getAllInstancesOf(self, StructurePackage.Literals.ENTITY_TYPE)
                .stream()
                .map(EntityType.class::cast)
                .filter(e -> !composition || !e.isAbstract())
                .toList();
        }
        if (
            self.getMemberType() == MemberType.MAPPED &&
            self instanceof OneWayRelationMember oneWay &&
            oneWay.getBinding() != null &&
            oneWay.getBinding().getTarget() != null
        ) {
            hu.blackbelt.judo.meta.esm.structure.Class bound = oneWay.getBinding().getTarget();
            List<hu.blackbelt.judo.meta.esm.structure.Class> allowed = new ArrayList<>(EsmAuthoringQueries.getAllSuperTypes(bound));
            allowed.add(bound);
            return transferObjects(self)
                .stream()
                .filter(t -> t.isMapped() && t.getMapping().getTarget() != null && allowed.contains(t.getMapping().getTarget()))
                .toList();
        }
        return transferObjects(self);
    }

    /**
     * Principal candidates: transfer objects not yet the principal of another actor. When the actor already
     * has a mapped principal it cannot be changed (see {@link EsmUtils#setPrincipal}), so only it is offered.
     */
    static List<TransferObjectType> principalCandidates(ActorType actor) {
        TransferObjectType current = actor.getPrincipal();
        if (current != null && current.isMapped()) {
            return List.of(current);
        }
        return transferObjects(actor)
            .stream()
            .filter(t -> t.getActorType() == null || t.getActorType() == actor || t == current)
            .toList();
    }

    static List<EObject> units(EObject self) {
        return EsmUtils.getAllInstancesOf(self, MeasurePackage.Literals.UNIT);
    }

    /**
     * Confirmation conditions: boolean attributes of the page TO for forms placed in a page; for forms of table
     * operations and menu operations the Designer's {@link EsmUtils#getAvailableConditionAttributes}.
     */
    static List<DataFeature> confirmationConditions(OperationForm form) {
        List<DataFeature> offered;
        if (form.eContainer() instanceof TableOperation || form.eContainer() instanceof MenuItemOperation) {
            offered = EsmAuthoringQueries.getAvailableConditionAttributes(form);
        } else {
            TransferObjectType owner = EsmUtils.getPageOwner(form);
            offered = owner == null
                ? List.of()
                : owner.getAllAttributes().stream().filter(a -> a.getDataType() instanceof BooleanType).map(DataFeature.class::cast).toList();
        }
        // EVL ConfirmationConditionIsValid: only attributes of the root type (getRoot().eContainer) are valid
        List<? extends DataFeature> rootAttributes = rootAttributes(form);
        return offered.stream().filter(rootAttributes::contains).toList();
    }

    /** Attributes of {@code getRoot().eContainer} as EVL resolves them; empty when that cannot be resolved. */
    private static List<? extends DataFeature> rootAttributes(VisualElement element) {
        try {
            return element.getRoot() != null && element.getRoot().eContainer() instanceof TransferObjectType root
                ? root.getAllAttributes()
                : List.of();
        } catch (RuntimeException e) {
            return List.of();
        }
    }

    private static String fqName(Object candidate) {
        return candidate instanceof hu.blackbelt.judo.meta.esm.namespace.NamedElement named
            ? named.getFQName()
            : String.valueOf(candidate);
    }

    // --- feature bindings of feature-bound widgets (re-binding) ----------------------------------------

    private static void registerFeatureBindings() {
        for (EClass widget : List.of(UiPackage.Literals.DATA_FIELD, UiPackage.Literals.DATA_COLUMN, UiPackage.Literals.DATA_FILTER)) {
            EsmFieldRules
                .register(widget, "dataFeature")
                .candidates(EObject.class, EsmCandidates::dataFeatureCandidates)
                .label((self, c) -> memberName(c));
        }
        for (EClass widget : List.of(UiPackage.Literals.REFERENCE_FIELD, UiPackage.Literals.RELATION_COLUMN)) {
            EsmFieldRules
                .register(widget, "relationFeature")
                .candidates(EObject.class, EsmCandidates::relationFeatureCandidates)
                .label((self, c) -> memberName(c));
        }
        EsmFieldRules
            .register(UiPackage.Literals.RELATION_COLUMN, "dataFeatureOfRelationFeature")
            .candidates(RelationColumn.class, EsmAuthoringQueries::getAvailableRelationColumnDataFeatures)
            .label((self, c) -> memberName(c));
    }

    /**
     * The transfer object type whose members a feature-bound widget binds to: the page TO for fields placed in
     * a page, the row TO for columns and filters of a tabular. Null when undeterminable.
     */
    static TransferObjectType bindingSource(EObject widget) {
        if (widget == null) {
            return null;
        }
        if (widget instanceof Column || widget instanceof Filter) {
            return widget.eContainer() instanceof Tabular tabular ? EsmUtils.getRowTransferObject(tabular) : null;
        }
        return EsmUtils.getPageOwner(widget);
    }

    /**
     * Re-binding candidates for {@code DataField / DataColumn / DataFilter.dataFeature}: non-query attributes of
     * the binding source not already bound by another widget of the same kind in the same scope (page for
     * fields, tabular for columns and filters), plus the widget's current binding. Values are exactly what the
     * Designer stores: fields reference inherited members through their {@code InheritedDataFeatureReference},
     * columns and filters reference the member itself.
     */
    static List<DataFeatureReference> dataFeatureCandidates(EObject widget) {
        TransferObjectType source = bindingSource(widget);
        if (source == null) {
            return List.of();
        }
        DataFeatureReference current = currentDataFeature(widget);
        Set<DataMember> used = new HashSet<>();
        for (EObject sibling : bindingScope(widget)) {
            if (sibling != widget && sibling.eClass() == widget.eClass()) {
                DataFeatureReference ref = currentDataFeature(sibling);
                if (ref != null && ref.getMember() != null) {
                    used.add(ref.getMember());
                }
            }
        }
        List<DataFeatureReference> result = new ArrayList<>();
        for (DataFeature attribute : source.getAllAttributes()) {
            if (!(attribute instanceof DataMember member)) {
                continue;
            }
            if (current != null && current.getMember() == member) {
                result.add(current);
            } else if (!member.isIsQuery() && !used.contains(member)) {
                result.add(widget instanceof DataField ? dataReferenceFor(source, member) : member);
            }
        }
        return result;
    }

    /**
     * Re-binding candidates for {@code ReferenceField / TabularReferenceField / RelationColumn.relationFeature}.
     * Reference fields: non-query relations of the page TO not already shown by another reference field of the
     * page. Relation columns: see {@link EsmUtils#getAvailableRelationColumnMembers}. The current binding is
     * always included.
     */
    static List<RelationFeatureReference> relationFeatureCandidates(EObject widget) {
        if (widget instanceof RelationColumn relationColumn) {
            List<RelationFeatureReference> result = new ArrayList<>(
                EsmAuthoringQueries.getAvailableRelationColumnMembers(relationColumn)
            );
            RelationFeatureReference current = relationColumn.getRelationFeature();
            if (
                current != null &&
                result.stream().noneMatch(r -> r == current || r == current.getMember())
            ) {
                result.add(0, current);
            }
            return result;
        }
        if (!(widget instanceof ReferenceField referenceField)) {
            return List.of();
        }
        TransferObjectType source = bindingSource(widget);
        if (source == null) {
            return List.of();
        }
        RelationFeatureReference current = referenceField.getRelationFeature();
        Set<RelationFeature> used = new HashSet<>();
        for (EObject sibling : bindingScope(widget)) {
            if (sibling != widget && sibling instanceof ReferenceField other && other.getRelationFeature() != null) {
                RelationFeature member = other.getRelationFeature().getMember();
                if (member != null) {
                    used.add(member);
                }
            }
        }
        List<RelationFeatureReference> result = new ArrayList<>();
        for (RelationFeature relation : source.getAllRelations()) {
            if (current != null && current.getMember() == relation) {
                result.add(current);
            } else if (!relation.isIsQuery() && !used.contains(relation)) {
                result.add(relationReferenceFor(source, relation));
            }
        }
        return result;
    }

    /** Widgets competing for the same bindings: the whole page for fields, the tabular for columns/filters. */
    private static List<EObject> bindingScope(EObject widget) {
        EObject scope = widget instanceof Column || widget instanceof Filter ? widget.eContainer() : EsmUtils.getPage(widget);
        if (scope == null) {
            return List.of();
        }
        List<EObject> result = new ArrayList<>();
        scope.eAllContents().forEachRemaining(result::add);
        return result;
    }

    private static DataFeatureReference currentDataFeature(EObject widget) {
        if (widget instanceof DataField dataField) {
            return dataField.getDataFeature();
        } else if (widget instanceof DataColumn dataColumn) {
            return dataColumn.getDataFeature();
        } else if (widget instanceof DataFilter dataFilter) {
            return dataFilter.getDataFeature();
        }
        return null;
    }

    /** The member itself when declared by {@code type}, its inherited reference when inherited. */
    static DataFeatureReference dataReferenceFor(TransferObjectType type, DataMember member) {
        if (type.getAttributes().contains(member) || member.getInherited() == null) {
            return member;
        }
        return member.getInherited();
    }

    /** The relation itself when declared by {@code type}, its inherited reference when inherited. */
    static RelationFeatureReference relationReferenceFor(TransferObjectType type, RelationFeature relation) {
        if (type.getRelations().contains(relation) || relation.getInherited() == null) {
            return relation;
        }
        return relation.getInherited();
    }

    private static String memberName(Object candidate) {
        if (candidate instanceof DataFeatureReference ref && ref.getMember() != null) {
            return ref.getMember().getName();
        }
        if (candidate instanceof RelationFeatureReference ref && ref.getMember() != null) {
            return ref.getMember().getName();
        }
        return String.valueOf(candidate);
    }

    // --- conditional members (hiddenBy / enabledBy / requiredBy / minValueBy / maxValueBy) ---------------

    private static void registerConditionalMembers() {
        for (EClass owner : List.of(UiPackage.Literals.COMPONENT, UiPackage.Literals.MENU_ITEM)) {
            for (String feature : List.of("hiddenBy", "enabledBy")) {
                EsmFieldRules
                    .register(owner, feature)
                    .candidates(VisualElement.class, EsmAuthoringQueries::getBooleanDataMembers)
                    .unsettable();
            }
        }
        EsmFieldRules
            .register(UiPackage.Literals.WIDGET, "requiredBy")
            .candidates(Widget.class, EsmAuthoringQueries::getBooleanDataMembers)
            .unsettable();
        for (String feature : List.of("minValueBy", "maxValueBy")) {
            EsmFieldRules
                .register(UiPackage.Literals.WIDGET, feature)
                .candidates(Widget.class, EsmCandidates::valueBoundMembers)
                .unsettable();
        }
    }

    /**
     * Members usable as min/max value bound of a widget: members of the same data type kind (numeric, date,
     * timestamp, time) as the widget's bound attribute. Empty for unbound widgets and other data types.
     */
    static List<DataMember> valueBoundMembers(Widget widget) {
        if (
            !(widget instanceof DataField dataField) ||
            dataField.getDataFeature() == null ||
            dataField.getDataFeature().getMember() == null
        ) {
            return List.of();
        }
        DataType dataType = dataField.getDataFeature().getMember().getDataType();
        if (dataType instanceof NumericType) {
            return EsmAuthoringQueries.getNumericDataMembers(widget);
        } else if (dataType instanceof TimestampType) {
            return EsmAuthoringQueries.getTimestampDataMembers(widget);
        } else if (dataType instanceof DateType) {
            return EsmAuthoringQueries.getDateDataMembers(widget);
        } else if (dataType instanceof TimeType) {
            return EsmAuthoringQueries.getTimeDataMembers(widget);
        }
        return List.of();
    }

    // --- OperationForm.operation ------------------------------------------------------------------------

    private static void registerOperationForm() {
        EsmFieldRules
            .register(UiPackage.Literals.OPERATION_FORM, "operation")
            .candidates(OperationForm.class, EsmCandidates::operationCandidates)
            .featureValue((self, candidate) -> candidate instanceof Operation op ? op.getName() : candidate)
            .label((self, candidate) -> candidate instanceof Operation op ? op.getName() : String.valueOf(candidate));
    }

    /**
     * Operations an operation form may target, by context:
     * <ul>
     * <li>row action: INSTANCE / MAPPED operations of the row TO;</li>
     * <li>bulk action: INSTANCE / MAPPED operations of the row TO without input and output;</li>
     * <li>table action: STATIC operations of the page TO (TransferObjectTable) or non-ABSTRACT, non-INITIALIZER
     * operations of the page TO (TabularReferenceField);</li>
     * <li>page container or action group: operations of the page TO, STATIC only on a form page.</li>
     * </ul>
     * Operations already used in the same context (same tabular and kind, or same page) are excluded, except
     * the form's own current operation. Order: declaration order of {@code getAllOperations}. Forms inside a
     * menu item operation have no candidates here (see {@code getSelectableMenuItemOperations}).
     */
    static List<Operation> operationCandidates(OperationForm form) {
        if (form == null) {
            return List.of();
        }
        EObject container = form.eContainer();
        if (container instanceof TableOperation tableOperation) {
            if (!(tableOperation.eContainer() instanceof Tabular tabular)) {
                return List.of();
            }
            Operation own = tableOperation.getOperation();
            boolean row = tabular.getRowOperations().contains(tableOperation);
            TransferObjectType sourceOwner;
            List<Operation> available;
            if (row) {
                sourceOwner = EsmUtils.getRowTransferObject(tabular);
                available = EsmAuthoringQueries.availableOperationsForTableRow(tabular);
            } else if (tableOperation.isIsBulk()) {
                sourceOwner = EsmUtils.getRowTransferObject(tabular);
                available = EsmAuthoringQueries.availableBulkOperationsForTable(tabular);
            } else {
                sourceOwner = EsmUtils.getPageOwner(tabular);
                available = EsmAuthoringQueries.availableOperationsForTable(tabular);
            }
            if (sourceOwner == null) {
                return List.of();
            }
            Set<Operation> allowed = new HashSet<>(available);
            if (own != null) {
                allowed.add(own);
            }
            return sourceOwner.getAllOperations().stream().filter(allowed::contains).toList();
        }
        if (container instanceof MenuItemOperation) {
            return List.of();
        }

        EObject page = EsmUtils.getPage(form);
        TransferObjectType owner = EsmUtils.getPageOwner(form);
        if (owner == null) {
            return List.of();
        }
        boolean formPage = page instanceof TransferObjectForm;
        String ownName = form.getOperation();
        Set<String> usedNames = new HashSet<>();
        collectPageOperationNames(page, form, usedNames);
        return owner
            .getAllOperations()
            .stream()
            .filter(op -> op.getName() != null)
            .filter(op -> op.getName().equalsIgnoreCase(ownName) || !usedNames.contains(op.getName().toLowerCase()))
            .filter(op -> !formPage || op.getOperationType() == OperationType.STATIC || op.getName().equalsIgnoreCase(ownName))
            .toList();
    }

    /**
     * Lower-cased operation names of the operation forms placed directly in the page (containers and action
     * groups, not table or menu operations), except {@code exclude}.
     */
    private static void collectPageOperationNames(EObject page, OperationForm exclude, Set<String> names) {
        if (page == null) {
            return;
        }
        page
            .eAllContents()
            .forEachRemaining(o -> {
                if (
                    o instanceof OperationForm other &&
                    other != exclude &&
                    other.getOperation() != null &&
                    !(other.eContainer() instanceof TableOperation) &&
                    !(other.eContainer() instanceof MenuItemOperation)
                ) {
                    names.add(other.getOperation().toLowerCase());
                }
            });
    }

    /**
     * Dispatcher: the values the Designer offers for {@code featureName} on {@code self}, or empty when the
     * field is free-form or unknown for the element's class.
     */
    static Optional<List<?>> getCandidates(EObject self, String featureName) {
        if (self == null || featureName == null) {
            return Optional.empty();
        }
        Optional<EsmFieldRules.FieldRule> rule = EsmFieldRules.lookup(self.eClass(), featureName);
        if (rule.isPresent() && rule.get().candidates() != null) {
            return Optional.of(normalize(safeApply(rule.get(), self)));
        }
        EStructuralFeature feature = self.eClass().getEStructuralFeature(featureName);
        if (feature instanceof EAttribute attribute) {
            return defaultAttributeCandidates(attribute.getEAttributeType());
        }
        return Optional.empty();
    }

    /** Dispatcher by structural feature; empty when the feature does not belong to the element's class. */
    static Optional<List<?>> getCandidates(EObject self, EStructuralFeature feature) {
        if (self == null || feature == null || !self.eClass().getEAllStructuralFeatures().contains(feature)) {
            return Optional.empty();
        }
        return getCandidates(self, feature.getName());
    }

    /**
     * Converts a candidate into the value stored in the feature. The identity, except where a rule declares a
     * conversion (for example {@code OperationForm.operation}, which stores the operation's name).
     */
    static Object getFeatureValue(EObject self, String featureName, Object candidate) {
        if (self == null || featureName == null) {
            return candidate;
        }
        return EsmFieldRules
            .lookup(self.eClass(), featureName)
            .filter(r -> r.featureValue != null)
            .map(r -> r.featureValue.apply(self, candidate))
            .orElse(candidate);
    }

    /** Booleans: TRUE, FALSE. Enums: every literal's instance in declaration order. Otherwise free-form. */
    private static Optional<List<?>> defaultAttributeCandidates(EClassifier type) {
        if (type instanceof EEnum eEnum) {
            List<Object> literals = new ArrayList<>();
            for (EEnumLiteral literal : eEnum.getELiterals()) {
                literals.add(literal.getInstance());
            }
            return Optional.of(List.copyOf(literals));
        }
        java.lang.Class<?> instanceClass = type.getInstanceClass();
        if (instanceClass == boolean.class || instanceClass == Boolean.class) {
            return Optional.of(List.of(Boolean.TRUE, Boolean.FALSE));
        }
        return Optional.empty();
    }

    private static Collection<?> safeApply(EsmFieldRules.FieldRule rule, EObject self) {
        try {
            Collection<?> result = rule.candidates().apply(self);
            return result == null ? List.of() : result;
        } catch (RuntimeException e) {
            // C3: candidate functions are total; an incomplete element yields no candidates
            return List.of();
        }
    }

    // --- labels ---------------------------------------------------------------------------------------

    /**
     * Labels for every candidate of the field, aligned with {@link #getCandidates(EObject, String)}: the rule's
     * label (or the default: simple name, enum literal, boolean, string), replaced by the fully qualified name
     * where two candidates would share a label, and suffixed with {@code #n} if that still collides. Unique
     * within the list.
     */
    static List<String> getCandidateLabels(EObject self, String featureName) {
        List<?> candidates = getCandidates(self, featureName).orElse(List.of());
        Optional<EsmFieldRules.FieldRule> rule = EsmFieldRules.lookup(self == null ? null : self.eClass(), featureName);
        List<String> labels = new ArrayList<>();
        for (Object candidate : candidates) {
            labels.add(baseLabel(self, rule, candidate));
        }
        for (int i = 0; i < labels.size(); i++) {
            if (java.util.Collections.frequency(labels, labels.get(i)) > 1) {
                String base = labels.get(i);
                for (int j = i; j < labels.size(); j++) {
                    if (labels.get(j).equals(base)) {
                        labels.set(j, qualifiedLabel(candidates.get(j), base));
                    }
                }
            }
        }
        for (int i = 0; i < labels.size(); i++) {
            String label = labels.get(i);
            int n = 1;
            for (int j = i + 1; j < labels.size(); j++) {
                if (labels.get(j).equals(label)) {
                    labels.set(j, label + "#" + (++n));
                }
            }
        }
        return labels;
    }

    /** The label of one candidate within the field's candidate list (unique within that list). */
    static String getCandidateLabel(EObject self, String featureName, Object candidate) {
        List<?> candidates = getCandidates(self, featureName).orElse(List.of());
        int index = candidates.indexOf(candidate);
        if (index >= 0) {
            return getCandidateLabels(self, featureName).get(index);
        }
        return baseLabel(self, EsmFieldRules.lookup(self == null ? null : self.eClass(), featureName), candidate);
    }

    /**
     * Inverse of {@link #getCandidateLabel}: the candidate whose label equals {@code label}; otherwise the single
     * candidate whose simple name or fully qualified name equals it. Empty when none or ambiguous.
     */
    static Optional<Object> findCandidateByLabel(EObject self, String featureName, String label) {
        if (label == null) {
            return Optional.empty();
        }
        List<?> candidates = getCandidates(self, featureName).orElse(List.of());
        List<String> labels = getCandidateLabels(self, featureName);
        int index = labels.indexOf(label);
        if (index >= 0) {
            return Optional.of(candidates.get(index));
        }
        List<Object> matches = new ArrayList<>();
        for (Object candidate : candidates) {
            if (label.equals(simpleName(candidate)) || label.equals(qualifiedLabel(candidate, null))) {
                matches.add(candidate);
            }
        }
        return matches.size() == 1 ? Optional.of(matches.get(0)) : Optional.empty();
    }

    private static String baseLabel(EObject self, Optional<EsmFieldRules.FieldRule> rule, Object candidate) {
        if (rule.isPresent() && rule.get().label != null) {
            try {
                String label = rule.get().label.apply(self, candidate);
                if (label != null) {
                    return label;
                }
            } catch (RuntimeException e) {
                // fall back to the default label
            }
        }
        String name = simpleName(candidate);
        return name != null ? name : String.valueOf(candidate);
    }

    private static String simpleName(Object candidate) {
        Object named = candidate;
        if (candidate instanceof DataFeatureReference ref && !(candidate instanceof DataFeature)) {
            named = ref.getMember();
        } else if (candidate instanceof RelationFeatureReference ref && !(candidate instanceof RelationFeature)) {
            named = ref.getMember();
        }
        if (named instanceof hu.blackbelt.judo.meta.esm.namespace.NamedElement element) {
            return element.getName();
        }
        if (named instanceof hu.blackbelt.judo.meta.esm.namespace.Annotation annotation) {
            // not a NamedElement; the Designer displays candidate.name (SelectAnnotationGroup::Select)
            return annotation.getName();
        }
        if (named instanceof org.eclipse.emf.common.util.Enumerator enumerator) {
            return enumerator.getLiteral();
        }
        return named == null ? null : String.valueOf(named);
    }

    private static String qualifiedLabel(Object candidate, String fallback) {
        Object named = candidate;
        if (candidate instanceof DataFeatureReference ref && !(candidate instanceof DataFeature)) {
            named = ref.getMember();
        } else if (candidate instanceof RelationFeatureReference ref && !(candidate instanceof RelationFeature)) {
            named = ref.getMember();
        }
        if (named instanceof hu.blackbelt.judo.meta.esm.namespace.NamedElement element) {
            try {
                String fq = element.getFQName();
                if (fq != null) {
                    return fq;
                }
            } catch (RuntimeException e) {
                // detached element without a namespace
            }
        }
        return fallback;
    }

    /** Removes nulls and duplicates, keeping the first occurrence's position. */
    static List<?> normalize(Collection<?> values) {
        LinkedHashSet<Object> unique = new LinkedHashSet<>();
        values.stream().filter(Objects::nonNull).forEach(unique::add);
        return List.copyOf(unique);
    }
}
