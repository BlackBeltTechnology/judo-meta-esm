# esm-designer-diagrams Specification

## Purpose
Documents all Sirius visual representations (diagrams, trees, tables) defined in `esm.odesign`, including their tools, creation/deletion operations, preconditions, conditional visual styles, and navigation actions. These representations form the visual editing surface of the ESM designer.

## Architecture

```
esm.odesign (24,439 lines)
├── Viewpoint: "ESM"
│
├── DiagramDescriptions (2)
│   ├── diagramEntity (namespace::Namespace)
│   │   ├── Default Layer (entity modeling)
│   │   ├── Service Layer (transfer objects)
│   │   └── Access Layer (actors, access)
│   └── Measure Diagram (namespace::Namespace)
│
├── TreeDescriptions (5)
│   ├── ModelTree (namespace::Model)
│   ├── ClassTree (structure::TransferObjectType)
│   ├── TransferObjectViewTree (ui::VisualElement)
│   ├── TransferObjectFormTree (ui::VisualElement)
│   └── TransferObjectTableTree (ui::VisualElement)
│
└── EditionTableDescriptions (7)
    ├── Accesspoint Table
    ├── MenuTable (accesspoint::ActorType)
    ├── measureUnitsTable
    ├── EnumLiteralsTable
    ├── AnnotationTable (namespace::Model)
    ├── MimeTypeTable (namespace::Model)
    └── DataTypeTable
```

## Requirements

### Requirement: Entity Diagram (Default Layer)
The `diagramEntity` diagram's Default Layer SHALL provide tools for entity modeling.

#### Node/Edge Creation Tools

| Tool | Type | Precondition | Operation |
|------|------|-------------|-----------|
| Create Attribute | Node creation | (none) | `createAttribute()`, dialog OK when `self.hasDataType()` |
| Create One-Way Association | Edge creation | `preSource.oclIsTypeOf(EntityType) implies preTarget.oclIsTypeOf(EntityType)` | `createOneWayRelation(target)` |
| Create Two-Way Association | Edge creation | (none) | `createTwoWayRelation(target)` |
| Create Action | Node creation | `container.isMapped()` | `createOperation(null)` |
| Create Function | Edge creation | `preSource.isMapped()` | `createOperation(target)` |
| Create Primitive Query | Node creation | (none) | `createQuery()`, dialog OK when `self.hasDataType()` |
| Create Complex Query | Node creation | (none) | `createComplexQuery()` |
| Create Inheritance | Edge creation | `preSource.getSelfAndAllSubClasses()->excludes(preTarget) and preSource.getSuperClasses()->excludes(preTarget)` | `addGeneralization(target)` |

#### Reordering Tools

| Tool | Precondition | Operation |
|------|-------------|-----------|
| Move Attribute Up/Down | `views->size() == 1 and views->first().target.oclIsKindOf(structure::DataFeature)` | `moveUp()` / `moveDown()` |
| Move Relation Up/Down | `views->size() == 1 and views->first().target.oclIsKindOf(structure::RelationFeature)` | `moveUp()` / `moveDown()` |
| Move Operation Up/Down | `views->size() == 1 and views->first().target.oclIsKindOf(operation::Operation)` | `moveUp()` / `moveDown()` |

#### Edit Script Tool
- **Precondition**: `views->size() == 1 and views->first().target.oclIsKindOf(operation::Operation)`
- **Operation**: Opens `ScriptEditorAction`

#### Deletion
- Default layer uses `precondition="aql:false"` on delete — preventing all deletion from this layer
- Filters also use `precondition="aql:false"` — always disabled

### Requirement: Entity Diagram (Service Layer)
The Service Layer SHALL provide tools for transfer object modeling.

#### Node/Edge Creation Tools

| Tool | Precondition | Operation |
|------|-------------|-----------|
| Create TransferObjectType | (none) | `createTransferObject()` |
| Create Mapping | `not preSource.isMapped()` | Creates `structure::Mapping` |
| Create Mixin (Inheritance) | See inheritance rule below | `addGeneralization(target)` |

