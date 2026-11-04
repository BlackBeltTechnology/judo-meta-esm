# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/esm/validation/rules/accesspoint`

| File | Purpose |
| --- | --- |
| `AccessValidations.java` | Validation constraints and guards for ESM `Access` model elements. Exports rules `getterMustBeSetIfTypeIsDerived`, `accessTargetMustBeMapped`, enforcing getter expressions on derived access definitions and mapped target validity. |
| `ActorTypeValidations.java` | Validation rules for `ActorType` definitions. Exports constraints and critiques verifying principal claim attributes, realm specification for non-anonymous actors, username/email claims uniqueness, and mapped actor constraints. |
| `ClaimValidations.java` | Validation constraints for `Claim` instances within actor types. Exports rule `claimAttributeMustBeDefined`, asserting that actor claims maintain non-null references to existing principal attributes. |
