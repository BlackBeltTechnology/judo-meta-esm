# esm-entity-modeling Specification

## Purpose
Defines the core data structure modeling capabilities of the ESM metamodel — entity types, data members (attributes), relation features (one-way and two-way), inheritance via generalization, mapping between entity and transfer object layers, invariant constraints, sequences, static data, and static navigation. This is the heart of the domain model.

## Architecture

### Class Hierarchy

```
Class (abstract, extends Type)
├── attributes: DataFeature [0..*]          (containment)
├── relations: RelationFeature [0..*]       (containment)
├── generalizations: Generalization [0..*]  (containment)
├── createable, updateable, deleteable      (CRUD flags)
│
├── TransferObjectType (concrete)
│   ├── mapping: Mapping [0..1]             (containment)
│   ├── operations: Operation [0..*]        (containment)
│   ├── view, form, table                   (UI pages)
│   └── actorType ↔ ActorType.principal     (bidirectional)
│
└── EntityType (extends TransferObjectType)
    ├── abstract: EBoolean
    ├── constraints: InvariantConstraint [0..*]
    └── sequences: EntitySequence [0..*]
```

Key design: `EntityType extends TransferObjectType`. This means every entity IS a transfer object — it can have its own view/form/table pages and mapped operations. The `mapping` on an EntityType always points to itself.

### Feature Hierarchy

```
QueryFeature (abstract, NamedElement)
├── isQuery: EBoolean
│
├── PrimitiveTypedElement (abstract)
│   ├── required: EBoolean
│   ├── dataType → Primitive
│   │
│   ├── DataFeature (abstract) ── for attributes
│   │   ├── defaultExpression: DataExpression
│   │   └── DataMember (concrete)
│   │       ├── identifier, memberType, getterExpression, binding
│   │       └── inherited: InheritedDataFeatureReference
│   │
│   └── StaticData ── namespace-level computed primitives
│
├── ReferenceTypedElement (abstract, extends Cardinality + ClassReference)
│   ├── target → Class
│   ├── createable, updateable, deleteable, exportable
│   │
│   ├── RelationFeature (abstract) ── for relations
│   │   ├── memberType, relationKind, rangeType
│   │   ├── reverseCascadeDelete
│   │   ├── defaultExpression, rangeExpression
│   │   │
│   │   ├── OneWayRelationMember (concrete)
│   │   │   ├── getterExpression, binding
│   │   │   └── inherited: InheritedRelationFeatureReference
│   │   │
│   │   └── TwoWayRelationMember (concrete)
│   │       ├── primary: EBoolean
│   │       └── partner ↔ TwoWayRelationMember
│   │
│   ├── StaticNavigation ── namespace-level computed references
│   └── Access ── actor access points (see esm-access-control)
│
└── (Parameter also extends ReferenceTypedElement, see esm-operations)
```

### Key Enums

| Enum | Values | Used By |
|------|--------|---------|
| `MemberType` | STORED, DERIVED, MAPPED, TRANSIENT | DataMember, RelationFeature |
| `RelationKind` | ASSOCIATION, COMPOSITION, AGGREGATION | RelationFeature |
| `RangeType` | ANY, DERIVED | RelationFeature, Parameter |

## Requirements

### Requirement: EntityType
The `EntityType` class SHALL represent persistent domain entities. It extends `TransferObjectType` and adds support for abstract types, constraints, and sequences.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `abstract` | EBoolean | 1..1 | false | Whether the entity is abstract |

#### References (own, beyond TransferObjectType)
| Reference | Target | Containment | Multiplicity | Description |
|-----------|--------|-------------|--------------|-------------|
| `constraints` | InvariantConstraint | yes | 0..* | Validation constraints |
| `sequences` | EntitySequence | yes | 0..* | Auto-increment sequences |

#### Scenario: EntityType must have self-mapping
- **GIVEN** an EntityType
- **THEN** it SHALL have a `mapping` whose target points to itself (EVL: `EntityTypeHasMapping`)

#### Scenario: EntityType names should be globally unique
- **GIVEN** two EntityTypes in the same model
- **THEN** their names SHOULD be unique across the entire model (EVL critique: `EntityTypeNamesAreUnique`)

#### Scenario: Abstract entity must have abstract operations only
- **GIVEN** an EntityType with an abstract Operation
- **THEN** the EntityType SHALL be marked as abstract (EVL: `EntityTypeMustBeAbstractIfAnOperationIsAbstract`)

