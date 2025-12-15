## ADDED Requirements

### Requirement: DataFeature Validation Rules

The system SHALL provide Java validation rules for `DataFeature` elements that match the EVL implementation in `dataFeature.evl`.

The following constraint SHALL be implemented:
- `InheritedNamesAndOwnAttributeNamesAreUnique` - Ensures data feature names do not clash with inherited content names

#### Scenario: Data feature name clashes with inherited attribute
- **WHEN** an entity type `Child` extends `Parent`
- **AND** `Parent` has a data member named `name`
- **AND** `Child` defines a data feature also named `name` (case-insensitive)
- **THEN** the constraint fails with message "Data feature: Child.name has the same name as inherited content(s)"

#### Scenario: Data feature name is unique
- **WHEN** an entity type `Child` extends `Parent`
- **AND** `Parent` has a data member named `parentField`
- **AND** `Child` defines a data feature named `childField`
- **THEN** the constraint passes

---

### Requirement: QueryFeature Validation Rules

The system SHALL provide Java validation rules for `QueryFeature` elements that match the EVL implementation in `queryFeature.evl`.

The following constraint SHALL be implemented:
- `QueryMustHaveInputParameter` - Ensures query features have an input parameter defined

#### Scenario: Query without input parameter
- **WHEN** a query feature has `isQuery = true`
- **AND** the query has no input parameter defined
- **THEN** the constraint fails with message "Query Container.queryName must have input parameter."

#### Scenario: Query with input parameter
- **WHEN** a query feature has `isQuery = true`
- **AND** the query has an input parameter defined
- **THEN** the constraint passes

---

### Requirement: StaticNavigation Validation Rules

The system SHALL provide Java validation rules for `StaticNavigation` elements that match the EVL implementation in `staticNavigation.evl`.

The following constraints SHALL be implemented:
- `StaticNavigationGetterCannotBeEmpty` - Ensures getter expression is not empty
- `StaticNavigationTargetIsMappedTransferObejctType` - Ensures target is a mapped transfer object type

#### Scenario: Static navigation with empty getter
- **WHEN** a static navigation has an empty or null getter expression
- **THEN** the constraint fails with message "Getter expression of static navigation: navName cannot be empty."

#### Scenario: Static navigation with valid getter
- **WHEN** a static navigation has a non-empty getter expression
- **THEN** the `StaticNavigationGetterCannotBeEmpty` constraint passes

#### Scenario: Static navigation target not mapped
- **WHEN** a static navigation targets a transfer object type
- **AND** the target transfer object type has no mapping defined
- **THEN** the constraint fails with message "Target of static navigation: navName must be mapped transfer object type."

#### Scenario: Static navigation target is mapped
- **WHEN** a static navigation targets a transfer object type
- **AND** the target transfer object type has a mapping to an entity type
- **THEN** the `StaticNavigationTargetIsMappedTransferObejctType` constraint passes

---

### Requirement: ReferenceTypedElement Validation Rules

The system SHALL provide Java validation rules for `ReferenceTypedElement` elements that match the EVL implementation in `referenceTypedElement.evl`.

The following critiques SHALL be implemented:
- `NoTransientRelationInCreatableAndUpdateableType` - Warns about transient relations in creatable/updateable types
- `NoTransientAttributeInCreatableAndUpdateableType` - Warns about transient attributes in creatable/updateable types

#### Scenario: Creatable type with transient relation
- **WHEN** a reference typed element allows create operations
- **AND** its target transfer object type contains a transient relation
- **THEN** the critique produces warning "No transient relation should be in creatable or updateable type: TargetType"

#### Scenario: Updateable type with transient attribute
- **WHEN** a reference typed element allows update operations
- **AND** its target transfer object type contains a transient attribute
- **THEN** the critique produces warning "No transient attribute should be in creatable or updateable type: TargetType"

#### Scenario: Creatable type without transient members
- **WHEN** a reference typed element allows create operations
- **AND** its target transfer object type has no transient relations or attributes
- **THEN** both critiques pass without warnings

#### Scenario: Non-creatable non-updateable type with transient members
- **WHEN** a reference typed element does not allow create or update operations
- **AND** its target has transient members
- **THEN** the guard prevents critique evaluation (critiques are skipped)
