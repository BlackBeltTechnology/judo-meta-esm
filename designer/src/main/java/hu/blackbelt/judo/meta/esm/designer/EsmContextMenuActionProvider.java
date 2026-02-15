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
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.Generalization;
import hu.blackbelt.judo.meta.esm.structure.Mapping;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.TypeFactory;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.DataFilter;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import hu.blackbelt.judo.meta.esm.ui.Tabular;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.eclipse.core.runtime.NullProgressMonitor;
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
import org.eclipse.jface.viewers.LabelProvider;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.viewers.StructuredViewer;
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
        } else if (element instanceof DataColumn) {
            addTabularChildActions(menu, (DataColumn) element);
        } else if (element instanceof DataFilter) {
            addTabularChildActions(menu, (DataFilter) element);
        } else if (element instanceof TableOperation) {
            addTabularChildActions(menu, (TableOperation) element);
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
    }

    /**
     * Add actions for TransferObjectForm (Form Page).
     */
    private void addPageActions(IMenuManager menu, TransferObjectForm form) {
        menu.add(createOpenFormPageAction(form));
    }

    /**
     * Add actions for TransferObjectTable (Table Page).
     */
    private void addPageActions(IMenuManager menu, TransferObjectTable table) {
        menu.add(createOpenTablePageAction(table));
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
        if (element instanceof DataColumn) {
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
        Session session = SessionManager.INSTANCE.getSession(sourceType);
        if (session == null) {
            return null;
        }

        // Get all valid target types (EntityTypes or TransferObjectTypes based on source)
        List<Class> candidates = new ArrayList<>();
        for (org.eclipse.emf.ecore.resource.Resource resource : session.getSemanticResources()) {
            resource
                .getAllContents()
                .forEachRemaining(obj -> {
                    if (
                        sourceType instanceof EntityType &&
                        obj instanceof EntityType
                    ) {
                        candidates.add((Class) obj);
                    } else if (
                        sourceType instanceof TransferObjectType &&
                        obj instanceof TransferObjectType
                    ) {
                        candidates.add((Class) obj);
                    }
                });
        }

        if (candidates.isEmpty()) {
            showMessage("No valid target types found.");
            return null;
        }

        Shell shell = Display.getDefault().getActiveShell();
        ElementListSelectionDialog dialog = new ElementListSelectionDialog(
            shell,
            new LabelProvider() {
                @Override
                public String getText(Object element) {
                    if (element instanceof NamedElement) {
                        return ((NamedElement) element).getFQName();
                    }
                    return super.getText(element);
                }
            }
        );
        dialog.setTitle(title);
        dialog.setMessage(message);
        dialog.setElements(candidates.toArray());

        if (dialog.open() == Window.OK) {
            return (Class) dialog.getFirstResult();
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
        Session session = SessionManager.INSTANCE.getSession(element);
        if (session == null) {
            return null;
        }

        // Get all namespaces
        List<Namespace> candidates = new ArrayList<>();
        for (org.eclipse.emf.ecore.resource.Resource resource : session.getSemanticResources()) {
            resource
                .getAllContents()
                .forEachRemaining(obj -> {
                    if (obj instanceof Namespace) {
                        // Exclude the element itself and its children
                        if (
                            !EcoreUtil.isAncestor(element, obj) &&
                            obj != element
                        ) {
                            candidates.add((Namespace) obj);
                        }
                    }
                });
        }

        if (candidates.isEmpty()) {
            showMessage("No valid target namespaces found.");
            return null;
        }

        Shell shell = Display.getDefault().getActiveShell();
        ElementListSelectionDialog dialog = new ElementListSelectionDialog(
            shell,
            new LabelProvider() {
                @Override
                public String getText(Object element) {
                    if (element instanceof NamedElement) {
                        return ((NamedElement) element).getFQName();
                    }
                    return super.getText(element);
                }
            }
        );
        dialog.setTitle(title);
        dialog.setMessage(message);
        dialog.setElements(candidates.toArray());

        if (dialog.open() == Window.OK) {
            return (Namespace) dialog.getFirstResult();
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
