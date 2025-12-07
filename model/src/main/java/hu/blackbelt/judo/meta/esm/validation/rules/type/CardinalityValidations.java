package hu.blackbelt.judo.meta.esm.validation.rules.type;

import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.type.Cardinality;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for Cardinality from cardinality.evl
 * Total: 3 rules (3 constraints)
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(Cardinality.class)
public class CardinalityValidations {

    // ==================== Lower Bound Validation ====================

    @Constraint(
        name = "CardinalityLowerIsGreaterThanOrEqualToZero",
        message = "Lower attribute must be greater than or equal to zero"
    )
    public ValidationRule cardinalityLowerIsGreaterThanOrEqualToZero() {
        return (element, ctx) -> {
            Cardinality self = (Cardinality) element;

            if (self.getLower() < 0) {
                String name = getElementName(self);
                return ValidationResult.fail(
                    "Lower attribute of: " + name + " must be greater than or equal to zero"
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Lower vs Upper Validation ====================

    @Constraint(
        name = "LowerMustBeLessOrEqualToUpper",
        message = "Lower must be less or equal to upper"
    )
    public ValidationRule lowerMustBeLessOrEqualToUpper() {
        return (element, ctx) -> {
            Cardinality self = (Cardinality) element;

            // upper == -1 means unbounded
            if (self.getUpper() != -1 && self.getLower() > self.getUpper()) {
                return ValidationResult.fail(
                    "Lower (" + self.getLower() + ") must be less or equal to upper (" +
                    self.getUpper() + ")"
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Upper Bound Validation ====================

    @Constraint(
        name = "CardinalityUpperIsAtLeastOne",
        message = "Invalid upper attribute"
    )
    public ValidationRule cardinalityUpperIsAtLeastOne() {
        return (element, ctx) -> {
            Cardinality self = (Cardinality) element;

            // Upper must be positive or -1 (unbounded)
            if (self.getUpper() <= 0 && self.getUpper() != -1) {
                return ValidationResult.fail("Invalid upper attribute: " + self.getUpper());
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Helper Methods ====================

    /**
     * Helper method to get the name of the element for error messages.
     * Cardinality is typically a mixin, so we try to get the name from the element itself.
     */
    private String getElementName(Cardinality cardinality) {
        if (cardinality instanceof NamedElement) {
            NamedElement named = (NamedElement) cardinality;
            return named.getName() != null ? named.getName() : "unknown";
        }
        return "unknown";
    }
}
