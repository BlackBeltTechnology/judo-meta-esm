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

/**
 * The role a transfer-object feature takes when it is placed into a page container or tabular.
 */
public enum PlacementRole {
    /** A widget in a container: DataField, ReferenceField / TabularReferenceField or OperationForm. */
    FIELD,
    /** A DataColumn of a tabular. */
    COLUMN,
    /** A RelationColumn of a tabular. */
    RELATION_COLUMN,
    /** A DataFilter of a tabular. */
    FILTER,
    /** A non-bulk table operation of a tabular. */
    TABLE_ACTION,
    /** A bulk table operation of a tabular. */
    BULK_ACTION,
    /** A row operation of a tabular. */
    ROW_ACTION,
    /** An OperationForm inside an ActionGroup. */
    ACTION
}
