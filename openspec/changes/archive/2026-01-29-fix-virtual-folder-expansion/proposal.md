# Proposal: Fix Virtual Folder Expansion in Model Explorer

## Summary

Add virtual folder nodes (Attributes, Relations, Operations) to the Sirius Model Explorer tree under TransferObjectType and EntityType elements that can be properly expanded to show their children.

## Problem Statement

The goal is to organize the Model Explorer tree so that:
- TransferObjectType/EntityType show virtual folders: Attributes, Relations, Operations
- These folders group the respective model elements
- View, Form, Table remain as siblings (not inside folders)
- Virtual folders should be expandable to reveal their children

**Current State**: Virtual folders appear in the tree with correct labels and icons, BUT they cannot be expanded - no expand arrow is shown and clicking does nothing.

## Solution Implemented

### Architecture

The solution uses Eclipse Common Navigator Framework's **Pipelined Content Provider** pattern (`IPipelinedTreeContentProvider2`):

1. **EsmNavigatorContentProvider** - A pipelined content provider that intercepts the tree content
   - Registered via `org.eclipse.ui.navigator.navigatorContent` extension point
   - Bound to Sirius Model Explorer view (`org.eclipse.sirius.ui.tools.views.model.explorer`)
   - Intercepts children requests via `getPipelinedChildren()` to replace direct children with virtual folders
   - Uses `possibleChildren` binding to declare which child types it handles

2. **VirtualFolderNode** - Virtual folder representation extending EMF's `ItemProvider`
   - Implements `IAdaptable` for Eclipse platform integration
   - Returns children dynamically from the model (not cached) to reflect current order after sorting
   - Proper `equals()`/`hashCode()` implementation for tree operations
   - Provides folder type enum: ATTRIBUTES, RELATIONS, OPERATIONS

3. **EsmNavigatorLabelProvider** - Custom label provider for virtual folders
   - Returns appropriate labels ("Attributes", "Relations", "Operations")
   - Returns folder icons from plugin resources

4. **SortModelActionDelegate** - Modified to refresh Model Explorer after sorting
   - Executes standard Eclipse refresh command (`org.eclipse.ui.file.refresh`)
   - Same effect as right-click "Refresh" or pressing F5

### Key Implementation Details

#### Plugin.xml Configuration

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

#### VirtualFolderNode Dynamic Children

```java
@Override
public EList getChildren() {
    // Return children dynamically from the model to reflect current order after sorting
    Collection<?> childObjects = getChildObjects();
    EList result = new BasicEList<>(childObjects.size());
    result.addAll(childObjects);
    return result;
}
```

#### Sort Action Refresh

```java
private void refreshModelExplorer() {
    try {
        IViewPart viewPart = PlatformUI.getWorkbench()
            .getActiveWorkbenchWindow()
            .getActivePage()
            .showView(MODEL_EXPLORER_VIEW_ID);

        if (viewPart != null) {
            // Execute the standard refresh command (same as F5 or right-click Refresh)
            IHandlerService handlerService = viewPart.getSite().getService(IHandlerService.class);
            if (handlerService != null) {
                handlerService.executeCommand("org.eclipse.ui.file.refresh", null);
            }
        }
    } catch (Exception e) {
        // Silently ignore - refresh is best-effort
    }
}
```

## What Was Tried and Failed (Historical)

### Attempt 1: ITreeItemContentProvider in Adapter Factory
**Approach**: Implemented custom `EsmItemProviderAdapterFactory` that returns virtual folder children via `ITreeItemContentProvider.getChildren()`.

**Result**: Virtual folders showed `toString()` instead of proper labels. The adapter factory wasn't being used for non-EMF objects.

**Why it failed**: `ComposedAdapterFactory` routes adapter requests by EPackage namespace URI. `VirtualFolderNode` has no EPackage, so routing fails.

### Attempt 2-6: Various EMF Adapter Approaches
Multiple attempts to integrate VirtualFolderNode into EMF's adapter system (Notifier implementation, pre-attached adapters, ItemProvider extension, session injection).

**Why they failed**: Sirius Model Explorer uses its own `ComposedAdapterFactory` that doesn't include our custom factories.

### Attempt 7: Intercepting refresh/update in content provider
**Approach**: Added refresh logic in `interceptRefresh()` and `interceptUpdate()` methods to trigger viewer refresh on model changes.

**Why it failed**: Performance issues (too slow with full refresh), and targeted refresh didn't work because the refresh targets didn't contain the ESM types we expected.

## Acceptance Criteria

1. ✅ Virtual folders (Attributes, Relations, Operations) appear under TransferObjectType/EntityType
2. ✅ Virtual folders show expand arrows when they contain children
3. ✅ Clicking to expand reveals the child elements (attributes, relations, operations)
4. ✅ View, Form, Table remain as siblings of the virtual folders
5. ✅ Labels and icons display correctly for all elements
6. ✅ Sort action updates the Model Explorer to reflect new element order
7. ✅ Double-click on closed project opens it
8. ✅ Properties view doesn't show errors for virtual folder nodes
9. ✅ Entity, TransferObject, and Actor names should be displayed in **bold**
10. ✅ Mapped TransferObject should use the correct icon (different from unmapped)
11. ✅ Mapped TransferObject label should show the mapped entity's fully qualified name
12. ✅ Virtual folder labels (Attributes, Relations, Operations) should be displayed in **bold**
13. ✅ Enum and Package names should be displayed in **bold**
14. ✅ FQN in labels should exclude model name (only package hierarchy)
15. ✅ Entity labels should show generalized class FQN (e.g., "EntityName extends Package::ParentEntity")
16. ✅ Children order: Structure (Generalizations), Pages (View, Form, Table), then virtual folders
17. ✅ Mapping element should be hidden from tree (not displayed)
18. ✅ View, Form, Table (Pages) names should be displayed in **bold**
19. ✅ Self-referencing inherited relations should be hidden from tree

## Files Modified

- `designer/plugin.xml` - Added navigator content extension
- `designer/META-INF/MANIFEST.MF` - Added required dependencies
- `designer/src/main/java/hu/blackbelt/judo/meta/esm/designer/EsmNavigatorContentProvider.java` - Pipelined content provider
- `designer/src/main/java/hu/blackbelt/judo/meta/esm/designer/EsmNavigatorLabelProvider.java` - Label provider
- `designer/src/main/java/hu/blackbelt/judo/meta/esm/designer/VirtualFolderNode.java` - Virtual folder node
- `designer/src/main/java/hu/blackbelt/judo/meta/esm/designer/OpenClosedProjectActionProvider.java` - Double-click handler
- `designer-eclipse-runtime/src/main/java/.../SortModelActionDelegate.java` - Refresh after sort
