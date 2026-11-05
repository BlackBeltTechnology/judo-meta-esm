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
import java.util.Set;
import org.eclipse.emf.common.util.EList;

/**
 * Extension methods for {@link hu.blackbelt.judo.meta.esm.structure.Class}.
 *
 * <p>Provides cached helper methods common to both EntityType and TransferObjectType,
 * similar to EOL operations. These methods delegate to {@link EsmUtils} but add
 * caching for validation performance.</p>
 */
@ExtensionMethod(hu.blackbelt.judo.meta.esm.structure.Class.class)
public class ClassExtensions {

    /**
     * Get all super types of this class (transitive closure).
     *
     * @param self the Class
     * @return list of all super types
     */
    @Cached
    public EList<hu.blackbelt.judo.meta.esm.structure.Class> getAllSuperTypes(
        hu.blackbelt.judo.meta.esm.structure.Class self
    ) {
        return EsmUtils.getAllSuperTypes(self);
    }

    /**
     * Get all data members including inherited ones.
     *
     * @param self the Class
     * @return list of all data members
     */
    @Cached
    public EList<DataMember> getAllDataMembers(
        hu.blackbelt.judo.meta.esm.structure.Class self
    ) {
        return EsmUtils.getAllDataMembers(self);
    }

    /**
     * Get all relation features including inherited ones.
     *
     * @param self the Class
     * @return list of all relation features
     */
    @Cached
    public EList<RelationFeature> getAllRelationFeatures(
        hu.blackbelt.judo.meta.esm.structure.Class self
    ) {
        return EsmUtils.getAllRelationFeatures(self);
    }

    /**
     * Get all one-way relation members including inherited ones.
     *
     * @param self the Class
     * @return list of all one-way relation members
     */
    @Cached
    public EList<OneWayRelationMember> getAllOneWayRelationMembers(
        hu.blackbelt.judo.meta.esm.structure.Class self
    ) {
        return EsmUtils.getAllOneWayRelationMembers(self);
    }

    /**
     * Get names of all data members and relation features.
     *
     * @param self the Class
     * @return list of all member names
     */
    @Cached
    public List<String> getAllDataMemberAndRelationFeatureNames(
        hu.blackbelt.judo.meta.esm.structure.Class self
    ) {
        return EsmUtils.getAllDataMemberAndRelationFeatureNames(self);
    }

    /**
     * Get inherited attribute names.
     *
     * @param self the Class
     * @return set of inherited attribute names
     */
    @Cached
    public Set<String> getInheritedAttributeNames(
        hu.blackbelt.judo.meta.esm.structure.Class self
    ) {
        return EsmUtils.getInheritedAttributeNames(self);
    }

    /**
     * Get inherited relation names.
     *
     * @param self the Class
     * @return set of inherited relation names
     */
    @Cached
    public Set<String> getInheritedRelationNames(
        hu.blackbelt.judo.meta.esm.structure.Class self
    ) {
        return EsmUtils.getInheritedRelationNames(self);
    }

    /**
     * Get inherited static operation names.
     *
     * @param self the Class
     * @return set of inherited static operation names
     */
    @Cached
    public Set<String> getInheritedStaticOperationNames(
        hu.blackbelt.judo.meta.esm.structure.Class self
    ) {
        return EsmUtils.getInheritedStaticOperationNames(self);
    }

    /**
     * Get inherited non-static operation names.
     *
     * @param self the Class
     * @return set of inherited non-static operation names
     */
    @Cached
    public Set<String> getInheritedNonStaticOperationNames(
        hu.blackbelt.judo.meta.esm.structure.Class self
    ) {
        return EsmUtils.getInheritedNonStaticOperationNames(self);
    }

    /**
     * Get inherited operation names (both static and non-static).
     *
     * @param self the Class
     * @return set of all inherited operation names
     */
    @Cached
    public Set<String> getInheritedOperationNames(
        hu.blackbelt.judo.meta.esm.structure.Class self
    ) {
        return EsmUtils.getInheritedOperationNames(self);
    }

    /**
     * Get inherited named element names without operations.
     *
     * @param self the Class
     * @return set of inherited named element names (attributes, relations)
     */
    @Cached
    public Set<String> getInheritedNamedElementNamesWithoutOperations(
        hu.blackbelt.judo.meta.esm.structure.Class self
    ) {
        return EsmUtils.getInheritedNamedElementNamesWithoutOperations(self);
    }

    /**
     * Get inherited named element names including operations.
     *
     * @param self the Class
     * @return set of all inherited named element names
     */
    @Cached
    public Set<String> getInheritedNamedElementNamesWithOperations(
        hu.blackbelt.judo.meta.esm.structure.Class self
    ) {
        return EsmUtils.getInheritedNamedElementNamesWithOperations(self);
    }

    /**
     * Get inherited non-abstract operations by name.
     *
     * @param self the Class
     * @param opName the operation name
     * @return list of inherited non-abstract operations with the given name
     */
    public EList<Operation> getInheritedNonAbstractOperationsByName(
        hu.blackbelt.judo.meta.esm.structure.Class self,
        String opName
    ) {
        return EsmUtils.getInheritedNonAbstractOperationsByName(self, opName);
    }

    /**
     * Get inherited abstract operations by name.
     *
     * @param self the Class
     * @param opName the operation name
     * @return list of inherited abstract operations with the given name
     */
    public EList<Operation> getInheritedAbstractOperationsByName(
        hu.blackbelt.judo.meta.esm.structure.Class self,
        String opName
    ) {
        return EsmUtils.getInheritedAbstractOperationsByName(self, opName);
    }

    /**
     * Get inherited static operations by name.
     *
     * @param self the Class
     * @param opName the operation name
     * @return list of inherited static operations with the given name
     */
    public EList<Operation> getInheritedStaticOperationsByName(
        hu.blackbelt.judo.meta.esm.structure.Class self,
        String opName
    ) {
        return EsmUtils.getInheritedStaticOperationsByName(self, opName);
    }

    /**
     * Get inherited non-static operations by name.
     *
     * @param self the Class
     * @param opName the operation name
     * @return list of inherited non-static operations with the given name
     */
    public EList<Operation> getInheritedNonStaticOperationsByName(
        hu.blackbelt.judo.meta.esm.structure.Class self,
        String opName
    ) {
        return EsmUtils.getInheritedNonStaticOperationsByName(self, opName);
    }

    /**
     * Check if the class is abstract.
     *
     * @param self the Class
     * @return true if the class is abstract
     */
    public boolean isAbstract(hu.blackbelt.judo.meta.esm.structure.Class self) {
        return self.isAbstract();
    }
}
