# `EsmValidator.java`

Native Java validation entry point for ESM models replacing EVL checks.
Exports `validateEsm(Logger, EsmModel)`, `validateEsm(Logger, EsmModel,
Collection<String>, Collection<String>, boolean)`.

Collects model elements, executes registry rules in sequential or parallel
mode, checks unexpected or missing expected errors/warnings, and throws
`EsmModel.EsmValidationException` when validation constraints fail.

Registers every `rules/**/*Validations` class; `DurationUnitValidations`, `ClaimValidations`,
`RelationColumnValidations`, `MenuItemAccessValidations`, `MenuItemOperationValidations`
(21 EVL-parity rules) were implemented but unregistered until change split-etl-artifacts.
A rule class missing here silently skips its rules — check with `EsmCorpusParityTest`.
