package hu.blackbelt.judo.meta.esm.validation.rules.type;

import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.rules.namespace.NamedElementValidations;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for EnumerationType and EnumerationMember.
 *
 * Source EVL files:
 * - validations/type/enumerationType.evl
 * - validations/type/enumerationMember.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    EnumerationType.class
)
public class EnumerationTypeValidations {

    // ==================== Critique Name Constants ====================
    public static final String CRITIQUE_ENUMERATION_CONTAINS_AT_LEAST_TWO_MEMBERS =
        "EnumerationContainsAtLeastTwoMembers";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_ENUMERATION_CONTAINS_AT_LEAST_TWO_MEMBERS =
        "guardEnumerationContainsAtLeastTwoMembers";

    // ==================== EnumerationType Validations ====================

    /**
     * EVL: EnumerationContainsAtLeastTwoMembers (critique)
     * Check: self.members.size() > 1
     */
    @Critique(
        name = CRITIQUE_ENUMERATION_CONTAINS_AT_LEAST_TWO_MEMBERS,
        message = "Enum shall have more than one members"
    )
    @Guard(method = GUARD_ENUMERATION_CONTAINS_AT_LEAST_TWO_MEMBERS)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule enumerationContainsAtLeastTwoMembers() {
        return (element, ctx) -> {
            EnumerationType self = (EnumerationType) element;

            if (self.getMembers().size() <= 1) {
                return ValidationResult.fail(
                    "Enum " +
                        self.getName() +
                        " shall have more than one members"
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardEnumerationContainsAtLeastTwoMembers(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        EnumerationType self = (EnumerationType) element;
        return self.eContainer() != null;
    }
}
