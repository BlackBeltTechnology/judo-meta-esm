## ADDED Requirements

### Requirement: TransferObjectType table/form/view object consistency
The `ESM!TransferObjectType` context SHALL validate that when `isTableDefined()`/`isFormDefined()`/`isViewDefined()` flags return true, the corresponding table/form/view objects are non-null.

#### Scenario: Table object consistent with flag
- **WHEN** a TransferObjectType has `isTableDefined() == true`
- **THEN** `self.table` SHALL be defined (EVL: `TableObjectConsistentWithFlag`)

#### Scenario: Form object consistent with flag
- **WHEN** a TransferObjectType has `isFormDefined() == true`
- **THEN** `self.form` SHALL be defined (EVL: `FormObjectConsistentWithFlag`)

#### Scenario: View object consistent with flag
- **WHEN** a TransferObjectType has `isViewDefined() == true`
- **THEN** `self.view` SHALL be defined (EVL: `ViewObjectConsistentWithFlag`)

### Requirement: RelationFeature target must be defined
The `ESM!RelationFeature` context SHALL validate that `self.target` is defined before any downstream rules access it.

#### Scenario: Relation target must be set
- **WHEN** a RelationFeature exists
- **THEN** `self.target` SHALL be defined (EVL: `RelationFeatureTargetMustBeDefined`)

## MODIFIED Requirements

### Requirement: RelationOfEntityTypeTargetsEntityType (with guard)
The existing constraint SHALL add a `satisfies("RelationFeatureTargetMustBeDefined")` guard.

#### Scenario: Entity relation targets entity type
- **WHEN** a RelationFeature is in an EntityType container and target is defined
- **THEN** `self.target` SHALL be an EntityType

### Requirement: RelationOfTransferObjectTypeTargetsTransferObjectType (with guard)
The existing constraint SHALL add a `satisfies("RelationFeatureTargetMustBeDefined")` guard.

#### Scenario: TO relation targets TO type
- **WHEN** a RelationFeature is in a TransferObjectType container and target is defined
- **THEN** `self.target` SHALL be a TransferObjectType

### Requirement: TargetIsNotAbstract (with guard)
The existing constraint SHALL add a `satisfies("RelationFeatureTargetMustBeDefined")` guard.

#### Scenario: Composition target must not be abstract
- **WHEN** a RelationFeature is COMPOSITION with a mapped target and target is defined
- **THEN** `self.target.mapping.target` SHALL not be abstract
