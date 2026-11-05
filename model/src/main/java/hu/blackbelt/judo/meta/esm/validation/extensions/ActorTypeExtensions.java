package hu.blackbelt.judo.meta.esm.validation.extensions;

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

import hu.blackbelt.judo.meta.esm.accesspoint.ActorKind;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Cached;
import hu.blackbelt.judo.meta.esm.validation.annotation.ExtensionMethod;
import org.eclipse.emf.common.util.UniqueEList;

import java.util.Set;

/**
 * Extension methods for {@link ActorType}.
 *
 * <p>Provides cached helper methods for ActorType instances, similar to EOL operations.
 * These methods delegate to {@link EsmUtils} but add caching for validation performance.</p>
 */
@ExtensionMethod(ActorType.class)
public class ActorTypeExtensions {

    /**
     * Get all transfer object types exposed by this actor type.
     *
     * @param self the ActorType
     * @return set of exposed transfer object types
     */
    @Cached
    public Set<TransferObjectType> getAllExposedTransferObjectTypes(ActorType self) {
        return EsmUtils.getAllTransferObjectTypesExposedByActorType(self);
    }

    /**
     * Get accessible transfer objects for this actor type.
     *
     * @param self the ActorType
     * @return list of accessible transfer object types
     */
    @Cached
    public UniqueEList<TransferObjectType> getAccessibleTransferObjects(ActorType self) {
        return EsmUtils.getAccessibleTransferObjects(self);
    }

    /**
     * Check if the actor type is a human actor.
     *
     * @param self the ActorType
     * @return true if human actor
     */
    public boolean isHuman(ActorType self) {
        return self.getKind() == ActorKind.HUMAN;
    }

    /**
     * Check if the actor type is a system actor.
     *
     * @param self the ActorType
     * @return true if system actor
     */
    public boolean isSystem(ActorType self) {
        return self.getKind() == ActorKind.SYSTEM;
    }

    /**
     * Check if the actor type is managed.
     *
     * @param self the ActorType
     * @return true if managed
     */
    public boolean isManaged(ActorType self) {
        return self.isManaged();
    }

    /**
     * Check if the actor type has a principal.
     *
     * @param self the ActorType
     * @return true if has principal
     */
    public boolean hasPrincipal(ActorType self) {
        return self.getPrincipal() != null;
    }

    /**
     * Check if the actor type has a realm.
     *
     * @param self the ActorType
     * @return true if has realm
     */
    public boolean hasRealm(ActorType self) {
        return self.getRealm() != null && !self.getRealm().isEmpty();
    }

    /**
     * Check if the actor type has claims.
     *
     * @param self the ActorType
     * @return true if has claims
     */
    public boolean hasClaims(ActorType self) {
        return self.getClaims() != null && !self.getClaims().isEmpty();
    }

    /**
     * Check if the actor type has accesses.
     *
     * @param self the ActorType
     * @return true if has accesses
     */
    public boolean hasAccesses(ActorType self) {
        return self.getAccesses() != null && !self.getAccesses().isEmpty();
    }

    /**
     * Check if the actor type is anonymous (no realm).
     *
     * @param self the ActorType
     * @return true if anonymous
     */
    public boolean isAnonymous(ActorType self) {
        return self.getRealm() == null || self.getRealm().isEmpty();
    }

    /**
     * Get the principal of the actor type.
     *
     * @param self the ActorType
     * @return the principal transfer object type, or null if not set
     */
    public TransferObjectType getPrincipal(ActorType self) {
        return self.getPrincipal();
    }

    /**
     * Get the number of claims.
     *
     * @param self the ActorType
     * @return number of claims
     */
    public int getClaimCount(ActorType self) {
        return self.getClaims() != null ? self.getClaims().size() : 0;
    }

    /**
     * Get the number of accesses.
     *
     * @param self the ActorType
     * @return number of accesses
     */
    public int getAccessCount(ActorType self) {
        return self.getAccesses() != null ? self.getAccesses().size() : 0;
    }
}
