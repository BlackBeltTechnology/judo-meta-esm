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

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;

/**
 * An owner an element can be moved into with {@code EsmUtils.relocate(element, owner, containment, index)}, as
 * returned by {@code EsmUtils.getRelocationTargets}.
 *
 * @param owner       the new parent
 * @param containment the containment reference of the new parent that receives the element
 */
public record RelocationTarget(EObject owner, EReference containment) {
}
