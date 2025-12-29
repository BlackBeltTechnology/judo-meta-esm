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
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Cached;
import hu.blackbelt.judo.meta.esm.validation.annotation.ExtensionMethod;

/**
 * Extension methods for {@link Operation}.
 *
 * <p>Provides cached helper methods for Operation instances, similar to EOL operations.
 * These methods delegate to {@link EsmUtils} but add caching for validation performance.</p>
 */
@ExtensionMethod(Operation.class)
public class OperationExtensions {

    /**
     * Get the fully qualified name of the operation.
     *
     * @param self the Operation
     * @return fully qualified name
     */
    @Cached
    public String getFQName(Operation self) {
        return EsmUtils.getTransferOperationFQName(self);
    }

    /**
     * Check if the operation is abstract.
     *
     * @param self the Operation
     * @return true if abstract
     */
    public boolean isAbstract(Operation self) {
        return self.getOperationType() == OperationType.ABSTRACT;
    }

    /**
     * Check if the operation is an instance operation.
     *
     * @param self the Operation
     * @return true if instance operation
     */
    public boolean isInstance(Operation self) {
        return self.getOperationType() == OperationType.INSTANCE;
    }

    /**
     * Check if the operation is static.
     *
     * @param self the Operation
     * @return true if static
     */
    public boolean isStatic(Operation self) {
        return self.getOperationType() == OperationType.STATIC;
    }

    /**
     * Check if the operation is mapped.
     *
     * @param self the Operation
     * @return true if mapped
     */
    public boolean isMapped(Operation self) {
        return self.getOperationType() == OperationType.MAPPED;
    }

    /**
     * Check if the operation has a binding.
     *
     * @param self the Operation
     * @return true if has binding
     */
    public boolean hasBinding(Operation self) {
        return self.getBinding() != null && !self.getBinding().isEmpty();
    }

    /**
     * Check if the operation has a body (implementation).
     *
     * @param self the Operation
     * @return true if has body
     */
    public boolean hasBody(Operation self) {
        return self.getBody() != null && !self.getBody().isEmpty();
    }

    /**
     * Check if the operation has custom implementation.
     *
     * @param self the Operation
     * @return true if has custom implementation
     */
    public boolean hasCustomImplementation(Operation self) {
        return self.isCustomImplementation();
    }

    /**
     * Check if the operation is stateful.
     *
     * @param self the Operation
     * @return true if stateful
     */
    public boolean isStateful(Operation self) {
        return self.isStateful();
    }

    /**
     * Check if the operation has an input parameter.
     *
     * @param self the Operation
     * @return true if has input
     */
    public boolean hasInput(Operation self) {
        return self.getInput() != null;
    }

    /**
     * Check if the operation has an output parameter.
     *
     * @param self the Operation
     * @return true if has output
     */
    public boolean hasOutput(Operation self) {
        return self.getOutput() != null;
    }

    /**
     * Check if the operation has faults.
     *
     * @param self the Operation
     * @return true if has faults
     */
    public boolean hasFaults(Operation self) {
        return self.getFaults() != null && !self.getFaults().isEmpty();
    }

    /**
     * Get the container class of the operation.
     *
     * @param self the Operation
     * @return the container class, or null if container is not a Class
     */
    public hu.blackbelt.judo.meta.esm.structure.Class getContainerClass(
        Operation self
    ) {
        if (
            self.eContainer() instanceof
                hu.blackbelt.judo.meta.esm.structure.Class
        ) {
            return (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer();
        }
        return null;
    }

    /**
     * Check if the container is an entity type.
     *
     * @param self the Operation
     * @return true if container is EntityType
     */
    public boolean isContainerEntityType(Operation self) {
        return self.eContainer() instanceof EntityType;
    }

    /**
     * Check if the container is a transfer object type.
     *
     * @param self the Operation
     * @return true if container is TransferObjectType
     */
    public boolean isContainerTransferObjectType(Operation self) {
        return self.eContainer() instanceof TransferObjectType;
    }

    /**
     * Check if the operation name starts with "get" (getter pattern).
     *
     * @param self the Operation
     * @return true if name starts with "get"
     */
    public boolean isGetterName(Operation self) {
        String name = self.getName();
        return name != null && name.startsWith("get") && name.length() > 3;
    }

    /**
     * Check if the operation name starts with "set" (setter pattern).
     *
     * @param self the Operation
     * @return true if name starts with "set"
     */
    public boolean isSetterName(Operation self) {
        String name = self.getName();
        return name != null && name.startsWith("set") && name.length() > 3;
    }

    /**
     * Check if the operation is an initializer.
     *
     * @param self the Operation
     * @return true if initializer
     */
    public boolean isInitializer(Operation self) {
        return self.isInitializer();
    }
}
