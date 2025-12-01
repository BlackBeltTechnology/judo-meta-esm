# Namespace Validation Rules

This document describes all validation rules for namespace-related elements including named elements and models.

## NamedElement Validations

All named elements in the ESM model must satisfy these fundamental naming rules.

### NamedElementHasContainer

**Type:** Constraint (Error)

**Context:** `ESM!NamedElement`

**Guard:** Element is not a Model

**Description:** Every named element (except the root Model) must have a container.

```evl
constraint NamedElementHasContainer {
    guard: not self.isKindOf(ESM!Model)
    check: self.eContainer.isDefined()
    message: "Named element " + self.name + " has no container"
}
```

**Resolution:** Ensure the element is properly contained within another element.

---

### NamedElementIsUniqueInItsContainer

**Type:** Constraint (Error)

**Context:** `ESM!NamedElement`

**Guard:** `satisfies("NamedElementHasContainer")`

**Description:** Named element names must be unique within their container (case-insensitive).

```evl
constraint NamedElementIsUniqueInItsContainer {
    guard: self.satisfies("NamedElementHasContainer")
    check: not self.eContainer.eContents.excluding(self)
        .select(c | c.isKindOf(ESM!NamedElement))
        .exists(ne | ne.name.toLowerCase() == self.name.toLowerCase())
    message: "Named element " + self.name + " is not unique in its container"
}
```

**Resolution:** Rename the element to be unique within its container.

---

### ElementNameNotEmpty

**Type:** Constraint (Error)

**Context:** `ESM!NamedElement`

**Guard:** `satisfies("NamedElementHasContainer")`

**Description:** Element names must contain at least one character.

```evl
constraint ElementNameNotEmpty {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.name.isDefined() and self.name.length() > 0
    message: "Named element name must contain at least one character. Zero length name found in " + self.eContainer().name
}
```

**Resolution:** Provide a valid non-empty name.

---

### NamedElementNameContainsValidCharacters

**Type:** Constraint (Error)

**Context:** `ESM!NamedElement`

**Guard:** `satisfies("ElementNameNotEmpty")`

**Description:** Names can only contain English letters (A-Z, a-z), digits (0-9), and underscore characters (_).

```evl
constraint NamedElementNameContainsValidCharacters {
    guard: self.satisfies("ElementNameNotEmpty")
    check: self.name.matches("[a-zA-Z0-9_]+")
    message: "Named element's name can only contain English letters (A-Z, a-z), digits (0-9) and underscore characters (_): " + self.name
}
```

**Resolution:** Remove invalid characters from the name.

**Valid Examples:**
- `Customer`
- `order_item`
- `Product2`
- `my_entity_123`

**Invalid Examples:**
- `my-entity` (hyphen not allowed)
- `entity.name` (dot not allowed)
- `entity name` (space not allowed)

---

### NamedElementNameCannotContainSubsequentUnderscores

**Type:** Constraint (Error)

**Context:** `ESM!NamedElement`

**Guard:** `satisfies("ElementNameNotEmpty")`

**Description:** Names cannot contain two consecutive underscore characters.

```evl
constraint NamedElementNameCannotContainSubsequentUnderscores {
    guard: self.satisfies("ElementNameNotEmpty")
    check: not "__".isSubstringOf(self.name)
    message: "Named element's name cannot contain two subsequent underscore characters: " + self.name
}
```

**Resolution:** Replace double underscores with single underscores.

**Valid Examples:**
- `my_entity`
- `order_item_detail`

**Invalid Examples:**
- `my__entity`
- `order___item`

---

### NamedElementNameFirstCharacterMustBeALetter

**Type:** Constraint (Error)

**Context:** `ESM!NamedElement`

**Guard:** `satisfies("ElementNameNotEmpty")`

**Description:** Names must start with an English letter (A-Z or a-z).

```evl
constraint NamedElementNameFirstCharacterMustBeALetter {
    guard: self.satisfies("ElementNameNotEmpty")
    check: self.name.characterAt(0).matches("[a-zA-Z]")
    message: "Named element's name must start with an English letter: " + self.name
}
```

**Resolution:** Ensure the name starts with a letter.

**Valid Examples:**
- `Customer`
- `order123`

**Invalid Examples:**
- `123Customer`
- `_private`

---

### NamedElementNameLastCharacterCannotBeUnderscore

**Type:** Constraint (Error)

**Context:** `ESM!NamedElement`

**Guard:** `satisfies("ElementNameNotEmpty")`

**Description:** Names must end with an English letter or a digit, not an underscore.

```evl
constraint NamedElementNameLastCharacterCannotBeUnderscore {
    guard: self.satisfies("ElementNameNotEmpty")
    check: not self.name.endsWith("_")
    message: "Named element's name must end with an English letter or a digit: " + self.name
}
```

**Resolution:** Remove trailing underscores.

**Valid Examples:**
- `my_entity`
- `order_item1`

**Invalid Examples:**
- `my_entity_`
- `order_`

---

## Model Validations

### StandaloneModelLoadedOnly

**Type:** Constraint (Error)

**Context:** `ESM!Model`

**Description:** Only standalone models are supported. Loading multiple JUDO models that reference each other is not supported.

```evl
constraint StandaloneModelLoadedOnly {
   check: ESM!Model.all().size() == 1
   message: "Standalone models are supported only"
}
```

**Resolution:** Ensure only one model is loaded at a time.

---

### AtLeastOneActorIsDefined

**Type:** Critique (Warning)

**Context:** `ESM!Model`

**Description:** At least one Actor should be defined in the model.

```evl
critique AtLeastOneActorIsDefined {
   check: ESM!ActorType.all().size() > 0
   message: "At least one Actor should be defined."
}
```

**Resolution:** Define at least one ActorType in the model.

---

## Naming Convention Summary

| Rule | Pattern | Example Valid | Example Invalid |
|------|---------|---------------|-----------------|
| Allowed characters | `[a-zA-Z0-9_]+` | `my_entity_1` | `my-entity` |
| First character | `[a-zA-Z]` | `Entity` | `1Entity` |
| Last character | `[a-zA-Z0-9]` | `entity1` | `entity_` |
| No double underscores | No `__` | `my_entity` | `my__entity` |
| Non-empty | length > 0 | `a` | `` (empty) |
| Unique in container | Case-insensitive | - | - |
