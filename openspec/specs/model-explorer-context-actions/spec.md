# model-explorer-context-actions Specification

## Purpose
Context menu actions for the Model Explorer tree, providing common operations like locating elements in diagrams, adding attributes/relations/operations, deleting elements, and managing enum literals directly from the tree without switching to diagram editors.

## Requirements

### Requirement: Locate element in diagrams
The system SHALL provide a "Locate in Diagrams" context menu action for EntityType, TransferObjectType, EnumerationType, and Annotation elements in the Model Explorer. When invoked, the system SHALL display a list of all diagrams (Datamodel, Actor, etc.) containing the selected element, sorted with Datamodel diagrams first, and open the diagram selected by the user.

#### Scenario: Single diagram contains element
- **WHEN** user right-clicks an EntityType that appears in exactly one diagram
- **AND** selects "Locate in Diagrams"
- **THEN** system opens that diagram directly

#### Scenario: Multiple diagrams contain element
- **WHEN** user right-clicks a TransferObjectType that appears in multiple diagrams
- **AND** selects "Locate in Diagrams"
- **THEN** system displays a selection dialog listing all diagrams containing the element
- **AND** Datamodel diagrams appear first in the list
- **AND** opens the diagram selected by the user

#### Scenario: No diagrams contain element
- **WHEN** user right-clicks an element that does not appear in any diagram
- **AND** selects "Locate in Diagrams"
- **THEN** system displays a message indicating no diagrams contain this element

### Requirement: Delete element from Model Explorer
The system SHALL provide a "Delete" context menu action for EntityType, TransferObjectType, EnumerationType, Annotation, DataMember, RelationFeature, Operation, and EnumLiteral elements in the Model Explorer. The delete operation SHALL use the existing EsmUtils delete methods and be undoable via the EMF command stack.

#### Scenario: Delete entity type
- **WHEN** user right-clicks an EntityType in Model Explorer
- **AND** selects "Delete"
- **AND** confirms the deletion
- **THEN** system removes the EntityType and all its contained features from the model

#### Scenario: Delete attribute
- **WHEN** user right-clicks a DataMember under the Attributes virtual folder
- **AND** selects "Delete"
- **AND** confirms the deletion
- **THEN** system removes the attribute from the parent type

#### Scenario: Delete relation
- **WHEN** user right-clicks a RelationFeature under the Relations virtual folder
- **AND** selects "Delete"
- **AND** confirms the deletion
- **THEN** system removes the relation from the parent type

#### Scenario: Delete operation
- **WHEN** user right-clicks an Operation under the Operations virtual folder
- **AND** selects "Delete"
- **AND** confirms the deletion
- **THEN** system removes the operation from the parent type

#### Scenario: Delete enum literal
- **WHEN** user right-clicks an EnumLiteral under an EnumerationType
- **AND** selects "Delete"
- **AND** confirms the deletion
- **THEN** system removes the enum literal from the enumeration

### Requirement: Add attribute to type
The system SHALL provide an "Add Attribute" context menu action for EntityType, TransferObjectType elements and the Attributes virtual folder. The action SHALL create a new DataMember using the existing EsmUtils.createAttribute method.

#### Scenario: Add attribute via type element
- **WHEN** user right-clicks an EntityType or TransferObjectType
- **AND** selects "Add Attribute"
- **THEN** system creates a new DataMember with a unique default name
- **AND** the new attribute appears under the Attributes virtual folder
- **AND** the new attribute is selected and revealed in the tree

#### Scenario: Add attribute via virtual folder
- **WHEN** user right-clicks the Attributes virtual folder
- **AND** selects "Add Attribute"
- **THEN** system creates a new DataMember on the parent type
- **AND** the new attribute appears in the Attributes folder
- **AND** the new attribute is selected and revealed in the tree

### Requirement: Add one-way relation to type
The system SHALL provide an "Add One-way Relation" context menu action for EntityType, TransferObjectType elements and the Relations virtual folder. The action SHALL prompt user to select a target type using a tree selection dialog (same candidates as diagram tools) and create a new OneWayRelationMember using EsmUtils.createOneWayRelation.

#### Scenario: Add one-way relation via type element
- **WHEN** user right-clicks an EntityType or TransferObjectType
- **AND** selects "Add One-way Relation"
- **THEN** system displays a tree selection dialog showing valid target types
- **AND** creates a new OneWayRelationMember pointing to the selected target
- **AND** the new relation appears under the Relations virtual folder
- **AND** the new relation is selected and revealed in the tree

