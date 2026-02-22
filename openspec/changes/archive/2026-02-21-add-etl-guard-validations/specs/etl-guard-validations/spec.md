## ADDED Requirements

### Requirement: Claim attribute validation
The `ESM!Claim` context SHALL validate that the `attribute` reference can be used safely by downstream rules and ETL transformations.

#### Scenario: Claim attribute must resolve to a member of the principal
- **WHEN** a Claim exists in an ActorType
- **THEN** `self.attribute` SHALL be defined (guard for downstream `actorType.evl` rules that access `c.attribute`)

### Requirement: MenuItemAccess validation
The `ESM!MenuItemAccess` context SHALL validate that the `access` reference is defined and its target is reachable, since `access` is a 0..1 reference.

#### Scenario: MenuItemAccess must have access reference
- **WHEN** a MenuItemAccess is not hidden
- **THEN** `self.access` SHALL be defined (EVL: `MenuItemAccessHasAccess`)

#### Scenario: MenuItemAccess access must have target
- **WHEN** a MenuItemAccess has a valid access reference
- **THEN** `self.access.target` SHALL be defined (EVL: `MenuItemAccessAccessHasTarget`)

### Requirement: MenuItemOperation validation
The `ESM!MenuItemOperation` context SHALL validate that its contained references are properly wired, even though the ecore has `lowerBound="1"` (builder-constructed models may violate this).

#### Scenario: MenuItemOperation must have operationForm
- **WHEN** a MenuItemOperation exists
- **THEN** `self.operationForm` SHALL be defined (EVL: `MenuItemOperationHasOperationForm`)

#### Scenario: MenuItemOperation must have targetTransferObjectType
- **WHEN** a MenuItemOperation exists
- **THEN** `self.targetTransferObjectType` SHALL be defined (EVL: `MenuItemOperationHasTargetTransferObjectType`)

#### Scenario: MenuItemOperation must have targetOperation
- **WHEN** a MenuItemOperation exists
- **THEN** `self.targetOperation` SHALL be defined (EVL: `MenuItemOperationHasTargetOperation`)

### Requirement: Component hiddenBy and requiredBy validation
The `ESM!Component` context SHALL validate `hiddenBy` and `requiredBy` attributes with the same pattern as the existing `enabledBy` validation — the referenced attribute must belong to the root TransferObjectType and must be of BooleanType.

#### Scenario: hiddenBy must reference valid attribute
- **WHEN** a Component has `hiddenBy` set
- **THEN** the attribute SHALL belong to the root TransferObjectType's attributes (EVL: `HiddenByIsValid`)

#### Scenario: hiddenBy must be boolean
- **WHEN** a Component has `hiddenBy` set
- **THEN** the attribute SHALL be of BooleanType (EVL: `HiddenByIsBooleanType`)

#### Scenario: requiredBy must reference valid attribute
- **WHEN** a Widget has `requiredBy` set
- **THEN** the attribute SHALL belong to the root TransferObjectType's attributes (EVL: `RequiredByIsValid`)

#### Scenario: requiredBy must be boolean
- **WHEN** a Widget has `requiredBy` set
- **THEN** the attribute SHALL be of BooleanType (EVL: `RequiredByIsBooleanType`)
