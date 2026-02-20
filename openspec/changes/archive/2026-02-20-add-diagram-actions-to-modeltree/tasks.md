## 1. Sibling Page Navigation Actions

- [x] 1.1 Add sibling page navigation actions to `addPageActions(menu, TransferObjectView)` — "Open Form Page", "Open Table Page" — resolving the owning TransferObjectType, calling `EsmUtils.fixTransferUi()` and `Services.navigateToFormTree()`/`navigateToTableTree()`
- [x] 1.2 Add sibling page navigation actions to `addPageActions(menu, TransferObjectForm)` — "Open View/Edit Page", "Open Table Page"
- [x] 1.3 Add sibling page navigation actions to `addPageActions(menu, TransferObjectTable)` — "Open View/Edit Page", "Open Form Page"

## 2. Create Widget Submenu

- [x] 2.1 Add helper method `getOwningTransferObjectType(EObject)` to traverse `eContainer()` up to the owning TransferObjectType
- [x] 2.2 Add "Create widget..." > "Feature from transfer object" action for Container elements — show multi-select dialog with `EsmUtils.getMissingElementsFromView()`, create DataField/TabularReferenceField/OperationForm per selection
- [x] 2.3 Add "Create widget..." > "Text", "Divider", "Icon", "Placeholder", "ActionGroup" actions for Container elements — create each widget type with unique name and default properties
- [x] 2.4 Add "Create widget..." > "Column from transfer object" action for TabularReferenceField elements where `isTable()` is true — show multi-select dialog, call `EsmUtils.addDataColumn()`
- [x] 2.5 Add "Create widget..." > "Action from transfer object" action for ActionGroup elements — show multi-select dialog, call `EsmUtils.addOperationFormToActionGroup()`

## 3. Create Container Submenu

- [x] 3.1 Add "Create container..." > "Group" and "Tabs" actions for Container elements — create Group/TabBar with unique name and basis=30

## 4. Split Container Submenu

- [x] 4.1 Add "Split container..." > "Split horizontally" and "Split vertically" actions for Container elements — set layout, reparent existing components into "Top"/"Bottom" or "Left"/"Right" Groups with stretch=BOTH

## 5. Copy Elements Action

- [x] 5.1 Add "Copy elements from View/Form..." action for Container elements — show tree selection dialog using `EsmUtils.getContainersSwitchViewsNamespacesAndTransferObjectTypes()` and `getCopyContainersTreeChildren()`, call `EsmUtils.copyContainer()`

## 6. Wire Up Context Menu Dispatch

- [x] 6.1 Extend `fillContextMenu()` dispatch chain to handle Container, TabularReferenceField, and ActionGroup elements — add new `addContainerActions()` method, update existing `addPageActions()` to include container actions (since View/Form/Table are Containers)
- [x] 6.2 Add VisualElement leaf element handling (DataField, TextField, Divider, etc.) — only show "Delete" action, no container actions
