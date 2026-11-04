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
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.Claim;
import hu.blackbelt.judo.meta.esm.accesspoint.ClaimType;
import hu.blackbelt.judo.meta.esm.operation.InheritedOperationReference;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationPackage;
import hu.blackbelt.judo.meta.esm.operation.Parameter;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.EditResult;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.VirtualFeature;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.InheritedDataFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.InheritedRelationFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.StructurePackage;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.Cardinality;
import hu.blackbelt.judo.meta.esm.type.TypePackage;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.util.EContentAdapter;
import org.eclipse.emf.ecore.util.EcoreUtil;

/**
 * Write side behind {@code EsmUtils.setValue / addValue / removeValue}: validates, applies the Designer
 * follow-on changes (transcribed from the {@code esm.odesign} property edit operations) and records every
 * change. Never opens a transaction; a failing write is rolled back and reported as a rejection.
 * <p>
 * Package-private implementation detail; the public API is the static facade on {@link EsmUtils}.
 */
final class EsmFieldEditor {

    static final String CARDINALITY = "cardinality";
    static final String AGGREGATION = "aggregation";
    static final String COMPOSITION = "composition";
    static final String FEATURES_AS_OPTIONAL = "featuresAsOptional";
    static final String SUPER_TYPES = "superTypes";

    static final String ZERO_ONE = "0..1";
    static final String ONE_ONE = "1..1";
    static final String ZERO_MANY = "0..*";

    private EsmFieldEditor() {
    }

    // ---------------------------------------------------------------- virtual features

    /** Virtual features of a class: Designer fields that do not map to one structural feature. */
    static List<VirtualFeature> virtualFeatures(EClass type) {
        List<VirtualFeature> result = new ArrayList<>();
        if (type == null) {
            return result;
        }
        if (TypePackage.Literals.CARDINALITY.isSuperTypeOf(type)) {
            result.add(new VirtualFeature(CARDINALITY, String.class, List.of("lower", "upper")));
        }
        if (StructurePackage.Literals.ONE_WAY_RELATION_MEMBER.isSuperTypeOf(type)) {
            result.add(new VirtualFeature(COMPOSITION, Boolean.class, List.of("relationKind", "memberType", "reverseCascadeDelete")));
            result.add(new VirtualFeature(AGGREGATION, Boolean.class, List.of("relationKind")));
        }
        if (OperationPackage.Literals.OPERATION.isSuperTypeOf(type)) {
            result.add(new VirtualFeature(FEATURES_AS_OPTIONAL, Boolean.class, List.of("input", "wrapAsOptional")));
        }
        return result;
    }

    static boolean isVirtual(EObject self, String name) {
        return self != null && virtualFeatures(self.eClass()).stream().anyMatch(v -> v.name().equals(name));
    }

    /** Whether the virtual feature applies to the element in its current state (the Designer shows it). */
    static boolean virtualApplicable(EObject self, String name) {
        if (!isVirtual(self, name)) {
            return false;
        }
        return switch (name) {
            case COMPOSITION -> self instanceof OneWayRelationMember r && inEntity(r);
            case AGGREGATION -> self instanceof OneWayRelationMember r && !inEntity(r) && r.eContainer() instanceof TransferObjectType;
            case FEATURES_AS_OPTIONAL -> self instanceof Operation op && op.getInput() != null;
            default -> true;
        };
    }

    /** Current value of a virtual feature, or empty when it does not apply. */
    static Optional<Object> virtualValue(EObject self, String name) {
        if (!virtualApplicable(self, name)) {
            return Optional.empty();
        }
        return switch (name) {
            case CARDINALITY -> Optional.of(cardinalityOf((Cardinality) self));
            case COMPOSITION -> Optional.of(((RelationFeature) self).getRelationKind() == RelationKind.COMPOSITION);
            case AGGREGATION -> Optional.of(((RelationFeature) self).getRelationKind() == RelationKind.AGGREGATION);
            case FEATURES_AS_OPTIONAL -> Optional.of(((Operation) self).getInput().isWrapAsOptional());
            default -> Optional.empty();
        };
    }

