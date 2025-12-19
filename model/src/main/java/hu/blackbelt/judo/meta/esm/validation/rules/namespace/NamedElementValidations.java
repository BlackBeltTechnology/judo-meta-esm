package hu.blackbelt.judo.meta.esm.validation.rules.namespace;

/*-
 * #%L
 * Judo :: Esm :: Model
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for {@link NamedElement}.
 *
 * <p>Translated from validations/namespace/namedElement.evl</p>
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    NamedElement.class
)
public class NamedElementValidations {

    // Constraint names
    public static final String CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER =
        "NamedElementHasContainer";
    public static final String CONSTRAINT_NAMED_ELEMENT_IS_UNIQUE_IN_ITS_CONTAINER =
        "NamedElementIsUniqueInItsContainer";
    public static final String CONSTRAINT_ELEMENT_NAME_NOT_EMPTY =
        "ElementNameNotEmpty";
    public static final String CONSTRAINT_NAMED_ELEMENT_NAME_CONTAINS_VALID_CHARACTERS =
        "NamedElementNameContainsValidCharacters";
    public static final String CONSTRAINT_NAMED_ELEMENT_NAME_CANNOT_CONTAIN_SUBSEQUENT_UNDERSCORES =
        "NamedElementNameCannotContainSubsequentUnderscores";
    public static final String CONSTRAINT_NAMED_ELEMENT_NAME_FIRST_CHARACTER_MUST_BE_A_LETTER =
        "NamedElementNameFirstCharacterMustBeALetter";
    public static final String CONSTRAINT_NAMED_ELEMENT_NAME_LAST_CHARACTER_CANNOT_BE_UNDERSCORE =
        "NamedElementNameLastCharacterCannotBeUnderscore";

    // Guard method names
    public static final String GUARD_HAS_CONTAINER = "hasContainer";

    /**
     * Guard: element has a container (not the root Model).
     *
     * EVL: {@code guard: not self.isKindOf(ESM!Model)}
     */
    public boolean hasContainer(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return !(element instanceof Model);
    }

    /**
     * Constraint: Named element must have a container.
     *
     * EVL:
     * <pre>
     * constraint NamedElementHasContainer {
     *     guard: not self.isKindOf(ESM!Model)
     *     check: self.eContainer.isDefined()
     *     message: "Named element " + self.name + " has no container"
     * }
     * </pre>
     */
    @Constraint(
        name = CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER,
        message = "Named element {element.name} has no container"
    )
    @Guard(method = GUARD_HAS_CONTAINER)
    public ValidationRule namedElementHasContainer() {
        return (element, ctx) -> {
            NamedElement self = (NamedElement) element;
            return self.eContainer() != null
                ? ValidationResult.pass()
                : ValidationResult.fail(
                      "Named element " + self.getName() + " has no container"
                  );
        };
    }

    /**
     * Constraint: Named element must be unique in its container.
     *
     * EVL:
     * <pre>
     * constraint NamedElementIsUniqueInItsContainer {
     *     guard: self.satisfies("NamedElementHasContainer")
     *     check: not self.eContainer.eContents.excluding(self).select(c | c.isKindOf(ESM!NamedElement))
     *         .exists(ne | ne.name.toLowerCase() == self.name.toLowerCase())
     *     message: "Named element " + self.name + " is not unique in its container"
     * }
     * </pre>
     */
    @Constraint(
        name = CONSTRAINT_NAMED_ELEMENT_IS_UNIQUE_IN_ITS_CONTAINER,
        message = "Named element {element.name} is not unique in its container"
    )
    public ValidationRule namedElementIsUniqueInItsContainer() {
        return (element, ctx) -> {
            NamedElement self = (NamedElement) element;

            // Guard: satisfies NamedElementHasContainer
            if (!ctx.satisfies(CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER)) {
                return ValidationResult.pass();
            }

            // Check uniqueness in container
            String selfNameLower = self.getName() != null
                ? self.getName().toLowerCase()
                : "";

            boolean hasDuplicate = self
                .eContainer()
                .eContents()
                .stream()
                .filter(c -> c != self)
                .filter(c -> c instanceof NamedElement)
                .map(c -> (NamedElement) c)
                .anyMatch(ne -> {
                    String neName = ne.getName() != null
                        ? ne.getName().toLowerCase()
                        : "";
                    return neName.equals(selfNameLower);
                });

            return !hasDuplicate
                ? ValidationResult.pass()
                : ValidationResult.fail(
                      "Named element " +
                          self.getName() +
                          " is not unique in its container"
                  );
        };
    }

    /**
     * Constraint: Element name must not be empty.
     *
     * EVL:
     * <pre>
     * constraint ElementNameNotEmpty {
     *     guard: self.satisfies("NamedElementHasContainer")
     *     check: self.name.isDefined() and self.name.length() > 0
     *     message: "Named element name must contain at least one character. Zero length name found in "
     *         + self.eContainer().name
     * }
     * </pre>
     */
    @Constraint(
        name = CONSTRAINT_ELEMENT_NAME_NOT_EMPTY,
        message = "Named element name must contain at least one character"
    )
    public ValidationRule elementNameNotEmpty() {
        return (element, ctx) -> {
            NamedElement self = (NamedElement) element;

            // Guard: satisfies NamedElementHasContainer
            if (!ctx.satisfies(CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER)) {
                return ValidationResult.pass();
            }

            boolean isValid =
                self.getName() != null && self.getName().length() > 0;

            if (!isValid) {
                String containerName = "";
                if (self.eContainer() instanceof NamedElement) {
                    containerName =
                        ((NamedElement) self.eContainer()).getName();
                }
                return ValidationResult.fail(
                    "Named element name must contain at least one character. Zero length name found in " +
                        containerName
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * Constraint: Named element name can only contain valid characters.
     *
     * EVL:
     * <pre>
     * constraint NamedElementNameContainsValidCharacters {
     *     guard: self.satisfies("ElementNameNotEmpty")
     *     check: self.name.matches("[a-zA-Z0-9_]+")
     *     message: "Named element's name can only contain English letters (A-Z, a-z), digits (0-9) and underscore characters (_): "
     *         + self.name
     * }
     * </pre>
     */
    @Constraint(
        name = CONSTRAINT_NAMED_ELEMENT_NAME_CONTAINS_VALID_CHARACTERS,
        message = "Named element's name can only contain English letters (A-Z, a-z), digits (0-9) and underscore characters (_): {element.name}"
    )
    public ValidationRule namedElementNameContainsValidCharacters() {
        return (element, ctx) -> {
            NamedElement self = (NamedElement) element;

            // Guard: satisfies ElementNameNotEmpty
            if (!ctx.satisfies(CONSTRAINT_ELEMENT_NAME_NOT_EMPTY)) {
                return ValidationResult.pass();
            }

            boolean isValid = self.getName().matches("[a-zA-Z0-9_]+");

            return isValid
                ? ValidationResult.pass()
                : ValidationResult.fail(
                      "Named element's name can only contain English letters (A-Z, a-z), digits (0-9) and underscore characters (_): " +
                          self.getName()
                  );
        };
    }

    /**
     * Constraint: Named element name cannot contain subsequent underscores.
     *
     * EVL:
     * <pre>
     * constraint NamedElementNameCannotContainSubsequentUnderscores {
     *     guard: self.satisfies("ElementNameNotEmpty")
     *     check: not "__".isSubstringOf(self.name)
     *     message: "Named element's name cannot contain two subsequent underscore characters: " + self.name
     * }
     * </pre>
     */
    @Constraint(
        name = CONSTRAINT_NAMED_ELEMENT_NAME_CANNOT_CONTAIN_SUBSEQUENT_UNDERSCORES,
        message = "Named element's name cannot contain two subsequent underscore characters: {element.name}"
    )
    public ValidationRule namedElementNameCannotContainSubsequentUnderscores() {
        return (element, ctx) -> {
            NamedElement self = (NamedElement) element;

            // Guard: satisfies ElementNameNotEmpty
            if (!ctx.satisfies(CONSTRAINT_ELEMENT_NAME_NOT_EMPTY)) {
                return ValidationResult.pass();
            }

            boolean hasDoubleUnderscore = self.getName().contains("__");

            return !hasDoubleUnderscore
                ? ValidationResult.pass()
                : ValidationResult.fail(
                      "Named element's name cannot contain two subsequent underscore characters: " +
                          self.getName()
                  );
        };
    }

    /**
     * Constraint: Named element name must start with a letter.
     *
     * EVL:
     * <pre>
     * constraint NamedElementNameFirstCharacterMustBeALetter {
     *     guard: self.satisfies("ElementNameNotEmpty")
     *     check: self.name.characterAt(0).matches("[a-zA-Z]")
     *     message: "Named element's name must start with an English letter: " + self.name
     * }
     * </pre>
     */
    @Constraint(
        name = CONSTRAINT_NAMED_ELEMENT_NAME_FIRST_CHARACTER_MUST_BE_A_LETTER,
        message = "Named element's name must start with an English letter: {element.name}"
    )
    public ValidationRule namedElementNameFirstCharacterMustBeALetter() {
        return (element, ctx) -> {
            NamedElement self = (NamedElement) element;

            // Guard: satisfies ElementNameNotEmpty
            if (!ctx.satisfies(CONSTRAINT_ELEMENT_NAME_NOT_EMPTY)) {
                return ValidationResult.pass();
            }

            char firstChar = self.getName().charAt(0);
            boolean isValid = Character.isLetter(firstChar);

            return isValid
                ? ValidationResult.pass()
                : ValidationResult.fail(
                      "Named element's name must start with an English letter: " +
                          self.getName()
                  );
        };
    }

    /**
     * Constraint: Named element name cannot end with underscore.
     *
     * EVL:
     * <pre>
     * constraint NamedElementNameLastCharacterCannotBeUnderscore {
     *     guard: self.satisfies("ElementNameNotEmpty")
     *     check: not self.name.endsWith("_")
     *     message: "Named element's name must end with an English letter or a digit: " + self.name
     * }
     * </pre>
     */
    @Constraint(
        name = CONSTRAINT_NAMED_ELEMENT_NAME_LAST_CHARACTER_CANNOT_BE_UNDERSCORE,
        message = "Named element's name must end with an English letter or a digit: {element.name}"
    )
    public ValidationRule namedElementNameLastCharacterCannotBeUnderscore() {
        return (element, ctx) -> {
            NamedElement self = (NamedElement) element;

            // Guard: satisfies ElementNameNotEmpty
            if (!ctx.satisfies(CONSTRAINT_ELEMENT_NAME_NOT_EMPTY)) {
                return ValidationResult.pass();
            }

            boolean endsWithUnderscore = self.getName().endsWith("_");

            return !endsWithUnderscore
                ? ValidationResult.pass()
                : ValidationResult.fail(
                      "Named element's name must end with an English letter or a digit: " +
                          self.getName()
                  );
        };
    }
}
