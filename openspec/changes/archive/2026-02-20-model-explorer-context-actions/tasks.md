## 1. Setup and Infrastructure

- [x] 1.1 Create `EsmContextMenuActionProvider` class extending `CommonActionProvider` in designer plugin
- [x] 1.2 Register action provider in `plugin.xml` with enablement for all supported element types
- [x] 1.3 Add `viewerActionBinding` to bind the action provider to Model Explorer viewer

## 2. Locate in Diagrams Action

- [x] 2.1 Add `getContainingDiagrams(EObject element)` method to Services.java that returns all diagrams containing the element
- [x] 2.2 Implement diagram type detection (`isDatamodelDiagram`) for sorting Datamodel diagrams first
- [x] 2.3 Create "Locate in Diagrams" action that opens diagram directly if single result
- [x] 2.4 Create selection dialog for multiple diagrams case
- [x] 2.5 Show info message when no diagrams contain the element

## 3. Delete Actions

- [x] 3.1 Implement delete action for EntityType, TransferObjectType, EnumerationType, Annotation
- [x] 3.2 Implement delete action for DataMember (attributes)
- [x] 3.3 Implement delete action for RelationFeature (relations)
- [x] 3.4 Implement delete action for Operation
- [x] 3.5 Implement delete action for EnumLiteral
- [x] 3.6 Add confirmation dialog before all delete operations
- [x] 3.7 Wrap delete operations in RecordingCommand for undo support

## 4. Add Attribute Action

- [x] 4.1 Implement "Add Attribute" action for EntityType/TransferObjectType elements
- [x] 4.2 Implement "Add Attribute" action for Attributes virtual folder (resolve parent type)
- [x] 4.3 Select and reveal new attribute in tree after creation
- [x] 4.4 Show error dialog if creation fails

## 5. Add Relation Actions

- [x] 5.1 Create tree selection dialog for target type selection (reuse candidates from diagram tools)
- [x] 5.2 Implement "Add One-way Relation" action for EntityType/TransferObjectType
- [x] 5.3 Implement "Add One-way Relation" action for Relations virtual folder
- [x] 5.4 Implement "Add Bidirectional Relation" action for EntityType/TransferObjectType
- [x] 5.5 Implement "Add Bidirectional Relation" action for Relations virtual folder
- [x] 5.6 Handle cancel from target selection dialog (cleanup any temporary state)
- [x] 5.7 Select and reveal new relation in tree after creation

## 6. Add Operation Action

- [x] 6.1 Implement "Add Operation" action for EntityType/TransferObjectType elements
- [x] 6.2 Implement "Add Operation" action for Operations virtual folder
- [x] 6.3 Select and reveal new operation in tree after creation

## 7. Add Enum Literal Action

- [x] 7.1 Implement "Add Enum Literal" action for EnumerationType (adds at end of list)
- [x] 7.2 Select and reveal new enum literal in tree after creation

## 8. Context Menu Visibility

- [x] 8.1 Implement `fillContextMenu()` with conditional action visibility based on selection type
- [x] 8.2 Show full action set for EntityType/TransferObjectType (Locate, Add Attribute/Relation/Operation, Delete)
- [x] 8.3 Show enum-specific actions for EnumerationType (Locate, Add Enum Literal, Delete)
- [x] 8.4 Show limited actions for Annotation (Locate, Delete)
- [x] 8.5 Show folder-specific actions for virtual folders (Add Attribute/Relation/Operation only)
- [x] 8.6 Show Delete only for feature elements (DataMember, RelationFeature, Operation, EnumLiteral)

## 9. Additional Features (Added)

- [x] 9.1 Add icons for all menu items
- [x] 9.2 Implement "New Package" action for Model elements
- [x] 9.3 Implement "New Package" action for Package elements  
- [x] 9.4 Implement "Delete Package" action for Package elements
- [x] 9.5 Implement "Open Menu Editor" action for ActorType elements
- [x] 9.6 Implement "Delete Actor" action for ActorType elements
- [x] 9.7 Add enablement for Model, Package, ActorType in plugin.xml

## 10. Testing and Validation

- [ ] 10.1 Test context menu appears for all supported element types
- [ ] 10.2 Test "Locate in Diagrams" with elements in single/multiple/no diagrams
- [ ] 10.3 Test all delete operations with confirmation and undo
- [ ] 10.4 Test all add feature operations with tree reveal
- [ ] 10.5 Test relation target selection dialog matches diagram tool behavior
- [ ] 10.6 Test error handling when creation fails
- [ ] 10.7 Test Package creation on Model and Package elements
- [ ] 10.8 Test "Open Menu Editor" on ActorType elements
