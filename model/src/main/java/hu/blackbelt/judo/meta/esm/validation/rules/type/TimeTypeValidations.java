package hu.blackbelt.judo.meta.esm.validation.rules.type;

import hu.blackbelt.judo.meta.esm.measure.DurationType;
import hu.blackbelt.judo.meta.esm.type.TimeType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

import java.util.Arrays;
import java.util.List;

/**
 * Validation rules for TimeType.
 *
 * Source EVL file:
 * - validations/type/time.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(TimeType.class)
public class TimeTypeValidations {

    private static final List<DurationType> VALID_TIME_BASE_UNITS = Arrays.asList(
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
        name = "TimeBaseUnitIsValid",
        message = "Base unit of time type is invalid"
    )
    @Guard(method = "guardTimeBaseUnitIsValid")
    @Satisfies(constraints = "NamedElementHasContainer")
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
