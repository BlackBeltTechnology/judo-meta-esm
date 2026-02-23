## ADDED Requirements

### Requirement: DataField member resolvability
The `ESM!DataField` context SHALL validate that `dataFeature.getMember()` returns a non-null result before downstream rules access member properties.

#### Scenario: DataField member must be resolvable
- **WHEN** a DataField exists
- **THEN** `self.dataFeature.getMember()` SHALL be defined (EVL: `DataFieldMemberIsResolvable`)

#### Scenario: DataField member must have data type
- **WHEN** a DataField member is resolvable
- **THEN** `self.dataFeature.getMember().dataType` SHALL be defined (EVL: `DataFieldMemberHasDataType`)

### Requirement: DataColumn member resolvability
The `ESM!DataColumn` context SHALL validate that `dataFeature.getMember()` returns a non-null result.

#### Scenario: DataColumn member must be resolvable
- **WHEN** a DataColumn has `dataFeature` defined
- **THEN** `self.dataFeature.getMember()` SHALL be defined (EVL: `DataColumnMemberIsResolvable`)

### Requirement: RelationColumn member resolvability
The `ESM!RelationColumn` context SHALL validate that `relationFeature.getMember()` and `dataFeatureOfRelationFeature.getMember()` return non-null results.

#### Scenario: RelationColumn relation member must be resolvable
- **WHEN** a RelationColumn has `relationFeature` defined
- **THEN** `self.relationFeature.getMember()` SHALL be defined (EVL: `RelationColumnMemberIsResolvable`)

#### Scenario: RelationColumn data feature member must be resolvable
- **WHEN** a RelationColumn has `dataFeatureOfRelationFeature` defined
- **THEN** `self.dataFeatureOfRelationFeature.getMember()` SHALL be defined (EVL: `RelationColumnDataFeatureMemberIsResolvable`)

### Requirement: TabularReferenceField member resolvability
The `ESM!TabularReferenceField` context SHALL validate that `relationFeature.getMember()` returns a non-null result.

#### Scenario: TabularReferenceField member must be resolvable
- **WHEN** a TabularReferenceField exists
- **THEN** `self.relationFeature.getMember()` SHALL be defined (EVL: `TabularReferenceFieldMemberIsResolvable`)

### Requirement: OperationForm operation member resolvability
The `ESM!OperationForm` context SHALL validate that `getOperationReference().getMember()` returns a non-null result.

#### Scenario: OperationForm operation member must be resolvable
- **WHEN** an OperationForm satisfies `OperationIsValid`
- **THEN** `self.getOperationReference().getMember()` SHALL be defined (EVL: `OperationMemberIsResolvable`)

### Requirement: Component hiddenBy validation
The `ESM!Component` context SHALL validate `hiddenBy` with the same pattern as `enabledBy`.

#### Scenario: hiddenBy must reference root type attribute
- **WHEN** a Component has `hiddenBy` set
- **THEN** the attribute SHALL belong to the root TransferObjectType (EVL: `HiddenByIsValid`)

#### Scenario: hiddenBy must be boolean type
- **WHEN** a Component has `hiddenBy` set
- **THEN** the attribute SHALL be of BooleanType (EVL: `HiddenByIsBooleanType`)

### Requirement: Widget requiredBy validation
The `ESM!Widget` context SHALL validate `requiredBy` (defined on Widget, not Component).

#### Scenario: requiredBy must reference root type attribute
- **WHEN** a Widget has `requiredBy` set
- **THEN** the attribute SHALL belong to the root TransferObjectType (EVL: `RequiredByIsValid`)

#### Scenario: requiredBy must be boolean type
- **WHEN** a Widget has `requiredBy` set
- **THEN** the attribute SHALL be of BooleanType (EVL: `RequiredByIsBooleanType`)

### Requirement: MenuItemOperation validation
The `ESM!MenuItemOperation` context SHALL validate that all required references are wired.

#### Scenario: MenuItemOperation must have operationForm
- **WHEN** a MenuItemOperation exists
- **THEN** `self.operationForm` SHALL be defined (EVL: `MenuItemOperationHasOperationForm`)

