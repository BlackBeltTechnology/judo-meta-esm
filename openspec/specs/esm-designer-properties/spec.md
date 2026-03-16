# esm-designer-properties Specification

## Purpose
Documents all property views defined in `esm.odesign` — the property panels that appear when elements are selected in the designer. Covers field enablement rules, inline validation, candidate selection logic, and conditional visibility. These encode business rules about when fields are editable and what values are valid.

## Architecture

```
esm.odesign Property Views
├── 9 ViewExtensionDescription blocks
├── 38 Categories (property pages)
├── ~323 Widgets total
│   ├── ~90 TextDescription
│   ├── ~85 RadioDescription
│   ├── ~65 SelectDescription
│   ├── ~25 CustomDescription (EEF widgets)
│   ├── ~20 LabelDescription
│   ├── ~15 ListDescription
│   ├── ~12 TextAreaDescription
│   ├── ~5  ExtReferenceDescription
│   ├── ~3  CheckboxDescription
│   └── ~3  ButtonDescription
└── ~130 isEnabledExpression rules
```

## Requirements

### Requirement: Structure Property Views

#### EntityType / TransferObjectType Attribute Properties
The attribute property view SHALL display fields whose editability depends on the attribute's MemberType and context.

| Field | isEnabledExpression | Business Rule |
|-------|-------------------|---------------|
| Data Type | `self.hasDataType()` | Only editable when a data type is assigned |
| Required | `not self.hasMemberType(DERIVED)` | DERIVED members cannot be marked required (they are computed) |
| Read-Only Expression | `self.getMember().memberType == MAPPED and self.getMember().isReadOnly()` | Only editable for MAPPED members that are read-only |
| Binding | `self.hasMemberType(MAPPED)` | Binding field only available for MAPPED members |
| Relation Target | `self.hasRelationTarget()` | Only editable when a target type is set |

#### Scenario: MemberType drives field availability
- **GIVEN** an attribute with MemberType = `STORED`
- **THEN** Required, Data Type fields SHALL be enabled
- **AND** Binding, Read-Only Expression fields SHALL be disabled

- **GIVEN** an attribute with MemberType = `DERIVED`
- **THEN** Required SHALL be disabled (derived values cannot be required)
- **AND** Binding SHALL be disabled

- **GIVEN** an attribute with MemberType = `MAPPED`
- **THEN** Binding field SHALL be enabled
- **AND** Read-Only Expression SHALL be enabled only if `isReadOnly()` is true

- **GIVEN** an attribute with MemberType = `TRANSIENT`
- **THEN** Binding SHALL be disabled
- **AND** CRUD flags are already cleared by the model change adapter

### Requirement: Relation Property Views

#### Relation Field Enablement

| Field | isEnabledExpression | Business Rule |
|-------|-------------------|---------------|
| MemberType-dependent fields | `self.isEnabled()` | Generic enablement check (delegates to EsmUtils) |
| Default value | `self.isEnabled() and self.getMember().memberType <> DERIVED` | No defaults for DERIVED relations |
| Binding | `self.isEnabled() and self.getMember().memberType == STORED` | Binding only for STORED relations |
| Eager | `self.isEnabled() and not self.getMember().isComposition() and self.getMember().upper == 1` | Eager loading only for non-composition single-valued |
| Range Expression | `self.isEnabled() and self.getMember().rangeType == DERIVED` | Only for DERIVED range type |
| Create Access | `self.isEnabled() and not self.getMember().target.isAbstract() and (not self.getMember().oclIsKindOf(OneWayRelationMember) or not self.getMember().oclAsType(OneWayRelationMember).isDerived())` | Cannot create instances of abstract types or derived relations |
| Reverse Add | Complex expression checking `isComposition()`, `isAssociation()`, `isAggregation()`, `STORED`/`MAPPED` + binding STORED | Only for non-composition association/aggregation with stored backing |

### Requirement: Operation Property Views

#### Operation Field Enablement

