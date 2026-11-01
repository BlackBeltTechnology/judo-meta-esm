# esm-api-widget-creation Specification

## Purpose

Create basic UI widgets and containers (groups, tabs, tab bars, steppers, text fields,
dividers, icons, placeholders, action groups, action buttons) and split containers, with the
Designer's defaults and names that pass widget validation.

## Requirements

### Requirement: Widget naming
Every widget creator SHALL name the new widget with a type-specific prefix: `group`, `tabs`,
`stepper`, `text`, `divider`, `icon`, `placeholder`, `actionGroup`, `actionButton`. The name
SHALL be made unique, case-insensitively, among all named elements of the same root page, which
covers the scope of widget-name validation. The scheme is `prefix`, `prefix_2`, `prefix_3`, ...

#### Scenario: Unique across nested containers
- **WHEN** a page already has a text field `text` inside a nested group, and a text field is added to the page's top-level container
- **THEN** the new text field is named `text_2`

### Requirement: Create basic widgets in a container
The runtime API SHALL add each of the following to a container's `components` and return it:

| Widget | Defaults |
|---|---|
| `TextField` | `label` = name |
| `Divider` | none |
| `Icon` | `iconName` = `texture` |
| `Placeholder` | none |
| `ActionGroup` | `label` = name, `iconName` = `chevron-down` |
| `ActionButton` | `label` = name |
| `Group` | none |
| `TabBar` | none |
| `Stepper` | none |

The column width `col` SHALL keep its metamodel default.

#### Scenario: Icon defaults
- **WHEN** an icon is added to a container
- **THEN** it is the container's last component and its icon name is `texture`

#### Scenario: Action group defaults
- **WHEN** an action group is added to a container
- **THEN** its label equals its name and its icon name is `chevron-down`

### Requirement: Create tabs and grouped action buttons
The runtime API SHALL add a `Group` to a switch view's (`TabBar` or `Stepper`) `tabs`, with
`label` set to its name with the first letter upper-cased. It SHALL add an `ActionButton`
(label = name) to an `ActionGroup`'s `actions`.

#### Scenario: Tab label
- **WHEN** a tab is added to a tab bar
- **THEN** the tab is a group in the tab bar's tabs, named `group`, with label `Group`

#### Scenario: Button in an action group
- **WHEN** an action button is added to an action group
- **THEN** it is the action group's last action and its label equals its name

### Requirement: Split a container
The runtime API SHALL split a container horizontally or vertically.
- **Horizontal:** the container's layout becomes `VERTICAL`. Its current components move, in
  order, into a new first group `Top`. An empty second group `Bottom` is added.
- **Vertical:** the container's layout becomes `HORIZONTAL`, and the groups are `Left` and
  `Right`.

Both new groups SHALL have `stretch` = `BOTH` and SHALL get unique names under the widget
naming rule. Every component SHALL keep its identity and the references to it.

#### Scenario: Horizontal split
- **WHEN** a container holding a text field and a divider is split horizontally
- **THEN** its layout is `VERTICAL`, it holds exactly groups `Top` and `Bottom`, `Top` holds the text field and the divider in that order, and `Bottom` is empty

#### Scenario: Vertical split
- **WHEN** an empty container is split vertically
- **THEN** its layout is `HORIZONTAL`, and it holds empty groups `Left` and `Right`, both stretched `BOTH`
