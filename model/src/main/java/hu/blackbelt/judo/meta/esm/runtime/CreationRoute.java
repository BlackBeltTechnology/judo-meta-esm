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

import java.util.Optional;
import org.eclipse.emf.ecore.EClass;

/**
 * How an element type that cannot be created directly with {@code EsmUtils.create} is produced.
 *
 * @param kind        the route kind
 * @param ownerType   the class owning the connector feature or receiving the placement/fill, if any
 * @param feature     the connector feature name ({@link Kind#CONNECTOR}) or containment, if any
 * @param role        the placement role ({@link Kind#PLACEMENT}), if any
 * @param description a human-readable instruction, e.g. "set TransferObjectType.mapping"
 */
public record CreationRoute(
    Kind kind,
    Optional<EClass> ownerType,
    Optional<String> feature,
    Optional<PlacementRole> role,
    String description
) {

    /** Route kinds. */
    public enum Kind {
        /** Produced by setting a connector feature on its owner (mapping, superTypes, input, ...). */
        CONNECTOR,
        /** Produced by placing a transfer-object feature into a container ({@code placeFeature}). */
        PLACEMENT,
        /** Produced by filling or adding the pages of a transfer object type. */
        PAGE_FILL,
        /** Derived from inheritance; never created by clients. */
        INHERITANCE,
        /** Produced together with its owner by a dedicated creator (for example menu items). */
        DEDICATED,
        /** Not authored through the Designer or this API (no creation tool, no creator); edit the model directly. */
        NOT_AUTHORED
    }

    public static CreationRoute connector(EClass owner, String feature, String description) {
        return new CreationRoute(Kind.CONNECTOR, Optional.of(owner), Optional.of(feature), Optional.empty(), description);
    }

    public static CreationRoute placement(PlacementRole role, String description) {
        return new CreationRoute(Kind.PLACEMENT, Optional.empty(), Optional.empty(), Optional.of(role), description);
    }

    public static CreationRoute pageFill(EClass owner, String description) {
        return new CreationRoute(Kind.PAGE_FILL, Optional.of(owner), Optional.empty(), Optional.empty(), description);
    }

    public static CreationRoute inheritance(String description) {
        return new CreationRoute(Kind.INHERITANCE, Optional.empty(), Optional.empty(), Optional.empty(), description);
    }

    public static CreationRoute notAuthored(EClass owner, String description) {
        return new CreationRoute(Kind.NOT_AUTHORED, Optional.ofNullable(owner), Optional.empty(), Optional.empty(), description);
    }

    public static CreationRoute dedicated(EClass owner, String description) {
        return new CreationRoute(Kind.DEDICATED, Optional.of(owner), Optional.empty(), Optional.empty(), description);
    }
}
