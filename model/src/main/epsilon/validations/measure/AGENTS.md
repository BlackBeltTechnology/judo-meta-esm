# AGENTS.md — `model/src/main/epsilon/validations/measure`

EVL validation rules and critiques for physical measures, conversion units, and duration units.

| File | Purpose |
| --- | --- |
| `_importMeasure.evl` | Aggregates measure validation modules by importing `measure.evl`, `unit.evl`, `durationUnit.evl`, and `measuredType.evl`. |
| `durationUnit.evl` | Validates `ESM!DurationUnit` conversion ratios across nanosecond, microsecond, millisecond, second, minute, hour, day, week, month, and year units via `esmUtils.getRate()`. |
| `measure.evl` | Validates `ESM!Measure`: checks non-recursiveness in derived measure terms, critiques base unit existence and name uniqueness, and enforces unique measure symbols. |
| `measuredType.evl` | Validates `ESM!MeasuredType`: ensures the `scale` attribute is strictly greater than 0 for contained measured types. |
| `unit.evl` | Validates `ESM!Unit`: enforces unit symbol uniqueness within the enclosing measure, and critiques global name and symbol uniqueness across all units. |
