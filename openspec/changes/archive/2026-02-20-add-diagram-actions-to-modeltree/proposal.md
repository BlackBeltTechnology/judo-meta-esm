## Why

The Model Explorer context menu for View/Form/Table page elements (TransferObjectView, TransferObjectForm, TransferObjectTable) and their child elements (widgets, containers, groups, etc.) is limited. Currently it only offers a simple "Open" action for page elements and "Delete" for child elements. Meanwhile, the Sirius tree editors have rich popup menus — "Create widget...", "Create container...", "Split container...", "Copy elements from View/Form..." — that are only accessible after opening the tree editor. Users should be able to perform these common actions directly from the Model Explorer without first opening the tree editor. Additionally, users cannot quickly switch between sibling page editors (View ↔ Form ↔ Table) from either the Model Explorer or from within a tree editor.

## What Changes

- Add "Create widget...", "Create container...", "Split container...", and "Copy elements from View/Form..." context menu actions to the Model Explorer for View/Form/Table page elements and their container children — mirroring the actions already available in Sirius tree editor popup menus
- Add page navigation actions to the Model Explorer and tree editors to switch between sibling pages:
  - From View: "Open Form Page", "Open Table Page"
  - From Form: "Open View/Edit Page", "Open Table Page"
  - From Table: "Open View/Edit Page", "Open Form Page"
- These actions reuse existing Java service methods (`Services.navigateToViewTree()`, `navigateToFormTree()`, `navigateToTableTree()`) and the existing Sirius popup menu logic (CreateWidget, CreateContainer, SplitContainer, Copy elements)

## Capabilities

### New Capabilities
- `modeltree-page-actions`: Context menu actions in the Model Explorer for View/Form/Table elements — "Create widget...", "Create container...", "Split container...", "Copy elements from View/Form...", and sibling page navigation ("Open Form Page", "Open Table Page", etc.)

### Modified Capabilities

## Impact

- **EsmContextMenuActionProvider.java**: Extend `addPageActions()` methods for TransferObjectView, TransferObjectForm, TransferObjectTable to include widget/container creation submenus and sibling page navigation actions. Add new context menu handling for VisualElement children (Group, TabBar, etc.) with container-specific actions.
- **Services.java**: May need new service methods callable from Java (not just AQL) for creating widgets, containers, splitting containers, and copying elements — replicating what the Sirius tree popup menus do via odesign OperationActions.
- **esm.odesign**: Optionally add sibling page navigation popup menus to the three TreeDescription representations (TransferObjectViewTree, TransferObjectFormTree, TransferObjectTableTree)
- No breaking changes — purely additive context menu entries
