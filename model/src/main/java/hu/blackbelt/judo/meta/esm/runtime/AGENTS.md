# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime`

Runtime evaluation, model caching, EMF resource management, and navigation utilities for ESM models.

| File | Purpose |
| --- | --- |
| `EsmClassOperations.java` | Cached attribute and relation resolution operations over ESM `Class` instances. Exports `getAllAttributes()`, `getSuperClasses()`, `getAllRelations()`, `getSubClasses()`, and their inherited reference variants. |
| `EsmEpsilonValidator.java` | Executes EVL validation against `EsmModel` instances using Epsilon `ExecutionContext`. Exports `validateEsm(...)` and `calculateEsmValidationScriptURI()`, matching actual violations against expected errors and warnings. |
| `EsmModelCache.java` | Guava `LoadingCache` store attached via `EContentAdapter` to EMF `ResourceSet`. Caches type hierarchies, exposed actors, transfer objects, relations, and operations with automatic invalidation on model notifications. |
| `EsmResourceFactoryImpl.java` | EMF `ResourceFactoryImpl` creating `EsmResourceImpl` instances from file URIs. Exports `createResource(URI)`. |
| `EsmResourceImpl.java` | Custom `XMIResourceImpl` configured for ESM model persistence. Enforces UTF-8 encoding, XML declaration emission, default content retention, and UUID-based fragment identifiers via `useUUIDs() == true`. |
| `EsmUtils.java` | Core model query and reflection library for EVL scripts and runtime tools. Exports `isRegex()`, FQN resolvers, type hierarchy traversals, parameter compatibility checks, and exposed UI relationship filters. |
