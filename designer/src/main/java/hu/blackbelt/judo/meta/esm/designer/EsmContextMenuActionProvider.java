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

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Annotation;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.namespace.Namespace;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceFactory;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationReference;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.structure.DataFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.Generalization;
import hu.blackbelt.judo.meta.esm.structure.Mapping;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.TypeFactory;
import hu.blackbelt.judo.meta.esm.ui.ActionButton;
import hu.blackbelt.judo.meta.esm.ui.ActionGroup;
import hu.blackbelt.judo.meta.esm.ui.Component;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.Column;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.DataFilter;
import hu.blackbelt.judo.meta.esm.ui.RelationColumn;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.Layout;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.PerformableAction;
import hu.blackbelt.judo.meta.esm.ui.Stretch;
import hu.blackbelt.judo.meta.esm.ui.SwitchView;
import hu.blackbelt.judo.meta.esm.ui.TabBar;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import hu.blackbelt.judo.meta.esm.ui.Tabular;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.ui.UiFactory;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.core.runtime.Status;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.transaction.RecordingCommand;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.action.Separator;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.ITreeContentProvider;
import org.eclipse.jface.viewers.LabelProvider;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.viewers.StructuredViewer;
import org.eclipse.jface.viewers.Viewer;
import org.eclipse.jface.viewers.ViewerFilter;
import org.eclipse.jface.window.Window;
import org.eclipse.sirius.business.api.dialect.DialectManager;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.business.api.session.SessionManager;
import org.eclipse.sirius.diagram.DSemanticDiagram;
import org.eclipse.sirius.ui.business.api.dialect.DialectUIManager;
import org.eclipse.sirius.viewpoint.DRepresentation;
import org.eclipse.sirius.viewpoint.DRepresentationDescriptor;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.IActionBars;
import org.eclipse.ui.dialogs.ElementListSelectionDialog;
import org.eclipse.ui.dialogs.ElementTreeSelectionDialog;
import org.eclipse.ui.navigator.CommonActionProvider;
import org.eclipse.ui.navigator.ICommonActionExtensionSite;
import org.eclipse.ui.navigator.ICommonViewerSite;
import org.eclipse.ui.navigator.ICommonViewerWorkbenchSite;

/**
 * Context menu action provider for Model Explorer.
 * Provides actions for locating elements in diagrams, adding features, and deleting elements.
 */
public class EsmContextMenuActionProvider extends CommonActionProvider {

    // Icon paths
    private static final String ICON_LOCATE = "icons/find.gif";
    private static final String ICON_DELETE = "icons/delete.gif";
    private static final String ICON_ATTRIBUTE = "icons/attribute.png";
    private static final String ICON_RELATION = "icons/one-to-one-1-dir.png";
    private static final String ICON_RELATION_BIDIR =
        "icons/one-to-one-2-dir.png";
    private static final String ICON_OPERATION = "icons/action.png";
    private static final String ICON_PACKAGE = "icons/package.png";
    private static final String ICON_ENUM = "icons/enum.gif";
    private static final String ICON_MENU = "icons/menu_item.gif";
    private static final String ICON_NEW = "icons/create.gif";
    private static final String ICON_MOVE = "icons/update.gif";
    private static final String ICON_TRANSFER =
        "icons/unmappedtransferobject.png";
    private static final String ICON_ENTITY = "icons/entity.png";
    private static final String ICON_SORT = "icons/ascending.gif";
    private static final String ICON_SHOW = "icons/editor.gif";
    private static final String ICON_ADD_TO_VIEW = "icons/view.gif";
    private static final String ICON_FORM = "icons/form.png";
    private static final String ICON_TABLE = "icons/table.gif";
    private static final String ICON_TEXT = "icons/text.gif";
    private static final String ICON_DIVIDER = "icons/divider.png";
    private static final String ICON_ICON = "icons/icon.gif";
    private static final String ICON_PLACEHOLDER = "icons/placeholder.gif";
    private static final String ICON_ACTION_GROUP = "icons/action_group.gif";
    private static final String ICON_GROUP = "icons/group.gif";
    private static final String ICON_TABBAR = "icons/tabbar.gif";
    private static final String ICON_SPLIT_H = "icons/split_horizontal.gif";
    private static final String ICON_SPLIT_V = "icons/split_vertical.gif";
    private static final String ICON_BUTTON = "icons/button.gif";
    private static final String ICON_COLUMN = "icons/column.gif";
    private static final String ICON_UP = "icons/up.gif";
    private static final String ICON_DOWN = "icons/down.gif";

    private StructuredViewer viewer;

    @Override
    public void init(ICommonActionExtensionSite site) {
        super.init(site);

        ICommonViewerSite viewerSite = site.getViewSite();
        if (viewerSite instanceof ICommonViewerWorkbenchSite) {
            viewer = site.getStructuredViewer();
        }
    }

    @Override
    public void fillContextMenu(IMenuManager menu) {
        ISelection selection = getContext().getSelection();
        if (!(selection instanceof IStructuredSelection)) {
            return;
        }

        IStructuredSelection structuredSelection =
            (IStructuredSelection) selection;
        Object element = structuredSelection.getFirstElement();
        if (element == null) {
            return;
        }

        // Handle different element types
        if (element instanceof Model) {
            addModelActions(menu, (Model) element);
        } else if (
            element instanceof hu.blackbelt.judo.meta.esm.namespace.Package
        ) {
            addPackageActions(
                menu,
                (hu.blackbelt.judo.meta.esm.namespace.Package) element
            );
        } else if (element instanceof ActorType) {
            addActorActions(menu, (ActorType) element);
        } else if (
            element instanceof EntityType ||
            element instanceof TransferObjectType
        ) {
            addTypeActions(menu, (Class) element);
        } else if (element instanceof EnumerationType) {
            addEnumActions(menu, (EnumerationType) element);
        } else if (element instanceof Annotation) {
            addAnnotationActions(menu, (Annotation) element);
        } else if (element instanceof VirtualFolderNode) {
            addVirtualFolderActions(menu, (VirtualFolderNode) element);
        } else if (element instanceof DataMember) {
            addFeatureActions(menu, (DataMember) element);
        } else if (element instanceof RelationFeature) {
            addFeatureActions(menu, (RelationFeature) element);
        } else if (element instanceof Operation) {
            addFeatureActions(menu, (Operation) element);
        } else if (element instanceof EnumerationMember) {
            addFeatureActions(menu, (EnumerationMember) element);
        } else if (element instanceof TransferObjectView) {
            addPageActions(menu, (TransferObjectView) element);
        } else if (element instanceof TransferObjectForm) {
            addPageActions(menu, (TransferObjectForm) element);
        } else if (element instanceof TransferObjectTable) {
            addPageActions(menu, (TransferObjectTable) element);
        } else if (element instanceof ActionGroup) {
            addActionGroupActions(menu, (ActionGroup) element);
        } else if (element instanceof TabularReferenceField) {
            addTabularReferenceFieldActions(
                menu,
                (TabularReferenceField) element
            );
        } else if (element instanceof SwitchView) {
            addSwitchViewActions(menu, (SwitchView) element);
        } else if (element instanceof Container) {
            addContainerActions(menu, (Container) element);
        } else if (element instanceof RelationColumn) {
            addTabularChildActions(menu, (RelationColumn) element);
        } else if (element instanceof DataColumn) {
            addTabularChildActions(menu, (DataColumn) element);
        } else if (element instanceof DataFilter) {
            addTabularChildActions(menu, (DataFilter) element);
        } else if (element instanceof TableOperation) {
            addTabularChildActions(menu, (TableOperation) element);
        } else if (element instanceof VisualElement) {
            addVisualElementActions(menu, (VisualElement) element);
        }
    }

    /**
     * Add actions for Model elements.
     */
    private void addModelActions(IMenuManager menu, Model model) {
        MenuManager addMenu = new MenuManager(
            "New",
            getImageDescriptor(ICON_NEW),
            null
        );
        addMenu.add(createAddPackageAction(model));
        addMenu.add(createAddEntityAction(model));
        addMenu.add(createAddTransferObjectTypeAction(model));
        addMenu.add(createAddEnumerationAction(model));
        menu.add(addMenu);

        menu.add(createRemoveEmptyPagesAction(model));
    }

    /**
     * Add actions for Package elements.
     */
    private void addPackageActions(
        IMenuManager menu,
        hu.blackbelt.judo.meta.esm.namespace.Package pkg
    ) {
        MenuManager addMenu = new MenuManager(
            "New",
            getImageDescriptor(ICON_NEW),
            null
        );
        addMenu.add(createAddPackageAction(pkg));
        addMenu.add(createAddEntityAction(pkg));
        addMenu.add(createAddTransferObjectTypeAction(pkg));
        addMenu.add(createAddEnumerationAction(pkg));
        menu.add(addMenu);

        menu.add(createRemoveEmptyPagesAction(pkg));

        menu.add(new Separator());
        menu.add(createDeletePackageAction(pkg));
    }

    /**
     * Add actions for ActorType elements (Menu).
     */
    private void addActorActions(IMenuManager menu, ActorType actor) {
        menu.add(createOpenMenuEditorAction(actor));
        menu.add(createLocateInDiagramsAction(actor));
        menu.add(new Separator());
        menu.add(createDeleteActorAction(actor));
    }

    /**
     * Add actions for EntityType and TransferObjectType elements.
     */
    private void addTypeActions(IMenuManager menu, Class type) {
        menu.add(createLocateInDiagramsAction(type));
        menu.add(new Separator());

        // Add submenu for creating features
        MenuManager addMenu = new MenuManager(
            "New",
            getImageDescriptor(ICON_NEW),
            null
        );
        addMenu.add(createAddAttributeAction(type));
        addMenu.add(createAddOneWayRelationAction(type));
        addMenu.add(createAddBidirectionalRelationAction(type));
        addMenu.add(createAddOperationAction(type));
        menu.add(addMenu);

        // EntityType-specific actions
        if (type instanceof EntityType) {
            EntityType entity = (EntityType) type;
            menu.add(createAddTransferObjectAction(entity));

            // Show entities submenu
            MenuManager showEntitiesMenu = new MenuManager(
                "Show entities",
                getImageDescriptor(ICON_SHOW),
                null
            );
            showEntitiesMenu.add(createShowAllRelatedEntitiesAction(entity));
            showEntitiesMenu.add(createShowAllSupertypesAction(entity));
            showEntitiesMenu.add(createShowAllSubtypesAction(entity));
            menu.add(showEntitiesMenu);

            menu.add(createShowMappingTransferObjectsAction(entity));
        }

        // TransferObjectType-specific actions
        if (type instanceof TransferObjectType) {
            TransferObjectType trObj = (TransferObjectType) type;

            // Open page submenu
            MenuManager openPagesMenu = new MenuManager(
                "Open",
                getImageDescriptor(ICON_ADD_TO_VIEW),
                null
            );
            openPagesMenu.add(createOpenViewPageFromTypeAction(trObj));
            openPagesMenu.add(createOpenFormPageFromTypeAction(trObj));
            openPagesMenu.add(createOpenTablePageFromTypeAction(trObj));
            menu.add(openPagesMenu);

            menu.add(createAddFeaturesToRepresentationsAction(trObj));

            // Show transfer objects submenu
            MenuManager showTransferMenu = new MenuManager(
                "Show transfer objects",
                getImageDescriptor(ICON_SHOW),
                null
            );
            showTransferMenu.add(
                createShowAllRelatedTransferObjectsAction(trObj)
            );
            showTransferMenu.add(createShowAllTransferSupertypesAction(trObj));
            showTransferMenu.add(createShowAllTransferSubtypesAction(trObj));
            menu.add(showTransferMenu);

            // Add pages submenu
            MenuManager addPagesMenu = new MenuManager(
                "Add Pages",
                getImageDescriptor(ICON_ADD_TO_VIEW),
                null
            );
            if (trObj.getView() == null) {
                addPagesMenu.add(createAddViewAction(trObj));
            }
            if (trObj.getForm() == null) {
                addPagesMenu.add(createAddFormAction(trObj));
            }
            if (trObj.getTable() == null) {
                addPagesMenu.add(createAddTableAction(trObj));
            }
            if (trObj.getView() == null || trObj.getForm() == null || trObj.getTable() == null) {
                addPagesMenu.add(createAddAllPagesAction(trObj));
            }
            if (addPagesMenu.getSize() > 0) {
                menu.add(addPagesMenu);
            }

            menu.add(createRemoveEmptyPagesAction(trObj));

            // Show mapped entity (only for mapped transfer objects)
            if (trObj.getMapping() != null) {
                menu.add(createShowMappedEntityAction(trObj));
            }
        }

        // Common actions for both EntityType and TransferObjectType
        menu.add(createMoveElementAction(type));
        menu.add(createSortFeaturesAction(type));

        menu.add(new Separator());
        menu.add(createDeleteTypeAction(type));
    }

