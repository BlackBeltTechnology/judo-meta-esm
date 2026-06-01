## Why

JIRA: **JNG-6395** — *Validating model names*

The ESM validator silently accepts arbitrary root `Model` names. Malformed names (trailing `_`, hyphens, leading digits, leading `_`, `__`, dots, …) slip past `EsmValidationWork` and either:

- ship a structurally-broken application (`BUILD SUCCESS` for illegal names), or
- fail ~30 s later inside `Asm2ScriptWork` with cryptic Xtext JQL/JCL parser errors that never mention the offending model name.

The `validations/namespace/namedElement.evl` file already contains every required identifier-shape rule — they just never fire on the root `Model` because of a guard-cascade regression introduced in commit `a0b24b7d` (JNG-712, 2019-11-06) during a file reorganization. The sibling PSM `namedElement.evl` is unaffected.

### Guard cascade bug

```
NamedElementHasContainer
    guard: not isKindOf(Model)              ← false for Model → skipped
                                              → satisfies(...) returns false
ElementNameNotEmpty
    guard: satisfies("NamedElementHasContainer")   ← false → skipped
all name-shape rules
    guard: satisfies("ElementNameNotEmpty")        ← all skipped for Model
```

### Reproduction (6 illegal names through `./judo.sh generate && ./judo.sh build`)

| # | Name | Outcome | First failure layer |
|---|---|---|---|
| A | `Action_group_test_` (trailing `_`) | ✅ BUILD SUCCESS 1:26 | — (illegal app shipped) |
| B | `Action-group-test` (hyphens) | ❌ Asm2ScriptWork ~30 s | Xtext JCL lexer — `extraneous input '-'` |
| C | `123ActionGroupTest` (leading digit) | ❌ Asm2ScriptWork ~29 s | Xtext JQL lexer — `missing EOF at 'ActionGroupTest'` |
| D | `_ActionGroupTest` (leading `_`) | ✅ BUILD SUCCESS 1:21 | — (illegal app shipped) |
| E | `Action__group__test` (double `_`) | ✅ BUILD SUCCESS 1:20 | — (illegal app shipped) |
| F | `Action.group.test` (dots) | ❌ Asm2ScriptWork ~29 s | Xtext JQL parser — `missing EOF at '::'` |

0 of 6 caught by EVL; 3 of 6 produce a successful build of a broken application.

This is a **regression repair**, not a new safety check — it restores parity with PSM.

## What Changes

- Patch the `ElementNameNotEmpty` guard in `model/src/main/epsilon/validations/namespace/namedElement.evl` so the existing name-shape constraint chain reaches the root `Model`.
- Add `model-test/` unit tests covering each of the 6 malformed names above (plus a sanity-check valid name) on a `Model` context.
- No metamodel (Ecore) changes, no new EVL rules, no message text changes for existing rules.

## Capabilities

### Modified Capabilities

- `esm-validation-naming`: the existing six naming constraints (`ElementNameNotEmpty`, `NamedElementNameContainsValidCharacters`, `NamedElementNameCannotContainSubsequentUnderscores`, `NamedElementNameFirstCharacterMustBeALetter`, `NamedElementNameLastCharacterCannotBeUnderscore`, `NamedElementIsUniqueInItsContainer`) are clarified to apply to **all** `NamedElement` subtypes including the root `Model`. Container-presence (`NamedElementHasContainer`) remains the sole rule that exempts `Model`.

## Impact

- **EVL files modified:** `model/src/main/epsilon/validations/namespace/namedElement.evl` (single-line guard change)
- **Tests:** new `model-test/` cases for `Model` name shape (6 negative, 1 positive)
- **No metamodel (Ecore) changes**
- **No breaking changes** to model structure or to existing rule semantics for non-Model elements (guard evaluates identically). Previously-undetected malformed `Model` names will now be reported by EVL at validation time — these models were already broken (built unusable apps or failed deep in the codegen pipeline).
- **Effect on existing pipelines:** projects with a malformed root model name will now fail fast in `EsmValidationWork` (~6 s) with a clear EVL message instead of a late `Asm2ScriptWork` parser error or a silent broken build.
