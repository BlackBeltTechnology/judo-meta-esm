package hu.blackbelt.judo.meta.esm.validation.rules.structure;

import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for TwoWayRelationMember from twoWayRelationMember.evl
 * Total: 8 rules (7 constraints + 1 critique)
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(TwoWayRelationMember.class)
public class TwoWayRelationMemberValidations {

    // ==================== Basic Member Type Validation ====================

    @Constraint(
        name = "TwoWayRelationIsStored",
        message = "Bidirectional association must be stored"
    )
    @Guard(method = "guardTwoWayRelationIsStored")
    public ValidationRule twoWayRelationIsStored() {
        return (element, ctx) -> {
            TwoWayRelationMember self = (TwoWayRelationMember) element;

            if (self.getMemberType() != MemberType.STORED) {
                return ValidationResult.fail("Bidirectional association: " + self.getName() + " must be stored.");
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardTwoWayRelationIsStored(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return ctx.satisfies(element, "NamedElementHasContainer");
    }

    // ==================== Container Validation ====================

    public boolean guardStoredContext(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return ctx.satisfies(element, "TwoWayRelationIsStored");
    }

    @Constraint(
        name = "TwoWayRelationContainerIsEntityType",
        message = "Container of bidirectional association must be entity type"
    )
    @Guard(method = "guardStoredContext")
    public ValidationRule twoWayRelationContainerIsEntityType() {
        return (element, ctx) -> {
            TwoWayRelationMember self = (TwoWayRelationMember) element;

            if (!ctx.satisfies(element, "NamedElementHasContainer")) {
                return ValidationResult.pass();
            }

            if (!(self.eContainer() instanceof EntityType)) {
                return ValidationResult.fail("Container of bidirectional association: " + self.getName() +
                                            " must be entity type");
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Partner Validation ====================

    @Constraint(
        name = "PartnerIsNotSelf",
        message = "Self partner relation found"
    )
    @Guard(method = "guardStoredContext")
    public ValidationRule partnerIsNotSelf() {
        return (element, ctx) -> {
            TwoWayRelationMember self = (TwoWayRelationMember) element;

            if (self.getPartner() == self) {
                return ValidationResult.fail("Self partner relation found: " + self.getName());
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = "ValidPartnerRelations",
        message = "Opposite partner relation must match"
    )
    @Guard(method = "guardStoredContext")
    public ValidationRule validPartnerRelations() {
        return (element, ctx) -> {
            TwoWayRelationMember self = (TwoWayRelationMember) element;

            if (self.getPartner() == null) {
                return ValidationResult.fail("Partner of bidirectional association: " + self.getName() + " must be set");
            }

            if (self.getPartner().getPartner() != self) {
                return ValidationResult.fail("Opposite partner relation of " + self.getPartner().getName() +
                                            " must be " + self.getName());
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = "ValidPartnerType",
        message = "Invalid partner relation"
    )
    @Guard(method = "guardStoredContext")
    public ValidationRule validPartnerType() {
        return (element, ctx) -> {
            TwoWayRelationMember self = (TwoWayRelationMember) element;

            if (self.getPartner() == null) {
                return ValidationResult.pass();
            }

            boolean partnerContainerIsTarget = self.getPartner().eContainer() == self.getTarget();
            boolean partnerTargetIsContainer = self.getPartner().getTarget() == self.eContainer();

            if (!partnerContainerIsTarget || !partnerTargetIsContainer) {
                return ValidationResult.fail("Invalid partner relation: " + self.getPartner().getName() +
                                            " of relation: " + self.getName());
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

        if (!ctx.satisfies(element, "ValidPartnerRelations") ||
            !ctx.satisfies(element, "ValidPartnerType")) {
            return false;
        }

        TwoWayRelationMember partner = self.getPartner();
        if (partner == null) {
            return false;
        }

        return ctx.satisfies(partner, "ValidPartnerRelations") &&
               ctx.satisfies(partner, "ValidPartnerType");
    }

    @Critique(
        name = "AtLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound",
        message = "At least one reference of a bidirectional association should have lower bound with zero"
    )
    @Guard(method = "guardAtLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound")
    public ValidationRule atLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound() {
        return (element, ctx) -> {
            TwoWayRelationMember self = (TwoWayRelationMember) element;
            TwoWayRelationMember partner = self.getPartner();

            boolean hasZeroLowerBound = (self.getLower() == 0) || (partner.getLower() == 0);

            if (!hasZeroLowerBound) {
                return ValidationResult.fail("At least one reference of a bidirectional association should have lower bound with zero: " +
                                            self.getName() + " or " + partner.getName());
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Relation Kind Validation ====================

    @Constraint(
        name = "TwoWayRelationIsNotComposition",
        message = "Bidirectional association cannot be composition"
    )
    @Guard(method = "guardStoredContext")
    public ValidationRule twoWayRelationIsNotComposition() {
        return (element, ctx) -> {
            TwoWayRelationMember self = (TwoWayRelationMember) element;

            if (self.getRelationKind() == RelationKind.COMPOSITION) {
                String containerName = self.eContainer() instanceof hu.blackbelt.judo.meta.esm.structure.Class ?
                    ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName() : "unknown";
                return ValidationResult.fail("Bidirectional association: " + self.getName() +
                                            "(in: " + containerName + ") cannot be composition.");
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardAggregationOnBothSidesAreNotAllowed(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TwoWayRelationMember self = (TwoWayRelationMember) element;

        if (!ctx.satisfies(element, "ValidPartnerRelations") ||
            !ctx.satisfies(element, "ValidPartnerType") ||
            !ctx.satisfies(element, "TwoWayRelationIsNotComposition")) {
            return false;
        }

        TwoWayRelationMember partner = self.getPartner();
        if (partner == null) {
            return false;
        }

        if (!ctx.satisfies(partner, "ValidPartnerRelations") ||
            !ctx.satisfies(partner, "ValidPartnerType") ||
            !ctx.satisfies(partner, "TwoWayRelationIsNotComposition")) {
            return false;
        }

        return self.getRelationKind() == RelationKind.AGGREGATION;
    }

    @Constraint(
        name = "AggregationOnBothSidesAreNotAllowed",
        message = "Partner of bidirectional association cannot be aggregation"
    )
    @Guard(method = "guardAggregationOnBothSidesAreNotAllowed")
    public ValidationRule aggregationOnBothSidesAreNotAllowed() {
        return (element, ctx) -> {
            TwoWayRelationMember self = (TwoWayRelationMember) element;
            TwoWayRelationMember partner = self.getPartner();

            if (partner.getRelationKind() != RelationKind.ASSOCIATION) {
                String containerName = self.eContainer() instanceof hu.blackbelt.judo.meta.esm.structure.Class ?
                    ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName() : "unknown";
                return ValidationResult.fail("Partner of bidirectional association: " + self.getName() +
                                            "(in: " + containerName + ") cannot be aggregation.");
            }

            return ValidationResult.pass();
        };
    }
}
