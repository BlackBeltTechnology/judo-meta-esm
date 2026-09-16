# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/esm/validation/rules/measure`

| File | Purpose |
| --- | --- |
| `DurationUnitValidations.java` | Validation constraints checking mathematical conversion rates across temporal duration units. Exports rules `microsecondRateIsValid`, `millisecondRateIsValid`, `secondRateIsValid`, `minuteRateIsValid`, `hourRateIsValid`, `dayRateIsValid`, `weekRateIsValid`. |
| `MeasureValidations.java` | Validation rules for ESM `Measure` entities. Exports constraints `noCircularReferencesOfMeasureWithTerms`, `measureSymbolIsUnique`, and critiques `baseUnitShouldBeDefined`, `measureNameIsUnique`. |
| `MeasuredTypeValidations.java` | Validation constraint checking `MeasuredType` precision bounds. Exports rule `validScale`, enforcing that scale parameters are strictly greater than zero. |
| `UnitValidations.java` | Validation rules for measurement `Unit` instances. Exports constraint `unitSymbolIsUniqueInMeasure` and uniqueness critiques `unitNameIsUnique`, `unitSymbolIsUnique`. |
