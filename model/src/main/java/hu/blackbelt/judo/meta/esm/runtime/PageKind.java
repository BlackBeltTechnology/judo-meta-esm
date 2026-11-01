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

/** The pages of a transfer object, for {@code EsmUtils.addFeaturesToRepresentations(TransferObjectType, Set)}. */
public enum PageKind {
    /** The TransferObjectView. */
    VIEW,
    /** The TransferObjectForm. */
    FORM,
    /** The TransferObjectTable. */
    TABLE
}
