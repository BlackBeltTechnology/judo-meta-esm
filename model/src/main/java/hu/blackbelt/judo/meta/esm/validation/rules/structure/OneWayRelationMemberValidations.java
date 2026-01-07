package hu.blackbelt.judo.meta.esm.validation.rules.structure;

import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.rules.namespace.NamedElementValidations;
import java.util.stream.Stream;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for OneWayRelationMember from oneWayRelationMember.evl
 * Organized by MemberType contexts: DERIVED, TRANSIENT, STORED, MAPPED
 * Total: 25 rules (22 constraints + 3 critiques)
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    OneWayRelationMember.class
)
public class OneWayRelationMemberValidations {

    // Constraint names - DERIVED
    public static final String CONSTRAINT_NOT_REVERSE_CASCADE_DELETE_IF_DERIVED =
        "NotReverseCascadeDeleteIfDerived";
    public static final String CONSTRAINT_NOT_COMPOSITION_IF_DERIVED =
        "NotCompositionIfDerived";
    public static final String CONSTRAINT_GETTER_IS_NOT_EMPTY_IF_DERIVED =
        "GetterIsNotEmptyIfDerived";
    public static final String CONSTRAINT_TARGET_HAS_MAPPING_IF_DERIVED =
        "TargetHasMappingIfDerived";
    public static final String CONSTRAINT_DERIVED_RELATION_IS_SINGLE_OR_COLLECTION =
        "DerivedRelationIsSingleOrCollection";
    public static final String CONSTRAINT_ENTITY_TYPE_DERIVED_RELATION_CANNOT_BE_AGGREGATION =
        "EntityTypeDerivedRelationCannotBeAggregation";

    // Critique names - DERIVED
    public static final String CRITIQUE_BINDING_IS_SELF_IF_DERIVED_AND_OWNER_IS_ENTITY_TYPE =
        "BindingIsSelfIfDerivedAndOwnerIsEntityType";

    // Constraint names - TRANSIENT
    public static final String CONSTRAINT_CONTAINER_IS_NOT_ENTITY_TYPE_IF_TRANSIENT =
        "ContainerIsNotEntityTypeIfTransient";
    public static final String CONSTRAINT_NOT_COMPOSITION_IF_TRANSIENT =
        "NotCompositionIfTransient";
    public static final String CONSTRAINT_AGGREGATION_IF_TRANSIENT =
        "AggregationIfTransient";

    // Constraint names - STORED
    public static final String CONSTRAINT_CONTAINER_IS_ENTITY_TYPE =
        "ContainerIsEntityType";
    public static final String CONSTRAINT_NOT_CONTAINMENT_AND_NOT_REVERSE_CASCADE_DELETE =
        "NotContainmentAndNotReverseCascadeDelete";
    public static final String CONSTRAINT_ENTITY_TYPE_STORED_RELATION_CANNOT_BE_AGGREGATION =
        "EntityTypeStoredRelationCannotBeAggregation";

    // Critique names - STORED
    public static final String CRITIQUE_BINDING_IS_SELF_IF_STORED =
        "BindingIsSelfIfStored";

    // Constraint names - MAPPED
    public static final String CONSTRAINT_CONTAINER_IS_NOT_ENTITY_TYPE_IF_MAPPED =
        "ContainerIsNotEntityTypeIfMapped";
    public static final String CONSTRAINT_CONTAINER_HAS_MAPPING_IF_MAPPED =
        "ContainerHasMappingIfMapped";
    public static final String CONSTRAINT_TARGET_HAS_MAPPING_IF_MAPPED =
        "TargetHasMappingIfMapped";
    public static final String CONSTRAINT_BINDING_IS_SET_IF_MAPPED =
        "BindingIsSetIfMapped";
    public static final String CONSTRAINT_BINDING_IS_VALID = "BindingIsValid";
    public static final String CONSTRAINT_BINDING_TARGET_IS_VALID =
        "BindingTargetIsValid";
    public static final String CONSTRAINT_CARDINALITY_MATCHES_BINDING_CARDINALITY =
        "CardinalityMatchesBindingCardinality";
    public static final String CONSTRAINT_BINDING_IS_NOT_MAPPED_BY_OTHER_MAPPED_RELATION =
        "BindingIsNotMappedByOtherMappedRelation";
    public static final String CONSTRAINT_AGGREGATION_ON_BOTH_SIDES_ARE_NOT_ALLOWED =
        "AggregationOnBothSidesAreNotAllowed";

