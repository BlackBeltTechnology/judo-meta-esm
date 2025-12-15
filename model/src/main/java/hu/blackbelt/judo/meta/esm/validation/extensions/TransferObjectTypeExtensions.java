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
 * Extension methods for {@link TransferObjectType}.
 *
 * <p>Provides cached helper methods for TransferObjectType instances, similar to EOL operations.
 * These methods delegate to {@link EsmUtils} but add caching for validation performance.</p>
 */
@ExtensionMethod(TransferObjectType.class)
public class TransferObjectTypeExtensions {

    /**
     * Check if the transfer object type has a mapping.
     *
     * @param self the TransferObjectType
     * @return true if the transfer object type has a mapping
     */
    public boolean isMapped(TransferObjectType self) {
        return self.getMapping() != null;
    }

    /**
     * Get all super types of this transfer object type (transitive closure).
     *
     * @param self the TransferObjectType
     * @return list of all super types
     */
    @Cached
    public EList<hu.blackbelt.judo.meta.esm.structure.Class> getAllSuperTypes(
        TransferObjectType self
    ) {
        return EsmUtils.getAllSuperTypes(self);
    }

    /**
     * Get all data members (attributes) including inherited ones.
     *
     * @param self the TransferObjectType
     * @return list of all data members
     */
    @Cached
    public EList<DataMember> getAllAttributes(TransferObjectType self) {
        return EsmUtils.getAllDataMembers(self);
    }

    /**
     * Get all relation features including inherited ones.
     *
     * @param self the TransferObjectType
     * @return list of all relation features
     */
    @Cached
    public EList<RelationFeature> getAllRelations(TransferObjectType self) {
        return EsmUtils.getAllRelationFeatures(self);
    }

    /**
     * Get all one-way relation members including inherited ones.
     *
     * @param self the TransferObjectType
     * @return list of all one-way relation members
     */
    @Cached
    public EList<OneWayRelationMember> getAllOneWayRelationMembers(
        TransferObjectType self
    ) {
        return EsmUtils.getAllOneWayRelationMembers(self);
    }

    /**
     * Get names of all data members and relation features.
     *
     * @param self the TransferObjectType
     * @return list of all member names
     */
    @Cached
    public List<String> getAllDataMemberAndRelationFeatureNames(
        TransferObjectType self
    ) {
        return EsmUtils.getAllDataMemberAndRelationFeatureNames(self);
    }

    /**
     * Get inherited attribute names.
     *
     * @param self the TransferObjectType
     * @return set of inherited attribute names
     */
    @Cached
    public Set<String> getInheritedAttributeNames(TransferObjectType self) {
        return EsmUtils.getInheritedAttributeNames(self);
    }

    /**
     * Get inherited relation names.
     *
     * @param self the TransferObjectType
     * @return set of inherited relation names
     */
    @Cached
    public Set<String> getInheritedRelationNames(TransferObjectType self) {
        return EsmUtils.getInheritedRelationNames(self);
    }

    /**
     * Get inherited static operation names.
     *
     * @param self the TransferObjectType
     * @return set of inherited static operation names
     */
    @Cached
    public Set<String> getInheritedStaticOperationNames(
        TransferObjectType self
    ) {
        return EsmUtils.getInheritedStaticOperationNames(self);
    }

    /**
     * Get inherited non-static operation names.
     *
     * @param self the TransferObjectType
     * @return set of inherited non-static operation names
     */
    @Cached
    public Set<String> getInheritedNonStaticOperationNames(
        TransferObjectType self
    ) {
        return EsmUtils.getInheritedNonStaticOperationNames(self);
    }

    /**
     * Get all operations of this transfer object type.
     *
     * @param self the TransferObjectType
     * @return list of all operations
     */
    @Cached
    public EList<Operation> getAllOperations(TransferObjectType self) {
        return EsmUtils.getAllOperations(self);
    }

    /**
     * Get all operations of this transfer object type with filters.
     *
     * @param self the TransferObjectType
     * @param staticOperation whether to include static operations
     * @param withImplementation whether to include operations with implementation
     * @return list of operations
     */
    public EList<Operation> getAllOperations(
        TransferObjectType self,
        boolean staticOperation,
        boolean withImplementation
    ) {
        return EsmUtils.getAllOperationsOfTransferObjectType(
            self,
            staticOperation,
            withImplementation
        );
    }

    /**
     * Get all multiple inherited operations without implementation.
     *
     * @param self the TransferObjectType
     * @return list of operation names that need implementation
     */
    @Cached
    public List<String> getAllMultipleInheritedOperationsWithoutImplementation(
        TransferObjectType self
    ) {
        return EsmUtils.getAllMultipleInheritedOperationsWithoutImplementation(
            self
        );
    }

    /**
     * Get unbound required features of mapping target.
     *
     * @param self the TransferObjectType
     * @return set of unbound required feature names
     */
    @Cached
    public Set<String> getUnboundRequiredFeaturesOfMappingTarget(
        TransferObjectType self
    ) {
        return EsmUtils.getUnboundRequiredFeaturesOfMappingTarget(self);
    }

    /**
     * Check if this transfer object type is target of a required relation.
     *
     * @param self the TransferObjectType
     * @return true if target of required relation
     */
    public boolean isTargetOfRequiredRelation(TransferObjectType self) {
        return EsmUtils.isTargetOfRequiredRelation(self);
    }

    /**
     * Get a bound operation by name.
     *
     * @param self the TransferObjectType
     * @param name the operation name
     * @return optional containing the operation if found
     */
    public Optional<Operation> getBoundOperationByName(
        TransferObjectType self,
        String name
    ) {
        return EsmUtils.getBoundOperationOfTransferObjectTypeByName(self, name);
    }

    /**
     * Get an unbound operation by name.
     *
     * @param self the TransferObjectType
     * @param name the operation name
     * @return optional containing the operation if found
     */
    public Optional<Operation> getUnboundOperationByName(
        TransferObjectType self,
        String name
    ) {
        return EsmUtils.getUnboundOperationOfTransferObjectTypeByName(
            self,
            name
        );
    }

    /**
     * Resolve binding of an operation.
     *
     * @param self the TransferObjectType
     * @param transferOperation the operation to resolve
     * @return optional containing the bound operation if found
     */
    public Optional<Operation> resolveBindingOfOperation(
        TransferObjectType self,
        Operation transferOperation
    ) {
        return EsmUtils.resolveBindingOfOperation(self, transferOperation);
    }

    /**
     * Check if binding parameters are compatible.
     *
     * @param self the TransferObjectType
     * @param transferOperation the operation to check
     * @return true if binding parameters are compatible
     */
    public boolean bindingParametersAreCompatible(
        TransferObjectType self,
        Operation transferOperation
    ) {
        return EsmUtils.bindingParametersAreCompatible(self, transferOperation);
    }

    /**
     * Check if the transfer object type is abstract.
     *
     * @param self the TransferObjectType
     * @return true if the transfer object type is abstract
     */
    public boolean isAbstract(TransferObjectType self) {
        return self.isAbstract();
    }
}
