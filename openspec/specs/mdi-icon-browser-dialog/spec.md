# mdi-icon-browser-dialog Specification

## Purpose
SWT dialog for browsing and selecting MDI icons visually with search/filter capability, and an EEF custom widget (IconPicker) for icon name properties in the Sirius property sheet.

## Requirements

### Requirement: Icon browser dialog displays searchable icon grid
The system SHALL provide an SWT `TitleAreaDialog` that displays all MDI icons in a scrollable grid with a search text field for filtering.

#### Scenario: Open icon browser dialog
- **WHEN** the user opens the icon browser dialog
- **THEN** the dialog SHALL display a search text field at the top
- **AND** a scrollable grid of MDI icon images (32x32) below the search field
- **AND** each icon SHALL display its name below or as a tooltip

#### Scenario: Filter icons by typing in search field
- **WHEN** the user types "account" in the search field
- **THEN** the grid SHALL immediately filter to show only icons whose name, aliases, or tags match "account"

#### Scenario: Clear search shows all icons
- **WHEN** the user clears the search text field
- **THEN** the grid SHALL display all available MDI icons

### Requirement: Icon browser dialog returns selected icon name
The system SHALL allow the user to select an icon from the grid and return its name when the dialog is confirmed.

#### Scenario: Select icon and confirm
- **WHEN** the user clicks on an icon in the grid
- **AND** clicks the OK button
- **THEN** the dialog SHALL return the selected icon's name as a string

#### Scenario: Cancel dialog
- **WHEN** the user clicks the Cancel button
- **THEN** the dialog SHALL return `null` without modifying the current icon value

### Requirement: Icon browser dialog handles large icon set performantly
The system SHALL handle the display of 7000+ icons without freezing the UI.

#### Scenario: Lazy loading of icon images
- **WHEN** the icon browser dialog is displayed
- **THEN** the system SHALL only load images for icons currently visible in the viewport
- **AND** the dialog SHALL remain responsive during scrolling

### Requirement: EEF custom widget for icon name properties
The system SHALL provide an EEF custom widget (IconPicker) following the existing ColorPicker pattern, consisting of a text field for direct icon name entry and a browse button that opens the icon browser dialog.

#### Scenario: Display icon picker widget in property sheet
- **WHEN** a property sheet contains an `iconName` or `applicationIcon` property using the IconPicker custom widget
- **THEN** the property sheet SHALL display a text field showing the current icon name
- **AND** a browse button ("...") to open the icon browser dialog
- **AND** a small preview of the current icon (16x16) next to the text field

#### Scenario: Type icon name directly
- **WHEN** the user types an icon name in the text field
- **AND** presses Enter or focuses out
- **THEN** the system SHALL set the icon name property to the entered value

#### Scenario: Select icon via browser
- **WHEN** the user clicks the browse button
- **AND** selects an icon in the icon browser dialog
- **AND** confirms the dialog
- **THEN** the system SHALL set the icon name property to the selected icon's name
- **AND** update the text field and preview
