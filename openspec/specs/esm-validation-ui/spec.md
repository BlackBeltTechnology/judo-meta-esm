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
| `HiddenByIsValid` | Component | error | `hiddenBy` references attribute of root TransferObjectType | HiddenBy must belong to owner type |
| `HiddenByIsBooleanType` | Component | error | `hiddenBy` attribute is BooleanType | HiddenBy must be boolean |
| `RequiredByIsValid` | Widget | error | `requiredBy` references attribute of root TransferObjectType | RequiredBy must belong to owner type |
| `RequiredByIsBooleanType` | Widget | error | `requiredBy` attribute is BooleanType | RequiredBy must be boolean |

### File: `container.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `FrameContainerCannotContainFrameContainer` | Container (frame=true) | error | No child containers have frame=true | No nested frames |
| `GroupHasLabelOrIcon` | Group (in SwitchView) | warning | Has label or iconName | Tab groups should have label/icon |

### File: `dataField.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `DataFieldMemberIsResolvable` | DataField | error | `self.dataFeature.getMember()` is defined | Data field member must be resolvable |
| `DataFieldMemberHasDataType` | DataField | error | `self.dataFeature.getMember().dataType` is defined (guarded by `DataFieldMemberIsResolvable`) | Data field member must have data type |
| `DataFeatureIsValid` | DataField | error | Data feature belongs to root TransferObjectType hierarchy (guarded by `DataFieldMemberIsResolvable`) | Data feature must belong to owner type |
| `BinaryDataFieldHasLabelOrIcon` | DataField (binary) | warning | Has label or iconName (guarded by `DataFieldMemberIsResolvable`) | Binary fields should have label/icon |

### File: `dataColumn.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `DataColumnMemberIsResolvable` | DataColumn | error | `self.dataFeature.getMember()` is defined | Data column member must be resolvable |
| `DataFeatureInTableIsValid` | DataColumn | error | Direct data feature belongs to root type (guarded by `DataColumnMemberIsResolvable`) | Feature must belong to owner |
| `DataFeatureInTableReferenceIsValid` | DataColumn | error | Reference data feature belongs to referenced type (guarded by `DataColumnMemberIsResolvable`) | Feature must belong to reference |
| `DataColumnHasLabel` | DataColumn | warning | Has a label | Columns should have labels |

### File: `relationColumn.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `RelationColumnMemberIsResolvable` | RelationColumn | error | `self.relationFeature.getMember()` is defined | Relation column member must be resolvable |
| `RelationColumnDataFeatureMemberIsResolvable` | RelationColumn | error | `self.dataFeatureOfRelationFeature.getMember()` is defined | Relation column data feature member must be resolvable |
| `RelationFeatureInTableIsValid` | RelationColumn | error | Relation feature belongs to root TransferObjectType (guarded by `RelationColumnMemberIsResolvable`) | Relation must belong to owner |
| `RelationFeatureInTableReferenceIsValid` | RelationColumn | error | Relation reference belongs to referenced type (guarded by `RelationColumnMemberIsResolvable`) | Reference must belong to owner |
| `RelationFeatureIsCollection` | RelationColumn | error | Relation has upper > 1 (guarded by `RelationColumnMemberIsResolvable`) | Relation must be collection |
| `RelationFeatureIsAggregatedOrComposition` | RelationColumn | error | Relation is aggregation or composition (guarded by `RelationColumnMemberIsResolvable`) | Relation must be aggregation or composition, association is not allowed |
| `DataFeatureOfRelationFeatureIsValid` | RelationColumn | error | Display attribute belongs to relation target type (guarded by `RelationColumnMemberIsResolvable`) | Display attribute must be on target |
| `RelationColumnHasLabel` | RelationColumn | warning | Has a label | Columns should have labels |

### File: `referenceField.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `RelationFeatureIsValid` | ReferenceField | error | Relation feature belongs to root TransferObjectType | Relation must belong to owner |

