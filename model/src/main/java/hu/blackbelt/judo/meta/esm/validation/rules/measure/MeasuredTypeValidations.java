package hu.blackbelt.judo.meta.esm.validation.rules.measure;

import hu.blackbelt.judo.meta.esm.measure.MeasuredType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.rules.namespace.NamedElementValidations;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for MeasuredType.
 *
 * Source EVL file:
 * - validations/measure/measuredType.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    MeasuredType.class
)
public class MeasuredTypeValidations {

    // Constraint names
    public static final String CONSTRAINT_VALID_SCALE = "ValidScale";

    // Guard method names
    public static final String GUARD_VALID_SCALE = "guardValidScale";

    /**
     * EVL: ValidScale (constraint)
     * Check: self.scale > 0
     */
    @Constraint(
        name = CONSTRAINT_VALID_SCALE,
        message = "Scale of measured type must be greater than 0"
    )
    @Guard(method = GUARD_VALID_SCALE)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule validScale() {
        return (element, ctx) -> {
            MeasuredType self = (MeasuredType) element;

            if (self.getScale() <= 0) {
                return ValidationResult.fail(
                    "Scale (" +
                        self.getScale() +
                        ") of measured type '" +
                        self.getName() +
                        "' must be greater than 0."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardValidScale(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        MeasuredType self = (MeasuredType) element;
        return self.eContainer() != null;
    }
}
