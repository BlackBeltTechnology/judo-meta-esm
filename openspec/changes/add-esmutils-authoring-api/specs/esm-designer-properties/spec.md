# Spec Delta

## MODIFIED Requirements

### Requirement: Candidate Selection Logic
Property dropdowns SHALL be populated by context-aware candidate methods. Each dropdown SHALL call the
runtime candidate API (`esm-api-field-candidates`) with at most a `->prepend(null)` for clearable fields.
Inline AQL candidate logic SHALL NOT be used.

#### Binding Candidates

| Dropdown | Method | Business Rule |
|----------|--------|---------------|
| Attribute Binding | `getAttributeBindingCandidates(self)` | Returns entity attributes compatible with the TO's mapping target |
| Relation Binding | `getRelationBindingCandidates(self)` | Returns entity relations compatible with the TO's mapping target |
| Duplicate check | `hasAttributeBinding()` / `hasRelationBinding()` / `hasOperationBinding()` | Prevents assigning the same binding twice |

#### Type Selection

| Dropdown | Method | Business Rule |
|----------|--------|---------------|
| Data Type | `getSortedPrimitives(self)` | All primitives, sorted alphabetically |
| Relation Target | `getTransferObjectTypesAndNamespaces(self)` | TOs + namespaces as tree |
| Entity Target | `getEntityTypesAndNamespaces(self)` | Entities + namespaces as tree |
| Access Target | `getAccesspointTransferObjectTypes(self)` | Only TOs available for access points |
| Supertypes | `getSuperTypeCandidates(self)` | Same layer, excluding self, descendants and cycles |
| Mapping / operation parameter / query / unit targets | `getCandidates(self, feature)` | Previously unconstrained pickers; rule documented per function |

#### Context-Dependent Members

| Dropdown | Method | Business Rule |
|----------|--------|---------------|
| DataField / DataColumn / DataFilter member | `getDataFeatureCandidates(self)` | Non-query attributes of the feature source not already placed, plus the current binding |
| ReferenceField / TabularReferenceField / RelationColumn member | `getRelationFeatureCandidates(self)` | Relations of the feature source not already placed, plus the current binding |
| OperationForm member | `getOperationCandidates(self)` | Operations valid for the form's context (container, action group, table, bulk, row) |
| HiddenBy / EnabledBy / RequiredBy | `getCandidates(self, 'hiddenBy' / 'enabledBy' / 'requiredBy')` | Boolean members of the root TO, plus the row TO where EVL accepts it |
| MinValueBy / MaxValueBy | typed `get*DataMembers(self)` | Same owner rule, typed by the widget's data type |
| Filter operations | `getFilterOperationCandidates(filter)` | Depends on the filter's data type |
| Enum-valued fields | `getEnumCandidates(self, attribute)` | Context subsets (memberType, operationType, relationKind) |

#### Menu Selection

| Dropdown | Method | Business Rule |
|----------|--------|---------------|
| Menu Item Group | `getSelectableMenuItemGroups(menuItem)` | Available menu groups for the actor |
| Menu Item Operation | `getSelectableMenuItemOperations(menuItemOp)` | Available operations for menu items |
| Menu Item Access | `getSelectableMenuItemOperationAccesses(menuItemOp)` | Available accesses for menu item operations |

#### Scenario: Dropdown delegates to the runtime API
- **WHEN** the properties view shows a dropdown for a field covered by the candidate API
- **THEN** its candidates SHALL equal `getCandidates(self, feature)`, plus a leading empty entry only when `isUnsettable` is true

#### Scenario: Row action hidden-by
- **WHEN** the hidden-by dropdown is opened on a row action of an embedded `TabularReferenceField`
- **THEN** it SHALL offer the boolean members of the root TO and of the relation target TO

## ADDED Requirements

### Requirement: Property edits delegate to the runtime setter
Property widgets whose edit applies follow-on changes (member type, cardinality, aggregation,
composition, data type, icon and colour pickers) SHALL perform the edit by calling the runtime setter
(`esm-api-field-editing`), instead of inline conditional set and unset operations.

#### Scenario: Cardinality select
- **WHEN** the user selects `0..*` on a transfer-object relation
- **THEN** the resulting model SHALL equal the result of `setValue(rel, "cardinality", "0..*")`

### Requirement: Property visibility and enablement delegate to field metadata
Properties-view `isEnabledExpression`s and visibility conditions for fields in scope SHALL call
`isFeatureEditable` / `isFeatureApplicable`.

#### Scenario: Inherited attribute read-only
- **WHEN** an inherited attribute is selected
- **THEN** its fields SHALL be disabled because `isFeatureEditable` returns false

