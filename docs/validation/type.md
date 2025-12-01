# Type Validation Rules

This document describes all validation rules for primitive types, enumerations, and cardinality.

## Cardinality Validations

### CardinalityLowerIsGreaterThanOrEqualToZero

**Type:** Constraint (Error)

**Context:** `ESM!Cardinality`

**Description:** The lower bound of cardinality must be >= 0.

```evl
constraint CardinalityLowerIsGreaterThanOrEqualToZero {
    check: self.lower >= 0
    message: "Lower attribute of: " + self.name + " must be greater than or equal to zero"
}
```

**Valid Examples:**
- `0..1` (optional single)
- `1..1` (required single)
- `0..*` (optional many)
- `1..*` (required many)

**Invalid Examples:**
- `-1..1` (negative lower bound)

---

### LowerMustBeLessOrEqualToUpper

**Type:** Constraint (Error)

**Context:** `ESM!Cardinality`

**Description:** The lower bound must be less than or equal to the upper bound. Note: -1 represents unbounded (*).

```evl
constraint LowerMustBeLessOrEqualToUpper {
    check: self.upper == -1 or self.lower <= self.upper
    message: "Lower (" + self.lower + ") must be less or equal to upper (" + self.upper + ")"
}
```

**Valid Examples:**
- `0..1` (lower=0, upper=1)
- `1..5` (lower=1, upper=5)
- `0..*` (lower=0, upper=-1)

**Invalid Examples:**
- `5..1` (lower > upper)

---

### CardinalityUpperIsAtLeastOne

**Type:** Constraint (Error)

**Context:** `ESM!Cardinality`

**Description:** The upper bound must be at least 1, or -1 (unbounded).

```evl
constraint CardinalityUpperIsAtLeastOne {
    check: self.upper > 0 or self.upper == -1
    message: "Invalid upper attribute: " + self.upper
}
```

**Valid Values:**
- `1` (single)
- `5` (fixed multiple)
- `-1` (unbounded/many)

**Invalid Values:**
- `0` (upper cannot be zero)
- `-2` (only -1 allowed for negative)

---

## EnumerationType Validations

### EnumerationContainsAtLeastTwoMembers

**Type:** Critique (Warning)

**Context:** `ESM!EnumerationType`

**Guard:** `satisfies("NamedElementHasContainer")`

**Description:** Enumerations should have at least 2 members.

```evl
critique EnumerationContainsAtLeastTwoMembers {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.members.size() > 1
    message: "Enum " + self.name + " shall have more than one members"
}
```

**Rationale:** An enumeration with only one member is essentially a constant, not a true enumeration.

---

## EnumerationMember Validations

### EnumerationMemberValueIsUnique

**Type:** Constraint (Error)

**Context:** `ESM!EnumerationMember`

**Guard:** `satisfies("NamedElementHasContainer")`

**Description:** Enumeration member ordinal values must be unique within the enumeration.

```evl
constraint EnumerationMemberValueIsUnique {
    guard: self.satisfies("NamedElementHasContainer")
    check: not self.eContainer.members.excluding(self).exists(m | m.ordinal == self.ordinal)
    message: "Enum member numbers of enum type '" + self.eContainer.name + "' are not unique, conflicting ordinal number: " + self.ordinal
}
```

**Valid Example:**
```
enum Status {
  PENDING = 0
  ACTIVE = 1
  COMPLETED = 2
}
```

**Invalid Example:**
```
enum Status {
  PENDING = 0
  ACTIVE = 1
  COMPLETED = 1  // Duplicate ordinal
}
```

---

## NumericType Validations

### ScaleIsLowerThanPrecision

**Type:** Constraint (Error)

**Context:** `ESM!NumericType`

**Guard:** `satisfies("NamedElementHasContainer")`

**Description:** The scale (number of decimal places) must be less than the precision (total number of digits).

```evl
constraint ScaleIsLowerThanPrecision {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.precision > self.scale
    message: "Scale (" + self.scale + ") of type '" + self.name + "' must be less than precision (" + self.precision + ")"
}
```

**Valid Examples:**
- precision=10, scale=2 (8 digits before decimal, 2 after: 99999999.99)
- precision=5, scale=0 (integer up to 99999)

**Invalid Examples:**
- precision=2, scale=5 (scale cannot exceed precision)
- precision=5, scale=5 (scale must be strictly less)

