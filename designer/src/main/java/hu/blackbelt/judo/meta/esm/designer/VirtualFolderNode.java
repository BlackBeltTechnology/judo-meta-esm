package hu.blackbelt.judo.meta.esm.designer;

import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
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

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.eclipse.core.runtime.IAdaptable;
import org.eclipse.emf.common.notify.AdapterFactory;
import org.eclipse.emf.edit.provider.ItemProvider;

/**
 * Virtual folder node that groups related elements in the Model Explorer tree.
 * Extends ItemProvider which is EMF's built-in support for virtual/phantom items
 * in trees - it already implements all necessary interfaces for EMF.Edit.
 *
 * Note: ItemProvider already implements ITreeItemContentProvider and IItemLabelProvider.
 * When AdapterFactoryImpl.adapt(Object, Object) is called with a non-Notifier object,
 * it calls resolve() which returns the object itself. Since ItemProvider doesn't
 * implement Notifier, VirtualFolderNode should be returned as-is from adapt().
 */
public class VirtualFolderNode extends ItemProvider implements IAdaptable {

    static {
        // Log when the class is loaded to verify it's being used
        System.out.println("[VIRTUAL-FOLDER] VirtualFolderNode class loaded");
        System.out.println(
            "[VIRTUAL-FOLDER] Checking ITreeItemContentProvider implementation..."
        );
        System.out.println(
            "[VIRTUAL-FOLDER] VirtualFolderNode implements ITreeItemContentProvider: " +
                org.eclipse.emf.edit.provider
                    .ITreeItemContentProvider.class.isAssignableFrom(
                    VirtualFolderNode.class
                )
        );
    }

    /**
     * Types of virtual folders.
     */
    public enum FolderType {
        ATTRIBUTES("Attributes", "icons/attribute.png"),
        RELATIONS("Relations", "icons/one-to-one-1-dir.png"),
        OPERATIONS("Operations", "icons/action.png");

        private final String label;
        private final String iconPath;

        FolderType(String label, String iconPath) {
            this.label = label;
            this.iconPath = iconPath;
        }

        public String getLabel() {
            return label;
        }

        public String getIconPath() {
            return iconPath;
        }
    }

    private final Object parentObject;
    private final FolderType folderType;

    public VirtualFolderNode(Object parent, FolderType folderType) {
        this(null, parent, folderType);
    }

    public VirtualFolderNode(
        AdapterFactory adapterFactory,
        Object parent,
        FolderType folderType
    ) {
        super(adapterFactory);
        this.parentObject = parent;
        this.folderType = folderType;
        // Set up the ItemProvider fields
        this.text = folderType.getLabel();
        this.image = Activator.getDefault().getImage(folderType.getIconPath());
        this.parent = parent;
        // Populate children using the proper method
        getChildren().addAll(getChildObjects());
        System.out.println(
            "[VIRTUAL-FOLDER] Created " +
                folderType +
                " with " +
                getChildren().size() +
                " children"
        );
    }

    public Object getParentObject() {
        return parentObject;
    }

    public FolderType getFolderType() {
        return folderType;
    }

    public String getLabel() {
        return folderType.getLabel();
    }

    public String getIconPath() {
        return folderType.getIconPath();
    }

    public Collection<?> getChildObjects() {
        switch (folderType) {
            case ATTRIBUTES:
                return getAttributes();
            case RELATIONS:
                return getRelations();
            case OPERATIONS:
                return getOperations();
            default:
                return Collections.emptyList();
        }
    }

    public boolean hasChildObjects() {
        return !getChildObjects().isEmpty();
    }

    private Collection<?> getAttributes() {
        if (parentObject instanceof TransferObjectType) {
            return ((TransferObjectType) parentObject).getAttributes();
        } else if (parentObject instanceof EntityType) {
            return ((EntityType) parentObject).getAttributes();
        }
        return Collections.emptyList();
    }

    private Collection<?> getRelations() {
        if (parentObject instanceof TransferObjectType) {
            return ((TransferObjectType) parentObject).getRelations();
        } else if (parentObject instanceof EntityType) {
            return ((EntityType) parentObject).getRelations();
        }
        return Collections.emptyList();
    }

