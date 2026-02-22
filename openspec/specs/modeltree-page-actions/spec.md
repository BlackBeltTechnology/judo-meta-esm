# modeltree-page-actions Specification

## Purpose
Context menu actions for View/Form/Table page elements and their children in the Model Explorer, providing sibling page navigation, widget/container creation, split operations, and element copying — mirroring Sirius tree editor popup menu capabilities.

## Requirements

### Requirement: Sibling page navigation from View/Form/Table elements
The Model Explorer context menu for TransferObjectView, TransferObjectForm, and TransferObjectTable elements SHALL provide actions to open sibling page editors of the same TransferObjectType. Missing pages SHALL be auto-created via `EsmUtils.fixTransferUi()` before navigation.

#### Scenario: Navigate from View to Form Page
- **WHEN** user right-clicks a TransferObjectView element in the Model Explorer
- **THEN** the context menu SHALL include "Open Form Page" and "Open Table Page" actions
- **WHEN** user clicks "Open Form Page"
- **THEN** the system SHALL open the TransferObjectFormTree editor for the owning TransferObjectType's form

#### Scenario: Navigate from Form to View/Table Page
- **WHEN** user right-clicks a TransferObjectForm element in the Model Explorer
- **THEN** the context menu SHALL include "Open View/Edit Page" and "Open Table Page" actions

#### Scenario: Navigate from Table to View/Form Page
- **WHEN** user right-clicks a TransferObjectTable element in the Model Explorer
- **THEN** the context menu SHALL include "Open View/Edit Page" and "Open Form Page" actions

#### Scenario: Auto-create missing page on navigation
- **WHEN** user clicks a sibling page navigation action and the target page does not exist
- **THEN** the system SHALL create the missing page via `EsmUtils.fixTransferUi()` before opening the editor

### Requirement: Create widget actions on Container elements
The Model Explorer context menu for Container-type elements (Group, TabBar, TransferObjectView, TransferObjectForm, TransferObjectTable) SHALL provide a "Create widget..." submenu with the same options as the Sirius tree editor popup menu.

#### Scenario: Feature from transfer object
- **WHEN** user right-clicks a Container element and selects "Create widget..." > "Feature from transfer object"
- **THEN** the system SHALL show a multi-select dialog listing features not yet in the page (from `EsmUtils.getMissingElementsFromView()`)
- **WHEN** user selects features and confirms
- **THEN** the system SHALL create the appropriate widget for each feature: DataField for DataFeature, TabularReferenceField for RelationFeature, OperationForm for Operation

#### Scenario: Create Text widget
- **WHEN** user right-clicks a Container element and selects "Create widget..." > "Text"
- **THEN** the system SHALL create a new TextField with a unique name and add it to the container's components

#### Scenario: Create Divider widget
- **WHEN** user right-clicks a Container element and selects "Create widget..." > "Divider"
- **THEN** the system SHALL create a new Divider with a unique name and add it to the container's components

#### Scenario: Create Icon widget
- **WHEN** user right-clicks a Container element and selects "Create widget..." > "Icon"
- **THEN** the system SHALL create a new Icon with a unique name, default iconName "texture", and add it to the container's components

#### Scenario: Create Placeholder widget
- **WHEN** user right-clicks a Container element and selects "Create widget..." > "Placeholder"
- **THEN** the system SHALL create a new Placeholder with a unique name and add it to the container's components

#### Scenario: Create ActionGroup widget
- **WHEN** user right-clicks a Container element and selects "Create widget..." > "ActionGroup"
- **THEN** the system SHALL create a new ActionGroup with a unique name, label, default iconName "chevron-down", and add it to the container's components

#### Scenario: Column from transfer object on TabularReferenceField
- **WHEN** user right-clicks a TabularReferenceField that is a table (`isTable()` is true) in the Model Explorer
- **THEN** the context menu SHALL include "Create widget..." > "Column from transfer object"
- **WHEN** user selects attributes and confirms
- **THEN** the system SHALL create DataColumn entries via `EsmUtils.addDataColumn()`

#### Scenario: Action from ActionGroup
- **WHEN** user right-clicks an ActionGroup element in the Model Explorer
- **THEN** the context menu SHALL include "Create widget..." > "Action from transfer object"
- **WHEN** user selects operations and confirms
- **THEN** the system SHALL create OperationForm entries via `EsmUtils.addOperationFormToActionGroup()`

### Requirement: Create container actions on Container elements
The Model Explorer context menu for Container-type elements SHALL provide a "Create container..." submenu.

#### Scenario: Create Group container
- **WHEN** user right-clicks a Container element and selects "Create container..." > "Group"
- **THEN** the system SHALL create a new Group with a unique name, basis=30, and add it to the container's components

#### Scenario: Create Tabs container
- **WHEN** user right-clicks a Container element and selects "Create container..." > "Tabs"
- **THEN** the system SHALL create a new TabBar with a unique name, basis=30, and add it to the container's components

### Requirement: Split container actions on Container elements
The Model Explorer context menu for Container-type elements SHALL provide a "Split container..." submenu.

#### Scenario: Split horizontally
- **WHEN** user right-clicks a Container element and selects "Split container..." > "Split horizontally"
- **THEN** the system SHALL set the container's layout to VERTICAL, move existing components into a new "Top" Group with stretch=BOTH, and create an empty "Bottom" Group with stretch=BOTH

#### Scenario: Split vertically
- **WHEN** user right-clicks a Container element and selects "Split container..." > "Split vertically"
- **THEN** the system SHALL set the container's layout to HORIZONTAL, move existing components into a new "Left" Group with stretch=BOTH, and create an empty "Right" Group with stretch=BOTH

### Requirement: Copy elements from View/Form on Container elements
The Model Explorer context menu for Container-type elements SHALL provide a "Copy elements from View/Form..." action.

#### Scenario: Copy containers from another page
- **WHEN** user right-clicks a Container element and selects "Copy elements from View/Form..."
- **THEN** the system SHALL show a tree selection dialog browsing Namespaces, TransferObjectTypes, and their View/Form containers
- **WHEN** user selects a source container and confirms
- **THEN** the system SHALL copy components from the source into the target container via `EsmUtils.copyContainer()` with reference fixing

### Requirement: Context menu actions only appear for applicable elements
Context menu actions SHALL only appear when the element type matches the action's preconditions.

#### Scenario: Non-container VisualElements do not show container actions
- **WHEN** user right-clicks a leaf VisualElement (e.g., DataField, TextField, Divider) in the Model Explorer
- **THEN** the context menu SHALL NOT include "Create widget...", "Create container...", "Split container...", or "Copy elements from View/Form..."

#### Scenario: Container elements show full action suite
- **WHEN** user right-clicks a Container-type element (Group, TabBar, TransferObjectView, TransferObjectForm, TransferObjectTable)
- **THEN** the context menu SHALL include "Create widget...", "Create container...", "Split container...", and "Copy elements from View/Form..."
