# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/esm/validation/core`

| File | Purpose |
| --- | --- |
| `CacheKey.java` | Immutable composite key for caching extension method outcomes and satisfies checks. Wraps `List<Object> parts` and precomputed hash code with value equality. |
| `CacheKeyBuilder.java` | Builds stable cache keys from invocation arguments and target objects. Exports `build(Object, String, Object...)`, `buildSatisfiesKey(EObject, String)`. Translates EObjects to URI fragments or XMI IDs and collections into ordered key sequences. |
| `ExtensionMethodDescriptor.java` | Metadata descriptor and reflective invoker for methods annotated with `@ExtensionMethod`. Exports `invoke(EObject, Object...)`, `matchesArguments(Object...)`, `isCached()`, prepending target instance to argument lists. |
| `ExtensionMethodRegistry.java` | Registry maintaining mapping of EMF EClasses to extension descriptors and caching execution results. Exports `register(Class<?>)`, `invoke(EObject, String, Object...)`, `clearCache()`, `getExtensionsFor(Class<? extends EObject>)`. Throws `IllegalArgumentException` if target class lacks `@ExtensionMethod`. |
| `Guard.java` | Functional interface for conditional validation evaluation. Defines `boolean evaluate(EObject element, ValidationContext ctx)` returning false to bypass rule execution. |
| `Severity.java` | Enumeration of validation failure severities. Defines `ERROR` for constraint violations and `WARNING` for critique failures. |
| `ValidationContext.java` | Execution state container for model validation. Exports `satisfies(EObject, String)`, `allSatisfy(Collection<? extends EObject>, String)`, `getAllInstances(EClass)`, `call(EObject, String, Object...)`, attribute accessors, and thread-local element tracking. |
| `ValidationExecutor.java` | Orchestrates multi-phase rule execution with dependency resolution. Exports `validate(Collection<? extends EObject>)`, `shutdown()`. Orders rules by `@Satisfies` dependencies, dynamically switches to parallel `ForkJoinPool` above element threshold, and detects dependency cycles. |
| `ValidationRegistry.java` | Scans and registers validation rule classes annotated with `@ValidationContext`. Exports `register(Class<?>)`, `getValidatorsFor(Class<? extends EObject>)`, `getValidatorByName(String)`, `invokePreValidationHooks(ValidationContext)`, `invokePostValidationHooks(ValidationContext)`. |
| `ValidationResult.java` | Immutable representation of validation outcomes. Exports `pass()`, `fail(String)`, `fail(String, String, Severity, EObject)`, `warn(String)`, and status inspection accessors. |
| `ValidationRule.java` | Functional interface defining executable validation logic. Exports `validate(EObject, ValidationContext)` and static `builder()` for fluent composition. |
| `ValidationRuleBuilder.java` | Fluent builder constructing guarded validation rules. Exports `guard(Guard)`, `and(Guard)`, `check(BiFunction<EObject, ValidationContext, ValidationResult>)`, `build()`. Throws `IllegalStateException` if `check` is omitted before calling `build()`. |
| `ValidatorDescriptor.java` | Metadata descriptor binding a rule method, its guard method, severity, target type, and satisfies dependencies. Exports `validate(EObject, ValidationContext)`, `appliesTo(EObject)`. |