#### Inheritance Precondition Rule
```
preSource.getSelfAndAllSubClasses()->excludes(preTarget)
  and preSource.getSuperClasses()->excludes(preTarget)
  and (preTarget.isMapped() implies
    (preSource.isMapped()
     and preSource.mapping.target.getSelfAndAllSuperClasses()
         ->includes(preTarget.mapping.target)))
```
This enforces: no cycles, no duplicate inheritance, and mapping compatibility (if the target is mapped, the source must also be mapped and their entity mappings must be in a supertype chain).

#### Double-Click Navigation

| Element | Action |
|---------|--------|
| TransferObjectType | `navigateToClassTree()` — opens the ClassTree representation |
| Transfer Operation (MAPPED) | Shows error dialog ("mapped operations cannot be edited") |
| Transfer Operation (STATIC/INSTANCE) | Opens script editor |
| Inherited Operation | Confirm dialog, then `overrideOperation()` |

#### Deletion Tools

| Tool | Precondition | Operation |
|------|-------------|-----------|
| Delete TransferObjectType | `self.oclIsTypeOf(TransferObjectType)` | `deleteClass()` |
| Delete Mapping | `self.isInTransferObjectType()` | `deleteReference()` |
| Delete Attribute | `self.isInTransferObjectType()` | `deleteAttribute()` |
| Delete Relation | `self.isInTransferObjectType()` | `deleteRelation()` |
| Delete Mixin | (none) | Remove element + `purifyTransferObject()` |
| Delete Operation | (none) | `deleteOperation()` |

#### Reconnection Tools

| Tool | Precondition | Operation |
|------|-------------|-----------|
| Reconnect Mapping Target | (none) | Sets target |
| Reconnect Inheritance Target | No cycles + mapping compatibility check | Sets target |
| Reconnect Relation Target | (none) | Sets target |
| Reconnect Relation Source | (none) | Moves to new source |

#### Context Menu Operations

| Tool | Precondition | Operation |
|------|-------------|-----------|
| Create Attribute (for EntityType) | `getDiagramElementName(views->first()) == 'EntityType'` | `createAttribute()` |
| Create OneWay Relation (for EntityType) | `getDiagramElementName(views->first()) == 'EntityType'` | `createOneWayRelation(target)` |
| Create TwoWay Relation (for EntityType) | `getDiagramElementName(views->first()) == 'EntityType'` | `createTwoWayRelation(target)` |
| Sort Features (for EntityType) | `getDiagramElementName(views->first()) == 'EntityType'` | `sortClassFeatures()` |
| Create Attribute (for TO) | `getDiagramElementName(views->first()) == 'TransferObjectType'` | `createAttribute()` |
| Create OneWay Relation (for TO) | `getDiagramElementName(views->first()) == 'TransferObjectType'` | `createOneWayRelation(target)` |
| Sort Features (for TO) | `getDiagramElementName(views->first()) == 'TransferObjectType'` | `sortClassFeatures()` |
| Create Mapped Attribute (for TO) | TO must be mapped (`self.oclAsType(TransferObjectType).isMapped()`) | `createMappedAttribute()` |
| Create Mapped Relation (for TO) | TO must be mapped | `createMappedRelation()` |
| Create Mapped Operation (for TO) | TO must be mapped | `createMappedOperation()` |
| Add View Page | `self.oclAsType(TransferObjectType).hasNoView()` | `addView()` |
| Add Form Page | `self.oclAsType(TransferObjectType).hasNoForm()` | `addForm()` |
| Add Table Page | `self.oclAsType(TransferObjectType).hasNoTable()` | `addTable()` |
| Add All Pages | `self.oclAsType(TransferObjectType).hasAnyMissingPage()` | `addView()` + `addForm()` + `addTable()` |
| Drop Class to Diagram | `views->forAll(o \| o.target.oclIsKindOf(structure::Class))` | Drag-and-drop from explorer |

