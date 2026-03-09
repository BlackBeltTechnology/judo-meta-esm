# Type Validation Reference

> Source: [JUDO Meta ESM](https://github.com/BlackBeltTechnology/judo-meta-esm)

## Overview

Type validations ensure proper configuration of primitive types, enumerations, and cardinality constraints. These rules enforce numeric precision, string length limits, temporal unit compatibility, and enumeration member uniqueness.

**Key Concepts:**
- Cardinality defines lower and upper bounds for multiplicity
- Numeric types have precision (total digits) and scale (decimal places)
- String types can have length limits and regex patterns
- Temporal types (Time, Timestamp) have base unit requirements

## Cardinality Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `CardinalityLowerIsGreaterThanOrEqualToZero` | Error | Lower bound >= 0 |
| `LowerMustBeLessOrEqualToUpper` | Error | Lower <= upper (or upper = -1) |
| `CardinalityUpperIsAtLeastOne` | Error | Upper >= 1 or -1 (unbounded) |

### CardinalityLowerIsGreaterThanOrEqualToZero

**Context:** `ESM!Cardinality`

Lower bound of cardinality must be >= 0.

```evl
constraint CardinalityLowerIsGreaterThanOrEqualToZero {
    check: self.lower >= 0
    message: "Lower must be >= 0: " + self.lower
}
```

| Valid | Invalid |
|-------|---------|
| `0..1` | `-1..1` |
| `1..*` | `-2..*` |

---

### LowerMustBeLessOrEqualToUpper

**Context:** `ESM!Cardinality`

Lower bound must be <= upper bound. Note: -1 represents unbounded (*).

```evl
constraint LowerMustBeLessOrEqualToUpper {
    check: self.upper == -1 or self.lower <= self.upper
    message: "Lower (" + self.lower + ") must be <= upper (" + self.upper + ")"
}
```

| Valid | Invalid |
|-------|---------|
| `0..1` | `5..1` |
| `1..5` | `3..2` |
| `0..*` | - |

---

### CardinalityUpperIsAtLeastOne

**Context:** `ESM!Cardinality`

Upper bound must be >= 1, or -1 (unbounded).

```evl
constraint CardinalityUpperIsAtLeastOne {
    check: self.upper > 0 or self.upper == -1
    message: "Invalid upper: " + self.upper
}
```

| Valid | Invalid |
|-------|---------|
| `1` | `0` |
| `5` | `-2` |
| `-1` (unbounded) | - |

---

## EnumerationType Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `EnumerationContainsAtLeastTwoMembers` | Warning | Should have >= 2 members |

### EnumerationContainsAtLeastTwoMembers

**Context:** `ESM!EnumerationType`  
**Type:** Warning (Critique)

Enumerations should have at least 2 members.

```evl
critique EnumerationContainsAtLeastTwoMembers {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.members.size() > 1
    message: "Enum should have > 1 members: " + self.name
}
```

**Rationale:** Single-member enums are essentially constants.

---

## EnumerationMember Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `EnumerationMemberValueIsUnique` | Error | Ordinal values must be unique |

### EnumerationMemberValueIsUnique

**Context:** `ESM!EnumerationMember`

Enumeration member ordinal values must be unique within the enumeration.

```evl
constraint EnumerationMemberValueIsUnique {
    guard: self.satisfies("NamedElementHasContainer")
    check: not self.eContainer.members.excluding(self).exists(m | m.ordinal == self.ordinal)
    message: "Duplicate ordinal " + self.ordinal + " in enum " + self.eContainer.name
}
```

**Valid:**
```
enum Status {
  PENDING = 0
  ACTIVE = 1
  COMPLETED = 2
}
```

**Invalid:**
```
enum Status {
  PENDING = 0
  ACTIVE = 1
  COMPLETED = 1  // Duplicate ordinal
}
```

---

## NumericType Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `ScaleIsLowerThanPrecision` | Error | precision > scale |
| `ValidScale` | Error | scale >= 0 |

### ScaleIsLowerThanPrecision

**Context:** `ESM!NumericType`

Scale (decimal places) must be less than precision (total digits).

```evl
constraint ScaleIsLowerThanPrecision {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.precision > self.scale
    message: "Scale (" + self.scale + ") must be < precision (" + self.precision + ")"
}
```

| Precision | Scale | Example Value | Valid |
|-----------|-------|---------------|-------|
| 10 | 2 | 99999999.99 | Yes |
| 5 | 0 | 99999 | Yes |
| 2 | 5 | - | No |
| 5 | 5 | - | No |

---

### ValidScale

**Context:** `ESM!NumericType`

Scale must be >= 0.

```evl
constraint ValidScale {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.scale >= 0
    message: "Scale must be >= 0: " + self.scale
}
```

---

## StringType Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `ValidMaxLength` | Error | maxLength > 0 |
| `MaxLengthIsNotTooLarge` | Warning | maxLength <= 4000 recommended |
| `ValidRegex` | Error | regExp must be valid pattern |

### ValidMaxLength

**Context:** `ESM!StringType`

MaxLength must be > 0.

```evl
constraint ValidMaxLength {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.maxLength > 0
    message: "MaxLength must be > 0: " + self.name
}
```

---

### MaxLengthIsNotTooLarge

**Context:** `ESM!StringType`  
**Type:** Warning (Critique)

MaxLength is recommended to be <= 4000 for database compatibility.

```evl
critique MaxLengthIsNotTooLarge {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.maxLength <= 4000
    message: "MaxLength recommended <= 4000: " + self.name
}
```

**Rationale:** Many databases have performance limitations for strings > 4000 characters.

---

### ValidRegex

**Context:** `ESM!StringType`  
**Guard:** regExp is defined

If a regex pattern is specified, it must be valid.

```evl
constraint ValidRegex {
    guard: self.satisfies("NamedElementHasContainer") and self.regExp.isDefined()
    check: esmUtils.isRegex(self.regExp)
    message: "Invalid regex: " + self.name
}
```

---

## TimestampType Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `TimeStampBaseUnitIsValid` | Error | Base unit from nanosecond to day |

### TimeStampBaseUnitIsValid

**Context:** `ESM!TimestampType`

Timestamp base units can only be temporal units from nanosecond to day.

```evl
constraint TimeStampBaseUnitIsValid {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.baseUnit in [nanosecond, microsecond, millisecond, second, minute, hour, day]
    message: "Invalid base unit for timestamp: " + self.name
}
```

| Valid Base Units | Invalid |
|------------------|---------|
| `nanosecond` | `week` |
| `microsecond` | `month` |
| `millisecond` | `year` |
| `second` | - |
| `minute` | - |
| `hour` | - |
| `day` | - |

---

## TimeType Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `TimeBaseUnitIsValid` | Error | Base unit from nanosecond to second |

### TimeBaseUnitIsValid

**Context:** `ESM!TimeType`

Time base units can only be temporal units from nanosecond to second.

```evl
constraint TimeBaseUnitIsValid {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.baseUnit in [nanosecond, microsecond, millisecond, second]
    message: "Invalid base unit for time: " + self.name
}
```

| Valid Base Units | Invalid |
|------------------|---------|
| `nanosecond` | `minute` |
| `microsecond` | `hour` |
| `millisecond` | `day` |
| `second` | - |

**Rationale:** Time represents time-of-day, so coarser units (minute+) are inappropriate.

---

## Type Summary

| Type | Key Constraints | Recommended |
|------|-----------------|-------------|
| **Cardinality** | lower >= 0, lower <= upper, upper >= 1 or -1 | - |
| **EnumerationType** | - | >= 2 members |
| **EnumerationMember** | Unique ordinal values | - |
| **NumericType** | precision > scale, scale >= 0 | - |
| **StringType** | maxLength > 0, valid regex | maxLength <= 4000 |
| **TimestampType** | Base unit: nanosecond to day | - |
| **TimeType** | Base unit: nanosecond to second | - |

## Java Implementation Example

```java
@ValidationContext(ESM.NumericType.class)
public class NumericTypeValidations {

    @Constraint(name = "ScaleIsLowerThanPrecision",
                message = "Scale ({1}) must be < precision ({2})")
    @Satisfies("NamedElementHasContainer")
    public boolean scaleIsLowerThanPrecision(NumericType self) {
        return self.getPrecision() > self.getScale();
    }

    @Constraint(name = "ValidScale",
                message = "Scale must be >= 0: {1}")
    @Satisfies("NamedElementHasContainer")
    public boolean validScale(NumericType self) {
        return self.getScale() >= 0;
    }
}
```
