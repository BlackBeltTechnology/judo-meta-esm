# Spec Delta

## ADDED Requirements

### Requirement: Context-menu placement uses the shared placement rule
The model-explorer actions "Feature from transfer object", "Column…", "Column from transfer object",
"Relation column…", "Filter…", "Action from transfer object", and the table, bulk and row action
dialogs SHALL obtain their candidates from `getPlaceableFeatures` / `getPlacementRoles`. They SHALL
create widgets with `placeFeature`. Inline candidate filters SHALL NOT be used.

#### Scenario: Relation column dialog
- **WHEN** "Relation column…" is opened on a table that already has a relation column for `items`
- **THEN** `items` SHALL NOT be offered, matching `getPlaceableFeatures` for role `relationColumn`

#### Scenario: Action group dialog
- **WHEN** "Action from transfer object" is opened on an action group
- **THEN** the offered operations SHALL equal those with role `action` from `getPlacementRoles`

### Requirement: Context-menu creation uses the shared creators
Model-explorer creation actions (Package, Enumeration, Enum Member, transfer object for an entity) SHALL
create elements through the runtime creation entry point, without setting names, ordinals or mappings
inline.

#### Scenario: Package name
- **WHEN** "Package" is used twice under the same namespace
- **THEN** both packages SHALL get the unique names the runtime creator assigns

### Requirement: Move targets come from the runtime API
"Move element…" SHALL offer exactly the targets returned by `getRelocationTargets`.

#### Scenario: Cannot move into own descendant
- **WHEN** "Move element…" is opened on a package with sub-packages
- **THEN** the package itself and its descendants SHALL NOT be offered
