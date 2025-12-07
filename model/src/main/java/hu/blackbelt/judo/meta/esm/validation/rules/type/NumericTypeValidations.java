package hu.blackbelt.judo.meta.esm.validation.rules.type;

import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.rules.namespace.NamedElementValidations;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for NumericType.
 *
 * Source EVL file:
 * - validations/type/numeric.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    NumericType.class
)
public class NumericTypeValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_SCALE_IS_LOWER_THAN_PRECISION =
        "ScaleIsLowerThanPrecision";
    public static final String CONSTRAINT_VALID_SCALE = "ValidScale";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_SCALE_IS_LOWER_THAN_PRECISION =
        "guardScaleIsLowerThanPrecision";
    public static final String GUARD_VALID_SCALE = "guardValidScale";

    /**
     * EVL: ScaleIsLowerThanPrecision (constraint)
     * Check: self.precision > self.scale
     */
    @Constraint(
        name = CONSTRAINT_SCALE_IS_LOWER_THAN_PRECISION,
        message = "Scale must be less than precision"
    )
    @Guard(method = GUARD_SCALE_IS_LOWER_THAN_PRECISION)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule scaleIsLowerThanPrecision() {
        return (element, ctx) -> {
            NumericType self = (NumericType) element;

            if (self.getPrecision() <= self.getScale()) {
                return ValidationResult.fail(
                    "Scale (" +
                        self.getScale() +
                        ") of type '" +
                        self.getName() +
                        "' must be less than precision (" +
                        self.getPrecision() +
                        ")"
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardScaleIsLowerThanPrecision(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        NumericType self = (NumericType) element;
        return self.eContainer() != null;
    }

    /**
     * EVL: ValidScale (constraint)
     * Check: self.scale >= 0
     */
    @Constraint(
        name = CONSTRAINT_VALID_SCALE,
        message = "Scale must be at least 0"
    )
    @Guard(method = GUARD_VALID_SCALE)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule validScale() {
        return (element, ctx) -> {
            NumericType self = (NumericType) element;

            if (self.getScale() < 0) {
                return ValidationResult.fail(
                    "Scale (" +
                        self.getScale() +
                        ") of type '" +
                        self.getName() +
                        "' must be at least 0"
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardValidScale(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        NumericType self = (NumericType) element;
        return self.eContainer() != null;
    }
}
