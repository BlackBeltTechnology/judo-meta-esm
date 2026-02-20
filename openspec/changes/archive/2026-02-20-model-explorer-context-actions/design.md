## Context

The Model Explorer uses Eclipse's Common Navigator Framework (CNF) extended with Sirius. The project already has:
- `EsmNavigatorContentProvider` - Pipelined content provider that injects virtual folders (Attributes, Relations, Operations)
- `EsmNavigatorLabelProvider` - Styled labels for model elements
- `OpenClosedProjectActionProvider` - Existing `CommonActionProvider` template (currently only handles double-click)
- `VirtualFolderNode` - Wrapper for virtual folder groupings
- `Services.java` - Element creation/deletion methods reusable from diagram context menus

The viewer ID is `org.eclipse.sirius.ui.tools.views.model.explorer`.

## Goals / Non-Goals

**Goals:**
- Add context menu actions to Model Explorer for entities, transfer objects, enums, annotations, and their features
- Implement "Locate in Diagrams" action that lists and opens Datamodel diagrams containing the element
- Provide "Add Feature" actions (attribute, relation, operation) on type elements and virtual folders
- Provide "Delete" action for elements and features
- Reuse existing `Services.java` / `EsmUtils` methods for create/delete operations

**Non-Goals:**
- Modifying the tree structure or virtual folder organization
- Adding toolbar actions (only context menu)
- Supporting multi-selection operations (single selection only for initial implementation)
- Adding undo/redo beyond what EMF command stack provides

## Decisions

### 1. New ActionProvider Class

**Decision:** Create `EsmContextMenuActionProvider extends CommonActionProvider`

**Rationale:** Follows the same pattern as existing `OpenClosedProjectActionProvider`. CNF's `CommonActionProvider` is the standard extension point for adding context menu actions to navigator views.

**Alternative considered:** Using Eclipse Commands/Handlers with popup menu contributions - rejected because CNF action providers integrate more naturally with the Model Explorer and allow direct access to selection.

### 2. Plugin Registration Pattern

**Decision:** Register action provider in `plugin.xml` with enablement conditions for all supported types:

```xml
<actionProvider
    id="hu.blackbelt.judo.meta.esm.designer.contextMenuAction"
    class="hu.blackbelt.judo.meta.esm.designer.EsmContextMenuActionProvider">
  <enablement>
    <or>
      <instanceof value="hu.blackbelt.judo.meta.esm.structure.TransferObjectType"/>
      <instanceof value="hu.blackbelt.judo.meta.esm.structure.EntityType"/>
      <instanceof value="hu.blackbelt.judo.meta.esm.type.EnumerationType"/>
      <instanceof value="hu.blackbelt.judo.meta.esm.namespace.Annotation"/>
      <instanceof value="hu.blackbelt.judo.meta.esm.designer.VirtualFolderNode"/>
      <instanceof value="hu.blackbelt.judo.meta.esm.structure.DataMember"/>
      <instanceof value="hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember"/>
      <instanceof value="hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember"/>
      <instanceof value="hu.blackbelt.judo.meta.esm.operation.Operation"/>
      <instanceof value="hu.blackbelt.judo.meta.esm.type.EnumLiteral"/>
    </or>
  </enablement>
</actionProvider>
```

**Rationale:** CNF evaluates enablement before showing the provider. This filters to only relevant element types.

### 3. Menu Structure

**Decision:** Organize actions by type:

| Selection Type | Menu Actions |
|----------------|--------------|
| EntityType, TransferObjectType | Locate in Diagrams, Add Attribute, Add One-way Relation, Add Bidirectional Relation, Add Operation, Delete |
| EnumerationType | Locate in Diagrams, Add Enum Literal, Delete |
| Annotation | Locate in Diagrams, Delete |
| VirtualFolderNode (Attributes) | Add Attribute |
| VirtualFolderNode (Relations) | Add One-way Relation, Add Bidirectional Relation |
| VirtualFolderNode (Operations) | Add Operation |
| DataMember, RelationFeature, Operation, EnumLiteral | Delete |

