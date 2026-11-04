package hu.blackbelt.judo.meta.esm.validation.rules.accesspoint;

import hu.blackbelt.judo.meta.esm.accesspoint.Claim;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;

/**
 * Validation rules for Claim.
 *
 * Source EVL file:
 * - validations/accesspoint/claim.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    Claim.class
)
public class ClaimValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_CLAIM_ATTRIBUTE_MUST_BE_DEFINED =
        "ClaimAttributeMustBeDefined";

    // ==================== ClaimAttributeMustBeDefined ====================

    @Constraint(
        name = CONSTRAINT_CLAIM_ATTRIBUTE_MUST_BE_DEFINED,
        message = "Claim must have an attribute reference defined"
    )
    public ValidationRule claimAttributeMustBeDefined() {
        return (element, ctx) -> {
            Claim self = (Claim) element;

            if (self.getAttribute() == null) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.namespace.NamedElement
                    ? ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Claim of actor type: " +
                        containerName +
                        " must have an attribute reference defined."
                );
            }

            return ValidationResult.pass();
        };
    }
}