    private Collection<?> getOperations() {
        if (parentObject instanceof TransferObjectType) {
            return ((TransferObjectType) parentObject).getOperations();
        } else if (parentObject instanceof EntityType) {
            return ((EntityType) parentObject).getOperations();
        }
        return Collections.emptyList();
    }

    /**
     * Creates virtual folder nodes for the given parent object.
     */
    public static List<VirtualFolderNode> createFoldersFor(Object parent) {
        return createFoldersFor(null, parent);
    }

    /**
     * Creates virtual folder nodes for the given parent object with an adapter factory.
     */
    public static List<VirtualFolderNode> createFoldersFor(
        AdapterFactory adapterFactory,
        Object parent
    ) {
        List<VirtualFolderNode> folders = new ArrayList<>();

        if (
            parent instanceof TransferObjectType || parent instanceof EntityType
        ) {
            VirtualFolderNode attributesFolder = new VirtualFolderNode(
                adapterFactory,
                parent,
                FolderType.ATTRIBUTES
            );
            if (attributesFolder.hasChildObjects()) {
                folders.add(attributesFolder);
            }

            VirtualFolderNode relationsFolder = new VirtualFolderNode(
                adapterFactory,
                parent,
                FolderType.RELATIONS
            );
            if (relationsFolder.hasChildObjects()) {
                folders.add(relationsFolder);
            }

            VirtualFolderNode operationsFolder = new VirtualFolderNode(
                adapterFactory,
                parent,
                FolderType.OPERATIONS
            );
            if (operationsFolder.hasChildObjects()) {
                folders.add(operationsFolder);
            }
        }

        return folders;
    }

    // Override hasChildren to ensure it returns true when we have children
    @Override
    public boolean hasChildren(Object object) {
        boolean result = !getChildren().isEmpty();
        System.out.println(
            "[VIRTUAL-FOLDER] ITreeItemContentProvider.hasChildren(" +
                folderType +
                ") called with object=" +
                (object != null ? object.getClass().getSimpleName() : "null") +
                ", children=" +
                getChildren().size() +
                ", returning " +
                result
        );
        // Print stack trace to see who's calling
        new Exception("Stack trace").printStackTrace(System.out);
        return result;
    }

    // Also override the no-arg version that ItemProvider provides
    @Override
    public boolean hasChildren() {
        boolean result = !getChildren().isEmpty();
        System.out.println(
            "[VIRTUAL-FOLDER] ItemProvider.hasChildren() (no-arg) called for " +
                folderType +
                ", children=" +
                getChildren().size() +
                ", returning " +
                result
        );
        new Exception("Stack trace for hasChildren()").printStackTrace(
            System.out
        );
        return result;
    }

    @Override
    public Collection<Object> getChildren(Object object) {
        Collection<Object> result = getChildren();
        System.out.println(
            "[VIRTUAL-FOLDER] ITreeItemContentProvider.getChildren(Object) for " +
                folderType +
                " called with object=" +
                (object != null ? object.getClass().getSimpleName() : "null") +
                ", returning " +
                result.size() +
                " children"
        );
        return result;
    }

    // Override getChildren() no-arg to trace calls
    @Override
    public org.eclipse.emf.common.util.EList<Object> getChildren() {
        org.eclipse.emf.common.util.EList<Object> result = super.getChildren();
        System.out.println(
            "[VIRTUAL-FOLDER] ItemProvider.getChildren() (no-arg) for " +
                folderType +
                ", returning " +
                result.size() +
                " children"
        );
        return result;
    }

    // IAdaptable implementation
    @SuppressWarnings("unchecked")
    @Override
    public <T> T getAdapter(Class<T> adapter) {
        if (adapter.isInstance(this)) {
            return (T) this;
        }
        return null;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        VirtualFolderNode other = (VirtualFolderNode) obj;
        return (
            parentObject == other.parentObject && folderType == other.folderType
        );
    }

    @Override
    public int hashCode() {
        return (
            System.identityHashCode(parentObject) * 31 + folderType.hashCode()
        );
    }

    @Override
    public String toString() {
        return getLabel();
    }
}
