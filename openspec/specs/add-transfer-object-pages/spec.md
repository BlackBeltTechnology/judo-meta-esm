# add-transfer-object-pages Specification

## Purpose
Utility functions and UI actions for adding View/Form/Table containers to TransferObjectTypes that lack them. Includes individual add functions, batch add, and refactored fixTransferUi delegation.

## Requirements

### Requirement: Add View to TransferObjectType
The system SHALL provide `EsmUtils.addView(TransferObjectType)` that creates a `TransferObjectView` with default layout and naming if the TransferObjectType has no view, and returns the view (existing or newly created).

#### Scenario: Add view when none exists
- **WHEN** `addView(transferObjectType)` is called
- **AND** `transferObjectType.getView()` is null
- **THEN** a new `TransferObjectView` SHALL be created with `Layout.VERTICAL`
- **AND** it SHALL be set as the TransferObjectType's view via `setView()`
- **AND** its name SHALL be set to `"<TypeName>_View_Edit"`
- **AND** its label SHALL be set to `"<TypeName> View / Edit"`
- **AND** the new view SHALL be returned

#### Scenario: Add view when one already exists
- **WHEN** `addView(transferObjectType)` is called
- **AND** `transferObjectType.getView()` is not null
- **THEN** the existing view SHALL be returned without modification

### Requirement: Add Form to TransferObjectType
The system SHALL provide `EsmUtils.addForm(TransferObjectType)` that creates a `TransferObjectForm` with default layout and naming if the TransferObjectType has no form, and returns the form (existing or newly created).

#### Scenario: Add form when none exists
- **WHEN** `addForm(transferObjectType)` is called
- **AND** `transferObjectType.getForm()` is null
- **THEN** a new `TransferObjectForm` SHALL be created with `Layout.VERTICAL`
- **AND** it SHALL be set as the TransferObjectType's form via `setForm()`
- **AND** its name SHALL be set to `"<TypeName>_Form"`
- **AND** its label SHALL be set to `"<TypeName> Form"`
- **AND** the new form SHALL be returned

#### Scenario: Add form when one already exists
- **WHEN** `addForm(transferObjectType)` is called
- **AND** `transferObjectType.getForm()` is not null
- **THEN** the existing form SHALL be returned without modification

### Requirement: Add Table to TransferObjectType
The system SHALL provide `EsmUtils.addTable(TransferObjectType)` that creates a `TransferObjectTable` with default naming if the TransferObjectType has no table, and returns the table (existing or newly created).

#### Scenario: Add table when none exists
- **WHEN** `addTable(transferObjectType)` is called
- **AND** `transferObjectType.getTable()` is null
- **THEN** a new `TransferObjectTable` SHALL be created
- **AND** it SHALL be set as the TransferObjectType's table via `setTable()`
- **AND** its name SHALL be set to `"<TypeName>_Table"`
- **AND** its label SHALL be set to `"<TypeName> Table"`
- **AND** the new table SHALL be returned

#### Scenario: Add table when one already exists
- **WHEN** `addTable(transferObjectType)` is called
- **AND** `transferObjectType.getTable()` is not null
- **THEN** the existing table SHALL be returned without modification

### Requirement: Add All Pages to TransferObjectType
The system SHALL provide `EsmUtils.addAllPages(TransferObjectType)` that creates all missing View, Form, and Table containers in a single call.

#### Scenario: Add all pages when all are missing
- **WHEN** `addAllPages(transferObjectType)` is called
- **AND** view, form, and table are all null
- **THEN** all three containers SHALL be created with default naming and layout

#### Scenario: Add all pages when some already exist
- **WHEN** `addAllPages(transferObjectType)` is called
- **AND** the view already exists but form and table are null
- **THEN** only form and table SHALL be created
- **AND** the existing view SHALL not be modified

### Requirement: fixTransferUi delegates to add functions
The existing `EsmUtils.fixTransferUi(TransferObjectType)` SHALL delegate container creation to `addView`, `addForm`, and `addTable`, while continuing to sync names and labels on all containers (existing or new). Behavior SHALL be identical to the current implementation.

#### Scenario: fixTransferUi with missing containers
- **WHEN** `fixTransferUi(transferObjectType)` is called
- **AND** view is null
- **THEN** view SHALL be created (via `addView`) and name/label SHALL be set

#### Scenario: fixTransferUi with existing containers
- **WHEN** `fixTransferUi(transferObjectType)` is called
- **AND** view already exists
- **THEN** the existing view's name and label SHALL be synced to match the TransferObjectType's current name

### Requirement: Null-safe naming
All add functions SHALL handle the case where the TransferObjectType's name is null. When name is null, the container name SHALL be the suffix only (e.g. `"View_Edit"`) and the label SHALL be the suffix only (e.g. `"View / Edit"`).

#### Scenario: Add view with null type name
- **WHEN** `addView(transferObjectType)` is called
- **AND** `transferObjectType.getName()` is null
- **THEN** the view name SHALL be `"View_Edit"`
- **AND** the view label SHALL be `"View / Edit"`
