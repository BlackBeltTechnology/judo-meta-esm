# esm-transfer-objects Specification

## Purpose
Defines the transfer object layer of the ESM metamodel — how TransferObjectTypes serve as projections/views of EntityTypes, how features are bound (mapped) between the two layers, and how CRUD capabilities flow from entities through transfer objects. While the `esm-entity-modeling` spec covers the structural metamodel elements, this spec focuses on the mapping semantics and behavioral rules that make the entity-to-transfer-object pattern work.

## Architecture

```
EntityType (persistent domain entity)
│  mapping.target = self
│  attributes: DataMember [STORED]
│  relations: RelationFeature [STORED]
│  operations: Operation [INSTANCE/ABSTRACT]
│
└──── mapped by ────►  TransferObjectType (API projection)
                       │  mapping.target → EntityType
                       │  attributes: DataMember [MAPPED] ──binding──► entity attribute
                       │  relations: OneWayRelationMember [MAPPED] ──binding──► entity relation
                       │  operations: Operation [MAPPED] ──binding──► entity operation
                       │
                       └── Unmapped TransferObjectType (no mapping)
                           │  attributes: DataMember [TRANSIENT]
                           │  relations: OneWayRelationMember [TRANSIENT]
                           │  operations: Operation [STATIC] only
```

### Key Concepts

1. **Mapped TransferObjectType**: Has a `mapping` pointing to an EntityType. Its features can be MAPPED (bound to entity features) or TRANSIENT.
2. **Unmapped TransferObjectType**: No mapping. Can only have TRANSIENT features and STATIC operations. Used for DTOs, command objects, etc.
3. **EntityType**: Always has a self-mapping. IS a TransferObjectType, so it automatically serves as its own projection.

## Requirements

### Requirement: TransferObjectType
The `TransferObjectType` class SHALL represent an API-facing data structure that may optionally be mapped to an EntityType.

#### Key References
| Reference | Target | Containment | Multiplicity | Description |
|-----------|--------|-------------|--------------|-------------|
| `mapping` | Mapping | yes | 0..1 | Optional mapping to entity layer |
| `operations` | Operation | yes | 0..* | Operations on this type |
| `view` | TransferObjectView | yes | 0..1 | View page (see esm-ui-model) |
| `form` | TransferObjectForm | yes | 0..1 | Form page (see esm-ui-model) |
| `table` | TransferObjectTable | yes | 0..1 | Table page (see esm-ui-model) |
| `actorType` | ActorType | no | 0..1 | Associated actor (bidirectional) |

#### CRUD Flags (inherited from Class)
| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `createable` | EBoolean | false | Whether instances can be created |
| `updateable` | EBoolean | false | Whether instances can be updated |
| `deleteable` | EBoolean | false | Whether instances can be deleted |

#### Scenario: Names should be globally unique
- **GIVEN** two TransferObjectTypes in the same model
- **THEN** their names SHOULD be unique (EVL critique: `TransferObjectTypeNamesAreUnique`)

#### Scenario: Mapping target must be EntityType
- **GIVEN** a TransferObjectType with a mapping
- **THEN** the mapping target SHALL be an EntityType (EVL: `TargetOfMappingMustBeEntityType`)

#### Scenario: Unmapped types can only have static operations
- **GIVEN** a TransferObjectType without a mapping
- **THEN** all its operations SHALL be STATIC (EVL: `UnmappedTransferObjectTypeHasStaticOperations`)

### Requirement: Feature binding rules
When a TransferObjectType is mapped to an EntityType, its MAPPED features SHALL be bound to corresponding entity features with strict compatibility rules.

#### Scenario: All required entity features must be bound if creatable
- **GIVEN** a creatable TransferObjectType mapped to an EntityType
- **THEN** all required features of the mapped entity SHALL have corresponding MAPPED features with bindings (EVL: `AllRequiredFeaturesHaveBindingIfCreatable`)

#### Scenario: Attribute binding data type must match
- **GIVEN** a MAPPED DataMember on a TransferObjectType
- **THEN** its `dataType` SHALL match the bound entity attribute's `dataType` (EVL: `BindingDataTypeIsValid`)

#### Scenario: Attribute binding required flag must match
- **GIVEN** a MAPPED DataMember on a TransferObjectType
- **THEN** its `required` flag SHALL match the bound entity attribute's `required` flag (EVL: `MappedAttributeRequiredMatchesBindingRequired`)

#### Scenario: Relation binding cardinality must match
- **GIVEN** a MAPPED OneWayRelationMember on a TransferObjectType
- **THEN** its cardinality SHALL match the bound entity relation's cardinality (EVL: `CardinalityMatchesBindingCardinality`)

#### Scenario: Relation binding target must be compatible
- **GIVEN** a MAPPED OneWayRelationMember binding to entity relation R
- **THEN** the member's target's mapping target SHALL be R's target or a supertype of it (EVL: `BindingTargetIsValid`)

