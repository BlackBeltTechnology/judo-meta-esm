# Spec Delta

## Purpose

Place transfer-object features into page containers and tabulars as correctly bound widgets. One
canonical rule decides which features are placeable and in which roles, shared by the Designer tools,
the model-explorer context menu and programmatic clients.

## ADDED Requirements

### Requirement: Feature source
`getFeatureSource(container)` SHALL return the TO whose members can be placed into the container: the
page TO for page containers and action groups, and the columns owner (relation target TO) for
tabulars and their row actions. It SHALL return null when this cannot be determined, without throwing.

#### Scenario: Embedded table
- **WHEN** `getFeatureSource` is called on a `TabularReferenceField` bound to relation `items`
- **THEN** it SHALL return the target TO of `items`

### Requirement: Placeable features
`getPlaceableFeatures(container)` SHALL return the features of the feature source that can be placed
now. It SHALL exclude query features where columns and filters exclude them, and features already
placed in the same role. "Already placed" SHALL compare by member identity, not by name.

#### Scenario: Column already present
- **WHEN** a table already has a `DataColumn` for attribute `name`
- **THEN** `name` SHALL NOT be placeable as a column but SHALL remain placeable as a filter

#### Scenario: Inherited member with the same name
- **WHEN** a TO has a local and an inherited member that share a name, and only one of them is placed
- **THEN** the other SHALL still be placeable

### Requirement: Placement roles
`getPlacementRoles(container, feature)` SHALL return the legal roles (field, column, relationColumn,
filter, tableAction, bulkAction, rowAction, action) for the pair, with the default role first. It
SHALL return an empty list when the feature cannot be placed there.

#### Scenario: Instance operation on a table
- **WHEN** roles are requested for an INSTANCE operation without input/output on a `TransferObjectTable`
- **THEN** the result SHALL include `rowAction` and `bulkAction`, and SHALL NOT include `tableAction`

#### Scenario: Attribute in a view group
- **WHEN** roles are requested for an attribute on a `Group` in a view
- **THEN** the result SHALL be `field`

### Requirement: Place a feature
`placeFeature(container, feature, role)` SHALL create the widget class that matches the role and
feature kind, bind it, apply the Designer defaults (icon, filter operation, labels, table-operation
wrapper), add it to the container and return it. It SHALL reject illegal combinations without
changing the model.

#### Scenario: Row action
- **WHEN** `placeFeature(table, op, rowAction)` is called
- **THEN** a `TableOperation` with an `OperationForm` bound to `op` SHALL be added to `rowOperations`, and both `operation` features SHALL be set

#### Scenario: Illegal role
- **WHEN** `placeFeature` is called with a role not in `getPlacementRoles`
- **THEN** the model SHALL be unchanged and an empty result SHALL be returned

### Requirement: Fill a subset of pages
`addFeaturesToRepresentations(TransferObjectType, Set<PageKind>)` SHALL fill only the given pages.
For each page the result SHALL be identical to the full fill.

#### Scenario: View only
- **WHEN** the overload is called with `{VIEW}`
- **THEN** the view SHALL equal the view produced by the full fill and form/table SHALL be unchanged

### Requirement: One placement rule in all Designer entry points
The Designer tree tools, the properties dialogs and the model-explorer context menu SHALL obtain
placeable features and roles from these functions.

#### Scenario: Context menu and tree tool agree
- **WHEN** "Column from transfer object" (context menu) and "Create column…" (tree tool) are opened on the same table
- **THEN** they SHALL offer the same features
