package hu.blackbelt.judo.meta.esm.designer;

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.Unit;
import hu.blackbelt.judo.meta.esm.namespace.Annotation;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationReference;
import hu.blackbelt.judo.meta.esm.structure.DataFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.Mapping;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.ui.ActionButton;
import hu.blackbelt.judo.meta.esm.ui.ActionGroup;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.Divider;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.Icon;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.Placeholder;
import hu.blackbelt.judo.meta.esm.ui.Stepper;
import hu.blackbelt.judo.meta.esm.ui.TabBar;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TextField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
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
import org.eclipse.emf.common.notify.Adapter;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.notify.impl.AdapterImpl;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.edit.provider.IItemLabelProvider;
import org.eclipse.emf.edit.provider.ITreeItemContentProvider;
import org.eclipse.emf.edit.provider.ReflectiveItemProviderAdapterFactory;

/**
 * Custom ItemProviderAdapterFactory that provides icons and labels for ESM model elements
 * in the Model Explorer view, with virtual folder grouping for features.
 */
public class EsmItemProviderAdapterFactory
    extends ReflectiveItemProviderAdapterFactory
{

    private static final boolean DEBUG = false;

    private static void debug(String message) {
        if (DEBUG) {
            System.out.println("[ESM-ADAPTER] " + message);
        }
    }

    public EsmItemProviderAdapterFactory() {
        supportedTypes.add(IItemLabelProvider.class);
        supportedTypes.add(ITreeItemContentProvider.class);
        debug("EsmItemProviderAdapterFactory created: " + this);
    }

    @Override
    public boolean isFactoryForType(Object type) {
        // Handle VirtualFolderNode as a special case
        if (type instanceof VirtualFolderNode) {
            debug("isFactoryForType(VirtualFolderNode instance) -> true");
            return true;
        }
        if (type instanceof java.lang.Class<?>) {
            java.lang.Class<?> clazz = (java.lang.Class<?>) type;
            if (
                IItemLabelProvider.class.isAssignableFrom(clazz) ||
                ITreeItemContentProvider.class.isAssignableFrom(clazz)
            ) {
                return true;
            }
            // Also handle if the type is VirtualFolderNode class
            if (VirtualFolderNode.class.isAssignableFrom(clazz)) {
                debug("isFactoryForType(VirtualFolderNode.class) -> true");
                return true;
            }
        }
        return super.isFactoryForType(type);
    }

    @Override
    public Adapter adapt(Notifier notifier, Object type) {
        debug(
            "adapt(Notifier, Object): notifier=" +
                notifier.getClass().getSimpleName() +
                ", type=" +
                type
        );
        // Note: VirtualFolderNode does NOT implement Notifier (ItemProvider doesn't),
        // so this method won't be called for VirtualFolderNode. See adapt(Object, Object).
        if (
            type == IItemLabelProvider.class ||
            type == ITreeItemContentProvider.class
        ) {
            return new EsmItemProviderAdapter(this);
        }
        return super.adapt(notifier, type);
    }

    @Override
    public Object adapt(Object object, Object type) {
        // Log ALL adapt(Object, Object) calls for non-Notifier objects
        if (!(object instanceof org.eclipse.emf.common.notify.Notifier)) {
            debug(
                "adapt(Object, Object): non-Notifier object=" +
                    object.getClass().getSimpleName() +
                    ", type=" +
                    type
            );
        }
        // Handle VirtualFolderNode - return the node itself since ItemProvider
        // already implements ITreeItemContentProvider and IItemLabelProvider
        if (object instanceof VirtualFolderNode) {
            debug("  -> VirtualFolderNode detected in adapt(Object, Object)!");
            VirtualFolderNode folder = (VirtualFolderNode) object;
            if (
                type == IItemLabelProvider.class ||
                type == ITreeItemContentProvider.class
            ) {
                // ItemProvider already implements these interfaces, so return itself
                debug(
                    "  -> returning VirtualFolderNode itself (it implements the interface)"
                );
                return folder;
            }
        }
        if (
            type == IItemLabelProvider.class ||
            type == ITreeItemContentProvider.class
        ) {
            return new EsmItemProviderAdapter(this);
        }
        return super.adapt(object, type);
    }

    /**
     * Item provider adapter that returns appropriate icons, labels and tree structure for ESM model elements.
     */
    private static class EsmItemProviderAdapter
        extends AdapterImpl
        implements IItemLabelProvider, ITreeItemContentProvider
    {

        private final EsmItemProviderAdapterFactory factory;

        public EsmItemProviderAdapter(EsmItemProviderAdapterFactory factory) {
            this.factory = factory;
        }

        @Override
        public Collection<?> getChildren(Object object) {
            // Handle TransferObjectType - show virtual folders + other elements
            if (object instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) object;
                List<Object> children = new ArrayList<>();

                // Add mapping if present
                if (tot.getMapping() != null) {
                    children.add(tot.getMapping());
                }

                // Add generalizations
                children.addAll(tot.getGeneralizations());

                // Add virtual folders for features (only if they have children)
                List<VirtualFolderNode> folders =
                    VirtualFolderNode.createFoldersFor(tot);
                debug(
                    "getChildren(TransferObjectType): created " +
                        folders.size() +
                        " virtual folders"
                );
                for (VirtualFolderNode folder : folders) {
                    debug(
                        "  -> Adding folder: " +
                            folder.getFolderType() +
                            " with " +
                            folder.getChildren().size() +
                            " children"
                    );
                    children.add(folder);
                }

                // Add UI elements
                if (tot.getView() != null) {
                    children.add(tot.getView());
                }
                if (tot.getForm() != null) {
                    children.add(tot.getForm());
                }
                if (tot.getTable() != null) {
                    children.add(tot.getTable());
                }

                debug(
                    "getChildren(TransferObjectType): returning " +
                        children.size() +
                        " total children"
                );
                return children;
            }

            // Handle EntityType - show virtual folders
            if (object instanceof EntityType) {
                EntityType et = (EntityType) object;
                List<Object> children = new ArrayList<>();

                // Add generalizations
                children.addAll(et.getGeneralizations());

                // Add virtual folders for features (only if they have children)
                for (VirtualFolderNode folder : VirtualFolderNode.createFoldersFor(
                    et
                )) {
                    children.add(folder);
                }

                return children;
            }

            // Handle VirtualFolderNode
            if (object instanceof VirtualFolderNode) {
                return ((VirtualFolderNode) object).getChildObjects();
            }

            // Default: return EMF containment children
            if (object instanceof EObject) {
                return ((EObject) object).eContents();
            }

            return Collections.emptyList();
        }

        @Override
        public Object getParent(Object object) {
            // Handle VirtualFolderNode
            if (object instanceof VirtualFolderNode) {
                return ((VirtualFolderNode) object).getParentObject();
            }

            // Handle feature elements - return their virtual folder parent
            if (object instanceof EObject) {
                EObject eObject = (EObject) object;
                EObject container = eObject.eContainer();

                if (
                    container instanceof TransferObjectType ||
                    container instanceof EntityType
                ) {
                    // Determine which folder this element belongs to
                    VirtualFolderNode.FolderType folderType = getFolderTypeFor(
                        object
                    );
                    if (folderType != null) {
                        return new VirtualFolderNode(container, folderType);
                    }
                }

                return container;
            }

            return null;
        }

        private VirtualFolderNode.FolderType getFolderTypeFor(Object object) {
            if (object instanceof DataMember) {
                return VirtualFolderNode.FolderType.ATTRIBUTES;
            } else if (
                object instanceof OneWayRelationMember ||
                object instanceof TwoWayRelationMember
            ) {
                return VirtualFolderNode.FolderType.RELATIONS;
            } else if (object instanceof Operation) {
                return VirtualFolderNode.FolderType.OPERATIONS;
            }
            return null;
        }

        @Override
        public boolean hasChildren(Object object) {
            if (object instanceof VirtualFolderNode) {
                return ((VirtualFolderNode) object).hasChildObjects();
            }
            return !getChildren(object).isEmpty();
        }

        @Override
        public Collection<?> getElements(Object object) {
            return getChildren(object);
        }

        @Override
        public String getText(Object object) {
            // Handle VirtualFolderNode
            if (object instanceof VirtualFolderNode) {
                return ((VirtualFolderNode) object).getLabel();
            }

            // Return the label for the object
            String typeName = object.getClass().getSimpleName();
            // Remove "Impl" suffix if present
            if (typeName.endsWith("Impl")) {
                typeName = typeName.substring(0, typeName.length() - 4);
            }
            // Convert camelCase to "Camel Case"
            typeName = typeName.replaceAll("([a-z])([A-Z])", "$1 $2");

            // Handle NamedElement
            if (
                object instanceof
                    hu.blackbelt.judo.meta.esm.namespace.NamedElement
            ) {
                hu.blackbelt.judo.meta.esm.namespace.NamedElement named =
                    (hu.blackbelt.judo.meta.esm.namespace.NamedElement) object;
                String name = named.getName();
                if (name != null && !name.isEmpty()) {
                    return name + " : " + typeName;
                }
                return typeName;
            }

            // Handle DataFeatureReference (attribute references)
            if (object instanceof DataFeatureReference) {
                DataFeatureReference ref = (DataFeatureReference) object;
                if (
                    ref.getMember() != null && ref.getMember().getName() != null
                ) {
                    return ref.getMember().getName() + " : " + typeName;
                }
                return typeName;
            }

            // Handle RelationFeatureReference (relation references)
            if (object instanceof RelationFeatureReference) {
                RelationFeatureReference ref =
                    (RelationFeatureReference) object;
                if (
                    ref.getMember() != null && ref.getMember().getName() != null
                ) {
                    return ref.getMember().getName() + " : " + typeName;
                }
                return typeName;
            }

            // Handle OperationReference (operation references)
            if (object instanceof OperationReference) {
                OperationReference ref = (OperationReference) object;
                if (
                    ref.getMember() != null && ref.getMember().getName() != null
                ) {
                    return ref.getMember().getName() + " : " + typeName;
                }
                return typeName;
            }

            // Handle Annotation
            if (object instanceof Annotation) {
                Annotation ann = (Annotation) object;
                String name = ann.getName();
                if (name != null && !name.isEmpty()) {
                    return name + " : " + typeName;
                }
                return typeName;
            }

            // Handle Mapping (shows target entity name)
            if (object instanceof Mapping) {
                Mapping mapping = (Mapping) object;
                if (
                    mapping.getTarget() != null &&
                    mapping.getTarget().getName() != null
                ) {
                    return mapping.getTarget().getName() + " : " + typeName;
                }
                return typeName;
            }

            return null;
        }

        @Override
        public Object getImage(Object object) {
            // Handle VirtualFolderNode
            if (object instanceof VirtualFolderNode) {
                return Activator.getDefault().getImage(
                    ((VirtualFolderNode) object).getIconPath()
                );
            }

            String iconPath = getIconPath(object);
            if (iconPath != null) {
                return Activator.getDefault().getImage(iconPath);
            }
            return null;
        }

        private String getIconPath(Object object) {
            // Model and Namespace elements
            if (object instanceof Model) {
                return "icons/package.png";
            }
            if (
                object instanceof hu.blackbelt.judo.meta.esm.namespace.Package
            ) {
                return "icons/package.png";
            }

            // Structure elements
            if (object instanceof EntityType) {
                return "icons/entity.png";
            }
            if (object instanceof TransferObjectType) {
                return "icons/unmappedtransferobject.png";
            }
            if (object instanceof Mapping) {
                return "icons/mapping.png";
            }
            if (object instanceof DataMember) {
                DataMember dm = (DataMember) object;
                if (dm.isIsQuery()) {
                    return "icons/derivedattribute.gif";
                }
                return "icons/attribute.png";
            }
            if (object instanceof OneWayRelationMember) {
                return "icons/one-to-one-1-dir.png";
            }
            if (object instanceof TwoWayRelationMember) {
                return "icons/one-to-one-2-dir.png";
            }
            if (object instanceof EnumerationType) {
                return "icons/enum.gif";
            }
            if (object instanceof EnumerationMember) {
                return "icons/literal.gif";
            }

            // Operation elements
            if (object instanceof Operation) {
                Operation op = (Operation) object;
                if (op.getOutput() != null) {
                    return "icons/function.png";
                }
                return "icons/action.png";
            }

            // UI elements
            if (object instanceof TransferObjectView) {
                return "icons/view.gif";
            }
            if (object instanceof TransferObjectForm) {
                return "icons/form.png";
            }
            if (object instanceof TransferObjectTable) {
                return "icons/table.gif";
            }
            if (object instanceof DataField) {
                return "icons/datafield.gif";
            }
            if (object instanceof OperationForm) {
                return "icons/operationform.gif";
            }
            if (object instanceof TabularReferenceField) {
                return "icons/referencefield.gif";
            }
            if (object instanceof Group) {
                return "icons/group.gif";
            }
            if (object instanceof TabBar) {
                return "icons/tabbar.gif";
            }
            if (object instanceof Stepper) {
                return "icons/stepper.gif";
            }
            if (object instanceof TextField) {
                return "icons/text.gif";
            }
            if (object instanceof ActionButton) {
                return "icons/button.gif";
            }
            if (object instanceof ActionGroup) {
                return "icons/action_group.gif";
            }
            if (object instanceof Divider) {
                return "icons/divider.png";
            }
            if (object instanceof Placeholder) {
                return "icons/placeholder.gif";
            }
            if (object instanceof Icon) {
                return "icons/icon.gif";
            }

            // Access point elements
            if (object instanceof ActorType) {
                return "icons/actor.png";
            }
            if (object instanceof Access) {
                return "icons/accesspoint.png";
            }

            // Measure elements
            if (object instanceof Measure) {
                return "icons/datatype.gif";
            }
            if (object instanceof Unit) {
                return "icons/literal.gif";
            }

            // Reference elements
            if (object instanceof DataFeatureReference) {
                return "icons/attribute.png";
            }
            if (object instanceof RelationFeatureReference) {
                return "icons/one-to-one-1-dir.png";
            }
            if (object instanceof OperationReference) {
                OperationReference ref = (OperationReference) object;
                if (
                    ref.getMember() != null &&
                    ref.getMember().getOutput() != null
                ) {
                    return "icons/function.png";
                }
                return "icons/action.png";
            }

            // Annotation
            if (object instanceof Annotation) {
                return "icons/data.gif";
            }

            return null;
        }
    }
}
