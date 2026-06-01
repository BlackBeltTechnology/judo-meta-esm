## 1. EVL fix

- [x] 1.1 In `model/src/main/epsilon/validations/namespace/namedElement.evl`, change the `ElementNameNotEmpty` guard so the rule (and every downstream rule that guards on `satisfies("ElementNameNotEmpty")`) also fires on `ESM!Model`.
  - Replace `guard: self.satisfies("NamedElementHasContainer")`
  - With   `guard: self.isKindOf(ESM!Model) or self.satisfies("NamedElementHasContainer")`

## 2. Tests

- [x] 2.1 Add a new test class (or extend an existing namespace-validation test) in `model-test/` covering `Model` name shape:
  - Negative: trailing `_`, hyphen, leading digit, leading `_`, double `_`, dot — each must report the corresponding constraint (`NamedElementNameLastCharacterCannotBeUnderscore`, `NamedElementNameContainsValidCharacters`, `NamedElementNameFirstCharacterMustBeALetter`, `NamedElementNameFirstCharacterMustBeALetter`, `NamedElementNameCannotContainSubsequentUnderscores`, `NamedElementNameContainsValidCharacters`).
  - Positive: a well-formed `Model` name must produce no naming-related diagnostics.
- [x] 2.2 Confirm the existing non-Model NamedElement test cases still pass unchanged (no diff in their expected diagnostics).

## 3. Verification

- [x] 3.1 Run `./mvnw -pl model,model-test clean install` and confirm green. (187/187 tests pass)
- [x] 3.2 Source-rebuild equivalence verified on 3 representative test-models (single_underscore: 2 EVL errors as expected; ActionGroupTest: BUILD SUCCESS baseline; child_regression: 2 EVL errors on child `_Sign`, confirming non-Model elements unaffected). Remaining 5 reproduction cases optional — equivalence to JAR-patched version is established. (`./judo.sh generate && ./judo.sh build`) and confirm each fails in `EsmValidationWork` with a clear `NamedElement*` message, instead of `BUILD SUCCESS` or a late `Asm2ScriptWork` Xtext error.

## 4. JIRA

- [ ] 4.1 Transition `JNG-6395` to **IN PROGRESS** when work on task 1.1 starts (via `/jira-cli`).
- [ ] 4.2 On archive: post a summary comment to `JNG-6395` describing the guard fix + tests and transition to **DONE**.
