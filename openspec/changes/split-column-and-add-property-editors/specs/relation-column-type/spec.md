## ADDED Requirements

### Requirement: RelationColumn class
The `RelationColumn` class SHALL be a concrete subclass of `Column` that binds a table column to an aggregated relation's display attribute.

#### Attributes (inherited from Column)
| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `visible` | EBoolean | true | Whether column is visible |
| `sort` | ColumnSort | NONE | Default sort direction |
| `sortPrecedence` | EIntegerObject | 0 | Sort priority |
| `width` | EString | - | Column width |
| `formatValue` | EBoolean | true | Whether to format the displayed value |

#### References
| Reference | Target | Multiplicity | Description |
|-----------|--------|--------------|-------------|
| `relationFeature` | RelationFeatureReference | [1..1] | The aggregated/composition collection relation (association NOT allowed — causes N+1 selects on frontend) |
| `dataFeatureOfRelationFeature` | DataFeatureReference | [1..1] | The display attribute from the relation target type |

#### Scenario: RelationColumn created for aggregated collection
- **WHEN** a modeler adds a RelationColumn to a Tabular element
- **THEN** the RelationColumn SHALL require both `relationFeature` and `dataFeatureOfRelationFeature` to be set

#### Scenario: Association relations are rejected
- **WHEN** a modeler sets `relationFeature` to an association relation
- **THEN** an EVL error SHALL be raised because association relations cause N+1 select problems on the frontend (each table row would trigger a separate query to resolve the association)
- **AND** only aggregation or composition relations SHALL be accepted

#### Scenario: RelationColumn owned by Tabular
- **WHEN** a RelationColumn is created
- **THEN** it SHALL be contained in a `Tabular.columns` reference (same as DataColumn)

#### Scenario: RelationColumn getName
- **WHEN** `getName()` is called on a RelationColumn
- **THEN** it SHALL return the `relationFeature.getMember().name`

#### Scenario: RelationColumn getDisplayLabel
- **WHEN** `getDisplayLabel()` is called on a RelationColumn
- **THEN** it SHALL return the label or derived display label based on `relationFeature`

#### Scenario: RelationColumn includesFeature
- **WHEN** `includesFeature(element)` is called on a RelationColumn
- **THEN** it SHALL return true if the element matches `relationFeature` or `dataFeatureOfRelationFeature`
