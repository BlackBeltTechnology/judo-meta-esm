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
import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.rules.namespace.NamedElementValidations;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for DataFeature.
 * Translated from: validations/structure/dataFeature.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    DataFeature.class
)
public class DataFeatureValidations {

    // Constraint names
    public static final String CONSTRAINT_INHERITED_NAMES_AND_OWN_ATTRIBUTE_NAMES_ARE_UNIQUE =
        "InheritedNamesAndOwnAttributeNamesAreUnique";

    // Guard method names
    public static final String GUARD_HAS_CONTAINER_WITH_GENERALIZATIONS =
        "guardHasContainerWithGeneralizations";

    /**
     * Guard: element has a container with generalizations.
     *
     * EVL: {@code guard: self.satisfies("NamedElementHasContainer") and not self.eContainer.generalizations.isEmpty()}
     */
    public boolean guardHasContainerWithGeneralizations(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        DataFeature self = (DataFeature) element;

        // Check NamedElementHasContainer
        if (!ctx.satisfies(
            element,
            NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
        )) {
            return false;
        }

        // Check container has generalizations
        if (self.eContainer() instanceof hu.blackbelt.judo.meta.esm.structure.Class) {
            hu.blackbelt.judo.meta.esm.structure.Class container =
                (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer();
            return !container.getGeneralizations().isEmpty();
        }

        return false;
    }

    /**
     * Constraint: Data feature name must not clash with inherited content names.
     *
     * EVL:
     * <pre>
     * constraint InheritedNamesAndOwnAttributeNamesAreUnique {
     *     guard: self.satisfies("NamedElementHasContainer") and not self.eContainer.generalizations.isEmpty()
     *     check: not esmUtils.getInheritedNamedElementNamesWithOperations(self.eContainer)
     *                 .exists(n | n.toLowerCase() == self.name.toLowerCase())
     *     message: "Data feature: " + self.eContainer.name + "." + self.name + " has the same name as inherited content(s)"
     * }
     * </pre>
     */
    @Constraint(
        name = CONSTRAINT_INHERITED_NAMES_AND_OWN_ATTRIBUTE_NAMES_ARE_UNIQUE,
        message = "Data feature has the same name as inherited content(s)"
    )
    @Guard(method = GUARD_HAS_CONTAINER_WITH_GENERALIZATIONS)
    public ValidationRule inheritedNamesAndOwnAttributeNamesAreUnique() {
        return (element, ctx) -> {
            DataFeature self = (DataFeature) element;
            hu.blackbelt.judo.meta.esm.structure.Class container =
                (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer();

            boolean hasNameConflict =
                EsmUtils.getInheritedNamedElementNamesWithOperations(container)
                    .stream()
                    .anyMatch(n -> n.equalsIgnoreCase(self.getName()));

            if (hasNameConflict) {
                return ValidationResult.fail(
                    "Data feature: " +
                        container.getName() +
                        "." +
                        self.getName() +
                        " has the same name as inherited content(s)"
                );
            }

            return ValidationResult.pass();
        };
    }
}