---

### ValidScale

**Type:** Constraint (Error)

**Context:** `ESM!NumericType`

**Guard:** `satisfies("NamedElementHasContainer")`

**Description:** The scale must be at least 0 (no negative scale).

```evl
constraint ValidScale {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.scale >= 0
    message: "Scale (" + self.scale + ") of type '" + self.name + "' must be at least 0"
}
```

---

## StringType Validations

### ValidMaxLength

**Type:** Constraint (Error)

**Context:** `ESM!StringType`

**Guard:** `satisfies("NamedElementHasContainer")`

**Description:** The maxLength must be greater than 0.

```evl
constraint ValidMaxLength {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.maxLength > 0
    message: "MaxLength must be greater than 0: " + self.name
}
```

---

### MaxLengthIsNotTooLarge

**Type:** Critique (Warning)

**Context:** `ESM!StringType`

**Guard:** `satisfies("NamedElementHasContainer")`

**Description:** The maxLength is recommended to be <= 4000 for database compatibility.

```evl
critique MaxLengthIsNotTooLarge {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.maxLength <= 4000
    message: "MaxLength is recommended to be less than/equals to 4000: " + self.name
}
```

**Rationale:** Many databases have performance limitations or different storage strategies for strings exceeding 4000 characters.

---

### ValidRegex

**Type:** Constraint (Error)

**Context:** `ESM!StringType`

**Guard:** `satisfies("NamedElementHasContainer") and regExp is defined`

**Description:** If a regular expression pattern is specified, it must be a valid regex.

```evl
constraint ValidRegex {
    guard: self.satisfies("NamedElementHasContainer") and self.regExp.isDefined()
    check: esmUtils.isRegex(self.regExp)
    message: "Invalid regular expression of " + self.name
}
```

---

## TimestampType Validations

### TimeStampBaseUnitIsValid

**Type:** Constraint (Error)

**Context:** `ESM!TimestampType`

**Guard:** `satisfies("NamedElementHasContainer")`

**Description:** Timestamp base units can only be temporal units from microsecond to day.

```evl
constraint TimeStampBaseUnitIsValid {
    guard: self.satisfies("NamedElementHasContainer")
    check:  (self.baseUnit == ESM!DurationType#microsecond) or
            (self.baseUnit == ESM!DurationType#nanosecond) or
            (self.baseUnit == ESM!DurationType#millisecond) or
            (self.baseUnit == ESM!DurationType#second) or
            (self.baseUnit == ESM!DurationType#minute) or
            (self.baseUnit == ESM!DurationType#hour) or
            (self.baseUnit == ESM!DurationType#day) 
    message: "Base unit of timestamp type: " + self.name + " is invalid."
}
```

**Valid Base Units:**
- `nanosecond`
- `microsecond`
- `millisecond`
- `second`
- `minute`
- `hour`
- `day`

---

## TimeType Validations

### TimeBaseUnitIsValid

**Type:** Constraint (Error)

**Context:** `ESM!TimeType`

**Guard:** `satisfies("NamedElementHasContainer")`

**Description:** Time base units can only be temporal units from nanosecond to second.

```evl
constraint TimeBaseUnitIsValid {
    guard: self.satisfies("NamedElementHasContainer")
    check:  (self.baseUnit == ESM!DurationType#microsecond) or
            (self.baseUnit == ESM!DurationType#nanosecond) or
            (self.baseUnit == ESM!DurationType#millisecond) or
            (self.baseUnit == ESM!DurationType#second)
    message: "Base unit of time type: " + self.name + " is invalid."
}
```

**Valid Base Units:**
- `nanosecond`
- `microsecond`
- `millisecond`
- `second`

**Invalid Base Units for Time:**
- `minute` (too coarse for time of day)
- `hour` (too coarse for time of day)
- `day` (not applicable for time of day)

---

## Type Summary Table

| Type | Key Validations |
|------|-----------------|
| **Cardinality** | lower >= 0, lower <= upper, upper >= 1 or -1 |
| **EnumerationType** | >= 2 members recommended |
| **EnumerationMember** | Unique ordinal values |
| **NumericType** | precision > scale, scale >= 0 |
| **StringType** | maxLength > 0, <= 4000 recommended, valid regex |
| **TimestampType** | Base unit from nanosecond to day |
| **TimeType** | Base unit from nanosecond to second |
