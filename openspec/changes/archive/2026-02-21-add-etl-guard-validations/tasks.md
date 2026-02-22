## 1. Access & Claim Validations

- [x] 1.1 Add `satisfies()` guard to `AccessTargetMustBeMapped` in `accesspoint/access.evl` (guard: `self.target.isDefined()`)
- [x] 1.2 ~~Add `AccessTargetTableExistsWhenDefined`, `AccessTargetViewExistsWhenDefined`, `AccessTargetFormExistsWhenDefined` constraints to `accesspoint/access.evl`~~ DROPPED: `isTableDefined()`/`isViewDefined()`/`isFormDefined()` are ETL-context methods not available in EVL
- [x] 1.3 Create `accesspoint/claim.evl` with `ClaimAttributeMustBeDefined` constraint
- [x] 1.4 Add `MenuItemAccessHasAccess` and `MenuItemAccessAccessHasTarget` constraints to `ui/menuItem.evl`

## 2. Structure Validations

- [x] 2.1 Add `RelationFeatureTargetMustBeDefined` constraint to `structure/relationFeature.evl`
- [x] 2.2 Add `satisfies("RelationFeatureTargetMustBeDefined")` guards to `RelationOfEntityTypeTargetsEntityType`, `RelationOfTransferObjectTypeTargetsTransferObjectType`, and `TargetIsNotAbstract` in `structure/relationFeature.evl`
- [x] 2.3 ~~Add `TableObjectConsistentWithFlag`, `FormObjectConsistentWithFlag`, `ViewObjectConsistentWithFlag` constraints to `structure/transferObjectType.evl`~~ DROPPED: `isTableDefined()`/`isFormDefined()`/`isViewDefined()` are ETL-context methods not available in EVL

## 3. Operation Validations

- [x] 3.1 Add `OperationInputTargetIsDefined`, `OperationOutputTargetIsDefined`, `OperationFaultTargetsAreDefined` constraints to `operation/operation.evl`

## 4. UI DataField Validations

- [x] 4.1 Add `DataFieldMemberIsResolvable` and `DataFieldMemberHasDataType` constraints to `ui/dataField.evl`
- [x] 4.2 Add `satisfies("DataFieldMemberIsResolvable")` guards to existing `DataFeatureIsValid` and `BinaryDataFieldHasLabelOrIcon` in `ui/dataField.evl`

## 5. UI DataColumn Validations

- [x] 5.1 Add `DataColumnMemberIsResolvable` constraint to `ui/dataColumn.evl`
- [x] 5.2 Add `satisfies("DataColumnMemberIsResolvable")` guards to existing `DataFeatureInTableIsValid` and `DataFeatureInTableReferenceIsValid` in `ui/dataColumn.evl`

## 6. UI RelationColumn Validations

- [x] 6.1 Add `RelationColumnMemberIsResolvable` and `RelationColumnDataFeatureMemberIsResolvable` constraints to `ui/relationColumn.evl`
- [x] 6.2 Add `satisfies("RelationColumnMemberIsResolvable")` guards to existing constraints in `ui/relationColumn.evl`

## 7. UI TabularReferenceField Validations

- [x] 7.1 Add `TabularReferenceFieldMemberIsResolvable` constraint to `ui/tabularReferenceField.evl`
- [x] 7.2 Add `satisfies("TabularReferenceFieldMemberIsResolvable")` guards to existing constraints in `ui/tabularReferenceField.evl`

## 8. UI OperationForm Validations

- [x] 8.1 Add `OperationMemberIsResolvable` constraint to `ui/operationForm.evl`
- [x] 8.2 Add `satisfies("OperationMemberIsResolvable")` guard to existing `OperationMustBeStaticInForm` in `ui/operationForm.evl`

## 9. UI Component & Widget Validations

- [x] 9.1 Add `HiddenByIsValid` and `HiddenByIsBooleanType` constraints to `ui/component.evl`
- [x] 9.2 Add `RequiredByIsValid` and `RequiredByIsBooleanType` constraints (Widget context) to `ui/component.evl`

## 10. UI MenuItemOperation Validations

- [x] 10.1 Add `MenuItemOperationHasOperationForm`, `MenuItemOperationHasTargetTransferObjectType`, `MenuItemOperationHasTargetOperation` constraints to `ui/menuItem.evl`

## 11. Tests

- [x] 11.1 Run existing tests to verify no regressions from guard changes (`./mvnw test -pl model-test`) — 178 tests pass
- [x] 11.2 Add validation test cases for testable constraints — added `testHiddenByAndRequiredByValidation` and `testMenuItemAccessValidation` to `EsmValidationUITest.java` (180 tests pass). Note: constraints guarding references with ecore `lowerBound="1"` (ClaimAttributeMustBeDefined, RelationFeatureTargetMustBeDefined, OperationInputTargetIsDefined, OperationOutputTargetIsDefined, OperationFaultTargetsAreDefined, MenuItemOperation*) cannot be unit tested through the standard EVL test harness because EMF structural validation rejects models with null mandatory references before EVL runs. These constraints serve as a second line of defense in the ETL pipeline.
