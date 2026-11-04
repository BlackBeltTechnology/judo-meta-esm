package hu.blackbelt.judo.meta.esm.validation.rules.type;

import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.rules.namespace.NamedElementValidations;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for EnumerationMember.
 *
 * Source EVL file:
 * - validations/type/enumerationMember.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    EnumerationMember.class
)
public class EnumerationMemberValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_ENUMERATION_MEMBER_VALUE_IS_UNIQUE =
        "EnumerationMemberValueIsUnique";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_ENUMERATION_MEMBER_VALUE_IS_UNIQUE =
        "guardEnumerationMemberValueIsUnique";

    /**
     * EVL: EnumerationMemberValueIsUnique (constraint)
     * Check: not self.eContainer.members.excluding(self).exists(m | m.ordinal == self.ordinal)
     */
    @Constraint(
        name = CONSTRAINT_ENUMERATION_MEMBER_VALUE_IS_UNIQUE,
        message = "Enum member numbers are not unique"
    )
    @Guard(method = GUARD_ENUMERATION_MEMBER_VALUE_IS_UNIQUE)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule enumerationMemberValueIsUnique() {
        return (element, ctx) -> {
            EnumerationMember self = (EnumerationMember) element;
            EnumerationType container = (EnumerationType) self.eContainer();

            boolean hasDuplicate = container
                .getMembers()
                .stream()
                .filter(m -> m != self)
                .anyMatch(m -> m.getOrdinal() == self.getOrdinal());

            if (hasDuplicate) {
                return ValidationResult.fail(
                    "Enum member numbers of enum type '" +
                        container.getName() +
                        "' are not unique, conflicting ordinal number: " +
                        self.getOrdinal()
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardEnumerationMemberValueIsUnique(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        EnumerationMember self = (EnumerationMember) element;
        return self.eContainer() != null;
    }
}
