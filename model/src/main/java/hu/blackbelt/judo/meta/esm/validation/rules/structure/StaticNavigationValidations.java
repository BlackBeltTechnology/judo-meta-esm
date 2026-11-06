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

import hu.blackbelt.judo.meta.esm.structure.StaticNavigation;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;

/**
 * Validation rules for StaticNavigation.
 * Translated from: validations/structure/staticNavigation.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    StaticNavigation.class
)
public class StaticNavigationValidations {

    // Constraint names
    public static final String CONSTRAINT_STATIC_NAVIGATION_GETTER_CANNOT_BE_EMPTY =
        "StaticNavigationGetterCannotBeEmpty";
    // Note: Original EVL has typo "Obejct" - keeping for backwards compatibility
    public static final String CONSTRAINT_STATIC_NAVIGATION_TARGET_IS_MAPPED_TRANSFER_OBJECT_TYPE =
        "StaticNavigationTargetIsMappedTransferObejctType";

    /**
     * Constraint: Static navigation getter expression cannot be empty.
     *
     * EVL:
     * <pre>
     * constraint StaticNavigationGetterCannotBeEmpty {
     *     check: self.getterExpression.isDefined() and self.getterExpression.trim().length() > 0
     *     message: "Getter expression of static navigation: " + self.name + " cannot be empty."
     * }
     * </pre>
     */
    @Constraint(
        name = CONSTRAINT_STATIC_NAVIGATION_GETTER_CANNOT_BE_EMPTY,
        message = "Getter expression of static navigation cannot be empty"
    )
    public ValidationRule staticNavigationGetterCannotBeEmpty() {
        return (element, ctx) -> {
            StaticNavigation self = (StaticNavigation) element;

            boolean hasGetter =
                self.getGetterExpression() != null &&
                self.getGetterExpression().trim().length() > 0;

            if (!hasGetter) {
                return ValidationResult.fail(
                    "Getter expression of static navigation: " +
                        self.getName() +
                        " cannot be empty."
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * Constraint: Static navigation target must be a mapped transfer object type.
     *
     * EVL:
     * <pre>
     * constraint StaticNavigationTargetIsMappedTransferObejctType {
     *     check: self.target.mapping.isDefined()
     *     message: "Target of static navigation: " + self.name + " must be mapped transfer object type."
     * }
     * </pre>
     */
    @Constraint(
        name = CONSTRAINT_STATIC_NAVIGATION_TARGET_IS_MAPPED_TRANSFER_OBJECT_TYPE,
        message = "Target of static navigation must be mapped transfer object type"
    )
    public ValidationRule staticNavigationTargetIsMappedTransferObjectType() {
        return (element, ctx) -> {
            StaticNavigation self = (StaticNavigation) element;

            // Check if target exists and is a TransferObjectType with mapping
            if (self.getTarget() instanceof TransferObjectType) {
                TransferObjectType target = (TransferObjectType) self.getTarget();
                if (target.getMapping() != null) {
                    return ValidationResult.pass();
                }
            }

            return ValidationResult.fail(
                "Target of static navigation: " +
                    self.getName() +
                    " must be mapped transfer object type."
            );
        };
    }
}