| Field | isEnabledExpression | Business Rule |
|-------|-------------------|---------------|
| Operation type fields | `self.isEnabled()` | Generic check |
| Custom implementation | `self.isEnabled() and not self.getMember().customImplementation` | Disabled when custom implementation is set |
| Static/Instance selection | `self.isOperationTypeStaticOrInstance()` | Only for STATIC or INSTANCE operations |
| Input parameters | `self.isEnabled() and self.getMember().input <> null` | Only when input is set |
| Input binding | `self.isEnabled() and self.getMember().input <> null and self.getMember().input.target.isMapped()` | Only when input target is mapped |
| Input range | `self.isEnabled() and self.getMember().input.rangeType == DERIVED` | Only for DERIVED input range |
| Output parameters | `self.isEnabled() and self.getMember().output <> null` | Only when output is set |
| Direct edit | `getDiagramElementName(...) <> 'InheritedOperation' and ... <> 'InheritedTransferOperation'` | Cannot edit inherited operations inline |

#### Parameter Validation

| Field | isEnabledExpression | Business Rule |
|-------|-------------------|---------------|
| Parameter fields | `self.oclAsType(Parameter).target <> null and self.oclAsType(Parameter).isUniqueName() and self.oclAsType(Parameter).name <> ''` | Parameter must have: non-null target, unique name, non-empty name |

### Requirement: Type System Property Views

#### Primitive Type Fields
Each primitive type has fields whose editability depends on the EStructuralFeature's `changeable` property:

| Field | isEnabledExpression | Applies To |
|-------|-------------------|------------|
| Precision | `self.eClass().getEStructuralFeature('precision').changeable` | NumericType |
| Scale | `self.eClass().getEStructuralFeature('scale').changeable` | NumericType |
| Max Length | `self.eClass().getEStructuralFeature('maxLength').changeable` | StringType |
| RegExp | `self.eClass().getEStructuralFeature('regExp').changeable` | StringType |
| XML Namespace | `self.eClass().getEStructuralFeature('xmlNamespace').changeable` | XMLType |
| XML Element | `self.eClass().getEStructuralFeature('xmlElement').changeable` | XMLType |
| Ordinal | `self.eClass().getEStructuralFeature('ordinal').changeable` | EnumerationMember |
| Max File Size | `self.eClass().getEStructuralFeature('maxFileSize').changeable` | BinaryType |

### Requirement: Measure Property Views

| Field | isEnabledExpression | Business Rule |
|-------|-------------------|---------------|
| Symbol | `self.eClass().getEStructuralFeature('symbol').changeable` | Changeable check |
| Rate Dividend/Divisor | `self.eClass().getEStructuralFeature('rateDividend').changeable` | Changeable check |
| Unit Type | `self.eClass().getEStructuralFeature('unitType').changeable` | Changeable check |
| Exponent | `self.eClass().getEStructuralFeature('exponent').changeable` | MeasureDefinitionTerm |

### Requirement: Actor/Access Property Views

#### ActorType Fields

| Field | isEnabledExpression | Business Rule |
|-------|-------------------|---------------|
| Principal | `self.principal == null or not self.principal.isMapped()` | Only set principal when none exists or current is unmapped |
| Realm fields | `not self.isEffectiveAnonymous()` | Realm settings hidden for anonymous actors |
| Claim attribute | `self.oclAsType(Claim).attribute <> null` | Only when claim has an attribute |
| Menu items | `not self.isEffectiveAnonymous()` | Anonymous actors have no menus |
| Theme colors (12 fields) | `self.kind == HUMAN` | All 12 theme color fields only for HUMAN actors |
| Abstract checkbox | `not self.isAbstract()` | Cannot uncheck abstract when already abstract (TODO: verify) |
| Identifier | `aql:false` | Always read-only |

#### Access Fields

| Field | isEnabledExpression | Business Rule |
|-------|-------------------|---------------|
| Access cardinality | `self.accessType == DERIVED` | Only for DERIVED access |
| Getter expression | `self.accessType == DERIVED` | Only for DERIVED access |
| Create allowed | `not self.target.isAbstract()` | Cannot create instances of abstract types |

