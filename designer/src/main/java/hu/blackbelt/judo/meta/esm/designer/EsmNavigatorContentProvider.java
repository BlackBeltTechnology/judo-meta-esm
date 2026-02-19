package hu.blackbelt.judo.meta.esm.designer;

import hu.blackbelt.judo.meta.esm.accesspoint.Claim;
import hu.blackbelt.judo.meta.esm.namespace.MimeType;
import hu.blackbelt.judo.meta.esm.operation.InheritedOperationReference;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.operation.Parameter;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.InheritedDataFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.InheritedRelationFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.Mapping;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.ui.Column;
import hu.blackbelt.judo.meta.esm.ui.Filter;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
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
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.transaction.ResourceSetChangeEvent;
import org.eclipse.emf.transaction.ResourceSetListenerImpl;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.jface.viewers.StructuredViewer;
import org.eclipse.jface.viewers.Viewer;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.business.api.session.SessionManager;
import org.eclipse.swt.widgets.Display;
import org.eclipse.ui.navigator.ICommonContentExtensionSite;
import org.eclipse.ui.navigator.IPipelinedTreeContentProvider2;
import org.eclipse.ui.navigator.PipelinedShapeModification;
import org.eclipse.ui.navigator.PipelinedViewerUpdate;

/**
 * Pipelined content provider for ESM model elements in the Model Explorer.
 * Implements IPipelinedTreeContentProvider2 to intercept and modify the children
 * returned by Sirius's default content provider, replacing direct attribute/relation/operation
 * children with virtual folder groupings.
 */
