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

import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.validation.annotation.Cached;
import hu.blackbelt.judo.meta.esm.validation.annotation.ExtensionMethod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Extension methods for {@link NamedElement}.
 *
 * <p>Provides cached helper methods for NamedElement instances, similar to EOL operations.</p>
 */
@ExtensionMethod(NamedElement.class)
public class NamedElementExtensions {

    /**
     * Get the fully qualified name of a NamedElement.
     *
     * <p>Builds the FQN by traversing up the container hierarchy and joining names with '::'.
     * Result is cached per element for performance.</p>
     *
     * <p>Example: For element "User" in package "model.security", returns "model::security::User"</p>
     *
     * @param self the NamedElement
     * @return fully qualified name
     */
    @Cached
    public String getFQName(NamedElement self) {
        List<String> parts = new ArrayList<>();

        // Traverse up the container hierarchy
        NamedElement current = self;
        while (current != null) {
            if (current.getName() != null && !current.getName().isEmpty()) {
                parts.add(current.getName());
            }

            // Move to parent
            if (current.eContainer() instanceof NamedElement) {
                current = (NamedElement) current.eContainer();
            } else {
                break;
            }
        }

        // Reverse to get top-down order
        Collections.reverse(parts);

        // Join with ::
        return String.join("::", parts);
    }

    /**
     * Check if the NamedElement has a container.
     *
     * @param self the NamedElement
     * @return true if element has a non-null container
     */
    public boolean hasContainer(NamedElement self) {
        return self.eContainer() != null;
    }

    /**
     * Get the container of a NamedElement as a NamedElement (if applicable).
     *
     * @param self the NamedElement
     * @return the container as NamedElement, or null if container is not a NamedElement
     */
    public NamedElement getNamedContainer(NamedElement self) {
        if (self.eContainer() instanceof NamedElement) {
            return (NamedElement) self.eContainer();
        }
        return null;
    }

    /**
     * Get the depth of this element in the containment hierarchy.
     * Result is cached for performance.
     *
     * @param self the NamedElement
     * @return depth (0 for root, 1 for immediate child of root, etc.)
     */
    @Cached
    public int getDepth(NamedElement self) {
        int depth = 0;
        NamedElement current = self;

        while (current.eContainer() != null) {
            depth++;
            if (current.eContainer() instanceof NamedElement) {
                current = (NamedElement) current.eContainer();
            } else {
                break;
            }
        }

        return depth;
    }
}
