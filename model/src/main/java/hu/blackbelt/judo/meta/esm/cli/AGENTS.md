# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/esm/cli`

CLI adapters providing type-safe model validation and lazy FQN resolution for ESM models.

| File | Purpose |
| --- | --- |
| `EsmFqnResolverImpl.java` | Implements `FqnResolver` with `FqnCache` lazy-loading over EMF `ResourceSet`. Resolves `EObject` instances, FQN collections, and XMI IDs for ESM namespace, measure, structure, and operation elements. |
| `EsmValidatorImpl.java` | Implements `ModelValidator` for model type `"esm"`. Validates `EsmModel` instances via `EsmEpsilonValidator.validateEsm()`, wrapping errors into `CliValidationException`. Rejects non-`EsmModel` objects with `IllegalArgumentException`. |
