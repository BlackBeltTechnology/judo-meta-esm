## ADDED Requirements

### Requirement: EsmGeneratorParameter accepts FileNormalizerRegistry
The `EsmGeneratorParameter` class SHALL accept an optional `FileNormalizerRegistry` field that defaults to `null`.

#### Scenario: No registry provided
- **WHEN** an `EsmGeneratorParameter` is built without specifying `normalizerRegistry`
- **THEN** the `normalizerRegistry` field SHALL be `null`

#### Scenario: Registry provided
- **WHEN** an `EsmGeneratorParameter` is built with a `FileNormalizerRegistry` instance
- **THEN** the `normalizerRegistry` field SHALL hold that instance

### Requirement: EsmGenerator wires normalizerRegistry to GeneratorParameter
The `EsmGenerator.mapEsmParameters()` method SHALL pass the `normalizerRegistry` from `EsmGeneratorParameter` to the `GeneratorParameter` builder chain.

#### Scenario: Registry passed through to GeneratorParameter
- **WHEN** `mapEsmParameters()` is called with an `EsmGeneratorParameter` containing a `normalizerRegistry`
- **THEN** the returned `GeneratorParameter` SHALL have its `normalizerRegistry` set to the same instance

#### Scenario: Null registry passed through
- **WHEN** `mapEsmParameters()` is called with an `EsmGeneratorParameter` where `normalizerRegistry` is `null`
- **THEN** the returned `GeneratorParameter` SHALL have its `normalizerRegistry` set to `null`
