## Why

The Model Explorer tree is difficult to navigate when searching for specific elements. Closed nodes hide content from standard tree search, requiring manual expansion of potentially many branches. Users need a way to quickly locate entities, transfer objects, actors, and other elements by name without knowing their exact location in the hierarchy.

## What Changes

- Add a search/filter text field at the top of the Model Explorer view
- Implement substring matching against fully qualified names (FQ names) of model elements
- Filter the tree to show only matching elements and their parent hierarchy (path to root)
- Add an "Include Features" toggle to extend search scope to attributes, relations, and operations
- Require minimum 3 characters before search activates (prevents overly broad results)
- When search is active, non-matching branches are hidden; clearing search restores full tree

## Capabilities

### New Capabilities
- `model-explorer-search`: Search/filter functionality for the Model Explorer tree view with substring matching on FQ names, configurable scope (elements only vs. including features), and filtered tree display showing matches with their parent hierarchy

### Modified Capabilities
<!-- None - this is additive functionality to the Model Explorer -->

## Impact

- **UI**: Model Explorer view in the Sirius designer gains a search box and toggle control
- **Code**: New search logic in the designer plugin, tree content provider modifications to support filtering
- **Performance**: Search operates on in-memory model; should be fast but needs efficient implementation for large models
- **User workflow**: Non-breaking addition; tree behaves normally when search is empty
