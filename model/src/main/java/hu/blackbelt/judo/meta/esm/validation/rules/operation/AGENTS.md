# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/esm/validation/rules/operation`

| File | Purpose |
| --- | --- |
| `OperationValidations.java` | Validation constraints, critiques, and guards for ESM `Operation` elements covering abstract, instance, static, and mapped operations. Verifies implementation bodies, parameter compatibility when overriding, stateful flags, and binding definitions. |
| `ParameterValidations.java` | Validation constraints for operation `Parameter` elements. Exports rules `faultCardinalityIsValid` verifying 1..1 fault parameter bounds, and `derivedRangeHasRangeExpression`. |
