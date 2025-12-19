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

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceFactory;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.StructureFactory;
import hu.blackbelt.judo.meta.esm.validation.annotation.Cached;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.ExtensionMethod;
import hu.blackbelt.judo.meta.esm.validation.annotation.PostValidation;
import hu.blackbelt.judo.meta.esm.validation.annotation.PreValidation;
import hu.blackbelt.judo.meta.esm.validation.core.CacheKey;
import hu.blackbelt.judo.meta.esm.validation.core.CacheKeyBuilder;
import hu.blackbelt.judo.meta.esm.validation.core.ExtensionMethodDescriptor;
import hu.blackbelt.judo.meta.esm.validation.core.ExtensionMethodRegistry;
import hu.blackbelt.judo.meta.esm.validation.core.Severity;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationContext;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationExecutor;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRegistry;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.core.ValidatorDescriptor;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.junit.jupiter.api.*;

/**
 * Unit tests for the validator engine components.
 *
 * <p>Tests ValidationRegistry, ValidationExecutor, ValidatorDescriptor,
 * ValidationResult, ValidationContext, CacheKeyBuilder, and ExtensionMethodRegistry.</p>
 */
@DisplayName("Validator Engine Tests")
class ValidatorEngineTest {

    private EsmModel esmModel;
    private ValidationRegistry registry;
    private ExtensionMethodRegistry extensionRegistry;

    @BeforeEach
    void setUp() {
        esmModel = EsmModel.buildEsmModel()
            .uri(URI.createURI("urn:test-model"))
            .build();
        registry = new ValidationRegistry();
        extensionRegistry = new ExtensionMethodRegistry();
    }

    @Nested
    @DisplayName("ValidationRegistry Tests")
    class ValidationRegistryTests {

        @Test
        @DisplayName("Should register validator class")
        void shouldRegisterValidatorClass() {
            registry.register(SimpleValidator.class);

            assertNotNull(registry.getValidatorByName("SimpleConstraint"));
        }

        @Test
        @DisplayName("Should find validators for exact type")
        void shouldFindValidatorsForExactType() {
            registry.register(EntityTypeValidator.class);

            Collection<ValidatorDescriptor> validators =
                registry.getValidatorsFor(EntityType.class);

            assertFalse(validators.isEmpty());
        }

        @Test
        @DisplayName("Should find validators for supertype")
        void shouldFindValidatorsForSupertype() {
            registry.register(SimpleValidator.class);

            // EntityType extends NamedElement, so validators for NamedElement should apply
            Collection<ValidatorDescriptor> validators =
                registry.getValidatorsFor(EntityType.class);

            assertTrue(
                validators
                    .stream()
                    .anyMatch(v -> v.getName().equals("SimpleConstraint"))
            );
        }

        @Test
        @DisplayName("Should return all validators")
        void shouldReturnAllValidators() {
            registry.register(SimpleValidator.class);
            registry.register(EntityTypeValidator.class);

            Collection<ValidatorDescriptor> all = registry.getAllValidators();

            assertTrue(all.size() >= 2);
        }

        @Test
        @DisplayName("Should invoke pre-validation hooks")
        void shouldInvokePreValidationHooks() {
            HookTrackingValidator.preHookCalled.set(false);
            registry.register(HookTrackingValidator.class);

            ValidationContext ctx = createValidationContext();
            registry.invokePreValidationHooks(ctx);

            assertTrue(HookTrackingValidator.preHookCalled.get());
        }

        @Test
        @DisplayName("Should invoke post-validation hooks")
        void shouldInvokePostValidationHooks() {
            HookTrackingValidator.postHookCalled.set(false);
            registry.register(HookTrackingValidator.class);

            ValidationContext ctx = createValidationContext();
            registry.invokePostValidationHooks(ctx);

            assertTrue(HookTrackingValidator.postHookCalled.get());
        }
    }

    @Nested
    @DisplayName("ValidationExecutor Tests")
    class ValidationExecutorTests {

        @Test
        @DisplayName("Should validate elements sequentially")
        void shouldValidateElementsSequentially() {
            registry.register(FailingValidator.class);
            ValidationContext ctx = createValidationContext();
            ctx.setValidationRegistry(registry);
            ValidationExecutor executor = new ValidationExecutor(
                registry,
                ctx,
                false
            );

            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName("TestModel");
            esmModel.getResource().getContents().add(model);

            List<ValidationResult> results = executor.validate(
                Collections.singletonList(model)
            );

            assertFalse(results.isEmpty());
            assertTrue(
                results
                    .stream()
                    .anyMatch(r -> r.getConstraintName().equals("AlwaysFails"))
            );
        }

