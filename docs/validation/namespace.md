# Namespace Validation Reference

> Source: [JUDO Meta ESM](https://github.com/BlackBeltTechnology/judo-meta-esm)

## Overview

Namespace validations ensure proper naming and containment for all named elements in the ESM model. These rules enforce naming conventions, uniqueness constraints, and structural containment requirements.

**Key Concepts:**
- All named elements must have valid, unique names within their container
- Names follow strict character and format rules
- Root Model is the only element without a container
- Case-insensitive uniqueness checks

## NamedElement Validations

### Containment Rules

| Constraint | Type | Description |
|------------|------|-------------|
| `NamedElementHasContainer` | Error | Every element (except Model) must have a container |
| `NamedElementIsUniqueInItsContainer` | Error | Names must be unique within container (case-insensitive) |

### Naming Rules

| Constraint | Type | Description |
|------------|------|-------------|
| `ElementNameNotEmpty` | Error | Names must have at least one character |
| `NamedElementNameContainsValidCharacters` | Error | Only `[a-zA-Z0-9_]` allowed |
| `NamedElementNameCannotContainSubsequentUnderscores` | Error | No `__` in names |
| `NamedElementNameFirstCharacterMustBeALetter` | Error | Must start with `[a-zA-Z]` |
| `NamedElementNameLastCharacterCannotBeUnderscore` | Error | Cannot end with `_` |

## Constraint Details

### NamedElementHasContainer

**Context:** `ESM!NamedElement`  
**Guard:** Element is not a Model

Every named element (except the root Model) must have a container.

```evl
constraint NamedElementHasContainer {
    guard: not self.isKindOf(ESM!Model)
    check: self.eContainer.isDefined()
    message: "Named element " + self.name + " has no container"
}
```

---

### NamedElementIsUniqueInItsContainer

**Context:** `ESM!NamedElement`  
**Guard:** `satisfies("NamedElementHasContainer")`

Named element names must be unique within their container (case-insensitive comparison).

```evl
constraint NamedElementIsUniqueInItsContainer {
    guard: self.satisfies("NamedElementHasContainer")
    check: not self.eContainer.eContents.excluding(self)
        .select(c | c.isKindOf(ESM!NamedElement))
        .exists(ne | ne.name.toLowerCase() == self.name.toLowerCase())
    message: "Named element " + self.name + " is not unique in its container"
}
```

---

### ElementNameNotEmpty

**Context:** `ESM!NamedElement`  
**Guard:** `satisfies("NamedElementHasContainer")`

Element names must contain at least one character.

```evl
constraint ElementNameNotEmpty {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.name.isDefined() and self.name.length() > 0
    message: "Named element name must contain at least one character"
}
```

---

### NamedElementNameContainsValidCharacters

**Context:** `ESM!NamedElement`  
**Guard:** `satisfies("ElementNameNotEmpty")`

Names can only contain English letters, digits, and underscores.

```evl
constraint NamedElementNameContainsValidCharacters {
    guard: self.satisfies("ElementNameNotEmpty")
    check: self.name.matches("[a-zA-Z0-9_]+")
    message: "Name can only contain [a-zA-Z0-9_]: " + self.name
}
```

| Valid | Invalid |
|-------|---------|
| `Customer` | `my-entity` |
| `order_item` | `entity.name` |
| `Product2` | `entity name` |
| `my_entity_123` | `entity@home` |

---

### NamedElementNameCannotContainSubsequentUnderscores

**Context:** `ESM!NamedElement`  
**Guard:** `satisfies("ElementNameNotEmpty")`

Names cannot contain two consecutive underscores.

```evl
constraint NamedElementNameCannotContainSubsequentUnderscores {
    guard: self.satisfies("ElementNameNotEmpty")
    check: not "__".isSubstringOf(self.name)
    message: "Name cannot contain subsequent underscores: " + self.name
}
```

| Valid | Invalid |
|-------|---------|
| `my_entity` | `my__entity` |
| `order_item_detail` | `order___item` |

---

### NamedElementNameFirstCharacterMustBeALetter

**Context:** `ESM!NamedElement`  
**Guard:** `satisfies("ElementNameNotEmpty")`

Names must start with an English letter.

```evl
constraint NamedElementNameFirstCharacterMustBeALetter {
    guard: self.satisfies("ElementNameNotEmpty")
    check: self.name.characterAt(0).matches("[a-zA-Z]")
    message: "Name must start with a letter: " + self.name
}
```

| Valid | Invalid |
|-------|---------|
| `Customer` | `123Customer` |
| `order123` | `_private` |

---

### NamedElementNameLastCharacterCannotBeUnderscore

**Context:** `ESM!NamedElement`  
**Guard:** `satisfies("ElementNameNotEmpty")`

Names must end with a letter or digit.

```evl
constraint NamedElementNameLastCharacterCannotBeUnderscore {
    guard: self.satisfies("ElementNameNotEmpty")
    check: not self.name.endsWith("_")
    message: "Name must end with letter or digit: " + self.name
}
```

| Valid | Invalid |
|-------|---------|
| `my_entity` | `my_entity_` |
| `order_item1` | `order_` |

---

## Model Validations

### StandaloneModelLoadedOnly

**Context:** `ESM!Model`  
**Type:** Error

Only standalone models are supported. Multiple referenced JUDO models cannot be loaded together.

```evl
constraint StandaloneModelLoadedOnly {
   check: ESM!Model.all().size() == 1
   message: "Standalone models are supported only"
}
```

---

### AtLeastOneActorIsDefined

**Context:** `ESM!Model`  
**Type:** Warning (Critique)

At least one Actor should be defined in the model.

```evl
critique AtLeastOneActorIsDefined {
   check: ESM!ActorType.all().size() > 0
   message: "At least one Actor should be defined"
}
```

---

## Naming Convention Summary

| Rule | Pattern | Regex |
|------|---------|-------|
| Allowed characters | Letters, digits, underscore | `[a-zA-Z0-9_]+` |
| First character | Letter only | `[a-zA-Z]` |
| Last character | Letter or digit | `[a-zA-Z0-9]` |
| No double underscores | Single underscore only | `(?!.*__)` |
| Non-empty | At least one character | `.+` |
| Unique in container | Case-insensitive | - |

## Java Implementation

```java
@ValidationContext(ESM.NamedElement.class)
public class NamedElementValidations {

    @Constraint(name = "NamedElementHasContainer",
                message = "Named element {0} has no container")
    @Guard("notModel")
    public boolean namedElementHasContainer(NamedElement self) {
        return self.eContainer() != null;
    }

    @Constraint(name = "ElementNameNotEmpty",
                message = "Element name must not be empty")
    @Satisfies("NamedElementHasContainer")
    public boolean elementNameNotEmpty(NamedElement self) {
        return self.getName() != null && !self.getName().isEmpty();
    }
}
```
