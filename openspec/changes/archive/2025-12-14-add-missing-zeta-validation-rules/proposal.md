# Change: Add Missing Validation Rules to Zeta Framework

## Why

The Java (Zeta) validation framework is at 97% parity with EVL (210 rules) but is missing 6 validation rules. This change completes the migration by implementing the remaining rules, achieving full parity between EVL and Zeta validation systems.

## What Changes

- Add `DataFeatureValidations.java` with 1 constraint
- Add `QueryFeatureValidations.java` with 1 constraint
- Add `ReferenceTypedElementValidations.java` with 2 critiques
- Add `StaticNavigationValidations.java` with 2 constraints
- Add corresponding unit tests for all 6 rules

### Rules to Implement

**Constraints (4):**
1. `InheritedNamesAndOwnAttributeNamesAreUnique` - Data feature names must not clash with inherited content
2. `QueryMustHaveInputParameter` - Query features must have an input parameter
3. `StaticNavigationGetterCannotBeEmpty` - Static navigation getter expression cannot be empty
4. `StaticNavigationTargetIsMappedTransferObejctType` - Static navigation target must be mapped transfer object type

**Critiques (2):**
1. `NoTransientRelationInCreatableAndUpdateableType` - Warns about transient relations in creatable/updateable types
2. `NoTransientAttributeInCreatableAndUpdateableType` - Warns about transient attributes in creatable/updateable types

## Impact

- Affected specs: `java-validation`
- Affected code:
  - `model/src/main/java/hu/blackbelt/judo/meta/esm/validation/rules/structure/` (new files)
  - `model-test/src/test/java/.../validation/` (new test methods)
- No breaking changes - additive only
- Achieves 100% EVL parity (210/210 rules)
