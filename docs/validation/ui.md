# UI Validation Reference

> Source: [JUDO Meta ESM](https://github.com/BlackBeltTechnology/judo-meta-esm)

## Overview

UI validations ensure that user interface definitions are complete, consistent, and properly connected to the underlying data model. These rules catch errors early and ensure functional UI generation.

**Key Concepts:**
- **Widget**: Base type for all UI components with unique naming
- **Container**: Groups that can contain other widgets
- **DataField**: Displays/edits a single attribute
- **DataColumn**: Displays an attribute in a table column
- **ReferenceField**: Displays/edits a single reference
- **TabularReferenceField**: Displays collection in table
- **OperationForm**: Button triggering an operation
- **ActionGroup**: Groups related action buttons

## UI Component Hierarchy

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
│   │   └── operationForms: OperationForm[]
│   └── widgets: Widget[]
└── table: TransferObjectTable
    └── columns: DataColumn[]
```

## Widget Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `WidgetNameIsUniqueInContainer` | Error | Unique names within container |

### WidgetNameIsUniqueInContainer

**Context:** `ESM!Widget`

All widgets within a view must have unique names.

```evl
constraint WidgetNameIsUniqueInContainer {
    check: not esmUtils.getAllWidgetsOfContainer(self.getRoot()).excluding(self)
           .exists(o | o.name == self.name)
    message: "Widget name not unique: " + self.name
}
```

---

## Container Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `FrameContainerCannotContainFrameContainer` | Error | No nested frames |
| `GroupHasLabelOrIcon` | Warning | Switch view groups need labels |

### FrameContainerCannotContainFrameContainer

**Context:** `ESM!Container`

Frame containers cannot contain other frame containers.

```evl
constraint FrameContainerCannotContainFrameContainer {
    check: self.frame implies esmUtils.getAllInnerFrameContainers(self).isEmpty()
    message: "Framed group cannot contain framed groups"
}
```

---

## DataField Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `DataFeatureIsValid` | Error | Attribute must be from root type |
| `BinaryDataFieldHasLabelOrIcon` | Warning | Binary fields need labels |

### DataFeatureIsValid

**Context:** `ESM!DataField`

Data fields must reference valid attributes from the root type.

```evl
constraint DataFeatureIsValid {
    check: esmUtils.getAllDataMembers(self.getRoot().eContainer).includes(self.dataFeature.getMember())
    message: "Attribute must belong to root type"
}
```

---

## DataColumn Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `DataFeatureInTableIsValid` | Error | Column attr from parent type |
| `DataFeatureInTableReferenceIsValid` | Error | Column attr from relation target |
| `DataColumnHasLabel` | Warning | Columns need labels |

---

## ReferenceField Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `RelationFeatureIsValid` | Error | Reference from root type |

### RelationFeatureIsValid

**Context:** `ESM!ReferenceField`

Reference fields must point to valid relations.

```evl
constraint RelationFeatureIsValid {
    check: esmUtils.getAllRelationFeatures(self.getRoot().eContainer)
           .includes(self.relationFeature.getMember())
    message: "Reference must belong to root type"
}
```

---

## TabularReferenceField Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `ExposedTargetDefinedTableHasColumns` | Error | Target table needs columns |
| `ExposedTableHasColumns` | Error | Field needs columns |
| `ExposedTableTargetHasAttributes` | Error | Target needs attributes |
| `TabularReferenceHasLabelOrIcon` | Warning | Associations need labels |

---

## TransferObjectView Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `TitleAttributeIsSetWhenTitleFromIsAttribute` | Error | Title attr required when titleFrom=ATTRIBUTE |

### TitleAttributeIsSetWhenTitleFromIsAttribute

**Context:** `ESM!TransferObjectView`  
**Guard:** `titleFrom == ATTRIBUTE`

```evl
constraint TitleAttributeIsSetWhenTitleFromIsAttribute {
    guard: self.titleFrom == ESM!TitleFrom#ATTRIBUTE
    check: self.titleAttribute.isDefined()
    message: "Title attribute required when titleFrom is ATTRIBUTE"
}
```

**Title Sources:**

| TitleFrom | Description | Requires |
|-----------|-------------|----------|
| `LABEL` | Static label | label |
| `ATTRIBUTE` | Dynamic from attribute | titleAttribute |
| `EXPRESSION` | Computed | expression |

---

## TransferObjectTable Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `ExposedTransferObjectTableHasColumns` | Error | Tables need columns |
| `ExposedTableTargetHasAttributes` | Error | Types need attributes |

---

## Component Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `EnabledByIsValid` | Error | Valid enabledBy attribute |
| `EnabledByIsBooleanType` | Error | enabledBy must be Boolean |

### EnabledByIsBooleanType

**Context:** `ESM!Component`  
**Guard:** enabledBy is defined

```evl
constraint EnabledByIsBooleanType {
    guard: self.enabledBy.isDefined()
    check: self.enabledBy.dataType.isKindOf(ESM!BooleanType)
    message: "enabledBy must be Boolean"
}
```

**Valid:**
```
TransferObjectType OrderDTO {
    attributes: [canEdit: Boolean]
    view: TransferObjectView {
        actionButtons: [
            ActionButton "edit" { enabledBy: canEdit }
        ]
    }
}
```

---

## OperationForm Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `OperationIsValid` | Error | Valid operation reference |
| `ConfirmationConditionIsSet` | Error | Conditional needs condition |
| `ConfirmationConditionIsValid` | Error | Valid condition attribute |
| `ConfirmationConditionIsBooleanType` | Error | Boolean condition |
| `ConfirmationMessageIsSetForConditional` | Error | Conditional needs message |
| `ConfirmationMessageIsSetForMandatory` | Error | Mandatory needs message |
| `OperationFormHasLabelOrIcon` | Warning | Buttons need labels |
| `MappedInputTargetTableIsDefined` | Error | Input needs table |
| `MappedInputTargetTableHasColumn` | Error | Input table needs columns |
| `MappedInputTargetHasAttributes` | Error | Input needs attributes |

### Confirmation Types

| Type | Condition | Message | Behavior |
|------|-----------|---------|----------|
| `NONE` | No | No | No confirmation |
| `MANDATORY` | No | Yes | Always confirm |
| `CONDITIONAL` | Yes (Boolean) | Yes | Confirm if condition true |

---

## TableOperation Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `TabularReferenceFieldHasNonAbstractOrInitTableOperation` | Error | No abstract/init |
| `TransferObjectTableHasStaticTableOperation` | Error | Must be static |
| `TabularHasInstanceOrMappedBulkTableOperation` | Error | Bulk must be instance/mapped |
| `TabularBulkTableOperationDoesntHaveInputAndOutput` | Error | Bulk has no I/O |
| `TabularHasInstanceOrMappedRowOperation` | Error | Row must be instance/mapped |

### Table Operation Types

| Location | Kind | Allowed Types | Notes |
|----------|------|---------------|-------|
| TransferObjectTable | Table (non-bulk) | STATIC | Table-level |
| TabularReferenceField | Table (non-bulk) | Not ABSTRACT/INIT | Field-level |
| Any tabular | Table (bulk) | INSTANCE, MAPPED | Multi-select, no I/O |
| Any tabular | Row | INSTANCE, MAPPED | Per-row |

---

## ActionButton Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `ActionButtonHasLabelOrIcon` | Warning | Buttons need labels/icons |

---

## ActionGroup Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `FeaturedActionsValueIsNonNegative` | Warning | featuredActions >= 0 |
| `FeaturedActionsValueIsValid` | Warning | featuredActions <= total |
| `ActionGroupHasLabelOrIcon` | Warning | Hidden actions need label |

### Featured Actions

Featured actions display prominently; non-featured actions hide in dropdown.

```evl
ActionGroup "actions" {
    featuredActions: 2
    label: "More Actions"  // Required: has hidden action
    actions: [
        ActionButton "save" { ... }    // Featured
        ActionButton "cancel" { ... }  // Featured
        ActionButton "delete" { ... }  // Hidden in dropdown
    ]
}
```

---

## Icon Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `IconHasIcon` | Warning | Icons need iconName |

---

## MenuItem Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `MenuItemHasLabelOrIcon` | Warning | Menu items need labels |

---

## Helper Methods

| Method | Description |
|--------|-------------|
| `esmUtils.getAllWidgetsOfContainer(container)` | Get all widgets |
| `esmUtils.getAllInnerFrameContainers(container)` | Get nested frames |
| `esmUtils.getAllDataMembers(type)` | Get all attributes |
| `esmUtils.getAllRelationFeatures(type)` | Get all relations |
| `esmUtils.isExposedByHumanActorKind(type)` | Check human actor exposure |
| `self.getRoot()` | Get root container |
| `self.getFQName()` | Get fully qualified name |
| `self.getOperationReference()` | Resolve operation |

## Java Implementation Example

```java
@ValidationContext(ESM.Widget.class)
public class WidgetValidations {

    @Constraint(name = "WidgetNameIsUniqueInContainer",
                message = "Widget name not unique: {0}")
    public boolean widgetNameIsUniqueInContainer(Widget self, ValidationContext ctx) {
        Container root = self.getRoot();
        return EsmUtils.getAllWidgetsOfContainer(root).stream()
            .filter(w -> w != self)
            .noneMatch(w -> w.getName().equals(self.getName()));
    }
}

@ValidationContext(ESM.OperationForm.class)
public class OperationFormValidations {

    @Constraint(name = "ConfirmationConditionIsBooleanType",
                message = "Confirmation condition must be Boolean")
    @Satisfies("ConfirmationConditionIsSet")
    public boolean confirmationConditionIsBooleanType(OperationForm self) {
        return self.getConfirmationCondition().getDataType() instanceof BooleanType;
    }
}
```
