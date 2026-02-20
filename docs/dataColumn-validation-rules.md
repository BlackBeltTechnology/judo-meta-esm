# DataColumn Validation Rules

This document describes the validation rules for `DataColumn` elements in the ESM metamodel.

## Overview

A `DataColumn` can display either:
1. A **data attribute** (`dataFeature`) - displays a simple attribute value
2. A **relation feature** (`relationFeature`) - displays aggregated collection elements as tags

These are mutually exclusive - exactly one must be set.

---

## Validation Rules

### 1. DataFeatureInTableIsValid

| Property | Value |
|----------|-------|
| Type | constraint |
| Applies when | DataColumn is inside a `TransferObjectTable` AND `dataFeature` is set |

**Purpose:** Validates that the `dataFeature` attribute belongs to the TransferObjectType that owns the table.

**Hierarchy:**
```
TransferObjectType          ← must contain the dataFeature
    └── TransferObjectTable
            └── DataColumn  ← self
```

---

### 2. DataFeatureInTableReferenceIsValid

| Property | Value |
|----------|-------|
| Type | constraint |
| Applies when | DataColumn is inside a `TabularReferenceField` AND `dataFeature` is set |

**Purpose:** Validates that the `dataFeature` attribute belongs to one of the relation targets of the root TransferObjectType.

**Hierarchy:**
```
TransferObjectType              ← relations' targets must contain the dataFeature
    └── TransferObjectView/Form
            └── Group (nested)
                    └── TabularReferenceField
                            └── DataColumn  ← self
```

---

### 3. RelationFeatureInTableIsValid

| Property | Value |
|----------|-------|
| Type | constraint |
| Applies when | DataColumn is inside a `TransferObjectTable` AND `relationFeature` is set |

**Purpose:** Validates that the `relationFeature` belongs to the TransferObjectType that owns the table.

**Hierarchy:**
```
TransferObjectType          ← must contain the relationFeature
    └── TransferObjectTable
            └── DataColumn  ← self
```

---

### 4. RelationFeatureInTableReferenceIsValid

| Property | Value |
|----------|-------|
| Type | constraint |
| Applies when | DataColumn is inside a `TabularReferenceField` AND `relationFeature` is set |

**Purpose:** Validates that the `relationFeature` belongs to one of the relation targets of the root TransferObjectType.

**Hierarchy:**
```
TransferObjectType              ← relations' targets must contain the relationFeature
    └── TransferObjectView/Form
            └── Group (nested)
                    └── TabularReferenceField
                            └── DataColumn  ← self
```

---

### 5. RelationFeatureIsCollection

| Property | Value |
|----------|-------|
| Type | constraint |
| Applies when | `relationFeature` is set |

**Purpose:** Validates that the `relationFeature` is a collection (multi-valued relation).

**Rationale:** The feature displays aggregated collection elements as tag components. A single-valued relation (`upper = 1`) would display only one item, not a collection of tags. The relation must have `upper > 1` or `upper = -1` (unlimited).

**Implementation:**
```evl
constraint RelationFeatureIsCollection {
    guard: self.relationFeature.isDefined()
    check: self.relationFeature.getMember().upper <> 1
    message: "Relation: " + self.relationFeature.getMember().name + " must be a collection (upper > 1) to display as tags in column " + self.getFQName()
}
```

---

### 6. RelationFeatureIsAggregated

| Property | Value |
|----------|-------|
| Type | constraint |
| Applies when | `relationFeature` is set |

**Purpose:** Validates that the `relationFeature` is a one-way aggregated or composition relation.

**Rationale:** Two-way relations cannot be aggregation or composition (only associations are allowed for two-way relations at the entity level). Therefore, only `OneWayRelationMember` with `AGGREGATION` or `COMPOSITION` kind is valid.

**Implementation:**
```evl
constraint RelationFeatureIsAggregated {
    guard: self.relationFeature.isDefined()
    check: self.relationFeature.getMember().isKindOf(ESM!OneWayRelationMember) and
           (self.relationFeature.getMember().isComposition() or
            self.relationFeature.getMember().relationKind = ESM!RelationKind#AGGREGATION)
    message: "Relation: " + self.relationFeature.getMember().name + " must be an aggregated or composition relation in column " + self.getFQName()
}
```

