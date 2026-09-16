# AGENTS.md — `model-test/src/test/java/hu/blackbelt/judo/meta/esm/validation`

Unit tests for validation annotation processing, extension methods, and validator engine execution against ESM model instances.

| File | Purpose |
| --- | --- |
| `AnnotationProcessingTest.java` | Tests validation annotations processing. Verifies `ValidationRegistry` registration of `@Constraint`, `@Critique`, `@Satisfies`, `@ExtensionMethod`, `@Cached`, `@PreValidation`, and `@PostValidation` on test validator classes. |
| `ExtensionMethodsTest.java` | Tests ESM validation extension classes against in-memory `EsmModel`. Verifies methods on `NamedElementExtensions`, `PackageExtensions`, `EntityTypeExtensions`, and related helper classes. |
| `ValidatorEngineTest.java` | Tests validator engine runtime components. Verifies `ValidationRegistry`, `ValidationExecutor`, `ValidationContext`, `CacheKeyBuilder`, and `ExtensionMethodRegistry` rule evaluation, caching, and lifecycle hooks. |
