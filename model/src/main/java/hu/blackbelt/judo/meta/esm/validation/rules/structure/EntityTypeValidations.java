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
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Validation rules for EntityType.
 * Translated from: validations/structure/entityType.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(EntityType.class)
public class EntityTypeValidations {

    /**
     * Guard for EntityTypeNamesAreUnique critique.
     * Only validate if NamedElementIsUniqueInItsContainer is satisfied.
     */
    public boolean guardEntityTypeNamesAreUnique(EObject element, hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx) {
        return ctx.satisfies(element, "NamedElementIsUniqueInItsContainer");
    }

    /**
     * Critique: entity type names should be unique (case-insensitive).
     * EVL: EntityTypeNamesAreUnique
     */
    @Critique(
        name = "EntityTypeNamesAreUnique",
        message = "There are two or more entity types of the same name: {name}"
    )
    @Guard(method = "guardEntityTypeNamesAreUnique")
    public ValidationRule entityTypeNamesAreUnique() {
        return (element, ctx) -> {
            EntityType self = (EntityType) element;
            Collection<EntityType> allEntityTypes = ctx.getAllInstances(EntityType.class);

            // Check if there are other entity types with the same name (case-insensitive)
            boolean hasDuplicate = allEntityTypes.stream()
                .filter(t -> t != self)
                .anyMatch(t -> t.getName() != null &&
                              self.getName() != null &&
                              t.getName().equalsIgnoreCase(self.getName()));

            return hasDuplicate
                ? ValidationResult.warn("There are two or more entity types of the same name: " + self.getName())
                : ValidationResult.pass();
        };
    }

    /**
     * Constraint: entity type must have mapping with a target pointing to the entity type.
     * EVL: EntityTypeHasMapping
     */
    @Constraint(
        name = "EntityTypeHasMapping",
        message = "Entity type: {name} must have mapping with a target pointing to the entity type"
    )
    public ValidationRule entityTypeHasMapping() {
        return (element, ctx) -> {
            EntityType self = (EntityType) element;

            boolean hasValidMapping = self.getMapping() != null &&
                                     self.getMapping().getTarget() == self;

            return hasValidMapping
                ? ValidationResult.pass()
                : ValidationResult.fail("Entity type: " + self.getName() +
                                       " must have mapping with a target pointing to the entity type");
        };
    }

    /**
     * Constraint: entity type must be abstract if it has abstract operations.
     * EVL: EntityTypeMustBeAbstractIfAnOperationIsAbstract
     */
    @Constraint(
        name = "EntityTypeMustBeAbstractIfAnOperationIsAbstract",
        message = "Entity type: {name} must be abstract if it has abstract operations: {operations}"
    )
    public ValidationRule entityTypeMustBeAbstractIfAnOperationIsAbstract() {
        return (element, ctx) -> {
            EntityType self = (EntityType) element;

            // Get all abstract operations without implementation
            List<String> abstractOps = EsmUtils.getAllAbstractOperationsWithoutImplementation(self);

            // If there are abstract operations, the entity type must be abstract
            if (!abstractOps.isEmpty() && !self.isAbstract()) {
                String opList = String.join(",", abstractOps);
                return ValidationResult.fail("Entity type: " + self.getName() +
                                            " must be abstract if it has abstract operations: " + opList);
            }

            return ValidationResult.pass();
        };
    }
}
