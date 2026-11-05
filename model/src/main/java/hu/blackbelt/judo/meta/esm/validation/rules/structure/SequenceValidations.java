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
import hu.blackbelt.judo.meta.esm.structure.EntitySequence;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.rules.namespace.NamedElementValidations;
import java.util.Set;
import java.util.stream.Collectors;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for Sequence (base class) and EntitySequence.
 *
 * Translated from EVL files:
 * - validations/structure/sequence.evl
 * - validations/structure/entitySequence.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    hu.blackbelt.judo.meta.esm.structure.Sequence.class
)
public class SequenceValidations {

    // Constraint names
    public static final String CONSTRAINT_VALID_INITIAL_VALUE =
        "ValidInitialValue";
    public static final String CONSTRAINT_VALID_INCREMENT = "ValidIncrement";
    public static final String CONSTRAINT_VALID_MAXIMUM_VALUE =
        "ValidMaximumValue";

    // Guard method names
    public static final String GUARD_HAS_NON_ZERO_MAXIMUM_VALUE =
        "hasNonZeroMaximumValue";

    // ========================================================================
    // Sequence (Base Class) Validations
    // ========================================================================

    /**
     * Initial value of a sequence must be greater than or equal to zero.
     *
     * EVL source: validations/structure/sequence.evl - ValidInitialValue
     */
    @Constraint(
        name = CONSTRAINT_VALID_INITIAL_VALUE,
        message = "Initial value of sequence: {element.name} must be greater than or equal to zero"
    )
    public ValidationRule validInitialValue() {
        return (element, ctx) -> {
            hu.blackbelt.judo.meta.esm.structure.Sequence self =
                (hu.blackbelt.judo.meta.esm.structure.Sequence) element;

            if (self.getInitialValue() >= 0) {
                return ValidationResult.pass();
            }

            return ValidationResult.fail(
                "Initial value of sequence: " +
                    self.getName() +
                    " must be greater than or equal to zero"
            );
        };
    }

    /**
     * Increment of a sequence must be greater than zero.
     *
     * EVL source: validations/structure/sequence.evl - ValidIncrement
     */
    @Constraint(
        name = CONSTRAINT_VALID_INCREMENT,
        message = "Increment of sequence: {element.name} must be greater than zero"
    )
    public ValidationRule validIncrement() {
        return (element, ctx) -> {
            hu.blackbelt.judo.meta.esm.structure.Sequence self =
                (hu.blackbelt.judo.meta.esm.structure.Sequence) element;

            if (self.getIncrement() > 0) {
                return ValidationResult.pass();
            }

            return ValidationResult.fail(
                "Increment of sequence: " +
                    self.getName() +
                    " must be greater than zero"
            );
        };
    }

    /**
     * Maximum value of a sequence must be greater than or equal to the sum of initial value and increment
     * (only checked if maximum value is not zero).
     *
     * EVL source: validations/structure/sequence.evl - ValidMaximumValue
     */
    @Constraint(
        name = CONSTRAINT_VALID_MAXIMUM_VALUE,
        message = "Maximum value of sequence: {element.name} must be greater than or equal to the sum of initial value and increment"
    )
    @Guard(method = GUARD_HAS_NON_ZERO_MAXIMUM_VALUE)
    public ValidationRule validMaximumValue() {
        return (element, ctx) -> {
            hu.blackbelt.judo.meta.esm.structure.Sequence self =
                (hu.blackbelt.judo.meta.esm.structure.Sequence) element;

            long sumOfInitialAndIncrement =
                self.getInitialValue() + self.getIncrement();

            if (self.getMaximumValue() >= sumOfInitialAndIncrement) {
                return ValidationResult.pass();
            }

            return ValidationResult.fail(
                "Maximum value of sequence: " +
                    self.getName() +
                    " must be greater than or equal to the sum of initial value and increment"
            );
        };
    }

    public boolean hasNonZeroMaximumValue(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        hu.blackbelt.judo.meta.esm.structure.Sequence self =
            (hu.blackbelt.judo.meta.esm.structure.Sequence) element;
        return self.getMaximumValue() != 0;
    }
}

/**
 * Validation rules specific to EntitySequence.
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    EntitySequence.class
)
class EntitySequenceValidations {

    // Constraint names
    public static final String CONSTRAINT_INHERITED_AND_OWN_SEQUENCE_NAME_IS_UNIQUE_IN_ENTITY_TYPE =
        "InheritedAndOwnSequenceNameIsUniqueInEntityType";

    // Guard method names
    public static final String GUARD_HAS_CONTAINER_WITH_GENERALIZATIONS =
        "hasContainerWithGeneralizations";

    /**
     * Entity sequence name must not clash with inherited content (sequences, operations).
     *
     * EVL source: validations/structure/entitySequence.evl - InheritedAndOwnSequenceNameIsUniqueInEntityType
     */
    @Constraint(
        name = CONSTRAINT_INHERITED_AND_OWN_SEQUENCE_NAME_IS_UNIQUE_IN_ENTITY_TYPE,
        message = "Entity sequence: {container.name}.{element.name} has the same name as inherited content(s)"
    )
    @Guard(method = GUARD_HAS_CONTAINER_WITH_GENERALIZATIONS)
    public ValidationRule inheritedAndOwnSequenceNameIsUniqueInEntityType() {
        return (element, ctx) -> {
            EntitySequence self = (EntitySequence) element;
            EntityType container = (EntityType) self.eContainer();

            EsmUtils esmUtils = ctx.getEsmUtils();

            // Get inherited named element names (including operations)
            Set<String> inheritedNames = esmUtils
                .getInheritedNamedElementNamesWithOperations(container)
                .stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

            String sequenceName = self.getName().toLowerCase();

            if (!inheritedNames.contains(sequenceName)) {
                return ValidationResult.pass();
            }

            return ValidationResult.fail(
                "Entity sequence: " +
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
        EntitySequence self = (EntitySequence) element;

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
