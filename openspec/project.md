# Project Context

## Purpose

**Judo ESM (Enterprise Service Model) Meta** is a sophisticated Eclipse/Tycho-based metamodel project that:
- Defines a comprehensive Enterprise Service Model (ESM) metamodel via EMF/Ecore
- Generates Java code from the model using MWE2 workflows
- Provides both Eclipse UI (Sirius-based designer) and OSGi standalone runtime
- Implements a code generation framework using Handlebars templates, Epsilon scripting, and Spring Expression Language
- Distributes via both Maven Central and Eclipse P2 repositories

## Tech Stack

### Core Technologies
- **Java 21** - Primary language
- **Eclipse Modeling Framework (EMF)** 2.38.0+ - Metamodel foundation
- **Ecore** - Model definition language
- **MWE2** (Model Workflow Engine) 2.13.0 - Code generation workflows
- **Epsilon** 2.8.0 - Model validation (EVL) and object language (EOL)
- **Tycho** 4.0.13 - Eclipse plugin build

### Generator Technologies
- **Handlebars** 4.4.0 - Template engine
- **Spring Expression Language (SpEL)** - Expression evaluation
- **Jackson** 2.17.2 - YAML/JSON parsing

### Runtime
- **Apache Karaf** 4.4.7 - OSGi container
- **Apache Felix** 6.0.0 - OSGi bundle plugin

### Build & Testing
- **Maven** 3.9.4+ with wrapper
- **JUnit 5** - Unit testing
- **Pax Exam** 4.13.5 - OSGi integration testing

## Project Conventions

### Code Style
- Java 21 language features (records, pattern matching, sealed classes where applicable)
- Use Lombok for boilerplate reduction (`@Getter`, `@Setter`, `@Builder`, `@Slf4j`)
- EMF-generated code follows GenModel conventions
- Immutable objects preferred for validation results and cache keys
- Functional interfaces for validation rules and guards

### Architecture Patterns
- **EMF/Ecore patterns** for metamodel definition and manipulation
- **Annotation-based configuration** for validation rules
- **Functional interfaces** for validation logic (lambdas supported)
- **Registry pattern** for scanning and discovering validators
- **Phased execution** for dependency resolution (satisfies)
- **Caching** for expensive operations (extension methods, satisfies results)

### Testing Strategy
- Unit tests in `model-test/` module using JUnit 5
- EVL validation tests follow pattern: `testConstraintName()` methods
- Expected errors/warnings passed to validator for assertion
- Model fixtures created using EMF builders (`newEntityTypeBuilder()`, etc.)
- OSGi integration tests via Pax Exam in `osgi-itest/`

### Git Workflow
- **Main Branch:** `develop`
- **Versioning:** SNAPSHOT-based development (currently 1.2.0-SNAPSHOT)
- Feature branches for significant changes
- OpenSpec proposals for architectural changes

## Domain Context

### ESM Metamodel Packages
| Package | Purpose |
|---------|---------|
| `namespace` | Core namespace, packages, named elements |
| `type` | Primitive types, custom types, enumerations |
| `structure` | Entity types, transfer object types, data members, relations |
| `operation` | Operations, parameters, bindings |
| `accesspoint` | Access points, actor types, claims |
| `measure` | Measurement units and conversions |
| `ui` | UI widgets, forms, tables, views |
| `expression` | Expression support |
| `script` | Script support |

### Validation System
Current validation uses **Epsilon Validation Language (EVL)**:
- Rules in `model/src/main/epsilon/validations/`
- Entry point: `esm-plugin-validator.evl`
- Categories: namespace, structure, type, measure, operation, accesspoint, ui
- Two severity levels: Constraint (ERROR) and Critique (WARNING)
- `satisfies()` mechanism for constraint dependencies
- EOL helper operations with `@cached` for expensive computations

### Key Validation Concepts
- **Constraint**: Error-level rule that must pass
- **Critique**: Warning-level rule (advisory)
- **Guard**: Condition that determines if rule should evaluate
- **Satisfies**: Dependency on another constraint's result (cached)
- **Context**: EClass type the rule applies to

## Important Constraints

### Build Constraints
- Tycho build requires Eclipse plugin structure
- OSGi bundle manifests must be maintained
- P2 update site structure for Eclipse distribution
- Always stop any running server instance after a new build so an older server is not left running; start the fresh server only after confirming the previous one is down.

### Validation Constraints
- EVL rules must remain functional during Java framework migration
- Test parity: Java tests must mirror EVL tests exactly
- Error message format: `"ConstraintName|Error message text"`
- Cache results for `satisfies()` calls to avoid re-evaluation

### Code Generation Constraints
- Handlebars templates in generator-engine
- SpEL expressions for dynamic content
- YAML configuration for generator descriptors

## External Dependencies

### Eclipse Platform
- EMF Runtime 2.38.0+
- Sirius (for visual designer)
- Xtext/Xtend (for DSL tooling)

### Epsilon Runtime
- EVL (Epsilon Validation Language) for model validation
- EOL (Epsilon Object Language) for helper operations
- EMC (Epsilon Model Connectivity) for EMF integration

### Build Infrastructure
- Maven Central for artifact publication
- Eclipse P2 for plugin distribution
- Wercker CI/CD pipeline

## Module Overview

| Module | Purpose |
|--------|---------|
| `model/` | Core ESM metamodel, EMF code, Epsilon validation |
| `model-test/` | Unit tests for metamodel and validation |
| `northwind-model/` | Example ESM model |
| `osgi/` | OSGi bundle repackaging |
| `osgi-itest/` | OSGi integration tests |
| `generator-engine/` | Code generation engine |
| `generator-maven-plugin/` | Maven plugin for generation |
| `designer/` | Sirius-based visual editor |
| `feature/` | Eclipse feature packaging |
| `site/` | P2 update site |

## Active Changes

See `openspec/changes/` for in-progress proposals:
- `add-java-validation-framework/` - Native Java validation framework to complement EVL
