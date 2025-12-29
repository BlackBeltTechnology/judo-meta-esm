# Design: Unify EVL and Java Validation Tests

## Overview

This design document describes the architecture for unifying EVL and Java validation tests using JUnit 5 parameterized tests with a shared base class.

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        ValidatorType                            │
│                     (Enum: EVL, JAVA)                           │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                  AbstractEsmValidationTest                      │
│  - esmModel: EsmModel                                           │
│  - validatorType: ValidatorType                                 │
│  + runValidation(expectedErrors, expectedWarnings)              │
│  + setUp(ValidatorType)                                         │
└─────────────────────────────────────────────────────────────────┘
                              │
          ┌───────────────────┼───────────────────┐
          ▼                   ▼                   ▼
┌──────────────────┐ ┌──────────────────┐ ┌──────────────────┐
│ EsmValidation    │ │ EsmValidation    │ │ EsmValidation    │
│ NamespaceTest    │ │ StructureTest    │ │ ...Test          │
│                  │ │                  │ │                  │
│ @ParameterizedTest│ │ @ParameterizedTest│ │ @ParameterizedTest│
│ @EnumSource      │ │ @EnumSource      │ │ @EnumSource      │
└──────────────────┘ └──────────────────┘ └──────────────────┘
```

## Component Details

### ValidatorType Enum

Location: `model-test/src/test/java/hu/blackbelt/judo/meta/esm/ValidatorType.java`

```java
package hu.blackbelt.judo.meta.esm;

/**
 * Enum selector for choosing which validation engine to use in tests.
 */
public enum ValidatorType {
    /**
     * Use EVL (Epsilon Validation Language) based validation.
     * Executed via EsmEpsilonValidator.
     */
    EVL,
    
    /**
     * Use native Java-based validation.
     * Executed via EsmValidator.
     */
    JAVA
}
```

### AbstractEsmValidationTest Base Class

Location: `model-test/src/test/java/hu/blackbelt/judo/meta/esm/AbstractEsmValidationTest.java`

```java
package hu.blackbelt.judo.meta.esm;

import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.validation.EsmValidator;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.Assertions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;

/**
 * Abstract base class for ESM validation tests.
 * 
 * <p>Provides common infrastructure for testing both EVL and Java validators
 * with the same test cases using JUnit 5 parameterized tests.</p>
 */
public abstract class AbstractEsmValidationTest {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final String createdSourceModelName = "urn:esm.judo-meta-esm";
    
    protected EsmModel esmModel;
    protected ValidatorType validatorType;

    /**
     * Initialize the test with a fresh EsmModel.
     * Call this from @BeforeEach or at start of each parameterized test.
     */
    protected void initModel() {
        esmModel = EsmModel.buildEsmModel()
            .uri(URI.createURI(createdSourceModelName))
            .build();
    }

    /**
     * Run validation using the selected validator type.
     *
     * @param expectedErrors expected error constraint names (null to skip check)
     * @param expectedWarnings expected warning constraint names (null to skip check)
     * @throws Exception if validation fails unexpectedly
     */
    protected void runValidation(
        Collection<String> expectedErrors,
        Collection<String> expectedWarnings
    ) throws Exception {
        log.debug("ESM diagnostics: {}", esmModel.getDiagnosticsAsString());
        Assertions.assertTrue(esmModel.isValid(), "Model should be structurally valid");

        try (BufferedSlf4jLogger bufferedLogger = new BufferedSlf4jLogger(log)) {
            switch (validatorType) {
                case EVL:
                    log.info("Running EVL validation...");
                    EsmEpsilonValidator.validateEsm(
                        bufferedLogger,
                        esmModel,
                        EsmEpsilonValidator.calculateEsmValidationScriptURI(),
                        expectedErrors,
                        expectedWarnings
                    );
                    break;
                    
                case JAVA:
                    log.info("Running Java validation...");
                    EsmValidator.validateEsm(
                        bufferedLogger,
                        esmModel,
                        expectedErrors,
                        expectedWarnings,
                        false // Sequential for deterministic results
                    );
                    break;
                    
                default:
                    throw new IllegalStateException("Unknown validator type: " + validatorType);
            }
        } catch (EsmModel.EsmValidationException ex) {
            log.error("{} validation failed", validatorType, ex);
            throw ex;
        }
    }

