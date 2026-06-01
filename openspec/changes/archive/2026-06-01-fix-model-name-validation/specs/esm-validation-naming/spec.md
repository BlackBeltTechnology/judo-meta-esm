## MODIFIED Requirements

### Requirement: Naming constraints apply to the root Model

The naming-shape EVL constraints in `namespace/namedElement.evl` SHALL apply to every `ESM!NamedElement` instance, **including the root `ESM!Model`**. Only `NamedElementHasContainer` may exempt `Model` (a `Model` legitimately has no `eContainer`); all other naming rules must evaluate on `Model` exactly as they do on every other `NamedElement`.

Concretely, the guard cascade rooted at `ElementNameNotEmpty` SHALL NOT short-circuit for `Model`. Implementations MAY achieve this either by:

- Treating `isKindOf(ESM!Model)` as a satisfied precondition in the guard of `ElementNameNotEmpty` (preferred minimal change), or
- Removing the guard on `ElementNameNotEmpty` entirely (PSM parity).

#### Scenario: Root Model with empty name
- **WHEN** an `ESM!Model` has a `null` or empty `name`
- **THEN** the validator SHALL report `ElementNameNotEmpty`

#### Scenario: Root Model name ends with underscore
- **GIVEN** an `ESM!Model` named `Action_group_test_`
- **WHEN** validation runs
- **THEN** the validator SHALL report `NamedElementNameLastCharacterCannotBeUnderscore`

#### Scenario: Root Model name contains invalid characters
- **GIVEN** an `ESM!Model` named `Action-group-test`
- **WHEN** validation runs
- **THEN** the validator SHALL report `NamedElementNameContainsValidCharacters`

#### Scenario: Root Model name starts with a digit
- **GIVEN** an `ESM!Model` named `123ActionGroupTest`
- **WHEN** validation runs
- **THEN** the validator SHALL report `NamedElementNameFirstCharacterMustBeALetter`

#### Scenario: Root Model name starts with underscore
- **GIVEN** an `ESM!Model` named `_ActionGroupTest`
- **WHEN** validation runs
- **THEN** the validator SHALL report `NamedElementNameFirstCharacterMustBeALetter`

#### Scenario: Root Model name contains consecutive underscores
- **GIVEN** an `ESM!Model` named `Action__group__test`
- **WHEN** validation runs
- **THEN** the validator SHALL report `NamedElementNameCannotContainSubsequentUnderscores`

#### Scenario: Root Model name contains a dot
- **GIVEN** an `ESM!Model` named `Action.group.test`
- **WHEN** validation runs
- **THEN** the validator SHALL report `NamedElementNameContainsValidCharacters`

#### Scenario: Well-formed root Model name
- **GIVEN** an `ESM!Model` named `ActionGroupTest`
- **WHEN** validation runs
- **THEN** the validator SHALL NOT report any `NamedElement*` naming constraint against the Model

#### Scenario: Non-Model NamedElement behavior unchanged
- **WHEN** validation runs against any non-Model `NamedElement`
- **THEN** the diagnostics produced by the naming constraints SHALL be identical to those produced before this change (the guard for non-Model elements still degenerates to `satisfies("NamedElementHasContainer")`)