#### Scenario: MenuItemOperation must have targetTransferObjectType
- **WHEN** a MenuItemOperation exists
- **THEN** `self.targetTransferObjectType` SHALL be defined (EVL: `MenuItemOperationHasTargetTransferObjectType`)

#### Scenario: MenuItemOperation must have targetOperation
- **WHEN** a MenuItemOperation exists
- **THEN** `self.targetOperation` SHALL be defined (EVL: `MenuItemOperationHasTargetOperation`)

## MODIFIED Requirements

### Requirement: DataField data feature validity (with guard)
The existing `DataFeatureIsValid` constraint SHALL add a `satisfies("DataFieldMemberIsResolvable")` guard. The existing `BinaryDataFieldHasLabelOrIcon` critique SHALL add a `satisfies("DataFieldMemberIsResolvable")` guard.

#### Scenario: Data feature must belong to owner type (with guard)
- **WHEN** a DataField member is resolvable
- **THEN** the member SHALL belong to the root TransferObjectType's data members

#### Scenario: Binary data field should have label or icon (with guard)
- **WHEN** a DataField member is resolvable and its data type is BinaryType
- **THEN** the field SHOULD have a label or iconName

### Requirement: DataColumn data feature validity (with guard)
The existing `DataFeatureInTableIsValid` and `DataFeatureInTableReferenceIsValid` constraints SHALL add `satisfies("DataColumnMemberIsResolvable")` guards.

#### Scenario: Data feature in table must belong to owner (with guard)
- **WHEN** a DataColumn is in a TransferObjectTable, dataFeature is defined, and member is resolvable
- **THEN** the member SHALL belong to the owner type

#### Scenario: Data feature in tabular reference must belong to reference (with guard)
- **WHEN** a DataColumn is in a TabularReferenceField, dataFeature is defined, and member is resolvable
- **THEN** the member SHALL belong to a reference of the root type

### Requirement: RelationColumn constraints (with guard)
The existing `RelationFeatureInTableIsValid`, `RelationFeatureInTableReferenceIsValid`, `RelationFeatureIsCollection`, `RelationFeatureIsAggregatedOrComposition`, and `DataFeatureOfRelationFeatureIsValid` constraints SHALL add `satisfies("RelationColumnMemberIsResolvable")` guards.

#### Scenario: Relation feature in table must belong to owner (with guard)
- **WHEN** a RelationColumn is in a TransferObjectTable, relationFeature is defined, and member is resolvable
- **THEN** the member SHALL belong to the owner type

#### Scenario: Relation feature is collection (with guard)
- **WHEN** a RelationColumn has relationFeature defined and member is resolvable
- **THEN** the member SHALL have `upper <> 1`

#### Scenario: Relation feature is aggregation or composition (with guard)
- **WHEN** a RelationColumn has relationFeature defined and member is resolvable
- **THEN** the member SHALL be aggregation or composition (not association)

### Requirement: TabularReferenceField constraints (with guard)
The existing `ExposedTableTargetHasAttributes`, `ExposedTargetDefinedTableHasColumns`, `ExposedTableHasColumns`, and `TabularReferenceHasLabelOrIcon` constraints SHALL add `satisfies("TabularReferenceFieldMemberIsResolvable")` guards.

#### Scenario: Exposed table target has attributes (with guard)
- **WHEN** a TabularReferenceField member is resolvable and is exposed by HUMAN actor
- **THEN** the relation target SHALL have attributes

#### Scenario: Tabular reference has label or icon (with guard)
- **WHEN** a TabularReferenceField member is resolvable and relation is ASSOCIATION
- **THEN** the field SHOULD have a label or iconName

### Requirement: OperationForm constraints (with guard)
The existing `OperationMustBeStaticInForm` and `MappedInputTargetTableIsDefined` constraints SHALL add `satisfies("OperationMemberIsResolvable")` guards.

#### Scenario: Operation must be static in form (with guard)
- **WHEN** an OperationForm's operation member is resolvable and root is TransferObjectForm
- **THEN** the operation SHALL be STATIC