    // Constraint names - MAPPED (changed from critique to constraint to match EVL)
    public static final String CONSTRAINT_NOT_CONTAINMENT_IF_MAPPED =
        "NotContainmentIfMapped";

    // Guard method names
    public static final String GUARD_DERIVED = "guardDerived";
    public static final String GUARD_BINDING_IS_SELF_IF_DERIVED_AND_OWNER_IS_ENTITY_TYPE =
        "guardBindingIsSelfIfDerivedAndOwnerIsEntityType";
    public static final String GUARD_ENTITY_TYPE_DERIVED_RELATION_CANNOT_BE_AGGREGATION =
        "guardEntityTypeDerivedRelationCannotBeAggregation";
    public static final String GUARD_TRANSIENT = "guardTransient";
    public static final String GUARD_STORED = "guardStored";
    public static final String GUARD_NOT_CONTAINMENT_AND_NOT_REVERSE_CASCADE_DELETE =
        "guardNotContainmentAndNotReverseCascadeDelete";
    public static final String GUARD_BINDING_IS_SELF_IF_STORED =
        "guardBindingIsSelfIfStored";
    public static final String GUARD_MAPPED = "guardMapped";
    public static final String GUARD_BINDING_IS_VALID = "guardBindingIsValid";
    public static final String GUARD_BINDING_TARGET_IS_VALID =
        "guardBindingTargetIsValid";
    public static final String GUARD_AGGREGATION_ON_BOTH_SIDES_ARE_NOT_ALLOWED =
        "guardAggregationOnBothSidesAreNotAllowed";

    // ==================== DERIVED One-Way Relations (7 rules) ====================

    public boolean guardDerived(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OneWayRelationMember self = (OneWayRelationMember) element;
        return (
            self.getMemberType() == MemberType.DERIVED &&
            ctx.satisfies(
                element,
                NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
            )
        );
    }

