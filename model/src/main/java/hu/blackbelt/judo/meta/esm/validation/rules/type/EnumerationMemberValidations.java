package hu.blackbelt.judo.meta.esm.validation.rules.type;

import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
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

    /**
     * EVL: EnumerationMemberValueIsUnique (constraint)
     * Check: not self.eContainer.members.excluding(self).exists(m | m.ordinal == self.ordinal)
     */
    @Constraint(
        name = "EnumerationMemberValueIsUnique",
        message = "Enum member numbers are not unique"
    )
    @Guard(method = "guardEnumerationMemberValueIsUnique")
    @Satisfies(constraints = "NamedElementHasContainer")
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