    /**
     * Add actions for EnumerationType elements.
     */
    private void addEnumActions(IMenuManager menu, EnumerationType enumType) {
        menu.add(createLocateInDiagramsAction(enumType));
        menu.add(new Separator());
        menu.add(createAddEnumMemberAction(enumType));
        menu.add(new Separator());
        menu.add(createDeleteEnumAction(enumType));
    }

    /**
     * Add actions for Annotation elements.
     */
    private void addAnnotationActions(
        IMenuManager menu,
        Annotation annotation
    ) {
        menu.add(createLocateInDiagramsAction(annotation));
        menu.add(new Separator());
        menu.add(createDeleteAnnotationAction(annotation));
    }

    /**
     * Add actions for TransferObjectView (View/Edit Page).
     */
    private void addPageActions(IMenuManager menu, TransferObjectView view) {
        menu.add(createOpenViewPageAction(view));

        // Sibling page navigation
        TransferObjectType trObj = getOwningTransferObjectType(view);
        if (trObj != null) {
            menu.add(createOpenSiblingFormPageAction(trObj));
            menu.add(createOpenSiblingTablePageAction(trObj));
        }

        menu.add(new Separator());
        addContainerSubmenus(menu, view);
    }

    /**
     * Add actions for TransferObjectForm (Form Page).
     */
    private void addPageActions(IMenuManager menu, TransferObjectForm form) {
        menu.add(createOpenFormPageAction(form));

        // Sibling page navigation
        TransferObjectType trObj = getOwningTransferObjectType(form);
        if (trObj != null) {
            menu.add(createOpenSiblingViewPageAction(trObj));
            menu.add(createOpenSiblingTablePageAction(trObj));
        }

        menu.add(new Separator());
        addContainerSubmenus(menu, form);
    }

    /**
     * Add actions for TransferObjectTable (Table Page).
     */
    private void addPageActions(IMenuManager menu, TransferObjectTable table) {
        menu.add(createOpenTablePageAction(table));

        // Sibling page navigation
        TransferObjectType trObj = getOwningTransferObjectType(table);
        if (trObj != null) {
            menu.add(createOpenSiblingViewPageAction(trObj));
            menu.add(createOpenSiblingFormPageAction(trObj));
        }
    }

    /**
     * Add actions for virtual folder nodes.
     */
    private void addVirtualFolderActions(
        IMenuManager menu,
        VirtualFolderNode folder
    ) {
        Object parent = folder.getParentObject();

        switch (folder.getFolderType()) {
            case ATTRIBUTES:
                if (parent instanceof Class) {
                    menu.add(createAddAttributeAction((Class) parent));
                }
                break;
            case RELATIONS:
                if (parent instanceof Class) {
                    menu.add(createAddOneWayRelationAction((Class) parent));
                    menu.add(
                        createAddBidirectionalRelationAction((Class) parent)
                    );
                }
                break;
            case OPERATIONS:
                if (parent instanceof Class) {
                    menu.add(createAddOperationAction((Class) parent));
                }
                break;
            case COLUMNS:
                if (parent instanceof Tabular) {
                    menu.add(createAddColumnAction((Tabular) parent));
                    menu.add(createAddRelationColumnAction((Tabular) parent));
                }
                break;
            case FILTERS:
                if (parent instanceof Tabular) {
                    menu.add(createAddFilterAction((Tabular) parent));
                }
                break;
            case TABLE_ACTIONS:
                if (parent instanceof Tabular) {
                    menu.add(createAddTableActionAction((Tabular) parent));
                    menu.add(createAddTableBulkActionAction((Tabular) parent));
                }
                break;
            case ROW_ACTIONS:
                if (parent instanceof Tabular) {
                    menu.add(createAddRowActionAction((Tabular) parent));
                }
                break;
        }
    }

