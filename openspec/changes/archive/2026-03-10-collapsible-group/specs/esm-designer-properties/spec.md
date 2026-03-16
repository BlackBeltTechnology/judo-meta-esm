## ADDED Requirements

### Requirement: Group collapsible property editor
The designer SHALL provide a radio property editor (Yes/No) for `Group.collapsible` on the Group property tab.

#### Placement
The control SHALL appear in a dedicated property group on the GroupMain page, below the VisualElement::PropertiesGroup. The group SHALL have `domainClass="ui::Group"` to scope it to Group only.

#### Scenario: Collapsible radio displayed for Group
- **WHEN** a `ui::Group` is selected in the designer
- **THEN** a radio control labeled "Collapsible:" SHALL be displayed with options Yes and No
- **AND** the default selection SHALL be No

#### Scenario: Setting collapsible to Yes
- **WHEN** the user selects "Yes" for the Collapsible radio
- **THEN** the `collapsible` attribute of the selected Group SHALL be set to `true`

#### Scenario: Collapsible not shown for other containers
- **WHEN** a `ui::TabBar` or `ui::Stepper` is selected in the designer
- **THEN** the Collapsible radio SHALL NOT be displayed
