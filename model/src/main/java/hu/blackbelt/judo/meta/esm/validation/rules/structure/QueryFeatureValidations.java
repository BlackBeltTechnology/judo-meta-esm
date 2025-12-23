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
import hu.blackbelt.judo.meta.esm.structure.QueryFeature;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for QueryFeature.
 * Translated from: validations/structure/queryFeature.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    QueryFeature.class
)
public class QueryFeatureValidations {

    // Constraint names
    public static final String CONSTRAINT_QUERY_MUST_HAVE_INPUT_PARAMETER =
        "QueryMustHaveInputParameter";

    // Guard method names
    public static final String GUARD_IS_QUERY = "guardIsQuery";

    /**
     * Guard: element is a query (isQuery == true).
     *
     * EVL: {@code guard: self.isQuery}
     */
    public boolean guardIsQuery(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        QueryFeature self = (QueryFeature) element;
        return self.isIsQuery();
    }

    /**
     * Constraint: Query features must have an input parameter defined.
     *
     * EVL:
     * <pre>
     * constraint QueryMustHaveInputParameter {
     *     guard: self.isQuery
     *     check: self.input.isDefined()
     *     message: "Query " + self.eContainer.name + "." + self.name + " must have input parameter."
     * }
     * </pre>
     */
    @Constraint(
        name = CONSTRAINT_QUERY_MUST_HAVE_INPUT_PARAMETER,
        message = "Query must have input parameter"
    )
    @Guard(method = GUARD_IS_QUERY)
    public ValidationRule queryMustHaveInputParameter() {
        return (element, ctx) -> {
            QueryFeature self = (QueryFeature) element;

            if (self.getInput() == null) {
                String containerName = self.eContainer() instanceof NamedElement
                    ? ((NamedElement) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Query " +
                        containerName +
                        "." +
                        self.getName() +
                        " must have input parameter."
                );
            }

            return ValidationResult.pass();
        };
    }
}
