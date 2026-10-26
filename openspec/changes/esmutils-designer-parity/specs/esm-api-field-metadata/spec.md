# Spec Delta

## ADDED Requirements

### Requirement: Getter-computed fields are not editable
`isFeatureEditable` SHALL return false for `name` on `DataColumn`, `DataFilter` and `RelationColumn`, and for
`memberType` on `TwoWayRelationMember`: their getters compute the value, so a write has no visible effect, and the
Designer offers no widget for them. `setValue` SHALL reject them without changing the model.

#### Scenario: Column name
- **WHEN** `setValue(dataColumn, "name", "renamed")` is called
- **THEN** it SHALL be rejected and the model SHALL be unchanged