**Rationale:** Mirrors the actions available in diagram context menus for consistency.

### 4. Locate in Diagrams Implementation

**Decision:** Create new `Services.java` method `getContainingDiagrams(EObject element)` that returns list of `DRepresentation` (all diagram types) containing the element. Results are sorted with Datamodel diagrams first, then other diagram types. Show selection dialog if multiple diagrams, open directly if single.

**Implementation approach:**
```java
public static List<DRepresentation> getContainingDiagrams(EObject element) {
    Session session = SessionManager.INSTANCE.getSession(element);
    Collection<DRepresentation> representations = 
        DialectManager.INSTANCE.getAllRepresentations(session);
    return representations.stream()
        .filter(r -> containsElement(r, element))
        .sorted((a, b) -> {
            // Datamodel diagrams first
            boolean aIsDatamodel = isDatamodelDiagram(a);
            boolean bIsDatamodel = isDatamodelDiagram(b);
            if (aIsDatamodel && !bIsDatamodel) return -1;
            if (!aIsDatamodel && bIsDatamodel) return 1;
            return a.getName().compareTo(b.getName());
        })
        .collect(Collectors.toList());
}
```

**Rationale:** Users primarily work with Datamodel diagrams, so these appear first. Actor diagrams and other types are still accessible but lower in the list.

### 5. Element Creation via Command Stack

**Decision:** Wrap all create/delete operations in EMF Commands via `TransactionalEditingDomain`:

```java
Session session = SessionManager.INSTANCE.getSession(element);
TransactionalEditingDomain domain = session.getTransactionalEditingDomain();
domain.getCommandStack().execute(new RecordingCommand(domain) {
    @Override
    protected void doExecute() {
        EsmUtils.createAttribute(transferObject);
    }
});
```

**Rationale:** Ensures operations are undoable and properly integrated with Sirius session management.

**Alternative considered:** Calling Services methods directly - rejected because it bypasses command stack and undo support.

### 6. Virtual Folder Parent Resolution

**Decision:** Use `VirtualFolderNode.getParentObject()` to get the owning TransferObjectType/EntityType when actions are invoked on virtual folders.

**Rationale:** Virtual folders already store their parent reference. This provides clean access to the container for create operations.

## Risks / Trade-offs

| Risk | Mitigation |
|------|------------|
| Diagram lookup may be slow for large models with many representations | Cache representation list per session, invalidate on diagram changes |
| Virtual folder actions require parent type resolution | VirtualFolderNode already stores parent reference |
| Delete actions need confirmation | Show confirmation dialog before delete, especially for types with dependents |
| Bidirectional relation creation needs target selection | Show element selection dialog (same as diagram tool) |

### 7. Target Selection Dialog for Relations

**Decision:** Use Sirius `TreeSelectionDialog` or EMF-based element picker to show hierarchical selection of target types, matching the same candidates as diagram tools use (via `getEntityTypesAndNamespaces()` / `getTransferObjectTypesAndNamespaces()` AQL expressions).

**Rationale:** Provides consistent UX with diagram tools. Tree-based selection allows navigating package hierarchy.

### 8. Delete Confirmation

**Decision:** Show confirmation dialog before delete operations. Dialog includes element name and type.

**Rationale:** Prevents accidental deletion. Consistent with standard Eclipse behavior.

### 9. Post-Creation Behavior

**Decision:** After creating a new element, select and reveal it in the Model Explorer tree.

**Rationale:** Provides immediate visual feedback and allows user to rename or further edit the new element.

## Resolved Questions

1. ~~Should "Locate in Diagrams" also find elements in Actor diagrams?~~ **Yes** - all diagram types, with Datamodel diagrams listed first.
2. ~~Should delete confirmation show dependent elements?~~ **Yes** - show confirmation dialog.
3. ~~Target selection for relations~~ - Use tree selection dialog matching diagram tool candidates.
