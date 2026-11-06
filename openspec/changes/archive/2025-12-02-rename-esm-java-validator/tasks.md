# Tasks: Rename EsmJavaValidator to EsmValidator

## Status: APPLIED

## Tasks

### 1. Rename Main Validator Class
- [x] Rename `model/src/main/java/hu/blackbelt/judo/meta/esm/validation/EsmJavaValidator.java` to `EsmValidator.java`
- [x] Update class declaration from `EsmJavaValidator` to `EsmValidator`
- [x] Update all internal references within the class

### 2. Rename Test Classes
- [x] Rename `EsmJavaValidationNamespaceTest.java` to `EsmValidationNamespaceTest.java`
- [x] Rename `EsmJavaValidationStructureTest.java` to `EsmValidationStructureTest.java`
- [x] Rename `EsmJavaValidationTypeTest.java` to `EsmValidationTypeTest.java`
- [x] Rename `EsmJavaValidationMeasureTest.java` to `EsmValidationMeasureTest.java`
- [x] Rename `EsmJavaValidationOperationTest.java` to `EsmValidationOperationTest.java`
- [x] Rename `EsmJavaValidationAccesspointTest.java` to `EsmValidationAccesspointTest.java`
- [x] Rename `EsmJavaValidationUITest.java` to `EsmValidationUITest.java`

### 3. Update Imports and References
- [x] Update import statements in all test classes to use `EsmValidator`
- [x] Update any static method calls from `EsmJavaValidator.validateEsm()` to `EsmValidator.validateEsm()`

### 4. Update Documentation
- [x] Update `docs/validation/java-validation-framework.md` - change all `EsmJavaValidator` references to `EsmValidator`
- [x] Update `docs/validation/README.md` if it contains any references
- [x] Update references in `openspec/changes/add-java-validation-framework/` documents

### 5. Verification
- [x] Run `mvn compile -pl model` to verify main code compiles
- [x] Run `mvn test -pl model-test -Dtest="EsmValidation*Test"` to verify all tests pass (61 tests pass)
- [x] Run `grep -r "EsmJavaValidator" .` to ensure no stale references remain
- [x] Run `grep -r "EsmJavaValidation" .` to ensure no stale test class references remain

## Dependencies

None - this is a standalone refactoring task.

## Estimated Effort

~30 minutes - mechanical refactoring with IDE support.