        @Test
        @DisplayName("Should validate elements in parallel")
        void shouldValidateElementsInParallel() {
            registry.register(FailingValidator.class);
            ValidationContext ctx = createValidationContext();
            ctx.setValidationRegistry(registry);
            ValidationExecutor executor = new ValidationExecutor(
                registry,
                ctx,
                true
            );

            try {
                Model model1 = NamespaceFactory.eINSTANCE.createModel();
                model1.setName("TestModel1");
                Model model2 = NamespaceFactory.eINSTANCE.createModel();
                model2.setName("TestModel2");
                esmModel.getResource().getContents().add(model1);
                esmModel.getResource().getContents().add(model2);

                List<ValidationResult> results = executor.validate(
                    Arrays.asList(model1, model2)
                );

                assertEquals(2, results.size());
            } finally {
                executor.shutdown();
            }
        }

        @Test
        @DisplayName("Should filter out passing results")
        void shouldFilterOutPassingResults() {
            registry.register(PassingValidator.class);
            ValidationContext ctx = createValidationContext();
            ctx.setValidationRegistry(registry);
            ValidationExecutor executor = new ValidationExecutor(
                registry,
                ctx,
                false
            );

            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName("TestModel");
            esmModel.getResource().getContents().add(model);

            List<ValidationResult> results = executor.validate(
                Collections.singletonList(model)
            );

            assertTrue(results.isEmpty(), "Should only return failed results");
        }
    }

    @Nested
    @DisplayName("ValidatorDescriptor Tests")
    class ValidatorDescriptorTests {

        @Test
        @DisplayName("Should check if validator applies to element type")
        void shouldCheckIfValidatorAppliesToElementType() {
            registry.register(EntityTypeValidator.class);
            ValidatorDescriptor descriptor = registry.getValidatorByName(
                "EntityTypeConstraint"
            );

            EntityType entityType =
                StructureFactory.eINSTANCE.createEntityType();
            Model model = NamespaceFactory.eINSTANCE.createModel();

            assertTrue(descriptor.appliesTo(entityType));
            assertFalse(descriptor.appliesTo(model));
        }

        @Test
        @DisplayName("Should get validation rule lazily")
        void shouldGetValidationRuleLazily() {
            registry.register(SimpleValidator.class);
            ValidatorDescriptor descriptor = registry.getValidatorByName(
                "SimpleConstraint"
            );

            ValidationRule rule = descriptor.getRule();

            assertNotNull(rule);
            // Getting it again should return same instance (cached)
            assertSame(rule, descriptor.getRule());
        }

        @Test
        @DisplayName("Should evaluate guard before validation")
        void shouldEvaluateGuardBeforeValidation() {
            registry.register(GuardedFailingValidator.class);
            ValidationContext ctx = createValidationContext();

            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName(null); // Guard will fail

            ValidatorDescriptor descriptor = registry.getValidatorByName(
                "GuardedFailing"
            );
            ValidationResult result = descriptor.validate(model, ctx);

            assertTrue(result.isPassed(), "Should pass when guard fails");
        }
    }

    @Nested
    @DisplayName("ValidationResult Tests")
    class ValidationResultTests {

        @Test
        @DisplayName("Should create passing result")
        void shouldCreatePassingResult() {
            ValidationResult result = ValidationResult.pass();

            assertTrue(result.isPassed());
            assertFalse(result.isFailed());
            assertNull(result.getMessage());
        }

        @Test
        @DisplayName("Should create failing result with message")
        void shouldCreateFailingResultWithMessage() {
            ValidationResult result = ValidationResult.fail("Error message");

            assertFalse(result.isPassed());
            assertTrue(result.isFailed());
            assertEquals("Error message", result.getMessage());
            assertEquals(Severity.ERROR, result.getSeverity());
        }

        @Test
        @DisplayName("Should create failing result with full metadata")
        void shouldCreateFailingResultWithFullMetadata() {
            Model model = NamespaceFactory.eINSTANCE.createModel();
            ValidationResult result = ValidationResult.fail(
                "TestConstraint",
                "Error",
                Severity.ERROR,
                model
            );

            assertEquals("TestConstraint", result.getConstraintName());
            assertEquals("Error", result.getMessage());
            assertEquals(Severity.ERROR, result.getSeverity());
            assertSame(model, result.getContext());
        }

