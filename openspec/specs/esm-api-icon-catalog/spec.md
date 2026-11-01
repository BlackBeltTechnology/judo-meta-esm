# esm-api-icon-catalog Specification

## Purpose
List, search and check icon names without the Designer, from the same Material Design Icons catalog the
Designer's icon picker offers, for programmatic clients. Advisory only: icon names stay free text.

## Requirements

### Requirement: Icon name list
The authoring API SHALL provide the list of icon names the Designer's icon picker offers (Material Design Icons,
the same version as the Designer bundle), sorted by name. The list SHALL be available without the Designer,
Eclipse or a network connection, and calling it SHALL NOT change the model.

#### Scenario: Known icons
- **WHEN** the icon name list is requested
- **THEN** it SHALL contain `plus`, `chevron-right` and `file-image-plus-outline`, and its size SHALL equal the number of icons in the Designer's icon metadata

### Requirement: Icon search
The authoring API SHALL search the icon list case-insensitively by substring of the name, an alias or a tag, the
same matching rule as the Designer's icon browser. An empty or null query SHALL return the whole list. The result
SHALL be sorted by name.

#### Scenario: Search by tag or alias
- **WHEN** icons are searched with `warehouse`
- **THEN** the result SHALL include the icon named `warehouse`

### Requirement: Icon name check
The authoring API SHALL tell whether an icon name is known: a name in the icon list, or one of the legacy
underscore names the generated UI maps to an icon and that ESM's own defaults use (`chevron_right`,
`format_size`, `table_rows`, `check_box`). `iconName` and `applicationIcon` SHALL stay free-text fields:
`setValue` SHALL keep accepting any string, so existing models keep working.

#### Scenario: Default and legacy names are known
- **WHEN** `chevron_right` or `plus` is checked
- **THEN** both SHALL be reported as known

#### Scenario: Invented name
- **WHEN** `mdi:office-building-marker-outline` or `add-picture` is checked
- **THEN** it SHALL be reported as unknown, and `setValue` with it SHALL still be accepted

### Requirement: Icon list stays in step with the Designer
The icon list shipped with the authoring API SHALL contain exactly the icon names of the Designer's icon metadata.
A build check SHALL fail when the two differ, so an MDI update of the Designer cannot silently leave the API
behind.

#### Scenario: Designer icons updated
- **WHEN** the Designer's icon metadata gets a new icon that the API list does not have
- **THEN** the build check SHALL fail and name the missing icon
