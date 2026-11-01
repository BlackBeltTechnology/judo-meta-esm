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
 * A Designer field that is not an {@code EStructuralFeature} of the edited element but is computed from,
 * and written to, one or more real features (for example {@code cardinality} over {@code lower}/{@code upper}).
 *
 * @param name             the virtual feature name used with {@code getCandidates(self, name)} and
 *                         {@code setValue(self, name, value)}
 * @param valueType        the Java type of its values ({@code String} or {@code Boolean})
 * @param backingFeatures  the real features a write may change, in the order they are written
 */
public record VirtualFeature(String name, Class<?> valueType, List<String> backingFeatures) {

    public VirtualFeature {
        backingFeatures = List.copyOf(backingFeatures);
    }
}
