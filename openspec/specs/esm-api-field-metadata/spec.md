# esm-api-field-metadata Specification

## Purpose
Describe ESM fields for authoring clients: whether a field is shown, editable, clearable or required,
whether names are derived, and which fields are connectors. The answers come from the same rules the
Designer property view uses.

## Requirements

### Requirement: Field applicability
`isFeatureApplicable(self, feature)` SHALL return whether the Designer shows the field for the element
in its current state. It SHALL accept structural and virtual features.

#### Scenario: Getter expression only for derived members
- **WHEN** `isFeatureApplicable(attr, "getterExpression")` is called on a stored attribute
- **THEN** it SHALL return false, and true after memberType is set to `DERIVED`

#### Scenario: Binding only for mapped transfer-object operations
- **WHEN** a transfer-object operation is not `MAPPED`
- **THEN** `isFeatureApplicable(op, "binding")` SHALL return false

### Requirement: Field editability
`isFeatureEditable(self, feature)` SHALL return whether the Designer enables the field. Inherited
members SHALL be read-only. Fields that depend on another value SHALL follow it, for example
`confirmationMessage` only when `confirmationType` is not `NONE`.

#### Scenario: Conditional fields inside a table operation
- **WHEN** a widget is placed inside a `TableOperation`
- **THEN** `isFeatureEditable` SHALL return false for `requiredBy`, `minValueBy` and `maxValueBy`

#### Scenario: Selection-dependent conditions
- **WHEN** a Designer enablement depends on the Sirius selection rather than the element (Column/Filter label, name and icon)
- **THEN** it SHALL NOT be part of the API rules

#### Scenario: Inherited attribute
- **WHEN** `isFeatureEditable` is called for any field on an inherited attribute reference
- **THEN** it SHALL return false

#### Scenario: Operation body with custom implementation
- **WHEN** an operation has `customImplementation = true`
- **THEN** `isFeatureEditable(op, "body")` SHALL return false

#### Scenario: Confirmation message
- **WHEN** `confirmationType` is `NONE`
- **THEN** `isFeatureEditable(form, "confirmationMessage")` SHALL return false

### Requirement: Applicability condition as data
`getApplicabilityCondition(EClass, feature)` SHALL return a human-readable condition string, for example
`memberType=DERIVED`, or empty when the field is always applicable. It SHALL derive from the same
rule definition as `isFeatureApplicable`.

#### Scenario: Condition text
- **WHEN** `getApplicabilityCondition(DataMember, "getterExpression")` is called
- **THEN** it SHALL return a condition naming `memberType` and `DERIVED`

### Requirement: Clearability
`isUnsettable(self, feature)` SHALL return true exactly for the fields where the Designer offers an
empty choice (the cases that prepend null in the Designer).

#### Scenario: Hidden-by is clearable
- **WHEN** `isUnsettable(widget, "hiddenBy")` is called
- **THEN** it SHALL return true

#### Scenario: Data feature is not clearable
- **WHEN** `isUnsettable(dataField, "dataFeature")` is called
- **THEN** it SHALL return false

### Requirement: Derived names
`hasDerivedName(EClass)` SHALL return true for widget types whose name is computed from the bound
feature (DataField, ReferenceField, TabularReferenceField, OperationForm, DataColumn, DataFilter,
RelationColumn). `isNameFallback(EClass)` SHALL report whether a manually set name is kept as fallback.

#### Scenario: Data field name
- **WHEN** `hasDerivedName(DataField)` is called
- **THEN** it SHALL return true

### Requirement: Connector features
`getConnectorFeatures(EClass)` SHALL list the fields that are set from one side and create helper
objects (mapping, superTypes, principal, input, output, faults, relation target), each with its target
type and the wiring function used.

#### Scenario: Transfer object mapping
- **WHEN** `getConnectorFeatures(TransferObjectType)` is called
- **THEN** the result SHALL contain `mapping` with target type `EntityType`

### Requirement: Missing required features
`getMissingRequiredFeatures(self)` SHALL list required features that are still unset. It SHALL ignore
derived names and features that the runtime API fills in itself.

#### Scenario: Fresh attribute
- **WHEN** an attribute is created through the runtime API
- **THEN** `getMissingRequiredFeatures` SHALL be empty

#### Scenario: Unmapped TO operation input
- **WHEN** an operation input parameter has no target
- **THEN** `target` SHALL be listed

### Requirement: Getter-computed fields are not editable
`isFeatureEditable` SHALL return false for `name` on `DataColumn`, `DataFilter` and `RelationColumn`, and for
`memberType` on `TwoWayRelationMember`: their getters compute the value, so a write has no visible effect, and the
Designer offers no widget for them. `setValue` SHALL reject them without changing the model.

#### Scenario: Column name
- **WHEN** `setValue(dataColumn, "name", "renamed")` is called
- **THEN** it SHALL be rejected and the model SHALL be unchanged

### Requirement: Containment lists are not missing required features
`getMissingRequiredFeatures` SHALL NOT list many-valued containment references (for example enumeration members),
because they are filled by creating children, not by setting a field.

#### Scenario: Fresh enumeration
- **WHEN** an enumeration type is created with `createEnumerationType`
- **THEN** `getMissingRequiredFeatures` SHALL be empty
