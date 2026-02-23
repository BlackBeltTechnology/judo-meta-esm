# mdi-icon-registry Specification

## Purpose
OSGi-compatible singleton registry that loads MDI icon metadata and serves SWT Image objects by name and size, with caching and search filtering support.

## Requirements

### Requirement: Icon registry loads MDI metadata
The system SHALL provide an `MdiIconRegistry` singleton class that loads the `meta.json` file from the designer bundle's resources and provides icon metadata lookup.

#### Scenario: Load metadata on first access
- **WHEN** any component first accesses the `MdiIconRegistry`
- **THEN** the registry SHALL lazily load `meta.json` from the bundle's `icons/mdi/meta.json` resource
- **AND** parse all icon entries (name, aliases, tags, codepoint)

#### Scenario: List all available icon names
- **WHEN** a component calls `getIconNames()`
- **THEN** the registry SHALL return a sorted list of all MDI icon names

### Requirement: Icon registry provides SWT Image objects by name
The system SHALL provide SWT `Image` objects for MDI icons by name and size, with caching.

#### Scenario: Get icon image by name and size
- **WHEN** a component calls `getIcon(name, size)` with a valid icon name and size (16, 24, or 32)
- **THEN** the registry SHALL return an SWT `Image` loaded from `icons/mdi/{size}/{name}.png`

#### Scenario: Cache loaded images
- **WHEN** a component calls `getIcon(name, size)` for an icon that was previously loaded
- **THEN** the registry SHALL return the cached `Image` instance without reloading from disk

#### Scenario: Return null for unknown icon names
- **WHEN** a component calls `getIcon(name, size)` with an icon name that does not exist in `meta.json`
- **THEN** the registry SHALL return `null`

### Requirement: Icon registry supports search filtering
The system SHALL support filtering icons by search text matching against name, aliases, and tags.

#### Scenario: Filter icons by name prefix
- **WHEN** a component calls `searchIcons("account")`
- **THEN** the registry SHALL return all icon entries whose name, aliases, or tags contain the substring "account" (case-insensitive)

#### Scenario: Empty search returns all icons
- **WHEN** a component calls `searchIcons("")`
- **THEN** the registry SHALL return all icon entries
