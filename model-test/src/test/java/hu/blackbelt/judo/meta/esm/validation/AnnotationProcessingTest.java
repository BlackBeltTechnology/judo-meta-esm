package hu.blackbelt.judo.meta.esm.validation;

import static org.junit.jupiter.api.Assertions.*;

/*-
 * #%L
 * Judo :: Esm :: Model :: Test
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Cached;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.ExtensionMethod;
import hu.blackbelt.judo.meta.esm.validation.annotation.PostValidation;
import hu.blackbelt.judo.meta.esm.validation.annotation.PreValidation;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ExtensionMethodDescriptor;
import hu.blackbelt.judo.meta.esm.validation.core.ExtensionMethodRegistry;
import hu.blackbelt.judo.meta.esm.validation.core.Severity;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationContext;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRegistry;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.core.ValidatorDescriptor;
import java.lang.reflect.Method;
import java.util.Collection;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for validation annotation processing.
 *
 * <p>Tests that annotations are correctly processed by the ValidationRegistry
 * and that validators are properly registered and discovered.</p>
 */
@DisplayName("Annotation Processing Tests")
class AnnotationProcessingTest {

    private ValidationRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new ValidationRegistry();
    }

    @Nested
    @DisplayName("@Constraint Annotation Tests")
    class ConstraintAnnotationTests {

        @Test
        @DisplayName("Should register constraint with correct name and message")
        void shouldRegisterConstraintWithCorrectNameAndMessage() {
            registry.register(TestConstraintValidator.class);

            ValidatorDescriptor descriptor = registry.getValidatorByName(
                "TestConstraint"
            );

            assertNotNull(descriptor);
            assertEquals("TestConstraint", descriptor.getName());
            assertEquals("Test constraint message", descriptor.getMessage());
            assertEquals(Severity.ERROR, descriptor.getSeverity());
        }

        @Test
        @DisplayName("Should find validators for context type")
        void shouldFindValidatorsForContextType() {
            registry.register(TestConstraintValidator.class);

            Collection<ValidatorDescriptor> validators =
                registry.getValidatorsFor(NamedElement.class);

            assertFalse(validators.isEmpty());
            assertTrue(
                validators
                    .stream()
                    .anyMatch(v -> v.getName().equals("TestConstraint"))
            );
        }

        @Test
        @DisplayName("Constraint annotation should have RUNTIME retention")
        void constraintAnnotationShouldHaveRuntimeRetention()
            throws NoSuchMethodException {
            Method method = TestConstraintValidator.class.getDeclaredMethod(
                "testConstraint"
            );
            Constraint annotation = method.getAnnotation(Constraint.class);

            assertNotNull(
                annotation,
                "@Constraint should be present at runtime"
            );
        }
    }

    @Nested
    @DisplayName("@Critique Annotation Tests")
    class CritiqueAnnotationTests {

        @Test
        @DisplayName("Should register critique with WARNING severity")
        void shouldRegisterCritiqueWithWarningSeverity() {
            registry.register(TestCritiqueValidator.class);

            ValidatorDescriptor descriptor = registry.getValidatorByName(
                "TestCritique"
            );

            assertNotNull(descriptor);
            assertEquals("TestCritique", descriptor.getName());
            assertEquals(Severity.WARNING, descriptor.getSeverity());
        }

        @Test
        @DisplayName("Critique annotation should have RUNTIME retention")
        void critiqueAnnotationShouldHaveRuntimeRetention()
            throws NoSuchMethodException {
            Method method = TestCritiqueValidator.class.getDeclaredMethod(
                "testCritique"
            );
            Critique annotation = method.getAnnotation(Critique.class);

            assertNotNull(annotation, "@Critique should be present at runtime");
        }
    }

    @Nested
    @DisplayName("@Guard Annotation Tests")
    class GuardAnnotationTests {

        @Test
        @DisplayName("Should register guard method reference")
        void shouldRegisterGuardMethodReference() {
            registry.register(TestGuardedValidator.class);

            ValidatorDescriptor descriptor = registry.getValidatorByName(
                "GuardedConstraint"
            );

            assertNotNull(descriptor);
            assertNotNull(descriptor.getGuard(), "Guard should be registered");
        }

        @Test
        @DisplayName("Should throw exception for missing guard method")
        void shouldThrowExceptionForMissingGuardMethod() {
            assertThrows(RuntimeException.class, () -> {
                registry.register(InvalidGuardValidator.class);
            });
        }
    }

    @Nested
    @DisplayName("@ValidationContext Annotation Tests")
    class ValidationContextAnnotationTests {

        @Test
        @DisplayName("Should bind validators to context type")
        void shouldBindValidatorsToContextType() {
            registry.register(TestConstraintValidator.class);

            ValidatorDescriptor descriptor = registry.getValidatorByName(
                "TestConstraint"
            );

            assertNotNull(descriptor);
            assertEquals(NamedElement.class, descriptor.getContextType());
        }

        @Test
        @DisplayName("Should skip class without @ValidationContext")
        void shouldSkipClassWithoutValidationContext() {
            registry.register(NoContextValidator.class);

            // Should not throw, but also should not register anything
            assertNull(registry.getValidatorByName("NoContextConstraint"));
        }

        @Test
        @DisplayName(
            "ValidationContext annotation should have RUNTIME retention"
        )
        void validationContextAnnotationShouldHaveRuntimeRetention() {
            hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext annotation =
                TestConstraintValidator.class.getAnnotation(
                    hu.blackbelt.judo.meta.esm.validation.annotation
                        .ValidationContext.class
                );

            assertNotNull(
                annotation,
                "@ValidationContext should be present at runtime"
            );
            assertEquals(NamedElement.class, annotation.value());
        }
    }

    @Nested
    @DisplayName("@Satisfies Annotation Tests")
    class SatisfiesAnnotationTests {

        @Test
        @DisplayName("Should register dependency constraints")
        void shouldRegisterDependencyConstraints() {
            registry.register(TestDependentValidator.class);

            ValidatorDescriptor descriptor = registry.getValidatorByName(
                "DependentConstraint"
            );

            assertNotNull(descriptor);
            assertEquals(2, descriptor.getSatisfiesDependencies().size());
            assertTrue(
                descriptor.getSatisfiesDependencies().contains("Dependency1")
            );
            assertTrue(
                descriptor.getSatisfiesDependencies().contains("Dependency2")
            );
        }

        @Test
        @DisplayName("Satisfies annotation should have RUNTIME retention")
        void satisfiesAnnotationShouldHaveRuntimeRetention()
            throws NoSuchMethodException {
            Method method = TestDependentValidator.class.getDeclaredMethod(
                "dependentConstraint"
            );
            Satisfies annotation = method.getAnnotation(Satisfies.class);

            assertNotNull(
                annotation,
                "@Satisfies should be present at runtime"
            );
        }
    }

    @Nested
    @DisplayName("@ExtensionMethod Annotation Tests")
    class ExtensionMethodAnnotationTests {

        @Test
        @DisplayName("ExtensionMethod annotation should have RUNTIME retention")
        void extensionMethodAnnotationShouldHaveRuntimeRetention() {
            ExtensionMethod annotation =
                TestExtensionMethods.class.getAnnotation(ExtensionMethod.class);

            assertNotNull(
                annotation,
                "@ExtensionMethod should be present at runtime"
            );
            assertEquals(NamedElement.class, annotation.value());
        }

        @Test
        @DisplayName("Should register extension methods in registry")
        void shouldRegisterExtensionMethodsInRegistry() {
            ExtensionMethodRegistry extRegistry = new ExtensionMethodRegistry();
            extRegistry.register(TestExtensionMethods.class);

            Collection<ExtensionMethodDescriptor> extensions =
                extRegistry.getExtensionsFor(NamedElement.class);

            assertFalse(extensions.isEmpty());
        }
    }

    @Nested
    @DisplayName("@Cached Annotation Tests")
    class CachedAnnotationTests {

        @Test
        @DisplayName("Cached annotation should have RUNTIME retention")
        void cachedAnnotationShouldHaveRuntimeRetention()
            throws NoSuchMethodException {
            Method method = TestExtensionMethods.class.getDeclaredMethod(
                "cachedMethod",
                NamedElement.class
            );
            Cached annotation = method.getAnnotation(Cached.class);

            assertNotNull(annotation, "@Cached should be present at runtime");
        }

        @Test
        @DisplayName("Should mark extension method as cached")
        void shouldMarkExtensionMethodAsCached() {
            ExtensionMethodRegistry extRegistry = new ExtensionMethodRegistry();
            extRegistry.register(TestExtensionMethods.class);

            Collection<ExtensionMethodDescriptor> extensions =
                extRegistry.getExtensionsFor(NamedElement.class);

            // Find the cached method
            ExtensionMethodDescriptor cachedMethod = extensions
                .stream()
                .filter(e -> e.getName().equals("cachedMethod"))
                .findFirst()
                .orElse(null);

            assertNotNull(cachedMethod);
            assertTrue(cachedMethod.isCached());
        }

        @Test
        @DisplayName("Should mark non-cached extension method as not cached")
        void shouldMarkNonCachedExtensionMethodAsNotCached() {
            ExtensionMethodRegistry extRegistry = new ExtensionMethodRegistry();
            extRegistry.register(TestExtensionMethods.class);

            Collection<ExtensionMethodDescriptor> extensions =
                extRegistry.getExtensionsFor(NamedElement.class);

            // Find the non-cached method
            ExtensionMethodDescriptor nonCachedMethod = extensions
                .stream()
                .filter(e -> e.getName().equals("nonCachedMethod"))
                .findFirst()
                .orElse(null);

            assertNotNull(nonCachedMethod);
            assertFalse(nonCachedMethod.isCached());
        }
    }

    @Nested
    @DisplayName("@PreValidation and @PostValidation Hook Tests")
    class PrePostValidationHookTests {

        @Test
        @DisplayName("PreValidation annotation should have RUNTIME retention")
        void preValidationAnnotationShouldHaveRuntimeRetention()
            throws NoSuchMethodException {
            Method method = TestHooksValidator.class.getDeclaredMethod(
                "setup",
                ValidationContext.class
            );
            PreValidation annotation = method.getAnnotation(
                PreValidation.class
            );

            assertNotNull(
                annotation,
                "@PreValidation should be present at runtime"
            );
        }

        @Test
        @DisplayName("PostValidation annotation should have RUNTIME retention")
        void postValidationAnnotationShouldHaveRuntimeRetention()
            throws NoSuchMethodException {
            Method method = TestHooksValidator.class.getDeclaredMethod(
                "cleanup",
                ValidationContext.class
            );
            PostValidation annotation = method.getAnnotation(
                PostValidation.class
            );

            assertNotNull(
                annotation,
                "@PostValidation should be present at runtime"
            );
        }
    }

    // ========== Test Validator Classes ==========

    @hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
        NamedElement.class
    )
    public static class TestConstraintValidator {

        @Constraint(
            name = "TestConstraint",
            message = "Test constraint message"
        )
        public ValidationRule testConstraint() {
            return (element, ctx) -> ValidationResult.pass();
        }
    }

    @hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
        NamedElement.class
    )
    public static class TestCritiqueValidator {

        @Critique(name = "TestCritique", message = "Test critique message")
        public ValidationRule testCritique() {
            return (element, ctx) -> ValidationResult.pass();
        }
    }

    @hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
        NamedElement.class
    )
    public static class TestGuardedValidator {

        @Constraint(
            name = "GuardedConstraint",
            message = "Guarded constraint message"
        )
        @hu.blackbelt.judo.meta.esm.validation.annotation.Guard(
            method = "hasName"
        )
        public ValidationRule guardedConstraint() {
            return (element, ctx) -> ValidationResult.pass();
        }

        public boolean hasName(EObject element, ValidationContext ctx) {
            return ((NamedElement) element).getName() != null;
        }
    }

    @hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
        NamedElement.class
    )
    public static class InvalidGuardValidator {

        @Constraint(name = "InvalidGuard", message = "Invalid guard constraint")
        @hu.blackbelt.judo.meta.esm.validation.annotation.Guard(
            method = "nonExistentMethod"
        )
        public ValidationRule invalidGuard() {
            return (element, ctx) -> ValidationResult.pass();
        }
    }

    // Class without @ValidationContext - should be skipped
    public static class NoContextValidator {

        @Constraint(
            name = "NoContextConstraint",
            message = "No context constraint"
        )
        public ValidationRule noContextConstraint() {
            return (element, ctx) -> ValidationResult.pass();
        }
    }

    @hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
        NamedElement.class
    )
    public static class TestDependentValidator {

        @Constraint(
            name = "DependentConstraint",
            message = "Dependent constraint message"
        )
        @Satisfies(constraints = { "Dependency1", "Dependency2" })
        public ValidationRule dependentConstraint() {
            return (element, ctx) -> ValidationResult.pass();
        }
    }

    @ExtensionMethod(NamedElement.class)
    public static class TestExtensionMethods {

        @Cached
        public String cachedMethod(NamedElement self) {
            return self.getName();
        }

        public String nonCachedMethod(NamedElement self) {
            return self.getName();
        }
    }

    @hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
        NamedElement.class
    )
    public static class TestHooksValidator {

        @PreValidation
        public void setup(ValidationContext ctx) {
            ctx.setAttribute("initialized", true);
        }

        @PostValidation
        public void cleanup(ValidationContext ctx) {
            ctx.setAttribute("cleaned", true);
        }

        @Constraint(
            name = "HookTestConstraint",
            message = "Hook test constraint"
        )
        public ValidationRule hookTestConstraint() {
            return (element, ctx) -> ValidationResult.pass();
        }
    }
}