    @Constraint(
        name = CONSTRAINT_NOT_REVERSE_CASCADE_DELETE_IF_DERIVED,
        message = "Derived relation cannot be reverse cascade delete"
    )
    @Guard(method = GUARD_DERIVED)
    public ValidationRule notReverseCascadeDeleteIfDerived() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            if (self.isReverseCascadeDelete()) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Derived relation: " +
                        self.getName() +
                        " (in: " +
                        containerName +
                        ") cannot be reverse cascade delete."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_NOT_COMPOSITION_IF_DERIVED,
        message = "Derived one way relation cannot be composition"
    )
    @Guard(method = GUARD_DERIVED)
    public ValidationRule notCompositionIfDerived() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            if (self.getRelationKind() == RelationKind.COMPOSITION) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Derived one way relation: " +
                        self.getName() +
                        " (in: " +
                        containerName +
                        ") cannot be composition."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_GETTER_IS_NOT_EMPTY_IF_DERIVED,
        message = "Getter of derived one way relation cannot be empty"
    )
    @Guard(method = GUARD_DERIVED)
    public ValidationRule getterIsNotEmptyIfDerived() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            boolean hasGetter =
                self.getGetterExpression() != null &&
                self.getGetterExpression().trim().length() > 0;

            if (!hasGetter) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Getter of derived one way relation: " +
                        self.getName() +
                        " (in: " +
                        containerName +
                        ") cannot be empty."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardBindingIsSelfIfDerivedAndOwnerIsEntityType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OneWayRelationMember self = (OneWayRelationMember) element;
        return (
            self.getMemberType() == MemberType.DERIVED &&
            ctx.satisfies(
                element,
                NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
            ) &&
            self.eContainer() instanceof EntityType
        );
    }

    @Critique(
        name = CRITIQUE_BINDING_IS_SELF_IF_DERIVED_AND_OWNER_IS_ENTITY_TYPE,
        message = "Derived one way relation must bind itself"
    )
    @Guard(method = GUARD_BINDING_IS_SELF_IF_DERIVED_AND_OWNER_IS_ENTITY_TYPE)
    public ValidationRule bindingIsSelfIfDerivedAndOwnerIsEntityType() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            boolean bindsSelf =
                self.getBinding() != null && self.getBinding() == self;

            if (!bindsSelf) {
                String containerName =
                    ((EntityType) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Derived one way relation: " +
                        self.getName() +
                        " (in entity type: " +
                        containerName +
                        ") must bind itself."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_TARGET_HAS_MAPPING_IF_DERIVED,
        message = "Target of derived one way relation member must have mapping"
    )
    @Guard(method = GUARD_DERIVED)
    public ValidationRule targetHasMappingIfDerived() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            boolean targetHasMapping =
                self.getTarget() instanceof TransferObjectType &&
                ((TransferObjectType) self.getTarget()).getMapping() != null;

            if (!targetHasMapping) {
                return ValidationResult.fail(
                    "Target of derived one way relation member: " +
                        self.getName() +
                        " must have mapping."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_DERIVED_RELATION_IS_SINGLE_OR_COLLECTION,
        message = "Derived relation can not be required"
    )
    @Guard(method = GUARD_DERIVED)
    public ValidationRule derivedRelationIsSingleOrCollection() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            boolean isValid =
                self.getLower() == 0 &&
                (self.getUpper() == -1 || self.getUpper() == 1);

            if (!isValid) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Derived relation " +
                        self.getName() +
                        " in " +
                        containerName +
                        " can not be required."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardEntityTypeDerivedRelationCannotBeAggregation(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OneWayRelationMember self = (OneWayRelationMember) element;
        return (
            self.getMemberType() == MemberType.DERIVED &&
            ctx.satisfies(
                element,
                NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
            ) &&
            self.eContainer() instanceof EntityType
        );
    }

    @Constraint(
        name = CONSTRAINT_ENTITY_TYPE_DERIVED_RELATION_CANNOT_BE_AGGREGATION,
        message = "Derived relation in EntityType cannot use AGGREGATION"
    )
    @Guard(method = GUARD_ENTITY_TYPE_DERIVED_RELATION_CANNOT_BE_AGGREGATION)
    public ValidationRule entityTypeDerivedRelationCannotBeAggregation() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            if (self.getRelationKind() == RelationKind.AGGREGATION) {
                String containerName =
                    ((EntityType) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Derived relation " +
                        self.getName() +
                        " in EntityType " +
                        containerName +
                        " cannot use AGGREGATION. Use ASSOCIATION only."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== TRANSIENT One-Way Relations (3 rules) ====================

    public boolean guardTransient(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OneWayRelationMember self = (OneWayRelationMember) element;
        return (
            self.getMemberType() == MemberType.TRANSIENT &&
            ctx.satisfies(
                element,
                NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
            )
        );
    }

    @Constraint(
        name = CONSTRAINT_CONTAINER_IS_NOT_ENTITY_TYPE_IF_TRANSIENT,
        message = "Container of transient relation must be tansfer object type"
    )
    @Guard(method = GUARD_TRANSIENT)
    public ValidationRule containerIsNotEntityTypeIfTransient() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            boolean containerIsTransferObjectOnly =
                self.eContainer() instanceof TransferObjectType &&
                !(self.eContainer() instanceof EntityType);

            if (!containerIsTransferObjectOnly) {
                return ValidationResult.fail(
                    "Container of transient relation: " +
                        self.getName() +
                        " must be tansfer object type."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_NOT_COMPOSITION_IF_TRANSIENT,
        message = "Transient one way relation cannot be composition"
    )
    @Guard(method = GUARD_TRANSIENT)
    @Satisfies(
        constraints = CONSTRAINT_CONTAINER_IS_NOT_ENTITY_TYPE_IF_TRANSIENT
    )
    public ValidationRule notCompositionIfTransient() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            if (self.getRelationKind() == RelationKind.COMPOSITION) {
                String containerName =
                    ((TransferObjectType) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Transient one way relation: " +
                        self.getName() +
                        " in: " +
                        containerName +
                        " cannot be composition."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_AGGREGATION_IF_TRANSIENT,
        message = "Relation must be aggregation if transient"
    )
    @Guard(method = GUARD_TRANSIENT)
    public ValidationRule aggregationIfTransient() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            if (self.getRelationKind() != RelationKind.AGGREGATION) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Relation: " +
                        self.getName() +
                        " (in: " +
                        containerName +
                        ") must be aggregation if transient."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== STORED One-Way Relations (3 rules) ====================

    public boolean guardStored(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OneWayRelationMember self = (OneWayRelationMember) element;
        return (
            self.getMemberType() == MemberType.STORED &&
            ctx.satisfies(
                element,
                NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
            )
        );
    }

    @Constraint(
        name = CONSTRAINT_CONTAINER_IS_ENTITY_TYPE,
        message = "Container of stored one way relation must be entity type"
    )
    @Guard(method = GUARD_STORED)
    public ValidationRule containerIsEntityType() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            if (!(self.eContainer() instanceof EntityType)) {
                return ValidationResult.fail(
                    "Container of stored one way relation: " +
                        self.getName() +
                        " must be entity type."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardNotContainmentAndNotReverseCascadeDelete(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OneWayRelationMember self = (OneWayRelationMember) element;
        return (
            self.getMemberType() == MemberType.STORED &&
            ctx.satisfies(
                element,
                NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
            ) &&
            ctx.satisfies(element, CONSTRAINT_CONTAINER_IS_ENTITY_TYPE) &&
            self.isReverseCascadeDelete()
        );
    }

    @Constraint(
        name = CONSTRAINT_NOT_CONTAINMENT_AND_NOT_REVERSE_CASCADE_DELETE,
        message = "Reverse cascade delete one way relation cannot be containment"
    )
    @Guard(method = GUARD_NOT_CONTAINMENT_AND_NOT_REVERSE_CASCADE_DELETE)
    public ValidationRule notContainmentAndNotReverseCascadeDelete() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            if (self.getRelationKind() == RelationKind.COMPOSITION) {
                String containerName =
                    ((EntityType) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Reverse cascade delete one way relation: " +
                        self.getName() +
                        " (in: " +
                        containerName +
                        ") cannot be containment."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardBindingIsSelfIfStored(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OneWayRelationMember self = (OneWayRelationMember) element;
        return (
            self.getMemberType() == MemberType.STORED &&
            ctx.satisfies(
                element,
                NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
            ) &&
            ctx.satisfies(element, CONSTRAINT_CONTAINER_IS_ENTITY_TYPE)
        );
    }

    @Critique(
        name = CRITIQUE_BINDING_IS_SELF_IF_STORED,
        message = "Stored one way relation must bind itself"
    )
    @Guard(method = GUARD_BINDING_IS_SELF_IF_STORED)
    public ValidationRule bindingIsSelfIfStored() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            boolean bindsSelf =
                self.getBinding() != null && self.getBinding() == self;

            if (!bindsSelf) {
                String containerName =
                    ((EntityType) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Stored one way relation: " +
                        self.getName() +
                        " (in entity type: " +
                        containerName +
                        ") must bind itself."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_ENTITY_TYPE_STORED_RELATION_CANNOT_BE_AGGREGATION,
        message = "Stored relation in EntityType cannot use AGGREGATION"
    )
    @Guard(method = GUARD_STORED)
    public ValidationRule entityTypeStoredRelationCannotBeAggregation() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            if (self.getRelationKind() == RelationKind.AGGREGATION) {
                String containerName =
                    ((EntityType) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Stored relation " +
                        self.getName() +
                        " in EntityType " +
                        containerName +
                        " cannot use AGGREGATION. Use ASSOCIATION or COMPOSITION."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== MAPPED One-Way Relations (12 rules) ====================

    public boolean guardMapped(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OneWayRelationMember self = (OneWayRelationMember) element;
        return (
            self.getMemberType() == MemberType.MAPPED &&
            ctx.satisfies(
                element,
                NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
            )
        );
    }

    @Constraint(
        name = CONSTRAINT_CONTAINER_IS_NOT_ENTITY_TYPE_IF_MAPPED,
        message = "One way relation cannot be mapped"
    )
    @Guard(method = GUARD_MAPPED)
    public ValidationRule containerIsNotEntityTypeIfMapped() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            boolean containerIsTransferObjectOnly =
                self.eContainer() instanceof TransferObjectType &&
                !(self.eContainer() instanceof EntityType);

            if (!containerIsTransferObjectOnly) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "One way relation: " +
                        self.getName() +
                        " (in entity type: " +
                        containerName +
                        ") cannot be mapped."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_CONTAINER_HAS_MAPPING_IF_MAPPED,
        message = "Container of mapped one way relation must have mapping"
    )
    @Guard(method = GUARD_MAPPED)
    public ValidationRule containerHasMappingIfMapped() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;
            TransferObjectType container =
                (TransferObjectType) self.eContainer();

            if (container.getMapping() == null) {
                return ValidationResult.fail(
                    "Container of mapped one way relation: " +
                        self.getName() +
                        " (in: " +
                        container.getName() +
                        ") must have mapping."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_TARGET_HAS_MAPPING_IF_MAPPED,
        message = "Target of mapped one way relation must have mapping"
    )
    @Guard(method = GUARD_MAPPED)
    public ValidationRule targetHasMappingIfMapped() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            boolean targetHasMapping =
                self.getTarget() instanceof TransferObjectType &&
                ((TransferObjectType) self.getTarget()).getMapping() != null;

            if (!targetHasMapping) {
                return ValidationResult.fail(
                    "Target of mapped one way relation: " +
                        self.getName() +
                        " must have mapping."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_NOT_CONTAINMENT_IF_MAPPED,
        message = "Mapped one way relation cannot be composition"
    )
    @Guard(method = GUARD_MAPPED)
    public ValidationRule notContainmentIfMapped() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            if (self.getRelationKind() == RelationKind.COMPOSITION) {
                String containerName =
                    ((TransferObjectType) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Mapped one way relation: " +
                        self.getName() +
                        " (in: " +
                        containerName +
                        ") cannot be composition."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_BINDING_IS_SET_IF_MAPPED,
        message = "Binding of mapped one way relation must be set"
    )
    @Guard(method = GUARD_MAPPED)
    public ValidationRule bindingIsSetIfMapped() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            if (self.getBinding() == null) {
                String containerName =
                    ((TransferObjectType) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Binding of mapped one way relation: " +
                        self.getName() +
                        " (in: " +
                        containerName +
                        ") must be set."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardBindingIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OneWayRelationMember self = (OneWayRelationMember) element;
        return (
            self.getMemberType() == MemberType.MAPPED &&
            ctx.satisfies(
                element,
                NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
            ) &&
            ctx.satisfies(element, CONSTRAINT_BINDING_IS_SET_IF_MAPPED) &&
            ctx.satisfies(element, CONSTRAINT_CONTAINER_HAS_MAPPING_IF_MAPPED)
        );
    }

    @Constraint(
        name = CONSTRAINT_BINDING_IS_VALID,
        message = "Binding of one way relation must match the container's mapping"
    )
    @Guard(method = GUARD_BINDING_IS_VALID)
    public ValidationRule bindingIsValid() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;
            TransferObjectType container =
                (TransferObjectType) self.eContainer();

            // Get all relations from mapping target and its super types
            boolean bindingValid = Stream.concat(
                Stream.of(container.getMapping().getTarget()),
                EsmUtils.getAllSuperTypes(
                    container.getMapping().getTarget()
                ).stream()
            )
                .flatMap(t -> t.getRelations().stream())
                .anyMatch(rel -> rel == self.getBinding());

            if (!bindingValid) {
                return ValidationResult.fail(
                    "Binding of one way relation: " +
                        self.getName() +
                        " (in: " +
                        container.getName() +
                        ") must match the container's mapping."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardBindingTargetIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OneWayRelationMember self = (OneWayRelationMember) element;
        return (
            self.getMemberType() == MemberType.MAPPED &&
            ctx.satisfies(
                element,
                NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
            ) &&
            ctx.satisfies(element, CONSTRAINT_BINDING_IS_SET_IF_MAPPED) &&
            ctx.satisfies(
                element,
                CONSTRAINT_CONTAINER_HAS_MAPPING_IF_MAPPED
            ) &&
            ctx.satisfies(element, CONSTRAINT_BINDING_IS_VALID)
        );
    }

    @Constraint(
        name = CONSTRAINT_BINDING_TARGET_IS_VALID,
        message = "Binding of one way relation must reference the type of or supertype of the mapping of the relation's target"
    )
    @Guard(method = GUARD_BINDING_TARGET_IS_VALID)
    public ValidationRule bindingTargetIsValid() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;
            TransferObjectType container =
                (TransferObjectType) self.eContainer();
            TransferObjectType target = (TransferObjectType) self.getTarget();

            if (!(self.getBinding() instanceof RelationFeature)) {
                return ValidationResult.pass();
            }

            RelationFeature binding = (RelationFeature) self.getBinding();
            hu.blackbelt.judo.meta.esm.structure.Class bindingTarget =
                binding.getTarget();
            hu.blackbelt.judo.meta.esm.structure.Class relationMappingTarget =
                target.getMapping().getTarget();

            // Check if binding target includes the relation's mapping target in its hierarchy
            boolean isValid = Stream.concat(
                Stream.of(bindingTarget),
                EsmUtils.getAllSuperTypes(bindingTarget).stream()
            ).anyMatch(t -> t == relationMappingTarget);

            if (!isValid) {
                return ValidationResult.fail(
                    "Binding of one way relation: " +
                        self.getName() +
                        " (in: " +
                        container.getName() +
                        ") must reference the type of or supertype of the mapping of the relation's target."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_CARDINALITY_MATCHES_BINDING_CARDINALITY,
        message = "Cardinality of mapped one way relation must match the cardinality of its binding"
    )
    @Guard(method = GUARD_BINDING_IS_VALID)
    public ValidationRule cardinalityMatchesBindingCardinality() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;

            if (!(self.getBinding() instanceof RelationFeature)) {
                return ValidationResult.pass();
            }

            RelationFeature binding = (RelationFeature) self.getBinding();

            boolean cardinalityMatches =
                self.getUpper() == binding.getUpper() &&
                self.getLower() == binding.getLower();

            if (!cardinalityMatches) {
                String containerName =
                    ((TransferObjectType) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Cardinality of mapped one way relation: " +
                        self.getName() +
                        " (in: " +
                        containerName +
                        ") must match the cardinality of its binding."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_BINDING_IS_NOT_MAPPED_BY_OTHER_MAPPED_RELATION,
        message = "Binding of mapped one way relation is mapped by other mapped relations"
    )
    @Guard(method = GUARD_BINDING_IS_VALID)
    public ValidationRule bindingIsNotMappedByOtherMappedRelation() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;
            hu.blackbelt.judo.meta.esm.structure.Class container =
                (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer();

            boolean hasDuplicate = EsmUtils.getAllRelationFeatures(container)
                .stream()
                .filter(r -> r.getMemberType() == MemberType.MAPPED)
                .filter(r -> r != self)
                .filter(r -> r instanceof OneWayRelationMember)
                .map(r -> (OneWayRelationMember) r)
                .anyMatch(
                    r ->
                        r.getBinding() != null &&
                        r.getBinding() == self.getBinding()
                );

            if (hasDuplicate) {
                String bindingContainerName = self.getBinding() instanceof
                        NamedElement &&
                    ((NamedElement) self.getBinding()).eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) ((NamedElement) self.getBinding()).eContainer()).getName()
                    : "unknown";
                String bindingName = self.getBinding() instanceof NamedElement
                    ? ((NamedElement) self.getBinding()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Binding: " +
                        bindingName +
                        " (in: " +
                        bindingContainerName +
                        ") of mapped one way relation: " +
                        self.getName() +
                        " (in: " +
                        container.getName() +
                        ") is mapped by other mapped relations."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardAggregationOnBothSidesAreNotAllowed(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        OneWayRelationMember self = (OneWayRelationMember) element;

        if (
            self.getMemberType() != MemberType.MAPPED ||
            !ctx.satisfies(
                element,
                NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
            ) ||
            !ctx.satisfies(element, CONSTRAINT_BINDING_IS_SET_IF_MAPPED) ||
            !ctx.satisfies(
                element,
                CONSTRAINT_CONTAINER_HAS_MAPPING_IF_MAPPED
            ) ||
            !ctx.satisfies(element, CONSTRAINT_BINDING_IS_VALID) ||
            !ctx.satisfies(element, CONSTRAINT_BINDING_TARGET_IS_VALID)
        ) {
            return false;
        }

        if (!(self.getBinding() instanceof TwoWayRelationMember)) {
            return false;
        }

        return self.getRelationKind() == RelationKind.AGGREGATION;
    }

    @Constraint(
        name = CONSTRAINT_AGGREGATION_ON_BOTH_SIDES_ARE_NOT_ALLOWED,
        message = "Circular aggregation found on relation"
    )
    @Guard(method = GUARD_AGGREGATION_ON_BOTH_SIDES_ARE_NOT_ALLOWED)
    public ValidationRule aggregationOnBothSidesAreNotAllowed() {
        return (element, ctx) -> {
            OneWayRelationMember self = (OneWayRelationMember) element;
            TwoWayRelationMember binding =
                (TwoWayRelationMember) self.getBinding();

            // Check if target has a relation that is aggregation, binds to binding's partner, and targets self's container
            boolean hasCircularAggregation = self
                .getTarget()
                .getRelations()
                .stream()
                .filter(r -> r.getRelationKind() == RelationKind.AGGREGATION)
                .filter(r -> r instanceof OneWayRelationMember)
                .map(r -> (OneWayRelationMember) r)
                .filter(
                    r ->
                        r.getBinding() != null &&
                        r.getBinding() == binding.getPartner()
                )
                .anyMatch(r -> r.getTarget() == self.eContainer());

            if (hasCircularAggregation) {
                OneWayRelationMember otherRelation = self
                    .getTarget()
                    .getRelations()
                    .stream()
                    .filter(
                        r -> r.getRelationKind() == RelationKind.AGGREGATION
                    )
                    .filter(r -> r instanceof OneWayRelationMember)
                    .map(r -> (OneWayRelationMember) r)
                    .filter(
                        r ->
                            r.getBinding() != null &&
                            r.getBinding() == binding.getPartner()
                    )
                    .filter(r -> r.getTarget() == self.eContainer())
                    .findFirst()
                    .orElse(null);

                String otherRelationFQName = otherRelation != null
                    ? EsmUtils.getOneWayRelationFQName(otherRelation)
                    : "unknown";

                return ValidationResult.fail(
                    "Circular aggregation found on relation: " +
                        EsmUtils.getOneWayRelationFQName(self) +
                        " <-> " +
                        otherRelationFQName +
                        " referencing the same bidirectional association"
                );
            }

            return ValidationResult.pass();
        };
    }
}
