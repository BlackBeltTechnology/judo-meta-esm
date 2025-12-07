package hu.blackbelt.judo.meta.esm.validation.rules.structure;

import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.rules.namespace.NamedElementValidations;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for TwoWayRelationMember from twoWayRelationMember.evl
 * Total: 8 rules (7 constraints + 1 critique)
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    TwoWayRelationMember.class
)
public class TwoWayRelationMemberValidations {

    // Constraint names
    public static final String CONSTRAINT_TWO_WAY_RELATION_IS_STORED =
        "TwoWayRelationIsStored";
    public static final String CONSTRAINT_TWO_WAY_RELATION_CONTAINER_IS_ENTITY_TYPE =
        "TwoWayRelationContainerIsEntityType";
    public static final String CONSTRAINT_PARTNER_IS_NOT_SELF =
        "PartnerIsNotSelf";
    public static final String CONSTRAINT_VALID_PARTNER_RELATIONS =
        "ValidPartnerRelations";
    public static final String CONSTRAINT_VALID_PARTNER_TYPE =
        "ValidPartnerType";
    public static final String CONSTRAINT_TWO_WAY_RELATION_IS_NOT_COMPOSITION =
        "TwoWayRelationIsNotComposition";
    public static final String CONSTRAINT_AGGREGATION_ON_BOTH_SIDES_ARE_NOT_ALLOWED =
        "AggregationOnBothSidesAreNotAllowed";

    // Critique names
    public static final String CRITIQUE_AT_LEAST_ONE_REFERENCE_OF_BIDIRECTIONAL_ASSOCIATION_HAS_ZERO_LOWER_BOUND =
        "AtLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound";

    // Guard method names
    public static final String GUARD_TWO_WAY_RELATION_IS_STORED =
        "guardTwoWayRelationIsStored";
    public static final String GUARD_STORED_CONTEXT = "guardStoredContext";
    public static final String GUARD_AT_LEAST_ONE_REFERENCE_OF_BIDIRECTIONAL_ASSOCIATION_HAS_ZERO_LOWER_BOUND =
        "guardAtLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound";
    public static final String GUARD_AGGREGATION_ON_BOTH_SIDES_ARE_NOT_ALLOWED =
        "guardAggregationOnBothSidesAreNotAllowed";

    // ==================== Basic Member Type Validation ====================

