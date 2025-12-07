package hu.blackbelt.judo.meta.esm.validation.rules.measure;

import hu.blackbelt.judo.meta.esm.measure.MeasuredType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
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

    /**
     * EVL: ValidScale (constraint)
     * Check: self.scale > 0
     */
    @Constraint(
        name = "ValidScale",
        message = "Scale of measured type must be greater than 0"
    )
    @Guard(method = "guardValidScale")
    @Satisfies(constraints = "NamedElementHasContainer")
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
