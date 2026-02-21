## ADDED Requirements

### Requirement: RelationColumn property editors
The designer SHALL provide property editors for `RelationColumn` features in a dedicated property group.

#### Controls
| Control | Widget Type | Feature | Candidates/Expression |
|---------|-------------|---------|----------------------|
| Relation | SelectDescription | `relationFeature` | `getAvailableRelationColumnMembers(self)` — aggregated collection relations of the owning TO |
| Display Attribute | SelectDescription | `dataFeatureOfRelationFeature` | `getAvailableRelationColumnDataFeatures(self)` — attributes of the relation target type |
| Width | TextDescription | `width` | Free text input |
| Format Value | CheckboxDescription | `formatValue` | Boolean toggle |

#### Scenario: RelationColumn property group displayed
- **WHEN** a `RelationColumn` is selected in the designer
- **THEN** a property group titled "Relation column properties" SHALL be displayed
- **AND** it SHALL contain controls for relation, display attribute, width, and formatValue

#### Scenario: Display attribute enabled conditionally
- **WHEN** a `RelationColumn` has `relationFeature` set
- **THEN** the Display Attribute control SHALL be enabled
- **WHEN** a `RelationColumn` has `relationFeature` unset
- **THEN** the Display Attribute control SHALL be disabled

### Requirement: ActionGroup FAB property editor
The designer SHALL provide a checkbox property editor for `ActionGroup.isFloatingActionButton`.

#### Scenario: FAB checkbox displayed
- **WHEN** an `ActionGroup` is selected in the designer
- **THEN** a checkbox labeled "Floating Action Button" SHALL be displayed in the ActionGroup property group

### Requirement: ActionGroup alignment property editor
The designer SHALL provide a radio property editor for `ActionGroup.alignment` with candidates `TOP_LEFT`, `TOP_RIGHT`, `BOTTOM_LEFT`, `BOTTOM_RIGHT`.

#### Scenario: Alignment radio displayed and conditionally enabled
- **WHEN** an `ActionGroup` with `isFloatingActionButton = true` is selected
- **THEN** the alignment radio SHALL be enabled
- **WHEN** an `ActionGroup` with `isFloatingActionButton = false` is selected
- **THEN** the alignment radio SHALL be disabled

### Requirement: Action VIRTUAL in ActionButton property editor
The existing `ActionButton::Action` radio property editor SHALL include `VIRTUAL` as a candidate alongside `SUBMIT` and `CANCEL`.

#### Scenario: VIRTUAL action selectable
- **WHEN** an `ActionButton` is selected in the designer
- **THEN** the Action radio SHALL display three options: SUBMIT, CANCEL, VIRTUAL

## MODIFIED Requirements

### Requirement: Column / Filter Fields

| Field | isEnabledExpression | Business Rule |
|-------|-------------------|---------------|
| Column fields | `input.getOriginalSelection().eContainer().target <> null and input.getOriginalSelection().eContainer().target.isIdentical(self.eContainer())` | Only when column's container matches selection context |
| Column sort disabled for binary | `not self.getColumn().dataFeature.getMember().dataType.oclIsKindOf(BinaryType)` | Cannot sort binary columns (DataColumn only) |
| RelationColumn sort | Always enabled | RelationColumn sort is always enabled (relation target is never binary) |