    /** The Designer's cardinality label: {@code upper <> 1 -> 0..*, lower == 0 -> 0..1, else 1..1}. */
    static String cardinalityOf(Cardinality c) {
        return c.getUpper() != 1 ? ZERO_MANY : c.getLower() == 0 ? ZERO_ONE : ONE_ONE;
    }

    /**
     * Cardinality candidates as the Designer offers them: relations {@code getCardinalityOptions} (DERIVED
     * relations cannot be 1..1), accesses 0..1 / 0..*, parameters and others 0..1 / 1..1.
     */
    static List<String> cardinalityCandidates(Cardinality self) {
        if (self instanceof RelationFeature relation) {
            return relation.getMemberType() == MemberType.DERIVED
                ? List.of(ZERO_ONE, ZERO_MANY)
                : List.of(ZERO_ONE, ONE_ONE, ZERO_MANY);
        }
        if (self instanceof Access) {
            return List.of(ZERO_ONE, ZERO_MANY);
        }
        return List.of(ZERO_ONE, ONE_ONE);
    }

    /** Registers the virtual-feature candidates in the rule table. Called once from the rule initialisation. */
    static void register() {
        EsmFieldRules
            .register(TypePackage.Literals.CARDINALITY, CARDINALITY)
            .candidates(Cardinality.class, EsmFieldEditor::cardinalityCandidates);
        // Access::BasicGroup::Cardinality is enabled for derived accesses only
        EsmFieldRules
            .register(hu.blackbelt.judo.meta.esm.accesspoint.AccesspointPackage.Literals.ACCESS, CARDINALITY)
            .candidates(Cardinality.class, EsmFieldEditor::cardinalityCandidates)
            .editable(Access.class, a -> a.getAccessType() == hu.blackbelt.judo.meta.esm.accesspoint.AccessType.DERIVED);
        // OneWayRelation::BasicGroup::Composition: enabled when STORED
        EsmFieldRules
            .register(StructurePackage.Literals.ONE_WAY_RELATION_MEMBER, COMPOSITION)
            .candidates(OneWayRelationMember.class, r -> virtualApplicable(r, COMPOSITION) ? List.of(true, false) : List.of())
            .editable(OneWayRelationMember.class, r -> r.getMemberType() == MemberType.STORED);
        // TransferObjectRelation::BasicGroup::Aggregation: enabled when not TRANSIENT and the owner is mapped
        EsmFieldRules
            .register(StructurePackage.Literals.ONE_WAY_RELATION_MEMBER, AGGREGATION)
            .candidates(OneWayRelationMember.class, r -> virtualApplicable(r, AGGREGATION) ? List.of(true, false) : List.of())
            .editable(
                OneWayRelationMember.class,
                r -> r.getMemberType() != MemberType.TRANSIENT && r.eContainer() instanceof TransferObjectType owner && owner.isMapped()
            );
        // Operation::InputGroupGroup::FeaturesAsOptional: enabled when the input type is not mapped
        EsmFieldRules
            .register(OperationPackage.Literals.OPERATION, FEATURES_AS_OPTIONAL)
            .candidates(Operation.class, op -> virtualApplicable(op, FEATURES_AS_OPTIONAL) ? List.of(true, false) : List.of())
            .editable(
                Operation.class,
                op -> op.getInput() != null && !(op.getInput().getTarget() instanceof TransferObjectType to && to.isMapped())
            );
    }

    // ---------------------------------------------------------------- reading

    /** Current value of a structural or virtual feature; empty for unknown features. */
    static Optional<Object> getValue(EObject self, String name) {
        if (self == null || name == null) {
            return Optional.empty();
        }
        if (isVirtual(self, name)) {
            return virtualValue(self, name);
        }
        if (SUPER_TYPES.equals(name) && self instanceof hu.blackbelt.judo.meta.esm.structure.Class type) {
            return Optional.of(type.getGeneralizations().stream().map(g -> g.getTarget()).toList());
        }
        EStructuralFeature feature = self.eClass().getEStructuralFeature(name);
        return feature == null ? Optional.empty() : Optional.ofNullable(self.eGet(feature));
    }

