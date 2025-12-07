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

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.validation.annotation.Cached;
import hu.blackbelt.judo.meta.esm.validation.annotation.ExtensionMethod;

/**
 * Extension methods for {@link RelationFeature}.
 *
 * <p>Provides cached helper methods for RelationFeature instances, similar to EOL operations.
 * These methods delegate to {@link EsmUtils} but add caching for validation performance.</p>
 */
@ExtensionMethod(RelationFeature.class)
public class RelationFeatureExtensions {

    /**
     * Check if the relation is a containment (composition).
     *
     * @param self the RelationFeature
     * @return true if containment
     */
    public boolean isContainment(RelationFeature self) {
        return EsmUtils.isContainment(self);
    }

    /**
     * Check if the relation is stored.
     *
     * @param self the RelationFeature
     * @return true if stored
     */
    public boolean isStored(RelationFeature self) {
        return EsmUtils.isStored(self);
    }

    /**
     * Resolve the partner of a two-way relation.
     *
     * @param self the RelationFeature
     * @return the partner relation, or null if not a two-way relation
     */
    public RelationFeature resolvePartner(RelationFeature self) {
        return EsmUtils.resolvePartner(self);
    }

    /**
     * Check if the relation is exposed by a human actor kind.
     *
     * @param self the RelationFeature
     * @return true if exposed by human actor
     */
    public boolean isExposedByHumanActorKind(RelationFeature self) {
        return EsmUtils.isExposedByHumanActorKind(self);
    }

    /**
     * Check if set reference is supported.
     *
     * @param self the RelationFeature
     * @return true if set reference is supported
     */
    public boolean isSetReferenceSupported(RelationFeature self) {
        return EsmUtils.isSetReferenceSupported(self);
    }

    /**
     * Check if unset reference is supported.
     *
     * @param self the RelationFeature
     * @return true if unset reference is supported
     */
    public boolean isUnsetReferenceSupported(RelationFeature self) {
        return EsmUtils.isUnsetReferenceSupported(self);
    }

    /**
     * Check if add reference is supported.
     *
     * @param self the RelationFeature
     * @return true if add reference is supported
     */
    public boolean isAddReferenceSupported(RelationFeature self) {
        return EsmUtils.isAddReferenceSupported(self);
    }

    /**
     * Check if remove reference is supported.
     *
     * @param self the RelationFeature
     * @return true if remove reference is supported
     */
    public boolean isRemoveReferenceSupported(RelationFeature self) {
        return EsmUtils.isRemoveReferenceSupported(self);
    }

    /**
     * Check if get range is supported.
     *
     * @param self the RelationFeature
     * @return true if get range is supported
     */
    public boolean isGetRangeSupported(RelationFeature self) {
        return EsmUtils.isGetRangeSupported(self);
    }

    /**
     * Check if the relation is derived.
     *
     * @param self the RelationFeature
     * @return true if derived
     */
    public boolean isDerived(RelationFeature self) {
        if (self instanceof OneWayRelationMember) {
            return ((OneWayRelationMember) self).getMemberType() == MemberType.DERIVED;
        }
        return false;
    }

    /**
     * Check if the relation is mapped.
     *
     * @param self the RelationFeature
     * @return true if mapped
     */
    public boolean isMapped(RelationFeature self) {
        if (self instanceof OneWayRelationMember) {
            return ((OneWayRelationMember) self).getMemberType() == MemberType.MAPPED;
        }
        return false;
    }

    /**
     * Check if the relation is transient.
     *
     * @param self the RelationFeature
     * @return true if transient
     */
    public boolean isTransient(RelationFeature self) {
        if (self instanceof OneWayRelationMember) {
            return ((OneWayRelationMember) self).getMemberType() == MemberType.TRANSIENT;
        }
        return false;
    }

    /**
     * Check if the relation has a binding.
     *
     * @param self the RelationFeature
     * @return true if has binding
     */
    public boolean hasBinding(RelationFeature self) {
        if (self instanceof OneWayRelationMember) {
            return ((OneWayRelationMember) self).getBinding() != null;
        }
        return false;
    }

    /**
     * Get the target of the relation.
     *
     * @param self the RelationFeature
     * @return the target class
     */
    public hu.blackbelt.judo.meta.esm.structure.Class getTarget(RelationFeature self) {
        return self.getTarget();
    }

    /**
     * Get the container class of the relation.
     *
     * @param self the RelationFeature
     * @return the container class, or null if container is not a Class
     */
    public hu.blackbelt.judo.meta.esm.structure.Class getContainerClass(RelationFeature self) {
        if (self.eContainer() instanceof hu.blackbelt.judo.meta.esm.structure.Class) {
            return (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer();
        }
        return null;
    }

    /**
     * Check if the container is an entity type.
     *
     * @param self the RelationFeature
     * @return true if container is EntityType
     */
    public boolean isContainerEntityType(RelationFeature self) {
        return self.eContainer() instanceof EntityType;
    }

    /**
     * Check if the container is a transfer object type.
     *
     * @param self the RelationFeature
     * @return true if container is TransferObjectType
     */
    public boolean isContainerTransferObjectType(RelationFeature self) {
        return self.eContainer() instanceof TransferObjectType;
    }

    /**
     * Check if the relation is a composition.
     *
     * @param self the RelationFeature
     * @return true if composition
     */
    public boolean isComposition(RelationFeature self) {
        return self.getRelationKind() == RelationKind.COMPOSITION;
    }

    /**
     * Check if the relation is an aggregation.
     *
     * @param self the RelationFeature
     * @return true if aggregation
     */
    public boolean isAggregation(RelationFeature self) {
        return self.getRelationKind() == RelationKind.AGGREGATION;
    }

    /**
     * Check if the relation is an association.
     *
     * @param self the RelationFeature
     * @return true if association
     */
    public boolean isAssociation(RelationFeature self) {
        return self.getRelationKind() == RelationKind.ASSOCIATION;
    }

    /**
     * Check if the relation is required (lower bound > 0).
     *
     * @param self the RelationFeature
     * @return true if required
     */
    public boolean isRequired(RelationFeature self) {
        return self.getLower() > 0;
    }

    /**
     * Check if the relation is a collection (upper bound != 1).
     *
     * @param self the RelationFeature
     * @return true if collection
     */
    public boolean isCollection(RelationFeature self) {
        return self.getUpper() != 1;
    }

    /**
     * Check if the relation is single (upper bound == 1).
     *
     * @param self the RelationFeature
     * @return true if single
     */
    public boolean isSingle(RelationFeature self) {
        return self.getUpper() == 1;
    }
}
