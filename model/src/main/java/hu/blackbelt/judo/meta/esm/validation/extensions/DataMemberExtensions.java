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
 * Extension methods for {@link DataMember}.
 *
 * <p>Provides cached helper methods for DataMember instances, similar to EOL operations.
 * These methods delegate to {@link EsmUtils} but add caching for validation performance.</p>
 */
@ExtensionMethod(DataMember.class)
public class DataMemberExtensions {

    /**
     * Get the fully qualified name of the data member.
     *
     * @param self the DataMember
     * @return fully qualified name
     */
    @Cached
    public String getFQName(DataMember self) {
        return EsmUtils.getDataMemberFQName(self);
    }

    /**
     * Check if the data member is stored.
     *
     * @param self the DataMember
     * @return true if stored
     */
    public boolean isStored(DataMember self) {
        return EsmUtils.isStored(self);
    }

    /**
     * Check if the data member is derived (property type).
     *
     * @param self the DataMember
     * @return true if derived
     */
    public boolean isDerived(DataMember self) {
        return self.getMemberType() == MemberType.DERIVED;
    }

    /**
     * Check if the data member is mapped (bound).
     *
     * @param self the DataMember
     * @return true if mapped
     */
    public boolean isMapped(DataMember self) {
        return self.getMemberType() == MemberType.MAPPED;
    }

    /**
     * Check if the data member is transient.
     *
     * @param self the DataMember
     * @return true if transient
     */
    public boolean isTransient(DataMember self) {
        return self.getMemberType() == MemberType.TRANSIENT;
    }

    /**
     * Check if the data member has a binding.
     *
     * @param self the DataMember
     * @return true if has binding
     */
    public boolean hasBinding(DataMember self) {
        return self.getBinding() != null;
    }

    /**
     * Check if the data member is an identifier.
     *
     * @param self the DataMember
     * @return true if identifier
     */
    public boolean isIdentifier(DataMember self) {
        return self.isIdentifier();
    }

    /**
     * Check if the data member is required.
     *
     * @param self the DataMember
     * @return true if required
     */
    public boolean isRequired(DataMember self) {
        return self.isRequired();
    }

    /**
     * Check if upload token is supported for this data member.
     *
     * @param self the DataMember
     * @return true if upload token is supported
     */
    public boolean isGetUploadTokenSupported(DataMember self) {
        return EsmUtils.isGetUploadTokenSupported(self);
    }

    /**
     * Get the container class of the data member.
     *
     * @param self the DataMember
     * @return the container class, or null if container is not a Class
     */
    public hu.blackbelt.judo.meta.esm.structure.Class getContainerClass(DataMember self) {
        if (self.eContainer() instanceof hu.blackbelt.judo.meta.esm.structure.Class) {
            return (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer();
        }
        return null;
    }

    /**
     * Check if the container is an entity type.
     *
     * @param self the DataMember
     * @return true if container is EntityType
     */
    public boolean isContainerEntityType(DataMember self) {
        return self.eContainer() instanceof EntityType;
    }

    /**
     * Check if the container is a transfer object type.
     *
     * @param self the DataMember
     * @return true if container is TransferObjectType
     */
    public boolean isContainerTransferObjectType(DataMember self) {
        return self.eContainer() instanceof TransferObjectType;
    }

    /**
     * Check if the data member has a getter expression.
     *
     * @param self the DataMember
     * @return true if getter expression is not empty
     */
    public boolean hasGetterExpression(DataMember self) {
        return self.getGetterExpression() != null && !self.getGetterExpression().isEmpty();
    }

    /**
     * Check if the data member has a default expression.
     *
     * @param self the DataMember
     * @return true if default expression is not empty
     */
    public boolean hasDefaultExpression(DataMember self) {
        return self.getDefaultExpression() != null && !self.getDefaultExpression().isEmpty();
    }
}