### Requirement: UI Component Property Views

#### Widget Enablement Rules

| Field | isEnabledExpression | Business Rule |
|-------|-------------------|---------------|
| RequiredBy / Min-MaxValueBy | `self.isWidgetNotInTableOperation()` | Not available inside table operations |
| Confirmation message | `self.confirmationType <> NONE` | Only when confirmation is enabled |
| Mask (input field) | `not self.textMultiLine and self.textWidget == INPUT` | Only for single-line input widgets |
| Value label placement | `self.booleanWidget == CHECKBOX or self.booleanWidget == SWITCH` | Only for checkbox/switch boolean widgets |
| Performable action label | `self.isPerformable() and (not self.oclIsKindOf(ActionGroup) or not self.oclAsType(ActionGroup).isFloatingActionButton)` | Not for floating action buttons |

#### Tabular Component Fields

| Field | isEnabledExpression | Business Rule |
|-------|-------------------|---------------|
| Rows per page | `self.relationFeature.getMember().upper == -1` | Only for multi-valued (collection) relations |
| Inline editable | `self.relationFeature.getMember().upper == -1 and (AGGREGATION or COMPOSITION)` | Only for multi-valued owned relations |
| Sort by | `self.relationFeature.getMember().upper == -1` | Only for multi-valued relations |
| Embed detail (single-valued) | `self.relationFeature.getMember().upper == 1` | Only for single-valued relations |

#### Visual Element Fields

| Field | isEnabledExpression | Business Rule |
|-------|-------------------|---------------|
| Title attribute | `self.titleFrom == TitleFrom::ATTRIBUTE` | Only when title comes from an attribute |
| Dialog settings | `self.openInDialog == true` | Only when element opens in dialog mode |

#### Column / Filter Fields

| Field | isEnabledExpression | Business Rule |
|-------|-------------------|---------------|
| Column fields | `input.getOriginalSelection().eContainer().target <> null and input.getOriginalSelection().eContainer().target.isIdentical(self.eContainer())` | Only when column's container matches selection context |
| Column sort disabled for binary | `not self.getColumn().dataFeature.getMember().dataType.oclIsKindOf(BinaryType)` | Cannot sort binary columns (DataColumn only) |
| RelationColumn sort | Always enabled | RelationColumn sort is always enabled (relation target is never binary) |

#### Table Operation Fields

| Field | isEnabledExpression | Business Rule |
|-------|-------------------|---------------|
| Label | `aql:false` | Always read-only (derived from operation) |
| Is Bulk | `not self.isIsBulk()` | Cannot unset bulk (TODO: verify intent) |
| Confirmation message | `self.confirmationType <> NONE` | Only when confirmation enabled |

### Requirement: Inline Property Validation
The property views SHALL include inline validation rules for layout fields.

#### Layout Validation (Component and DataFilter)

| Rule | Target | Audit Expression | Error Message |
|------|--------|-----------------|---------------|
| `widthMustBeGreater` | `col` field | `self.col > 0` | "The minimum width must be greater than 0." |
| `widthMustBeLessOrEqual` | `col` field | `self.col <= 12` | "The minimum width must be less or equal to 12." |
| `hightMustBeGreater` | `row` field | `self.row > 0` | "The minimum height must be greater than 0." |

These rules apply to both `ui::Component` and `ui::DataFilter` elements.

### Requirement: Candidate Selection Logic
Property dropdowns SHALL be populated by context-aware candidate methods.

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

#### Context-Dependent Members

| Dropdown | Method | Business Rule |
|----------|--------|---------------|
| DataField member | `getAvailableDataFieldMembers(self)` | Attributes available in the current container context |
| TabularReferenceField member | `getAvailableTabularReferenceFieldMembers(self)` | Relations available for the tabular context |
| OperationForm member | `getAvailableOperationFormMembers(self)` | Operations available in the current TO |
| HiddenBy / EnabledBy | `getBooleanDataMembers(self)` | Only boolean-typed members for conditional visibility |
| Filter operations | `getFilterOperationCandidates(filter)` | Depends on the filter's data type |

