## 1. Structure Validation Rules

- [x] 1.1 Create `DataFeatureValidations.java` with `InheritedNamesAndOwnAttributeNamesAreUnique` constraint
- [x] 1.2 Create `QueryFeatureValidations.java` with `QueryMustHaveInputParameter` constraint
- [x] 1.3 Create `StaticNavigationValidations.java` with `StaticNavigationGetterCannotBeEmpty` and `StaticNavigationTargetIsMappedTransferObejctType` constraints
- [x] 1.4 Create `ReferenceTypedElementValidations.java` with `NoTransientRelationInCreatableAndUpdateableType` and `NoTransientAttributeInCreatableAndUpdateableType` critiques

## 2. Unit Tests

- [x] 2.1 Add test for `InheritedNamesAndOwnAttributeNamesAreUnique` in `EsmValidationStructureTest`
- [x] 2.2 Add test for `QueryMustHaveInputParameter` in `EsmValidationStructureTest`
- [x] 2.3 Add tests for `StaticNavigationGetterCannotBeEmpty` and `StaticNavigationTargetIsMappedTransferObejctType` in `EsmValidationStructureTest`
- [x] 2.4 Add tests for `NoTransientRelationInCreatableAndUpdateableType` and `NoTransientAttributeInCreatableAndUpdateableType` in `EsmValidationStructureTest`

## 3. Verification

- [x] 3.1 Run `mvn clean test -pl model-test` to verify all tests pass
- [x] 3.2 Verify rule counts match: EVL 210 = Zeta 210
