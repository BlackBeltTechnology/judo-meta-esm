# AGENTS.md — `model/src/main/epsilon/validations/operation`

EVL validation rules and parameter constraints for ESM operations.

| File | Purpose |
| --- | --- |
| `_importOperation.evl` | Aggregates operation validations by importing `operation.evl` and `parameter.evl`. |
| `operation.evl` | Validates `ESM!Operation`: ensures abstract operations belong to abstract entity types, lack non-abstract inheritance conflicts, have no implementation bodies, and maintain compatible parameter overrides. |
| `parameter.evl` | Validates `ESM!Parameter`: enforces exact [1..1] cardinality for fault parameters and requires non-empty `rangeExpression` when input parameters have derived range types. |