@SuppressWarnings({ "rawtypes", "unchecked" })
public class EsmNavigatorContentProvider
    implements IPipelinedTreeContentProvider2
{

    private static final boolean DEBUG = false;

    private static void debug(String message) {
        if (DEBUG) {
            System.out.println("[ESM-NAV-CONTENT] " + message);
        }
    }

    private StructuredViewer viewer;
    private ResourceSetListenerImpl modelChangeListener;
    private TransactionalEditingDomain currentEditingDomain;
    private boolean refreshPending = false;

    // ========== IPipelinedTreeContentProvider2 methods ==========

    /**
     * Unwraps a tree element if it's wrapped by Sirius or other adapters.
     */
    private Object unwrap(Object element) {
        if (element == null) {
            return null;
        }
        // If already a known ESM EObject, return as-is
        if (element instanceof EObject) {
            String pkg = element.getClass().getPackage().getName();
            if (pkg.startsWith("hu.blackbelt.judo.meta.esm.")) {
                return element;
            }
        }
        if (element instanceof VirtualFolderNode) {
            return element;
        }
        // Try IAdaptable
        if (element instanceof org.eclipse.core.runtime.IAdaptable) {
            Object adapted = (
                (org.eclipse.core.runtime.IAdaptable) element
            ).getAdapter(EObject.class);
            if (adapted != null) {
                debug(
                    "  -> Unwrapped via IAdaptable: " +
                        adapted.getClass().getName()
                );
                return adapted;
            }
        }
        // Try Platform adapter manager
        Object adapted =
            org.eclipse.core.runtime.Platform.getAdapterManager().getAdapter(
                element,
                EObject.class
            );
        if (adapted != null) {
            debug(
                "  -> Unwrapped via Platform: " + adapted.getClass().getName()
            );
            return adapted;
        }
        return element;
    }

    @Override
    public void getPipelinedChildren(Object parent, Set currentChildren) {
        ensureModelChangeListenerInstalled();

        debug(
            "getPipelinedChildren called: " +
                parent.getClass().getSimpleName() +
                " (" +
                parent.getClass().getName() +
                ")" +
                ", currentChildren count=" +
                currentChildren.size()
        );

        // Unwrap parent in case it's wrapped by Sirius
        Object unwrappedParent = unwrap(parent);
        if (unwrappedParent != parent) {
            debug(
                "  -> Parent unwrapped to: " +
                    unwrappedParent.getClass().getName()
            );
        }

        // Log all children types for debugging
        if (DEBUG) {
            for (Object child : currentChildren) {
                debug(
                    "  child: " +
                        child.getClass().getSimpleName() +
                        " (" +
                        child.getClass().getName() +
                        ")"
                );
            }
        }

        // Filter out element types that should not appear in the tree
        currentChildren.removeIf(
            child ->
                child instanceof Claim ||
                child instanceof MimeType ||
                child instanceof Mapping ||
                child instanceof
                    hu.blackbelt.judo.meta.esm.structure.Generalization
        );

        // For TransferObjectType, reorder children: Pages, then virtual folders
        if (unwrappedParent instanceof TransferObjectType) {
            // Remove feature children - they go in virtual folders
            currentChildren.removeIf(
                child ->
                    child instanceof DataMember ||
                    child instanceof OneWayRelationMember ||
                    child instanceof TwoWayRelationMember ||
                    child instanceof Operation
            );

            // Save remaining children (View, Form, Table, etc.)
            List<Object> remaining = new ArrayList<>(currentChildren);
            currentChildren.clear();

            // Pages (View, Form, Table) first
            for (Object child : remaining) {
                if (
                    child instanceof
                        hu.blackbelt.judo.meta.esm.ui.TransferObjectView ||
                    child instanceof
                        hu.blackbelt.judo.meta.esm.ui.TransferObjectForm ||
                    child instanceof
                        hu.blackbelt.judo.meta.esm.ui.TransferObjectTable
                ) {
                    currentChildren.add(child);
                }
            }

            // Then virtual folders (Attributes, Relations, Operations)
            List<VirtualFolderNode> folders =
                VirtualFolderNode.createFoldersFor(unwrappedParent);
            for (VirtualFolderNode folder : folders) {
                currentChildren.add(folder);
            }
        }
        // For EntityType, replace features with virtual folders
        else if (unwrappedParent instanceof EntityType) {
            // Remove feature children - they go in virtual folders
            currentChildren.removeIf(
                child ->
                    child instanceof DataMember ||
                    child instanceof OneWayRelationMember ||
                    child instanceof TwoWayRelationMember ||
                    child instanceof Operation
            );

            // Add virtual folders (Attributes, Relations, Operations)
            List<VirtualFolderNode> folders =
                VirtualFolderNode.createFoldersFor(unwrappedParent);
            for (VirtualFolderNode folder : folders) {
                currentChildren.add(folder);
            }
        }

        // For Tabular (TabularReferenceField, TransferObjectTable),
        // replace columns, filters, and operations with virtual folders
        debug(
            "  -> Tabular check: " +
                (unwrappedParent instanceof Tabular) +
                " class=" +
                unwrappedParent.getClass().getName()
        );
        if (unwrappedParent instanceof Tabular) {
            debug(
                "  -> Processing Tabular parent, removing Column/Filter/TableOperation children"
            );
            // Remove all column, filter, and table operation children
            currentChildren.removeIf(child -> {
                Object unwrappedChild = unwrap(child);
                return (
                    unwrappedChild instanceof Column ||
                    unwrappedChild instanceof Filter ||
                    unwrappedChild instanceof TableOperation
                );
            });

            // Add virtual folders (Columns, Table actions, Row actions, Filters)
            List<VirtualFolderNode> folders =
                VirtualFolderNode.createFoldersFor(unwrappedParent);
            debug("  -> Adding " + folders.size() + " Tabular virtual folders");
            for (VirtualFolderNode folder : folders) {
                currentChildren.add(folder);
            }
        }

        // For ActionGroup, ensure actions children are present
        if (
            unwrappedParent instanceof hu.blackbelt.judo.meta.esm.ui.ActionGroup
        ) {
            hu.blackbelt.judo.meta.esm.ui.ActionGroup ag =
                (hu.blackbelt.judo.meta.esm.ui.ActionGroup) unwrappedParent;
            for (hu.blackbelt.judo.meta.esm.ui.PerformableAction action : ag.getActions()) {
                if (!currentChildren.contains(action)) {
                    currentChildren.add(action);
                }
            }
        }

        // Hide all inherited references - they are always redundant in the tree
        currentChildren.removeIf(child -> {
            if (
                child instanceof InheritedRelationFeatureReference ||
                child instanceof InheritedDataFeatureReference ||
                child instanceof InheritedOperationReference
            ) {
                return true;
            }
            // Also match by class name for wrapped elements
            String className = child.getClass().getSimpleName();
            return (
                className.contains("InheritedRelationFeatureReference") ||
                className.contains("InheritedDataFeatureReference") ||
                className.contains("InheritedOperationReference")
            );
        });

        debug(
            "  -> After modification: " + currentChildren.size() + " children"
        );
    }

    @Override
    public void getPipelinedElements(Object input, Set currentElements) {
        debug(
            "getPipelinedElements called: " +
                input +
                ", count=" +
                currentElements.size()
        );
        // No modification needed for root elements
    }

    @Override
    public Object getPipelinedParent(Object object, Object suggestedParent) {
        debug(
            "getPipelinedParent called: " + object.getClass().getSimpleName()
        );

        // For elements inside virtual folders, return the folder as parent
        if (
            object instanceof DataMember ||
            object instanceof OneWayRelationMember ||
            object instanceof TwoWayRelationMember ||
            object instanceof Operation
        ) {
            if (object instanceof EObject) {
                EObject container = ((EObject) object).eContainer();
                if (
                    container instanceof TransferObjectType ||
                    container instanceof EntityType
                ) {
                    VirtualFolderNode.FolderType folderType = null;
                    if (object instanceof DataMember) {
                        folderType = VirtualFolderNode.FolderType.ATTRIBUTES;
                    } else if (
                        object instanceof OneWayRelationMember ||
                        object instanceof TwoWayRelationMember
                    ) {
                        folderType = VirtualFolderNode.FolderType.RELATIONS;
                    } else if (object instanceof Operation) {
                        folderType = VirtualFolderNode.FolderType.OPERATIONS;
                    }
                    if (folderType != null) {
                        debug(
                            "  -> Returning virtual folder as parent: " +
                                folderType
                        );
                        return new VirtualFolderNode(container, folderType);
                    }
                }
            }
        }

        // For Tabular children (columns, filters, operations), return virtual folder as parent
        if (object instanceof EObject) {
            EObject container = ((EObject) object).eContainer();
            if (container instanceof Tabular) {
                VirtualFolderNode.FolderType folderType = null;
                if (object instanceof Column) {
                    folderType = VirtualFolderNode.FolderType.COLUMNS;
                } else if (object instanceof Filter) {
                    folderType = VirtualFolderNode.FolderType.FILTERS;
                } else if (object instanceof TableOperation) {
                    // Determine if it's a table or row operation
                    Tabular tabular = (Tabular) container;
                    if (tabular.getTableOperations().contains(object)) {
                        folderType = VirtualFolderNode.FolderType.TABLE_ACTIONS;
                    } else {
                        folderType = VirtualFolderNode.FolderType.ROW_ACTIONS;
                    }
                }
                if (folderType != null) {
                    return new VirtualFolderNode(container, folderType);
                }
            }
        }

        // For virtual folders, return the parent object
        if (object instanceof VirtualFolderNode) {
            Object parentObj = ((VirtualFolderNode) object).getParentObject();
            debug(
                "  -> Returning parent of virtual folder: " +
                    parentObj.getClass().getSimpleName()
            );
            return parentObj;
        }

        return suggestedParent;
    }

    @Override
    public PipelinedShapeModification interceptAdd(
        PipelinedShapeModification addModification
    ) {
        debug("interceptAdd called");
        return addModification;
    }

    @Override
    public PipelinedShapeModification interceptRemove(
        PipelinedShapeModification removeModification
    ) {
        debug("interceptRemove called");
        return removeModification;
    }

    @Override
    public boolean interceptRefresh(
        PipelinedViewerUpdate refreshSynchronization
    ) {
        debug("interceptRefresh called");
        // Let the default refresh proceed - sorting refresh is handled by SortModelActionDelegate
        return false;
    }

    @Override
    public boolean interceptUpdate(
        PipelinedViewerUpdate updateSynchronization
    ) {
        debug("interceptUpdate called");
        // Let the default update proceed - sorting refresh is handled by SortModelActionDelegate
        return false;
    }

    @Override
    public boolean hasPipelinedChildren(
        Object element,
        boolean currentHasChildren
    ) {
        debug(
            "hasPipelinedChildren called: " +
                element.getClass().getSimpleName() +
                ", currentHasChildren=" +
                currentHasChildren
        );

        // Virtual folders have children if they have child objects
        if (element instanceof VirtualFolderNode) {
            boolean result = ((VirtualFolderNode) element).hasChildObjects();
            debug("  -> VirtualFolderNode hasPipelinedChildren = " + result);
            return result;
        }

        // Types that get virtual folders always have children
        Object unwrapped = unwrap(element);
        if (
            unwrapped instanceof TransferObjectType ||
            unwrapped instanceof EntityType ||
            unwrapped instanceof Tabular
        ) {
            return true;
        }

        // ActionGroup has children if it has actions
        if (unwrapped instanceof hu.blackbelt.judo.meta.esm.ui.ActionGroup) {
            return (
                !(
                    (hu.blackbelt.judo.meta.esm.ui.ActionGroup) unwrapped
                ).getActions().isEmpty() ||
                currentHasChildren
            );
        }

        return currentHasChildren;
    }

    // ========== ITreeContentProvider methods (fallback for direct queries) ==========

    @Override
    public Object[] getElements(Object inputElement) {
        debug("getElements called: " + inputElement);
        return getChildren(inputElement);
    }

    @Override
    public Object[] getChildren(Object parentElement) {
        debug(
            "getChildren called: " + parentElement.getClass().getSimpleName()
        );

        // Handle virtual folder nodes - return their children directly
        if (parentElement instanceof VirtualFolderNode) {
            Collection<?> children = (
                (VirtualFolderNode) parentElement
            ).getChildObjects();
            debug(
                "  -> VirtualFolderNode returning " +
                    children.size() +
                    " children"
            );
            return children.toArray();
        }

        // Handle TransferObjectType - show Pages + virtual folders
        if (parentElement instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) parentElement;
            List<Object> children = new ArrayList<>();

            // Pages: UI elements (View, Form, Table)
            if (tot.getView() != null) {
                children.add(tot.getView());
            }
            if (tot.getForm() != null) {
                children.add(tot.getForm());
            }
            if (tot.getTable() != null) {
                children.add(tot.getTable());
            }

            // Virtual folders for features (Attributes, Relations, Operations)
            children.addAll(VirtualFolderNode.createFoldersFor(tot));

            return children.toArray();
        }

        // Handle EntityType - show virtual folders
        if (parentElement instanceof EntityType) {
            EntityType et = (EntityType) parentElement;
            List<Object> children = new ArrayList<>();

            // Add virtual folders for features
            children.addAll(VirtualFolderNode.createFoldersFor(et));

            return children.toArray();
        }

        // Handle Tabular (TabularReferenceField, TransferObjectTable) - show virtual folders
        if (parentElement instanceof Tabular) {
            List<Object> children = new ArrayList<>();

            // Keep non-column/filter/operation children (other visual elements)
            if (parentElement instanceof EObject) {
                for (EObject child : ((EObject) parentElement).eContents()) {
                    if (
                        !(child instanceof Column) &&
                        !(child instanceof Filter) &&
                        !(child instanceof TableOperation)
                    ) {
                        children.add(child);
                    }
                }
            }

            // Add virtual folders for columns, filters, actions
            children.addAll(VirtualFolderNode.createFoldersFor(parentElement));

            return children.toArray();
        }

        // Default: return EMF containment children, filtered
        if (parentElement instanceof EObject) {
            List<Object> children = new ArrayList<>();
            for (EObject child : ((EObject) parentElement).eContents()) {
                // Filter out inherited references, Claim, MimeType, Mapping, Generalization
                if (
                    child instanceof InheritedRelationFeatureReference ||
                    child instanceof InheritedDataFeatureReference ||
                    child instanceof InheritedOperationReference ||
                    child instanceof Claim ||
                    child instanceof MimeType ||
                    child instanceof Mapping ||
                    child instanceof
                        hu.blackbelt.judo.meta.esm.structure.Generalization
                ) {
                    continue;
                }
                // Class name fallback for wrapped inherited refs
                String className = child.getClass().getSimpleName();
                if (
                    className.contains("InheritedRelationFeatureReference") ||
                    className.contains("InheritedDataFeatureReference") ||
                    className.contains("InheritedOperationReference")
                ) {
                    continue;
                }
                children.add(child);
            }
            return children.toArray();
        }

        return new Object[0];
    }

    @Override
    public Object getParent(Object element) {
        // Handle virtual folder - return the parent object
        if (element instanceof VirtualFolderNode) {
            return ((VirtualFolderNode) element).getParentObject();
        }

        // Handle feature elements - return their virtual folder
        if (element instanceof EObject) {
            EObject eObject = (EObject) element;
            EObject container = eObject.eContainer();

            if (
                container instanceof TransferObjectType ||
                container instanceof EntityType
            ) {
                // Determine which folder this element belongs to
                if (element instanceof DataMember) {
                    return new VirtualFolderNode(
                        container,
                        VirtualFolderNode.FolderType.ATTRIBUTES
                    );
                } else if (
                    element instanceof OneWayRelationMember ||
                    element instanceof TwoWayRelationMember
                ) {
                    return new VirtualFolderNode(
                        container,
                        VirtualFolderNode.FolderType.RELATIONS
                    );
                } else if (element instanceof Operation) {
                    return new VirtualFolderNode(
                        container,
                        VirtualFolderNode.FolderType.OPERATIONS
                    );
                } else if (element instanceof Mapping) {
                    // Mapping is not in a folder
                    return container;
                }
            }

            // Handle Tabular children
            if (container instanceof Tabular) {
                if (element instanceof Column) {
                    return new VirtualFolderNode(
                        container,
                        VirtualFolderNode.FolderType.COLUMNS
                    );
                } else if (element instanceof Filter) {
                    return new VirtualFolderNode(
                        container,
                        VirtualFolderNode.FolderType.FILTERS
                    );
                } else if (element instanceof TableOperation) {
                    Tabular tabular = (Tabular) container;
                    if (tabular.getTableOperations().contains(element)) {
                        return new VirtualFolderNode(
                            container,
                            VirtualFolderNode.FolderType.TABLE_ACTIONS
                        );
                    } else {
                        return new VirtualFolderNode(
                            container,
                            VirtualFolderNode.FolderType.ROW_ACTIONS
                        );
                    }
                }
            }

            return container;
        }

        return null;
    }

    @Override
    public boolean hasChildren(Object element) {
        debug("hasChildren called: " + element.getClass().getSimpleName());
        if (element instanceof VirtualFolderNode) {
            boolean result = ((VirtualFolderNode) element).hasChildObjects();
            debug("  -> VirtualFolderNode hasChildren = " + result);
            return result;
        }
        return getChildren(element).length > 0;
    }

    @Override
    public void dispose() {
        debug("dispose called");
        removeModelChangeListener();
    }

    @Override
    public void inputChanged(Viewer viewer, Object oldInput, Object newInput) {
        debug(
            "inputChanged called: oldInput=" +
                oldInput +
                ", newInput=" +
                newInput
        );

        if (viewer instanceof StructuredViewer) {
            this.viewer = (StructuredViewer) viewer;
        }

        removeModelChangeListener();
    }

    // ========== ICommonContentProvider method ==========

    @Override
    public void init(ICommonContentExtensionSite config) {
        debug("init called with config: " + config.getExtension().getId());
        // Note: viewer will be set in inputChanged() when called by the framework
    }

    @Override
    public void restoreState(org.eclipse.ui.IMemento memento) {
        debug("restoreState called");
    }

    @Override
    public void saveState(org.eclipse.ui.IMemento memento) {
        debug("saveState called");
    }

    // ========== Model change listener for tree refresh ==========

    private void ensureModelChangeListenerInstalled() {
        if (modelChangeListener != null || viewer == null) return;

        // Find any active Sirius session's editing domain
        for (Session session : SessionManager.INSTANCE.getSessions()) {
            if (
                session.isOpen() &&
                session.getTransactionalEditingDomain() != null
            ) {
                installListenerOn(session.getTransactionalEditingDomain());
                return;
            }
        }
    }

    private void installListenerOn(TransactionalEditingDomain domain) {
        currentEditingDomain = domain;
        modelChangeListener = new ResourceSetListenerImpl() {
            @Override
            public void resourceSetChanged(ResourceSetChangeEvent event) {
                if (
                    viewer == null ||
                    viewer.getControl() == null ||
                    viewer.getControl().isDisposed()
                ) {
                    return;
                }

                // Check if any ESM model object was changed
                boolean hasModelChange = false;
                for (Notification notification : event.getNotifications()) {
                    if (notification.getNotifier() instanceof EObject) {
                        hasModelChange = true;
                        break;
                    }
                }

                if (hasModelChange && !refreshPending) {
                    refreshPending = true;
                    Display display = viewer.getControl().getDisplay();
                    display.asyncExec(() -> {
                        refreshPending = false;
                        if (
                            viewer.getControl() != null &&
                            !viewer.getControl().isDisposed()
                        ) {
                            viewer.refresh();
                        }
                    });
                }
            }
        };

        domain.addResourceSetListener(modelChangeListener);
        debug("installModelChangeListener: listener registered on domain");
    }

    private void removeModelChangeListener() {
        if (currentEditingDomain != null && modelChangeListener != null) {
            currentEditingDomain.removeResourceSetListener(modelChangeListener);
            debug("removeModelChangeListener: listener removed");
        }
        modelChangeListener = null;
        currentEditingDomain = null;
    }
}
