# esm-validation-ui Specification

## Purpose
Documents the EVL constraints that enforce correctness of the UI model — data fields, data columns, data filters, reference fields, operation forms, table operations, action groups, containers, and other visual elements.

## Implementation
Rules are in `model/src/main/epsilon/validations/ui/`.

## Constraint Catalog

### File: `widget.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `WidgetNameIsUniqueInContainer` | Widget | error | Name is unique among widgets in same container | Widget names must be unique in container |

### File: `component.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `EnabledByIsValid` | Component | error | `enabledBy` references attribute of root TransferObjectType | EnabledBy must belong to owner type |
| `EnabledByIsBooleanType` | Component | error | `enabledBy` attribute is BooleanType | EnabledBy must be boolean |

### File: `container.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `FrameContainerCannotContainFrameContainer` | Container (frame=true) | error | No child containers have frame=true | No nested frames |
| `GroupHasLabelOrIcon` | Group (in SwitchView) | warning | Has label or iconName | Tab groups should have label/icon |

### File: `dataField.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `DataFeatureIsValid` | DataField | error | Data feature belongs to root TransferObjectType hierarchy | Data feature must belong to owner type |
| `BinaryDataFieldHasLabelOrIcon` | DataField (binary) | warning | Has label or iconName | Binary fields should have label/icon |

### File: `dataColumn.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `DataFeatureInTableIsValid` | DataColumn | error | Direct data feature belongs to root type | Feature must belong to owner |
| `DataFeatureInTableReferenceIsValid` | DataColumn | error | Reference data feature belongs to referenced type | Feature must belong to reference |
| `RelationFeatureInTableIsValid` | DataColumn | error | Relation feature belongs to root type | Relation must belong to owner |
| `RelationFeatureInTableReferenceIsValid` | DataColumn | error | Relation reference belongs to root type | Reference must belong to owner |
| `RelationFeatureIsCollection` | DataColumn | error | Relation has upper > 1 | Relation must be collection |
| `RelationFeatureIsAggregated` | DataColumn | error | Relation is aggregation or composition | Relation must be aggregated |
| `DataColumnOnlyHasDataFeatureOrRelationFeature` | DataColumn | error | Exactly one of dataFeature or relationFeature | Must have exactly one data source |
| `DataFeatureOfRelationFeatureIsProvidedForRelationFeature` | DataColumn | error | If relationFeature set, dataFeatureOfRelationFeature set | Relation column needs display attribute |
| `DataFeatureOfRelationFeatureIsValid` | DataColumn | error | Display attribute belongs to relation target | Display attribute must be on target |
| `DataFeatureOfRelationFeatureNotSetForDataFeature` | DataColumn | error | If dataFeature set, no dataFeatureOfRelationFeature | No display attr for direct columns |
| `DataColumnHasLabel` | DataColumn | warning | Has a label | Columns should have labels |

### File: `referenceField.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `RelationFeatureIsValid` | ReferenceField | error | Relation feature belongs to root TransferObjectType | Relation must belong to owner |

### File: `tabularReferenceField.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `ExposedTargetDefinedTableHasColumns` | TabularReferenceField | error | Target's TransferObjectTable has columns | Target table must have columns |
| `ExposedTableHasColumns` | TabularReferenceField | error | Own columns exist | Must have columns |
| `ExposedTableTargetHasAttributes` | TabularReferenceField | error | Target type has attributes | Target must have attributes |
| `TabularReferenceHasLabelOrIcon` | TabularReferenceField | warning | Has label or iconName for association refs | Association refs should have label/icon |

