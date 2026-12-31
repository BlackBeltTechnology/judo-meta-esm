## MODIFIED Requirements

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
