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

import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.validation.annotation.Cached;
import hu.blackbelt.judo.meta.esm.validation.annotation.ExtensionMethod;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.eclipse.emf.common.util.EList;

/**
 * Extension methods for {@link EntityType}.
 *
 * <p>Provides cached helper methods for EntityType instances, similar to EOL operations.
 * These methods delegate to {@link EsmUtils} but add caching for validation performance.</p>
 */
@ExtensionMethod(EntityType.class)
public class EntityTypeExtensions {

    /**
     * Get all super types of this entity type (transitive closure).
     *
     * @param self the EntityType
     * @return list of all super types
     */
    @Cached
    public EList<hu.blackbelt.judo.meta.esm.structure.Class> getAllSuperTypes(
        EntityType self
    ) {
        return EsmUtils.getAllSuperTypes(self);
    }

    /**
     * Get all data members including inherited ones.
     *
     * @param self the EntityType
     * @return list of all data members
     */
    @Cached
    public EList<DataMember> getAllDataMembers(EntityType self) {
        return EsmUtils.getAllDataMembers(self);
    }

    /**
     * Get all relation features including inherited ones.
     *
     * @param self the EntityType
     * @return list of all relation features
     */
    @Cached
    public EList<RelationFeature> getAllRelationFeatures(EntityType self) {
        return EsmUtils.getAllRelationFeatures(self);
    }

    /**
     * Get all one-way relation members including inherited ones.
     *
     * @param self the EntityType
     * @return list of all one-way relation members
     */
    @Cached
    public EList<OneWayRelationMember> getAllOneWayRelationMembers(
        EntityType self
    ) {
        return EsmUtils.getAllOneWayRelationMembers(self);
    }

    /**
     * Get names of all data members and relation features.
     *
     * @param self the EntityType
     * @return list of all member names
     */
    @Cached
    public List<String> getAllDataMemberAndRelationFeatureNames(
        EntityType self
    ) {
        return EsmUtils.getAllDataMemberAndRelationFeatureNames(self);
    }

    /**
     * Get inherited attribute names.
     *
     * @param self the EntityType
     * @return set of inherited attribute names
     */
    @Cached
    public Set<String> getInheritedAttributeNames(EntityType self) {
        return EsmUtils.getInheritedAttributeNames(self);
    }

    /**
     * Get inherited relation names.
     *
     * @param self the EntityType
     * @return set of inherited relation names
     */
    @Cached
    public Set<String> getInheritedRelationNames(EntityType self) {
        return EsmUtils.getInheritedRelationNames(self);
    }

    /**
     * Get inherited sequence names.
     *
     * @param self the EntityType
     * @return set of inherited sequence names
     */
    @Cached
    public Set<String> getInheritedSequenceNames(EntityType self) {
        return EsmUtils.getInheritedSequenceNames(self);
    }

    /**
     * Get inherited constraint names.
     *
     * @param self the EntityType
     * @return set of inherited constraint names
     */
    @Cached
    public Set<String> getInheritedConstraintNames(EntityType self) {
        return EsmUtils.getInheritedConstraintNames(self);
    }

    /**
     * Get inherited static operation names.
     *
     * @param self the EntityType
     * @return set of inherited static operation names
     */
    @Cached
    public Set<String> getInheritedStaticOperationNames(EntityType self) {
        return EsmUtils.getInheritedStaticOperationNames(self);
    }

    /**
     * Get inherited non-static operation names.
     *
     * @param self the EntityType
     * @return set of inherited non-static operation names
     */
    @Cached
    public Set<String> getInheritedNonStaticOperationNames(EntityType self) {
        return EsmUtils.getInheritedNonStaticOperationNames(self);
    }

    /**
     * Get all abstract operations without implementation.
     *
     * @param self the EntityType
     * @return list of abstract operation names without implementation
     */
    @Cached
    public List<String> getAllAbstractOperationsWithoutImplementation(
        EntityType self
    ) {
        return EsmUtils.getAllAbstractOperationsWithoutImplementation(self);
    }

    /**
     * Get all operations of this entity type.
     *
     * @param self the EntityType
     * @param staticOperation whether to include static operations
     * @param withImplementation whether to include operations with implementation
     * @return list of operations
     */
    public EList<Operation> getAllOperations(
        EntityType self,
        boolean staticOperation,
        boolean withImplementation
    ) {
        return EsmUtils.getAllOperationsOfEntityType(
            self,
            staticOperation,
            withImplementation
        );
    }

    /**
     * Get a bound operation by name.
     *
     * @param self the EntityType
     * @param name the operation name
     * @return optional containing the operation if found
     */
    public Optional<Operation> getBoundOperationByName(
        EntityType self,
        String name
    ) {
        return EsmUtils.getBoundOperationOfEntityTypeByName(self, name);
    }

    /**
     * Check if the entity type has a mapping.
     *
     * @param self the EntityType
     * @return true if the entity type has a mapping
     */
    public boolean hasMapping(EntityType self) {
        return self.getMapping() != null;
    }

    /**
     * Check if the entity type is abstract.
     *
     * @param self the EntityType
     * @return true if the entity type is abstract
     */
    public boolean isAbstract(EntityType self) {
        return self.isAbstract();
    }
}
