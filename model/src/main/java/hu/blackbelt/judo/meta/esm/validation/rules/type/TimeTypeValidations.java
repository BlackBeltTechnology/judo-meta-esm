package hu.blackbelt.judo.meta.esm.validation.rules.type;

import hu.blackbelt.judo.meta.esm.measure.DurationType;
import hu.blackbelt.judo.meta.esm.type.TimeType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.rules.namespace.NamedElementValidations;
import java.util.Arrays;
import java.util.List;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for TimeType.
 *
 * Source EVL file:
 * - validations/type/time.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    TimeType.class
)
public class TimeTypeValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_TIME_BASE_UNIT_IS_VALID =
        "TimeBaseUnitIsValid";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_TIME_BASE_UNIT_IS_VALID =
        "guardTimeBaseUnitIsValid";

    private static final List<DurationType> VALID_TIME_BASE_UNITS =
        Arrays.asList(
            DurationType.MICROSECOND,
            DurationType.NANOSECOND,
            DurationType.MILLISECOND,
            DurationType.SECOND
        );

    /**
     * EVL: TimeBaseUnitIsValid (constraint)
     * Check: baseUnit is one of: microsecond, nanosecond, millisecond, second
     */
    @Constraint(
        name = CONSTRAINT_TIME_BASE_UNIT_IS_VALID,
        message = "Base unit of time type is invalid"
    )
    @Guard(method = GUARD_TIME_BASE_UNIT_IS_VALID)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule timeBaseUnitIsValid() {
        return (element, ctx) -> {
            TimeType self = (TimeType) element;

            if (!VALID_TIME_BASE_UNITS.contains(self.getBaseUnit())) {
                return ValidationResult.fail(
                    "Base unit of time type: " + self.getName() + " is invalid."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardTimeBaseUnitIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TimeType self = (TimeType) element;
        return self.eContainer() != null;
    }
}
