## Why

**JIRA:** [JNG-6376](https://blackbelt.atlassian.net/browse/JNG-6376) — *judo-designer should have the option to create view, form, table transfer objects*
- **Type:** Task | **Priority:** Moderate | **Status:** To Do
- **Reporter:** Gábor Flórián | **Assignee:** Róbert Csákány
- **Sprint:** JNG Sprint 27

When ESM models are created by external tools (e.g. code-first compilation), TransferObjectTypes often lack View, Form, and Table container objects. Without these containers, users cannot add visual elements in the designer. There is also no way to clean up empty containers that were created but never populated.

## What Changes

- Add individual `addView`, `addForm`, `addTable` utility functions to `EsmUtils` that create the respective container if missing
- Add `addAllPages` function that creates all three containers at once
- Refactor existing `fixTransferUi` to delegate to the new individual functions
- Add `isEmptyPage` overloads to check whether a View, Form, or Table has no visual content
- Add `removeEmptyPages` overloads operating on TransferObjectType, Package, and Model levels
- Expose "Add View", "Add Form", "Add Table", "Add All Pages" actions in both the Model Explorer tree menu and Sirius diagram context menu for TransferObjectType (conditionally shown when the container is missing)
- Expose "Remove empty pages" action in both tree menu and Sirius diagram for TransferObjectType, Package, and Model

## Capabilities

### New Capabilities
- `add-transfer-object-pages`: Utility functions and UI actions for adding View/Form/Table containers to TransferObjectTypes
- `remove-empty-pages`: Utility functions and UI actions for removing empty (no visual content) View/Form/Table containers

### Modified Capabilities
- `designer`: New context menu actions in tree and diagram for adding/removing pages

## Impact

- `EsmUtils.java` — New utility functions, refactor of `fixTransferUi` to delegate
- `Services.java` — New service methods for Sirius diagram preconditions and actions
- `EsmContextMenuActionProvider.java` — New tree menu actions
- `esm.odesign` — New diagram context menu tool entries
- Existing callers of `fixTransferUi` are unaffected (behavior preserved via delegation)