---

### 7. DataColumnOnlyHasDataFeatureOrRelationFeature

| Property | Value |
|----------|-------|
| Type | constraint |
| Applies when | Always |

**Purpose:** Ensures mutual exclusivity - exactly one of `dataFeature` or `relationFeature` must be set.

**Valid states:**
- `dataFeature` is set, `relationFeature` is NOT set
- `relationFeature` is set, `dataFeature` is NOT set

**Invalid states:**
- Both are set
- Neither is set

---

### 8. DataFeatureOfRelationFeatureIsProvidedForRelationFeature

| Property | Value |
|----------|-------|
| Type | constraint |
| Applies when | `relationFeature` is set |

**Purpose:** When using relation mode, requires `dataFeatureOfRelationFeature` to be set. This attribute specifies which data attribute from the relation's target type should be displayed as the tag label.

---

### 9. DataFeatureOfRelationFeatureIsValid

| Property | Value |
|----------|-------|
| Type | constraint |
| Applies when | `relationFeature` AND `dataFeatureOfRelationFeature` are both set |

**Purpose:** Validates that `dataFeatureOfRelationFeature` belongs to the target type of the `relationFeature`.

**Example:**
```
If relationFeature points to: Order → OrderItems (target: OrderItem)
Then dataFeatureOfRelationFeature must be an attribute of OrderItem (e.g., OrderItem.name)
```

**Implementation note:** Uses `.getMember()` to extract the actual member from references for proper type comparison:
```evl
constraint DataFeatureOfRelationFeatureIsValid {
    guard: self.relationFeature.isDefined() and self.dataFeatureOfRelationFeature.isDefined()
    check: esmUtils.getAllDataMembers(self.relationFeature.getMember().target).includes(self.dataFeatureOfRelationFeature.getMember())
    message: "'dataFeatureOfRelationFeature': " + self.dataFeatureOfRelationFeature.getMember().getFQName() + " must belong to the type of the target of the 'relationFeature' " + self.relationFeature.getMember().target.getFQName()
}
```

---

### 10. DataFeatureOfRelationFeatureNotSetForDataFeature

| Property | Value |
|----------|-------|
| Type | constraint |
| Applies when | `dataFeature` is set |

**Purpose:** Ensures `dataFeatureOfRelationFeature` is NOT set when using `dataFeature` mode.

**Rationale:** If someone sets `dataFeature` but also accidentally sets `dataFeatureOfRelationFeature`, it could cause confusion. This enforces clean data.

---

### 11. DataColumnHasLabel

| Property | Value |
|----------|-------|
| Type | critique (warning, non-blocking) |
| Applies when | Always |

**Purpose:** Warns if the column doesn't have a label defined. This is a best practice recommendation, not a hard requirement.

---

## Decision Flowchart

```
DataColumn
│
├─── Is dataFeature set?
│    ├── YES ─┬── In TransferObjectTable? ──→ DataFeatureInTableIsValid
│    │        └── In TabularReferenceField? ──→ DataFeatureInTableReferenceIsValid
│    └── NO
│
├─── Is relationFeature set?
│    ├── YES ─┬── In TransferObjectTable? ──→ RelationFeatureInTableIsValid
│    │        ├── In TabularReferenceField? ──→ RelationFeatureInTableReferenceIsValid
│    │        ├── Is collection? ──→ RelationFeatureIsCollection
│    │        ├── Is aggregated/composition? ──→ RelationFeatureIsAggregated
│    │        ├── dataFeatureOfRelationFeature set? ──→ DataFeatureOfRelationFeatureIsProvidedForRelationFeature
│    │        └── dataFeatureOfRelationFeature valid? ──→ DataFeatureOfRelationFeatureIsValid
│    └── NO
│
├─── Exactly one of dataFeature/relationFeature? ──→ DataColumnOnlyHasDataFeatureOrRelationFeature
│
├─── dataFeature set but dataFeatureOfRelationFeature also set? ──→ DataFeatureOfRelationFeatureNotSetForDataFeature
│
└─── Has label? ──→ DataColumnHasLabel (warning only)
```

