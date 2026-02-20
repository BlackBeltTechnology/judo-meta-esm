# JNG-6266: Aggregated Collections in Table

## Goal

**Ticket:** The grid column should support displaying aggregated collection elements

**Objective:** Enable table/grid columns to display aggregated collections as tag components, providing a richer visual representation of related data directly within table rows.

**User Value:** Users will be able to see related items (e.g., tags, categories, associated records) displayed inline within table columns, improving data visibility and reducing the need to navigate to detail views to see related information.

---

## Overview

This branch introduces support for displaying **relation features (aggregated collections)** in table columns. Previously, `DataColumn` could only display data attributes. Now it can also display relation references, enabling richer table presentations.

## Summary of Changes

| File | Description |
|------|-------------|
| `model/model/esm.ecore` | Added new attributes to `DataColumn` |
| `model/model/esm.genmodel` | Updated code generation model |
| `model/src/main/epsilon/validations/ui/dataColumn.evl` | Added validation rules |
| `designer/description/esm.odesign` | Added designer context menu action |
| `designer/src/main/java/.../Services.java` | Added helper method for designer |
| `model-test/.../EsmValidationUITest.java` | Added test coverage |

---

## Metamodel Changes (`esm.ecore`)

### DataColumn Class Modifications

**New attributes added:**

| Attribute | Type | Description |
|-----------|------|-------------|
| `relationFeature` | `RelationFeatureReference` | Reference to a relation (aggregated collection) to display in the column |
| `dataFeatureOfRelationFeature` | `DataFeatureReference` | The data attribute from the relation's target type to display as the column value |

**Existing attribute modified:**

| Attribute | Change |
|-----------|--------|
| `dataFeature` | Changed from **required** (`lowerBound="1"`) to **optional** (`lowerBound="0"`) |

### Rationale

A `DataColumn` can now represent either:
1. A direct data attribute (`dataFeature` is set), OR
2. A relation with a representation attribute (`relationFeature` + `dataFeatureOfRelationFeature` are set)

This is mutually exclusive - exactly one mode must be used.

---

## Validation Rules (`dataColumn.evl`)

### New Constraints

| Constraint | Description |
|------------|-------------|
| `RelationFeatureInTableIsValid` | Validates that `relationFeature` belongs to the table's root type (for `TransferObjectTable`) |
| `RelationFeatureInTableReferenceIsValid` | Validates that `relationFeature` belongs to a reference of the root type (for `TabularReferenceField`) |
| `DataColumnOnlyHasDataFeatureOrRelationFeature` | Ensures exactly one of `dataFeature` or `relationFeature` is provided |
| `DataFeatureOfRelationFeatureIsProvidedForRelationFeature` | When `relationFeature` is set, `dataFeatureOfRelationFeature` must also be set |
| `DataFeatureOfRelationFeatureIsValid` | Validates that `dataFeatureOfRelationFeature` belongs to the target type of `relationFeature` |

### Modified Constraints

The existing constraints were updated with guards to only apply when relevant:

- `DataFeatureInTableIsValid` - Now guarded with `self.dataFeature.isDefined() and not self.relationFeature.isDefined()`
- `DataFeatureInTableReferenceIsValid` - Same guard condition applied

---

## Designer Changes

### New Context Menu Action (`esm.odesign`)

Added menu item **"Relation from transfer object"** to `Tabular` elements.

**Behavior:**
- Shows a selection dialog with available relations from the transfer object
- Filters out relations already added as columns
- Creates a new `DataColumn` with the selected `relationFeature`

### Service Method (`Services.java`)

Added overloaded method:

```java
public static DataColumn addDataColumn(Tabular self, RelationFeatureReference relRef)
```

This method:
1. Creates a new `DataColumn`
2. Sets the `relationFeature` from the provided reference
3. Sets the default icon and label

---

## GenModel Changes (`esm.genmodel`)

### Updated `getName()` Operation

The `getName()` method now handles both attribute and relation columns:

```java
// Before
return this.getDataFeature() == null ? "" : (this.getDataFeature().getMember().getName());

// After
return this.getDataFeature() == null
    ? (this.getRelationFeature() == null ? "" : this.getRelationFeature().getMember().getName())
    : (this.getDataFeature().getMember().getName());
```

---

## Test Coverage (`EsmValidationUITest.java`)

Added comprehensive test scenarios covering:

- Valid relation column configurations
- Invalid relation references (wrong parent type)
- Missing `dataFeatureOfRelationFeature` when `relationFeature` is set
- Invalid `dataFeatureOfRelationFeature` (wrong target type)
- Both `dataFeature` and `relationFeature` set (mutual exclusivity violation)
- Validation in both `TransferObjectTable` and `TabularReferenceField` contexts

---

## Usage Examples

### Adding a Relation Column via Metamodel

```java
DataColumn col = newDataColumnBuilder()
    .withName("relColumn")
    .withRelationFeature(someRelation)          // The relation to display
    .withDataFeatureOfRelationFeature(attr)     // Attribute from relation's target
    .withLabel("Related Item")
    .build();
table.getColumns().add(col);
```

### Adding via Designer

1. Right-click on a `Tabular` element (table)
2. Select **"Relation from transfer object"**
3. Choose the desired relation(s) from the dialog
4. The column(s) will be created automatically

---

## Commit History

| Commit | Description |
|--------|-------------|
| `8aaf2f5f` | Add `relationFeature` to columns |
| `752e2bfd` | Fix `getName` of column and add guards to validations |
| `45bc67a3` | Add representation attribute of relation to column |
| `c5ae50d2` | Add and test validations |
| `75ac6d82` | Designer features of aggregated table (part I) |
