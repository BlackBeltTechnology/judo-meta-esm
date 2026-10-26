# Spec Delta

## Purpose

Set, add and remove ESM field values with exactly the follow-on changes the Designer applies, so models
edited programmatically are equal to models edited in the Designer property view.

## ADDED Requirements

### Requirement: Single value setter
The runtime API SHALL provide `setValue(EObject self, String feature, Object value)` for structural
and virtual features. It SHALL reject fields that are not applicable or not editable (naming the
applicability condition), validate the value against the field's candidates when the field has
candidates, set it, route connector fields through their wiring functions, apply the Designer follow-on changes for that field, and return a result that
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
Setting `memberType` SHALL apply the Designer's follow-on changes: an attribute set to `DERIVED` gets
`required := false`. An entity relation set to `DERIVED` gets `reverseCascadeDelete := false`,
`relationKind := ASSOCIATION`, `lower := 0`. A transfer-object relation set to `TRANSIENT` gets
`relationKind := AGGREGATION`; set to `DERIVED` it gets `lower := 0`.

#### Scenario: Attribute becomes derived
- **WHEN** `setValue(attr, "memberType", DERIVED)` is called on a required stored entity attribute
- **THEN** `memberType` SHALL be `DERIVED` and `required` SHALL be false

### Requirement: Cardinality virtual feature
Setting virtual feature `cardinality` SHALL set `lower`/`upper` (`0..1` = 0/1, `1..1` = 1/1,
`0..*` = 0/-1). On transfer-object relations `0..*` SHALL also set `relationKind := AGGREGATION`.
On entity relations `0..*` SHALL also set `reverseCascadeDelete := false`.

#### Scenario: Transfer-object relation to many
- **WHEN** `setValue(rel, "cardinality", "0..*")` is called on a TO relation
- **THEN** lower SHALL be 0, upper SHALL be -1 and relationKind SHALL be `AGGREGATION`

### Requirement: Aggregation and composition virtual features
Setting `aggregation` (transfer-object relations of a mapped TO, not TRANSIENT) SHALL set `relationKind`
to `AGGREGATION` (true) or `ASSOCIATION` (false). Setting `composition` (STORED entity relations) to true
SHALL set `relationKind := COMPOSITION`, `memberType := STORED` and `reverseCascadeDelete := false`;
false SHALL set `relationKind := ASSOCIATION`.

#### Scenario: Make composition
- **WHEN** `setValue(rel, "composition", true)` is called on a stored association entity relation
- **THEN** relationKind SHALL be `COMPOSITION`, memberType SHALL be `STORED` and reverseCascadeDelete SHALL be false

#### Scenario: Composition on a derived relation
- **WHEN** `setValue(rel, "composition", true)` is called on a derived entity relation
- **THEN** the write SHALL be rejected as not editable, as the Designer disables the field

### Requirement: Data type change clears binding
Setting `dataType` on a transfer-object attribute SHALL clear its `binding`. On an entity attribute or a
query it SHALL run `purifyAttribute`, as the Designer does.

#### Scenario: Retype mapped attribute
- **WHEN** `setValue(toAttr, "dataType", otherPrimitive)` is called on a bound TO attribute
- **THEN** `binding` SHALL be null

### Requirement: Normalised string fields
Setting `iconName` or `applicationIcon` to null SHALL store the empty string, as the Designer's update
functions do. Theme colours are stored as given.

#### Scenario: Clear icon
- **WHEN** `setValue(widget, "iconName", null)` is called
- **THEN** `iconName` SHALL be `""`

### Requirement: Operation form value conversion
`setValue` on `OperationForm.operation` SHALL accept either an `Operation` candidate or its stored
string name and store the name. As in the Designer, the field applies to page and action-group forms
only; the operation of a table-operation form is fixed at creation.

#### Scenario: Re-target page form
- **WHEN** `setValue(form, "operation", op)` is called on an operation form placed in a view
- **THEN** `form.operation` SHALL equal `op`'s name

#### Scenario: Table action is not re-targeted
- **WHEN** `setValue(form, "operation", op)` is called on a row-action form
- **THEN** the write SHALL be rejected and the model SHALL be unchanged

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
