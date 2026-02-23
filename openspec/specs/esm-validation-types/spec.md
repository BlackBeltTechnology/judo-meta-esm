# esm-validation-types Specification

## Purpose
Documents the EVL constraints that enforce correctness of the ESM type system — cardinality bounds, numeric precision/scale, string constraints, temporal base units, and enumeration rules.

## Implementation
Rules are in `model/src/main/epsilon/validations/type/`.

## Constraint Catalog

### File: `cardinality.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `CardinalityLowerIsGreaterThanOrEqualToZero` | Cardinality | error | `lower >= 0` | Lower bound must be non-negative |
| `LowerMustBeLessOrEqualToUpper` | Cardinality | error | `lower <= upper` (when upper != -1) | Lower bound must not exceed upper bound |
| `CardinalityUpperIsAtLeastOne` | Cardinality | error | `upper > 0` or `upper == -1` (unbounded) | Upper bound must be positive or unbounded |

### File: `numeric.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `ValidScale` | NumericType | error | `scale >= 0` | Scale must be non-negative |
| `ScaleIsLowerThanPrecision` | NumericType | error | `scale < precision` | Scale must be less than precision |

### File: `string.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `ValidMaxLength` | StringType | error | `maxLength > 0` | MaxLength must be positive |
| `MaxLengthIsNotTooLarge` | StringType | warning | `maxLength <= 4000` | MaxLength recommended to be at most 4000 |
| `ValidRegex` | StringType | error | `regExp` is a valid Java regex | Regular expression must be valid |

### File: `timestamp.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `TimeStampBaseUnitIsValid` | TimestampType | error | `baseUnit` is between microsecond and day | Base unit must be a valid temporal unit |

### File: `time.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `TimeBaseUnitIsValid` | TimeType | error | `baseUnit` is between microsecond and second | Base unit must be a valid temporal unit (finer than minute) |

### File: `enumerationType.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `EnumerationContainsAtLeastTwoMembers` | EnumerationType | warning | `members.size() > 1` | Enumerations should have more than one member |

### File: `enumerationMember.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `EnumerationMemberValueIsUnique` | EnumerationMember | error | Ordinal is unique within the parent EnumerationType | Ordinal values must be unique within enumeration |

## Summary

| Package | Errors | Warnings | Total |
|---------|--------|----------|-------|
| Cardinality | 3 | 0 | 3 |
| Numeric | 2 | 0 | 2 |
| String | 2 | 1 | 3 |
| Timestamp | 1 | 0 | 1 |
| Time | 1 | 0 | 1 |
| EnumerationType | 0 | 1 | 1 |
| EnumerationMember | 1 | 0 | 1 |
| **Total** | **10** | **2** | **12** |
