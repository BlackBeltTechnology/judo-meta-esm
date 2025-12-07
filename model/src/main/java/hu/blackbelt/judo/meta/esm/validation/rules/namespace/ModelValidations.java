package hu.blackbelt.judo.meta.esm.validation.rules.namespace;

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

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import java.util.Collection;

/**
 * Validation rules for {@link Model}.
 *
 * <p>Translated from validations/namespace/model.evl</p>
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(Model.class)
public class ModelValidations {

    // Constraint names
    public static final String CONSTRAINT_STANDALONE_MODEL_LOADED_ONLY =
        "StandaloneModelLoadedOnly";

    // Critique names
    public static final String CRITIQUE_AT_LEAST_ONE_ACTOR_IS_DEFINED =
        "AtLeastOneActorIsDefined";

    /**
     * Constraint: Standalone models are supported only.
     *
     * EVL:
     * <pre>
     * constraint StandaloneModelLoadedOnly {
     *     check: ESM!Model.all().size() == 1
     *     message: "Standalone models are supported only"
     * }
     * </pre>
     */
    @Constraint(
        name = CONSTRAINT_STANDALONE_MODEL_LOADED_ONLY,
        message = "Standalone models are supported only"
    )
    public ValidationRule standaloneModelLoadedOnly() {
        return (element, ctx) -> {
            Collection<Model> allModels = ctx.getAllInstances(Model.class);

            return allModels.size() == 1
                ? ValidationResult.pass()
                : ValidationResult.fail("Standalone models are supported only");
        };
    }

    /**
     * Critique: At least one actor should be defined.
     *
     * EVL:
     * <pre>
     * critique AtLeastOneActorIsDefined {
     *     check: ESM!ActorType.all().size() > 0
     *     message: "At least one Actor should be defined."
     * }
     * </pre>
     */
    @Critique(
        name = CRITIQUE_AT_LEAST_ONE_ACTOR_IS_DEFINED,
        message = "At least one Actor should be defined."
    )
    public ValidationRule atLeastOneActorIsDefined() {
        return (element, ctx) -> {
            Collection<ActorType> allActors = ctx.getAllInstances(
                ActorType.class
            );

            return allActors.size() > 0
                ? ValidationResult.pass()
                : ValidationResult.warn(
                      "At least one Actor should be defined."
                  );
        };
    }
}
