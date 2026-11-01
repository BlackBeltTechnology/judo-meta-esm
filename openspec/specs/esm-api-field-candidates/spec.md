# esm-api-field-candidates Specification

## Purpose
Answer "which values may this field take" for every ESM field and virtual field that the Designer offers a
picker for, from one runtime function that follows the Designer and EVL, for programmatic clients (the CLI).
The Designer itself does not call it.

## Requirements

### Requirement: Single candidate dispatcher
The runtime API SHALL provide `getCandidates(EObject self, EStructuralFeature feature)` returning
`Optional<List<?>>`. It SHALL return empty when the field is free-form (strings, numbers, expressions),
and otherwise exactly the values the Designer property widget offers for that field on that element.

#### Scenario: Constrained reference field
- **WHEN** `getCandidates` is called for `Component.hiddenBy` on a widget in a view
- **THEN** it SHALL return a present list equal to the boolean data members the Designer offers

#### Scenario: Free-form field
- **WHEN** `getCandidates` is called for `NamedElement.name` or `DataMember.getterExpression`
- **THEN** it SHALL return `Optional.empty()`

#### Scenario: Feature not owned by the element's class
- **WHEN** `getCandidates` is called with a feature not in `self.eClass().getEAllStructuralFeatures()`
- **THEN** it SHALL return `Optional.empty()` and SHALL NOT throw

### Requirement: Virtual field candidates
The runtime API SHALL expose Designer virtual fields (cardinality, aggregation, composition,
featuresAsOptional) as named virtual features and SHALL answer `getCandidates(self, virtualFeatureName)`
for them with the same values the Designer offers.

#### Scenario: Transfer-object relation cardinality
- **WHEN** candidates for virtual feature `cardinality` are requested on a transfer-object relation
- **THEN** the result SHALL be `0..1`, `1..1`, `0..*` in that order

#### Scenario: Virtual features listed per class
- **WHEN** `getVirtualFeatures(EClass)` is called for `OneWayRelationMember`
- **THEN** it SHALL include `cardinality` and `composition`

### Requirement: Candidate list invariants
Every candidate list SHALL contain no null entries and no duplicates. It SHALL contain only values
assignable to the field's type, or values convertible by `getFeatureValue`. Its order SHALL be
deterministic for a given model (declaration/containment order unless a sort is specified).

#### Scenario: No null entry for clearable field
- **WHEN** candidates for `Component.hiddenBy` are requested
- **THEN** the list SHALL NOT contain null, and clearability SHALL be reported only by `isUnsettable`

#### Scenario: Stable order
- **WHEN** `getCandidates` is called twice on the same unchanged model
- **THEN** both calls SHALL return equal lists in the same order

### Requirement: Candidate functions are total and read-only
Candidate functions SHALL never modify the model and SHALL never throw on incomplete elements: unset
bindings, a missing container, or a detached element. When no answer is possible they SHALL return
an empty list (per-field functions) or an empty `Optional` (dispatcher).

#### Scenario: Unbound DataField
- **WHEN** `getCandidates(field, "hiddenBy")` is called on a `DataField` whose `dataFeature` is unset
- **THEN** it SHALL return the owner TO's boolean members without throwing

#### Scenario: Model unchanged
- **WHEN** every candidate function is called on every element of the northwind model
- **THEN** the serialised model SHALL be byte-identical before and after

### Requirement: Conditional members include the row transfer object
For `hiddenBy` and `enabledBy` on the operation form of a row operation, the candidates SHALL include
matching members of the row TO in addition to the root TO's members, within what EVL accepts:
`HiddenByIsValid`/`EnabledByIsValid` accept any member for forms of `TabularReferenceField` operations,
and root-TO members otherwise. `requiredBy` and `confirmationCondition` SHALL offer root-TO members only.
The existing `EsmUtils` functions and EVL rules SHALL NOT be modified.

#### Scenario: Row action on an embedded table with a different row TO (0017)
- **WHEN** an `OperationForm` is a row action of a `TabularReferenceField` whose relation target TO differs from the view root TO
- **THEN** `getCandidates(form, "hiddenBy")` SHALL include the boolean members of both the root TO and the relation target TO

#### Scenario: Row action on a table page
- **WHEN** an `OperationForm` is a row action of a `TransferObjectTable` page
- **THEN** `getCandidates(form, "hiddenBy")` SHALL return the boolean members of the page TO without duplicates

#### Scenario: Embedded table without relation
- **WHEN** the `TabularReferenceField` of a row action has no `relationFeature`
- **THEN** `getCandidates(form, "hiddenBy")` SHALL return the root TO's boolean members and SHALL NOT throw

#### Scenario: Confirmation condition of an embedded-table row action
- **WHEN** candidates for `confirmationCondition` are requested on a row action of a `TabularReferenceField` whose row TO differs from the root TO
- **THEN** no row-TO member SHALL be offered, because EVL `ConfirmationConditionIsValid` accepts root-type attributes only

### Requirement: Typed conditional member selection
For `minValueBy`/`maxValueBy` the dispatcher SHALL select numeric, date, timestamp or time members
according to the data type of the widget's bound feature, and SHALL return an empty list when the
widget is unbound.

#### Scenario: Date field
- **WHEN** candidates for `minValueBy` are requested on a `DataField` bound to a date attribute
- **THEN** only date-typed members SHALL be returned, excluding the field's own member