#### Menu Selection

| Dropdown | Method | Business Rule |
|----------|--------|---------------|
| Menu Item Group | `getSelectableMenuItemGroups(menuItem)` | Available menu groups for the actor |
| Menu Item Operation | `getSelectableMenuItemOperations(menuItemOp)` | Available operations for menu items |
| Menu Item Access | `getSelectableMenuItemOperationAccesses(menuItemOp)` | Available accesses for menu item operations |

### Requirement: RelationColumn property editors
The designer SHALL provide property editors for `RelationColumn` features in a dedicated property group.

#### Controls
| Control | Widget Type | Feature | Candidates/Expression |
|---------|-------------|---------|----------------------|
| Relation | SelectDescription | `relationFeature` | `getAvailableRelationColumnMembers(self)` — aggregated collection relations of the owning TO |
| Display Attribute | SelectDescription | `dataFeatureOfRelationFeature` | `getAvailableRelationColumnDataFeatures(self)` — attributes of the relation target type |
| Width | TextDescription | `width` | Free text input |
| Format Value | CheckboxDescription | `formatValue` | Boolean toggle |

#### Scenario: RelationColumn property group displayed
- **WHEN** a `RelationColumn` is selected in the designer
- **THEN** a property group titled "Relation column properties" SHALL be displayed
- **AND** it SHALL contain controls for relation, display attribute, width, and formatValue

#### Scenario: Display attribute enabled conditionally
- **WHEN** a `RelationColumn` has `relationFeature` set
- **THEN** the Display Attribute control SHALL be enabled
- **WHEN** a `RelationColumn` has `relationFeature` unset
- **THEN** the Display Attribute control SHALL be disabled

### Requirement: Group collapsible property editor
The designer SHALL provide a radio property editor (Yes/No) for `Group.collapsible` on the Group property tab.

#### Placement
The control SHALL appear in a dedicated property group on the GroupMain page, below the VisualElement::PropertiesGroup. The group SHALL have `domainClass="ui::Group"` to scope it to Group only.

#### Scenario: Collapsible radio displayed for Group
- **WHEN** a `ui::Group` is selected in the designer
- **THEN** a radio control labeled "Collapsible:" SHALL be displayed with options Yes and No
- **AND** the default selection SHALL be No

#### Scenario: Setting collapsible to Yes
- **WHEN** the user selects "Yes" for the Collapsible radio
- **THEN** the `collapsible` attribute of the selected Group SHALL be set to `true`

#### Scenario: Collapsible not shown for other containers
- **WHEN** a `ui::TabBar` or `ui::Stepper` is selected in the designer
- **THEN** the Collapsible radio SHALL NOT be displayed

### Requirement: ActionGroup FAB property editor
The designer SHALL provide a checkbox property editor for `ActionGroup.isFloatingActionButton`.

#### Scenario: FAB checkbox displayed
- **WHEN** an `ActionGroup` is selected in the designer
- **THEN** a checkbox labeled "Floating Action Button" SHALL be displayed in the ActionGroup property group

### Requirement: ActionGroup alignment property editor
The designer SHALL provide a radio property editor for `ActionGroup.alignment` with candidates `TOP_LEFT`, `TOP_RIGHT`, `BOTTOM_LEFT`, `BOTTOM_RIGHT`.

#### Scenario: Alignment radio displayed and conditionally enabled
- **WHEN** an `ActionGroup` with `isFloatingActionButton = true` is selected
- **THEN** the alignment radio SHALL be enabled
- **WHEN** an `ActionGroup` with `isFloatingActionButton = false` is selected
- **THEN** the alignment radio SHALL be disabled

### Requirement: Action VIRTUAL in ActionButton property editor
The existing `ActionButton::Action` radio property editor SHALL include `VIRTUAL` as a candidate alongside `SUBMIT` and `CANCEL`.

#### Scenario: VIRTUAL action selectable
- **WHEN** an `ActionButton` is selected in the designer
- **THEN** the Action radio SHALL display three options: SUBMIT, CANCEL, VIRTUAL
