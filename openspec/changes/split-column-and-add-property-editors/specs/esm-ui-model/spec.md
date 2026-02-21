## MODIFIED Requirements

### Requirement: DataColumn (table column)
The `DataColumn` class SHALL define a column in a Tabular element, bound to a direct data attribute.

#### Attributes
| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `visible` | EBoolean | true | Whether column is visible (inherited from Column) |
| `sort` | ColumnSort | NONE | Default sort direction (inherited from Column) |
| `sortPrecedence` | EIntegerObject | 0 | Sort priority (inherited from Column) |
| `width` | EString | - | Column width (inherited from Column) |
| `formatValue` | EBoolean | true | Whether to format the displayed value (inherited from Column) |

#### References
| Reference | Target | Multiplicity | Description |
|-----------|--------|--------------|-------------|
| `dataFeature` | DataFeatureReference | [1..1] | Direct attribute column |

#### Scenario: Data feature must belong to owner type
- **GIVEN** a DataColumn with `dataFeature` set
- **THEN** the feature SHALL belong to the owning type's hierarchy (EVL: `DataFeatureInTableIsValid`)

#### Scenario: Columns should have labels
- **GIVEN** a DataColumn
- **THEN** it SHOULD have a label defined (EVL critique: `DataColumnHasLabel`)

## REMOVED Requirements

### Requirement: DataColumn mutual exclusion of data sources
**Reason**: The introduction of `RelationColumn` as a separate class makes the mutual exclusion constraint (`DataColumnOnlyHasDataFeatureOrRelationFeature`) unnecessary. The type system now enforces that DataColumn only has `dataFeature` and RelationColumn only has `relationFeature`.
**Migration**: Models using `DataColumn` with `relationFeature` set SHALL be migrated to use `RelationColumn` instead.
