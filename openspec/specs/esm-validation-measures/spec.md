# esm-validation-measures Specification

## Purpose
Documents the EVL constraints that enforce correctness of the measurement system — measure definitions, unit configuration, duration unit rates, and measured types.

## Implementation
Rules are in `model/src/main/epsilon/validations/measure/`.

## Constraint Catalog

### File: `measure.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `NoCircularReferencesOfMeasureWithTerms` | Measure | error | Definition terms do not form cycles | Derived measures cannot be recursive |
| `BaseUnitShouldBeDefined` | Measure | warning | At least one unit exists | Should have a base unit |
| `MeasureNameIsUnique` | Measure | warning | Name is globally unique | Measure names should be unique |
| `MeasureSymbolIsUnique` | Measure | error | Symbol is globally unique | Measure symbols must be unique |

### File: `unit.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `UnitNameIsUnique` | Unit | warning | Name is globally unique | Unit names should be unique |
| `UnitSymbolIsUnique` | Unit | warning | Symbol is globally unique | Unit symbols should be unique |
| `UnitSymbolIsUniqueInMeasure` | Unit | error | Symbol is unique within parent measure | Symbol must be unique in measure |

### File: `durationUnit.evl`

Each duration type has a rate validation ensuring the conversion rate to smaller temporal units is physically consistent.

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `MicrosecondRateIsValid` | DurationUnit (microsecond) | error | Rate to nanosecond is valid | Microsecond rate must be correct |
| `MillisecondRateIsValid` | DurationUnit (millisecond) | error | Rate to microsecond is valid | Millisecond rate must be correct |
| `SecondRateIsValid` | DurationUnit (second) | error | Rate to millisecond is valid | Second rate must be correct |
| `MinuteRateIsValid` | DurationUnit (minute) | error | Rate to second is valid | Minute rate must be correct |
| `HourRateIsValid` | DurationUnit (hour) | error | Rate to minute is valid | Hour rate must be correct |
| `DayRateIsValid` | DurationUnit (day) | error | Rate to hour is valid | Day rate must be correct |
| `WeekRateIsValid` | DurationUnit (week) | error | Rate to day is valid | Week rate must be correct |

### File: `measuredType.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `ValidScale` | MeasuredType | error | `scale > 0` | Scale must be greater than zero |

## Summary

| Area | Errors | Warnings | Total |
|------|--------|----------|-------|
| Measure | 2 | 2 | 4 |
| Unit | 1 | 2 | 3 |
| DurationUnit | 7 | 0 | 7 |
| MeasuredType | 1 | 0 | 1 |
| **Total** | **11** | **4** | **15** |
