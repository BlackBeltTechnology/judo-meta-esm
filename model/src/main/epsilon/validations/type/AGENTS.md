# AGENTS.md — `model/src/main/epsilon/validations/type`

EVL validation rules and critiques for primitive, temporal, enumeration, and cardinality types.

| File | Purpose |
| --- | --- |
| `_importType.evl` | Aggregates type validation modules by importing `enumerationType.evl`, `enumerationMember.evl`, `numeric.evl`, `string.evl`, `timestamp.evl`, `time.evl`, and `cardinality.evl`. |
| `cardinality.evl` | Validates `ESM!Cardinality`: checks `lower >= 0`, `lower <= upper` (allowing unbounded upper `-1`), and `upper > 0 or upper == -1`. |
| `enumerationMember.evl` | Validates `ESM!EnumerationMember`: enforces unique `ordinal` values among members of the containing enumeration type. |
| `enumerationType.evl` | Validates `ESM!EnumerationType`: critiques enumerations with fewer than two defined members. |
| `numeric.evl` | Validates `ESM!NumericType`: enforces `precision > scale` and non-negative `scale >= 0`. |
| `string.evl` | Validates `ESM!StringType`: checks positive `maxLength > 0`, critiques `maxLength > 4000`, and verifies regular expression syntax with `esmUtils.isRegex()`. |
| `time.evl` | Validates `ESM!TimeType`: restricts `baseUnit` to microsecond, nanosecond, millisecond, or second `DurationType` values. |
| `timestamp.evl` | Validates `ESM!TimestampType`: restricts `baseUnit` to microsecond, nanosecond, millisecond, second, minute, hour, or day `DurationType` values. |
