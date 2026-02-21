# mdi-icon-tree-display Specification

## Purpose
Display MDI icons in the Model Explorer tree for elements with iconName properties, and improve DataColumn tree labels to show meaningful data feature information.

## Requirements

### Requirement: Model Explorer displays MDI icon for elements with iconName
The system SHALL display the corresponding MDI icon image in the Model Explorer tree for any element that has a non-empty `iconName` property.

#### Scenario: VisualElement with iconName set
- **WHEN** a `VisualElement` has `iconName` set to "account"
- **THEN** the Model Explorer tree SHALL display the MDI "account" icon (16x16) as the tree node image

#### Scenario: VisualElement with empty iconName
- **WHEN** a `VisualElement` has `iconName` set to empty or null
- **THEN** the Model Explorer tree SHALL display the default Sirius-provided icon

#### Scenario: ActorType with applicationIcon set
- **WHEN** an `ActorType` has `applicationIcon` set to "home"
- **THEN** the Model Explorer tree SHALL display the MDI "home" icon (16x16) as the tree node image

### Requirement: DataColumn tree label shows display label
The system SHALL display DataColumn nodes in the Model Explorer tree with their data feature name and label text instead of the generic "DataColumn" type name.

#### Scenario: DataColumn with data feature and label
- **WHEN** a `DataColumn` has a `dataFeature` referencing a data member named "firstName"
- **AND** the column's display label is "First Name"
- **THEN** the Model Explorer tree label SHALL show `firstName "First Name"`

#### Scenario: DataColumn with data feature but no label
- **WHEN** a `DataColumn` has a `dataFeature` referencing a data member named "email"
- **AND** the column has no explicit display label
- **THEN** the Model Explorer tree label SHALL show `email`

#### Scenario: DataColumn with no data feature
- **WHEN** a `DataColumn` has no `dataFeature` set
- **THEN** the Model Explorer tree label SHALL show the default label (type name or empty)
