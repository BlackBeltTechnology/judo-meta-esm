## ADDED Requirements

### Requirement: Group
The `Group` EClass SHALL extend `Container` and `Component`, providing a grouping container for UI elements.

#### Attributes
| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `collapsible` | EBoolean | false | Whether the group content can be collapsed by the user |

#### Scenario: Group has collapsible attribute
- **WHEN** a `ui::Group` instance exists in the model
- **THEN** it SHALL have a `collapsible` structural feature of type `EBoolean` with default `false`
