package hu.blackbelt.judo.meta.esm.validation.rules.structure;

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

import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import java.util.Set;

/**
 * Validation rules for Class (base class for EntityType and TransferObjectType).
 * Translated from: validations/structure/class.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    hu.blackbelt.judo.meta.esm.structure.Class.class
)
public class ClassValidations {

    // Constraint names
    public static final String CONSTRAINT_INHERITING_NAMED_ELEMENTS_OF_THE_SAME_NAME_IS_NOT_ALLOWED =
        "InheritingNamedElementsOfTheSameNameIsNotAllowed";
    public static final String CONSTRAINT_INHERITANCE_IS_NOT_RECURSIVE =
        "InheritanceIsNotRecursive";

    /**
     * Constraint: type is inheriting unique named element names (excluding operation names).
     * EVL: InheritingNamedElementsOfTheSameNameIsNotAllowed
     */
    @Constraint(
        name = CONSTRAINT_INHERITING_NAMED_ELEMENTS_OF_THE_SAME_NAME_IS_NOT_ALLOWED,
        message = "{name} is inheriting named elements of the same name"
    )
    public ValidationRule inheritingNamedElementsOfTheSameNameIsNotAllowed() {
        return (element, ctx) -> {
            hu.blackbelt.judo.meta.esm.structure.Class self =
                (hu.blackbelt.judo.meta.esm.structure.Class) element;

            Set<String> inheritedNames =
                EsmUtils.getInheritedNamedElementNamesWithoutOperations(self);

            // Check if any inherited name appears in multiple super types using Stream
            boolean hasDuplicateInheritedNames = inheritedNames
                .stream()
                .anyMatch(name -> {
                    long count = EsmUtils.getAllSuperTypes(self)
                        .stream()
                        .flatMap(s -> s.eContents().stream())
                        .filter(NamedElement.class::isInstance)
                        .map(NamedElement.class::cast)
                        .filter(
                            e ->
                                e.getName() != null &&
                                e.getName().equalsIgnoreCase(name)
                        )
                        .count();
                    return count > 1;
                });

            if (hasDuplicateInheritedNames) {
                return ValidationResult.fail(
                    self.getName() +
                        " is inheriting named elements of the same name."
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * Constraint: recursive inheritance is not supported.
     * EVL: InheritanceIsNotRecursive
     */
    @Constraint(
        name = CONSTRAINT_INHERITANCE_IS_NOT_RECURSIVE,
        message = "{name} is recursive"
    )
    public ValidationRule inheritanceIsNotRecursive() {
        return (element, ctx) -> {
            hu.blackbelt.judo.meta.esm.structure.Class self =
                (hu.blackbelt.judo.meta.esm.structure.Class) element;

            boolean isRecursive = EsmUtils.getAllSuperTypes(self).contains(
                self
            );

            if (isRecursive) {
                return ValidationResult.fail(self.getName() + " is recursive");
            }

            return ValidationResult.pass();
        };
    }
}