### Requirement: MemberType semantics
The `MemberType` enum SHALL define four storage/computation modes for data members and relation features.

#### MemberType: STORED
- The value is persisted in the data store
- The containing class SHALL be an EntityType (for DataMember)
- Binding SHALL point to itself

#### MemberType: DERIVED
- The value is computed at runtime via a `getterExpression`
- Cannot be required (for DataMember)
- Cannot be an identifier (for DataMember)
- Cannot be composition (for RelationFeature)
- Target must have mapping (for RelationFeature)

#### MemberType: MAPPED
- The value is mapped from an entity feature to a transfer object feature
- Container SHALL be a TransferObjectType (not EntityType)
- Container SHALL have a mapping
- `binding` SHALL reference the source entity feature
- Data type / cardinality SHALL match the binding

#### MemberType: TRANSIENT
- The value exists only in memory, not persisted
- Container SHALL be a TransferObjectType (not EntityType)
- Cannot be an identifier (for DataMember)

### Requirement: DataMember (attributes)
The `DataMember` class SHALL represent a primitive-typed attribute on a Class.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `identifier` | EBoolean | 1..1 | false | Whether this is an identifier attribute |
| `memberType` | MemberType | 1..1 | STORED | Storage mode |
| `getterExpression` | DataExpression | 0..1 | - | Computation expression (for DERIVED) |
| `required` | EBoolean | 1..1 | false | Whether the attribute is mandatory (inherited) |

#### References
| Reference | Target | Containment | Multiplicity | Description |
|-----------|--------|-------------|--------------|-------------|
| `dataType` | Primitive | no | 1..1 | The primitive type (inherited from PrimitiveTypedElement) |
| `binding` | DataFeature | no | 0..1 | Binding to entity attribute (for MAPPED) |
| `inherited` | InheritedDataFeatureReference | yes | 0..1 | Reference to inherited feature |

#### Scenario: Attribute names unique including inherited
- **GIVEN** a DataFeature on a Class
- **THEN** its name SHALL be unique among own and inherited attribute names (EVL: `InheritedNamesAndOwnAttributeNamesAreUnique`)

#### Scenario: STORED attribute must be in EntityType
- **GIVEN** a DataMember with memberType STORED
- **THEN** its container SHALL be an EntityType (EVL: `ContainerIsEntityTypeIfStored`)

#### Scenario: STORED identifier cannot have scale
- **GIVEN** a STORED DataMember that is an identifier with a NumericType
- **THEN** the numeric type's scale SHALL be 0 (EVL: `IdentifierCannotBeNumberWithScale`)

#### Scenario: DERIVED attribute must have getter
- **GIVEN** a DataMember with memberType DERIVED
- **THEN** `getterExpression` SHALL NOT be empty (EVL: `GetterIsNotEmptyIfTypeIsDerived`)

#### Scenario: DERIVED attribute cannot be required
- **GIVEN** a DataMember with memberType DERIVED
- **THEN** `required` SHALL be false (EVL: `DerivedDataMemberCannotBeRequired`)

#### Scenario: MAPPED attribute must have valid binding
- **GIVEN** a DataMember with memberType MAPPED
- **THEN** `binding` SHALL be set (EVL: `BindingIsDefinedIfMapped`)
- **AND** binding SHALL be a feature of the container's mapping target (EVL: `BindingIsValid`)
- **AND** binding data type SHALL match member data type (EVL: `BindingDataTypeIsValid`)
- **AND** binding SHALL NOT be mapped by another member (EVL: `BindingIsNotMappedByOtherMappedAttribute`)
- **AND** container SHALL have a mapping (EVL: `ContainerHasMappingIfMapped`)

#### Scenario: TRANSIENT attribute cannot be in EntityType
- **GIVEN** a DataMember with memberType TRANSIENT
- **THEN** its container SHALL NOT be an EntityType (EVL: `ContainerIsNotEntityTypeIfTransient`)

### Requirement: RelationFeature (relations)
The `RelationFeature` abstract class SHALL define the common properties of one-way and two-way relations.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `memberType` | MemberType | 1..1 | STORED | Storage mode |
| `relationKind` | RelationKind | 1..1 | ASSOCIATION | Relation semantics |
| `rangeType` | RangeType | 1..1 | ANY | Range query constraint |
| `reverseCascadeDelete` | EBoolean | 1..1 | false | Cascade delete from target side |
| `defaultExpression` | ReferenceExpression | 0..1 | - | Default value expression |
| `rangeExpression` | ReferenceExpression | 0..1 | - | Range constraint expression |

