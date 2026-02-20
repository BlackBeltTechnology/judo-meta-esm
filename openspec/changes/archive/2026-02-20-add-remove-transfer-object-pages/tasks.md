## 1. EsmUtils — Add page functions

- [x] 1.1 Add `addView(TransferObjectType)` to `EsmUtils` — creates `TransferObjectView` with `Layout.VERTICAL`, name `<TypeName>_View_Edit`, label `<TypeName> View / Edit` if view is null; returns existing or new view
- [x] 1.2 Add `addForm(TransferObjectType)` to `EsmUtils` — creates `TransferObjectForm` with `Layout.VERTICAL`, name `<TypeName>_Form`, label `<TypeName> Form` if form is null; returns existing or new form
- [x] 1.3 Add `addTable(TransferObjectType)` to `EsmUtils` — creates `TransferObjectTable` with name `<TypeName>_Table`, label `<TypeName> Table` if table is null; returns existing or new table
- [x] 1.4 Add `addAllPages(TransferObjectType)` to `EsmUtils` — calls `addView` + `addForm` + `addTable`
- [x] 1.5 Refactor `fixTransferUi(TransferObjectType)` to delegate creation to `addView`/`addForm`/`addTable`, keeping name/label sync on existing containers

## 2. EsmUtils — Empty page detection and removal

- [x] 2.1 Add `isEmptyPage(TransferObjectView)` — returns `getComponents().isEmpty()`
- [x] 2.2 Add `isEmptyPage(TransferObjectForm)` — returns `getComponents().isEmpty()`
- [x] 2.3 Add `isEmptyPage(TransferObjectTable)` — returns `getColumns().isEmpty()`
- [x] 2.4 Add `removeEmptyPages(TransferObjectType)` — sets view/form/table to null if empty (using `isEmptyPage` checks), skips if already null
- [x] 2.5 Add `removeEmptyPages(Package)` — iterates direct children TransferObjectTypes, calls `removeEmptyPages(TO)` on each
- [x] 2.6 Add `removeEmptyPages(Model)` — uses `eResource().getAllContents()` to find all TransferObjectTypes and call `removeEmptyPages(TO)` on each

## 3. Services.java — Service methods for Sirius

- [x] 3.1 Add precondition methods: `hasNoView(TransferObjectType)`, `hasNoForm(TransferObjectType)`, `hasNoTable(TransferObjectType)`, `hasAnyMissingPage(TransferObjectType)` — each calls `checkLoaded(self)` and returns boolean
- [x] 3.2 Add action methods: `addView(TransferObjectType)`, `addForm(TransferObjectType)`, `addTable(TransferObjectType)`, `addAllPages(TransferObjectType)` — delegate to `EsmUtils`
- [x] 3.3 Add action method: `removeEmptyPages(EObject)` — dispatches to `EsmUtils.removeEmptyPages` based on type (TransferObjectType, Package, or Model)

## 4. Model Explorer tree menu — EsmContextMenuActionProvider

- [x] 4.1 Add "Add View" action on TransferObjectType — conditional on `trObj.getView() == null`, calls `EsmUtils.addView()` in `executeInTransaction()`
- [x] 4.2 Add "Add Form" action on TransferObjectType — conditional on `trObj.getForm() == null`, calls `EsmUtils.addForm()` in `executeInTransaction()`
- [x] 4.3 Add "Add Table" action on TransferObjectType — conditional on `trObj.getTable() == null`, calls `EsmUtils.addTable()` in `executeInTransaction()`
- [x] 4.4 Add "Add All Pages" action on TransferObjectType — conditional on any page being null, calls `EsmUtils.addAllPages()` in `executeInTransaction()`
- [x] 4.5 Add "Remove empty pages" action on TransferObjectType — calls `EsmUtils.removeEmptyPages(trObj)` in `executeInTransaction()`
- [x] 4.6 Add "Remove empty pages" action on Package — calls `EsmUtils.removeEmptyPages(pkg)` in `executeInTransaction()`
- [x] 4.7 Add "Remove empty pages" action on Model — calls `EsmUtils.removeEmptyPages(model)` in `executeInTransaction()`

## 5. Sirius diagram — esm.odesign

- [x] 5.1 Add popup menu tools for "Add View", "Add Form", "Add Table" on TransferObjectType diagram elements with precondition expressions calling `Services.hasNoView()`, `hasNoForm()`, `hasNoTable()`
- [x] 5.2 Add popup menu tool for "Add All Pages" on TransferObjectType with precondition `Services.hasAnyMissingPage()`
- [x] 5.3 Add popup menu tool for "Remove empty pages" on TransferObjectType, Package, and Model diagram elements calling `Services.removeEmptyPages()`

## 6. Testing

- [x] 6.1 Add unit tests for `addView`/`addForm`/`addTable` — verify creation when null, no-op when existing, null-safe naming
- [x] 6.2 Add unit tests for `isEmptyPage` — verify empty/non-empty for each page type, table with filters but no columns
- [x] 6.3 Add unit tests for `removeEmptyPages` — verify per-TO, per-Package (no recursion), per-Model (full recursion)
- [x] 6.4 Verify existing `fixTransferUi` tests still pass after refactoring
