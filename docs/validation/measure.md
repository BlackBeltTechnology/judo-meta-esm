# Measure Validations

This document describes all validation rules for measurement-related elements in the ESM metamodel, including measures, units, duration units, and measured types.

## Table of Contents

- [Overview](#overview)
- [Measure Validations](#measure-validations)
- [Unit Validations](#unit-validations)
- [DurationUnit Validations](#durationunit-validations)
- [MeasuredType Validations](#measuredtype-validations)

---

## Overview

The measurement system in ESM provides a way to define physical quantities with their units of measurement. This enables type-safe handling of measured values and automatic unit conversions.

### Key Concepts

- **Measure**: A physical quantity that can be measured (e.g., Length, Mass, Time)
- **Unit**: A specific unit of measurement within a measure (e.g., meter, kilogram, second)
- **Base Unit**: The reference unit for a measure where `rateDividend == rateDivisor`
- **DurationUnit**: A specialized unit for time durations with predefined temporal types
- **MeasuredType**: A numeric type associated with a specific unit of measurement

### Measure Architecture

```
Measure (e.g., "Length")
├── symbol: "L"
├── terms: [] (or derived from other measures)
└── units:
    ├── Unit "meter" (symbol: "m", rateDividend: 1, rateDivisor: 1)  [base unit]
    ├── Unit "kilometer" (symbol: "km", rateDividend: 1000, rateDivisor: 1)
    └── Unit "centimeter" (symbol: "cm", rateDividend: 1, rateDivisor: 100)
```

---

## Measure Validations

**Source**: `model/src/main/epsilon/validations/measure/measure.evl`

### NoCircularReferencesOfMeasureWithTerms

**Type**: Constraint (Error)

**Purpose**: Prevents recursive definitions in derived measures that would cause infinite loops during calculation.

**Guard**: Only applies when measure has terms defined (`not self.terms.isEmpty()`)

**Rule**: A derived measure cannot reference itself directly or indirectly through its term definitions.

**EVL Code**:
```evl
constraint NoCircularReferencesOfMeasureWithTerms {
    guard: not self.terms.isEmpty()
    check: not esmUtils.getAllTermMeasures(self).contains(self)
    message: "Derived measure definition " + self.name + " is recursive"
}
```

**Valid Example**:
```
// Velocity = Length / Time (valid derived measure)
Measure Velocity {
    terms: [Length^1, Time^-1]
}
```

**Invalid Example**:
```
// Measure that references itself through terms
Measure Invalid {
    terms: [Invalid^1, Time^-1]  // ERROR: Recursive definition
}
```

---

### BaseUnitShouldBeDefined

**Type**: Critique (Warning)

**Purpose**: Recommends defining a base unit for proper unit conversions and calculations.

**Rule**: Every measure should have at least one unit where `rateDividend == rateDivisor`, which serves as the base unit for conversions.

**EVL Code**:
```evl
critique BaseUnitShouldBeDefined {
    check: self.units.exists(u | u.rateDividend == u.rateDivisor)
    message: "No base unit is defined for measure: " + self.name
}
```

**Why Base Units Matter**:
- Base units have a conversion ratio of 1:1
- All other units are defined relative to the base unit
- Enables consistent conversions between units

**Valid Example**:
```
Measure Length {
    units: [
        Unit "meter" { rateDividend: 1, rateDivisor: 1 }    // Base unit
        Unit "kilometer" { rateDividend: 1000, rateDivisor: 1 }
    ]
}
```

**Warning Case**:
```
Measure Length {
    units: [
        Unit "kilometer" { rateDividend: 1000, rateDivisor: 1 }
        Unit "mile" { rateDividend: 1609, rateDivisor: 1 }
    ]
    // WARNING: No base unit (no unit with 1:1 ratio)
}
```

---

### MeasureNameIsUnique

**Type**: Critique (Warning)

**Purpose**: Ensures measure names are unique across the model for clarity and to avoid confusion.

**Rule**: No two measures should have the same name (case-insensitive comparison).

**EVL Code**:
```evl
critique MeasureNameIsUnique {
    check: not ESM!Measure.all.excluding(self).exists(m | m.name.toLowerCase() == self.name.toLowerCase())
    message: "There are two or more measures of the same name: " + self.name
}
```

**Valid Example**:
```
Measure Length { ... }
Measure Mass { ... }
Measure Time { ... }
```

**Warning Case**:
```
Measure Length { ... }
Measure length { ... }  // WARNING: Same name as "Length" (case-insensitive)
```

---

### MeasureSymbolIsUnique

**Type**: Constraint (Error)

**Purpose**: Enforces unique symbols across all measures to prevent ambiguity in expressions.

**Guard**: Only applies when symbol is defined (`self.symbol.isDefined()`)

**Rule**: If a measure has a symbol, it must be unique across all measures.

**EVL Code**:
```evl
constraint MeasureSymbolIsUnique {
    guard: self.symbol.isDefined()
    check: not ESM!Measure.all.excluding(self).exists(m | m.symbol == self.symbol)
    message: "Measure symbol is not unique: " + self.symbol + " (measure: " + self.name + ")"
}
```

**Valid Example**:
```
Measure Length { symbol: "L" }
Measure Mass { symbol: "M" }
Measure Time { symbol: "T" }
```

**Invalid Example**:
```
Measure Length { symbol: "L" }
Measure Luminosity { symbol: "L" }  // ERROR: Symbol "L" already used
```

---

## Unit Validations

**Source**: `model/src/main/epsilon/validations/measure/unit.evl`

### UnitNameIsUnique

**Type**: Critique (Warning)

**Purpose**: Ensures unit names don't conflict with other unit names or symbols globally.

**Rule**: A unit name should not match:
- Another unit's name (case-insensitive)
- Another unit's symbol (case-insensitive)

**EVL Code**:
```evl
critique UnitNameIsUnique {
    check: not ESM!Unit.all.excluding(self)
                .exists(u | u.name.toLowerCase() == self.name.toLowerCase() 
                       or (u.symbol.isDefined() and u.symbol.toLowerCase() == self.name.toLowerCase()))
    message: "There are two or more units of the same name: " + self.name
}
```

**Valid Example**:
```
Unit meter { symbol: "m" }
Unit kilogram { symbol: "kg" }
```

**Warning Case**:
```
Unit meter { symbol: "m" }
Unit m { ... }  // WARNING: Name "m" conflicts with meter's symbol
```

---

### UnitSymbolIsUnique

**Type**: Critique (Warning)

**Purpose**: Ensures unit symbols are globally unique for unambiguous unit references.

**Guard**: Only applies when:
- Symbol is defined (`self.symbol.isDefined()`)
- Unit satisfies `UnitSymbolIsUniqueInMeasure` constraint

**Rule**: A unit's symbol should not match:
- Another unit's name (case-insensitive)
- Another unit's symbol (exact match)

**EVL Code**:
```evl
critique UnitSymbolIsUnique {
    guard: self.symbol.isDefined() and self.satisfies("UnitSymbolIsUniqueInMeasure")
    check: not ESM!Unit.all.excluding(self)
                .exists(u | u.name.toLowerCase() == self.symbol.toLowerCase() 
                       or (u.symbol.isDefined() and u.symbol == self.symbol))
    message: "There are two or more units that have the same symbol: " + self.symbol
}
```

---

### UnitSymbolIsUniqueInMeasure

**Type**: Constraint (Error)

**Purpose**: Enforces that unit symbols are unique within their containing measure.

**Guard**: Only applies when:
- Symbol is defined (`self.symbol.isDefined()`)
- Unit has a container (`self.satisfies("NamedElementHasContainer")`)

**Rule**: Within a single measure, no two units can have the same symbol.

**EVL Code**:
```evl
constraint UnitSymbolIsUniqueInMeasure {
    guard: self.symbol.isDefined() and self.satisfies("NamedElementHasContainer")
    check: not self.eContainer.units.excluding(self).exists(u | u.symbol.isDefined() and u.symbol == self.symbol)
    message: "Unit symbol: " + self.symbol + " of unit: " + self.name + " of measure: " + self.eContainer.name + " is not unique"
}
```

**Valid Example**:
```
Measure Length {
    units: [
        Unit "meter" { symbol: "m" }
        Unit "kilometer" { symbol: "km" }
    ]
}
```

**Invalid Example**:
```
Measure Length {
    units: [
        Unit "meter" { symbol: "m" }
        Unit "mile" { symbol: "m" }  // ERROR: Symbol "m" already used in this measure
    ]
}
```

---

## DurationUnit Validations

**Source**: `model/src/main/epsilon/validations/measure/durationUnit.evl`

DurationUnit is a specialized unit type for time durations with predefined temporal types. These validations ensure that conversion rates between different time units are mathematically correct.

### Duration Types Hierarchy

```
nanosecond → microsecond → millisecond → second → minute → hour → day → week
     ×1000       ×1000         ×1000      ×60     ×60     ×24    ×7
```

### Conversion Rate Requirements

| From Unit    | To nanosecond | To microsecond | To millisecond | To second | To minute | To hour | To day |
|-------------|---------------|----------------|----------------|-----------|-----------|---------|--------|
| microsecond | ×1,000        | -              | -              | -         | -         | -       | -      |
| millisecond | ×1,000,000    | ×1,000         | -              | -         | -         | -       | -      |
| second      | ×1,000,000,000| ×1,000,000     | ×1,000         | -         | -         | -       | -      |
| minute      | ×60B          | ×60M           | ×60,000        | ×60       | -         | -       | -      |
| hour        | ×3.6T         | ×360M          | ×3,600,000     | ×3,600    | ×60       | -       | -      |
| day         | ×86.4T        | ×86.4B         | ×86,400,000    | ×86,400   | ×1,440    | ×24     | -      |
| week        | ×604.8T       | ×604.8B        | ×604,800,000   | ×604,800  | ×10,080   | ×168    | ×7     |

### MicrosecondRateIsValid

**Type**: Constraint (Error)

**Guard**: `self.unitType = ESM!DurationType#microsecond`

**Rule**: Rate to nanosecond must be exactly 1,000.

**EVL Code**:
```evl
constraint MicrosecondRateIsValid {
    guard: self.unitType = ESM!DurationType#microsecond
    check {
        var rateToNanosecond = esmUtils.getRate(self, ESM!DurationType#nanosecond);
        return not rateToNanosecond.isPresent() or rateToNanosecond.get().dividend == rateToNanosecond.get().divisor * 1000.0;
    }
    message: "Rate of microsecond (" + self.name + ") temporal measure unit is invalid"
}
```

---

### MillisecondRateIsValid

**Type**: Constraint (Error)

**Guard**: `self.unitType = ESM!DurationType#millisecond`

**Rule**: 
- Rate to nanosecond must be exactly 1,000,000
- Rate to microsecond must be exactly 1,000

---

### SecondRateIsValid

**Type**: Constraint (Error)

**Guard**: `self.unitType = ESM!DurationType#second`

**Rule**: 
- Rate to nanosecond: 1,000,000,000
- Rate to microsecond: 1,000,000
- Rate to millisecond: 1,000

---

### MinuteRateIsValid

**Type**: Constraint (Error)

**Guard**: `self.unitType = ESM!DurationType#minute`

**Rule**: 
- Rate to nanosecond: 60,000,000,000
- Rate to microsecond: 60,000,000
- Rate to millisecond: 60,000
- Rate to second: 60

---

### HourRateIsValid

**Type**: Constraint (Error)

**Guard**: `self.unitType = ESM!DurationType#hour`

**Rule**: 
- Rate to nanosecond: 3,600,000,000,000
- Rate to microsecond: 3,600,000,000
- Rate to millisecond: 3,600,000
- Rate to second: 3,600
- Rate to minute: 60

---

### DayRateIsValid

**Type**: Constraint (Error)

**Guard**: `self.unitType = ESM!DurationType#day`

**Rule**: 
- Rate to nanosecond: 86,400,000,000,000
- Rate to microsecond: 86,400,000,000
- Rate to millisecond: 86,400,000
- Rate to second: 86,400
- Rate to minute: 1,440
- Rate to hour: 24

---

### WeekRateIsValid

**Type**: Constraint (Error)

**Guard**: `self.unitType = ESM!DurationType#week`

**Rule**: 
- Rate to nanosecond: 604,800,000,000,000
- Rate to microsecond: 604,800,000,000
- Rate to millisecond: 604,800,000
- Rate to second: 604,800
- Rate to minute: 10,080
- Rate to hour: 168
- Rate to day: 7

**EVL Code** (full example):
```evl
constraint WeekRateIsValid {
    guard: self.unitType = ESM!DurationType#week
    check {
        var rateToNanosecond = esmUtils.getRate(self, ESM!DurationType#nanosecond);
        var rateToMicrosecond = esmUtils.getRate(self, ESM!DurationType#microsecond);
        var rateToMillisecond = esmUtils.getRate(self, ESM!DurationType#millisecond);
        var rateToSecond = esmUtils.getRate(self, ESM!DurationType#second);
        var rateToMinute = esmUtils.getRate(self, ESM!DurationType#minute);
        var rateToHour = esmUtils.getRate(self, ESM!DurationType#hour);
        var rateToDay = esmUtils.getRate(self, ESM!DurationType#day);
        return (not rateToNanosecond.isPresent() or rateToNanosecond.get().dividend == rateToNanosecond.get().divisor * 604800000000000.0) and
               (not rateToMicrosecond.isPresent() or rateToMicrosecond.get().dividend == rateToMicrosecond.get().divisor * 604800000000.0) and
               (not rateToMillisecond.isPresent() or rateToMillisecond.get().dividend == rateToMillisecond.get().divisor * 604800000.0) and
               (not rateToSecond.isPresent() or rateToSecond.get().dividend == rateToSecond.get().divisor * 604800.0) and 
               (not rateToMinute.isPresent() or rateToMinute.get().dividend == rateToMinute.get().divisor * 10080.0) and
               (not rateToHour.isPresent() or rateToHour.get().dividend == rateToHour.get().divisor * 168.0) and
               (not rateToDay.isPresent() or rateToDay.get().dividend == rateToDay.get().divisor * 7.0);
    }
    message: "Rate of week (" + self.name + ") temporal measure unit is invalid"
}
```

### Rate Validation Pattern

The rate validations follow a common pattern:
1. Each constraint guards on a specific `DurationType`
2. Uses `esmUtils.getRate()` to find conversion rates to smaller units
3. If a rate is present, validates it matches the expected mathematical relationship
4. Rate formula: `dividend == divisor * expectedMultiplier`

**Valid Duration Measure Example**:
```
Measure Duration {
    units: [
        DurationUnit "second" { unitType: second, rateDividend: 1, rateDivisor: 1 }
        DurationUnit "millisecond" { unitType: millisecond, rateDividend: 1, rateDivisor: 1000 }
        DurationUnit "minute" { unitType: minute, rateDividend: 60, rateDivisor: 1 }
    ]
}
```

---

## MeasuredType Validations

**Source**: `model/src/main/epsilon/validations/measure/measuredType.evl`

### ValidScale

**Type**: Constraint (Error)

**Purpose**: Ensures that measured types have a valid scale for decimal precision.

**Guard**: Element has a container (`self.satisfies("NamedElementHasContainer")`)

**Rule**: Scale must be greater than 0.

**EVL Code**:
```evl
constraint ValidScale {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.scale > 0
    message: "Scale (" + self.scale + ") of measured type '" + self.name + "' must be greater than 0."
}
```

**Valid Example**:
```
MeasuredType Weight {
    unit: kilogram
    scale: 2  // Valid: 2 decimal places
}
```

**Invalid Example**:
```
MeasuredType Weight {
    unit: kilogram
    scale: 0  // ERROR: Scale must be > 0
}
```

---

## Summary

### Constraint Summary Table

| Element | Constraint Name | Type | Description |
|---------|----------------|------|-------------|
| Measure | NoCircularReferencesOfMeasureWithTerms | Error | Prevents recursive measure definitions |
| Measure | BaseUnitShouldBeDefined | Warning | Recommends defining a base unit |
| Measure | MeasureNameIsUnique | Warning | Ensures unique measure names |
| Measure | MeasureSymbolIsUnique | Error | Ensures unique measure symbols |
| Unit | UnitNameIsUnique | Warning | Ensures unit names don't conflict |
| Unit | UnitSymbolIsUnique | Warning | Ensures unit symbols are globally unique |
| Unit | UnitSymbolIsUniqueInMeasure | Error | Ensures unit symbols unique within measure |
| DurationUnit | MicrosecondRateIsValid | Error | Validates microsecond conversion rates |
| DurationUnit | MillisecondRateIsValid | Error | Validates millisecond conversion rates |
| DurationUnit | SecondRateIsValid | Error | Validates second conversion rates |
| DurationUnit | MinuteRateIsValid | Error | Validates minute conversion rates |
| DurationUnit | HourRateIsValid | Error | Validates hour conversion rates |
| DurationUnit | DayRateIsValid | Error | Validates day conversion rates |
| DurationUnit | WeekRateIsValid | Error | Validates week conversion rates |
| MeasuredType | ValidScale | Error | Ensures scale is positive |

### Helper Methods Used

- `esmUtils.getAllTermMeasures(measure)` - Returns all measures referenced in term definitions
- `esmUtils.getRate(unit, durationType)` - Returns the conversion rate between duration units
