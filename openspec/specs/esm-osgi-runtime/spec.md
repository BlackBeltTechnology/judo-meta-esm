# esm-osgi-runtime Specification

## Purpose
Documents the OSGi integration layer — how ESM models are deployed, discovered, and consumed in OSGi/Karaf environments. This covers the bundle tracker that automatically loads models from deployed bundles and registers them as OSGi services.

## Architecture

```
┌─────────────────────────────────────────────┐
│  OSGi Container (Apache Karaf 4.4.7)        │
│                                             │
│  ┌────────────────────────────────────────┐ │
│  │ Bundle with ESM Model                  │ │
│  │  MANIFEST.MF:                          │ │
│  │    Esm-Models: name=MyModel;           │ │
│  │                file=models/my.model    │ │
│  │  models/my.model  (XMI serialized)     │ │
│  └────────────────┬───────────────────────┘ │
│                   │ (bundle install)         │
│  ┌────────────────▼───────────────────────┐ │
│  │ EsmModelBundleTracker (DS Component)   │ │
│  │  ├── Detects Esm-Models header         │ │
│  │  ├── Loads model via EsmModel.load()   │ │
│  │  └── Registers OSGi service            │ │
│  └────────────────┬───────────────────────┘ │
│                   │ (service registration)   │
│  ┌────────────────▼───────────────────────┐ │
│  │ OSGi Service Registry                  │ │
│  │  Service: EsmModel                     │ │
│  │  Properties: name, version, etc.       │ │
│  └────────────────┬───────────────────────┘ │
│                   │ (service consumption)    │
│  ┌────────────────▼───────────────────────┐ │
│  │ Consumer Bundles                       │ │
│  │  (Generator, Transformer, etc.)        │ │
│  └────────────────────────────────────────┘ │
└─────────────────────────────────────────────┘
```

## Requirements

### Requirement: EsmModelBundleTracker
The `EsmModelBundleTracker` class SHALL be a Declarative Services (DS) component that discovers ESM models in deployed bundles and registers them as OSGi services.

#### Bundle Header Format
Bundles containing ESM models SHALL declare them via the `Esm-Models` manifest header:

```
Esm-Models: name=<model-name>;file=<path-to-model-file>
```

| Field | Required | Description |
|-------|----------|-------------|
| `name` | yes | Logical name for the model |
| `file` | yes | Path to the model file within the bundle |

#### Scenario: Bundle with model installed
- **WHEN** a bundle with a valid `Esm-Models` header is installed and started
- **THEN** the tracker SHALL:
  1. Parse the `Esm-Models` header
  2. Load the model file via `EsmModel.loadEsmModel()` from the bundle entry
  3. Register the loaded `EsmModel` as an OSGi service
  4. Populate service properties from `esmModel.toDictionary()`

#### Scenario: Duplicate model name
- **WHEN** a bundle declares a model with a name that is already registered
- **THEN** the tracker SHALL log an error and reject the duplicate registration

#### Scenario: Bundle uninstalled
- **WHEN** a bundle with a registered model is uninstalled
- **THEN** the tracker SHALL unregister the OSGi service for that model

### Requirement: OSGi Bundle Repackaging
The `osgi/` module SHALL repackage the core ESM model module for standalone OSGi environments using Apache Felix Bundle Plugin.

This is necessary because the core `model/` module is built as an Eclipse plugin (Tycho), which has different metadata requirements than a standard OSGi bundle deployed in Karaf.

#### Scenario: Repackaged bundle content
- **WHEN** the `osgi/` module is built
- **THEN** the bundle SHALL export the `hu.blackbelt.judo.meta.esm*` packages
- **AND** it SHALL contain the metamodel under `meta/esm` and the EVL validation scripts under `validations`

### Requirement: Karaf Integration Tests
The `osgi-itest/` module SHALL verify the end-to-end OSGi workflow using Pax Exam on Apache Karaf 4.5.1. The test container SHALL NOT install CXF features, because the tests do not use them.

#### Test Configuration
| Setting | Value |
|---------|-------|
| Karaf version | 4.5.1 |
| Service timeout | 30 seconds |
| JVM | Java 21 with module system configuration |

#### Test Scenario: Model load and validate
- **GIVEN** a test bundle containing the Northwind ESM model
- **AND** the bundle has an `Esm-Models` header that names the model and its file in the bundle
- **WHEN** the bundle is deployed to the Karaf 4.5.1 container
- **THEN** the `EsmModel` service SHALL become available
- **AND** the model SHALL pass Epsilon EVL validation
