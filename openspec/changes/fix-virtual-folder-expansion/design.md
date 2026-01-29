# Design: Virtual Folder Expansion in Model Explorer

## Architecture Overview

### Current Tree Structure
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

### Desired Tree Structure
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

## Component Analysis

### Sirius Model Explorer Stack

```
┌─────────────────────────────────────────┐
│         ModelExplorerView               │  (extends CommonNavigator)
├─────────────────────────────────────────┤
│         CommonViewer                    │  (tree viewer)
├─────────────────────────────────────────┤
│    AdapterFactoryContentProvider        │  (content/label provider)
├─────────────────────────────────────────┤
│       ComposedAdapterFactory            │  (adapter routing)
├─────────────────────────────────────────┤
│    EsmItemProviderAdapterFactory        │  (our factory - registered)
│    ReflectiveItemProviderAdapterFactory │  (fallback)
│    Other registered factories...        │
└─────────────────────────────────────────┘
```

### Adapter Factory Routing Logic

```java
// ComposedAdapterFactory.adapt(Object object, Object type)
1. if (object instanceof EObject) {
     String nsURI = ((EObject)object).eClass().getEPackage().getNsURI();
     AdapterFactory factory = getFactoryForPackage(nsURI);
     return factory.adapt(object, type);
   }

2. if (object instanceof Notifier) {
     // Check eAdapters() for existing adapter
     Adapter existing = EcoreUtil.getExistingAdapter((Notifier)object, type);
     if (existing != null) return existing;
     
     // Route by package (but Notifier without EObject has no package!)
     // Falls through to...
   }

3. // Iterate all registered factories
   for (AdapterFactory factory : factories) {
     Object adapter = factory.adapt(object, type);
     if (adapter != null) return adapter;
   }

4. return null;  // No adapter found
```

**Problem Point**: Step 3 should find our factory, but either:
- Sirius uses a different `ComposedAdapterFactory` instance
- Our factory's `adapt(Object, Object)` method isn't returning the right thing
- Something else in the chain is short-circuiting

## Technical Investigation Needed

### Question 1: Which ComposedAdapterFactory?

Sirius Model Explorer may use:
- A global `ComposedAdapterFactory` from registry
- A session-specific factory
- A view-specific factory
- Something created internally by `CommonNavigator`

**Investigation**: Add logging to trace factory creation and usage.

### Question 2: ContentProvider Chain

`CommonNavigator` uses the Common Navigator Framework which can have multiple content providers. Need to understand:
- Which content providers are active for the Model Explorer view?
- In what order are they consulted?
- Does Sirius's content provider handle all objects?

**Investigation**: Check Sirius plugin.xml for navigator content extensions.

### Question 3: Adapter Lookup Path

When `hasChildren(virtualFolder)` is called:
1. What content provider receives the call?
2. Does it call `adapterFactory.adapt()`?
3. If yes, which factory is queried?
4. What does `adapt()` return?

**Investigation**: Step through debugger or add trace logging.

## Potential Solutions

### Solution A: Synthetic EPackage for Virtual Folders

Create a dynamic EPackage/EClass at runtime for VirtualFolderNode:

```java
// During plugin activation
EPackage virtualPkg = EcoreFactory.eINSTANCE.createEPackage();
virtualPkg.setNsURI("http://blackbelt.hu/judo/meta/esm/virtualfolder");
virtualPkg.setNsPrefix("vf");

EClass virtualFolderClass = EcoreFactory.eINSTANCE.createEClass();
virtualFolderClass.setName("VirtualFolder");
virtualPkg.getEClassifiers().add(virtualFolderClass);

// Register with global registry
EPackage.Registry.INSTANCE.put(virtualPkg.getNsURI(), virtualPkg);

// Register our adapter factory for this package
// ... via extension point or programmatically
```

**Pros**: Works with EMF routing
**Cons**: Complex, requires VirtualFolderNode to be an EObject

### Solution B: Custom Sirius Session Listener

Hook into Sirius session to get the actual `ComposedAdapterFactory` and add our factory:

```java
public class EsmSessionListener implements SessionManagerListener {
    @Override
    public void notifyAddSession(Session session) {
        // Find the ACTUAL adapter factory Sirius uses
        // This might require reflection or internal API access
        ComposedAdapterFactory factory = findSiriusAdapterFactory(session);
        factory.addAdapterFactory(new EsmItemProviderAdapterFactory());
    }
}
```

**Pros**: Direct injection
**Cons**: Depends on finding the right factory instance

### Solution C: Replace Content Provider

Provide our own content provider that completely handles ESM model elements:

```xml
<extension point="org.eclipse.ui.navigator.navigatorContent">
   <navigatorContent
         id="hu.blackbelt.esm.content"
         contentProvider="EsmContentProvider"
         priority="highest"
         activeByDefault="true">
      <triggerPoints>
         <instanceof value="org.eclipse.sirius.ui.tools.internal.views.common.navigator.SiriusCommonContentProvider"/>
      </triggerPoints>
   </navigatorContent>
</extension>
```

**Pros**: Full control
**Cons**: Need to handle ALL content, not just virtual folders

### Solution D: Sirius Extension Point

Check if Sirius has specific extension points for customizing Model Explorer content.

**Investigation needed**: Review Sirius documentation and plugin.xml schema.

## Recommended Next Steps

1. **Debug First**: Add trace logging to understand the exact flow when clicking on a virtual folder
2. **Find the Factory**: Identify which `ComposedAdapterFactory` instance Sirius Model Explorer uses
3. **Test Direct Injection**: If we can find the factory, test adding our factory directly
4. **Consider Sirius Grouping**: Evaluate if Sirius's built-in grouping feature can solve this

## Risk Assessment

| Risk | Impact | Mitigation |
|------|--------|------------|
| Sirius internal API changes | High | Pin Sirius version, add tests |
| Performance with large models | Medium | Lazy loading, caching |
| Conflict with other extensions | Low | Careful priority configuration |