---

## Error Messages

| Rule | Error Message Pattern |
|------|----------------------|
| DataFeatureInTableIsValid | "Attribute: {name} of data column {fqn} must belong to the root type: {typeName}" |
| DataFeatureInTableReferenceIsValid | "Attribute: {name} of data column {fqn} must belong to a reference of the root type: {typeName}" |
| RelationFeatureInTableIsValid | "Reference: {name} of data column {fqn} must belong to the root type: {typeName}" |
| RelationFeatureInTableReferenceIsValid | "Reference: {name} of data column {fqn} must belong to a reference of the root type: {typeName}" |
| RelationFeatureIsCollection | "Relation: {name} must be a collection (upper > 1) to display as tags in column {fqn}" |
| RelationFeatureIsAggregated | "Relation: {name} must be an aggregated or composition relation in column {fqn}" |
| DataColumnOnlyHasDataFeatureOrRelationFeature | "Exactly one of 'dataFeature' or 'relationFeature' must be provided for column {fqn}" |
| DataFeatureOfRelationFeatureIsProvidedForRelationFeature | "'dataFeatureOfRelationFeature' is required when relationFeature is set for column {fqn}" |
| DataFeatureOfRelationFeatureIsValid | "'dataFeatureOfRelationFeature': {fqn} must belong to the type of the target of the 'relationFeature' {targetFqn}" |
| DataFeatureOfRelationFeatureNotSetForDataFeature | "'dataFeatureOfRelationFeature' should not be set when 'dataFeature' is used for column {fqn}" |
| DataColumnHasLabel | "Data column should have a label defined ({fqn})" |

---

## Tests

Test file: `model-test/src/test/java/hu/blackbelt/judo/meta/esm/EsmValidationUITest.java`

### testForms()

Tests the following DataColumn validation rules:

| Rule | Expected Error |
|------|----------------|
| DataFeatureInTableIsValid | `Attribute: attribute3 of data column M::entityType::table::attribute3 must belong to the root type: entityType` |
| DataFeatureInTableReferenceIsValid | `Attribute: attribute0 of data column M::other::viewOfOther::refField_3::attribute0 must belong to a reference of the root type: other` |
| RelationFeatureInTableIsValid | `Reference: relation3 of data column M::entityType::table::relation3 must belong to the root type: entityType` |
| RelationFeatureInTableReferenceIsValid | `Reference: relation0 of data column M::other::viewOfOther::refField_3::relation0 must belong to a reference of the root type: other` |
| DataColumnOnlyHasDataFeatureOrRelationFeature | `Exactly one of 'dataFeature' or 'relationFeature' must be provided for column M::entityType::table::attribute2` |
| DataFeatureOfRelationFeatureIsProvidedForRelationFeature | `'dataFeatureOfRelationFeature' is required when relationFeature is set for column M::entityType::table::relation1` |
| DataFeatureOfRelationFeatureIsValid | `'dataFeatureOfRelationFeature': M::other.attribute0 must belong to the type of the target of the 'relationFeature' M::parent` |
| DataFeatureOfRelationFeatureIsValid | `'dataFeatureOfRelationFeature': M::entityType.attribute2 must belong to the type of the target of the 'relationFeature' M::other` |

### testDataColumnRelationFeatureValidations()

Tests the following DataColumn validation rules:

| Rule | Expected Error/Warning |
|------|------------------------|
| RelationFeatureIsCollection | `Relation: singleValued must be a collection (upper > 1) to display as tags in column M::entity::table::singleValued` |
| RelationFeatureIsAggregated | `Relation: association must be an aggregated or composition relation in column M::entity::table::association` |
| DataFeatureOfRelationFeatureNotSetForDataFeature | `'dataFeatureOfRelationFeature' should not be set when 'dataFeature' is used for column M::entity::table::entityAttr` |
| DataColumnHasLabel | `Data column should have a label defined (M::entity::table::entityAttr2)` (warning)