### Requirement: Entity Diagram (Access Layer)
The Access Layer SHALL provide tools for actor and access point modeling.

#### Creation Tools

| Tool | Precondition | Operation |
|------|-------------|-----------|
| Create ActorType | (none) | `createActor()` |
| Create Principal | `preTarget.actorType == null` (target has no actor) | Creates principal link |
| Create Access | `preTarget.isMapped()` (target must be mapped) | `createAccess(target)` |

#### Special Operations

| Tool | Precondition | Operation |
|------|-------------|-----------|
| Add All Accessible | `views->first().target.oclIsKindOf(ActorType)` | Iterates `getAccessibleTransferObjects()` and creates access for each |
| Double-Click Actor | (none) | `navigateToActorMenu()` |

#### Deletion

| Tool | Operation |
|------|-----------|
| Delete Principal | Sets principal to null + removes all claims |
| Delete Access | `deleteAccess()` |

### Requirement: Measure Diagram
The Measure Diagram SHALL provide tools for measure and unit modeling.

| Tool | Precondition | Operation |
|------|-------------|-----------|
| Create Measure | (none) | Creates `measure::Measure` |
| Create MeasureDefinitionLink | `preSource.units->size() > 0` | Creates `measure::MeasureDefinitionTerm` |
| Create Unit Table | `self.eInverse(table::DTable)->size() == 0` (no table exists yet) | Creates table representation |
| Delete Measure | `not self.isReferred()` | Deletes measure |
| Delete Unit | `not self.isReferred()` | Deletes unit |

### Requirement: Conditional Visual Styles
The diagrams SHALL use conditional styles to visually encode model state.

#### Class/Type Styles

| Condition | Visual Effect | Meaning |
|-----------|--------------|---------|
| `EntityType` with `abstract` flag | Italic + bold name | Abstract entity |
| `TransferObjectType` with `isMapped()` | Mapped icon overlay | TO is mapped to an entity |
| `ActorType` with `kind == SYSTEM` | Monitor icon | System actor (not human) |

#### Relation Styles

| Condition | Visual Effect | Meaning |
|-----------|--------------|---------|
| MemberType is `DERIVED` | Dashed line | Derived/computed relation |
| `isComposition()` | Filled diamond arrow | Composition (owned lifecycle) |
| `isAggregation()` | Open diamond arrow | Aggregation (shared lifecycle) |
| Lower bound > 0 (`isMemberLowerPositive()`) | Bold label | Mandatory relation |
| MAPPED with `not isValidMapping()` | Error/red color | Invalid binding |

#### Attribute Styles

| Condition | Visual Effect | Meaning |
|-----------|--------------|---------|
| `isMemberRequired()` | Bold label | Required attribute |
| `isReadOnly()` | Read-only icon | Read-only attribute |
| MemberType is `TRANSIENT` | Italic label | Transient attribute |

#### Operation Styles

| Condition | Visual Effect | Meaning |
|-----------|--------------|---------|
| OperationType is `STATIC` | Underlined label | Static operation |
| OperationType is `ABSTRACT` | Italic label | Abstract operation |

#### Access Styles

| Condition | Visual Effect | Meaning |
|-----------|--------------|---------|
| Target `not isMapped()` | Error/red color | Invalid access (target not mapped) |

#### CRUD Decoration Icons

| Decoration | Condition | Icon |
|-----------|-----------|------|
| `C_ClassCreateable` | `element.createable and element.isMapped()` | Create icon |
| `B_ClassUpdateable` | `element.updateable and element.isMapped()` | Update icon |
| `A_ClassDeleteable` | `element.deleteable and element.isMapped()` | Delete icon |

### Requirement: Tree Representations

#### ClassTree
The `ClassTree` SHALL display the structure of a `TransferObjectType` with popup menu operations.

