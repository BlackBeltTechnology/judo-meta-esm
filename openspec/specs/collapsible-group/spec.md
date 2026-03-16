# collapsible-group Specification

## Purpose
Defines the collapsible behavior for UI Groups — allowing users to collapse and expand group content to reduce visual noise in complex forms.

## Requirements

### Requirement: Group collapsible attribute
The `ui::Group` EClass SHALL have a `collapsible` attribute of type `EBoolean` with default value `false`.

#### Scenario: Group is not collapsible by default
- **WHEN** a new `ui::Group` is created
- **THEN** its `collapsible` attribute SHALL be `false`

#### Scenario: Group can be marked as collapsible
- **WHEN** a `ui::Group` has `collapsible` set to `true`
- **THEN** the group's content SHALL be collapsible at runtime (starts expanded)

#### Scenario: FAB ActionGroups remain visible when collapsed
- **WHEN** a collapsible `ui::Group` is collapsed
- **AND** it contains an `ActionGroup` with `isFloatingActionButton = true`
- **THEN** that ActionGroup SHALL remain visible
