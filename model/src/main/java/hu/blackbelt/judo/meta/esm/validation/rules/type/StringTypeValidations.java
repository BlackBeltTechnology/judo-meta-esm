package hu.blackbelt.judo.meta.esm.validation.rules.type;

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.rules.namespace.NamedElementValidations;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for StringType.
 *
 * Source EVL file:
 * - validations/type/string.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    StringType.class
)
public class StringTypeValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_VALID_MAX_LENGTH = "ValidMaxLength";
    public static final String CONSTRAINT_VALID_REGEX = "ValidRegex";

    // ==================== Critique Name Constants ====================
    public static final String CRITIQUE_MAX_LENGTH_IS_NOT_TOO_LARGE =
        "MaxLengthIsNotTooLarge";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_VALID_MAX_LENGTH = "guardValidMaxLength";
    public static final String GUARD_MAX_LENGTH_IS_NOT_TOO_LARGE =
        "guardMaxLengthIsNotTooLarge";
    public static final String GUARD_VALID_REGEX = "guardValidRegex";

    /**
     * EVL: ValidMaxLength (constraint)
     * Check: self.maxLength > 0
     */
    @Constraint(
        name = CONSTRAINT_VALID_MAX_LENGTH,
        message = "MaxLength must be greater than 0"
    )
    @Guard(method = GUARD_VALID_MAX_LENGTH)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule validMaxLength() {
        return (element, ctx) -> {
            StringType self = (StringType) element;

            if (self.getMaxLength() <= 0) {
                return ValidationResult.fail(
                    "MaxLength must be greater than 0: " + self.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardValidMaxLength(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        StringType self = (StringType) element;
        return self.eContainer() != null;
    }

    /**
     * EVL: MaxLengthIsNotTooLarge (critique)
     * Check: self.maxLength <= 4000
     */
    @Critique(
        name = CRITIQUE_MAX_LENGTH_IS_NOT_TOO_LARGE,
        message = "MaxLength is recommended to be less than/equals to 4000"
    )
    @Guard(method = GUARD_MAX_LENGTH_IS_NOT_TOO_LARGE)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule maxLengthIsNotTooLarge() {
        return (element, ctx) -> {
            StringType self = (StringType) element;

            if (self.getMaxLength() > 4000) {
                return ValidationResult.fail(
                    "MaxLength is recommended to be less than/equals to 4000: " +
                        self.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardMaxLengthIsNotTooLarge(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        StringType self = (StringType) element;
        return self.eContainer() != null;
    }

    /**
     * EVL: ValidRegex (constraint)
     * Check: esmUtils.isRegex(self.regExp)
     */
    @Constraint(
        name = CONSTRAINT_VALID_REGEX,
        message = "Invalid regular expression"
    )
    @Guard(method = GUARD_VALID_REGEX)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule validRegex() {
        return (element, ctx) -> {
            StringType self = (StringType) element;

            if (!EsmUtils.isRegex(self.getRegExp())) {
                return ValidationResult.fail(
                    "Invalid regular expression of " + self.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardValidRegex(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        StringType self = (StringType) element;
        return (
            self.eContainer() != null &&
            self.getRegExp() != null &&
            !self.getRegExp().isEmpty()
        );
    }
}
