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

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.InvariantConstraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.rules.namespace.NamedElementValidations;
import java.util.Set;
import java.util.stream.Collectors;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for InvariantConstraint.
 *
 * Translated from EVL file: validations/structure/constraint.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    InvariantConstraint.class
)
public class ConstraintValidations {

    // Constraint names
    public static final String CONSTRAINT_INHERITED_AND_OWN_CONSTRAINT_NAME_IS_UNIQUE_IN_ENTITY_TYPE =
        "InheritedAndOwnConstraintNameIsUniqueInEntityType";

    // Guard method names
    public static final String GUARD_HAS_CONTAINER_WITH_GENERALIZATIONS =
        "hasContainerWithGeneralizations";

    /**
     * Constraint name must not clash with inherited content (constraints, sequences, operations).
     *
     * EVL source: validations/structure/constraint.evl - InheritedAndOwnConstraintNameIsUniqueInEntityType
     */
    @Constraint(
        name = CONSTRAINT_INHERITED_AND_OWN_CONSTRAINT_NAME_IS_UNIQUE_IN_ENTITY_TYPE,
        message = "Constraint: {container.name}.{element.name} has the same name as inherited content(s)"
    )
    @Guard(method = GUARD_HAS_CONTAINER_WITH_GENERALIZATIONS)
    public ValidationRule inheritedAndOwnConstraintNameIsUniqueInEntityType() {
        return (element, ctx) -> {
            InvariantConstraint self = (InvariantConstraint) element;
            EntityType container = (EntityType) self.eContainer();

            EsmUtils esmUtils = ctx.getEsmUtils();

            // Get inherited named element names (including operations)
            Set<String> inheritedNames = esmUtils
                .getInheritedNamedElementNamesWithOperations(container)
                .stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

            String constraintName = self.getName().toLowerCase();

            if (!inheritedNames.contains(constraintName)) {
                return ValidationResult.pass();
            }

            return ValidationResult.fail(
                "Constraint: " +
                    container.getName() +
                    "." +
                    self.getName() +
                    " has the same name as inherited content(s)"
            );
        };
    }

    public boolean hasContainerWithGeneralizations(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        InvariantConstraint self = (InvariantConstraint) element;

        // Check NamedElementHasContainer via satisfies
        if (
            !ctx.satisfies(
                element,
                NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
            )
        ) {
            return false;
        }

        if (self.eContainer() instanceof EntityType) {
            EntityType container = (EntityType) self.eContainer();
            return !container.getGeneralizations().isEmpty();
        }

        return false;
    }
}
