# esm-api-ui-management Specification

## Purpose
Documents the EsmUtils methods for managing UI pages (View/Form/Table) and their contents — adding pages, removing empty pages, adding widgets/columns/filters, copying containers, fixing references, and synchronizing features with representations. These are the methods that build and maintain the UI layer of the model.

## Implementation
All methods are static on `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/EsmUtils.java`.

## Use Cases

### Use Case: Add Pages to TransferObjectType

| Method | Signature | Description |
|--------|-----------|-------------|
| `addView` | `TransferObjectView addView(TransferObjectType self)` | Creates a View page if none exists, returns existing or new |
| `addForm` | `TransferObjectForm addForm(TransferObjectType self)` | Creates a Form page if none exists, returns existing or new |
| `addTable` | `TransferObjectTable addTable(TransferObjectType self)` | Creates a Table page if none exists, returns existing or new |
| `addAllPages` | `void addAllPages(TransferObjectType self)` | Creates all missing pages (delegates to addView/addForm/addTable) |

See `add-transfer-object-pages` spec for detailed scenarios.

### Use Case: Remove Empty Pages

| Method | Signature | Description |
|--------|-----------|-------------|
| `isEmptyPage` | `boolean isEmptyPage(TransferObjectView view)` | True if view has no components |
| `isEmptyPage` | `boolean isEmptyPage(TransferObjectForm form)` | True if form has no components |
| `isEmptyPage` | `boolean isEmptyPage(TransferObjectTable table)` | True if table has no columns |
| `removeEmptyPages` | `void removeEmptyPages(TransferObjectType self)` | Removes empty view/form/table from a single TO |
| `removeEmptyPages` | `void removeEmptyPages(Package pkg)` | Removes empty pages from direct children (non-recursive) |
| `removeEmptyPages` | `void removeEmptyPages(Model model)` | Removes empty pages from entire model (recursive) |

See `remove-empty-pages` spec for detailed scenarios.

### Use Case: Fix and Synchronize UI

| Method | Signature | Description |
|--------|-----------|-------------|
| `fixTransferUi` | `void fixTransferUi(TransferObjectType self)` | Creates missing pages, syncs names and labels to match type name |
| `fixModel` | `void fixModel(Model model)` | Calls fixTransferUi on all TransferObjectTypes in the model |

### Use Case: Add Widgets to Containers

| Method | Signature | Description |
|--------|-----------|-------------|
| `addDataField` | `DataField addDataField(Container container, DataFeatureReference attrRef)` | Creates a DataField bound to a data feature, with default icon |
| `addTabularReferenceField` | `TabularReferenceField addTabularReferenceField(Container container, RelationFeatureReference relRef)` | Creates a TabularReferenceField bound to a relation |
| `addOperationForm` | `OperationForm addOperationForm(Container container, OperationReference opRef)` | Creates an OperationForm in a container |
| `addOperationFormToActionGroup` | `OperationForm addOperationFormToActionGroup(ActionGroup ag, OperationReference opRef)` | Creates an OperationForm inside an ActionGroup |

### Use Case: Add Columns and Filters to Tables

| Method | Signature | Description |
|--------|-----------|-------------|
| `addDataColumn` | `DataColumn addDataColumn(Tabular tabular, DataFeatureReference attrRef)` | Creates a DataColumn with default icon |
| `addDataFilter` | `DataFilter addDataFilter(Tabular tabular, DataFeatureReference attrRef)` | Creates a DataFilter with default icon and filter operation |

### Use Case: Add Operations to Tables

| Method | Signature | Description |
|--------|-----------|-------------|
| `operationToTableOperation` | `TableOperation operationToTableOperation(OperationReference opRef, boolean isBulk)` | Creates a TableOperation from an operation reference |
| `addOperationFormToTableActions` | `TableOperation addOperationFormToTableActions(Tabular tabular, OperationReference opRef, boolean isBulk)` | Adds a TableOperation to table-level actions |
| `addOperationFormToTableRowActions` | `TableOperation addOperationFormToTableRowActions(Tabular tabular, OperationReference opRef)` | Adds a TableOperation to row-level actions |

### Use Case: Synchronize Features with Representations

| Method | Signature | Description |
|--------|-----------|-------------|
| `addFeaturesToRepresentations` | `boolean addFeaturesToRepresentations(TransferObjectType tot)` | Adds missing features to view/form/table representations |
| `getMissingElementsFromView` | `List<NamedElement> getMissingElementsFromView(TransferObjectType tot)` | Gets features not yet in the view |
| `getMissingElementsFromForm` | `List<NamedElement> getMissingElementsFromForm(TransferObjectType tot)` | Gets features not yet in the form |

#### Scenario: addFeaturesToRepresentations
- **WHEN** `addFeaturesToRepresentations(transferObject)` is called
- **THEN** for each attribute/relation/operation not yet represented:
  - A DataField/TabularReferenceField/OperationForm SHALL be added to the view and form
  - A DataColumn SHALL be added to the table (for attributes)
  - A DataFilter SHALL be added to the table (for attributes)

### Use Case: Copy and Clone

| Method | Signature | Description |
|--------|-----------|-------------|
| `copyContainer` | `Container copyContainer(Container self, Container toCopy)` | Copies components from source to destination container |
| `copyContainers` | `List<EObject> copyContainers(List<EObject> containers, Container toCopy)` | Copies components from source to multiple destination containers |
| `copyColumns` | `boolean copyColumns(Tabular tabular)` | Copies columns from target's TransferObjectTable to a TabularReferenceField |
| `copyFilters` | `boolean copyFilters(Tabular tabular)` | Copies filters from target's TransferObjectTable to a TabularReferenceField |

### Use Case: Fix References After Changes

| Method | Signature | Description |
|--------|-----------|-------------|
| `fixReferences` | `void fixReferences(Component component, TransferObjectType type)` | Recursively fixes DataFeatureReference/RelationFeatureReference to match target type |
| `fixTabularColumns` | `Tabular fixTabularColumns(Tabular tabular, TransferObjectType type)` | Fixes column references to match the correct data features |
| `fixTabularFilters` | `Tabular fixTabularFilters(Tabular tabular, TransferObjectType type)` | Fixes filter references to match the correct data features |

#### Scenario: fixReferences after target type change
- **WHEN** a TabularReferenceField's relation target changes
- **THEN** `fixReferences()` SHALL update all nested DataField and ReferenceField references to match the new target type's features (matched by name)

### Use Case: Default Icon and Filter Assignment

| Method | Signature | Description |
|--------|-----------|-------------|
| `setDefaultIcon` | `DataField setDefaultIcon(DataField df)` | Sets icon based on data type |
| `setDefaultIcon` | `DataColumn setDefaultIcon(DataColumn dc)` | Sets icon based on data type |
| `setDefaultIcon` | `DataFilter setDefaultIcon(DataFilter df)` | Sets icon based on data type |
| `setDefaultFilterOperationType` | `DataFilter setDefaultFilterOperationType(DataFilter df)` | Sets default filter operation based on data type |
| `getIconNameForDataType` | `String getIconNameForDataType(DataType dt)` | Maps DataType to default icon name |
| `getDefaultFilterOperationForDataType` | `FilterOperationType getDefaultFilterOperationForDataType(DataType dt)` | Maps DataType to default filter operation |
