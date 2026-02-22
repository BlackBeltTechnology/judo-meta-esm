# esm-validation-naming Specification

## Purpose
Documents the Epsilon Validation Language (EVL) constraints that enforce naming conventions and uniqueness rules across the ESM metamodel. These are the foundational rules that apply to every named element in the model.

## Implementation
All rules are implemented as EVL constraints in `model/src/main/epsilon/validations/namespace/`.

## Constraint Catalog

### File: `namedElement.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `NamedElementHasContainer` | NamedElement | error | Element has a non-null eContainer | Named element must have a container |
| `NamedElementIsUniqueInItsContainer` | NamedElement | error | Name is unique (case-insensitive) among all NamedElements in the same container | Name must be unique within its container |
| `ElementNameNotEmpty` | NamedElement | error | Name contains at least one character | Name must not be empty |
| `NamedElementNameContainsValidCharacters` | NamedElement | error | Name matches pattern `[a-zA-Z0-9_]+` | Name can only contain letters, digits, and underscores |
| `NamedElementNameCannotContainSubsequentUnderscores` | NamedElement | error | Name does not contain `__` | Name cannot contain consecutive underscores |
| `NamedElementNameFirstCharacterMustBeALetter` | NamedElement | error | First character is a letter | Name must start with a letter |
| `NamedElementNameLastCharacterCannotBeUnderscore` | NamedElement | error | Last character is a letter or digit | Name must end with a letter or digit |

### File: `model.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `StandaloneModelLoadedOnly` | Model | error | Model is loaded in standalone mode | Only standalone models are supported |
| `AtLeastOneActorIsDefined` | Model | warning | At least one ActorType exists in the model | At least one Actor should be defined |

## Cross-Reference to Tier 1 Specs
These rules are referenced in `esm-namespace` spec. The naming rules apply universally to all NamedElement subclasses across all packages.

## Naming Rule Summary

Valid names must:
1. Start with a letter (`[a-zA-Z]`)
2. Contain only letters, digits, and underscores (`[a-zA-Z0-9_]`)
3. Not end with an underscore
4. Not contain consecutive underscores (`__`)
5. Have at least one character
6. Be unique (case-insensitive) within their container
