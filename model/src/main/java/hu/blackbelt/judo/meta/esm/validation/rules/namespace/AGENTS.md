# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/esm/validation/rules/namespace`

| File | Purpose |
| --- | --- |
| `ModelValidations.java` | Validation rules for root `Model` containers. Exports constraint `standaloneModelLoadedOnly` verifying exactly one model root is present, and critique `atLeastOneActorIsDefined`. |
| `NamedElementValidations.java` | Structural validation rules for `NamedElement` instances. Exports constraints `namedElementHasContainer`, `namedElementIsUniqueInItsContainer`, `elementNameNotEmpty`, character format rules, and guard `hasContainer`. |
