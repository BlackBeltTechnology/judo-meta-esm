package hu.blackbelt.judo.meta.esm;

/**
 * Enum selector for choosing which validation engine to use in tests.
 *
 * <p>This enum is used with JUnit 5 parameterized tests to run the same
 * test cases against both EVL and Java validators, ensuring parity between
 * the two validation implementations.</p>
 *
 * @see AbstractEsmValidationTest
 */
public enum ValidatorType {
    /**
     * Use EVL (Epsilon Validation Language) based validation.
     * Executed via {@code EsmEpsilonValidator}.
     */
    EVL,

    /**
     * Use native Java-based validation.
     * Executed via {@code EsmValidator}.
     */
    JAVA
}