### Requirement: Operation candidates for operation forms
`getOperationCandidates(OperationForm)` SHALL return the operations valid for the form's context
(page container, ActionGroup, table action, bulk action, row action). It SHALL exclude operations
already placed in the same context, except the form's own current operation.

#### Scenario: Table action
- **WHEN** the form is a non-bulk table action of a `TransferObjectTable`
- **THEN** only STATIC operations of the owner TO SHALL be returned

#### Scenario: Bulk action
- **WHEN** the form is a bulk action
- **THEN** only INSTANCE or MAPPED operations of the columns owner without input and output SHALL be returned

#### Scenario: Row action
- **WHEN** the form is a row action
- **THEN** only INSTANCE or MAPPED operations of the columns owner SHALL be returned

#### Scenario: Value for the String feature
- **WHEN** a client calls `getFeatureValue(form, OPERATION_FORM__OPERATION, candidate)` for a returned operation
- **THEN** it SHALL return the operation's simple name that the model stores in `OperationForm.operation`

### Requirement: Binding candidates for feature-bound widgets
`getDataFeatureCandidates` (DataField, DataColumn, DataFilter) and `getRelationFeatureCandidates`
(ReferenceField, TabularReferenceField, RelationColumn) SHALL return the feature-source TO's
non-query members of the right kind not already placed in the same container. The widget's current
binding SHALL be included. They serve re-binding only.

#### Scenario: Re-binding a column
- **WHEN** candidates for `DataColumn.dataFeature` are requested on an existing bound column
- **THEN** the result SHALL contain the column's current member and the unused non-query attributes of the columns owner

#### Scenario: Relation column restrictions
- **WHEN** candidates for `RelationColumn.relationFeature` are requested
- **THEN** only one-way composition or aggregation relations with upper bound other than 1 SHALL be returned

### Requirement: Structural reference candidates
The runtime API SHALL provide candidates for `Class.superTypes` (excluding self, descendants and
cycle-creating types), `TransferObjectType.mapping`, operation input/output/fault targets,
`ActorType.principal`, `Access.target`, relation targets, query input/target, `MeasuredType.storeUnit`
and `MeasureDefinitionTerm.unit`.

#### Scenario: Supertype cycle excluded
- **WHEN** entity B extends A and supertype candidates are requested for A
- **THEN** B and A SHALL NOT be in the result

#### Scenario: Previously unconstrained picker documented
- **WHEN** candidates are requested for a field whose Designer widget had no candidate rule
- **THEN** every returned value SHALL satisfy the field's EVL constraints and the function's javadoc SHALL state the rule

### Requirement: Enum and boolean candidates
`getEnumCandidates(self, attribute)` SHALL return the literals the Designer offers in that context,
as enum instances, and boolean fields SHALL return `TRUE, FALSE`. Context subsets SHALL apply:
memberType per layer and mapping, operationType by mapping and `model.advanced`, relationKind by layer.

#### Scenario: Abstract operations only in advanced mode
- **WHEN** operationType candidates are requested in a model with `advanced = false`
- **THEN** `ABSTRACT` SHALL NOT be in the result

#### Scenario: Unmapped transfer-object attribute
- **WHEN** memberType candidates are requested on an attribute of an unmapped TO
- **THEN** the result SHALL be `DERIVED, TRANSIENT`

### Requirement: Existing candidate functions reachable through the dispatcher
Binding, mappable-feature, primitive, menu, filter-operation, representation-type, condition-attribute,
static-create-access, action-container and namespace-location candidates SHALL be reachable through
`getCandidates` using the existing EsmUtils functions.

#### Scenario: Attribute binding
- **WHEN** `getCandidates` is called for `DataMember.binding` on a mapped TO attribute
- **THEN** it SHALL equal `getAttributeBindingCandidates(self)`

### Requirement: Candidate labels
`getCandidateLabel(self, feature, candidate)` SHALL return the text the Designer displays for a
candidate. Within one candidate list the labels SHALL be unique, using the FQName where simple names
collide. `findCandidateByLabel` SHALL invert it.

#### Scenario: Colliding names
- **WHEN** two candidate transfer objects named `Order` live in different packages
- **THEN** their labels SHALL differ and `findCandidateByLabel` SHALL return the matching object for each

### Requirement: Coverage of Designer pickers
Every properties-view select, radio, reference and list widget in `esm.odesign` SHALL map to a
feature or virtual feature answered by `getCandidates`, except widgets on an explicit, documented
exclusion list. The check reads `esm.odesign` only; the Designer is not changed.

#### Scenario: Coverage test
- **WHEN** the coverage test parses `esm.odesign`
- **THEN** it SHALL fail for any picker widget that has no dispatcher mapping and is not on the documented list

### Requirement: Annotation candidates are labelled by name
`getCandidateLabel` / `getCandidateLabels` SHALL label an `Annotation` candidate by its name, as the Designer's
annotation selector displays it, and `findCandidateByLabel` SHALL resolve that name back to the annotation.

#### Scenario: Applied annotations of a transfer object
- **WHEN** the labels of `appliedAnnotations` are requested on a transfer object and the model has an annotation named `dashboard`
- **THEN** the labels SHALL contain `dashboard` and no object-identity text, and `findCandidateByLabel(to, "appliedAnnotations", "dashboard")` SHALL return that annotation
