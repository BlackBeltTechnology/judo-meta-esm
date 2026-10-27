# Spec Delta

## ADDED Requirements

### Requirement: Renaming a transfer object renames its pages
`setValue(transferObject, "name", value)` SHALL, like the Designer's resource adapter, run `fixTransferUi` after
setting the name, so the pages are named after the new name. The page renames SHALL be listed in the changes.

#### Scenario: Rename an entity
- **WHEN** a new entity is renamed to `Debate` with `setValue`
- **THEN** its pages SHALL be named `Debate_View_Edit`, `Debate_Form` and `Debate_Table`