    // ---------------------------------------------------------------- editability (refined by the metadata rules)

    static boolean isReadOnlyElement(EObject self) {
        return (
            self instanceof InheritedDataFeatureReference ||
            self instanceof InheritedRelationFeatureReference ||
            self instanceof InheritedOperationReference
        );
    }

    /** Whether the field can be written: not on inherited references, rule editability, EMF changeability. */
    static boolean isEditable(EObject self, String name) {
        if (self == null || name == null || isReadOnlyElement(self)) {
            return false;
        }
        Optional<EsmFieldRules.FieldRule> rule = EsmFieldRules.lookup(self.eClass(), name);
        if (rule.isPresent() && rule.get().editable != null && !safeTest(rule.get(), self)) {
            return false;
        }
        if (isVirtual(self, name)) {
            return virtualApplicable(self, name);
        }
        if (SUPER_TYPES.equals(name)) {
            return self instanceof hu.blackbelt.judo.meta.esm.structure.Class;
        }
        EStructuralFeature feature = self.eClass().getEStructuralFeature(name);
        return feature != null && feature.isChangeable() && !feature.isDerived();
    }

    private static boolean safeTest(EsmFieldRules.FieldRule rule, EObject self) {
        try {
            return rule.editable.test(self);
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** Whether the Designer offers an empty choice for the field. */
    static boolean isUnsettable(EObject self, String name) {
        return EsmFieldRules.lookup(self.eClass(), name).map(r -> Boolean.TRUE.equals(r.unsettable)).orElse(false);
    }

    // ---------------------------------------------------------------- setValue

    static EditResult setValue(EObject self, String name, Object value) {
        if (self == null || name == null) {
            return EditResult.rejected("No element or feature given");
        }
        if (isReadOnlyElement(self)) {
            return EditResult.rejected("'" + name + "' is not editable on " + label(self) + ": inherited members are edited on their owner");
        }
        boolean virtual = isVirtual(self, name);
        EStructuralFeature feature = virtual ? null : self.eClass().getEStructuralFeature(name);
        if (!virtual && feature == null) {
            return EditResult.rejected("Unknown feature '" + name + "' on " + self.eClass().getName());
        }
        if (feature != null && feature.isMany()) {
            return EditResult.rejected("'" + name + "' is many-valued: use addValue / removeValue");
        }
        EditResult notEditable = notEditable(self, name);
        if (notEditable != null) {
            return notEditable;
        }

        Object converted = value;
        if (self instanceof OperationForm form && "operation".equals(name)) {
            Optional<Operation> operation = resolveOperation(form, value);
            if (value != null && operation.isEmpty()) {
                return rejectedNotCandidate(self, name, value);
            }
            converted = operation.orElse(null);
        }

        Optional<List<?>> candidates = EsmCandidates.getCandidates(self, name);
        if (converted == null) {
            if (virtual || (candidates.isPresent() && !isUnsettable(self, name)) || (feature != null && isPrimitive(feature))) {
                return EditResult.rejected("'" + name + "' cannot be cleared on " + label(self));
            }
        } else if (candidates.isPresent()) {
            if (!candidates.get().contains(converted)) {
                return rejectedNotCandidate(self, name, converted);
            }
        } else if (feature != null && !feature.getEType().isInstance(converted)) {
            return EditResult.rejected(
                "'" + name + "' expects " + feature.getEType().getName() + ", got " + converted.getClass().getSimpleName()
            );
        }

        Object current = getValue(self, name).orElse(null);
        Object stored = self instanceof OperationForm && "operation".equals(name) && converted != null
            ? ((Operation) converted).getName()
            : normalise(self, name, converted);
        if (Objects.equals(current, stored)) {
            return EditResult.unchanged();
        }
        final Object toApply = converted;
        return record(self, () -> apply(self, name, feature, toApply));
    }

    /** Rejection for a field the Designer hides or disables, naming the applicability condition; null when editable. */
    private static EditResult notEditable(EObject self, String name) {
        if (!EsmFieldRules.isFeatureApplicable(self, name)) {
            String condition = EsmFieldRules.getApplicabilityCondition(self.eClass(), name);
            return EditResult.rejected(
                "'" + name + "' does not apply to " + label(self) + (condition.isEmpty() ? "" : " (applies when " + condition + ")")
            );
        }
        if (!isEditable(self, name)) {
            return EditResult.rejected("'" + name + "' is not editable on " + label(self) + " in its current state");
        }
        return null;
    }

    private static boolean isPrimitive(EStructuralFeature feature) {
        java.lang.Class<?> c = feature.getEType().getInstanceClass();
        return c != null && c.isPrimitive();
    }

    private static Optional<Operation> resolveOperation(OperationForm form, Object value) {
        List<Operation> candidates = EsmUtils.getOperationCandidates(form);
        if (value instanceof Operation operation) {
            return candidates.contains(operation) ? Optional.of(operation) : Optional.empty();
        }
        if (value instanceof String name) {
            return candidates.stream().filter(o -> name.equals(o.getName())).findFirst();
        }
        return Optional.empty();
    }

    private static EditResult rejectedNotCandidate(EObject self, String name, Object value) {
        List<String> labels = EsmUtils.getCandidateLabels(self, name);
        return EditResult.rejected(
            "'" + valueLabel(value) + "' is not an allowed value of '" + name + "' on " + label(self) + "; allowed: " + labels
        );
    }

    /** Value as stored for the comparison with the current value. */
    private static Object normalise(EObject self, String name, Object value) {
        if (value == null && ("iconName".equals(name) || "applicationIcon".equals(name))) {
            return "";
        }
        return value;
    }

    /** Applies the value and the Designer's follow-on changes. */
    private static void apply(EObject self, String name, EStructuralFeature feature, Object value) {
        switch (name) {
            case CARDINALITY -> setCardinality((Cardinality) self, (String) value);
            case AGGREGATION -> ((RelationFeature) self).setRelationKind(
                Boolean.TRUE.equals(value) ? RelationKind.AGGREGATION : RelationKind.ASSOCIATION
            );
            case COMPOSITION -> setComposition((RelationFeature) self, Boolean.TRUE.equals(value));
            case FEATURES_AS_OPTIONAL -> ((Operation) self).getInput().setWrapAsOptional(Boolean.TRUE.equals(value));
            default -> applyStructural(self, name, feature, value);
        }
    }

    private static void applyStructural(EObject self, String name, EStructuralFeature feature, Object value) {
        if ("memberType".equals(name) && self instanceof DataMember member) {
            // EntityAttribute / TransferObjectAttribute ::BasicGroup::MemberType
            member.setMemberType((MemberType) value);
            if (value == MemberType.DERIVED) {
                member.setRequired(false);
            }
        } else if ("memberType".equals(name) && self instanceof RelationFeature relation) {
            relation.setMemberType((MemberType) value);
            if (inEntity(relation)) {
                // OneWayRelation::BasicGroup::MemberType
                if (value == MemberType.DERIVED) {
                    relation.setReverseCascadeDelete(false);
                    relation.setRelationKind(RelationKind.ASSOCIATION);
                    relation.setLower(0);
                }
            } else {
                // TransferObjectRelation::BasicGroup::MemberType
                if (value == MemberType.TRANSIENT) {
                    relation.setRelationKind(RelationKind.AGGREGATION);
                }
                if (value == MemberType.DERIVED) {
                    relation.setLower(0);
                }
            }
        } else if ("dataType".equals(name) && self instanceof DataMember member) {
            member.setDataType((hu.blackbelt.judo.meta.esm.type.Primitive) value);
            if (member.eContainer() instanceof EntityType || member.isIsQuery()) {
                // EntityAttribute / Query ::BasicGroup::DataType
                EsmUtils.purifyAttribute(member);
            } else {
                // TransferObjectAttribute::BasicGroup::DataType
                member.setBinding(null);
            }
        } else if ("iconName".equals(name) || "applicationIcon".equals(name)) {
            // Services.updateIconName / updateApplicationIcon
            self.eSet(feature, value == null ? "" : value);
        } else if (self instanceof OperationForm form && "operation".equals(name)) {
            // VisualElement::OperationForm::Operation stores the operation's name (page and action-group forms; the
            // Designer does not offer re-targeting a table-operation form)
            Operation operation = (Operation) value;
            form.setOperation(operation == null ? null : operation.getName());
        } else if (self instanceof TransferObjectType to && "name".equals(name)) {
            // JudoDesignerResourceAdapter: a name change runs Services.updateRepresentations, whose model part is
            // EsmUtils.fixTransferUi (pages renamed <name>_View_Edit / _Form / _Table, missing pages added)
            to.setName((String) value);
            EsmUtils.fixTransferUi(to);
        } else if (self instanceof RelationFeature relation && "target".equals(name)) {
            // JudoDesignerResourceAdapter: a target change runs Services.purifyRelation (= EsmUtils.purifyRelation)
            // and moves a two-way partner to the new target
            relation.setTarget((hu.blackbelt.judo.meta.esm.structure.Class) value);
            if (value != null) {
                EsmUtils.purifyRelation(relation);
                if (relation instanceof hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember twoWay && twoWay.getPartner() != null) {
                    twoWay.getTarget().getRelations().add(twoWay.getPartner());
                }
            }
        } else if (self instanceof ActorType actor && "principal".equals(name)) {
            EsmUtils.setPrincipal(actor, (TransferObjectType) value);
        } else if (self instanceof TransferObjectType to && "mappedEntity".equals(name)) {
            if (value == null) {
                EsmUtils.removeMapping(to);
            } else {
                EsmUtils.setMapping(to, (EntityType) value);
            }
        } else if (self instanceof Operation operation && "inputType".equals(name)) {
            EsmUtils.setInput(operation, (TransferObjectType) value);
        } else if (self instanceof Operation operation && "outputType".equals(name)) {
            EsmUtils.setOutput(operation, (TransferObjectType) value);
        } else if (value == null && !(feature instanceof EReference)) {
            self.eUnset(feature);
        } else {
            self.eSet(feature, EsmCandidates.getFeatureValue(self, name, value));
        }
    }

    private static void setCardinality(Cardinality self, String value) {
        switch (value) {
            case ZERO_ONE -> {
                self.setLower(0);
                self.setUpper(1);
            }
            case ONE_ONE -> {
                self.setLower(1);
                self.setUpper(1);
            }
            default -> {
                self.setLower(0);
                self.setUpper(-1);
                if (self instanceof RelationFeature relation) {
                    if (inEntity(relation)) {
                        relation.setReverseCascadeDelete(false); // OneWayRelation::BasicGroup::Cardinality
                    } else {
                        relation.setRelationKind(RelationKind.AGGREGATION); // TransferObjectRelation::...::Cardinality
                    }
                }
            }
        }
    }

    private static void setComposition(RelationFeature relation, boolean composition) {
        // OneWayRelation::BasicGroup::Composition
        if (composition) {
            relation.setRelationKind(RelationKind.COMPOSITION);
            relation.setMemberType(MemberType.STORED);
            relation.setReverseCascadeDelete(false);
        } else {
            relation.setRelationKind(RelationKind.ASSOCIATION);
        }
    }

    static boolean inEntity(RelationFeature relation) {
        return relation.eContainer() instanceof EntityType;
    }

    // ---------------------------------------------------------------- addValue / removeValue

    static EditResult addValue(EObject self, String name, Object value) {
        return editMany(self, name, value, true);
    }

    static EditResult removeValue(EObject self, String name, Object value) {
        return editMany(self, name, value, false);
    }

    private static EditResult editMany(EObject self, String name, Object value, boolean add) {
        if (self == null || name == null || value == null) {
            return EditResult.rejected("No element, feature or value given");
        }
        if (isReadOnlyElement(self)) {
            return EditResult.rejected("'" + name + "' is not editable on " + label(self) + ": inherited members are edited on their owner");
        }
        EditResult notEditable = notEditable(self, name);
        if (notEditable != null) {
            return notEditable;
        }
        if (SUPER_TYPES.equals(name) && self instanceof hu.blackbelt.judo.meta.esm.structure.Class type) {
            if (!(value instanceof hu.blackbelt.judo.meta.esm.structure.Class superType)) {
                return rejectedNotCandidate(self, name, value);
            }
            boolean present = type.getGeneralizations().stream().anyMatch(g -> g.getTarget() == superType);
            if (add == present) {
                return EditResult.unchanged();
            }
            return add
                ? record(self, () -> EsmUtils.addSuperType(type, superType))
                : record(self, () -> EsmUtils.removeSuperType(type, superType));
        }
        EStructuralFeature feature = self.eClass().getEStructuralFeature(name);
        if (feature == null || !feature.isMany()) {
            return EditResult.rejected("'" + name + "' is not a many-valued feature of " + self.eClass().getName());
        }
        if (self instanceof Operation operation && "faults".equals(name)) {
            return editFaults(operation, value, add);
        }
        if (self instanceof ActorType actor && "claims".equals(name)) {
            return editClaims(actor, value, add);
        }
        if (feature instanceof EReference reference && reference.isContainment()) {
            return EditResult.rejected("'" + name + "' contains elements: create or delete them instead");
        }
        @SuppressWarnings("unchecked")
        EList<Object> list = (EList<Object>) self.eGet(feature);
        if (add) {
            if (list.contains(value)) {
                return EditResult.unchanged();
            }
            Optional<List<?>> candidates = EsmCandidates.getCandidates(self, name);
            if (candidates.isPresent() ? !candidates.get().contains(value) : !feature.getEType().isInstance(value)) {
                return rejectedNotCandidate(self, name, value);
            }
            return record(self, () -> list.add(value));
        }
        if (!list.contains(value)) {
            return EditResult.unchanged();
        }
        return record(self, () -> list.remove(value));
    }

    private static EditResult editFaults(Operation operation, Object value, boolean add) {
        if (!add) {
            if (value instanceof Parameter fault) {
                return operation.getFaults().contains(fault) ? record(operation, () -> EcoreUtil.remove(fault)) : EditResult.unchanged();
            }
            if (value instanceof TransferObjectType type) {
                boolean present = operation.getFaults().stream().anyMatch(f -> f.getTarget() == type);
                return present ? record(operation, () -> EsmUtils.removeFault(operation, type)) : EditResult.unchanged();
            }
            return rejectedNotCandidate(operation, "faults", value);
        }
        if (!(value instanceof TransferObjectType type) || !EsmUtils.getParameterTargetCandidates(operation, "faults").contains(type)) {
            return rejectedNotCandidate(operation, "faults", value);
        }
        if (operation.getFaults().stream().anyMatch(f -> f.getTarget() == type)) {
            return EditResult.unchanged();
        }
        return record(operation, () -> EsmUtils.addFault(operation, type));
    }

    private static EditResult editClaims(ActorType actor, Object value, boolean add) {
        if (!add) {
            if (value instanceof Claim claim) {
                return actor.getClaims().contains(claim) ? record(actor, () -> EcoreUtil.remove(claim)) : EditResult.unchanged();
            }
            if (value instanceof DataMember attribute) {
                List<Claim> claims = actor.getClaims().stream().filter(c -> c.getAttribute() == attribute).toList();
                return claims.isEmpty() ? EditResult.unchanged() : record(actor, () -> claims.forEach(EcoreUtil::remove));
            }
            return rejectedNotCandidate(actor, "claims", value);
        }
        if (!(value instanceof DataMember attribute)) {
            return rejectedNotCandidate(actor, "claims", value);
        }
        if (actor.getClaims().stream().anyMatch(c -> c.getAttribute() == attribute)) {
            return EditResult.unchanged();
        }
        // ActorType::RealmGroup::Claims "New": a claim of type UNDEFINED on the attribute
        return record(actor, () -> EsmUtils.addClaim(actor, ClaimType.UNDEFINED, attribute));
    }

    // ---------------------------------------------------------------- change recording and rollback

    /** Runs the edit while recording every notification of the element's model; rolls back on failure. */
    private static EditResult record(EObject self, Runnable edit) {
        Recorder recorder = new Recorder();
        Notifier scope = self.eResource() != null ? self.eResource() : EcoreUtil.getRootContainer(self);
        scope.eAdapters().add(recorder);
        try {
            edit.run();
        } catch (RuntimeException e) {
            recorder.stop(scope);
            recorder.undo();
            return EditResult.rejected(e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
        }
        recorder.stop(scope);
        return EditResult.applied(recorder.changes());
    }

    /** Collects the notifications of a model while attached; can reverse them. */
    private static final class Recorder extends EContentAdapter {

        private final List<Notification> notifications = new ArrayList<>();
        private boolean recording = true;

        @Override
        public void notifyChanged(Notification notification) {
            super.notifyChanged(notification);
            if (
                recording &&
                !notification.isTouch() &&
                notification.getNotifier() instanceof EObject &&
                notification.getFeature() instanceof EStructuralFeature &&
                notification.getEventType() != Notification.REMOVING_ADAPTER &&
                notification.getEventType() != Notification.RESOLVE
            ) {
                notifications.add(notification);
            }
        }

        void stop(Notifier scope) {
            recording = false;
            scope.eAdapters().remove(this);
        }

        List<EditResult.Change> changes() {
            List<EditResult.Change> result = new ArrayList<>();
            for (Notification n : notifications) {
                EStructuralFeature feature = (EStructuralFeature) n.getFeature();
                Object oldValue = n.getEventType() == Notification.MOVE ? null : n.getOldValue();
                Object newValue = n.getEventType() == Notification.REMOVE_MANY ? null : n.getNewValue();
                result.add(new EditResult.Change((EObject) n.getNotifier(), feature.getName(), oldValue, newValue));
            }
            return result;
        }

        @SuppressWarnings("unchecked")
        void undo() {
            for (int i = notifications.size() - 1; i >= 0; i--) {
                Notification n = notifications.get(i);
                EObject element = (EObject) n.getNotifier();
                EStructuralFeature feature = (EStructuralFeature) n.getFeature();
                try {
                    switch (n.getEventType()) {
                        case Notification.SET, Notification.UNSET -> {
                            if (!feature.isMany()) {
                                element.eSet(feature, n.getOldValue());
                            }
                        }
                        case Notification.ADD -> ((EList<Object>) element.eGet(feature)).remove(n.getNewValue());
                        case Notification.ADD_MANY -> ((EList<Object>) element.eGet(feature)).removeAll((Collection<?>) n.getNewValue());
                        case Notification.REMOVE -> {
                            EList<Object> list = (EList<Object>) element.eGet(feature);
                            if (!list.contains(n.getOldValue())) {
                                list.add(Math.min(Math.max(n.getPosition(), 0), list.size()), n.getOldValue());
                            }
                        }
                        case Notification.REMOVE_MANY -> {
                            EList<Object> list = (EList<Object>) element.eGet(feature);
                            for (Object o : (Collection<?>) n.getOldValue()) {
                                if (!list.contains(o)) {
                                    list.add(o);
                                }
                            }
                        }
                        case Notification.MOVE -> {
                            EList<Object> list = (EList<Object>) element.eGet(feature);
                            list.move((int) (Integer) n.getOldValue(), n.getPosition());
                        }
                        default -> {
                        }
                    }
                } catch (RuntimeException ignored) {
                    // best effort: continue restoring the remaining changes
                }
            }
        }
    }

    // ---------------------------------------------------------------- labels

    private static String label(EObject element) {
        if (element instanceof hu.blackbelt.judo.meta.esm.namespace.NamedElement named && named.getName() != null) {
            return element.eClass().getName() + " " + named.getName();
        }
        return element.eClass().getName();
    }

    private static String valueLabel(Object value) {
        if (value instanceof hu.blackbelt.judo.meta.esm.namespace.NamedElement named) {
            return named.getName();
        }
        return String.valueOf(value);
    }
}
