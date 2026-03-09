# Measure Validation Reference

> Source: [JUDO Meta ESM](https://github.com/BlackBeltTechnology/judo-meta-esm)

## Overview

Measure validations ensure proper configuration of measurement-related elements including measures, units, duration units, and measured types. These rules enforce unit conversion accuracy, uniqueness constraints, and mathematical correctness.

**Key Concepts:**
- **Measure**: A physical quantity (e.g., Length, Mass, Time)
- **Unit**: A specific unit of measurement (e.g., meter, kilogram, second)
- **Base Unit**: Reference unit where `rateDividend == rateDivisor`
- **DurationUnit**: Specialized unit for time with predefined temporal types
- **MeasuredType**: Numeric type with associated unit

## Measure Architecture

```
Measure (e.g., "Length")
├── symbol: "L"
├── terms: [] (or derived from other measures)
└── units:
    ├── Unit "meter" (symbol: "m", rate: 1:1)     [base unit]
    ├── Unit "kilometer" (symbol: "km", rate: 1000:1)
    └── Unit "centimeter" (symbol: "cm", rate: 1:100)
```

## Measure Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `NoCircularReferencesOfMeasureWithTerms` | Error | Prevents recursive measure definitions |
| `BaseUnitShouldBeDefined` | Warning | Should have base unit (1:1 ratio) |
| `MeasureNameIsUnique` | Warning | Names should be globally unique |
| `MeasureSymbolIsUnique` | Error | Symbols must be unique |

### NoCircularReferencesOfMeasureWithTerms

**Context:** `ESM!Measure`  
**Guard:** Measure has terms defined

Derived measures cannot reference themselves directly or indirectly.

```evl
constraint NoCircularReferencesOfMeasureWithTerms {
    guard: not self.terms.isEmpty()
    check: not esmUtils.getAllTermMeasures(self).contains(self)
    message: "Recursive measure definition: " + self.name
}
```

**Valid:**
```
// Velocity = Length / Time
Measure Velocity {
    terms: [Length^1, Time^-1]
}
```

**Invalid:**
```
Measure Invalid {
    terms: [Invalid^1, Time^-1]  // Recursive!
}
```

---

### BaseUnitShouldBeDefined

**Context:** `ESM!Measure`  
**Type:** Warning (Critique)

Every measure should have a base unit (rateDividend == rateDivisor).

```evl
critique BaseUnitShouldBeDefined {
    check: self.units.exists(u | u.rateDividend == u.rateDivisor)
    message: "No base unit defined for: " + self.name
}
```

**Valid:**
```
Measure Length {
    units: [
        Unit "meter" { rateDividend: 1, rateDivisor: 1 }    // Base unit
        Unit "kilometer" { rateDividend: 1000, rateDivisor: 1 }
    ]
}
```

---

### MeasureSymbolIsUnique

**Context:** `ESM!Measure`  
**Guard:** Symbol is defined

Measure symbols must be unique across all measures.

```evl
constraint MeasureSymbolIsUnique {
    guard: self.symbol.isDefined()
    check: not ESM!Measure.all.excluding(self).exists(m | m.symbol == self.symbol)
    message: "Duplicate measure symbol: " + self.symbol
}
```

| Valid | Invalid |
|-------|---------|
| Length: "L", Mass: "M" | Length: "L", Luminosity: "L" |

---

## Unit Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `UnitNameIsUnique` | Warning | Names should not conflict globally |
| `UnitSymbolIsUnique` | Warning | Symbols should be globally unique |
| `UnitSymbolIsUniqueInMeasure` | Error | Symbols must be unique within measure |

### UnitSymbolIsUniqueInMeasure

**Context:** `ESM!Unit`  
**Guard:** Symbol is defined

Within a measure, unit symbols must be unique.

```evl
constraint UnitSymbolIsUniqueInMeasure {
    guard: self.symbol.isDefined() and self.satisfies("NamedElementHasContainer")
    check: not self.eContainer.units.excluding(self).exists(u | u.symbol == self.symbol)
    message: "Duplicate symbol in measure: " + self.symbol
}
```

**Valid:**
```
Measure Length {
    units: [
        Unit "meter" { symbol: "m" }
        Unit "kilometer" { symbol: "km" }
    ]
}
```

**Invalid:**
```
Measure Length {
    units: [
        Unit "meter" { symbol: "m" }
        Unit "mile" { symbol: "m" }  // Duplicate!
    ]
}
```

---

## DurationUnit Validations

DurationUnit is specialized for time durations with predefined temporal types and strict conversion rate requirements.

### Duration Type Hierarchy

```
nanosecond → microsecond → millisecond → second → minute → hour → day → week
     ×1000       ×1000         ×1000      ×60     ×60     ×24    ×7
```

### Conversion Rate Requirements

| Unit | To nanosecond | To microsecond | To millisecond | To second | To minute | To hour | To day |
|------|---------------|----------------|----------------|-----------|-----------|---------|--------|
| microsecond | ×1,000 | - | - | - | - | - | - |
| millisecond | ×1,000,000 | ×1,000 | - | - | - | - | - |
| second | ×1,000,000,000 | ×1,000,000 | ×1,000 | - | - | - | - |
| minute | ×60,000,000,000 | ×60,000,000 | ×60,000 | ×60 | - | - | - |
| hour | ×3.6T | ×3,600,000,000 | ×3,600,000 | ×3,600 | ×60 | - | - |
| day | ×86.4T | ×86,400,000,000 | ×86,400,000 | ×86,400 | ×1,440 | ×24 | - |
| week | ×604.8T | ×604,800,000,000 | ×604,800,000 | ×604,800 | ×10,080 | ×168 | ×7 |

### DurationUnit Constraints

| Constraint | Type | Expected Rate |
|------------|------|---------------|
| `MicrosecondRateIsValid` | Error | ×1,000 to nanosecond |
| `MillisecondRateIsValid` | Error | ×1,000 to microsecond |
| `SecondRateIsValid` | Error | ×1,000 to millisecond |
| `MinuteRateIsValid` | Error | ×60 to second |
| `HourRateIsValid` | Error | ×60 to minute |
| `DayRateIsValid` | Error | ×24 to hour |
| `WeekRateIsValid` | Error | ×7 to day |

```evl
constraint WeekRateIsValid {
    guard: self.unitType = ESM!DurationType#week
    check {
        var rateToDay = esmUtils.getRate(self, ESM!DurationType#day);
        return not rateToDay.isPresent() or rateToDay.get().dividend == rateToDay.get().divisor * 7.0;
    }
    message: "Invalid week rate: " + self.name
}
```

**Valid Duration Measure:**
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

| Constraint | Type | Description |
|------------|------|-------------|
| `ValidScale` | Error | Scale must be > 0 |

### ValidScale

**Context:** `ESM!MeasuredType`

Scale must be greater than 0 for decimal precision.

```evl
constraint ValidScale {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.scale > 0
    message: "Scale must be > 0: " + self.name
}
```

**Valid:**
```
MeasuredType Weight {
    unit: kilogram
    scale: 2  // 2 decimal places
}
```

**Invalid:**
```
MeasuredType Weight {
    unit: kilogram
    scale: 0  // Error!
}
```

---

## Summary Table

| Element | Constraint | Type | Description |
|---------|------------|------|-------------|
| Measure | NoCircularReferencesOfMeasureWithTerms | Error | No recursive definitions |
| Measure | BaseUnitShouldBeDefined | Warning | Should have 1:1 ratio unit |
| Measure | MeasureNameIsUnique | Warning | Unique names globally |
| Measure | MeasureSymbolIsUnique | Error | Unique symbols |
| Unit | UnitNameIsUnique | Warning | No name conflicts |
| Unit | UnitSymbolIsUnique | Warning | Unique symbols globally |
| Unit | UnitSymbolIsUniqueInMeasure | Error | Unique within measure |
| DurationUnit | *RateIsValid | Error | Valid conversion rates |
| MeasuredType | ValidScale | Error | Scale > 0 |

## Helper Methods

| Method | Description |
|--------|-------------|
| `esmUtils.getAllTermMeasures(measure)` | Get all measures in term definitions |
| `esmUtils.getRate(unit, durationType)` | Get conversion rate between duration units |

## Java Implementation Example

```java
@ValidationContext(ESM.Measure.class)
public class MeasureValidations {

    @Constraint(name = "NoCircularReferencesOfMeasureWithTerms",
                message = "Recursive measure definition: {0}")
    @Guard("hasTerms")
    public boolean noCircularReferences(Measure self, ValidationContext ctx) {
        return !EsmUtils.getAllTermMeasures(self).contains(self);
    }

    @Critique(name = "BaseUnitShouldBeDefined",
              message = "No base unit defined for: {0}")
    public boolean baseUnitShouldBeDefined(Measure self) {
        return self.getUnits().stream()
            .anyMatch(u -> u.getRateDividend() == u.getRateDivisor());
    }
}
```
