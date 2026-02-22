# etl-guard-validations Specification

## Purpose
Documents the ETL-specific guard validations that ensure null-safety and reference integrity across the ESM model. These constraints serve as a second line of defense in the ETL pipeline where models are constructed programmatically and may bypass EMF structural validation (`lowerBound="1"` constraints).

## Scope
This spec covers constraints that:
- Guard against null references before downstream rules access them
- Validate that 0..1 optional references are properly set when required by context
- Ensure `satisfies()` guards prevent NPE cascades in the EVL constraint chain

## Constraints by Area

### Access Control

| Constraint | Context | File | Description |
|-----------|---------|------|-------------|
| `ClaimAttributeMustBeDefined` | Claim | `claim.evl` | Guards `self.attribute` for downstream actorType.evl rules |
| `MenuItemAccessHasAccess` | MenuItemAccess | `menuItem.evl` | Validates 0..1 `access` reference is set when not hidden |
| `MenuItemAccessAccessHasTarget` | MenuItemAccess | `menuItem.evl` | Validates `access.target` is reachable |
| `AccessTargetMustBeMapped` (guard) | Access | `access.evl` | Added `self.target.isDefined()` guard |

### Structure

| Constraint | Context | File | Description |
|-----------|---------|------|-------------|
| `RelationFeatureTargetMustBeDefined` | RelationFeature | `relationFeature.evl` | Guards `self.target` for 3 downstream constraints |

### Operations

| Constraint | Context | File | Description |
|-----------|---------|------|-------------|
| `OperationInputTargetIsDefined` | Operation | `operation.evl` | Validates input parameter target when input exists |
| `OperationOutputTargetIsDefined` | Operation | `operation.evl` | Validates output parameter target when output exists |
| `OperationFaultTargetsAreDefined` | Operation | `operation.evl` | Validates all fault parameter targets |

### UI Components

| Constraint | Context | File | Description |
|-----------|---------|------|-------------|
| `HiddenByIsValid` | Component | `component.evl` | `hiddenBy` must reference root type attribute |
| `HiddenByIsBooleanType` | Component | `component.evl` | `hiddenBy` must be BooleanType |
| `RequiredByIsValid` | Widget | `component.evl` | `requiredBy` must reference root type attribute |
| `RequiredByIsBooleanType` | Widget | `component.evl` | `requiredBy` must be BooleanType |

### UI Member Resolvability

| Constraint | Context | File | Description |
|-----------|---------|------|-------------|
| `DataFieldMemberIsResolvable` | DataField | `dataField.evl` | Guards `getMember()` for downstream constraints |
| `DataFieldMemberHasDataType` | DataField | `dataField.evl` | Guards `getMember().dataType` |
| `DataColumnMemberIsResolvable` | DataColumn | `dataColumn.evl` | Guards `getMember()` for downstream constraints |
| `RelationColumnMemberIsResolvable` | RelationColumn | `relationColumn.evl` | Guards `getMember()` for 5 downstream constraints |
| `RelationColumnDataFeatureMemberIsResolvable` | RelationColumn | `relationColumn.evl` | Guards data feature `getMember()` |
| `TabularReferenceFieldMemberIsResolvable` | TabularReferenceField | `tabularReferenceField.evl` | Guards `getMember()` for 4 downstream constraints |
| `OperationMemberIsResolvable` | OperationForm | `operationForm.evl` | Guards operation `getMember()` |

### UI MenuItemOperation

| Constraint | Context | File | Description |
|-----------|---------|------|-------------|
| `MenuItemOperationHasOperationForm` | MenuItemOperation | `menuItem.evl` | Validates operationForm reference |
| `MenuItemOperationHasTargetTransferObjectType` | MenuItemOperation | `menuItem.evl` | Validates targetTransferObjectType reference |
| `MenuItemOperationHasTargetOperation` | MenuItemOperation | `menuItem.evl` | Validates targetOperation reference |

## Testing Notes

Constraints guarding ecore references with `lowerBound="1"` (ClaimAttributeMustBeDefined, RelationFeatureTargetMustBeDefined, OperationInput/Output/FaultTargets, MenuItemOperation*) cannot be unit tested through the standard EVL test harness because EMF structural validation rejects models with null mandatory references before EVL runs. These constraints serve as a second line of defense in the ETL pipeline.

Constraints guarding optional (0..1) references (HiddenByIsValid/IsBooleanType, RequiredByIsValid/IsBooleanType, MenuItemAccessHasAccess) are fully testable and covered in `EsmValidationUITest.java`.

## Implementation Notes

- **DROPPED**: `AccessTargetTableExistsWhenDefined`, `AccessTargetViewExistsWhenDefined`, `AccessTargetFormExistsWhenDefined` — `isTableDefined()`/`isViewDefined()`/`isFormDefined()` are ETL-context methods not available in EVL
- **DROPPED**: `TableObjectConsistentWithFlag`, `FormObjectConsistentWithFlag`, `ViewObjectConsistentWithFlag` — same reason as above

## Summary

| Area | New Constraints | Guard Enhancements | Total Impact |
|------|----------------|-------------------|-------------|
| Access Control | 3 | 1 | 4 |
| Structure | 1 | 3 | 4 |
| Operations | 3 | 0 | 3 |
| UI Components | 4 | 0 | 4 |
| UI Member Resolvability | 7 | 10+ | 17+ |
| UI MenuItemOperation | 3 | 0 | 3 |
| **Total** | **21** | **14+** | **35+** |
