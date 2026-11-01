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

import org.eclipse.emf.ecore.EClass;

/**
 * A field that is set from one side and creates or replaces helper objects (mapping, generalization,
 * parameter, claims), as reported by {@code EsmUtils.getConnectorFeatures}. {@code EsmUtils.setValue} and
 * {@code addValue} route these fields through the named wiring function.
 *
 * @param feature        the structural or virtual feature name
 * @param targetType     the type of the connected element
 * @param wiringFunction the {@code EsmUtils} function(s) that perform the connection
 */
public record ConnectorFeature(String feature, EClass targetType, String wiringFunction) {
}
