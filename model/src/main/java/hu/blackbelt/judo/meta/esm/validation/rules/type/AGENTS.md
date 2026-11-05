# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/esm/validation/rules/type`

| File | Purpose |
| --- | --- |
| `CardinalityValidations.java` | Validation constraints checking `Cardinality` ranges. Exports rules `cardinalityLowerIsGreaterThanOrEqualToZero`, `lowerMustBeLessOrEqualToUpper`, and `cardinalityUpperIsAtLeastOne`. |
| `EnumerationMemberValidations.java` | Validation constraints for `EnumerationMember` elements. Exports rule `enumerationMemberValueIsUnique` and guard `guardEnumerationMemberValueIsUnique` ensuring member ordinals are distinct within the container enum. |
| `EnumerationTypeValidations.java` | Validation critiques for `EnumerationType`. Exports `enumerationContainsAtLeastTwoMembers` and guard `guardEnumerationContainsAtLeastTwoMembers` requiring at least two member definitions. |
| `NumericTypeValidations.java` | Validation constraints for `NumericType` specifications. Exports `scaleIsLowerThanPrecision` and `validScale`, enforcing non-negative scale values strictly less than total precision. |
| `StringTypeValidations.java` | Validation rules for `StringType` constraints. Exports `validMaxLength`, `validRegex`, and critique `maxLengthIsNotTooLarge` ensuring positive length limits and compilable regular expressions. |
| `TimeTypeValidations.java` | Validation constraints for `TimeType`. Exports rule `timeBaseUnitIsValid` ensuring duration units are restricted to microsecond, nanosecond, millisecond, or second. |
| `TimestampTypeValidations.java` | Validation constraints for `TimestampType`. Exports rule `timeStampBaseUnitIsValid` restricting duration units to temporal scales from nanoseconds through days. |
