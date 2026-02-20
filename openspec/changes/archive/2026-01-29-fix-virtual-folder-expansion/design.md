# Design: Virtual Folder Expansion in Model Explorer

## Architecture Overview

### Current Tree Structure (Before)
```
TransferObjectType
├── Mapping
├── Generalization(s)
├── DataMember (attribute1)
├── DataMember (attribute2)
├── OneWayRelationMember (relation1)
├── Operation (operation1)
├── TransferObjectView
├── TransferObjectForm
└── TransferObjectTable
```

### Implemented Tree Structure (After)
```
TransferObjectType
├── Mapping
├── Generalization(s)
├── [Attributes]          <-- Virtual folder (expandable)
│   ├── attribute1
│   └── attribute2
├── [Relations]           <-- Virtual folder (expandable)
│   └── relation1
├── [Operations]          <-- Virtual folder (expandable)
│   └── operation1
├── TransferObjectView
├── TransferObjectForm
└── TransferObjectTable
```

## Implemented Solution: Pipelined Content Provider

### Component Stack

```
┌─────────────────────────────────────────────────────┐
│            ModelExplorerView                         │  (Sirius Common Navigator)
├─────────────────────────────────────────────────────┤
│            CommonViewer                              │  (tree viewer)
├─────────────────────────────────────────────────────┤
│   EsmNavigatorContentProvider (ours)                 │  IPipelinedTreeContentProvider2
│   ↓ intercepts and injects virtual folders           │
├─────────────────────────────────────────────────────┤
│   SiriusCommonContentProvider (upstream)             │  (Sirius content provider)
├─────────────────────────────────────────────────────┤
│   AdapterFactoryContentProvider                      │  (EMF content provider)
├─────────────────────────────────────────────────────┤
│   ComposedAdapterFactory                             │  (adapter routing)
└─────────────────────────────────────────────────────┘
```

### Key Components

#### 1. EsmNavigatorContentProvider

Implements `IPipelinedTreeContentProvider2` to intercept content requests from the Common Navigator Framework:

- **`getPipelinedChildren(parent, currentChildren)`**: Intercepts children requests
  - For TransferObjectType/EntityType: Removes DataMember, Relation, Operation elements and adds virtual folders
  - For VirtualFolderNode: Returns the folder's children from the model
  - For other elements: Passes through unchanged

- **`getPipelinedParent(object, suggestedParent)`**: Returns correct parent
  - For children of virtual folders: Returns the virtual folder
  - For virtual folders: Returns the parent type
  - Otherwise: Returns suggested parent

- **`hasChildren(element)`**: Returns true for virtual folders with children

- **`interceptRefresh/interceptUpdate`**: Pass-through (sorting refresh handled separately)

#### 2. VirtualFolderNode

Extends EMF's `ItemProvider` class for EMF integration:

- **Fields**: `parentType` (EObject), `folderType` (enum), child supplier function
- **`getChildren()`**: Returns children dynamically from the model (not cached)
- **`hasChildren()`**: Returns true if non-empty
- **`equals()/hashCode()`**: Based on parent and folder type for tree operations
- **`getAdapter()`**: Returns PropertySource adapter to prevent Properties view errors

#### 3. EsmNavigatorLabelProvider

Provides labels and icons for virtual folders:

- **`getText(element)`**: Returns "Attributes", "Relations", "Operations"
- **`getImage(element)`**: Returns folder icons from plugin resources

#### 4. SortModelActionDelegate (Refresh Integration)

After sorting model elements, refreshes the Model Explorer:

```java
@Override
void process(IAction action, EsmModelResolver modelResolver) {
    // Execute sort in transaction
    domain.getCommandStack().execute(new RecordingCommand(domain) {
        @Override
        protected void doExecute() {
            EsmUtils.sortModelElements(model);
        }
    });

    // Refresh Model Explorer after transaction commits
    PlatformUI.getWorkbench().getDisplay().asyncExec(() -> {
        refreshModelExplorer();
    });
}

private void refreshModelExplorer() {
    IViewPart viewPart = PlatformUI.getWorkbench()
        .getActiveWorkbenchWindow()
        .getActivePage()
        .showView(MODEL_EXPLORER_VIEW_ID);

    IHandlerService handlerService = viewPart.getSite().getService(IHandlerService.class);
    handlerService.executeCommand("org.eclipse.ui.file.refresh", null);
}
```

