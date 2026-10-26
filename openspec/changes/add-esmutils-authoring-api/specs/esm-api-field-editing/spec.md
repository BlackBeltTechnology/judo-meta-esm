# Spec Delta

## Purpose

Set, add and remove ESM field values with exactly the follow-on changes the Designer applies, so models
edited programmatically are equal to models edited in the Designer property view.

## ADDED Requirements

### Requirement: Single value setter
The runtime API SHALL provide `setValue(EObject self, String feature, Object value)` for structural
and virtual features. It SHALL validate the value against the field's candidates when the field has
candidates, set it, apply the Designer follow-on changes for that field, and return a result that
lists every element and feature it changed.

#### Scenario: Plain field
- **WHEN** `setValue(group, "label", "Customer")` is called
- **THEN** `label` SHALL be `Customer` and the result SHALL list only that change

#### Scenario: Rejected value
- **WHEN** `setValue` is called with a value not in the field's candidates
- **THEN** the model SHALL be unchanged and the result SHALL report the rejection with the allowed labels

#### Scenario: Read-only field
- **WHEN** `setValue` is called for a field where `isFeatureEditable` is false
- **THEN** the model SHALL be unchanged and the result SHALL report the field as not editable

### Requirement: Member type follow-on changes
Setting `memberType` SHALL apply the Designer's follow-on changes: attributes get `required := false`.
One-way relations get `reverseCascadeDelete := false`, `relationKind := ASSOCIATION`, `lower := 0`.
Transfer-object relations get `relationKind := AGGREGATION`, `lower := 0`.

#### Scenario: Attribute becomes derived
- **WHEN** `setValue(attr, "memberType", DERIVED)` is called on a required stored entity attribute
- **THEN** `memberType` SHALL be `DERIVED` and `required` SHALL be false

### Requirement: Cardinality virtual feature
Setting virtual feature `cardinality` SHALL set `lower`/`upper` (`0..1` = 0/1, `1..1` = 1/1,
`0..*` = 0/-1). On transfer-object relations `0..*` SHALL also set `relationKind := AGGREGATION`.
On one-way entity relations every change SHALL set `reverseCascadeDelete := false`.

#### Scenario: Transfer-object relation to many
- **WHEN** `setValue(rel, "cardinality", "0..*")` is called on a TO relation
- **THEN** lower SHALL be 0, upper SHALL be -1 and relationKind SHALL be `AGGREGATION`

### Requirement: Aggregation and composition virtual features
Setting `aggregation` SHALL set `relationKind` to `AGGREGATION` (true) or `ASSOCIATION` (false).
Setting `composition` to true SHALL set `relationKind := COMPOSITION` and
`memberType := STORED`; false SHALL set `relationKind := ASSOCIATION`. Both SHALL set
`reverseCascadeDelete := false`.

#### Scenario: Make composition
- **WHEN** `setValue(rel, "composition", true)` is called on a derived one-way relation
- **THEN** relationKind SHALL be `COMPOSITION` and memberType SHALL be `STORED`

### Requirement: Data type change clears binding
Setting `dataType` on a transfer-object attribute SHALL clear its `binding`.

#### Scenario: Retype mapped attribute
- **WHEN** `setValue(toAttr, "dataType", otherPrimitive)` is called on a bound TO attribute
- **THEN** `binding` SHALL be null

### Requirement: Normalised string fields
Setting `iconName`, `applicationIcon` or any actor theme colour to null SHALL store the empty string,
as the Designer's update functions do.

#### Scenario: Clear icon
- **WHEN** `setValue(widget, "iconName", null)` is called
- **THEN** `iconName` SHALL be `""`

### Requirement: Operation form value conversion
`setValue` on `OperationForm.operation` SHALL accept either an `Operation` candidate or its stored
string name. It SHALL also keep the enclosing `TableOperation.operation` reference consistent.

#### Scenario: Re-target row action
- **WHEN** `setValue(form, "operation", op)` is called on a row-action form
- **THEN** `form.operation` SHALL equal `op`'s name and the enclosing `TableOperation.operation` SHALL be `op`

### Requirement: Many-valued field editing
The runtime API SHALL provide `addValue` and `removeValue` for many-valued fields edited by Designer
list dialogs (superTypes, faults, claims, mimeTypes, appliedAnnotations, additionalMaskFeatures).
They SHALL delegate to the existing wiring functions where those exist.

#### Scenario: Add supertype
- **WHEN** `addValue(entity, "superTypes", base)` is called
- **THEN** the result SHALL equal calling `addSuperType(entity, base)`

#### Scenario: Add a duplicate
- **WHEN** `addValue` is called with a value already present
- **THEN** the model SHALL be unchanged and the result SHALL report no change

### Requirement: Designer uses the setter
Designer property widgets whose edit operation does more than assign `newValue` SHALL call the
runtime setter, instead of inline conditional set and unset operations.

#### Scenario: Designer and API agree
- **WHEN** the same field change is applied once through the Designer edit operation and once through `setValue`
- **THEN** the two resulting models SHALL be equal under EMF Compare