### File: `operationForm.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `OperationIsValid` | OperationForm | error | Operation belongs to root TransferObjectType | Operation must belong to owner |
| `OperationMustBeStaticInForm` | OperationForm | error | In TransferObjectForm, operation is STATIC | Form operations must be static |
| `ConfirmationConditionIsSet` | OperationForm | error | If CONDITIONAL, condition attribute is set | Conditional needs condition |
| `ConfirmationConditionIsValid` | OperationForm | error | Condition is attribute of root type | Condition must be on owner |
| `ConfirmationConditionIsBooleanType` | OperationForm | error | Condition is BooleanType | Condition must be boolean |
| `ConfirmationMessageIsSetForConditional` | OperationForm | error | If CONDITIONAL, message is set | Conditional needs message |
| `ConfirmationMessageIsSetForMandatory` | OperationForm | error | If MANDATORY, message is set | Mandatory needs message |
| `OperationFormHasLabelOrIcon` | OperationForm | warning | Has label or iconName (except in MenuItem) | Should have label/icon |
| `MappedInputTargetTableIsDefined` | OperationForm | error | Mapped input target has table | Input target needs table |
| `MappedInputTargetTableHasColumn` | OperationForm | error | Mapped input target table has columns | Input target table needs columns |
| `MappedInputTargetHasAttributes` | OperationForm | error | Mapped input target has attributes | Input target needs attributes |

### File: `tableOperation.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `TabularReferenceFieldHasNonAbstractOrInitTableOperation` | TableOperation | error | In TabularReferenceField, op is not ABSTRACT or INITIALIZER | Tabular ref ops cannot be abstract/init |
| `TransferObjectTableHasStaticTableOperation` | TableOperation | error | In TransferObjectTable, op is STATIC | Table ops must be static |
| `TabularHasInstanceOrMappedBulkTableOperation` | TableOperation (BULK) | error | Bulk op is INSTANCE or MAPPED | Bulk ops must be instance/mapped |
| `TabularBulkTableOperationDoesntHaveInputAndOutput` | TableOperation (BULK) | error | Bulk op has no input/output | Bulk ops cannot have params |
| `TabularHasInstanceOrMappedRowOperation` | TableOperation (ROW) | error | Row op is INSTANCE or MAPPED | Row ops must be instance/mapped |

### File: `transferObjectTable.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `ExposedTransferObjectTableHasColumns` | TransferObjectTable | error | Exposed table has columns | Exposed tables must have columns |
| `ExposedTableTargetHasAttributes` | TransferObjectTable | error | Owner TO has attributes | Owner must have attributes |

### File: `transferObjectView.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `TitleAttributeIsSetWhenTitleFromIsAttribute` | TransferObjectView | error | If titleFrom=ATTRIBUTE, titleAttribute set | Title attribute must be set |

### File: `actionButton.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `ActionButtonHasLabelOrIcon` | ActionButton | warning | Has label or iconName | Should have label/icon |

### File: `actionGroup.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `FeaturedActionsValueIsNonNegative` | ActionGroup | warning | `featuredActions >= 0` | Featured count must be non-negative |
| `FeaturedActionsValueIsValid` | ActionGroup | warning | `featuredActions <= total actions` | Featured count must not exceed total |
| `ActionGroupHasLabelOrIcon` | ActionGroup | warning | Has label/icon if actions are hidden | Groups with overflow need label/icon |
| `OnlyOneFloatingActionButtonPerPageOrForm` | ActionGroup | error | Only one FAB per page | One FAB per page |

### File: `icon.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `IconHasIcon` | Icon | warning | Has iconName | Should have icon name |

### File: `menuItem.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `MenuItemHasLabelOrIcon` | MenuItem | warning | Has label or iconName | Should have label/icon |

## Summary

| Area | Errors | Warnings | Total |
|------|--------|----------|-------|
| Widget | 1 | 0 | 1 |
| Component | 2 | 0 | 2 |
| Container/Group | 1 | 1 | 2 |
| DataField | 1 | 1 | 2 |
| DataColumn | 10 | 1 | 11 |
| ReferenceField | 1 | 0 | 1 |
| TabularReferenceField | 3 | 1 | 4 |
| OperationForm | 10 | 1 | 11 |
| TableOperation | 5 | 0 | 5 |
| TransferObjectTable | 2 | 0 | 2 |
| TransferObjectView | 1 | 0 | 1 |
| ActionButton | 0 | 1 | 1 |
| ActionGroup | 1 | 3 | 4 |
| Icon | 0 | 1 | 1 |
| MenuItem | 0 | 1 | 1 |
| **Total** | **38** | **11** | **49** |
