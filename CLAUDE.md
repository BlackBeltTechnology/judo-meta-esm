# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Judo ESM (Enterprise Service Model) Meta is an Eclipse/Tycho-based metamodel project that defines a comprehensive ESM metamodel via EMF/Ecore, generates Java code from it, provides Eclipse UI (Sirius-based designer) and OSGi standalone runtime, and implements a code generation framework using Handlebars templates, Epsilon scripting, and Spring Expression Language (SpEL).

**Java:** 21 | **Build:** Maven 3.9.4+ with Tycho 4.0.13 | **License:** EPL-2.0

## Build Commands

```bash
# Full build (all modules)
./mvnw clean install

# Build only a specific module (e.g., model-test)
./mvnw clean install -pl model-test -am

# Run all tests in model-test
./mvnw test -pl model-test

# Run a single test class
./mvnw test -pl model-test -Dtest=EsmValidationStructureTest

# Run a single test method
./mvnw test -pl model-test -Dtest=EsmValidationStructureTest#testMethodName

# Update P2 target definition versions
./mvnw clean install -P update-target-versions -f targetdefinition/pom.xml

# Update P2 site category versions
./mvnw clean install -P update-category-versions -f site/pom.xml

# Run MWE2 code generation workflow in Eclipse
# Right-click → Run As → MWE2 Workflow: model/src/workflow/generateModel.mwe2
```

JVM config is in `.mvn/jvm.config` (1GB min, 2GB max heap). Maven wrapper (`./mvnw`) is available.

## Architecture

### Module Layers (build order)

**Core Metamodel** → `model/` (Eclipse plugin with ESM Ecore metamodel + generated EMF Java classes, builders, helpers, Epsilon validation rules) → `northwind-model/` (example ESM model) → `model-test/` (JUnit 5 validation tests)

**OSGi Runtime** → `osgi/` (repackages model for OSGi via Apache Felix) → `osgi-itest/` (Pax Exam integration tests on Karaf 4.4.7)

**Code Generation** → `generator-engine/` (Handlebars + SpEL + Jackson YAML generation engine) → `generator-maven-plugin/` (Maven plugin with goals: generate, create, clean, calculate-checksum, reset-checksum, synchronize-gitignore) → `generator-maven-plugin-test/`

**Designer/UI** → `designer/` (Sirius visual editor) → `designer-eclipse-runtime/`, `designer-defaultmodelfactory/`, `designer-templatemodel-*`, `designer-wizard/`

**Distribution** → `feature/`, `designer-feature/` (Eclipse features) → `site/` (P2 update site)

### ESM Metamodel (`model/model/esm.ecore`)

The core Ecore metamodel defines these packages: `namespace` (core model, packages, named elements), `type` (primitives, enumerations, custom types), `structure` (entities, transfer objects, relations, generalizations), `operation` (operations, parameters), `accesspoint` (actor types, access), `measure` (measurement units), `ui` (views, tables, fields, actions), `expression`, `script`.

### Validation Rules

Epsilon Validation Language (EVL) rules are in `model/src/main/epsilon/validations/`, organized by metamodel package (56 `.evl` files). The entry point is `esm.evl` which imports sub-validations. Tests in `model-test/` exercise these rules using `EsmEpsilonValidator`.

### Code Generation Flow

1. **MWE2 Workflow** (`model/src/workflow/generateModel.mwe2`) generates EMF Java code from `esm.ecore` via `esm.genmodel`
2. **Tycho** compiles eclipse-plugin modules; **Felix** bundles OSGi modules
3. **Generator Engine** uses Handlebars templates with SpEL expressions, reading YAML config via Jackson
4. **P2 site** assembles Eclipse update site for distribution

### CLI Integration

CLI validator and FQN resolver live in `model/src/main/java/hu/blackbelt/judo/meta/esm/cli/` (EsmValidatorImpl, EsmFqnResolverImpl). These integrate with `judo-cli-api` for command-line model operations and validation.

## Testing Patterns

Tests use JUnit 5 in `model-test/`. The common pattern:
- Build an `EsmModel` using the builder pattern in `@BeforeEach`
- Programmatically create model elements using EMF utilities and builders
- Run Epsilon validation via `EsmEpsilonValidator.validateEsm()`
- Assert expected validation errors/warnings against actual results

Test classes map to metamodel packages: `EsmValidationNamespaceTest`, `EsmValidationStructureTest`, `EsmValidationTypeTest`, `EsmValidationOperationTest`, `EsmValidationAccesspointTest`, `EsmValidationMeasureTest`, `EsmValidationUITest`, plus `EsmNorthwindValidationTest` (integration with Northwind example model) and `EsmUtilsTest`.

## Key Files

| File | Purpose |
|------|---------|
| `model/model/esm.ecore` | Core metamodel definition |
| `model/model/esm.genmodel` | EMF code generation model |
| `model/src/workflow/generateModel.mwe2` | MWE2 code generation workflow |
| `model/src/main/epsilon/validations/esm.evl` | Root validation entry point |
| `model/src/main/epsilon/validations/` | All EVL validation rules (56 files) |
| `.mvn/jvm.config` | JVM arguments for Maven |

## Maven Profiles

| Profile | Purpose |
|---------|---------|
| `modules` | All submodules (active by default) |
| `sign-artifacts` | GPG signing for release |
| `release-central` | Maven Central deployment |
| `release-judong` | Internal Judo repository deployment |
| `update-target-versions` | Version substitution in target definitions |
| `update-category-versions` | Version substitution in P2 site |

## Important Conventions

- Version placeholder `$VERSION_PLACEHOLDER$` is used in model metadata and substituted during build
- The project uses CI-friendly versioning via `${revision}` (currently 1.2.0-SNAPSHOT)
- Main branch is `develop`
- EMF-generated code lives alongside hand-written code in `model/` — understand EMF/Ecore patterns before modifying
- Tycho controls the Eclipse plugin build lifecycle — respect `MANIFEST.MF` and `plugin.xml` constraints
- The Northwind model (`northwind-model/`) serves as the reference example for ESM usage
- Maven settings require BlackBelt Nexus credentials for non-public artifacts (see README.adoc)

## Monorepo Context

This repo (`models/judo-meta-esm`) is a submodule within the larger `judo-ng` monorepo. Dependencies include `epsilon-runtime`, `emf-genmodel-generator`, `judo-genmodel-generator`, `judo-epp-common`, `judo-generator-commons`, and `judo-version-updater-maven-plugin`. Downstream consumers include `judo-meta-expression-esm`, `judo-meta-script`, `judo-tatami`, `judo-tatami-client`, and `judo-platform`.