### File: `tabularReferenceField.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `TabularReferenceFieldMemberIsResolvable` | TabularReferenceField | error | `self.relationFeature.getMember()` is defined | Tabular reference member must be resolvable |
| `ExposedTargetDefinedTableHasColumns` | TabularReferenceField | error | Target's TransferObjectTable has columns (guarded by `TabularReferenceFieldMemberIsResolvable`) | Target table must have columns |
| `ExposedTableHasColumns` | TabularReferenceField | error | Own columns exist (guarded by `TabularReferenceFieldMemberIsResolvable`) | Must have columns |
| `ExposedTableTargetHasAttributes` | TabularReferenceField | error | Target type has attributes (guarded by `TabularReferenceFieldMemberIsResolvable`) | Target must have attributes |
| `TabularReferenceHasLabelOrIcon` | TabularReferenceField | warning | Has label or iconName for association refs (guarded by `TabularReferenceFieldMemberIsResolvable`) | Association refs should have label/icon |

### File: `operationForm.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `OperationIsValid` | OperationForm | error | Operation belongs to root TransferObjectType | Operation must belong to owner |
| `OperationMemberIsResolvable` | OperationForm | error | `self.getOperationReference().getMember()` is defined (guarded by `OperationIsValid`) | Operation member must be resolvable |
| `OperationMustBeStaticInForm` | OperationForm | error | In TransferObjectForm, operation is STATIC (guarded by `OperationMemberIsResolvable`) | Form operations must be static |
| `ConfirmationConditionIsSet` | OperationForm | error | If CONDITIONAL, condition attribute is set | Conditional needs condition |
| `ConfirmationConditionIsValid` | OperationForm | error | Condition is attribute of root type | Condition must be on owner |
| `ConfirmationConditionIsBooleanType` | OperationForm | error | Condition is BooleanType | Condition must be boolean |
| `ConfirmationMessageIsSetForConditional` | OperationForm | error | If CONDITIONAL, message is set | Conditional needs message |
| `ConfirmationMessageIsSetForMandatory` | OperationForm | error | If MANDATORY, message is set | Mandatory needs message |
| `OperationFormHasLabelOrIcon` | OperationForm | warning | Has label or iconName (except in MenuItem) | Should have label/icon |
| `MappedInputTargetTableIsDefined` | OperationForm | error | Mapped input target has table (guarded by `OperationMemberIsResolvable`) | Input target needs table |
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
| `MenuItemOperationHasOperationForm` | MenuItemOperation | error | `self.operationForm` is defined | MenuItemOperation must have operationForm |
| `MenuItemOperationHasTargetTransferObjectType` | MenuItemOperation | error | `self.targetTransferObjectType` is defined | MenuItemOperation must have target TO type |
| `MenuItemOperationHasTargetOperation` | MenuItemOperation | error | `self.targetOperation` is defined | MenuItemOperation must have target operation |

## Summary

| Area | Errors | Warnings | Total |
|------|--------|----------|-------|
| Widget | 1 | 0 | 1 |
| Component/Widget | 6 | 0 | 6 |
| Container/Group | 1 | 1 | 2 |
| DataField | 3 | 1 | 4 |
| DataColumn | 3 | 1 | 4 |
| RelationColumn | 7 | 1 | 8 |
| ReferenceField | 1 | 0 | 1 |
| TabularReferenceField | 4 | 1 | 5 |
| OperationForm | 11 | 1 | 12 |
| TableOperation | 5 | 0 | 5 |
| TransferObjectTable | 2 | 0 | 2 |
| TransferObjectView | 1 | 0 | 1 |
| ActionButton | 0 | 1 | 1 |
| ActionGroup | 1 | 3 | 4 |
| Icon | 0 | 1 | 1 |
| MenuItem/MenuItemOperation | 3 | 1 | 4 |
| **Total** | **49** | **12** | **61** |