### Plugin.xml Configuration

```xml
<extension point="org.eclipse.ui.navigator.navigatorContent">
    <navigatorContent
        id="hu.blackbelt.judo.meta.esm.designer.navigatorContent"
        name="ESM Model Content"
        contentProvider="hu.blackbelt.judo.meta.esm.designer.EsmNavigatorContentProvider"
        labelProvider="hu.blackbelt.judo.meta.esm.designer.EsmNavigatorLabelProvider"
        priority="highest"
        activeByDefault="true">
        <triggerPoints>
            <instanceof value="hu.blackbelt.judo.meta.esm.structure.TransferObjectType"/>
            <instanceof value="hu.blackbelt.judo.meta.esm.structure.EntityType"/>
            <instanceof value="hu.blackbelt.judo.meta.esm.designer.VirtualFolderNode"/>
        </triggerPoints>
        <possibleChildren>
            <instanceof value="hu.blackbelt.judo.meta.esm.designer.VirtualFolderNode"/>
            <instanceof value="hu.blackbelt.judo.meta.esm.structure.DataMember"/>
            <instanceof value="hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember"/>
            <instanceof value="hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember"/>
            <instanceof value="hu.blackbelt.judo.meta.esm.operation.Operation"/>
        </possibleChildren>
    </navigatorContent>
    
    <viewerContentBinding viewerId="org.eclipse.sirius.ui.tools.views.model.explorer">
        <includes>
            <contentExtension pattern="hu.blackbelt.judo.meta.esm.designer.navigatorContent"/>
        </includes>
    </viewerContentBinding>
</extension>
```

## Design Decisions

### Why Pipelined Content Provider?

After investigation, we found:
1. Sirius uses its own `ComposedAdapterFactory` that we cannot easily inject into
2. `IPipelinedTreeContentProvider2` is the official Eclipse Common Navigator extension point
3. It allows intercepting and modifying content from upstream providers without replacing them
4. Priority "highest" ensures our provider runs first

### Why Dynamic Children in VirtualFolderNode?

Initial attempts cached children, but this caused issues after sorting:
- Model order changed but cached children remained in old order
- Tree didn't update to show new sort order

Solution: `getChildren()` returns a fresh collection from the model each time, ensuring current order is always displayed.

### Why Execute Refresh Command?

Tried several approaches:
1. **`viewer.refresh()`**: Didn't work - tree viewer not accessible
2. **`interceptRefresh`/`interceptUpdate`**: Performance issues with full refresh
3. **Eclipse refresh command**: Works perfectly - same as manual F5 or right-click Refresh

The `org.eclipse.ui.file.refresh` command is the standard Eclipse way to refresh views.

## Investigation History

### Failed Approaches

1. **EMF Adapter Factory Injection**: Sirius uses its own factory chain
2. **Synthetic EPackage**: Too complex, requires VirtualFolderNode to be an EObject
3. **Custom Notifier Implementation**: ComposedAdapterFactory routing doesn't work for non-EObjects
4. **Session Listener Injection**: Couldn't find the right factory instance
5. **Debounced/Targeted Refresh**: Performance issues or refresh targets didn't contain expected elements

### Key Finding

The critical insight was that `IPipelinedTreeContentProvider2` is designed exactly for this use case - intercepting and modifying tree content in the Common Navigator Framework. Once we implemented it correctly with proper `triggerPoints` and `possibleChildren` configuration, virtual folders worked as expected.

## Files Modified

| File | Purpose |
|------|---------|
| `EsmNavigatorContentProvider.java` | Pipelined content provider |
| `EsmNavigatorLabelProvider.java` | Labels and icons |
| `VirtualFolderNode.java` | Virtual folder node |
| `SortModelActionDelegate.java` | Refresh after sort |
| `OpenClosedProjectActionProvider.java` | Double-click handler |
| `plugin.xml` | Extension point registration |
| `MANIFEST.MF` | Dependencies |
