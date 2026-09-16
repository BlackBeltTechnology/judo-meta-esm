# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/esm/validation/annotation`

| File | Purpose |
| --- | --- |
| `Cached.java` | Method-level annotation enabling result caching for extension methods across invocations based on receiver instance and method arguments. Equivalent to EOL `@cached` operations. |
| `Constraint.java` | Method-level annotation declaring an error-level validation rule. Defines required `name()` and template `message()`, providing the contract for failure checks. |
| `Critique.java` | Method-level annotation declaring a warning-level validation rule (critique). Defines required `name()` and template `message()` for non-fatal recommendations. |
| `ExtensionMethod.java` | Class-level annotation marking extension method utility classes and specifying target EMF EClass via `Class<? extends EObject> value()`. |
| `Guard.java` | Method-level annotation specifying a boolean guard method name via `method()`. Guard method must match signature `boolean (EObject, ValidationContext)`; rule execution is skipped if guard evaluates to false. |
| `PostValidation.java` | Method-level annotation marking lifecycle teardown hooks invoked after all validation rules execute. Accepts method taking `ValidationContext` for resource cleanup. |
| `PreValidation.java` | Method-level annotation marking lifecycle setup hooks executed prior to rule evaluations. Accepts method taking `ValidationContext` for resource and cache initialization. |
| `Satisfies.java` | Method-level annotation declaring rule execution prerequisites. Defines `String[] constraints()` listing rule names that must pass before the annotated rule can evaluate. |
| `ValidationContext.java` | Class-level annotation designating validator rule classes and binding them to an EMF model type via `Class<? extends EObject> value()`. |