        @Test
        @DisplayName("Should create warning result")
        void shouldCreateWarningResult() {
            ValidationResult result = ValidationResult.warn("Warning message");

            assertTrue(result.isFailed());
            assertEquals(Severity.WARNING, result.getSeverity());
        }

        @Test
        @DisplayName("Should implement equals and hashCode")
        void shouldImplementEqualsAndHashCode() {
            ValidationResult result1 = ValidationResult.fail(
                "TestConstraint",
                "Error",
                Severity.ERROR,
                null
            );
            ValidationResult result2 = ValidationResult.fail(
                "TestConstraint",
                "Error",
                Severity.ERROR,
                null
            );

            assertEquals(result1, result2);
            assertEquals(result1.hashCode(), result2.hashCode());
        }
    }

    @Nested
    @DisplayName("ValidationContext Tests")
    class ValidationContextTests {

        @Test
        @DisplayName("Should get and set current element")
        void shouldGetAndSetCurrentElement() {
            ValidationContext ctx = createValidationContext();
            Model model = NamespaceFactory.eINSTANCE.createModel();

            ctx.setCurrentElement(model);

            assertSame(model, ctx.getCurrentElement());
        }

        @Test
        @DisplayName("Should get and set custom attributes")
        void shouldGetAndSetCustomAttributes() {
            ValidationContext ctx = createValidationContext();

            ctx.setAttribute("testKey", "testValue");
            String value = ctx.getAttribute("testKey");

            assertEquals("testValue", value);
        }

        @Test
        @DisplayName("Should evaluate satisfies for passing constraint")
        void shouldEvaluateSatisfiesForPassingConstraint() {
            registry.register(PassingValidator.class);
            ValidationContext ctx = createValidationContext();
            ctx.setValidationRegistry(registry);

            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName("TestModel");
            esmModel.getResource().getContents().add(model);
            ctx.setCurrentElement(model);

            boolean satisfied = ctx.satisfies(model, "AlwaysPasses");

            assertTrue(satisfied);
        }

        @Test
        @DisplayName("Should evaluate satisfies for failing constraint")
        void shouldEvaluateSatisfiesForFailingConstraint() {
            registry.register(FailingValidator.class);
            ValidationContext ctx = createValidationContext();
            ctx.setValidationRegistry(registry);

            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName("TestModel");
            esmModel.getResource().getContents().add(model);
            ctx.setCurrentElement(model);

            boolean satisfied = ctx.satisfies(model, "AlwaysFails");

            assertFalse(satisfied);
        }

        @Test
        @DisplayName("Should cache satisfies results")
        void shouldCacheSatisfiesResults() {
            CountingValidator.callCount.set(0);
            registry.register(CountingValidator.class);
            ValidationContext ctx = createValidationContext();
            ctx.setValidationRegistry(registry);

            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName("TestModel");
            esmModel.getResource().getContents().add(model);

            // Call satisfies twice
            ctx.satisfies(model, "CountingConstraint");
            ctx.satisfies(model, "CountingConstraint");

            assertEquals(
                1,
                CountingValidator.callCount.get(),
                "Should only validate once due to caching"
            );
        }

        @Test
        @DisplayName("Should clear satisfies cache")
        void shouldClearSatisfiesCache() {
            CountingValidator.callCount.set(0);
            registry.register(CountingValidator.class);
            ValidationContext ctx = createValidationContext();
            ctx.setValidationRegistry(registry);

            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName("TestModel");
            esmModel.getResource().getContents().add(model);

            ctx.satisfies(model, "CountingConstraint");
            ctx.clearSatisfiesCache();
            ctx.satisfies(model, "CountingConstraint");

            assertEquals(
                2,
                CountingValidator.callCount.get(),
                "Should validate twice after cache clear"
            );
        }

        @Test
        @DisplayName("Should get all instances of type")
        void shouldGetAllInstancesOfType() {
            ValidationContext ctx = createValidationContext();

            Model model1 = NamespaceFactory.eINSTANCE.createModel();
            model1.setName("Model1");
            Model model2 = NamespaceFactory.eINSTANCE.createModel();
            model2.setName("Model2");
            esmModel.getResource().getContents().add(model1);
            esmModel.getResource().getContents().add(model2);

            Collection<Model> models = ctx.getAllInstances(Model.class);

            assertEquals(2, models.size());
        }
    }

