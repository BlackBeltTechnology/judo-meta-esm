## ADDED Requirements

### Requirement: RelationColumn validation constraints
The `relationColumn.evl` file SHALL enforce correctness of RelationColumn instances.

#### Constraints
| Constraint | Severity | Check | Message |
|-----------|----------|-------|---------|
| `RelationFeatureInTableIsValid` | error | Relation feature belongs to root TransferObjectType | Relation must belong to owner |
| `RelationFeatureInTableReferenceIsValid` | error | Relation reference belongs to referenced type | Reference must belong to owner |
| `RelationFeatureIsCollection` | error | Relation has upper > 1 | Relation must be collection |
| `RelationFeatureIsAggregatedOrComposition` | error | Relation is aggregation or composition (NOT association — causes N+1 selects on frontend) | Relation must be aggregation or composition, association is not allowed |
| `DataFeatureOfRelationFeatureIsValid` | error | Display attribute belongs to relation target type | Display attribute must be on target |
| `RelationColumnHasLabel` | warning | Has a label | Columns should have labels |

#### Scenario: Relation must be aggregated collection
- **WHEN** a RelationColumn has `relationFeature` set
- **THEN** the relation SHALL have `upper > 1` (collection)
- **AND** the relation SHALL be aggregation or composition (NOT association)

#### Scenario: Association relation is rejected with clear error
- **WHEN** a RelationColumn has `relationFeature` set to an association relation
- **THEN** `RelationFeatureIsAggregatedOrComposition` SHALL produce an error
- **AND** the error message SHALL indicate that association relations are not allowed because they cause N+1 select problems on the frontend

#### Scenario: Display attribute must belong to relation target
- **WHEN** a RelationColumn has `relationFeature` and `dataFeatureOfRelationFeature` set
- **THEN** `dataFeatureOfRelationFeature` SHALL reference an attribute of the relation's target type

#### Scenario: Relation must belong to owner type
- **WHEN** a RelationColumn is contained in a Tabular element
- **THEN** the `relationFeature` SHALL reference a relation belonging to the owning TransferObjectType hierarchy

## MODIFIED Requirements

### Requirement: DataColumn validation constraints (reduced)
The `dataColumn.evl` file constraints SHALL be reduced to only those relevant to attribute-bound columns.

#### Remaining Constraints
| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `DataFeatureInTableIsValid` | DataColumn | error | Direct data feature belongs to root type | Feature must belong to owner |
| `DataFeatureInTableReferenceIsValid` | DataColumn | error | Reference data feature belongs to referenced type | Feature must belong to reference |
| `DataColumnHasLabel` | DataColumn | warning | Has a label | Columns should have labels |

#### Scenario: Reduced DataColumn constraints
- **WHEN** DataColumn validation is evaluated
- **THEN** only `DataFeatureInTableIsValid`, `DataFeatureInTableReferenceIsValid`, and `DataColumnHasLabel` SHALL be checked

## REMOVED Requirements

### Requirement: DataColumn mutual exclusion constraints
**Reason**: With the introduction of `RelationColumn`, the type system enforces the separation. These constraints are no longer needed on `DataColumn`.
**Migration**: None — constraints simply removed.

Removed constraints:
- `DataColumnOnlyHasDataFeatureOrRelationFeature`
- `DataFeatureOfRelationFeatureIsProvidedForRelationFeature`
- `DataFeatureOfRelationFeatureNotSetForDataFeature`
- `RelationFeatureInTableIsValid` (moved to `relationColumn.evl`)
- `RelationFeatureInTableReferenceIsValid` (moved to `relationColumn.evl`)
- `RelationFeatureIsCollection` (moved to `relationColumn.evl`)
- `RelationFeatureIsAggregated` (moved to `relationColumn.evl` as `RelationFeatureIsAggregatedOrComposition` with explicit association rejection)
- `DataFeatureOfRelationFeatureIsValid` (moved to `relationColumn.evl`)
