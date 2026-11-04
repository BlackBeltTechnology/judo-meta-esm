# AGENTS.md — `designer/src/main/java/hu/blackbelt/judo/meta/esm/designer`

Eclipse Sirius UI integration for ESM modeling, navigator tree providers, context menus, and model editing services.

| File | Purpose |
| --- | --- |
| `Activator.java` | OSGi plugin activator for `hu.blackbelt.judo.meta.esm.designer`. Registers `esm.odesign` viewpoint in Sirius `ViewpointRegistry` and attaches `JudoResourceAdapterSessionListener` to open sessions. |
| `EsmContextMenuActionProvider.java` | Populates context menus in Sirius Model Explorer for creating and manipulating ESM model elements. Exports `fillContextMenu(IMenuManager)`. |
| `EsmItemProviderAdapterFactory.java` | EMF.Edit item provider adapter factory providing tree content and labels for ESM metamodel elements and `VirtualFolderNode` items. |
| `EsmNavigatorContentProvider.java` | `IPipelinedTreeContentProvider2` on the Sirius Model Explorer; `getPipelinedChildren`/`getPipelinedElements` regroup raw ESM children so `getElements` and `getChildren` expose attributes, relations, operations under `VirtualFolderNode` groups. `interceptAdd`/`interceptRemove` keep pipelined edits visible — bypassing the interceptors desynchronizes the tree. |
| `EsmNavigatorLabelProvider.java` | `ILabelProvider`/`IStyledLabelProvider` for the Model Explorer: `getStyledText` renders ESM elements and `VirtualFolderNode` groups, `getText` falls back to the generalized `EntityType` FQN when no partner is set, `getImage` selects icon badges, `applyStyles` applies the `BOLD_STYLER` to emphasized nodes. |
| `JudoDesignerResourceAdapter.java` | EMF content adapter listening to resource notifications to maintain relation reciprocity and model constraints via `Services.purifyRelation`. |
| `JudoResourceAdapterSessionListener.java` | Sirius session listener attaching `JudoDesignerResourceAdapter` to loaded semantic resources and injecting virtual folder adapter factory into the editing domain. |
| `OpenClosedProjectActionProvider.java` | Double-click action handler opening closed Eclipse projects in the Model Explorer tree asynchronously via background Job. |
| `Services.java` | Sirius VSM expression services: `createAccess`/`createActor`/`createEntity` create ESM elements, `getUniqueName(NamedElement)` yields collision-free metaclass-based names, `purifyRelation(RelationFeature)` restores reciprocity. `buildListeners(Resource)` and `removeListeners(Resource)` must be called in matched pairs per resource or stale resource adapters leak. |
| `VirtualFolderAdapterFactory.java` | Eclipse platform adapter factory adapting `VirtualFolderNode` instances to `IItemLabelProvider` and `ITreeItemContentProvider`. |
| `VirtualFolderNode.java` | Phantom tree item grouping attributes, relations, operations, columns, filters, and actions in Model Explorer tree. Implements `IAdaptable` and extends EMF `ItemProvider`. |
