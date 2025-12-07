package hu.blackbelt.judo.meta.esm.validation.rules.accesspoint;

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.AccessType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for Access.
 *
 * Source EVL file:
 * - validations/accesspoint/access.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    Access.class
)
public class AccessValidations {

    /**
     * EVL: GetterMustBeSetIfTypeIsDerived (constraint)
     */
    @Constraint(
        name = "GetterMustBeSetIfTypeIsDerived",
        message = "Getter expression must be set if access is derived"
    )
    @Guard(method = "guardGetterMustBeSetIfTypeIsDerived")
    public ValidationRule getterMustBeSetIfTypeIsDerived() {
        return (element, ctx) -> {
            Access self = (Access) element;

            boolean hasGetter =
                self.getGetterExpression() != null &&
                !self.getGetterExpression().trim().isEmpty();

            if (!hasGetter) {
                return ValidationResult.fail(
                    "Getter expression must be set if access: " +
                        self.getName() +
                        " is derived."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardGetterMustBeSetIfTypeIsDerived(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Access self = (Access) element;
        return self.getAccessType() == AccessType.DERIVED;
    }

    /**
     * EVL: AccessTargetMustBeMapped (constraint)
     */
    @Constraint(
        name = "AccessTargetMustBeMapped",
        message = "Access target must be mapped"
    )
    public ValidationRule accessTargetMustBeMapped() {
        return (element, ctx) -> {
            Access self = (Access) element;

            if (!self.getTarget().isMapped()) {
                return ValidationResult.fail(
                    "Access target have to be mapped : " + self.getName() + "."
                );
            }

            return ValidationResult.pass();
        };
    }
}
