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
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for ReferenceTypedElement.
 * Translated from: validations/structure/referenceTypedElement.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    ReferenceTypedElement.class
)
public class ReferenceTypedElementValidations {

    // Critique names
    public static final String CRITIQUE_NO_TRANSIENT_RELATION_IN_CREATABLE_AND_UPDATEABLE_TYPE =
        "NoTransientRelationInCreatableAndUpdateableType";
    public static final String CRITIQUE_NO_TRANSIENT_ATTRIBUTE_IN_CREATABLE_AND_UPDATEABLE_TYPE =
        "NoTransientAttributeInCreatableAndUpdateableType";

    // Guard method names
    public static final String GUARD_IS_CREATABLE_OR_UPDATEABLE =
        "guardIsCreatableOrUpdateable";

    /**
     * Guard: element allows create or update operations.
     *
     * EVL: {@code guard: self.isCreateAllowed() or self.isUpdateAllowed()}
     */
    public boolean guardIsCreatableOrUpdateable(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        ReferenceTypedElement self = (ReferenceTypedElement) element;
        return self.isCreateAllowed() || self.isUpdateAllowed();
    }

    /**
     * Critique: No transient relation should be in creatable or updateable type.
     *
     * EVL:
     * <pre>
     * critique NoTransientRelationInCreatableAndUpdateableType {
     *     guard: self.isCreateAllowed() or self.isUpdateAllowed()
     *     check: not esmUtils.getAllRelationFeatures(self.target).exists(r | r.memberType == ESM!MemberType#TRANSIENT)
     *     message: "No transient relation should be in creatable or updateable type: " + self.target.name
     * }
     * </pre>
     */
    @Critique(
        name = CRITIQUE_NO_TRANSIENT_RELATION_IN_CREATABLE_AND_UPDATEABLE_TYPE,
        message = "No transient relation should be in creatable or updateable type"
    )
    @Guard(method = GUARD_IS_CREATABLE_OR_UPDATEABLE)
    public ValidationRule noTransientRelationInCreatableAndUpdateableType() {
        return (element, ctx) -> {
            ReferenceTypedElement self = (ReferenceTypedElement) element;

            // Check if target is a TransferObjectType
            if (!(self.getTarget() instanceof TransferObjectType)) {
                return ValidationResult.pass();
            }

            TransferObjectType target = (TransferObjectType) self.getTarget();

            boolean hasTransientRelation = EsmUtils.getAllRelationFeatures(target)
                .stream()
                .anyMatch(r -> r.getMemberType() == MemberType.TRANSIENT);

            if (hasTransientRelation) {
                return ValidationResult.warn(
                    "No transient relation should be in creatable or updateable type: " +
                        target.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * Critique: No transient attribute should be in creatable or updateable type.
     *
     * EVL:
     * <pre>
     * critique NoTransientAttributeInCreatableAndUpdateableType {
     *     guard: self.isCreateAllowed() or self.isUpdateAllowed()
     *     check: not esmUtils.getAllDataMembers(self.target).exists(a | a.memberType == ESM!MemberType#TRANSIENT)
     *     message: "No transient attribute should be in creatable or updateable type: " + self.target.name
     * }
     * </pre>
     */
    @Critique(
        name = CRITIQUE_NO_TRANSIENT_ATTRIBUTE_IN_CREATABLE_AND_UPDATEABLE_TYPE,
        message = "No transient attribute should be in creatable or updateable type"
    )
    @Guard(method = GUARD_IS_CREATABLE_OR_UPDATEABLE)
    public ValidationRule noTransientAttributeInCreatableAndUpdateableType() {
        return (element, ctx) -> {
            ReferenceTypedElement self = (ReferenceTypedElement) element;

            // Check if target is a TransferObjectType
            if (!(self.getTarget() instanceof TransferObjectType)) {
                return ValidationResult.pass();
            }

            TransferObjectType target = (TransferObjectType) self.getTarget();

            boolean hasTransientAttribute = EsmUtils.getAllDataMembers(target)
                .stream()
                .anyMatch(a -> a.getMemberType() == MemberType.TRANSIENT);

            if (hasTransientAttribute) {
                return ValidationResult.warn(
                    "No transient attribute should be in creatable or updateable type: " +
                        target.getName()
                );
            }

            return ValidationResult.pass();
        };
    }
}