    @Nested
    @DisplayName("CacheKeyBuilder Tests")
    class CacheKeyBuilderTests {

        @Test
        @DisplayName("Should build key from EObject")
        void shouldBuildKeyFromEObject() {
            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName("TestModel");
            esmModel.getResource().getContents().add(model);

            CacheKey key = CacheKeyBuilder.build(model, "testMethod");

            assertNotNull(key);
        }

        @Test
        @DisplayName("Should build key from primitives")
        void shouldBuildKeyFromPrimitives() {
            CacheKey key1 = CacheKeyBuilder.build(
                "target",
                "method",
                "arg1",
                42,
                true
            );
            CacheKey key2 = CacheKeyBuilder.build(
                "target",
                "method",
                "arg1",
                42,
                true
            );

            assertEquals(key1, key2);
        }

        @Test
        @DisplayName("Should build key from collection")
        void shouldBuildKeyFromCollection() {
            List<String> args = Arrays.asList("a", "b", "c");
            CacheKey key = CacheKeyBuilder.build("target", "method", args);

            assertNotNull(key);
        }

        @Test
        @DisplayName("Should build key from null")
        void shouldBuildKeyFromNull() {
            CacheKey key = CacheKeyBuilder.build(
                "target",
                "method",
                (Object) null
            );

            assertNotNull(key);
        }

        @Test
        @DisplayName("Should build satisfies key")
        void shouldBuildSatisfiesKey() {
            Model model = NamespaceFactory.eINSTANCE.createModel();
            esmModel.getResource().getContents().add(model);

            CacheKey key = CacheKeyBuilder.buildSatisfiesKey(
                model,
                "TestConstraint"
            );

            assertNotNull(key);
        }

        @Test
        @DisplayName("Same inputs should produce equal keys")
        void sameInputsShouldProduceEqualKeys() {
            Model model = NamespaceFactory.eINSTANCE.createModel();
            esmModel.getResource().getContents().add(model);

            CacheKey key1 = CacheKeyBuilder.buildSatisfiesKey(
                model,
                "TestConstraint"
            );
            CacheKey key2 = CacheKeyBuilder.buildSatisfiesKey(
                model,
                "TestConstraint"
            );

            assertEquals(key1, key2);
        }
    }

    @Nested
    @DisplayName("ExtensionMethodRegistry Tests")
    class ExtensionMethodRegistryTests {

        @Test
        @DisplayName("Should register extension methods")
        void shouldRegisterExtensionMethods() {
            extensionRegistry.register(TestExtensions.class);

            Collection<ExtensionMethodDescriptor> extensions =
                extensionRegistry.getExtensionsFor(NamedElement.class);

            assertFalse(extensions.isEmpty());
        }

        @Test
        @DisplayName("Should invoke extension method")
        void shouldInvokeExtensionMethod() {
            extensionRegistry.register(TestExtensions.class);

            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName("TestModel");

            String result = extensionRegistry.invoke(model, "getNameUpper");

            assertEquals("TESTMODEL", result);
        }

        @Test
        @DisplayName("Should cache results for @Cached methods")
        void shouldCacheResultsForCachedMethods() {
            TestExtensions.cachedCallCount.set(0);
            extensionRegistry.register(TestExtensions.class);

            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName("TestModel");

            extensionRegistry.invoke(model, "cachedGetName");
            extensionRegistry.invoke(model, "cachedGetName");

            assertEquals(1, TestExtensions.cachedCallCount.get());
        }

        @Test
        @DisplayName("Should not cache results for non-cached methods")
        void shouldNotCacheResultsForNonCachedMethods() {
            TestExtensions.nonCachedCallCount.set(0);
            extensionRegistry.register(TestExtensions.class);

            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName("TestModel");

            extensionRegistry.invoke(model, "nonCachedGetName");
            extensionRegistry.invoke(model, "nonCachedGetName");

            assertEquals(2, TestExtensions.nonCachedCallCount.get());
        }

        @Test
        @DisplayName("Should clear cache")
        void shouldClearCache() {
            TestExtensions.cachedCallCount.set(0);
            extensionRegistry.register(TestExtensions.class);

            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName("TestModel");

            extensionRegistry.invoke(model, "cachedGetName");
            extensionRegistry.clearCache();
            extensionRegistry.invoke(model, "cachedGetName");

            assertEquals(2, TestExtensions.cachedCallCount.get());
        }

