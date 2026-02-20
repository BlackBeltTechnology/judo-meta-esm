## Context

The Model Explorer tree (provided by `EsmContextMenuActionProvider`) currently offers limited context menu actions for View/Form/Table page elements:
- **TransferObjectView/Form/Table**: Only an "Open" action that navigates to the corresponding Sirius tree editor
- **VisualElement children** (DataField, Group, TabBar, etc.): Only a "Delete" action for tabular children (DataColumn, DataFilter, TableOperation)

Meanwhile, the Sirius tree editors (TransferObjectViewTree, FormTree, TableTree defined in `esm.odesign`) have rich popup menus:
- **"Create widget..."** — add DataField, TabularReferenceField, OperationForm, Text, Divider, Icon, Placeholder, ActionGroup from transfer object features
- **"Create container..."** — add Group, Tabs (TabBar), Stepper
- **"Split container..."** — split horizontally/vertically into two Groups
- **"Copy elements from View/Form..."** — copy containers from another page

All the underlying Java methods already exist in `EsmUtils` — they just need to be wired up in `EsmContextMenuActionProvider`.

### Key existing infrastructure

| odesign Popup Menu | Java Method(s) in EsmUtils | Precondition |
|---|---|---|
| Create widget > Feature from TO | `addDataField()`, `addTabularReferenceField()`, `addOperationForm()` | `Container` instance |
| Create widget > Column from TO | `addDataColumn()` | `TabularReferenceField` with `isTable()` |
| Create widget > Action from TO | `addOperationFormToActionGroup()` | `ActionGroup` instance |
| Create widget > Text | Direct `TextField` creation | `Container` instance |
| Create widget > Divider | Direct `Divider` creation | `Container` instance |
| Create widget > Icon | Direct `Icon` creation | `Container` instance |
| Create widget > Placeholder | Direct `Placeholder` creation | `Container` instance |
| Create widget > ActionGroup | Direct `ActionGroup` creation | `Container` instance |
| Create container > Group | Direct `Group` creation | `Container` instance |
| Create container > Tabs | Direct `TabBar` creation | `Container` instance |
| Split > Horizontally | `getAllComponents()` + reparent | `Container` instance |
| Split > Vertically | `getAllComponents()` + reparent | `Container` instance |
| Copy elements | `copyContainer()` + `fixReferences()` | `Container` instance |

Page navigation methods: `Services.navigateToViewTree()`, `navigateToFormTree()`, `navigateToTableTree()`

## Goals / Non-Goals

**Goals:**
- Add "Create widget...", "Create container...", "Split container...", "Copy elements from View/Form..." submenus to the Model Explorer context menu for Container-type elements within View/Form/Table pages
- Add sibling page navigation actions ("Open Form Page", "Open Table Page", etc.) to the Model Explorer context menu for TransferObjectView/Form/Table elements
- Reuse existing `EsmUtils` methods — no new model logic needed
- Match the same preconditions and behavior as the odesign popup menus

**Non-Goals:**
- Adding these actions inside the Sirius tree editors (they already exist there via odesign)
- Implementing the "Stepper" container creation (disabled in odesign with `and false` precondition)
- Adding widget creation actions for non-Container VisualElements (e.g., DataField, TextField — these are leaf widgets)

## Decisions

### 1. Extend EsmContextMenuActionProvider with new element type handlers

**Decision**: Add context menu handling for `Container`, `VisualElement`, `ActionGroup`, and `TabularReferenceField` elements in the `fillContextMenu()` dispatch chain.

**Rationale**: The existing pattern in `EsmContextMenuActionProvider` dispatches by `instanceof` checks. Adding new branches follows the established pattern. Container-type elements (Group, TabBar, TransferObjectView, TransferObjectForm, TransferObjectTable) get the full suite of create/split/copy actions. ActionGroup and TabularReferenceField get their specific widget creation actions.

### 2. Use selection dialogs for feature-based widget creation

**Decision**: "Create widget... > Feature from transfer object" will show an `ElementListSelectionDialog` (multi-select) listing missing features from `EsmUtils.getMissingElementsFromView()`. Same pattern already used for "Add Column..." and "Add Filter..." in existing table actions.

**Rationale**: Consistent with the existing UX in both the odesign tree and the existing column/filter selection dialogs in `EsmContextMenuActionProvider`.

### 3. Use tree selection dialog for "Copy elements from View/Form..."

**Decision**: Use `ElementTreeSelectionDialog` with a tree content provider backed by `EsmUtils.getContainersSwitchViewsNamespacesAndTransferObjectTypes()` and `getCopyContainersTreeChildren()`.

**Rationale**: The odesign uses a tree-based selection for this action, allowing users to browse Namespaces → TransferObjectTypes → View/Form → Containers. We should match this UX.

### 4. Page navigation resolves the parent TransferObjectType

**Decision**: For sibling page navigation, traverse `eContainer()` from any VisualElement up to the owning TransferObjectType, then use its `getView()`/`getForm()`/`getTable()` to navigate. Use `EsmUtils.fixTransferUi()` to ensure pages exist before navigating.

**Rationale**: Same approach used by the existing `createOpenViewPageFromTypeAction()` / `createOpenFormPageFromTypeAction()` / `createOpenTablePageFromTypeAction()` actions on TransferObjectType elements.

### 5. Extend addPageActions() to include navigation + creation

**Decision**: Expand the existing `addPageActions(menu, TransferObjectView)`, `addPageActions(menu, TransferObjectForm)`, `addPageActions(menu, TransferObjectTable)` methods to include:
1. "Open" action (existing)
2. Sibling page navigation actions (new)  
3. Separator
4. "Create widget...", "Create container...", "Split container...", "Copy elements..." submenus (new, since View/Form/Table are themselves Containers)

**Rationale**: TransferObjectView, TransferObjectForm, TransferObjectTable all implement `Container`, so they should get the full container action suite plus the page navigation.

## Risks / Trade-offs

- **[Risk] Split container modifies model structure** — Splitting rearranges components into new Groups. If the user does this from the Model Explorer, the Sirius tree editor (if open) may need a refresh. → Mitigation: The `executeInTransaction()` pattern already used ensures EMF notifications propagate to all open editors.

- **[Risk] Copy elements references may not resolve** — `EsmUtils.copyContainer()` calls `fixReferences()` to remap feature references to the target type. If the target type doesn't have matching features, references are dropped silently. → Mitigation: This is the same behavior as in the odesign tree editor — no change in risk.

- **[Trade-off] Context menu complexity** — Adding 4 submenus with multiple items each makes the context menu longer. → Accepted: This matches what users already see in the tree editor, and submenus keep it organized.