#### Scenario: Add one-way relation via virtual folder
- **WHEN** user right-clicks the Relations virtual folder
- **AND** selects "Add One-way Relation"
- **THEN** system displays a tree selection dialog showing valid target types
- **AND** creates a new OneWayRelationMember on the parent type
- **AND** the new relation is selected and revealed in the tree

### Requirement: Add bidirectional relation to type
The system SHALL provide an "Add Bidirectional Relation" context menu action for EntityType, TransferObjectType elements and the Relations virtual folder. The action SHALL prompt user to select a target type using a tree selection dialog (same candidates as diagram tools) and create a new TwoWayRelationMember using EsmUtils.createTwoWayRelation.

#### Scenario: Add bidirectional relation via type element
- **WHEN** user right-clicks an EntityType or TransferObjectType
- **AND** selects "Add Bidirectional Relation"
- **THEN** system displays a tree selection dialog showing valid target types
- **AND** creates a new TwoWayRelationMember with opposite end on target type
- **AND** the new relation appears under the Relations virtual folder on both types
- **AND** the new relation is selected and revealed in the tree

#### Scenario: Add bidirectional relation via virtual folder
- **WHEN** user right-clicks the Relations virtual folder
- **AND** selects "Add Bidirectional Relation"
- **THEN** system displays a tree selection dialog showing valid target types
- **AND** creates a new TwoWayRelationMember on the parent type with opposite on target
- **AND** the new relation is selected and revealed in the tree

### Requirement: Add operation to type
The system SHALL provide an "Add Operation" context menu action for EntityType, TransferObjectType elements and the Operations virtual folder. The action SHALL create a new Operation using EsmUtils.createOperation.

#### Scenario: Add operation via type element
- **WHEN** user right-clicks an EntityType or TransferObjectType
- **AND** selects "Add Operation"
- **THEN** system creates a new Operation with a unique default name
- **AND** the new operation appears under the Operations virtual folder
- **AND** the new operation is selected and revealed in the tree

#### Scenario: Add operation via virtual folder
- **WHEN** user right-clicks the Operations virtual folder
- **AND** selects "Add Operation"
- **THEN** system creates a new Operation on the parent type
- **AND** the new operation is selected and revealed in the tree

### Requirement: Add enum literal to enumeration
The system SHALL provide an "Add Enum Literal" context menu action for EnumerationType elements. The action SHALL create a new EnumLiteral with a unique default name.

#### Scenario: Add enum literal
- **WHEN** user right-clicks an EnumerationType
- **AND** selects "Add Enum Literal"
- **THEN** system creates a new EnumLiteral with a unique default name
- **AND** the new literal appears under the enumeration
- **AND** the new literal is selected and revealed in the tree

### Requirement: Context menu visibility based on element type
The system SHALL show only relevant context menu actions based on the selected element type. Actions SHALL be hidden when not applicable to the selection.

#### Scenario: Type element shows all applicable actions
- **WHEN** user right-clicks an EntityType or TransferObjectType
- **THEN** context menu shows: Locate in Diagrams, Add Attribute, Add One-way Relation, Add Bidirectional Relation, Add Operation, Delete

#### Scenario: Enumeration shows enum-specific actions
- **WHEN** user right-clicks an EnumerationType
- **THEN** context menu shows: Locate in Diagrams, Add Enum Literal, Delete

#### Scenario: Annotation shows limited actions
- **WHEN** user right-clicks an Annotation
- **THEN** context menu shows: Locate in Diagrams, Delete

#### Scenario: Attributes folder shows add attribute only
- **WHEN** user right-clicks the Attributes virtual folder
- **THEN** context menu shows: Add Attribute

#### Scenario: Relations folder shows relation actions only
- **WHEN** user right-clicks the Relations virtual folder
- **THEN** context menu shows: Add One-way Relation, Add Bidirectional Relation

#### Scenario: Operations folder shows add operation only
- **WHEN** user right-clicks the Operations virtual folder
- **THEN** context menu shows: Add Operation

#### Scenario: Feature element shows delete only
- **WHEN** user right-clicks a DataMember, RelationFeature, Operation, or EnumLiteral
- **THEN** context menu shows: Delete