        @Test
        @DisplayName("Should throw exception for missing extension method")
        void shouldThrowExceptionForMissingExtensionMethod() {
            Model model = NamespaceFactory.eINSTANCE.createModel();

            assertThrows(IllegalArgumentException.class, () -> {
                extensionRegistry.invoke(model, "nonExistentMethod");
            });
        }

        @Test
        @DisplayName(
            "Should throw exception for class without @ExtensionMethod"
        )
        void shouldThrowExceptionForClassWithoutAnnotation() {
            assertThrows(IllegalArgumentException.class, () -> {
                extensionRegistry.register(InvalidExtensions.class);
            });
        }
    }

    // ========== Helper Methods ==========

    private ValidationContext createValidationContext() {
        return new ValidationContext(
            new EsmUtils(),
            esmModel.getResourceSet(),
            extensionRegistry
        );
    }

    // ========== Test Validator Classes ==========

    @hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
        NamedElement.class
    )
    public static class SimpleValidator {

        @Constraint(
            name = "SimpleConstraint",
            message = "Simple constraint message"
        )
        public ValidationRule simpleConstraint() {
            return (element, ctx) -> ValidationResult.pass();
        }
    }

    @hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
        EntityType.class
    )
    public static class EntityTypeValidator {

        @Constraint(
            name = "EntityTypeConstraint",
            message = "Entity type constraint"
        )
        public ValidationRule entityTypeConstraint() {
            return (element, ctx) -> ValidationResult.pass();
        }
    }

    @hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
        NamedElement.class
    )
    public static class FailingValidator {

        @Constraint(name = "AlwaysFails", message = "Always fails")
        public ValidationRule alwaysFails() {
            return (element, ctx) ->
                ValidationResult.fail(
                    "AlwaysFails",
                    "Always fails",
                    Severity.ERROR,
                    element
                );
        }
    }

    @hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
        NamedElement.class
    )
    public static class PassingValidator {

        @Constraint(name = "AlwaysPasses", message = "Always passes")
        public ValidationRule alwaysPasses() {
            return (element, ctx) -> ValidationResult.pass();
        }
    }

    @hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
        NamedElement.class
    )
    public static class GuardedFailingValidator {

        @Constraint(name = "GuardedFailing", message = "Guarded failing")
        @hu.blackbelt.judo.meta.esm.validation.annotation.Guard(
            method = "hasName"
        )
        public ValidationRule guardedFailing() {
            return (element, ctx) ->
                ValidationResult.fail("Would fail if guard passed");
        }

        public boolean hasName(EObject element, ValidationContext ctx) {
            return ((NamedElement) element).getName() != null;
        }
    }

    @hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
        NamedElement.class
    )
    public static class CountingValidator {

        public static final AtomicInteger callCount = new AtomicInteger(0);

        @Constraint(
            name = "CountingConstraint",
            message = "Counting constraint"
        )
        public ValidationRule countingConstraint() {
            return (element, ctx) -> {
                callCount.incrementAndGet();
                return ValidationResult.pass();
            };
        }
    }

    @hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
        NamedElement.class
    )
    public static class HookTrackingValidator {

        public static final AtomicBoolean preHookCalled = new AtomicBoolean(
            false
        );
        public static final AtomicBoolean postHookCalled = new AtomicBoolean(
            false
        );

        @PreValidation
        public void preHook(ValidationContext ctx) {
            preHookCalled.set(true);
        }

        @PostValidation
        public void postHook(ValidationContext ctx) {
            postHookCalled.set(true);
        }

        @Constraint(name = "HookTrackingConstraint", message = "Hook tracking")
        public ValidationRule hookTrackingConstraint() {
            return (element, ctx) -> ValidationResult.pass();
        }
    }

    @ExtensionMethod(NamedElement.class)
    public static class TestExtensions {

        public static final AtomicInteger cachedCallCount = new AtomicInteger(
            0
        );
        public static final AtomicInteger nonCachedCallCount =
            new AtomicInteger(0);

        public String getNameUpper(NamedElement self) {
            return self.getName() != null ? self.getName().toUpperCase() : null;
        }

        @Cached
        public String cachedGetName(NamedElement self) {
            cachedCallCount.incrementAndGet();
            return self.getName();
        }

        public String nonCachedGetName(NamedElement self) {
            nonCachedCallCount.incrementAndGet();
            return self.getName();
        }
    }

    // Class without @ExtensionMethod annotation
    public static class InvalidExtensions {

        public String someMethod(NamedElement self) {
            return self.getName();
        }
    }
}
