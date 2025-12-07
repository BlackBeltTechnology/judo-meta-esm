package hu.blackbelt.judo.meta.esm.validation.rules.type;

import hu.blackbelt.judo.meta.esm.measure.DurationType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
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
 * Validation rules for TimestampType.
 *
 * Source EVL file:
 * - validations/type/timestamp.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    TimestampType.class
)
public class TimestampTypeValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_TIMESTAMP_BASE_UNIT_IS_VALID =
        "TimeStampBaseUnitIsValid";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_TIMESTAMP_BASE_UNIT_IS_VALID =
        "guardTimeStampBaseUnitIsValid";

    private static final List<DurationType> VALID_TIMESTAMP_BASE_UNITS =
        Arrays.asList(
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
        name = CONSTRAINT_TIMESTAMP_BASE_UNIT_IS_VALID,
        message = "Base unit of timestamp type is invalid"
    )
    @Guard(method = GUARD_TIMESTAMP_BASE_UNIT_IS_VALID)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule timeStampBaseUnitIsValid() {
        return (element, ctx) -> {
            TimestampType self = (TimestampType) element;

            if (!VALID_TIMESTAMP_BASE_UNITS.contains(self.getBaseUnit())) {
                return ValidationResult.fail(
                    "Base unit of timestamp type: " +
                        self.getName() +
                        " is invalid."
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
