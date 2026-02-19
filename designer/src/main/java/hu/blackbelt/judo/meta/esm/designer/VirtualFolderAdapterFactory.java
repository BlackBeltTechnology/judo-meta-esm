package hu.blackbelt.judo.meta.esm.designer;

/*-
 * #%L
 * Judo :: Esm :: Model :: Sirius Designer eclipse plugin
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

import org.eclipse.core.runtime.IAdapterFactory;
import org.eclipse.emf.edit.provider.IItemLabelProvider;
import org.eclipse.emf.edit.provider.ITreeItemContentProvider;

/**
 * Adapter factory for VirtualFolderNode to integrate with Eclipse Platform adapter mechanism.
 */
public class VirtualFolderAdapterFactory implements IAdapterFactory {

    private static final Class<?>[] ADAPTER_TYPES = {
        IItemLabelProvider.class,
        ITreeItemContentProvider.class,
    };

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getAdapter(Object adaptableObject, Class<T> adapterType) {
        System.out.println(
            "[VIRTUAL-FOLDER-FACTORY] getAdapter called: adaptableObject=" +
                adaptableObject.getClass().getSimpleName() +
                ", adapterType=" +
                adapterType.getSimpleName()
        );
        if (adaptableObject instanceof VirtualFolderNode) {
            VirtualFolderNode folder = (VirtualFolderNode) adaptableObject;
            if (
                adapterType == IItemLabelProvider.class ||
                adapterType == ITreeItemContentProvider.class
            ) {
                System.out.println(
                    "[VIRTUAL-FOLDER-FACTORY] Returning folder as adapter"
                );
                return (T) folder;
            }
        }
        return null;
    }

    @Override
    public Class<?>[] getAdapterList() {
        return ADAPTER_TYPES;
    }
}
