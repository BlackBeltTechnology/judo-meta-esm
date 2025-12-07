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

    // Constraint names
    public static final String CONSTRAINT_TARGET_OF_ENTITY_TYPE_GENERALIZATION_MUST_MATCH_GENERALIZATION_CONTAINER =
        "TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer";
    public static final String CONSTRAINT_GENERALIZED_TRANSFER_OBJECT_TYPE_MUST_HAVE_MAPPING_IF_GENERALIZATION_HAS_MAPPING =
        "GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping";
    public static final String CONSTRAINT_MAPPING_OF_GENERALIZATION_MATCHES_MAPPING_OF_GENERALIZED_TRANSFER_OBJECT =
        "MappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject";
    public static final String CONSTRAINT_GENERALIZATION_MUST_BE_ABSTRACT_IF_ENTITY_TYPE_IS_ABSTRACT =
        "GeneralizationMustBeAbstractIfEntityTypeIsAbstract";

    // Guard method names
    public static final String GUARD_TARGET_OF_ENTITY_TYPE_GENERALIZATION_MUST_MATCH_GENERALIZATION_CONTAINER =
        "guardTargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer";
    public static final String GUARD_GENERALIZED_TRANSFER_OBJECT_TYPE_MUST_HAVE_MAPPING_IF_GENERALIZATION_HAS_MAPPING =
        "guardGeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping";
    public static final String GUARD_MAPPING_OF_GENERALIZATION_MATCHES_MAPPING_OF_GENERALIZED_TRANSFER_OBJECT =
        "guardMappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject";
    public static final String GUARD_GENERALIZATION_MUST_BE_ABSTRACT_IF_ENTITY_TYPE_IS_ABSTRACT =
        "guardGeneralizationMustBeAbstractIfEntityTypeIsAbstract";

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
        name = CONSTRAINT_TARGET_OF_ENTITY_TYPE_GENERALIZATION_MUST_MATCH_GENERALIZATION_CONTAINER,
        message = "Type of generalization target doesn't match type of the container"
    )
    @Guard(
        method = GUARD_TARGET_OF_ENTITY_TYPE_GENERALIZATION_MUST_MATCH_GENERALIZATION_CONTAINER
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
        name = CONSTRAINT_GENERALIZED_TRANSFER_OBJECT_TYPE_MUST_HAVE_MAPPING_IF_GENERALIZATION_HAS_MAPPING,
        message = "Transfer object type must have mapping, because its generalization has one"
    )
    @Guard(
        method = GUARD_GENERALIZED_TRANSFER_OBJECT_TYPE_MUST_HAVE_MAPPING_IF_GENERALIZATION_HAS_MAPPING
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
                CONSTRAINT_GENERALIZED_TRANSFER_OBJECT_TYPE_MUST_HAVE_MAPPING_IF_GENERALIZATION_HAS_MAPPING
            )
        );
    }

    /**
     * Constraint: mapping of generalized transfer object must match the generalization's mapping.
     * EVL: MappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject
     */
    @Constraint(
        name = CONSTRAINT_MAPPING_OF_GENERALIZATION_MATCHES_MAPPING_OF_GENERALIZED_TRANSFER_OBJECT,
        message = "Mapping of generalized transfer object type must match the mapping of generalization"
    )
    @Guard(
        method = GUARD_MAPPING_OF_GENERALIZATION_MATCHES_MAPPING_OF_GENERALIZED_TRANSFER_OBJECT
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
                CONSTRAINT_TARGET_OF_ENTITY_TYPE_GENERALIZATION_MUST_MATCH_GENERALIZATION_CONTAINER
            )
        );
    }

    /**
     * Constraint: generalization of abstract entity type must be abstract.
     * EVL: GeneralizationMustBeAbstractIfEntityTypeIsAbstract
     */
    @Constraint(
        name = CONSTRAINT_GENERALIZATION_MUST_BE_ABSTRACT_IF_ENTITY_TYPE_IS_ABSTRACT,
        message = "Generalization of abstract entity type must be abstract"
    )
    @Guard(
        method = GUARD_GENERALIZATION_MUST_BE_ABSTRACT_IF_ENTITY_TYPE_IS_ABSTRACT
    )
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