#### Scenario: Relation names unique including inherited
- **GIVEN** a RelationFeature on a Class
- **THEN** its name SHALL be unique among own and inherited relation names (EVL: `InheritedNamesAndOwnRelationNameAreUnique`)

#### Scenario: Entity relations must target entity types
- **GIVEN** a RelationFeature on an EntityType
- **THEN** its target SHALL be an EntityType (EVL: `RelationOfEntityTypeTargetsEntityType`)

#### Scenario: Transfer object relations must target transfer objects
- **GIVEN** a RelationFeature on a TransferObjectType (non-entity)
- **THEN** its target SHALL be a TransferObjectType (EVL: `RelationOfTransferObjectTypeTargetsTransferObjectType`)

#### Scenario: Composition target must be non-abstract
- **GIVEN** a RelationFeature with relationKind COMPOSITION
- **THEN** the target SHALL be a non-abstract EntityType (EVL: `TargetIsNotAbstract`)

#### Scenario: Reverse cascade delete requires single cardinality
- **GIVEN** a RelationFeature with reverseCascadeDelete = true
- **THEN** upper SHALL be 1 (EVL: `ReverseCascadeDeleteCardinalityIsValid`)

#### Scenario: Derived range must have range expression
- **GIVEN** a RelationFeature with rangeType DERIVED
- **THEN** `rangeExpression` SHALL NOT be empty (EVL: `DerivedRangeHasRangeExpression`)

### Requirement: OneWayRelationMember
The `OneWayRelationMember` class SHALL represent a unidirectional relation from source to target.

#### Additional Attributes
| Attribute | Type | Description |
|-----------|------|-------------|
| `getterExpression` | ReferenceExpression | Computation expression (for DERIVED) |

#### References
| Reference | Target | Multiplicity | Description |
|-----------|--------|--------------|-------------|
| `binding` | RelationFeature | 0..1 | Binding to entity relation (for MAPPED) |

Key validation rules follow the same STORED/DERIVED/MAPPED/TRANSIENT pattern as DataMember, with additional constraints:
- STORED: container must be EntityType, no containment + reverse cascade delete together
- DERIVED: no composition, target must have mapping, getter required
- MAPPED: container not EntityType, container has mapping, binding valid and unique
- TRANSIENT: container not EntityType, must be aggregation

### Requirement: TwoWayRelationMember
The `TwoWayRelationMember` class SHALL represent one side of a bidirectional relation. Two TwoWayRelationMembers reference each other via their `partner` field.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `primary` | EBoolean | 1..1 | false | Whether this is the primary/owning side |

#### References
| Reference | Target | Multiplicity | Description |
|-----------|--------|--------------|-------------|
| `partner` | TwoWayRelationMember | 1..1 | The opposite end of this bidirectional relation |

#### Scenario: Two-way relations must be stored
- **GIVEN** a TwoWayRelationMember
- **THEN** its memberType SHALL be STORED (EVL: `TwoWayRelationIsStored`)

#### Scenario: Two-way relations must be in EntityType
- **GIVEN** a TwoWayRelationMember
- **THEN** its container SHALL be an EntityType (EVL: `TwoWayRelationContainerIsEntityType`)

#### Scenario: Partner must not be self
- **GIVEN** a TwoWayRelationMember
- **THEN** its `partner` SHALL be a different relation (EVL: `PartnerIsNotSelf`)

#### Scenario: Partners must be mutually consistent
- **GIVEN** two TwoWayRelationMembers A and B where A.partner = B
- **THEN** B.partner SHALL = A (EVL: `ValidPartnerRelations`)
- **AND** A's container type SHALL match B's target type and vice versa (EVL: `ValidPartnerType`)

#### Scenario: Two-way relations cannot be composition
- **GIVEN** a TwoWayRelationMember
- **THEN** its relationKind SHALL NOT be COMPOSITION (EVL: `TwoWayRelationIsNotComposition`)

#### Scenario: No aggregation on both sides
- **GIVEN** a TwoWayRelationMember pair
- **THEN** both sides SHALL NOT have relationKind AGGREGATION simultaneously (EVL: `AggregationOnBothSidesAreNotAllowed`)

### Requirement: Generalization (inheritance)
The `Generalization` class SHALL define an inheritance relationship from a Class to its supertype.

