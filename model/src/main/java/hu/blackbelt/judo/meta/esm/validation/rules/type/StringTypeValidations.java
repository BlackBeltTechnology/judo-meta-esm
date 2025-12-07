package hu.blackbelt.judo.meta.esm.validation.rules.type;

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for StringType.
 *
 * Source EVL file:
 * - validations/type/string.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(StringType.class)
public class StringTypeValidations {

    /**
     * EVL: ValidMaxLength (constraint)
     * Check: self.maxLength > 0
     */
    @Constraint(
        name = "ValidMaxLength",
        message = "MaxLength must be greater than 0"
    )
    @Guard(method = "guardValidMaxLength")
    @Satisfies(constraints = "NamedElementHasContainer")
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
        name = "MaxLengthIsNotTooLarge",
        message = "MaxLength is recommended to be less than/equals to 4000"
    )
    @Guard(method = "guardMaxLengthIsNotTooLarge")
    @Satisfies(constraints = "NamedElementHasContainer")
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
        name = "ValidRegex",
        message = "Invalid regular expression"
    )
    @Guard(method = "guardValidRegex")
    @Satisfies(constraints = "NamedElementHasContainer")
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
        return self.eContainer() != null &&
               self.getRegExp() != null &&
               !self.getRegExp().isEmpty();
    }
}
