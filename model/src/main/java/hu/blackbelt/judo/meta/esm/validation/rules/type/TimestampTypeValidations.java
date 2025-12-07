package hu.blackbelt.judo.meta.esm.validation.rules.type;

import hu.blackbelt.judo.meta.esm.measure.DurationType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

import java.util.Arrays;
import java.util.List;

/**
 * Validation rules for TimestampType.
 *
 * Source EVL file:
 * - validations/type/timestamp.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(TimestampType.class)
public class TimestampTypeValidations {

    private static final List<DurationType> VALID_TIMESTAMP_BASE_UNITS = Arrays.asList(
        DurationType.MICROSECOND,
        DurationType.NANOSECOND,
        DurationType.MILLISECOND,
        DurationType.SECOND,
        DurationType.MINUTE,
        DurationType.HOUR,
        DurationType.DAY
    );

    /**
     * EVL: TimeStampBaseUnitIsValid (constraint)
     * Check: baseUnit is one of: microsecond, nanosecond, millisecond, second, minute, hour, day
     */
    @Constraint(
        name = "TimeStampBaseUnitIsValid",
        message = "Base unit of timestamp type is invalid"
    )
    @Guard(method = "guardTimeStampBaseUnitIsValid")
    @Satisfies(constraints = "NamedElementHasContainer")
    public ValidationRule timeStampBaseUnitIsValid() {
        return (element, ctx) -> {
            TimestampType self = (TimestampType) element;

            if (!VALID_TIMESTAMP_BASE_UNITS.contains(self.getBaseUnit())) {
                return ValidationResult.fail(
                    "Base unit of timestamp type: " + self.getName() + " is invalid."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardTimeStampBaseUnitIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TimestampType self = (TimestampType) element;
        return self.eContainer() != null;
    }
}
