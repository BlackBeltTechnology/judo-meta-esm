# Tasks: Unify EVL and Java Validation Tests

## 1. Infrastructure

- [x] 1.1 Create `ValidatorType` enum
  - [x] Create `model-test/src/test/java/hu/blackbelt/judo/meta/esm/ValidatorType.java`
  - [x] Define `EVL` and `JAVA` enum values
  - [x] Add descriptive Javadoc

- [x] 1.2 Create `AbstractEsmValidationTest` base class
  - [x] Create `model-test/src/test/java/hu/blackbelt/judo/meta/esm/AbstractEsmValidationTest.java`
  - [x] Add `esmModel` protected field
  - [x] Add `validatorType` protected field
  - [x] Implement `initModel()` method
  - [x] Implement `runValidation(expectedErrors, expectedWarnings)` method
  - [x] Add switch for EVL vs JAVA validator selection
  - [x] Add logging for which validator is running

## 2. Migrate Namespace Tests (Proof of Concept)

- [x] 2.1 Migrate `EsmValidationNamespaceTest.java`
  - [x] Extend `AbstractEsmValidationTest`
  - [x] Remove duplicate `esmModel` field
  - [x] Remove `runJavaValidation()` method
  - [x] Convert each `@Test` to `@ParameterizedTest`
  - [x] Add `@EnumSource(ValidatorType.class)` annotation
  - [x] Add `ValidatorType type` parameter to each test method
  - [x] Update test method names with `[{0}]` suffix pattern
  - [x] Call `initModel()` at start of each test
  - [x] Replace `runJavaValidation()` calls with `runValidation()`
  - [x] Verify all 8 tests pass for both validators

## 3. Migrate Remaining Test Classes

- [x] 3.1 Migrate `EsmValidationStructureTest.java`
  - [x] Extend `AbstractEsmValidationTest`
  - [x] Convert all `@Test` to `@ParameterizedTest`
  - [x] Verify all tests pass for both validators

- [x] 3.2 Migrate `EsmValidationTypeTest.java`
  - [x] Extend `AbstractEsmValidationTest`
  - [x] Convert all `@Test` to `@ParameterizedTest`
  - [x] Verify all tests pass for both validators

- [x] 3.3 Migrate `EsmValidationMeasureTest.java`
  - [x] Extend `AbstractEsmValidationTest`
  - [x] Convert all `@Test` to `@ParameterizedTest`
  - [x] Verify all tests pass for both validators

- [x] 3.4 Migrate `EsmValidationOperationTest.java`
  - [x] Extend `AbstractEsmValidationTest`
  - [x] Convert all `@Test` to `@ParameterizedTest`
  - [x] Verify all tests pass for both validators

- [x] 3.5 Migrate `EsmValidationAccesspointTest.java`
  - [x] Extend `AbstractEsmValidationTest`
  - [x] Convert all `@Test` to `@ParameterizedTest`
  - [x] Verify all tests pass for both validators

- [x] 3.6 Migrate `EsmValidationUITest.java`
  - [x] Extend `AbstractEsmValidationTest`
  - [x] Convert all `@Test` to `@ParameterizedTest`
  - [x] Verify all tests pass for both validators

## 4. Cleanup and Documentation

- [x] 4.1 Remove duplicate code
  - [x] Remove all individual `runJavaValidation()` methods
  - [x] Remove duplicate field declarations
  - [x] Consolidate common imports

- [ ] 4.2 Update documentation
  - [ ] Update `docs/validation/java-validation-framework.md` with unified test information
  - [ ] Add section on parameterized testing approach
  - [ ] Document how to run tests for specific validator type

- [x] 4.3 Verify final test suite
  - [x] Run full test suite: `mvn test -pl model-test`
  - [x] Verify test count doubled (~61 tests × 2 = ~122 test executions)
  - [x] Ensure no regressions in either validator

## 5. Optional Enhancements (Deferred)

- [ ] 5.1 Add `@Tag` annotations for selective execution
  - [ ] Add `@Tag("evl")` for EVL-only tests if needed
  - [ ] Add `@Tag("java")` for Java-only tests if needed
  - [ ] Document Maven commands for filtering by tag

- [ ] 5.2 Add system property for validator selection
  - [ ] Support `-Desm.validator.type=JAVA` for running single validator
  - [ ] Document usage in README or AGENTS.md

## Completion Summary

**Date Completed:** 2025-12-02

**Test Results:**
- 122 parameterized validation tests (61 tests × 2 validators)
- 135 total tests in model-test module
- All tests pass

**Key Implementation Details:**
- Created `ValidatorType` enum with `EVL` and `JAVA` values
- Created `AbstractEsmValidationTest` base class with custom EVL handling
- EVL validation uses empty expected collections to capture all results via exception
- Constraint names extracted from `EvlScriptExecutionException` for comparison
- Both validators use same expected error/warning format (constraint names only)