#### References
| Reference | Target | Multiplicity | Description |
|-----------|--------|--------------|-------------|
| `target` | Class | 1..1 | The supertype being extended |

#### Scenario: No recursive inheritance
- **GIVEN** a Class with generalizations
- **THEN** the inheritance chain SHALL NOT form a cycle (EVL: `InheritanceIsNotRecursive`)

#### Scenario: No conflicting inherited names
- **GIVEN** a Class inheriting from multiple supertypes
- **THEN** inherited named elements SHALL NOT have conflicting names (EVL: `InheritingNamedElementsOfTheSameNameIsNotAllowed`)

#### Scenario: Generalization target type must match
- **GIVEN** an EntityType with a Generalization
- **THEN** the target SHALL be an EntityType (EVL: `TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer`)

#### Scenario: Mapping consistency through generalization
- **GIVEN** a TransferObjectType with a Generalization to a mapped type
- **THEN** the generalized type SHALL also have a mapping (EVL: `GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping`)
- **AND** the mapping target SHALL match or be a supertype of the generalization's mapping target (EVL: `MappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject`)

### Requirement: Mapping
The `Mapping` class SHALL define the relationship between a TransferObjectType and its underlying EntityType.

#### References
| Reference | Target | Multiplicity | Description |
|-----------|--------|--------------|-------------|
| `target` | Class | 1..1 | The entity type being mapped (inherited from ClassReference) |

#### Attributes
| Attribute | Type | Multiplicity | Description |
|-----------|------|--------------|-------------|
| `filter` | LogicalExpression | 0..1 | Optional filter expression to restrict visible instances |

#### Scenario: Mapping target must be EntityType
- **GIVEN** a TransferObjectType with a mapping
- **THEN** the mapping target SHALL be an EntityType (EVL: `TargetOfMappingMustBeEntityType`)

### Requirement: InvariantConstraint
The `InvariantConstraint` class SHALL define a boolean validation rule on an EntityType.

#### Attributes
| Attribute | Type | Multiplicity | Description |
|-----------|------|--------------|-------------|
| `expression` | LogicalExpression | 1..1 | The boolean expression to evaluate |

#### Scenario: Constraint names unique including inherited
- **GIVEN** an InvariantConstraint on an EntityType
- **THEN** its name SHALL be unique among own and inherited constraint names (EVL: `InheritedAndOwnConstraintNameIsUniqueInEntityType`)

### Requirement: Sequence
The `Sequence` abstract class SHALL define auto-incrementing numeric sequences. `EntitySequence` is contained in EntityType; `NamespaceSequence` is a NamespaceElement.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `initialValue` | EInt | 1..1 | 0 | Starting value |
| `increment` | EInt | 1..1 | 1 | Step size |
| `maximumValue` | EInt | 0..1 | - | Optional maximum |
| `cyclic` | EBoolean | 1..1 | false | Whether to restart at initialValue |

#### Scenario: Valid sequence configuration
- **GIVEN** a Sequence
- **THEN** `initialValue` SHALL be >= 0 (EVL: `ValidInitialValue`)
- **AND** `increment` SHALL be > 0 (EVL: `ValidIncrement`)
- **AND** if `maximumValue` is set, it SHALL be >= initialValue + increment (EVL: `ValidMaximumValue`)

### Requirement: StaticNavigation
The `StaticNavigation` class SHALL define a namespace-level query that returns entity references.

#### Attributes
| Attribute | Type | Description |
|-----------|------|-------------|
| `getterExpression` | ReferenceExpression | The query expression (required) |

#### Scenario: Getter must not be empty
- **GIVEN** a StaticNavigation
- **THEN** `getterExpression` SHALL NOT be empty (EVL: `StaticNavigationGetterCannotBeEmpty`)

#### Scenario: Target must be mapped
- **GIVEN** a StaticNavigation
- **THEN** its target SHALL be a mapped TransferObjectType (EVL: `StaticNavigationTargetIsMappedTransferObejctType`)

### Requirement: StaticData
The `StaticData` class SHALL define a namespace-level query that returns a primitive value.

#### Scenario: Getter must not be empty
- **GIVEN** a StaticData
- **THEN** `getterExpression` SHALL NOT be empty (EVL: `StaticDataGetterCannotBeEmpty`)

#### Scenario: Names should be globally unique
- **GIVEN** two StaticData elements in the same model
- **THEN** their names SHOULD be unique (EVL critique: `StaticDataNamesAreUnique`)
