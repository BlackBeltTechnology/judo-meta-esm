## Why

Users need the ability to collapse groups in the designer UI to manage complex forms with many action groups. When a Group is marked as collapsible, the user can expand/collapse its content at runtime, reducing visual clutter. This is driven by JNG-6371.

## What Changes

- Add a `collapsible` boolean attribute (default: `false`) to the `ui::Group` EClass in the ESM metamodel
- Add a "Collapsible" Yes/No radio control to the Group property sheet in the Sirius designer (in a new dedicated group on the "Group" tab)
- When a group is collapsed, all contained components and actions are hidden, **except** `ActionGroup` instances with `isFloatingActionButton = true` (FABs remain visible)

## Capabilities

### New Capabilities
- `collapsible-group`: Adds collapsible behavior opt-in for ui::Group, including metamodel attribute and designer property control

### Modified Capabilities
- `esm-ui-model`: The `ui::Group` EClass gains a new `collapsible` EBoolean attribute
- `esm-designer-properties`: The Group property page gets a new radio control for the collapsible attribute

## Impact

- `model/model/esm.ecore` — new attribute on `ui::Group`
- `model/model/esm.genmodel` — regenerate EMF code
- `designer/description/esm.odesign` — new property group and control in GroupMain page
- Generated Java classes for Group (EsmPackage, GroupImpl, etc.) will be updated by MWE2 workflow