    /**
     * Add delete action for tabular child elements (columns, filters, operations).
     */
    private void addTabularChildActions(IMenuManager menu, EObject element) {
        String label;
        if (element instanceof Column) {
            label = "Column";
        } else if (element instanceof DataFilter) {
            label = "Filter";
        } else if (element instanceof TableOperation) {
            label = "Action";
        } else {
            label = "Element";
        }
        Action action = new Action("Delete " + label) {
            @Override
            public void run() {
                String name =
                    element instanceof
                        hu.blackbelt.judo.meta.esm.namespace.NamedElement
                        ? (
                              (hu.blackbelt.judo.meta.esm.namespace.NamedElement) element
                          ).getName()
                        : label;
                if (confirmDelete(name, label)) {
                    executeInTransaction(element, () -> {
                        EcoreUtil.delete(element, true);
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_DELETE));
        menu.add(action);
    }

    /**
     * Add delete action for feature elements.
     */
    private void addFeatureActions(IMenuManager menu, EObject feature) {
        if (feature instanceof DataMember) {
            menu.add(createDeleteAttributeAction((DataMember) feature));
        } else if (feature instanceof RelationFeature) {
            menu.add(createDeleteRelationAction((RelationFeature) feature));
        } else if (feature instanceof Operation) {
            menu.add(createDeleteOperationAction((Operation) feature));
        } else if (feature instanceof EnumerationMember) {
            menu.add(createDeleteEnumMemberAction((EnumerationMember) feature));
        }
    }

    // ========== Locate in Diagrams ==========

    private Action createLocateInDiagramsAction(EObject element) {
        Action action = new Action("Locate in Diagrams...") {
            @Override
            public void run() {
                locateInDiagrams(element);
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_LOCATE));
        return action;
    }

    private void locateInDiagrams(EObject element) {
        List<DRepresentation> diagrams = getContainingDiagrams(element);

        if (diagrams.isEmpty()) {
            showMessage("No diagrams contain this element.");
            return;
        }

        if (diagrams.size() == 1) {
            openDiagram(diagrams.get(0), element);
            return;
        }

        // Show selection dialog for multiple diagrams
        Shell shell = Display.getDefault().getActiveShell();
        ElementListSelectionDialog dialog = new ElementListSelectionDialog(
            shell,
            new LabelProvider() {
                @Override
                public String getText(Object element) {
                    if (element instanceof DRepresentation) {
                        return ((DRepresentation) element).getName();
                    }
                    return super.getText(element);
                }
            }
        );
        dialog.setTitle("Locate in Diagrams");
        dialog.setMessage("Select a diagram to open:");
        dialog.setElements(diagrams.toArray());

        if (dialog.open() == Window.OK) {
            Object result = dialog.getFirstResult();
            if (result instanceof DRepresentation) {
                openDiagram((DRepresentation) result, element);
            }
        }
    }

    /**
     * Gets all diagrams containing the given element, sorted with Datamodel diagrams first.
     */
    private List<DRepresentation> getContainingDiagrams(EObject element) {
        Session session = SessionManager.INSTANCE.getSession(element);
        if (session == null) {
            return new ArrayList<>();
        }

        Collection<DRepresentationDescriptor> descriptors =
            DialectManager.INSTANCE.getAllRepresentationDescriptors(session);

        return descriptors
            .stream()
            .map(DRepresentationDescriptor::getRepresentation)
            .filter(r -> r != null)
            .filter(r -> containsElement(r, element))
            .sorted(
                Comparator.comparing((DRepresentation r) ->
                    !isDatamodelDiagram(r)
                ).thenComparing(DRepresentation::getName)
            )
            .collect(Collectors.toList());
    }

    /**
     * Checks if a diagram contains the given element.
     */
    private boolean containsElement(
        DRepresentation representation,
        EObject element
    ) {
        if (!(representation instanceof DSemanticDiagram)) {
            return false;
        }
        DSemanticDiagram diagram = (DSemanticDiagram) representation;

        // Check if the element is the diagram's target
        if (diagram.getTarget() == element) {
            return true;
        }

        // Check diagram elements
        return diagram
            .getDiagramElements()
            .stream()
            .anyMatch(de -> de.getTarget() == element);
    }

    /**
     * Checks if a representation is a Datamodel diagram (higher priority in sorting).
     */
    private boolean isDatamodelDiagram(DRepresentation representation) {
        if (representation instanceof DSemanticDiagram) {
            DSemanticDiagram diagram = (DSemanticDiagram) representation;
            String descName =
                diagram.getDescription() != null
                    ? diagram.getDescription().getName()
                    : "";
            return (
                descName.contains("Datamodel") || descName.contains("DataModel")
            );
        }
        return false;
    }

    private void openDiagram(DRepresentation diagram, EObject element) {
        Session session = SessionManager.INSTANCE.getSession(element);
        if (session != null) {
            DialectUIManager.INSTANCE.openEditor(
                session,
                diagram,
                new NullProgressMonitor()
            );
        }
    }

    // ========== Open Menu Editor ==========

    private Action createOpenMenuEditorAction(ActorType actor) {
        Action action = new Action("Open Menu Editor") {
            @Override
            public void run() {
                openMenuEditor(actor);
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_MENU));
        return action;
    }

    private void openMenuEditor(ActorType actor) {
        Session session = SessionManager.INSTANCE.getSession(actor);
        if (session == null) {
            showError("No active session found.");
            return;
        }

        Optional<DRepresentation> menuRepresentation =
            DialectManager.INSTANCE.getRepresentations(actor, session)
                .stream()
                .filter(r -> {
                    String descName =
                        DialectManager.INSTANCE.getDescription(r) != null
                            ? DialectManager.INSTANCE.getDescription(
                                  r
                              ).getName()
                            : "";
                    return descName.equals("MenuTable");
                })
                .findFirst();

        if (menuRepresentation.isPresent()) {
            DialectUIManager.INSTANCE.openEditor(
                session,
                menuRepresentation.get(),
                new NullProgressMonitor()
            );
        } else {
            showMessage("No menu editor found for this actor.");
        }
    }

    // ========== Open Page Actions ==========

    private Action createOpenViewPageAction(TransferObjectView view) {
        Action action = new Action("Open") {
            @Override
            public void run() {
                Services.navigateToViewTree(view);
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ADD_TO_VIEW));
        return action;
    }

    private Action createOpenFormPageAction(TransferObjectForm form) {
        Action action = new Action("Open") {
            @Override
            public void run() {
                Services.navigateToFormTree(form);
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ADD_TO_VIEW));
        return action;
    }

    private Action createOpenTablePageAction(TransferObjectTable table) {
        Action action = new Action("Open") {
            @Override
            public void run() {
                Services.navigateToTableTree(table);
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ADD_TO_VIEW));
        return action;
    }

    // ========== Open Page Actions from TransferObjectType ==========

    private Action createOpenViewPageFromTypeAction(TransferObjectType trObj) {
        Action action = new Action("View/Edit Page") {
            @Override
            public void run() {
                executeInTransaction(trObj, () -> {
                    // Ensure view exists
                    if (trObj.getView() == null) {
                        EsmUtils.fixTransferUi(trObj);
                    }
                    if (trObj.getView() != null) {
                        Services.navigateToViewTree(trObj.getView());
                    }
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ADD_TO_VIEW));
        return action;
    }

    private Action createOpenFormPageFromTypeAction(TransferObjectType trObj) {
        Action action = new Action("Form Page") {
            @Override
            public void run() {
                executeInTransaction(trObj, () -> {
                    // Ensure form exists
                    if (trObj.getForm() == null) {
                        EsmUtils.fixTransferUi(trObj);
                    }
                    if (trObj.getForm() != null) {
                        Services.navigateToFormTree(trObj.getForm());
                    }
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ADD_TO_VIEW));
        return action;
    }

    private Action createOpenTablePageFromTypeAction(TransferObjectType trObj) {
        Action action = new Action("Table Page") {
            @Override
            public void run() {
                executeInTransaction(trObj, () -> {
                    // Ensure table exists
                    if (trObj.getTable() == null) {
                        EsmUtils.fixTransferUi(trObj);
                    }
                    if (trObj.getTable() != null) {
                        Services.navigateToTableTree(trObj.getTable());
                    }
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ADD_TO_VIEW));
        return action;
    }

    // ========== Add Package ==========

    private Action createAddPackageAction(Namespace parent) {
        Action action = new Action("Package") {
            @Override
            public void run() {
                executeInTransaction(parent, () -> {
                    try {
                        hu.blackbelt.judo.meta.esm.namespace.Package newPackage =
                            NamespaceFactory.eINSTANCE.createPackage();
                        String baseName = "package";
                        String name = baseName;
                        int counter = 1;
                        while (hasElementWithName(parent, name)) {
                            name = baseName + counter++;
                        }
                        newPackage.setName(name);
                        parent.getElements().add(newPackage);
                        selectAndReveal(newPackage);
                    } catch (Exception e) {
                        showError(
                            "Failed to create package: " + e.getMessage()
                        );
                    }
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_PACKAGE));
        return action;
    }

    private boolean hasElementWithName(Namespace namespace, String name) {
        return namespace
            .getElements()
            .stream()
            .filter(e -> e instanceof NamedElement)
            .map(e -> (NamedElement) e)
            .anyMatch(e -> name.equalsIgnoreCase(e.getName()));
    }

    // ========== Add Entity ==========

    private Action createAddEntityAction(Namespace parent) {
        Action action = new Action("Entity") {
            @Override
            public void run() {
                executeInTransaction(parent, () -> {
                    try {
                        EntityType newEntity = Services.createEntity(parent);
                        selectAndReveal(newEntity);
                    } catch (Exception e) {
                        showError("Failed to create entity: " + e.getMessage());
                    }
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ENTITY));
        return action;
    }

    // ========== Add Transfer Object Type ==========

    private Action createAddTransferObjectTypeAction(Namespace parent) {
        Action action = new Action("Transfer Object") {
            @Override
            public void run() {
                executeInTransaction(parent, () -> {
                    try {
                        TransferObjectType newTrObj =
                            Services.createTransferObject(parent);
                        selectAndReveal(newTrObj);
                    } catch (Exception e) {
                        showError(
                            "Failed to create transfer object: " +
                                e.getMessage()
                        );
                    }
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_TRANSFER));
        return action;
    }

    // ========== Add Enumeration ==========

    private Action createAddEnumerationAction(Namespace parent) {
        Action action = new Action("Enumeration") {
            @Override
            public void run() {
                executeInTransaction(parent, () -> {
                    try {
                        EnumerationType newEnum =
                            TypeFactory.eINSTANCE.createEnumerationType();
                        String baseName = "enumeration";
                        String name = baseName;
                        int counter = 1;
                        while (hasElementWithName(parent, name)) {
                            name = baseName + counter++;
                        }
                        newEnum.setName(name);
                        parent.getElements().add(newEnum);
                        selectAndReveal(newEnum);
                    } catch (Exception e) {
                        showError(
                            "Failed to create enumeration: " + e.getMessage()
                        );
                    }
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ENUM));
        return action;
    }

    // ========== Add Attribute ==========

    private Action createAddAttributeAction(Class parentType) {
        Action action = new Action("Attribute") {
            @Override
            public void run() {
                executeInTransaction(parentType, () -> {
                    try {
                        DataMember newAttribute = EsmUtils.createAttribute(
                            (TransferObjectType) parentType
                        );
                        selectAndReveal(newAttribute);
                    } catch (Exception e) {
                        showError(
                            "Failed to create attribute: " + e.getMessage()
                        );
                    }
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ATTRIBUTE));
        return action;
    }

    // ========== Add Relations ==========

    private Action createAddOneWayRelationAction(Class parentType) {
        Action action = new Action("One-way Relation...") {
            @Override
            public void run() {
                Class target = selectTargetType(
                    parentType,
                    "Select Target Type",
                    "Select the target type for the one-way relation:"
                );
                if (target != null) {
                    executeInTransaction(parentType, () -> {
                        try {
                            OneWayRelationMember newRelation =
                                EsmUtils.createOneWayRelation(
                                    parentType,
                                    target
                                );
                            selectAndReveal(newRelation);
                        } catch (Exception e) {
                            showError(
                                "Failed to create one-way relation: " +
                                    e.getMessage()
                            );
                        }
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_RELATION));
        return action;
    }

    private Action createAddBidirectionalRelationAction(Class parentType) {
        Action action = new Action("Bidirectional Relation...") {
            @Override
            public void run() {
                Class target = selectTargetType(
                    parentType,
                    "Select Target Type",
                    "Select the target type for the bidirectional relation:"
                );
                if (target != null) {
                    executeInTransaction(parentType, () -> {
                        try {
                            TwoWayRelationMember newRelation =
                                EsmUtils.createTwoWayRelation(
                                    parentType,
                                    target
                                );
                            selectAndReveal(newRelation);
                        } catch (Exception e) {
                            showError(
                                "Failed to create bidirectional relation: " +
                                    e.getMessage()
                            );
                        }
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_RELATION_BIDIR));
        return action;
    }

    /**
     * Shows a dialog to select a target type for relations.
     */
    private Class selectTargetType(
        Class sourceType,
        String title,
        String message
    ) {
        Model model = EsmUtils.getModel(sourceType);
        if (model == null) {
            showMessage("No model found.");
            return null;
        }

        // Determine target type class based on source
        boolean selectEntity = sourceType instanceof EntityType;

        Shell shell = Display.getDefault().getActiveShell();
        ElementTreeSelectionDialog dialog = new ElementTreeSelectionDialog(
            shell,
            new LabelProvider() {
                @Override
                public String getText(Object obj) {
                    if (obj instanceof NamedElement) {
                        return ((NamedElement) obj).getName();
                    }
                    return super.getText(obj);
                }
            },
            new ITreeContentProvider() {
                @Override
                public Object[] getElements(Object inputElement) {
                    if (inputElement instanceof Model) {
                        return EsmUtils.getNamespaceElements(
                            (Model) inputElement
                        ).toArray();
                    }
                    return new Object[0];
                }

                @Override
                public Object[] getChildren(Object parentElement) {
                    return EsmUtils.getNamespaceElements(
                        (EObject) parentElement
                    ).toArray();
                }

                @Override
                public Object getParent(Object obj) {
                    if (obj instanceof EObject) {
                        return ((EObject) obj).eContainer();
                    }
                    return null;
                }

                @Override
                public boolean hasChildren(Object obj) {
                    return getChildren(obj).length > 0;
                }
            }
        );
        dialog.setTitle(title);
        dialog.setMessage(message);
        dialog.setInput(model);
        dialog.addFilter(
            new ViewerFilter() {
                @Override
                public boolean select(
                    Viewer viewer,
                    Object parentElement,
                    Object el
                ) {
                    if (el instanceof Namespace) {
                        return true; // Show namespaces for navigation
                    }
                    // Only show EntityTypes or TransferObjectTypes based on source
                    if (selectEntity) {
                        return el instanceof EntityType;
                    } else {
                        return el instanceof TransferObjectType;
                    }
                }
            }
        );

        if (dialog.open() == Window.OK) {
            Object result = dialog.getFirstResult();
            if (result instanceof Class) {
                return (Class) result;
            }
        }
        return null;
    }

    // ========== Add Operation ==========

    private Action createAddOperationAction(Class parentType) {
        Action action = new Action("Operation") {
            @Override
            public void run() {
                executeInTransaction(parentType, () -> {
                    try {
                        Operation newOperation = EsmUtils.createOperation(
                            (TransferObjectType) parentType,
                            parentType
                        );
                        selectAndReveal(newOperation);
                    } catch (Exception e) {
                        showError(
                            "Failed to create operation: " + e.getMessage()
                        );
                    }
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_OPERATION));
        return action;
    }

    // ========== Add Column ==========

    private Action createAddColumnAction(Tabular tabular) {
        Action action = new Action("Column...") {
            @Override
            public void run() {
                List<DataFeature> attributes = selectAttributes(
                    tabular,
                    "Add Column",
                    "Select attributes to add as columns:"
                );
                if (attributes != null && !attributes.isEmpty()) {
                    executeInTransaction((EObject) tabular, () -> {
                        try {
                            DataColumn lastColumn = null;
                            for (DataFeature attr : attributes) {
                                lastColumn = EsmUtils.addDataColumn(
                                    tabular,
                                    attr
                                );
                            }
                            if (lastColumn != null) {
                                selectAndReveal(lastColumn);
                            }
                        } catch (Exception e) {
                            showError(
                                "Failed to create column: " + e.getMessage()
                            );
                        }
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ATTRIBUTE));
        return action;
    }

    // ========== Add Relation Column ==========

    private Action createAddRelationColumnAction(Tabular tabular) {
        Action action = new Action("Relation column...") {
            @Override
            public void run() {
                List<RelationFeature> candidates = selectRelations(
                    tabular,
                    "Add Relation Column",
                    "Select aggregated/composition relations to add as columns:"
                );
                if (candidates != null && !candidates.isEmpty()) {
                    executeInTransaction((EObject) tabular, () -> {
                        try {
                            RelationColumn lastColumn = null;
                            for (RelationFeature rel : candidates) {
                                lastColumn = EsmUtils.addRelationColumn(
                                    tabular,
                                    rel
                                );
                            }
                            if (lastColumn != null) {
                                selectAndReveal(lastColumn);
                            }
                        } catch (Exception e) {
                            showError(
                                "Failed to create relation column: " +
                                    e.getMessage()
                            );
                        }
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_COLUMN));
        return action;
    }

    /**
     * Shows a dialog to select aggregated/composition collection relations for relation columns.
     */
    private List<RelationFeature> selectRelations(
        Tabular tabular,
        String title,
        String message
    ) {
        TransferObjectType columnsOwner = tabular.getColumnsOwner();
        if (columnsOwner == null) {
            showMessage("Cannot determine column source type.");
            return null;
        }

        List<RelationFeature> candidates = EsmUtils
            .getAllRelationFeatures(columnsOwner)
            .stream()
            .filter(r -> r instanceof OneWayRelationMember)
            .filter(r -> {
                OneWayRelationMember owrm = (OneWayRelationMember) r;
                return owrm.isComposition() ||
                    owrm.getRelationKind() == RelationKind.AGGREGATION;
            })
            .filter(r -> r.getUpper() != 1)
            .filter(r ->
                tabular
                    .getColumns()
                    .stream()
                    .filter(c -> c instanceof RelationColumn)
                    .map(c -> ((RelationColumn) c).getRelationFeature())
                    .filter(ref -> ref != null)
                    .noneMatch(ref -> ref.getMember() == r)
            )
            .collect(Collectors.toList());

        if (candidates.isEmpty()) {
            showMessage(
                "No available aggregated/composition collection relations found."
            );
            return null;
        }

        Shell shell = Display.getDefault().getActiveShell();
        ElementListSelectionDialog dialog = new ElementListSelectionDialog(
            shell,
            new LabelProvider() {
                @Override
                public String getText(Object element) {
                    if (element instanceof NamedElement) {
                        return ((NamedElement) element).getName();
                    }
                    return super.getText(element);
                }
            }
        );
        dialog.setTitle(title);
        dialog.setMessage(message);
        dialog.setMultipleSelection(true);
        dialog.setElements(candidates.toArray());

        if (dialog.open() == Window.OK) {
            List<RelationFeature> result = new ArrayList<>();
            for (Object obj : dialog.getResult()) {
                result.add((RelationFeature) obj);
            }
            return result;
        }
        return null;
    }

    // ========== Add Filter ==========

    private Action createAddFilterAction(Tabular tabular) {
        Action action = new Action("Filter...") {
            @Override
            public void run() {
                List<DataFeature> attributes = selectAttributes(
                    tabular,
                    "Add Filter",
                    "Select attributes to add as filters:"
                );
                if (attributes != null && !attributes.isEmpty()) {
                    executeInTransaction((EObject) tabular, () -> {
                        try {
                            DataFilter lastFilter = null;
                            for (DataFeature attr : attributes) {
                                lastFilter = EsmUtils.addDataFilter(
                                    tabular,
                                    attr
                                );
                            }
                            if (lastFilter != null) {
                                selectAndReveal(lastFilter);
                            }
                        } catch (Exception e) {
                            showError(
                                "Failed to create filter: " + e.getMessage()
                            );
                        }
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ATTRIBUTE));
        return action;
    }

    // ========== Add Table Action ==========

    private Action createAddTableActionAction(Tabular tabular) {
        Action action = new Action("Action...") {
            @Override
            public void run() {
                List<Operation> operations = selectOperations(
                    tabular,
                    EsmUtils.availableOperationsForTable(tabular),
                    "Add Table Action",
                    "Select operations to add as table actions:"
                );
                if (operations != null && !operations.isEmpty()) {
                    executeInTransaction((EObject) tabular, () -> {
                        try {
                            TableOperation lastOp = null;
                            for (Operation op : operations) {
                                lastOp =
                                    EsmUtils.addOperationFormToTableActions(
                                        tabular,
                                        op,
                                        false
                                    );
                            }
                            if (lastOp != null) {
                                selectAndReveal(lastOp);
                            }
                        } catch (Exception e) {
                            showError(
                                "Failed to create table action: " +
                                    e.getMessage()
                            );
                        }
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_OPERATION));
        return action;
    }

    private Action createAddTableBulkActionAction(Tabular tabular) {
        Action action = new Action("Bulk Action...") {
            @Override
            public void run() {
                List<Operation> operations = selectOperations(
                    tabular,
                    EsmUtils.availableBulkOperationsForTable(tabular),
                    "Add Bulk Table Action",
                    "Select operations to add as bulk table actions:"
                );
                if (operations != null && !operations.isEmpty()) {
                    executeInTransaction((EObject) tabular, () -> {
                        try {
                            TableOperation lastOp = null;
                            for (Operation op : operations) {
                                lastOp =
                                    EsmUtils.addOperationFormToTableActions(
                                        tabular,
                                        op,
                                        true
                                    );
                            }
                            if (lastOp != null) {
                                selectAndReveal(lastOp);
                            }
                        } catch (Exception e) {
                            showError(
                                "Failed to create bulk table action: " +
                                    e.getMessage()
                            );
                        }
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_OPERATION));
        return action;
    }

    // ========== Add Row Action ==========

    private Action createAddRowActionAction(Tabular tabular) {
        Action action = new Action("Row Action...") {
            @Override
            public void run() {
                List<Operation> operations = selectOperations(
                    tabular,
                    EsmUtils.availableOperationsForTableRow(tabular),
                    "Add Row Action",
                    "Select operations to add as row actions:"
                );
                if (operations != null && !operations.isEmpty()) {
                    executeInTransaction((EObject) tabular, () -> {
                        try {
                            TableOperation lastOp = null;
                            for (Operation op : operations) {
                                lastOp =
                                    EsmUtils.addOperationFormToTableRowActions(
                                        tabular,
                                        op
                                    );
                            }
                            if (lastOp != null) {
                                selectAndReveal(lastOp);
                            }
                        } catch (Exception e) {
                            showError(
                                "Failed to create row action: " + e.getMessage()
                            );
                        }
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_OPERATION));
        return action;
    }

    /**
     * Shows a dialog to select attributes for columns/filters.
     */
    private List<DataFeature> selectAttributes(
        Tabular tabular,
        String title,
        String message
    ) {
        List<DataFeature> candidates = EsmUtils.getTabularSelectableAttributes(
            tabular
        );

        if (candidates.isEmpty()) {
            showMessage("No available attributes found.");
            return null;
        }

        Shell shell = Display.getDefault().getActiveShell();
        ElementListSelectionDialog dialog = new ElementListSelectionDialog(
            shell,
            new LabelProvider() {
                @Override
                public String getText(Object element) {
                    if (element instanceof NamedElement) {
                        return ((NamedElement) element).getName();
                    }
                    return super.getText(element);
                }
            }
        );
        dialog.setTitle(title);
        dialog.setMessage(message);
        dialog.setMultipleSelection(true);
        dialog.setElements(candidates.toArray());

        if (dialog.open() == Window.OK) {
            List<DataFeature> result = new ArrayList<>();
            for (Object obj : dialog.getResult()) {
                result.add((DataFeature) obj);
            }
            return result;
        }
        return null;
    }

    /**
     * Shows a dialog to select operations for table/row actions.
     */
    private List<Operation> selectOperations(
        Tabular tabular,
        List<Operation> candidates,
        String title,
        String message
    ) {
        if (candidates.isEmpty()) {
            showMessage("No available operations found.");
            return null;
        }

        Shell shell = Display.getDefault().getActiveShell();
        ElementListSelectionDialog dialog = new ElementListSelectionDialog(
            shell,
            new LabelProvider() {
                @Override
                public String getText(Object element) {
                    if (element instanceof Operation) {
                        Operation op = (Operation) element;
                        return op.getName() + "()";
                    }
                    return super.getText(element);
                }
            }
        );
        dialog.setTitle(title);
        dialog.setMessage(message);
        dialog.setMultipleSelection(true);
        dialog.setElements(candidates.toArray());

        if (dialog.open() == Window.OK) {
            List<Operation> result = new ArrayList<>();
            for (Object obj : dialog.getResult()) {
                result.add((Operation) obj);
            }
            return result;
        }
        return null;
    }

    // ========== Add Enum Member ==========

    private Action createAddEnumMemberAction(EnumerationType enumType) {
        Action action = new Action("Enum Member") {
            @Override
            public void run() {
                executeInTransaction(enumType, () -> {
                    try {
                        EnumerationMember newMember =
                            TypeFactory.eINSTANCE.createEnumerationMember();
                        String baseName = "member";
                        String name = baseName;
                        int counter = 1;
                        while (hasMemberWithName(enumType, name)) {
                            name = baseName + counter++;
                        }
                        newMember.setName(name);
                        newMember.setOrdinal(enumType.getMembers().size());
                        enumType.getMembers().add(newMember);
                        selectAndReveal(newMember);
                    } catch (Exception e) {
                        showError(
                            "Failed to create enum member: " + e.getMessage()
                        );
                    }
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ENUM));
        return action;
    }

    private boolean hasMemberWithName(EnumerationType enumType, String name) {
        return enumType
            .getMembers()
            .stream()
            .anyMatch(m -> name.equalsIgnoreCase(m.getName()));
    }

    // ========== Delete Actions ==========

    private Action createDeleteTypeAction(Class type) {
        String typeName =
            type instanceof EntityType ? "Entity" : "Transfer Object";
        Action action = new Action("Delete " + typeName) {
            @Override
            public void run() {
                if (confirmDelete(type.getName(), typeName)) {
                    executeInTransaction(type, () -> {
                        EsmUtils.deleteClass(type);
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_DELETE));
        return action;
    }

    private Action createDeleteEnumAction(EnumerationType enumType) {
        Action action = new Action("Delete Enumeration") {
            @Override
            public void run() {
                if (confirmDelete(enumType.getName(), "Enumeration")) {
                    executeInTransaction(enumType, () -> {
                        EcoreUtil.delete(enumType, true);
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_DELETE));
        return action;
    }

    private Action createDeleteAnnotationAction(Annotation annotation) {
        Action action = new Action("Delete Annotation") {
            @Override
            public void run() {
                if (confirmDelete(annotation.getName(), "Annotation")) {
                    executeInTransaction(annotation, () -> {
                        EcoreUtil.delete(annotation, true);
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_DELETE));
        return action;
    }

    private Action createDeletePackageAction(
        hu.blackbelt.judo.meta.esm.namespace.Package pkg
    ) {
        Action action = new Action("Delete Package") {
            @Override
            public void run() {
                if (confirmDelete(pkg.getName(), "Package")) {
                    executeInTransaction(pkg, () -> {
                        EsmUtils.deletePackage(pkg);
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_DELETE));
        return action;
    }

    private Action createDeleteActorAction(ActorType actor) {
        Action action = new Action("Delete Actor") {
            @Override
            public void run() {
                if (confirmDelete(actor.getName(), "Actor")) {
                    executeInTransaction(actor, () -> {
                        EcoreUtil.delete(actor, true);
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_DELETE));
        return action;
    }

    private Action createDeleteAttributeAction(DataMember attribute) {
        Action action = new Action("Delete Attribute") {
            @Override
            public void run() {
                if (confirmDelete(attribute.getName(), "Attribute")) {
                    executeInTransaction(attribute, () -> {
                        EsmUtils.deleteAttribute(attribute);
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_DELETE));
        return action;
    }

    private Action createDeleteRelationAction(RelationFeature relation) {
        Action action = new Action("Delete Relation") {
            @Override
            public void run() {
                if (confirmDelete(relation.getName(), "Relation")) {
                    executeInTransaction(relation, () -> {
                        EsmUtils.deleteRelation(relation);
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_DELETE));
        return action;
    }

    private Action createDeleteOperationAction(Operation operation) {
        Action action = new Action("Delete Operation") {
            @Override
            public void run() {
                if (confirmDelete(operation.getName(), "Operation")) {
                    executeInTransaction(operation, () -> {
                        EsmUtils.deleteOperation(operation);
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_DELETE));
        return action;
    }

    private Action createDeleteEnumMemberAction(EnumerationMember member) {
        Action action = new Action("Delete Enum Member") {
            @Override
            public void run() {
                if (confirmDelete(member.getName(), "Enum Member")) {
                    executeInTransaction(member, () -> {
                        EcoreUtil.delete(member, true);
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_DELETE));
        return action;
    }

    // ========== Move Element ==========

    private Action createMoveElementAction(Class type) {
        Action action = new Action("Move element...") {
            @Override
            public void run() {
                Namespace targetNamespace = selectTargetNamespace(
                    type,
                    "Move Element",
                    "Select the target namespace:"
                );
                if (targetNamespace != null) {
                    executeInTransaction(type, () -> {
                        EsmUtils.setNamespace(
                            (NamespaceElement) type,
                            targetNamespace
                        );
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_MOVE));
        return action;
    }

    /**
     * Shows a dialog to select a target namespace for moving elements.
     */
    private Namespace selectTargetNamespace(
        EObject element,
        String title,
        String message
    ) {
        Model model = EsmUtils.getModel(element);
        if (model == null) {
            showMessage("No model found.");
            return null;
        }

        Shell shell = Display.getDefault().getActiveShell();
        ElementTreeSelectionDialog dialog = new ElementTreeSelectionDialog(
            shell,
            new LabelProvider() {
                @Override
                public String getText(Object obj) {
                    if (obj instanceof NamedElement) {
                        return ((NamedElement) obj).getName();
                    }
                    return super.getText(obj);
                }
            },
            new ITreeContentProvider() {
                @Override
                public Object[] getElements(Object inputElement) {
                    if (inputElement instanceof Model) {
                        return EsmUtils.getNamespaceElements(
                            (Model) inputElement
                        ).toArray();
                    }
                    return new Object[0];
                }

                @Override
                public Object[] getChildren(Object parentElement) {
                    return EsmUtils.getNamespaceElements(
                        (EObject) parentElement
                    ).toArray();
                }

                @Override
                public Object getParent(Object obj) {
                    if (obj instanceof EObject) {
                        return ((EObject) obj).eContainer();
                    }
                    return null;
                }

                @Override
                public boolean hasChildren(Object obj) {
                    return getChildren(obj).length > 0;
                }
            }
        );
        dialog.setTitle(title);
        dialog.setMessage(message);
        dialog.setInput(model);
        dialog.addFilter(
            new ViewerFilter() {
                @Override
                public boolean select(
                    Viewer viewer,
                    Object parentElement,
                    Object el
                ) {
                    // Only allow selecting Namespaces, exclude self and ancestors
                    if (el instanceof Namespace) {
                        return (
                            !EcoreUtil.isAncestor(element, (EObject) el) &&
                            el != element
                        );
                    }
                    return true; // Show non-namespace nodes for tree navigation
                }
            }
        );

        if (dialog.open() == Window.OK) {
            Object result = dialog.getFirstResult();
            if (result instanceof Namespace) {
                return (Namespace) result;
            }
        }
        return null;
    }

    // ========== Sort Features ==========

    private Action createSortFeaturesAction(Class type) {
        Action action = new Action(
            "Sort attributes, relations and operations"
        ) {
            @Override
            public void run() {
                executeInTransaction(type, () -> {
                    EsmUtils.sortClassFeatures(type);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_SORT));
        return action;
    }

    // ========== Add Transfer Object (for EntityType) ==========

    private Action createAddTransferObjectAction(EntityType entity) {
        Action action = new Action("Add transfer object") {
            @Override
            public void run() {
                executeInTransaction(entity, () -> {
                    try {
                        // Get the entity's namespace as default location
                        Namespace namespace = (Namespace) entity.eContainer();
                        Services.addTransferObjectType(entity, namespace);
                    } catch (Exception e) {
                        showError(
                            "Failed to create transfer object: " +
                                e.getMessage()
                        );
                    }
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_TRANSFER));
        return action;
    }

    // ========== Add Features to Representations (for TransferObjectType) ==========

    private Action createAddFeaturesToRepresentationsAction(
        TransferObjectType trObj
    ) {
        Action action = new Action("Add features to representations") {
            @Override
            public void run() {
                executeInTransaction(trObj, () -> {
                    EsmUtils.addFeaturesToRepresentations(trObj);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ADD_TO_VIEW));
        return action;
    }

    // ========== Show Entities Submenu Actions (for EntityType) ==========

    private Action createShowAllRelatedEntitiesAction(EntityType entity) {
        Action action = new Action("Show all related entities") {
            @Override
            public void run() {
                showRelatedEntities(entity);
            }
        };
        return action;
    }

    private void showRelatedEntities(EntityType entity) {
        List<EntityType> relatedEntities = new ArrayList<>();

        // Get entities from relations (targets)
        entity
            .getRelations()
            .forEach(rel -> {
                if (rel.getTarget() instanceof EntityType) {
                    relatedEntities.add((EntityType) rel.getTarget());
                }
            });

        // Get entities that have relations pointing to this entity
        Session session = SessionManager.INSTANCE.getSession(entity);
        if (session != null) {
            for (org.eclipse.emf.ecore.resource.Resource resource : session.getSemanticResources()) {
                resource
                    .getAllContents()
                    .forEachRemaining(obj -> {
                        if (obj instanceof RelationFeature) {
                            RelationFeature rel = (RelationFeature) obj;
                            if (
                                rel.getTarget() == entity &&
                                rel.eContainer() instanceof EntityType
                            ) {
                                relatedEntities.add(
                                    (EntityType) rel.eContainer()
                                );
                            }
                        }
                    });
            }
        }

        if (relatedEntities.isEmpty()) {
            showMessage("No related entities found.");
            return;
        }

        openDiagramWithElements(entity, relatedEntities, "diagramEntity");
    }

    private Action createShowAllSupertypesAction(EntityType entity) {
        Action action = new Action("Show all supertypes") {
            @Override
            public void run() {
                List<EntityType> supertypes = entity
                    .getSuperClasses()
                    .stream()
                    .filter(c -> c instanceof EntityType)
                    .map(c -> (EntityType) c)
                    .collect(Collectors.toList());

                if (supertypes.isEmpty()) {
                    showMessage("No supertypes found.");
                    return;
                }

                openDiagramWithElements(entity, supertypes, "diagramEntity");
            }
        };
        return action;
    }

    private Action createShowAllSubtypesAction(EntityType entity) {
        Action action = new Action("Show all subtypes") {
            @Override
            public void run() {
                List<EntityType> subtypes = new ArrayList<>();

                Session session = SessionManager.INSTANCE.getSession(entity);
                if (session != null) {
                    for (org.eclipse.emf.ecore.resource.Resource resource : session.getSemanticResources()) {
                        resource
                            .getAllContents()
                            .forEachRemaining(obj -> {
                                if (obj instanceof Generalization) {
                                    Generalization gen = (Generalization) obj;
                                    if (
                                        gen.getTarget() == entity &&
                                        gen.eContainer() instanceof EntityType
                                    ) {
                                        subtypes.add(
                                            (EntityType) gen.eContainer()
                                        );
                                    }
                                }
                            });
                    }
                }

                if (subtypes.isEmpty()) {
                    showMessage("No subtypes found.");
                    return;
                }

                openDiagramWithElements(entity, subtypes, "diagramEntity");
            }
        };
        return action;
    }

    private Action createShowMappingTransferObjectsAction(EntityType entity) {
        Action action = new Action("Show mapping transfer objects") {
            @Override
            public void run() {
                List<TransferObjectType> mappedTrObjs = new ArrayList<>();

                Session session = SessionManager.INSTANCE.getSession(entity);
                if (session != null) {
                    for (org.eclipse.emf.ecore.resource.Resource resource : session.getSemanticResources()) {
                        resource
                            .getAllContents()
                            .forEachRemaining(obj -> {
                                if (obj instanceof Mapping) {
                                    Mapping mapping = (Mapping) obj;
                                    if (
                                        mapping.getTarget() == entity &&
                                        mapping.eContainer() instanceof
                                            TransferObjectType
                                    ) {
                                        mappedTrObjs.add(
                                            (TransferObjectType) mapping.eContainer()
                                        );
                                    }
                                }
                            });
                    }
                }

                if (mappedTrObjs.isEmpty()) {
                    showMessage("No mapping transfer objects found.");
                    return;
                }

                openDiagramWithElements(entity, mappedTrObjs, "diagramEntity");
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_TRANSFER));
        return action;
    }

    // ========== Show Transfer Objects Submenu Actions (for TransferObjectType) ==========

    private Action createShowAllRelatedTransferObjectsAction(
        TransferObjectType trObj
    ) {
        Action action = new Action("Show all related transfer objects") {
            @Override
            public void run() {
                showRelatedTransferObjects(trObj);
            }
        };
        return action;
    }

    private void showRelatedTransferObjects(TransferObjectType trObj) {
        List<TransferObjectType> relatedTrObjs = new ArrayList<>();

        // Get transfer objects from relations (targets)
        trObj
            .getRelations()
            .forEach(rel -> {
                if (rel.getTarget() instanceof TransferObjectType) {
                    relatedTrObjs.add((TransferObjectType) rel.getTarget());
                }
            });

        // Get transfer objects that have relations pointing to this one
        Session session = SessionManager.INSTANCE.getSession(trObj);
        if (session != null) {
            for (org.eclipse.emf.ecore.resource.Resource resource : session.getSemanticResources()) {
                resource
                    .getAllContents()
                    .forEachRemaining(obj -> {
                        if (obj instanceof RelationFeature) {
                            RelationFeature rel = (RelationFeature) obj;
                            if (
                                rel.getTarget() == trObj &&
                                rel.eContainer() instanceof TransferObjectType
                            ) {
                                relatedTrObjs.add(
                                    (TransferObjectType) rel.eContainer()
                                );
                            }
                        }
                    });
            }
        }

        if (relatedTrObjs.isEmpty()) {
            showMessage("No related transfer objects found.");
            return;
        }

        openDiagramWithElements(trObj, relatedTrObjs, "diagramEntity");
    }

    private Action createShowAllTransferSupertypesAction(
        TransferObjectType trObj
    ) {
        Action action = new Action("Show all supertypes") {
            @Override
            public void run() {
                List<TransferObjectType> supertypes = trObj
                    .getSuperClasses()
                    .stream()
                    .filter(c -> c instanceof TransferObjectType)
                    .map(c -> (TransferObjectType) c)
                    .collect(Collectors.toList());

                if (supertypes.isEmpty()) {
                    showMessage("No supertypes found.");
                    return;
                }

                openDiagramWithElements(trObj, supertypes, "diagramEntity");
            }
        };
        return action;
    }

    private Action createShowAllTransferSubtypesAction(
        TransferObjectType trObj
    ) {
        Action action = new Action("Show all subtypes") {
            @Override
            public void run() {
                List<TransferObjectType> subtypes = new ArrayList<>();

                Session session = SessionManager.INSTANCE.getSession(trObj);
                if (session != null) {
                    for (org.eclipse.emf.ecore.resource.Resource resource : session.getSemanticResources()) {
                        resource
                            .getAllContents()
                            .forEachRemaining(obj -> {
                                if (obj instanceof Generalization) {
                                    Generalization gen = (Generalization) obj;
                                    if (
                                        gen.getTarget() == trObj &&
                                        gen.eContainer() instanceof
                                            TransferObjectType
                                    ) {
                                        subtypes.add(
                                            (TransferObjectType) gen.eContainer()
                                        );
                                    }
                                }
                            });
                    }
                }

                if (subtypes.isEmpty()) {
                    showMessage("No subtypes found.");
                    return;
                }

                openDiagramWithElements(trObj, subtypes, "diagramEntity");
            }
        };
        return action;
    }

    private Action createShowMappedEntityAction(TransferObjectType trObj) {
        Action action = new Action("Show mapped entity") {
            @Override
            public void run() {
                if (
                    trObj.getMapping() == null ||
                    trObj.getMapping().getTarget() == null
                ) {
                    showMessage(
                        "This transfer object is not mapped to any entity."
                    );
                    return;
                }

                Class mappedTarget = trObj.getMapping().getTarget();
                if (!(mappedTarget instanceof EntityType)) {
                    showMessage("The mapping target is not an EntityType.");
                    return;
                }
                EntityType mappedEntity = (EntityType) mappedTarget;
                List<EntityType> entities = new ArrayList<>();
                entities.add(mappedEntity);
                openDiagramWithElements(trObj, entities, "diagramEntity");
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ENTITY));
        return action;
    }

    // ========== Helper for opening diagram with elements ==========

    /**
     * Opens a diagram and shows the specified elements.
     * This simulates the Sirius "Show" functionality by locating diagrams containing these elements.
     */
    private void openDiagramWithElements(
        EObject context,
        List<? extends EObject> elements,
        String diagramName
    ) {
        Session session = SessionManager.INSTANCE.getSession(context);
        if (session == null) {
            showError("No active session found.");
            return;
        }

        // Find diagrams that contain any of the elements
        List<DRepresentation> candidateDiagrams = new ArrayList<>();
        Collection<DRepresentationDescriptor> descriptors =
            DialectManager.INSTANCE.getAllRepresentationDescriptors(session);

        for (DRepresentationDescriptor descriptor : descriptors) {
            DRepresentation representation = descriptor.getRepresentation();
            if (representation instanceof DSemanticDiagram) {
                DSemanticDiagram diagram = (DSemanticDiagram) representation;
                // Check if this is the right type of diagram
                String descName =
                    diagram.getDescription() != null
                        ? diagram.getDescription().getName()
                        : "";
                if (
                    descName.contains("Entity") ||
                    descName.contains("Datamodel")
                ) {
                    // Check if context element is in this diagram
                    if (containsElement(representation, context)) {
                        candidateDiagrams.add(representation);
                    }
                }
            }
        }

        if (candidateDiagrams.isEmpty()) {
            showMessage(
                "No suitable diagram found containing the selected element.\nPlease open a Datamodel diagram first."
            );
            return;
        }

        // If there's only one diagram, use it; otherwise let user choose
        DRepresentation targetDiagram;
        if (candidateDiagrams.size() == 1) {
            targetDiagram = candidateDiagrams.get(0);
        } else {
            Shell shell = Display.getDefault().getActiveShell();
            ElementListSelectionDialog dialog = new ElementListSelectionDialog(
                shell,
                new LabelProvider() {
                    @Override
                    public String getText(Object element) {
                        if (element instanceof DRepresentation) {
                            return ((DRepresentation) element).getName();
                        }
                        return super.getText(element);
                    }
                }
            );
            dialog.setTitle("Select Diagram");
            dialog.setMessage("Select a diagram to show the related elements:");
            dialog.setElements(candidateDiagrams.toArray());

            if (dialog.open() == Window.OK) {
                targetDiagram = (DRepresentation) dialog.getFirstResult();
            } else {
                return;
            }
        }

        // Open the diagram
        DialectUIManager.INSTANCE.openEditor(
            session,
            targetDiagram,
            new NullProgressMonitor()
        );

        // Show message about elements found
        String elementNames = elements
            .stream()
            .filter(e -> e instanceof NamedElement)
            .map(e -> ((NamedElement) e).getName())
            .collect(Collectors.joining(", "));
        showMessage(
            "Found " +
                elements.size() +
                " related element(s): " +
                elementNames +
                "\n\nNote: To add elements to the diagram, use the Sirius palette or drag from Model Explorer."
        );
    }

    // ========== Container Actions (for Container elements in Model Explorer) ==========

    /**
     * Add actions for generic Container elements (Group, TabBar, etc.).
     */
    private void addContainerActions(IMenuManager menu, Container container) {
        addContainerSubmenus(menu, container);
        menu.add(new Separator());
        addMoveActions(menu, container);
        menu.add(new Separator());
        addDeleteVisualElementAction(menu, container);
    }

    /**
     * Add actions for SwitchView elements (TabBar).
     * SwitchView can only contain Group (as tabs), not other widgets.
     */
    private void addSwitchViewActions(
        IMenuManager menu,
        SwitchView switchView
    ) {
        MenuManager containerMenu = new MenuManager(
            "Create container...",
            getImageDescriptor(ICON_NEW),
            null
        );
        containerMenu.add(createAddGroupToSwitchViewAction(switchView));
        menu.add(containerMenu);
        menu.add(new Separator());
        addMoveActions(menu, switchView);
        menu.add(new Separator());
        addDeleteVisualElementAction(menu, switchView);
    }

    /**
     * Add actions for ActionGroup elements.
     */
    private void addActionGroupActions(
        IMenuManager menu,
        ActionGroup actionGroup
    ) {
        MenuManager widgetMenu = new MenuManager(
            "Create widget...",
            getImageDescriptor(ICON_NEW),
            null
        );
        TransferObjectType trObj = getOwningTransferObjectType(actionGroup);
        if (trObj != null) {
            widgetMenu.add(createAddActionFromTOAction(actionGroup, trObj));
        }
        widgetMenu.add(createAddActionButtonToActionGroupAction(actionGroup));
        menu.add(widgetMenu);
        menu.add(new Separator());
        addMoveActions(menu, actionGroup);
        menu.add(new Separator());
        addDeleteVisualElementAction(menu, actionGroup);
    }

    /**
     * Add actions for TabularReferenceField elements.
     */
    private void addTabularReferenceFieldActions(
        IMenuManager menu,
        TabularReferenceField tabRef
    ) {
        if (tabRef.isTable()) {
            MenuManager widgetMenu = new MenuManager(
                "Create widget...",
                getImageDescriptor(ICON_NEW),
                null
            );
            widgetMenu.add(createAddColumnFromTOAction(tabRef));
            widgetMenu.add(createAddRelationColumnFromTOAction(tabRef));
            menu.add(widgetMenu);
        }
        menu.add(new Separator());
        addMoveActions(menu, tabRef);
        menu.add(new Separator());
        addDeleteVisualElementAction(menu, tabRef);
    }

    /**
     * Add actions for leaf VisualElement elements (DataField, TextField, etc.).
     */
    private void addVisualElementActions(
        IMenuManager menu,
        VisualElement element
    ) {
        addMoveActions(menu, element);
        menu.add(new Separator());
        addDeleteVisualElementAction(menu, element);
    }

    /**
     * Adds the common container submenus (Create widget, Create container, Split, Copy).
     */
    private void addContainerSubmenus(IMenuManager menu, Container container) {
        TransferObjectType trObj = getOwningTransferObjectType(container);

        // Create widget... submenu
        MenuManager widgetMenu = new MenuManager(
            "Create widget...",
            getImageDescriptor(ICON_NEW),
            null
        );
        if (trObj != null) {
            widgetMenu.add(createAddFeatureFromTOAction(container, trObj));
        }
        widgetMenu.add(createAddTextAction(container));
        widgetMenu.add(createAddDividerAction(container));
        widgetMenu.add(createAddIconAction(container));
        widgetMenu.add(createAddPlaceholderAction(container));
        widgetMenu.add(createAddActionGroupAction(container));
        widgetMenu.add(createAddActionButtonAction(container));
        menu.add(widgetMenu);

        // Create container... submenu
        MenuManager containerMenu = new MenuManager(
            "Create container...",
            getImageDescriptor(ICON_NEW),
            null
        );
        containerMenu.add(createAddGroupAction(container));
        containerMenu.add(createAddTabsAction(container));
        menu.add(containerMenu);

        // Split container... submenu
        MenuManager splitMenu = new MenuManager(
            "Split container...",
            getImageDescriptor(ICON_NEW),
            null
        );
        splitMenu.add(createSplitHorizontallyAction(container));
        splitMenu.add(createSplitVerticallyAction(container));
        menu.add(splitMenu);

        // Copy elements from View/Form...
        menu.add(createCopyElementsAction(container));
    }

    /**
     * Adds a delete action for any VisualElement.
     */
    private void addDeleteVisualElementAction(
        IMenuManager menu,
        EObject element
    ) {
        String typeName = element.getClass().getSimpleName();
        if (typeName.endsWith("Impl")) {
            typeName = typeName.substring(0, typeName.length() - 4);
        }
        final String label = typeName;
        Action action = new Action("Delete " + label) {
            @Override
            public void run() {
                String name =
                    element instanceof NamedElement
                        ? ((NamedElement) element).getName()
                        : label;
                if (confirmDelete(name, label)) {
                    executeInTransaction(element, () -> {
                        EcoreUtil.delete(element, true);
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_DELETE));
        menu.add(action);
    }

    // ========== Sibling Page Navigation ==========

    private Action createOpenSiblingViewPageAction(TransferObjectType trObj) {
        Action action = new Action("Open View/Edit Page") {
            @Override
            public void run() {
                executeInTransaction(trObj, () -> {
                    if (trObj.getView() == null) {
                        EsmUtils.fixTransferUi(trObj);
                    }
                    if (trObj.getView() != null) {
                        Services.navigateToViewTree(trObj.getView());
                    }
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ADD_TO_VIEW));
        return action;
    }

    private Action createOpenSiblingFormPageAction(TransferObjectType trObj) {
        Action action = new Action("Open Form Page") {
            @Override
            public void run() {
                executeInTransaction(trObj, () -> {
                    if (trObj.getForm() == null) {
                        EsmUtils.fixTransferUi(trObj);
                    }
                    if (trObj.getForm() != null) {
                        Services.navigateToFormTree(trObj.getForm());
                    }
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_FORM));
        return action;
    }

    private Action createOpenSiblingTablePageAction(TransferObjectType trObj) {
        Action action = new Action("Open Table Page") {
            @Override
            public void run() {
                executeInTransaction(trObj, () -> {
                    if (trObj.getTable() == null) {
                        EsmUtils.fixTransferUi(trObj);
                    }
                    if (trObj.getTable() != null) {
                        Services.navigateToTableTree(trObj.getTable());
                    }
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_TABLE));
        return action;
    }

    // ========== Create Widget Actions ==========

    private Action createAddFeatureFromTOAction(
        Container container,
        TransferObjectType trObj
    ) {
        Action action = new Action("Feature from transfer object") {
            @Override
            public void run() {
                List<NamedElement> missing =
                    EsmUtils.getMissingElementsFromView(trObj);
                if (missing.isEmpty()) {
                    showMessage("All features are already in the page.");
                    return;
                }

                Shell shell = Display.getDefault().getActiveShell();
                ElementListSelectionDialog dialog =
                    new ElementListSelectionDialog(
                        shell,
                        new LabelProvider() {
                            @Override
                            public String getText(Object element) {
                                if (element instanceof NamedElement) {
                                    return ((NamedElement) element).getName();
                                }
                                return super.getText(element);
                            }
                        }
                    );
                dialog.setTitle("Add Feature");
                dialog.setMessage("Select features to add as widgets:");
                dialog.setMultipleSelection(true);
                dialog.setElements(missing.toArray());

                if (dialog.open() == Window.OK) {
                    executeInTransaction(container, () -> {
                        for (Object obj : dialog.getResult()) {
                            if (obj instanceof DataFeature) {
                                EsmUtils.addDataField(
                                    container,
                                    (DataFeatureReference) obj
                                );
                            } else if (obj instanceof RelationFeature) {
                                EsmUtils.addTabularReferenceField(
                                    container,
                                    (RelationFeatureReference) obj
                                );
                            } else if (obj instanceof Operation) {
                                EsmUtils.addOperationForm(
                                    container,
                                    (OperationReference) obj
                                );
                            }
                        }
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ATTRIBUTE));
        return action;
    }

    private Action createAddTextAction(Container container) {
        Action action = new Action("Text") {
            @Override
            public void run() {
                executeInTransaction(container, () -> {
                    hu.blackbelt.judo.meta.esm.ui.TextField textField =
                        UiFactory.eINSTANCE.createTextField();
                    textField.setName(
                        getUniqueComponentName(container, "text")
                    );
                    textField.setLabel(textField.getName());
                    container.getComponents().add(textField);
                    selectAndReveal(textField);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_TEXT));
        return action;
    }

    private Action createAddDividerAction(Container container) {
        Action action = new Action("Divider") {
            @Override
            public void run() {
                executeInTransaction(container, () -> {
                    hu.blackbelt.judo.meta.esm.ui.Divider divider =
                        UiFactory.eINSTANCE.createDivider();
                    divider.setName(
                        getUniqueComponentName(container, "divider")
                    );
                    container.getComponents().add(divider);
                    selectAndReveal(divider);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_DIVIDER));
        return action;
    }

    private Action createAddIconAction(Container container) {
        Action action = new Action("Icon") {
            @Override
            public void run() {
                executeInTransaction(container, () -> {
                    hu.blackbelt.judo.meta.esm.ui.Icon icon =
                        UiFactory.eINSTANCE.createIcon();
                    icon.setName(getUniqueComponentName(container, "icon"));
                    icon.setIconName("texture");
                    container.getComponents().add(icon);
                    selectAndReveal(icon);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ICON));
        return action;
    }

    private Action createAddPlaceholderAction(Container container) {
        Action action = new Action("Placeholder") {
            @Override
            public void run() {
                executeInTransaction(container, () -> {
                    hu.blackbelt.judo.meta.esm.ui.Placeholder placeholder =
                        UiFactory.eINSTANCE.createPlaceholder();
                    placeholder.setName(
                        getUniqueComponentName(container, "placeholder")
                    );
                    container.getComponents().add(placeholder);
                    selectAndReveal(placeholder);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_PLACEHOLDER));
        return action;
    }

    private Action createAddActionGroupAction(Container container) {
        Action action = new Action("ActionGroup") {
            @Override
            public void run() {
                executeInTransaction(container, () -> {
                    ActionGroup actionGroup =
                        UiFactory.eINSTANCE.createActionGroup();
                    actionGroup.setName(
                        getUniqueComponentName(container, "actionGroup")
                    );
                    actionGroup.setLabel(actionGroup.getName());
                    actionGroup.setIconName("chevron-down");
                    container.getComponents().add(actionGroup);
                    selectAndReveal(actionGroup);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ACTION_GROUP));
        return action;
    }

    private Action createAddActionButtonAction(Container container) {
        Action action = new Action("Action button") {
            @Override
            public void run() {
                executeInTransaction(container, () -> {
                    ActionButton button =
                        UiFactory.eINSTANCE.createActionButton();
                    button.setName(
                        getUniqueComponentName(container, "actionButton")
                    );
                    button.setLabel(button.getName());
                    container.getComponents().add(button);
                    selectAndReveal(button);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_BUTTON));
        return action;
    }

    private Action createAddActionButtonToActionGroupAction(
        ActionGroup actionGroup
    ) {
        Action action = new Action("Action button") {
            @Override
            public void run() {
                executeInTransaction(actionGroup, () -> {
                    ActionButton button =
                        UiFactory.eINSTANCE.createActionButton();
                    java.util.Set<String> existingNames =
                        new java.util.HashSet<>();
                    for (hu.blackbelt.judo.meta.esm.ui.PerformableAction a : actionGroup.getActions()) {
                        if (a instanceof NamedElement) {
                            existingNames.add(((NamedElement) a).getName());
                        }
                    }
                    String name = "actionButton";
                    int counter = 1;
                    while (existingNames.contains(name)) {
                        name = "actionButton" + counter++;
                    }
                    button.setName(name);
                    button.setLabel(button.getName());
                    actionGroup.getActions().add(button);
                    selectAndReveal(button);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_BUTTON));
        return action;
    }

    private Action createAddColumnFromTOAction(TabularReferenceField tabRef) {
        Action action = new Action("Column from transfer object") {
            @Override
            public void run() {
                TransferObjectType columnsOwner = tabRef.getColumnsOwner();
                if (columnsOwner == null) {
                    showMessage("Cannot determine column source type.");
                    return;
                }

                List<DataFeature> candidates = columnsOwner
                    .getAllAttributes()
                    .stream()
                    .filter(a -> !a.isIsQuery())
                    .filter(a ->
                        tabRef
                            .getColumns()
                            .stream()
                            .noneMatch(
                                c ->
                                    c instanceof DataColumn &&
                                    ((DataColumn) c).getDataFeature() != null &&
                                    ((DataColumn) c).getDataFeature()
                                        .getMember()
                                        .getName()
                                        .equals(a.getName())
                            )
                    )
                    .collect(Collectors.toList());

                if (candidates.isEmpty()) {
                    showMessage("All attributes are already columns.");
                    return;
                }

                Shell shell = Display.getDefault().getActiveShell();
                ElementListSelectionDialog dialog =
                    new ElementListSelectionDialog(
                        shell,
                        new LabelProvider() {
                            @Override
                            public String getText(Object element) {
                                if (element instanceof NamedElement) {
                                    return ((NamedElement) element).getName();
                                }
                                return super.getText(element);
                            }
                        }
                    );
                dialog.setTitle("Add Column");
                dialog.setMessage("Select attributes to add as columns:");
                dialog.setMultipleSelection(true);
                dialog.setElements(candidates.toArray());

                if (dialog.open() == Window.OK) {
                    executeInTransaction(tabRef, () -> {
                        for (Object obj : dialog.getResult()) {
                            if (obj instanceof DataFeature) {
                                EsmUtils.addDataColumn(
                                    tabRef,
                                    (DataFeature) obj
                                );
                            }
                        }
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_COLUMN));
        return action;
    }

    private Action createAddRelationColumnFromTOAction(
        TabularReferenceField tabRef
    ) {
        Action action = new Action("Relation column from transfer object") {
            @Override
            public void run() {
                List<RelationFeature> candidates = selectRelations(
                    tabRef,
                    "Add Relation Column",
                    "Select aggregated/composition relations to add as columns:"
                );
                if (candidates != null && !candidates.isEmpty()) {
                    executeInTransaction(tabRef, () -> {
                        for (RelationFeature rel : candidates) {
                            EsmUtils.addRelationColumn(tabRef, rel);
                        }
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_COLUMN));
        return action;
    }

    private Action createAddActionFromTOAction(
        ActionGroup actionGroup,
        TransferObjectType trObj
    ) {
        Action action = new Action("Action from transfer object") {
            @Override
            public void run() {
                List<Operation> candidates = trObj
                    .getAllOperations()
                    .stream()
                    .filter(op ->
                        actionGroup
                            .getActions()
                            .stream()
                            .noneMatch(
                                a ->
                                    a instanceof OperationForm &&
                                    op
                                        .getName()
                                        .equals(
                                            ((OperationForm) a).getOperation()
                                        )
                            )
                    )
                    .collect(Collectors.toList());

                if (candidates.isEmpty()) {
                    showMessage(
                        "All operations are already in the action group."
                    );
                    return;
                }

                Shell shell = Display.getDefault().getActiveShell();
                ElementListSelectionDialog dialog =
                    new ElementListSelectionDialog(
                        shell,
                        new LabelProvider() {
                            @Override
                            public String getText(Object element) {
                                if (element instanceof Operation) {
                                    return (
                                        ((Operation) element).getName() + "()"
                                    );
                                }
                                return super.getText(element);
                            }
                        }
                    );
                dialog.setTitle("Add Action");
                dialog.setMessage("Select operations to add as actions:");
                dialog.setMultipleSelection(true);
                dialog.setElements(candidates.toArray());

                if (dialog.open() == Window.OK) {
                    executeInTransaction(actionGroup, () -> {
                        OperationForm lastForm = null;
                        for (Object obj : dialog.getResult()) {
                            if (obj instanceof Operation) {
                                Operation op = (Operation) obj;
                                OperationForm opForm =
                                    UiFactory.eINSTANCE.createOperationForm();
                                opForm.setOperation(op.getName());
                                opForm.setIconName("chevron_right");
                                opForm.setLabel(opForm.getEffectiveLabel());
                                actionGroup.getActions().add(opForm);
                                lastForm = opForm;
                            }
                        }
                        if (lastForm != null) {
                            selectAndReveal(lastForm);
                        }
                    });
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_BUTTON));
        return action;
    }

    // ========== Create Container Actions ==========

    private Action createAddGroupAction(Container container) {
        Action action = new Action("Group") {
            @Override
            public void run() {
                executeInTransaction(container, () -> {
                    Group group = UiFactory.eINSTANCE.createGroup();
                    group.setName(getUniqueComponentName(container, "group"));
                    container.getComponents().add(group);
                    selectAndReveal(group);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_GROUP));
        return action;
    }

    private Action createAddGroupToSwitchViewAction(SwitchView switchView) {
        Action action = new Action("Group") {
            @Override
            public void run() {
                executeInTransaction(switchView, () -> {
                    Group group = UiFactory.eINSTANCE.createGroup();
                    java.util.Set<String> existingNames =
                        new java.util.HashSet<>();
                    for (Group tab : switchView.getTabs()) {
                        existingNames.add(tab.getName());
                    }
                    String name = "group";
                    int counter = 1;
                    while (existingNames.contains(name)) {
                        name = "group" + counter++;
                    }
                    group.setName(name);
                    switchView.getTabs().add(group);
                    selectAndReveal(group);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_GROUP));
        return action;
    }

    private Action createAddTabsAction(Container container) {
        Action action = new Action("Tabs") {
            @Override
            public void run() {
                executeInTransaction(container, () -> {
                    TabBar tabBar = UiFactory.eINSTANCE.createTabBar();
                    tabBar.setName(getUniqueComponentName(container, "tabs"));
                    container.getComponents().add(tabBar);
                    selectAndReveal(tabBar);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_TABBAR));
        return action;
    }

    // ========== Split Container Actions ==========

    private Action createSplitHorizontallyAction(Container container) {
        Action action = new Action("Split horizontally") {
            @Override
            public void run() {
                executeInTransaction(container, () -> {
                    List<EObject> existing = EsmUtils.getAllComponents(
                        container
                    );
                    container.getComponents().clear();
                    container.setLayout(Layout.VERTICAL);

                    Group top = UiFactory.eINSTANCE.createGroup();
                    top.setName(getUniqueComponentName(container, "Top"));
                    top.setStretch(Stretch.BOTH);
                    for (EObject comp : existing) {
                        top
                            .getComponents()
                            .add(
                                (hu.blackbelt.judo.meta.esm.ui.Component) comp
                            );
                    }
                    container.getComponents().add(top);

                    Group bottom = UiFactory.eINSTANCE.createGroup();
                    bottom.setName(getUniqueComponentName(container, "Bottom"));
                    bottom.setStretch(Stretch.BOTH);
                    container.getComponents().add(bottom);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_SPLIT_H));
        return action;
    }

    private Action createSplitVerticallyAction(Container container) {
        Action action = new Action("Split vertically") {
            @Override
            public void run() {
                executeInTransaction(container, () -> {
                    List<EObject> existing = EsmUtils.getAllComponents(
                        container
                    );
                    container.getComponents().clear();
                    container.setLayout(Layout.HORIZONTAL);

                    Group left = UiFactory.eINSTANCE.createGroup();
                    left.setName(getUniqueComponentName(container, "Left"));
                    left.setStretch(Stretch.BOTH);
                    for (EObject comp : existing) {
                        left
                            .getComponents()
                            .add(
                                (hu.blackbelt.judo.meta.esm.ui.Component) comp
                            );
                    }
                    container.getComponents().add(left);

                    Group right = UiFactory.eINSTANCE.createGroup();
                    right.setName(getUniqueComponentName(container, "Right"));
                    right.setStretch(Stretch.BOTH);
                    container.getComponents().add(right);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_SPLIT_V));
        return action;
    }

    // ========== Copy Elements Action ==========

    private Action createCopyElementsAction(Container container) {
        Action action = new Action("Copy elements from View/Form...") {
            @Override
            public void run() {
                Model model = EsmUtils.getModel(container);
                if (model == null) {
                    showError("No model found.");
                    return;
                }

                Shell shell = Display.getDefault().getActiveShell();
                ElementTreeSelectionDialog dialog =
                    new ElementTreeSelectionDialog(
                        shell,
                        new LabelProvider() {
                            @Override
                            public String getText(Object obj) {
                                if (obj instanceof NamedElement) {
                                    NamedElement named = (NamedElement) obj;
                                    String typeName = obj
                                        .getClass()
                                        .getSimpleName();
                                    if (typeName.endsWith("Impl")) {
                                        typeName = typeName.substring(
                                            0,
                                            typeName.length() - 4
                                        );
                                    }
                                    return named.getName() + " : " + typeName;
                                }
                                return super.getText(obj);
                            }
                        },
                        new ITreeContentProvider() {
                            @Override
                            public Object[] getElements(Object inputElement) {
                                if (inputElement instanceof Model) {
                                    return EsmUtils.getCopyContainersTreeChildren(
                                        (Model) inputElement
                                    ).toArray();
                                }
                                return new Object[0];
                            }

                            @Override
                            public Object[] getChildren(Object parentElement) {
                                return EsmUtils.getCopyContainersTreeChildren(
                                    (EObject) parentElement
                                ).toArray();
                            }

                            @Override
                            public Object getParent(Object obj) {
                                if (obj instanceof EObject) {
                                    return ((EObject) obj).eContainer();
                                }
                                return null;
                            }

                            @Override
                            public boolean hasChildren(Object obj) {
                                return getChildren(obj).length > 0;
                            }
                        }
                    );
                dialog.setTitle("Copy Elements");
                dialog.setMessage("Please select container to copy");
                dialog.setInput(model);
                dialog.setAllowMultiple(true);
                dialog.addFilter(
                    new ViewerFilter() {
                        @Override
                        public boolean select(
                            Viewer viewer,
                            Object parentElement,
                            Object el
                        ) {
                            // Exclude self and ancestors of self
                            if (
                                el == container ||
                                EcoreUtil.isAncestor(container, (EObject) el)
                            ) {
                                return false;
                            }
                            return true;
                        }
                    }
                );

                if (dialog.open() == Window.OK) {
                    Object[] results = dialog.getResult();
                    if (results != null && results.length > 0) {
                        executeInTransaction(container, () -> {
                            for (Object result : results) {
                                if (result instanceof Container) {
                                    EsmUtils.copyContainer(
                                        container,
                                        (Container) result
                                    );
                                }
                            }
                        });
                    }
                }
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_NEW));
        return action;
    }

    // ========== Helper: getOwningTransferObjectType ==========

    /**
     * Traverses eContainer() to find the owning TransferObjectType.
     */
    private TransferObjectType getOwningTransferObjectType(EObject element) {
        EObject current = element;
        while (current != null) {
            if (current instanceof TransferObjectType) {
                return (TransferObjectType) current;
            }
            current = current.eContainer();
        }
        return null;
    }

    /**
     * Generates a unique component name within a container.
     */
    private String getUniqueComponentName(
        Container container,
        String baseName
    ) {
        java.util.Set<String> existingNames = new java.util.HashSet<>();
        for (Object comp : container.getComponents()) {
            if (comp instanceof NamedElement) {
                existingNames.add(((NamedElement) comp).getName());
            }
        }
        String name = baseName;
        int counter = 1;
        while (existingNames.contains(name)) {
            name = baseName + counter++;
        }
        return name;
    }

    // ========== Move Actions ==========

    /**
     * Returns the parent's ordered containment EList that contains the given element,
     * or null if the element is not in a recognized ordered list.
     */
    @SuppressWarnings("unchecked")
    private EList<EObject> getContainingList(EObject element) {
        EObject parent = element.eContainer();
        if (parent instanceof Container && element instanceof Component) {
            return (EList<EObject>) (EList<?>) (
                (Container) parent
            ).getComponents();
        } else if (parent instanceof SwitchView && element instanceof Group) {
            return (EList<EObject>) (EList<?>) ((SwitchView) parent).getTabs();
        } else if (
            parent instanceof ActionGroup &&
            element instanceof PerformableAction
        ) {
            return (EList<EObject>) (EList<?>) (
                (ActionGroup) parent
            ).getActions();
        }
        return null;
    }

    /**
     * Adds Move Up, Move Down, and Move To... actions to the menu for any element
     * that lives in an ordered containment list.
     */
    private void addMoveActions(IMenuManager menu, EObject element) {
        EList<EObject> list = getContainingList(element);
        if (list == null) {
            return;
        }

        int index = list.indexOf(element);

        EObject parent = element.eContainer();

        // Move Up
        Action moveUp = new Action("Move Up") {
            @Override
            public void run() {
                executeInTransaction(element, () -> {
                    int idx = list.indexOf(element);
                    if (idx > 0) {
                        list.move(idx - 1, idx);
                    }
                });
                refreshParentAndSelect(parent, element);
            }
        };
        moveUp.setImageDescriptor(getImageDescriptor(ICON_UP));
        moveUp.setEnabled(index > 0);
        menu.add(moveUp);

        // Move Down
        Action moveDown = new Action("Move Down") {
            @Override
            public void run() {
                executeInTransaction(element, () -> {
                    int idx = list.indexOf(element);
                    if (idx >= 0 && idx < list.size() - 1) {
                        list.move(idx + 1, idx);
                    }
                });
                refreshParentAndSelect(parent, element);
            }
        };
        moveDown.setImageDescriptor(getImageDescriptor(ICON_DOWN));
        moveDown.setEnabled(index >= 0 && index < list.size() - 1);
        menu.add(moveDown);

        // Move To...
        Action moveTo = new Action("Move to...") {
            @Override
            public void run() {
                Model model = EsmUtils.getModel(element);
                if (model == null) {
                    showError("No model found.");
                    return;
                }

                EObject currentParent = element.eContainer();

                Shell shell = Display.getDefault().getActiveShell();
                ElementTreeSelectionDialog dialog =
                    new ElementTreeSelectionDialog(
                        shell,
                        new LabelProvider() {
                            @Override
                            public String getText(Object obj) {
                                if (obj instanceof NamedElement) {
                                    NamedElement named = (NamedElement) obj;
                                    String typeName = obj
                                        .getClass()
                                        .getSimpleName();
                                    if (typeName.endsWith("Impl")) {
                                        typeName = typeName.substring(
                                            0,
                                            typeName.length() - 4
                                        );
                                    }
                                    return named.getName() + " : " + typeName;
                                }
                                return super.getText(obj);
                            }
                        },
                        new ITreeContentProvider() {
                            @Override
                            public Object[] getElements(Object inputElement) {
                                if (inputElement instanceof Model) {
                                    return EsmUtils.getCopyContainersTreeChildren(
                                        (Model) inputElement
                                    ).toArray();
                                }
                                return new Object[0];
                            }

                            @Override
                            public Object[] getChildren(Object parentElement) {
                                return EsmUtils.getCopyContainersTreeChildren(
                                    (EObject) parentElement
                                ).toArray();
                            }

                            @Override
                            public Object getParent(Object obj) {
                                if (obj instanceof EObject) {
                                    return ((EObject) obj).eContainer();
                                }
                                return null;
                            }

                            @Override
                            public boolean hasChildren(Object obj) {
                                return getChildren(obj).length > 0;
                            }
                        }
                    );
                dialog.setTitle("Move To");
                dialog.setMessage("Select target container:");
                dialog.setInput(model);
                dialog.setInitialSelection(currentParent);
                dialog.addFilter(
                    new ViewerFilter() {
                        @Override
                        public boolean select(
                            Viewer viewer,
                            Object parentElement,
                            Object el
                        ) {
                            // Exclude self and descendants of self
                            if (el == element) {
                                return false;
                            }
                            if (
                                el instanceof EObject &&
                                EcoreUtil.isAncestor(element, (EObject) el)
                            ) {
                                return false;
                            }
                            // Filter to valid target types based on element type
                            if (element instanceof Group) {
                                // Groups can go into Container or SwitchView
                                return (
                                    el instanceof Container ||
                                    el instanceof SwitchView ||
                                    el instanceof Namespace ||
                                    el instanceof TransferObjectType
                                );
                            } else if (
                                element instanceof PerformableAction &&
                                !(element instanceof Component)
                            ) {
                                // PerformableActions that are not Components (e.g. inside ActionGroup) can go into ActionGroup
                                return (
                                    el instanceof ActionGroup ||
                                    el instanceof Container ||
                                    el instanceof Namespace ||
                                    el instanceof TransferObjectType
                                );
                            } else if (element instanceof Component) {
                                // Components go into Container
                                return (
                                    el instanceof Container ||
                                    el instanceof Namespace ||
                                    el instanceof TransferObjectType
                                );
                            }
                            return (
                                el instanceof Namespace ||
                                el instanceof TransferObjectType ||
                                el instanceof Container ||
                                el instanceof SwitchView ||
                                el instanceof ActionGroup
                            );
                        }
                    }
                );
                dialog.setValidator(selection -> {
                    if (selection == null || selection.length == 0) {
                        return new Status(
                            IStatus.ERROR,
                            "esm",
                            "Select a target container."
                        );
                    }
                    Object sel = selection[0];
                    if (sel == currentParent) {
                        return new Status(
                            IStatus.ERROR,
                            "esm",
                            "Element is already in this container."
                        );
                    }
                    // Must be a valid container type for this element
                    if (
                        element instanceof Group &&
                        (sel instanceof Container || sel instanceof SwitchView)
                    ) {
                        return Status.OK_STATUS;
                    } else if (
                        element instanceof PerformableAction &&
                        !(element instanceof Component) &&
                        sel instanceof ActionGroup
                    ) {
                        return Status.OK_STATUS;
                    } else if (
                        element instanceof Component && sel instanceof Container
                    ) {
                        return Status.OK_STATUS;
                    }
                    return new Status(
                        IStatus.ERROR,
                        "esm",
                        "Select a valid target container."
                    );
                });

                if (dialog.open() == Window.OK) {
                    Object result = dialog.getFirstResult();
                    if (result != null) {
                        executeInTransaction(element, () -> {
                            if (
                                element instanceof Group &&
                                result instanceof SwitchView
                            ) {
                                SwitchView target = (SwitchView) result;
                                target.getTabs().add((Group) element);
                            } else if (
                                element instanceof Component &&
                                result instanceof Container
                            ) {
                                Container target = (Container) result;
                                target.getComponents().add((Component) element);
                            } else if (
                                element instanceof PerformableAction &&
                                result instanceof ActionGroup
                            ) {
                                ActionGroup target = (ActionGroup) result;
                                target
                                    .getActions()
                                    .add((PerformableAction) element);
                            }
                        });
                        refreshParentAndSelect((EObject) result, element);
                    }
                }
            }
        };
        moveTo.setImageDescriptor(getImageDescriptor(ICON_MOVE));
        menu.add(moveTo);
    }

    // ========== Utility Methods ==========

    private ImageDescriptor getImageDescriptor(String path) {
        Image image = Activator.getDefault().getImage(path);
        if (image != null) {
            return ImageDescriptor.createFromImage(image);
        }
        return null;
    }

    private boolean confirmDelete(String elementName, String elementType) {
        Shell shell = Display.getDefault().getActiveShell();
        return MessageDialog.openConfirm(
            shell,
            "Confirm Delete",
            "Are you sure you want to delete the " +
                elementType +
                " '" +
                elementName +
                "'?"
        );
    }

    private void executeInTransaction(EObject context, Runnable operation) {
        Session session = SessionManager.INSTANCE.getSession(context);
        if (session == null) {
            showError("No active session found.");
            return;
        }

        TransactionalEditingDomain domain =
            session.getTransactionalEditingDomain();
        domain
            .getCommandStack()
            .execute(
                new RecordingCommand(domain) {
                    @Override
                    protected void doExecute() {
                        operation.run();
                    }
                }
            );
    }

    private void selectAndReveal(EObject element) {
        if (viewer != null && element != null) {
            Display.getDefault().asyncExec(() -> {
                viewer.refresh();
                viewer.setSelection(new StructuredSelection(element), true);
            });
        }
    }

    private void refreshParentAndSelect(EObject parent, EObject element) {
        if (viewer != null) {
            Display.getDefault().asyncExec(() -> {
                viewer.refresh(parent);
                viewer.setSelection(new StructuredSelection(element), true);
            });
        }
    }

    // ========== Add/Remove Page Actions ==========

    private Action createAddViewAction(TransferObjectType trObj) {
        Action action = new Action("Add View") {
            @Override
            public void run() {
                executeInTransaction(trObj, () -> {
                    EsmUtils.addView(trObj);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ADD_TO_VIEW));
        return action;
    }

    private Action createAddFormAction(TransferObjectType trObj) {
        Action action = new Action("Add Form") {
            @Override
            public void run() {
                executeInTransaction(trObj, () -> {
                    EsmUtils.addForm(trObj);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_FORM));
        return action;
    }

    private Action createAddTableAction(TransferObjectType trObj) {
        Action action = new Action("Add Table") {
            @Override
            public void run() {
                executeInTransaction(trObj, () -> {
                    EsmUtils.addTable(trObj);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_TABLE));
        return action;
    }

    private Action createAddAllPagesAction(TransferObjectType trObj) {
        Action action = new Action("Add All Pages") {
            @Override
            public void run() {
                executeInTransaction(trObj, () -> {
                    EsmUtils.addAllPages(trObj);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_ADD_TO_VIEW));
        return action;
    }

    private Action createRemoveEmptyPagesAction(TransferObjectType trObj) {
        Action action = new Action("Remove empty pages") {
            @Override
            public void run() {
                executeInTransaction(trObj, () -> {
                    EsmUtils.removeEmptyPages(trObj);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_DELETE));
        return action;
    }

    private Action createRemoveEmptyPagesAction(
        hu.blackbelt.judo.meta.esm.namespace.Package pkg
    ) {
        Action action = new Action("Remove empty pages") {
            @Override
            public void run() {
                executeInTransaction(pkg, () -> {
                    EsmUtils.removeEmptyPages(pkg);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_DELETE));
        return action;
    }

    private Action createRemoveEmptyPagesAction(Model model) {
        Action action = new Action("Remove empty pages") {
            @Override
            public void run() {
                executeInTransaction(model, () -> {
                    EsmUtils.removeEmptyPages(model);
                });
            }
        };
        action.setImageDescriptor(getImageDescriptor(ICON_DELETE));
        return action;
    }

    private void showMessage(String message) {
        Shell shell = Display.getDefault().getActiveShell();
        MessageDialog.openInformation(shell, "Information", message);
    }

    private void showError(String message) {
        Shell shell = Display.getDefault().getActiveShell();
        MessageDialog.openError(shell, "Error", message);
    }

    @Override
    public void fillActionBars(IActionBars actionBars) {
        // No action bar contributions needed
    }
}