    /**
     * Get display name suffix for parameterized test.
     */
    protected String getValidatorDisplayName() {
        return "[" + validatorType + "]";
    }
}
```

### Test Class Migration Pattern

Each test class will be migrated following this pattern:

**Before:**
```java
@Slf4j
public class EsmValidationNamespaceTest {
    
    private EsmModel esmModel;
    
    @BeforeEach
    void setUp() {
        esmModel = EsmModel.buildEsmModel()
            .uri(URI.createURI("urn:esm.judo-meta-esm"))
            .build();
    }
    
    private void runJavaValidation(
        Collection<String> expectedErrors,
        Collection<String> expectedWarnings
    ) throws Exception {
        // Java-specific validation code
    }
    
    @Test
    void testElementNameNotEmpty() throws Exception {
        // Test code
        runJavaValidation(expectedErrors, expectedWarnings);
    }
}
```

**After:**
```java
@Slf4j
public class EsmValidationNamespaceTest extends AbstractEsmValidationTest {
    
    @ParameterizedTest(name = "testElementNameNotEmpty [{0}]")
    @EnumSource(ValidatorType.class)
    void testElementNameNotEmpty(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();
        
        // Test code (unchanged)
        
        runValidation(expectedErrors, expectedWarnings);
    }
}
```

## JUnit 5 Parameterized Test Details

### Required Dependencies

Already available in `model-test/pom.xml`:
- `org.junit.jupiter:junit-jupiter-params` (for `@ParameterizedTest`, `@EnumSource`)

### Test Naming

Using `@ParameterizedTest(name = "methodName [{0}]")` produces:
- `testElementNameNotEmpty [EVL]`
- `testElementNameNotEmpty [JAVA]`

### Running Specific Validator Type

```bash
# Run only Java validation tests
mvn test -Dtest="EsmValidation*Test" -Djunit.jupiter.extensions.autodetection.enabled=true \
    -Djunit.jupiter.params.excludeTags=EVL

# Run only EVL validation tests  
mvn test -Dtest="EsmValidation*Test" \
    -Djunit.jupiter.params.excludeTags=JAVA
```

Or via system property in base class:
```java
protected ValidatorType getValidatorType() {
    String prop = System.getProperty("esm.validator.type");
    return prop != null ? ValidatorType.valueOf(prop) : validatorType;
}
```

## Migration Strategy

### Phase 1: Infrastructure
1. Create `ValidatorType` enum
2. Create `AbstractEsmValidationTest` base class
3. Verify base class compiles and works

### Phase 2: Migrate Namespace Tests (Proof of Concept)
1. Migrate `EsmValidationNamespaceTest` to extend base class
2. Convert `@Test` methods to `@ParameterizedTest`
3. Verify all tests pass for both validators

### Phase 3: Migrate Remaining Tests
1. Migrate one test class at a time
2. Run full test suite after each migration
3. Order: Structure → Type → Measure → Operation → Accesspoint → UI

### Phase 4: Cleanup
1. Remove duplicate `runJavaValidation` methods
2. Update documentation
3. Verify final test count

## Error Handling Differences

The EVL and Java validators may have slightly different error message formats:

| Aspect | EVL | Java |
|--------|-----|------|
| Error format | `ConstraintName\|message` | `ConstraintName: message` |
| Expected check | By constraint name | By constraint name |
| Parallel support | Yes (default) | Optional (disabled for tests) |

Both validators check expected errors/warnings by **constraint name**, so message format differences don't affect test assertions.

## Performance Considerations

- EVL tests are slower due to Epsilon runtime initialization
- Running ~61 tests × 2 validators doubles test time
- Consider using `@Tag` to allow running validators separately in CI

```java
@Tag("evl")
@ParameterizedTest
@EnumSource(value = ValidatorType.class, names = {"EVL"})
void testWithEvlOnly(ValidatorType type) { }

@Tag("java")
@ParameterizedTest  
@EnumSource(value = ValidatorType.class, names = {"JAVA"})
void testWithJavaOnly(ValidatorType type) { }
```

## Rollback Plan

If issues arise during migration:
1. Each test class can be reverted independently
2. Base class can coexist with non-migrated tests
3. `@ParameterizedTest` can be replaced with `@Test` to run single validator
