package hu.blackbelt.judo.meta.esm.runtime;

/*-
 * #%L
 * Judo :: Esm :: Model
 * %%
 * Copyright (C) 2018 - 2026 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import java.util.List;

/**
 * A creator function for an element type that needs more than a parent, or that has more than one creator, as
 * returned by {@code EsmUtils.getCreators}.
 *
 * @param function     the public static {@code EsmUtils} function
 * @param parameters   its parameters, in order, as {@code Type name}
 * @param designerCall the call the Designer makes for this creation (AQL tool expression or {@code Services} /
 *                     context-menu Java call), or the Designer tool the function reproduces when the Designer
 *                     creates the element inline
 */
public record Creator(String function, List<String> parameters, String designerCall) {

    public Creator {
        parameters = List.copyOf(parameters);
    }
}