| Tool | Precondition | Operation |
|------|-------------|-----------|
| Create Attribute | (none) | `createAttribute()`, dialog OK when `self.hasDataType()` |
| Create Unidirectional Association | `self.oclIsTypeOf(EntityType)` | `createOneWayRelation(target)` |
| Create Bidirectional Association | `self.oclIsTypeOf(EntityType)` | `createTwoWayRelation(target)` |
| Create Action | (none) | `createOperation(null)` |
| Create Function | (none) | `createOperation(output)` |
| Create Relation (for TO) | `self.oclIsTypeOf(TransferObjectType)` | `createOneWayRelation(target)` |
| Sort Features | (none) | `sortClassFeatures()` |

#### TransferObjectViewTree / FormTree / TableTree
The page trees SHALL provide a hierarchical view of UI components with full editing capabilities.

##### Component Creation (Popup Menus)

| Tool | Precondition | Creates |
|------|-------------|---------|
| Add Feature from TO | `self.isContainerType()` | DataField/TabularReferenceField from selection |
| Add Column from TO | `self.oclIsKindOf(TabularReferenceField) and self.isTable()` | DataColumn from selection |
| Add Action from TO | `self.oclIsKindOf(ActionGroup)` | ActionButton from selection |
| Create TextField | `self.isContainerType()` | `ui::TextField` |
| Create Divider | `self.isContainerType()` | `ui::Divider` |
| Create Icon | `self.isContainerType()` | `ui::IconElement` |
| Create Placeholder | `self.isContainerType()` | `ui::Spacer` |
| Create ActionGroup | `self.isContainerType()` | `ui::ActionGroup` |
| Create Group | `self.isContainerType() or self.oclIsKindOf(SwitchView)` | `ui::Group` |
| Create Tabbar | `self.isContainerType()` | `ui::Tabbar` |
| Create Stepper | `self.isContainerType() and false` (DISABLED) | `ui::Stepper` |
| Split Horizontal/Vertical | `self.isContainerType() or self.oclIsKindOf(SwitchView)` | Splits container |
| Copy Containers | `self.isContainerType()` | Copies from selection dialog |

##### Tabular Operations

| Tool | Precondition | Operation |
|------|-------------|-----------|
| Add Column | `self.isTabularType()` | Column from attribute selection |
| Add Column from Target Table | `self.isTabularReferenceFieldWithTargetTable()` | Column from target's table |
| Add Table Actions | `self.isTabularType()` | Operations from owner TO |
| Add Filter | `self.isTabularType()` | Filter from attribute selection |
| Add Filter from Target Table | `self.isTabularReferenceFieldWithTargetTable()` | Filter from target's table |

##### Drag-and-Drop

| Drop Target | Precondition | Operation |
|-------------|-------------|-----------|
| Tabular | `newContainer.oclIsKindOf(ui::Tabular)` | Move component into tabular |
| Container | `newContainer.oclIsKindOf(ui::Container)` | Move component into container |
| SwitchView | `newContainer.oclIsKindOf(ui::SwitchView)` | Move component into switch view |
| ActionGroup | `newContainer.oclIsKindOf(ui::ActionGroup)` | Move component into action group |

##### Deletion Rules
- Components (`self.oclIsKindOf(ui::Component)`) — deletable
- Virtual folder nodes — `precondition="aql:false"` (non-deletable)
- Menu items — `precondition="aql:self.oclIsTypeOf(MenuItemGroup) or self.oclIsTypeOf(MenuItemOperation)"` (only groups and operations, not the root)

### Requirement: Edition Table Representations

#### Singleton Prevention
Several edition tables SHALL prevent duplicate creation:

| Table | Precondition |
|-------|-------------|
| MenuTable | `self.eInverse(table::DTable)->size() == 0` |
| measureUnitsTable | `self.eInverse(table::DTable)->size() == 0` |
| AnnotationTable | `self.hasNoAnnotationTableRepresentation()` |
| MimeTypeTable | `self.hasNoMimeTypeTableRepresentation()` |