    @Constraint(
        name = CONSTRAINT_TWO_WAY_RELATION_IS_STORED,
        message = "Bidirectional association must be stored"
    )
    @Guard(method = GUARD_TWO_WAY_RELATION_IS_STORED)
    public ValidationRule twoWayRelationIsStored() {
        return (element, ctx) -> {
            TwoWayRelationMember self = (TwoWayRelationMember) element;

            if (self.getMemberType() != MemberType.STORED) {
                return ValidationResult.fail(
                    "Bidirectional association: " +
                        self.getName() +
                        " must be stored."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardTwoWayRelationIsStored(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return ctx.satisfies(
            element,
            NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
        );
    }

    // ==================== Container Validation ====================

    public boolean guardStoredContext(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return ctx.satisfies(element, CONSTRAINT_TWO_WAY_RELATION_IS_STORED);
    }

    @Constraint(
        name = CONSTRAINT_TWO_WAY_RELATION_CONTAINER_IS_ENTITY_TYPE,
        message = "Container of bidirectional association must be entity type"
    )
    @Guard(method = GUARD_STORED_CONTEXT)
    public ValidationRule twoWayRelationContainerIsEntityType() {
        return (element, ctx) -> {
            TwoWayRelationMember self = (TwoWayRelationMember) element;

            if (
                !ctx.satisfies(
                    element,
                    NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
                )
            ) {
                return ValidationResult.pass();
            }

            if (!(self.eContainer() instanceof EntityType)) {
                return ValidationResult.fail(
                    "Container of bidirectional association: " +
                        self.getName() +
                        " must be entity type"
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Partner Validation ====================

    @Constraint(
        name = CONSTRAINT_PARTNER_IS_NOT_SELF,
        message = "Self partner relation found"
    )
    @Guard(method = GUARD_STORED_CONTEXT)
    public ValidationRule partnerIsNotSelf() {
        return (element, ctx) -> {
            TwoWayRelationMember self = (TwoWayRelationMember) element;

            if (self.getPartner() == self) {
                return ValidationResult.fail(
                    "Self partner relation found: " + self.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_VALID_PARTNER_RELATIONS,
        message = "Opposite partner relation must match"
    )
    @Guard(method = GUARD_STORED_CONTEXT)
    public ValidationRule validPartnerRelations() {
        return (element, ctx) -> {
            TwoWayRelationMember self = (TwoWayRelationMember) element;

            if (self.getPartner() == null) {
                return ValidationResult.fail(
                    "Partner of bidirectional association: " +
                        self.getName() +
                        " must be set"
                );
            }

            if (self.getPartner().getPartner() != self) {
                return ValidationResult.fail(
                    "Opposite partner relation of " +
                        self.getPartner().getName() +
                        " must be " +
                        self.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_VALID_PARTNER_TYPE,
        message = "Invalid partner relation"
    )
    @Guard(method = GUARD_STORED_CONTEXT)
    public ValidationRule validPartnerType() {
        return (element, ctx) -> {
            TwoWayRelationMember self = (TwoWayRelationMember) element;

            if (self.getPartner() == null) {
                return ValidationResult.pass();
            }

            boolean partnerContainerIsTarget =
                self.getPartner().eContainer() == self.getTarget();
            boolean partnerTargetIsContainer =
                self.getPartner().getTarget() == self.eContainer();

            if (!partnerContainerIsTarget || !partnerTargetIsContainer) {
                return ValidationResult.fail(
                    "Invalid partner relation: " +
                        self.getPartner().getName() +
                        " of relation: " +
                        self.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Cardinality Critique ====================

    public boolean guardAtLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TwoWayRelationMember self = (TwoWayRelationMember) element;

        if (
            !ctx.satisfies(element, CONSTRAINT_VALID_PARTNER_RELATIONS) ||
            !ctx.satisfies(element, CONSTRAINT_VALID_PARTNER_TYPE)
        ) {
            return false;
        }

        TwoWayRelationMember partner = self.getPartner();
        if (partner == null) {
            return false;
        }

        return (
            ctx.satisfies(partner, CONSTRAINT_VALID_PARTNER_RELATIONS) &&
            ctx.satisfies(partner, CONSTRAINT_VALID_PARTNER_TYPE)
        );
    }

    @Critique(
        name = CRITIQUE_AT_LEAST_ONE_REFERENCE_OF_BIDIRECTIONAL_ASSOCIATION_HAS_ZERO_LOWER_BOUND,
        message = "At least one reference of a bidirectional association should have lower bound with zero"
    )
    @Guard(
        method = GUARD_AT_LEAST_ONE_REFERENCE_OF_BIDIRECTIONAL_ASSOCIATION_HAS_ZERO_LOWER_BOUND
    )
    public ValidationRule atLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound() {
        return (element, ctx) -> {
            TwoWayRelationMember self = (TwoWayRelationMember) element;
            TwoWayRelationMember partner = self.getPartner();

            boolean hasZeroLowerBound =
                (self.getLower() == 0) || (partner.getLower() == 0);

            if (!hasZeroLowerBound) {
                return ValidationResult.fail(
                    "At least one reference of a bidirectional association should have lower bound with zero: " +
                        self.getName() +
                        " or " +
                        partner.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Relation Kind Validation ====================

    @Constraint(
        name = CONSTRAINT_TWO_WAY_RELATION_IS_NOT_COMPOSITION,
        message = "Bidirectional association cannot be composition"
    )
    @Guard(method = GUARD_STORED_CONTEXT)
    public ValidationRule twoWayRelationIsNotComposition() {
        return (element, ctx) -> {
            TwoWayRelationMember self = (TwoWayRelationMember) element;

            if (self.getRelationKind() == RelationKind.COMPOSITION) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Bidirectional association: " +
                        self.getName() +
                        "(in: " +
                        containerName +
                        ") cannot be composition."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardAggregationOnBothSidesAreNotAllowed(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TwoWayRelationMember self = (TwoWayRelationMember) element;

        if (
            !ctx.satisfies(element, CONSTRAINT_VALID_PARTNER_RELATIONS) ||
            !ctx.satisfies(element, CONSTRAINT_VALID_PARTNER_TYPE) ||
            !ctx.satisfies(
                element,
                CONSTRAINT_TWO_WAY_RELATION_IS_NOT_COMPOSITION
            )
        ) {
            return false;
        }

        TwoWayRelationMember partner = self.getPartner();
        if (partner == null) {
            return false;
        }

        if (
            !ctx.satisfies(partner, CONSTRAINT_VALID_PARTNER_RELATIONS) ||
            !ctx.satisfies(partner, CONSTRAINT_VALID_PARTNER_TYPE) ||
            !ctx.satisfies(
                partner,
                CONSTRAINT_TWO_WAY_RELATION_IS_NOT_COMPOSITION
            )
        ) {
            return false;
        }

        return self.getRelationKind() == RelationKind.AGGREGATION;
    }

    @Constraint(
        name = CONSTRAINT_AGGREGATION_ON_BOTH_SIDES_ARE_NOT_ALLOWED,
        message = "Partner of bidirectional association cannot be aggregation"
    )
    @Guard(method = GUARD_AGGREGATION_ON_BOTH_SIDES_ARE_NOT_ALLOWED)
    public ValidationRule aggregationOnBothSidesAreNotAllowed() {
        return (element, ctx) -> {
            TwoWayRelationMember self = (TwoWayRelationMember) element;
            TwoWayRelationMember partner = self.getPartner();

            if (partner.getRelationKind() != RelationKind.ASSOCIATION) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Partner of bidirectional association: " +
                        self.getName() +
                        "(in: " +
                        containerName +
                        ") cannot be aggregation."
                );
            }

            return ValidationResult.pass();
        };
    }
}
