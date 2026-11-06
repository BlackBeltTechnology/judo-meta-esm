# `EsmValidator.java`

Native Java validation entry point for ESM models replacing EVL checks.
Exports `validateEsm(Logger, EsmModel)`, `validateEsm(Logger, EsmModel,
Collection<String>, Collection<String>, boolean)`.

Collects model elements, executes registry rules in sequential or parallel
mode, checks unexpected or missing expected errors/warnings, and throws
`EsmModel.EsmValidationException` when validation constraints fail.