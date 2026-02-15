package hu.blackbelt.judo.meta.esm.designer;

import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.ui.Tabular;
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
import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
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

    /**
     * Types of virtual folders.
     */
    public enum FolderType {
        ATTRIBUTES("Attributes", "icons/attribute.png"),
        RELATIONS("Relations", "icons/one-to-one-1-dir.png"),
        OPERATIONS("Operations", "icons/action.png"),
        COLUMNS("Columns", "icons/column.gif"),
        FILTERS("Filters", "icons/datafield.gif"),
        TABLE_ACTIONS("Table actions", "icons/action.png"),
        ROW_ACTIONS("Row actions", "icons/action.png");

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
        // Note: Don't cache children here - let getChildren() fetch them dynamically
        // so the tree reflects the current model order after sorting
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
            case COLUMNS:
                return getColumns();
            case FILTERS:
                return getFilters();
            case TABLE_ACTIONS:
                return getTableActions();
            case ROW_ACTIONS:
                return getRowActions();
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
            TransferObjectType tot = (TransferObjectType) parentObject;
            // Filter out self-referencing inherited relations
            return tot
                .getRelations()
                .stream()
                .filter(r -> !isSelfReferencingInherited(r, tot))
                .collect(java.util.stream.Collectors.toList());
        } else if (parentObject instanceof EntityType) {
            EntityType et = (EntityType) parentObject;
            // Filter out self-referencing inherited relations
            return et
                .getRelations()
                .stream()
                .filter(r -> !isSelfReferencingInherited(r, et))
                .collect(java.util.stream.Collectors.toList());
        }
        return Collections.emptyList();
    }

    /**
     * Checks if a relation is an inherited self-reference (target points back to the container type).
     */
    private boolean isSelfReferencingInherited(
        Object relation,
        Object container
    ) {
        Object target = null;
        Object relationContainer = null;

        if (relation instanceof OneWayRelationMember) {
            OneWayRelationMember r = (OneWayRelationMember) relation;
            target = r.getTarget();
            relationContainer = r.eContainer();
        } else if (relation instanceof TwoWayRelationMember) {
            TwoWayRelationMember r = (TwoWayRelationMember) relation;
            target = r.getTarget();
            relationContainer = r.eContainer();
        }

        // If the relation's container is not the same as our parent, it's inherited
        // AND if the target is the same as our container, it's a self-reference
        if (
            relationContainer != null &&
            relationContainer != container &&
            target == container
        ) {
            return true;
        }

        return false;
    }

    private Collection<?> getOperations() {
        if (parentObject instanceof TransferObjectType) {
            return ((TransferObjectType) parentObject).getOperations();
        } else if (parentObject instanceof EntityType) {
            return ((EntityType) parentObject).getOperations();
        }
        return Collections.emptyList();
    }

    private Collection<?> getColumns() {
        if (parentObject instanceof Tabular) {
            return ((Tabular) parentObject).getColumns();
        }
        return Collections.emptyList();
    }

    private Collection<?> getFilters() {
        if (parentObject instanceof Tabular) {
            return ((Tabular) parentObject).getFilters();
        }
        return Collections.emptyList();
    }

    private Collection<?> getTableActions() {
        if (parentObject instanceof Tabular) {
            return ((Tabular) parentObject).getTableOperations();
        }
        return Collections.emptyList();
    }

    private Collection<?> getRowActions() {
        if (parentObject instanceof Tabular) {
            return ((Tabular) parentObject).getRowOperations();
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

        if (parent instanceof Tabular) {
            folders.add(
                new VirtualFolderNode(
                    adapterFactory,
                    parent,
                    FolderType.COLUMNS
                )
            );
            folders.add(
                new VirtualFolderNode(
                    adapterFactory,
                    parent,
                    FolderType.TABLE_ACTIONS
                )
            );
            folders.add(
                new VirtualFolderNode(
                    adapterFactory,
                    parent,
                    FolderType.ROW_ACTIONS
                )
            );
            folders.add(
                new VirtualFolderNode(
                    adapterFactory,
                    parent,
                    FolderType.FILTERS
                )
            );
        }

        return folders;
    }

    @SuppressWarnings("rawtypes")
    @Override
    public EList getChildren() {
        // Return children dynamically from the model to reflect current order after sorting
        Collection<?> childObjects = getChildObjects();
        EList result = new BasicEList<>(childObjects.size());
        result.addAll(childObjects);
        return result;
    }

    @Override
    public boolean hasChildren(Object object) {
        return hasChildObjects();
    }

    @Override
    public boolean hasChildren() {
        return hasChildObjects();
    }

    @Override
    public Collection<Object> getChildren(Object object) {
        return getChildren();
    }

    // IAdaptable implementation
    @SuppressWarnings("unchecked")
    @Override
    public <T> T getAdapter(Class<T> adapter) {
        if (adapter.isInstance(this)) {
            return (T) this;
        }
        // When asked for EObject, return the parent object
        // This allows the Properties view to show the parent's properties
        if (
            adapter == org.eclipse.emf.ecore.EObject.class &&
            parentObject instanceof org.eclipse.emf.ecore.EObject
        ) {
            return (T) parentObject;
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