#### Scenario: Each binding must be unique
- **GIVEN** a TransferObjectType with MAPPED features
- **THEN** no two MAPPED attributes SHALL bind to the same entity attribute (EVL: `BindingIsNotMappedByOtherMappedAttribute`)
- **AND** no two MAPPED relations SHALL bind to the same entity relation (EVL: `BindingIsNotMappedByOtherMappedRelation`)

### Requirement: CRUD support resolution
The system SHALL determine which CRUD operations are available on a TransferObjectType based on its mapping, CRUD flags, and context (relation vs. access point).

#### Scenario: Create supported
- **GIVEN** a ReferenceTypedElement (RelationFeature or Access) pointing to a TransferObjectType
- **THEN** create is supported IF the element is createable AND (the relation is composition OR the target type is createable) AND the target has a mapping

#### Scenario: Update supported
- **GIVEN** a TransferObjectType
- **THEN** update is supported IF the type is updateable AND has a mapping

#### Scenario: Delete supported
- **GIVEN** a TransferObjectType
- **THEN** delete is supported IF the type is deleteable AND has a mapping

#### Scenario: Refresh supported
- **GIVEN** a TransferObjectType
- **THEN** refresh is supported IF the type has a mapping

#### Scenario: Set/Unset/Add/Remove reference supported
- **GIVEN** a RelationFeature
- **THEN** set reference is supported IF the relation's containing type is updateable AND the relation is stored (directly or via binding) AND cardinality upper = 1
- **AND** add reference is supported IF similar conditions AND upper != 1

### Requirement: Inheritance rules for TransferObjectType
TransferObjectType inherits features and operations from supertypes. The inheritance system has specific rules about operation compatibility.

#### Scenario: Inherited static operation parameters must be compatible
- **GIVEN** a TransferObjectType inheriting static operations from multiple supertypes
- **THEN** if two inherited static operations have the same name, their parameters SHALL be compatible (EVL: `InheritedStaticOperationParametersAreValid`)

#### Scenario: Multiply inherited operations must be overridden
- **GIVEN** a TransferObjectType inheriting the same non-static operation from multiple paths
- **THEN** the type SHALL provide its own override implementation (EVL: `NeedToOverrideMultipleNonStaticOperationImplementations`)

#### Scenario: Abstract type must have non-abstract subtype
- **GIVEN** an abstract TransferObjectType
- **THEN** it SHOULD have at least one non-abstract subtype (EVL critique: `AbstractTypeHasNonAbstractSubType`)
- **AND** if it is the target of a required relation, it SHALL have a non-abstract subtype (EVL: `RequiredAbstractTypeHasNonAbstractSubType`)

### Requirement: UI page rules for exposed types
TransferObjectTypes exposed through actor types (i.e., used in UI) SHALL have appropriate UI pages defined.

#### Scenario: Output types must have view and table
- **GIVEN** a TransferObjectType used as output type by an operation on a HUMAN actor
- **THEN** it SHALL have a view defined (EVL: `ViewIsDefinedIfOutputType`)
- **AND** it SHALL have a table defined (EVL: `TableIsDefinedIfOutputType`)

#### Scenario: Input types must have form and table
- **GIVEN** a TransferObjectType used as input type by an operation on a HUMAN actor
- **THEN** it SHALL have a form defined (EVL: `FormIsDefinedIfInputType`)
- **AND** it SHALL have a table defined (EVL: `TableIsDefinedIfInputType`)

### Requirement: Transfer object exposure traversal
The system SHALL be able to determine all TransferObjectTypes reachable from an ActorType through its access points and relation chains. This is the "exposure graph" that determines which types need UI pages.

#### Scenario: Direct access exposure
- **GIVEN** an ActorType with an Access pointing to TransferObjectType T
- **THEN** T SHALL be in the actor's exposed types

#### Scenario: Transitive relation exposure
- **GIVEN** TransferObjectType T1 exposed by an actor, with a relation to T2
- **THEN** T2 SHALL also be in the actor's exposed types
- **AND** this traversal SHALL continue recursively through all relation targets

#### Scenario: Operation parameter exposure
- **GIVEN** a TransferObjectType T exposed by an actor, with an operation having input/output of type T2
- **THEN** T2 SHALL also be in the actor's exposed types

### Requirement: Transfer object purification
The system SHALL provide `EsmUtils.purifyTransferObject()` to fix CRUD flags and properties on a TransferObjectType and all its features after structural changes.

#### Scenario: Purify after mapping change
- **WHEN** a TransferObjectType's mapping is added, removed, or changed
- **THEN** `purifyTransferObject()` SHALL update:
  - CRUD flags based on new mapping state
  - All attribute properties via `purifyAttribute()`
  - All relation properties via `purifyRelation()`
