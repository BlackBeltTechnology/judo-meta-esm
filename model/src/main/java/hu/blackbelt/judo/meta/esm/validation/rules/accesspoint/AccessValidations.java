package hu.blackbelt.judo.meta.esm.validation.rules.accesspoint;

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.AccessType;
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

    // Constraint names
    public static final String CONSTRAINT_GETTER_MUST_BE_SET_IF_TYPE_IS_DERIVED =
        "GetterMustBeSetIfTypeIsDerived";
    public static final String CONSTRAINT_ACCESS_TARGET_MUST_BE_MAPPED =
        "AccessTargetMustBeMapped";
    public static final String CONSTRAINT_DERIVED_ACCESS_IS_SINGLE_OR_COLLECTION =
        "DerivedAccessIsSingleOrCollection";

    // Guard method names
    public static final String GUARD_GETTER_MUST_BE_SET_IF_TYPE_IS_DERIVED =
        "guardGetterMustBeSetIfTypeIsDerived";

    /**
     * EVL: GetterMustBeSetIfTypeIsDerived (constraint)
     */
    @Constraint(
        name = CONSTRAINT_GETTER_MUST_BE_SET_IF_TYPE_IS_DERIVED,
        message = "Getter expression must be set if access is derived"
    )
    @Guard(method = GUARD_GETTER_MUST_BE_SET_IF_TYPE_IS_DERIVED)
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
        name = CONSTRAINT_ACCESS_TARGET_MUST_BE_MAPPED,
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

    /**
     * EVL: DerivedAccessIsSingleOrCollection (constraint)
     * 
     * Designer only allows 0..1 or 0..* for derived access.
     */
    @Constraint(
        name = CONSTRAINT_DERIVED_ACCESS_IS_SINGLE_OR_COLLECTION,
        message = "Derived access must have cardinality of 0..1 or 0..*"
    )
    @Guard(method = GUARD_GETTER_MUST_BE_SET_IF_TYPE_IS_DERIVED)
    public ValidationRule derivedAccessIsSingleOrCollection() {
        return (element, ctx) -> {
            Access self = (Access) element;

            boolean isValid = self.getLower() == 0 && 
                (self.getUpper() == 1 || self.getUpper() == -1);

            if (!isValid) {
                return ValidationResult.fail(
                    "Derived access " +
                        self.getName() +
                        " must have cardinality of 0..1 or 0..* (lower bound 0, upper bound 1 or unbounded)."
                );
            }

            return ValidationResult.pass();
        };
    }
}
