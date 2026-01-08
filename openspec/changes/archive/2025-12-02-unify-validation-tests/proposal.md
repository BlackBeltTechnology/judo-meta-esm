# Proposal: Unify EVL and Java Validation Tests

## Summary

Refactor validation tests to use a shared base class with an enum selector (`ValidatorType.EVL` or `ValidatorType.JAVA`) that determines which validation engine to use. This eliminates code duplication and ensures both validation implementations are tested with identical test cases.

## Motivation

Currently, the Java validation tests in `EsmValidation*Test.java` classes contain test methods that mirror the EVL validation tests. Both validators should produce identical results for the same model inputs. By unifying the tests:

1. **Eliminate duplication** - Test model setup and expected results are defined once
2. **Ensure parity** - Both validators are automatically tested with the same scenarios
3. **Simplify maintenance** - Adding a new test case tests both implementations
4. **Enable matrix testing** - JUnit 5 parameterized tests can run each test with both validators

## Scope

### In Scope
- Create `ValidatorType` enum with `EVL` and `JAVA` values
- Create `AbstractEsmValidationTest` base class with shared validation method
- Refactor `EsmValidationNamespaceTest` to extend base class (proof of concept)
- Refactor remaining test classes to extend base class
- Use JUnit 5 `@ParameterizedTest` with `@EnumSource` for matrix testing

### Out of Scope
- Changes to `EsmValidator` or `EsmEpsilonValidator` implementations
- Changes to validation rules themselves
- Performance optimizations

## Design

### ValidatorType Enum

```java
public enum ValidatorType {
    EVL,    // Use EsmEpsilonValidator (EVL-based)
    JAVA    // Use EsmValidator (Java-based)
}
```

### Abstract Base Class

```java
public abstract class AbstractEsmValidationTest {
    
    protected EsmModel esmModel;
    protected ValidatorType validatorType;
    
    protected void runValidation(
        Collection<String> expectedErrors,
        Collection<String> expectedWarnings
    ) throws Exception {
        switch (validatorType) {
            case EVL:
                EsmEpsilonValidator.validateEsm(
                    log, esmModel, 
                    EsmEpsilonValidator.calculateEsmValidationScriptURI(),
                    expectedErrors, expectedWarnings
                );
                break;
            case JAVA:
                EsmValidator.validateEsm(
                    log, esmModel, 
                    expectedErrors, expectedWarnings
                );
                break;
        }
    }
}
```

### Test Class Pattern

```java
public class EsmValidationNamespaceTest extends AbstractEsmValidationTest {
    
    @BeforeEach
    void setUp(TestInfo testInfo) {
        // Determine validator type from test parameter or annotation
        esmModel = EsmModel.buildEsmModel()
            .uri(URI.createURI("urn:esm.judo-meta-esm"))
            .build();
    }
    
    @ParameterizedTest
    @EnumSource(ValidatorType.class)
    void testElementNameNotEmpty(ValidatorType type) throws Exception {
        this.validatorType = type;
        
        StringType stringType = newStringTypeBuilder()
            .withName("")
            .withMaxLength(255)
            .build();
        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(stringType))
            .build();
        
        esmModel.addContent(m);
        runValidation(
            ImmutableList.of("ElementNameNotEmpty"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }
}
```

## Impact

### Files to Modify
- Create `model-test/src/test/java/hu/blackbelt/judo/meta/esm/ValidatorType.java`
- Create `model-test/src/test/java/hu/blackbelt/judo/meta/esm/AbstractEsmValidationTest.java`
- Modify all `EsmValidation*Test.java` classes to extend base class

### Test Count Impact
- Current: ~61 Java validation tests
- After: ~61 tests × 2 validators = ~122 test executions

## Risk Assessment

**Medium Risk** - This is a significant refactoring:
- Requires careful migration to avoid breaking existing tests
- EVL and Java validators must produce identical results (already verified)
- Some tests may need adjustments for EVL-specific behavior

## Acceptance Criteria

1. `ValidatorType` enum created with `EVL` and `JAVA` values
2. `AbstractEsmValidationTest` base class provides `runValidation()` method
3. All test classes extend the base class
4. Each test method is parameterized to run with both validators
5. All tests pass for both `EVL` and `JAVA` validator types
6. No duplicate test code between validator types
