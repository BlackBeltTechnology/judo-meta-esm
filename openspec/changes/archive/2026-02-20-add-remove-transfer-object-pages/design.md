## Context

When ESM models are created by external tools, TransferObjectTypes arrive without View/Form/Table containers. Users cannot add visual elements without these containers. The existing `fixTransferUi` always creates all three at once and also syncs names — it doesn't support creating individual containers or cleaning up empty ones.

Current structure in the metamodel:
- `TransferObjectType.view` → `TransferObjectView` (extends Container, holds `components`)
- `TransferObjectType.form` → `TransferObjectForm` (extends Container, holds `components`)
- `TransferObjectType.table` → `TransferObjectTable` (extends Tabular, holds `columns`)

All three are optional 0..1 containment references.

## Goals / Non-Goals

**Goals:**
- Individual add functions per container type, reusable from EsmUtils
- Batch "add all pages" function
- Refactor `fixTransferUi` to delegate to new functions (preserve behavior)
- Empty page detection and cleanup at TransferObjectType, Package, and Model levels
- Context menu actions in both Model Explorer tree and Sirius diagram

**Non-Goals:**
- Auto-populating containers with visual elements (that's `addFeaturesToRepresentations`)
- Changing validation rules for when View/Form/Table are required
- Modifying the metamodel (Ecore)

## Decisions

### 1. Separation of create vs name-sync in EsmUtils

**Decision**: New `addView/addForm/addTable` methods handle creation + initial naming. `fixTransferUi` delegates to these for creation, then always syncs names on all containers (existing or newly created). This preserves exact existing behavior.

```
addView(TO)  → creates if null, sets name/label, returns view
addForm(TO)  → creates if null, sets name/label, returns form
addTable(TO) → creates if null, sets name/label, returns table

addAllPages(TO) → calls addView + addForm + addTable

fixTransferUi(TO) → calls addView + addForm + addTable
                     + syncs name/label on existing ones
                     (identical to current behavior)
```

**Alternative considered**: Having `addView` only create without naming, and always rely on `fixTransferUi` for naming. Rejected because `addView` should produce a ready-to-use container when called standalone.

### 2. Empty page definition

**Decision**: A page is empty when it has no visual content children:
- `TransferObjectView` / `TransferObjectForm`: `getComponents().isEmpty()`
- `TransferObjectTable`: `getColumns().isEmpty()`

Table emptiness is based solely on columns. A table without columns is unusable regardless of filters, operations, or attribute settings.

**Alternative considered**: Including filters/operations in the emptiness check for tables. Rejected — columns are the essential content; filters and operations without columns are meaningless.

### 3. Overloaded `isEmptyPage` using VisualElement base type

**Decision**: Provide a single `isEmptyPage(VisualElement)` method that dispatches based on type, plus type-specific overloads for direct use:

```java
isEmptyPage(TransferObjectView)  → components.isEmpty()
isEmptyPage(TransferObjectForm)  → components.isEmpty()
isEmptyPage(TransferObjectTable) → columns.isEmpty()
```

### 4. `removeEmptyPages` at three levels

**Decision**: Overloaded method operating at three scopes:

```java
removeEmptyPages(TransferObjectType) → nulls empty view/form/table
removeEmptyPages(Package)            → iterates TOs in package
removeEmptyPages(Model)              → iterates all TOs in model
```

Package-level iterates direct children only (not recursive into sub-packages). Model-level uses `eResource().getAllContents()` to find all TOs, matching the existing `fixModel` pattern.

### 5. UI integration — dual surface

**Decision**: Actions appear in both Model Explorer tree (via `EsmContextMenuActionProvider`) and Sirius diagram (via `esm.odesign`).

**Tree menu pattern** (EsmContextMenuActionProvider):
- Add actions in `addTypeActions(menu, TransferObjectType)` with conditional `if (trObj.getView() == null)` checks
- Use `executeInTransaction()` wrapper for model modifications
- "Remove empty pages" on TransferObjectType, Package, and Model nodes

**Sirius diagram pattern** (esm.odesign):
- Add popup menu tools with `preconditionExpression` using AQL calling service methods
- Service methods in `Services.java`: `hasNoView(TO)`, `hasNoForm(TO)`, `hasNoTable(TO)`, `hasAnyMissingPage(TO)`

### 6. Service method naming

**Decision**: Follow existing naming conventions in Services.java:

| Service Method | Purpose | Used By |
|---|---|---|
| `hasNoView(TransferObjectType)` | precondition: view == null | odesign precondition |
| `hasNoForm(TransferObjectType)` | precondition: form == null | odesign precondition |
| `hasNoTable(TransferObjectType)` | precondition: table == null | odesign precondition |
| `hasAnyMissingPage(TransferObjectType)` | precondition: any is null | odesign precondition |
| `addView(TransferObjectType)` | action: create view | odesign action + tree |
| `addForm(TransferObjectType)` | action: create form | odesign action + tree |
| `addTable(TransferObjectType)` | action: create table | odesign action + tree |
| `addAllPages(TransferObjectType)` | action: create all | odesign action + tree |
| `removeEmptyPages(EObject)` | action: cleanup | odesign action + tree |

All delegate to `EsmUtils` after `checkLoaded(self)`.

## Risks / Trade-offs

**[Risk] Refactoring `fixTransferUi` could change subtle behavior** → Mitigated by ensuring the new `addView/addForm/addTable` methods replicate the exact creation logic (factory call, layout setting, name/label pattern). Existing tests for `fixTransferUi` will catch regressions.

**[Risk] "Remove empty pages" could delete containers users intend to populate later** → Mitigated by making it an explicit user action (not automatic). The action label clearly communicates what it does.

**[Risk] Package-level removeEmptyPages not recursive** → Acceptable trade-off. Model-level covers the "clean everything" case. Package-level covers the targeted case. Sub-package recursion adds complexity without clear benefit.
