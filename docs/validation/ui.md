# UI Validations

This document describes all validation rules for UI components in the ESM metamodel, including widgets, containers, data fields, reference fields, tables, actions, and operations.

## Table of Contents

- [Overview](#overview)
- [Widget Validations](#widget-validations)
- [Container Validations](#container-validations)
- [DataField Validations](#datafield-validations)
- [DataColumn Validations](#datacolumn-validations)
- [ReferenceField Validations](#referencefield-validations)
- [TabularReferenceField Validations](#tabularreferencefield-validations)
- [TransferObjectView Validations](#transferobjectview-validations)
- [TransferObjectTable Validations](#transferobjecttable-validations)
- [Component Validations](#component-validations)
- [OperationForm Validations](#operationform-validations)
- [TableOperation Validations](#tableoperation-validations)
- [ActionButton Validations](#actionbutton-validations)
- [ActionGroup Validations](#actiongroup-validations)
- [Icon Validations](#icon-validations)
- [MenuItem Validations](#menuitem-validations)

---

## Overview

The UI validation system ensures that user interface definitions are complete, consistent, and properly connected to the underlying data model. These validations help catch errors early and ensure a functional UI can be generated.

### UI Component Hierarchy

```
TransferObjectType
├── view: TransferObjectView
│   ├── groups: Group[]
│   │   ├── dataFields: DataField[]
│   │   ├── referenceFields: ReferenceField[]
│   │   ├── tabularReferenceFields: TabularReferenceField[]
│   │   │   └── columns: DataColumn[]
│   │   ├── actionButtons: ActionButton[]
│   │   ├── actionGroups: ActionGroup[]
│   │   │   └── actions: ActionButton[]
│   │   └── operationForms: OperationForm[]
│   └── widgets: Widget[] (all nested widgets)
└── table: TransferObjectTable
    └── columns: DataColumn[]
```

### Key Concepts

- **Widget**: Base type for all UI components with unique naming
- **Container**: Groups that can contain other widgets
- **DataField**: Displays/edits a single attribute value
- **DataColumn**: Displays an attribute in a table column
- **ReferenceField**: Displays/edits a single reference (link)
- **TabularReferenceField**: Displays a collection of references in a table
- **OperationForm**: Button that triggers an operation
- **ActionGroup**: Groups related action buttons together

---

## Widget Validations

**Source**: `model/src/main/epsilon/validations/ui/widget.evl`

### WidgetNameIsUniqueInContainer

**Type**: Constraint (Error)

**Purpose**: Ensures all widgets within a view have unique names for proper identification and event handling.

**Rule**: No two widgets in the same root container can have the same name.

**EVL Code**:
```evl
constraint WidgetNameIsUniqueInContainer {
    check: not esmUtils.getAllWidgetsOfContainer(self.getRoot()).excluding(self).exists(o | o.name == self.name)
    message: "Widget " + self.name + " name is not unique in container: " + self.getRoot().getFQName() + "."
}
```

**Why This Matters**: Widget names are used for:
- Event handling and callbacks
- State management
- Test automation selectors
- Accessibility labels

**Valid Example**:
```
TransferObjectView CustomerView {
    groups: [
        Group "personal" {
            dataFields: [
                DataField "firstName" { ... }
                DataField "lastName" { ... }
            ]
        }
        Group "contact" {
            dataFields: [
                DataField "email" { ... }    // OK: Different name
            ]
        }
    ]
}
```

**Invalid Example**:
```
TransferObjectView CustomerView {
    groups: [
        Group "info" {
            dataFields: [
                DataField "name" { ... }
            ]
        }
        Group "details" {
            dataFields: [
                DataField "name" { ... }     // ERROR: Duplicate widget name
            ]
        }
    ]
}
```

---

## Container Validations

**Source**: `model/src/main/epsilon/validations/ui/container.evl`

### FrameContainerCannotContainFrameContainer

**Type**: Constraint (Error)

**Purpose**: Prevents nested frame containers which would create confusing UI hierarchy.

**Rule**: If a container is marked as a frame, it cannot contain other frame containers.

**EVL Code**:
```evl
constraint FrameContainerCannotContainFrameContainer {
    check: self.frame implies esmUtils.getAllInnerFrameContainers(self).isEmpty()
    message: "Framed group: " + self.name + " cannot contain framed groups."
}
```

**What is a Frame**: A frame is a container with visual boundaries (border, title, background) that groups related content.

**Valid Example**:
```
Group "customerInfo" {
    frame: true
    groups: [
        Group "address" { frame: false }   // OK: Inner group is not framed
        Group "contact" { frame: false }
    ]
}
```

**Invalid Example**:
```
Group "customerInfo" {
    frame: true
    groups: [
        Group "address" { frame: true }    // ERROR: Nested frame container
    ]
}
```

---

### GroupHasLabelOrIcon

**Type**: Critique (Warning)

**Purpose**: Ensures groups in switch views (tabs) have identifiable labels or icons.

**Guard**: `self.eContainer().isKindOf(ESM!SwitchView)`

**Rule**: Groups in switch views should have either a label or an icon for tab identification.

**EVL Code**:
```evl
critique GroupHasLabelOrIcon {
    guard: self.eContainer().isKindOf(ESM!SwitchView)
    check: (self.label.isDefined() and self.label.trim().length() > 0) or (self.iconName.isDefined() and self.iconName.trim().length() > 0)
    message: "Group of " + self.eContainer().getFQName() + " should have a label or an icon defined."
}
```

**Valid Example**:
```
SwitchView {
    groups: [
        Group "general" { label: "General Info" }
        Group "settings" { iconName: "settings" }
    ]
}
```

---

## DataField Validations

**Source**: `model/src/main/epsilon/validations/ui/dataField.evl`

### DataFeatureIsValid

**Type**: Constraint (Error)

**Purpose**: Ensures data fields reference valid attributes from the root type.

**Rule**: The data feature's member must be an attribute of the root container's type.

**EVL Code**:
```evl
constraint DataFeatureIsValid {
    check: esmUtils.getAllDataMembers(self.getRoot().eContainer).includes(self.dataFeature.getMember())
    message: "Attribute: " + self.dataFeature.getMember().name  + " of data field " + self.getFQName() + " must belong to the root type: " + self.getRoot().eContainer.name
}
```

**Valid Example**:
```
TransferObjectType CustomerDTO {
    attributes: [firstName: String, lastName: String]
    view: TransferObjectView {
        dataFields: [
            DataField { dataFeature: firstName }  // OK: firstName is in CustomerDTO
        ]
    }
}
```

**Invalid Example**:
```
TransferObjectType CustomerDTO {
    attributes: [firstName: String]
    view: TransferObjectView {
        dataFields: [
            DataField { dataFeature: orderCount }  // ERROR: orderCount not in CustomerDTO
        ]
    }
}
```

---

### BinaryDataFieldHasLabelOrIcon

**Type**: Critique (Warning)

**Purpose**: Binary data fields (file uploads, images) should have labels or icons for user clarity.

**Guard**: `self.dataFeature.getMember().dataType.isKindOf(ESM!BinaryType)`

**Rule**: Binary type fields should have a label or icon defined.

**EVL Code**:
```evl
critique BinaryDataFieldHasLabelOrIcon {
    guard: self.dataFeature.getMember().dataType.isKindOf(ESM!BinaryType)
    check: (self.label.isDefined() and self.label.trim().length() > 0) or (self.iconName.isDefined() and self.iconName.trim().length() > 0)
    message: "Data Field of binary data should have a label or an icon defined. (" + self.getFQName() + ")"
}
```

---

## DataColumn Validations

**Source**: `model/src/main/epsilon/validations/ui/dataColumn.evl`

### DataFeatureInTableIsValid

**Type**: Constraint (Error)

**Purpose**: Ensures columns in transfer object tables reference valid attributes.

**Guard**: `self.eContainer.isKindOf(ESM!TransferObjectTable)`

**Rule**: The column's data feature must be an attribute of the parent transfer object type.

**EVL Code**:
```evl
constraint DataFeatureInTableIsValid {
    guard: self.eContainer.isKindOf(ESM!TransferObjectTable)
    check: esmUtils.getAllDataMembers(self.eContainer.eContainer).includes(self.dataFeature.getMember())
    message: "Attribute: " + self.dataFeature.getMember().name  + " of data column " + self.getFQName() + " must belong to the root type: " + self.eContainer.eContainer.name
}
```

---

### DataFeatureInTableReferenceIsValid

**Type**: Constraint (Error)

**Purpose**: Ensures columns in tabular reference fields reference valid attributes from the referenced type.

**Guard**: `self.eContainer.isKindOf(ESM!TabularReferenceField)`

**Rule**: The column's data feature must be an attribute from one of the relation targets.

**EVL Code**:
```evl
constraint DataFeatureInTableReferenceIsValid {
    guard: self.eContainer.isKindOf(ESM!TabularReferenceField)
    check: esmUtils.getAllRelationFeatures(self.getRoot().eContainer)
        .collect(r | esmUtils.getAllDataMembers(r.target)).flatten().includes(self.dataFeature.getMember())
    message: "Attribute: " + self.dataFeature.getMember().name  + " of data column " + self.getFQName() + " must belong to a reference of the root type: " + self.getRoot().eContainer.name
}
```

---

### DataColumnHasLabel

**Type**: Critique (Warning)

**Purpose**: Data columns should have labels for table headers.

**Rule**: Every data column should have a non-empty label.

**EVL Code**:
```evl
critique DataColumnHasLabel {
    check: self.label.isDefined() and self.label.trim().length() > 0
    message: "Data column should have a label defined (" + self.getFQName() + ")"
}
```

---

## ReferenceField Validations

**Source**: `model/src/main/epsilon/validations/ui/referenceField.evl`

### RelationFeatureIsValid

**Type**: Constraint (Error)

**Purpose**: Ensures reference fields point to valid relations from the root type.

**Rule**: The relation feature must be a relation of the root container's type.

**EVL Code**:
```evl
constraint RelationFeatureIsValid {
    check: esmUtils.getAllRelationFeatures(self.getRoot().eContainer).includes(self.relationFeature.getMember())
    message: "Reference: " + self.relationFeature.getMember().name  + " of reference field " + self.getFQName() + " must belong to the root type: " + self.getRoot().eContainer.name
}
```

**Valid Example**:
```
TransferObjectType OrderDTO {
    relations: [customer: CustomerDTO]
    view: TransferObjectView {
        referenceFields: [
            ReferenceField { relationFeature: customer }  // OK: customer is a relation
        ]
    }
}
```

---

## TabularReferenceField Validations

**Source**: `model/src/main/epsilon/validations/ui/tabularReferenceField.evl`

### ExposedTargetDefinedTableHasColumns

**Type**: Constraint (Error)

**Purpose**: Ensures that when the target type defines its own table, that table has columns.

**Guard**: `self.satisfies("ExposedTableTargetHasAttributes")`

**Rule**: The target's table (if defined) must have columns.

**EVL Code**:
```evl
constraint ExposedTargetDefinedTableHasColumns {
    guard: self.satisfies("ExposedTableTargetHasAttributes")
    check: self.relationFeature.getMember().target.table.isDefined() and self.relationFeature.getMember().target.table.columns.notEmpty()
    message: "Columns are not defined for viewable (target defined) table: " + self.getRoot().eContainer.name + "." + self.relationFeature.getMember().name
}
```

---

### ExposedTableHasColumns

**Type**: Constraint (Error)

**Purpose**: Ensures tabular reference fields have columns defined.

**Guard**: `self.satisfies("ExposedTableTargetHasAttributes")`

**Rule**: The tabular reference field must have columns.

**EVL Code**:
```evl
constraint ExposedTableHasColumns {
    guard: self.satisfies("ExposedTableTargetHasAttributes")
    check: self.columns.notEmpty()
    message: "Columns are not defined for viewable table: " + self.getRoot().eContainer.name + "." + self.relationFeature.getMember().name
}
```

---

### ExposedTableTargetHasAttributes

**Type**: Constraint (Error)

**Purpose**: Ensures the target type has attributes to display in columns.

**Guard**: `esmUtils.isExposedByHumanActorKind(self.getRoot().eContainer())`

**Rule**: The relation target must have at least one attribute.

**EVL Code**:
```evl
constraint ExposedTableTargetHasAttributes {
    guard: esmUtils.isExposedByHumanActorKind(self.getRoot().eContainer())
    check: self.relationFeature.getMember().target.getAllAttributes().size() > 0
    message: "Columns are not defined for viewable table: " + self.getRoot().eContainer.name + "." + self.relationFeature.getMember().name
}
```

---

### TabularReferenceHasLabelOrIcon

**Type**: Critique (Warning)

**Purpose**: Association references should have labels or icons for user identification.

**Guard**: `self.relationFeature.getMember().relationKind == ESM!RelationKind#ASSOCIATION`

**Rule**: Association tabular references should have a label or icon.

**EVL Code**:
```evl
critique TabularReferenceHasLabelOrIcon {
    guard: self.relationFeature.getMember().relationKind == ESM!RelationKind#ASSOCIATION
    check: (self.label.isDefined() and self.label.trim().length() > 0) or (self.iconName.isDefined() and self.iconName.trim().length() > 0)
    message: "Reference Field " + self.getFQName() + " should have a label or an icon defined."
}
```

---

## TransferObjectView Validations

**Source**: `model/src/main/epsilon/validations/ui/transferObjectView.evl`

### TitleAttributeIsSetWhenTitleFromIsAttribute

**Type**: Constraint (Error)

**Purpose**: Ensures views that derive their title from an attribute have the attribute specified.

**Guard**: `self.titleFrom == ESM!TitleFrom#ATTRIBUTE`

**Rule**: When `titleFrom` is `ATTRIBUTE`, `titleAttribute` must be defined.

**EVL Code**:
```evl
constraint TitleAttributeIsSetWhenTitleFromIsAttribute {
    guard: self.titleFrom == ESM!TitleFrom#ATTRIBUTE
    check: self.titleAttribute.isDefined()
    message: "The Title Attribute has to be set for " + self.getFQName()
}
```

**Title Sources**:
- `LABEL`: Static label text
- `ATTRIBUTE`: Dynamic title from an attribute value
- `EXPRESSION`: Computed title expression

**Valid Example**:
```
TransferObjectView CustomerView {
    titleFrom: ATTRIBUTE
    titleAttribute: fullName  // Required when titleFrom is ATTRIBUTE
}
```

**Invalid Example**:
```
TransferObjectView CustomerView {
    titleFrom: ATTRIBUTE
    // ERROR: Missing titleAttribute
}
```

---

## TransferObjectTable Validations

**Source**: `model/src/main/epsilon/validations/ui/transferObjectTable.evl`

### ExposedTransferObjectTableHasColumns

**Type**: Constraint (Error)

**Purpose**: Ensures tables exposed to human actors have columns for display.

**Guard**: `self.satisfies("ExposedTableTargetHasAttributes")`

**Rule**: Tables accessible by human actors must have columns defined.

**EVL Code**:
```evl
constraint ExposedTransferObjectTableHasColumns {
    guard: self.satisfies("ExposedTableTargetHasAttributes")
    check: self.columns.notEmpty()
    message: "Columns are not defined for the viewable table of " + self.eContainer.name + ". (" +  
      ESM!Access.all().select(a | a.upper <> 1 and a.eContainer.kind == ESM!ActorKind#HUMAN and a.target == self.eContainer)
                      .collect(a | a.eContainer.name + "." + a.name).concat(", ") + ")"
}
```

---

### ExposedTableTargetHasAttributes

**Type**: Constraint (Error)

**Purpose**: Ensures types exposed as tables have attributes to display.

**Guard**: Human actor has access with collection cardinality (`upper <> 1`).

**Rule**: The transfer object type must have attributes.

**EVL Code**:
```evl
constraint ExposedTableTargetHasAttributes {
    guard: ESM!Access.all().exists(a | a.upper <> 1 and a.eContainer.kind == ESM!ActorKind#HUMAN and a.target == self.eContainer)
    check: self.eContainer.getAllAttributes().size() > 0
    message: "Columns are not defined for the viewable table of " + self.eContainer.name
}
```

---

## Component Validations

**Source**: `model/src/main/epsilon/validations/ui/component.evl`

### EnabledByIsValid

**Type**: Constraint (Error)

**Purpose**: Ensures the `enabledBy` condition references a valid attribute.

**Guard**: `self.enabledBy.isDefined()`

**Rule**: The enabledBy attribute must be from the root type (or special case for operation forms in tabular references).

**EVL Code**:
```evl
constraint EnabledByIsValid {
    guard: self.enabledBy.isDefined()
    check: (self.isKindOf(ESM!OperationForm) and self.eContainer.eContainer.isKindOf(ESM!TabularReferenceField)) or self.getRoot().eContainer.getAllAttributes().exists(a | a == self.enabledBy)
    message: "Enabled By condition must be an attribute of the root type: " + 
        self.getRoot().eContainer.name + " (component: " + self.getFQName() + ")"
}
```

---

### EnabledByIsBooleanType

**Type**: Constraint (Error)

**Purpose**: Ensures the `enabledBy` attribute is a boolean for conditional enablement.

**Guard**: `self.enabledBy.isDefined()`

**Rule**: The enabledBy attribute must be of BooleanType.

**EVL Code**:
```evl
constraint EnabledByIsBooleanType {
    guard: self.enabledBy.isDefined()
    check: self.enabledBy.dataType.isKindOf(ESM!BooleanType)
    message: "Enabled By condition must be a boolean attribute of the root type: " + 
        self.getRoot().eContainer.name + " (component: " + self.getFQName() + ")"
}
```

**Valid Example**:
```
TransferObjectType OrderDTO {
    attributes: [
        canEdit: Boolean
        status: String
    ]
    view: TransferObjectView {
        actionButtons: [
            ActionButton "edit" { enabledBy: canEdit }  // OK: Boolean type
        ]
    }
}
```

**Invalid Example**:
```
ActionButton "edit" { enabledBy: status }  // ERROR: status is String, not Boolean
```

---

## OperationForm Validations

**Source**: `model/src/main/epsilon/validations/ui/operationForm.evl`

### OperationIsValid

**Type**: Constraint (Error)

**Purpose**: Ensures the operation form references a valid operation.

**Rule**: The operation must be resolvable from the root type.

**EVL Code**:
```evl
constraint OperationIsValid {
    check: self.getOperationReference() <> null
    message: "Operation: " + self.`operation`  + " of operation form " + self.getFQName() + " must belong to the root type: " + self.getRoot().eContainer.name
}
```

---

### ConfirmationConditionIsSet

**Type**: Constraint (Error)

**Purpose**: Conditional confirmations require a condition attribute.

**Guard**: `self.confirmationType == ESM!ConfirmationType#CONDITIONAL`

**Rule**: When confirmation type is CONDITIONAL, confirmationCondition must be defined.

**EVL Code**:
```evl
constraint ConfirmationConditionIsSet {
    guard: self.confirmationType == ESM!ConfirmationType#CONDITIONAL
    check: self.confirmationCondition.isDefined()
    message: "Confirmation condition must be set, because confirmation type is CONDITIONAL" + 
        " (operation: " + self.getRoot().eContainer.name + "." + self.`operation` + " of operation form: " + self.getFQName() + ")"
}
```

---

### ConfirmationConditionIsValid

**Type**: Constraint (Error)

**Purpose**: Confirmation condition must reference a valid attribute.

**Guard**: `self.satisfies("ConfirmationConditionIsSet")`

**Rule**: The confirmation condition must be an attribute of the root type.

**EVL Code**:
```evl
constraint ConfirmationConditionIsValid {
    guard: self.satisfies("ConfirmationConditionIsSet")
    check: self.getRoot().eContainer.getAllAttributes().exists(a | a == self.confirmationCondition)
    message: "Confirmation condition must be an attribute of the root type" + 
        " (operation: " + self.getRoot().eContainer.name + "." + self.`operation` + " of operation form: " + self.getFQName() + ")"
}
```

---

### ConfirmationConditionIsBooleanType

**Type**: Constraint (Error)

**Purpose**: Confirmation condition must be boolean for true/false evaluation.

**Guard**: `self.satisfies("ConfirmationConditionIsSet")`

**Rule**: The confirmation condition attribute must be BooleanType.

**EVL Code**:
```evl
constraint ConfirmationConditionIsBooleanType {
    guard: self.satisfies("ConfirmationConditionIsSet")
    check: self.confirmationCondition.dataType.isKindOf(ESM!BooleanType)
    message: "Confirmation condition must be a boolean attribute of the root type" + 
        " (operation: " + self.getRoot().eContainer.name + "." + self.`operation` + " of operation form: " + self.getFQName() + ")"
}
```

---

### ConfirmationMessageIsSetForConditional

**Type**: Constraint (Error)

**Purpose**: Conditional confirmations require a message to show.

**Guard**: `self.confirmationType == ESM!ConfirmationType#CONDITIONAL`

**Rule**: Confirmation message must be defined and non-empty.

**EVL Code**:
```evl
constraint ConfirmationMessageIsSetForConditional {
    guard: self.confirmationType == ESM!ConfirmationType#CONDITIONAL
    check: self.confirmationMessage.isDefined() and self.confirmationMessage.trim().length() > 0
    message: "Confirmation message must be set, because confirmation type is CONDITIONAL" + 
        " (operation: " + self.getRoot().eContainer.name + "." + self.`operation` + " of operation form: " + self.getFQName() + ")"
}
```

---

### ConfirmationMessageIsSetForMandatory

**Type**: Constraint (Error)

**Purpose**: Mandatory confirmations require a message to show.

**Guard**: `self.confirmationType == ESM!ConfirmationType#MANDATORY`

**Rule**: Confirmation message must be defined and non-empty.

**EVL Code**:
```evl
constraint ConfirmationMessageIsSetForMandatory {
    guard: self.confirmationType == ESM!ConfirmationType#MANDATORY
    check: self.confirmationMessage.isDefined() and self.confirmationMessage.trim().length() > 0
    message: "Confirmation message must be set, because confirmation type is MANDATORY" + 
        " (operation: " + self.getRoot().eContainer.name + "." + self.`operation` + " of operation form: " + self.getFQName() + ")"
}
```

### Confirmation Types Summary

| Type | Condition Required | Message Required | Behavior |
|------|-------------------|------------------|----------|
| `NONE` | No | No | No confirmation dialog |
| `MANDATORY` | No | Yes | Always show confirmation |
| `CONDITIONAL` | Yes (Boolean) | Yes | Show if condition is true |

---

### OperationFormHasLabelOrIcon

**Type**: Critique (Warning)

**Purpose**: Operation buttons should be identifiable to users.

**Guard**: `not self.eContainer().isKindOf(ESM!MenuItem)`

**Rule**: Operation forms (except those in menus) should have a label or icon.

**EVL Code**:
```evl
critique OperationFormHasLabelOrIcon {
    guard: not self.eContainer().isKindOf(ESM!MenuItem)
    check: (self.label.isDefined() and self.label.trim().length() > 0) or (self.iconName.isDefined() and self.iconName.trim().length() > 0)
    message: "Button should have a label or an icon defined. (operation: " + self.getRoot().eContainer.name + "." + self.`operation` + " of operation form: " + self.getFQName() + ")"
}
```

---

### MappedInputTargetTableIsDefined

**Type**: Constraint (Error)

**Purpose**: Operations with mapped input types need tables for selection UI.

**Guard**: Operation has input with mapped target.

**Rule**: Mapped input target must have a table defined.

**EVL Code**:
```evl
constraint MappedInputTargetTableIsDefined {
    guard: self.satisfies("OperationIsValid") and self.getOperationReference().getMember().input.isDefined() and self.getOperationReference().getMember().input.target.isMapped()
    check: self.getOperationReference().getMember().input.target.table.isDefined()
    message: "Mapped input of operation: " + self.getRoot().eContainer.name + "." + self.`operation` + " should have a table defined."
}
```

---

### MappedInputTargetTableHasColumn

**Type**: Constraint (Error)

**Purpose**: Input selection tables need columns.

**Guard**: `self.satisfies("MappedInputTargetHasAttributes")`

**Rule**: The input target's table must have columns.

---

### MappedInputTargetHasAttributes

**Type**: Constraint (Error)

**Purpose**: Input targets need attributes for display in selection UI.

**Guard**: `self.satisfies("MappedInputTargetTableIsDefined")`

**Rule**: The input target must have attributes.

---

## TableOperation Validations

**Source**: `model/src/main/epsilon/validations/ui/tableOperation.evl`

### TabularReferenceFieldHasNonAbstractOrInitTableOperation

**Type**: Constraint (Error)

**Purpose**: Table operations in tabular reference fields must be concrete operations.

**Guard**: Table operation in TabularReferenceField, not bulk.

**Rule**: Operation cannot be ABSTRACT or INITIALIZER.

**EVL Code**:
```evl
constraint TabularReferenceFieldHasNonAbstractOrInitTableOperation {
    guard: self.eContainer.isKindOf(ESM!TabularReferenceField) and self.isTableOperation() and not self.isBulk
    check: self.`operation`.operationType <> ESM!OperationType#ABSTRACT and self.`operation`.operationType <> ESM!OperationType#INITIALIZER
    message: 'In field "' + self.eContainer.name + '", the table operation "' + self.operationForm.getName() + '" cannot be ABSTRACT or INITIALIZER.'
}
```

---

### TransferObjectTableHasStaticTableOperation

**Type**: Constraint (Error)

**Purpose**: Table-level operations on transfer object tables must be static.

**Guard**: Table operation in TransferObjectTable, not bulk.

**Rule**: Operation must be STATIC.

**EVL Code**:
```evl
constraint TransferObjectTableHasStaticTableOperation {
    guard: self.eContainer.isKindOf(ESM!TransferObjectTable) and self.isTableOperation() and not self.isBulk
    check: self.`operation`.operationType == ESM!OperationType#STATIC
    message: 'In table "' + self.eContainer.name + '", the operation "' + self.operationForm.getName() + '" must be STATIC.'
}
```

---

### TabularHasInstanceOrMappedBulkTableOperation

**Type**: Constraint (Error)

**Purpose**: Bulk operations work on instances and must be INSTANCE or MAPPED.

**Guard**: Table operation with `isBulk = true`

**Rule**: Bulk operations must be INSTANCE or MAPPED type.

**EVL Code**:
```evl
constraint TabularHasInstanceOrMappedBulkTableOperation {
    guard: self.isTableOperation() and self.isBulk
    check: self.`operation`.operationType == ESM!OperationType#INSTANCE or self.`operation`.operationType == ESM!OperationType#MAPPED
    message: 'For the tabular "' + self.eContainer.name + '", the BULK table operation "' + self.operationForm.getName() + '" must be of type INSTANCE or MAPPED.'
}
```

---

### TabularBulkTableOperationDoesntHaveInputAndOutput

**Type**: Constraint (Error)

**Purpose**: Bulk operations operate on selections and shouldn't have I/O parameters.

**Guard**: Bulk table operation.

**Rule**: Bulk operations cannot have input or output parameters.

**EVL Code**:
```evl
constraint TabularBulkTableOperationDoesntHaveInputAndOutput {
    guard: self.isTableOperation() and self.isBulk
    check: self.`operation`.getInput() == null and self.`operation`.getOutput() == null
    message: 'For the tabular "' + self.eContainer.name + '", the BULK table operation "' + self.operationForm.getName() + '" should not have input or output parameter.'
}
```

---

### TabularHasInstanceOrMappedRowOperation

**Type**: Constraint (Error)

**Purpose**: Row operations work on individual instances.

**Guard**: `self.isRowOperation()`

**Rule**: Row operations must be INSTANCE or MAPPED type.

**EVL Code**:
```evl
constraint TabularHasInstanceOrMappedRowOperation {
    guard: self.isRowOperation()
    check: self.`operation`.operationType == ESM!OperationType#INSTANCE or self.`operation`.operationType == ESM!OperationType#MAPPED
    message: 'For the tabular "' + self.eContainer.name + '", the row operation "' + self.operationForm.getName() + '" must be of type INSTANCE or MAPPED.'
}
```

### Table Operation Types Summary

| Location | Operation Kind | Allowed Types | Notes |
|----------|---------------|---------------|-------|
| TransferObjectTable | Table (non-bulk) | STATIC | Table-level actions |
| TabularReferenceField | Table (non-bulk) | Not ABSTRACT, not INITIALIZER | Field-level table actions |
| Any tabular | Table (bulk) | INSTANCE, MAPPED | Multi-select operations, no I/O |
| Any tabular | Row | INSTANCE, MAPPED | Per-row operations |

---

## ActionButton Validations

**Source**: `model/src/main/epsilon/validations/ui/actionButton.evl`

### ActionButtonHasLabelOrIcon

**Type**: Critique (Warning)

**Purpose**: Action buttons should be identifiable to users.

**Rule**: Action buttons should have either a label or an icon.

**EVL Code**:
```evl
critique ActionButtonHasLabelOrIcon {
    check: (self.label.isDefined() and self.label.trim().length() > 0) or (self.iconName.isDefined() and self.iconName.trim().length() > 0)
    message: "Action Button should have a label or an icon defined. (" + self.getFQName() + ")"
}
```

---

## ActionGroup Validations

**Source**: `model/src/main/epsilon/validations/ui/actionGroup.evl`

### FeaturedActionsValueIsNonNegative

**Type**: Critique (Warning)

**Purpose**: Featured actions count cannot be negative.

**Rule**: `featuredActions >= 0`

**EVL Code**:
```evl
critique FeaturedActionsValueIsNonNegative {
    check: self.featuredActions >= 0
    message: "Number of action group's featured actions should be greater than or equal to zero. (" + self.getFQName() + ")"
}
```

---

### FeaturedActionsValueIsValid

**Type**: Critique (Warning)

**Purpose**: Cannot feature more actions than exist.

**Rule**: `featuredActions <= actions.size()`

**EVL Code**:
```evl
critique FeaturedActionsValueIsValid {
    check: self.featuredActions <= self.actions.size()
    message: "Action group should not have more featured actions than actions. (" + self.getFQName() + ")"
}
```

**What are Featured Actions**: Featured actions are displayed prominently (e.g., as visible buttons), while non-featured actions are hidden in a dropdown/menu.

---

### ActionGroupHasLabelOrIcon

**Type**: Critique (Warning)

**Purpose**: Groups with hidden actions need identification for the dropdown trigger.

**Guard**: `self.featuredActions < self.actions.size()` (has hidden actions)

**Rule**: Groups with hidden actions should have a label or icon for the dropdown button.

**EVL Code**:
```evl
critique ActionGroupHasLabelOrIcon {
    guard: self.featuredActions < self.actions.size()
    check: (self.label.isDefined() and self.label.trim().length() > 0) or (self.iconName.isDefined() and self.iconName.trim().length() > 0)
    message: "Action group with hidden actions should have a label or an icon defined. (" + self.getFQName() + ")"
}
```

**Valid Example**:
```
ActionGroup "actions" {
    featuredActions: 2
    label: "More Actions"  // Required because 1 action is hidden
    actions: [
        ActionButton "save" { ... }
        ActionButton "cancel" { ... }
        ActionButton "delete" { ... }  // Hidden in dropdown
    ]
}
```

---

## Icon Validations

**Source**: `model/src/main/epsilon/validations/ui/icon.evl`

### IconHasIcon

**Type**: Critique (Warning)

**Purpose**: Icon widgets should actually have an icon specified.

**Rule**: Icon widgets should have a non-empty iconName.

**EVL Code**:
```evl
critique IconHasIcon {
    check: self.iconName.isDefined() and self.iconName.trim().length() > 0
    message: "Icon should have an icon name defined. (" + self.getFQName() + ")"
}
```

---

## MenuItem Validations

**Source**: `model/src/main/epsilon/validations/ui/menuItem.evl`

### MenuItemHasLabelOrIcon

**Type**: Critique (Warning)

**Purpose**: Menu items need identification for user navigation.

**Rule**: Menu items should have either a label or an icon.

**EVL Code**:
```evl
critique MenuItemHasLabelOrIcon {
    check: (self.label.isDefined() and self.label.trim().length() > 0) or (self.iconName.isDefined() and self.iconName.trim().length() > 0)
    message: "Menu Item should have a label or an icon defined. (" + self.getFQName() + ")"
}
```

---

## Summary

### Constraint Summary Table

| Element | Constraint Name | Type | Description |
|---------|----------------|------|-------------|
| Widget | WidgetNameIsUniqueInContainer | Error | Unique names within container |
| Container | FrameContainerCannotContainFrameContainer | Error | No nested frames |
| Group | GroupHasLabelOrIcon | Warning | Switch view groups need labels |
| DataField | DataFeatureIsValid | Error | Attribute must be from root type |
| DataField | BinaryDataFieldHasLabelOrIcon | Warning | Binary fields need labels |
| DataColumn | DataFeatureInTableIsValid | Error | Column attr from parent type |
| DataColumn | DataFeatureInTableReferenceIsValid | Error | Column attr from relation target |
| DataColumn | DataColumnHasLabel | Warning | Columns need labels |
| ReferenceField | RelationFeatureIsValid | Error | Reference from root type |
| TabularReferenceField | ExposedTargetDefinedTableHasColumns | Error | Target table needs columns |
| TabularReferenceField | ExposedTableHasColumns | Error | Field needs columns |
| TabularReferenceField | ExposedTableTargetHasAttributes | Error | Target needs attributes |
| TabularReferenceField | TabularReferenceHasLabelOrIcon | Warning | Associations need labels |
| TransferObjectView | TitleAttributeIsSetWhenTitleFromIsAttribute | Error | Title attr required |
| TransferObjectTable | ExposedTransferObjectTableHasColumns | Error | Tables need columns |
| TransferObjectTable | ExposedTableTargetHasAttributes | Error | Types need attributes |
| Component | EnabledByIsValid | Error | Valid enabledBy attribute |
| Component | EnabledByIsBooleanType | Error | Boolean enabledBy |
| OperationForm | OperationIsValid | Error | Valid operation reference |
| OperationForm | ConfirmationConditionIsSet | Error | Conditional needs condition |
| OperationForm | ConfirmationConditionIsValid | Error | Valid condition attribute |
| OperationForm | ConfirmationConditionIsBooleanType | Error | Boolean condition |
| OperationForm | ConfirmationMessageIsSetForConditional | Error | Conditional needs message |
| OperationForm | ConfirmationMessageIsSetForMandatory | Error | Mandatory needs message |
| OperationForm | OperationFormHasLabelOrIcon | Warning | Buttons need labels |
| OperationForm | MappedInputTargetTableIsDefined | Error | Input needs table |
| OperationForm | MappedInputTargetTableHasColumn | Error | Input table needs columns |
| OperationForm | MappedInputTargetHasAttributes | Error | Input needs attributes |
| TableOperation | TabularReferenceFieldHasNonAbstractOrInitTableOperation | Error | No abstract/init |
| TableOperation | TransferObjectTableHasStaticTableOperation | Error | Must be static |
| TableOperation | TabularHasInstanceOrMappedBulkTableOperation | Error | Bulk must be instance/mapped |
| TableOperation | TabularBulkTableOperationDoesntHaveInputAndOutput | Error | Bulk has no I/O |
| TableOperation | TabularHasInstanceOrMappedRowOperation | Error | Row must be instance/mapped |
| ActionButton | ActionButtonHasLabelOrIcon | Warning | Buttons need labels |
| ActionGroup | FeaturedActionsValueIsNonNegative | Warning | Non-negative featured |
| ActionGroup | FeaturedActionsValueIsValid | Warning | Featured <= total |
| ActionGroup | ActionGroupHasLabelOrIcon | Warning | Hidden actions need label |
| Icon | IconHasIcon | Warning | Icons need iconName |
| MenuItem | MenuItemHasLabelOrIcon | Warning | Menu items need labels |

### Helper Methods Used

- `esmUtils.getAllWidgetsOfContainer(container)` - Gets all widgets in a container
- `esmUtils.getAllInnerFrameContainers(container)` - Gets nested frame containers
- `esmUtils.getAllDataMembers(type)` - Gets all data members of a type
- `esmUtils.getAllRelationFeatures(type)` - Gets all relation features of a type
- `esmUtils.isExposedByHumanActorKind(type)` - Checks if type is exposed to human actors
- `self.getRoot()` - Gets the root container (TransferObjectView)
- `self.getFQName()` - Gets the fully qualified name for error messages
- `self.getOperationReference()` - Resolves operation reference
