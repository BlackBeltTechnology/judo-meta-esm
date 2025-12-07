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
import hu.blackbelt.judo.meta.esm.structure.Generalization;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for Generalization.
 * Translated from: validations/structure/generalization.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    Generalization.class
)
public class GeneralizationValidations {

    /**
     * Guard for TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer.
     * Only validate if container is defined and is an EntityType.
     */
    public boolean guardTargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Generalization self = (Generalization) element;
        return (
            self.eContainer() != null && self.eContainer() instanceof EntityType
        );
    }

    /**
     * Constraint: generalization target must match the type of the container.
     * EVL: TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer
     */
    @Constraint(
        name = "TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer",
        message = "Type of generalization target doesn't match type of the container"
    )
    @Guard(
        method = "guardTargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer"
    )
    public ValidationRule targetOfEntityTypeGeneralizationMustMatchGeneralizationContainer() {
        return (element, ctx) -> {
            Generalization self = (Generalization) element;

            boolean targetIsEntityType = self.getTarget() instanceof EntityType;

            if (!targetIsEntityType) {
                String targetName = self.getTarget() != null
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.getTarget()).getName()
                    : "null";
                String containerName = self.eContainer() != null
                    ? ((EntityType) self.eContainer()).getName()
                    : "null";
                return ValidationResult.fail(
                    "Type of generalization target: " +
                        targetName +
                        " doesn't match type of the container: " +
                        containerName
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * Guard for GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping.
     */
    public boolean guardGeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Generalization self = (Generalization) element;
        return (
            self.eContainer() != null &&
            self.getTarget() instanceof TransferObjectType &&
            ((TransferObjectType) self.getTarget()).getMapping() != null
        );
    }

    /**
     * Constraint: transfer object type must have mapping if its generalization has one.
     * EVL: GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping
     */
    @Constraint(
        name = "GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping",
        message = "Transfer object type must have mapping, because its generalization has one"
    )
    @Guard(
        method = "guardGeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping"
    )
    public ValidationRule generalizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping() {
        return (element, ctx) -> {
            Generalization self = (Generalization) element;
            TransferObjectType container =
                (TransferObjectType) self.eContainer();

            if (container.getMapping() == null) {
                TransferObjectType target =
                    (TransferObjectType) self.getTarget();
                return ValidationResult.fail(
                    "Transfer object type: " +
                        container.getName() +
                        " must have mapping, because its generalization: " +
                        target.getName() +
                        " has one"
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * Guard for MappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject.
     */
    public boolean guardMappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Generalization self = (Generalization) element;
        return (
            self.eContainer() != null &&
            self.getTarget() instanceof TransferObjectType &&
            ((TransferObjectType) self.getTarget()).getMapping() != null &&
            ctx.satisfies(
                element,
                "GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping"
            )
        );
    }

    /**
     * Constraint: mapping of generalized transfer object must match the generalization's mapping.
     * EVL: MappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject
     */
    @Constraint(
        name = "MappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject",
        message = "Mapping of generalized transfer object type must match the mapping of generalization"
    )
    @Guard(
        method = "guardMappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject"
    )
    public ValidationRule mappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject() {
        return (element, ctx) -> {
            Generalization self = (Generalization) element;
            TransferObjectType container =
                (TransferObjectType) self.eContainer();
            TransferObjectType target = (TransferObjectType) self.getTarget();

            hu.blackbelt.judo.meta.esm.structure.Class targetMapping = target
                .getMapping()
                .getTarget();
            hu.blackbelt.judo.meta.esm.structure.Class containerMapping =
                container.getMapping().getTarget();

            // Check if mappings match or if container mapping inherits from target mapping
            boolean mappingsMatch =
                targetMapping == containerMapping ||
                EsmUtils.getAllSuperTypes(containerMapping).contains(
                    targetMapping
                );

            if (!mappingsMatch) {
                return ValidationResult.fail(
                    "Mapping of generalized transfer object type: " +
                        container.getName() +
                        " must match the mapping of generalization: " +
                        target.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * Guard for GeneralizationMustBeAbstractIfEntityTypeIsAbstract.
     */
    public boolean guardGeneralizationMustBeAbstractIfEntityTypeIsAbstract(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Generalization self = (Generalization) element;
        return (
            self.eContainer() != null &&
            self.eContainer() instanceof EntityType &&
            ((EntityType) self.eContainer()).isAbstract() &&
            ctx.satisfies(
                element,
                "TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer"
            )
        );
    }

    /**
     * Constraint: generalization of abstract entity type must be abstract.
     * EVL: GeneralizationMustBeAbstractIfEntityTypeIsAbstract
     */
    @Constraint(
        name = "GeneralizationMustBeAbstractIfEntityTypeIsAbstract",
        message = "Generalization of abstract entity type must be abstract"
    )
    @Guard(method = "guardGeneralizationMustBeAbstractIfEntityTypeIsAbstract")
    public ValidationRule generalizationMustBeAbstractIfEntityTypeIsAbstract() {
        return (element, ctx) -> {
            Generalization self = (Generalization) element;
            EntityType container = (EntityType) self.eContainer();
            EntityType target = (EntityType) self.getTarget();

            if (!target.isAbstract()) {
                return ValidationResult.fail(
                    "Generalization of abstract entity type: " +
                        container.getName() +
                        " must be abstract"
                );
            }

            return ValidationResult.pass();
        };
    }
}
