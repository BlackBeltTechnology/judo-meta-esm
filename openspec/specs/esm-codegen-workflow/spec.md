# esm-codegen-workflow Specification

## Purpose
Documents the MWE2 (Modeling Workflow Engine 2) workflow that generates Java code from the ESM Ecore metamodel definition, and the GenModel configuration that controls the generated code's characteristics. This is the "build-time" code generation that creates the EMF Java classes from `esm.ecore`, distinct from the "runtime" generator engine that generates application code from ESM model instances.

## Architecture

```
esm.ecore (metamodel definition)
    │
    ▼
esm.genmodel (code generation configuration)
    │
    ▼
generateModel.mwe2 (workflow orchestration)
    │
    ├── DirectoryCleaner → cleans src-gen/
    │
    ├── EcoreGenerator → standard EMF Java classes
    │   ├── Interfaces (e.g., EntityType.java)
    │   ├── Implementations (e.g., EntityTypeImpl.java)
    │   ├── Factories (e.g., StructureFactory.java)
    │   └── Packages (e.g., StructurePackage.java)
    │
    ├── HelperGeneratorWorkflow → helper utilities
    │
    ├── BuilderGeneratorWorkflow → builder pattern classes
    │
    └── RuntimeModelGeneratorWorkflow → EsmModel facade
        ├── EsmModel.java
        └── EsmModelResourceSupport.java
    │
    ▼
model/src-gen/ (generated Java code)
```

## Requirements

### Requirement: MWE2 Workflow
The `generateModel.mwe2` workflow SHALL orchestrate the complete code generation pipeline from Ecore to Java.

#### Workflow Steps
| Step | Component | Purpose |
|------|-----------|---------|
| 1 | `StandaloneSetup` | Configure platform URIs for EMF runtime |
| 2 | `DirectoryCleaner` | Clean `src-gen/` directory before generation |
| 3 | `EcoreGenerator` | Generate standard EMF code from GenModel |
| 4 | `HelperGeneratorWorkflow` | Generate helper utility classes |
| 5 | `BuilderGeneratorWorkflow` | Generate builder classes for model elements |
| 6 | `RuntimeModelGeneratorWorkflow` | Generate EsmModel facade and EsmModelResourceSupport |

#### Dynamic Model Metadata
The RuntimeModelGeneratorWorkflow SHALL resolve model name and version dynamically from the loaded ESM model:
- `resolveModelName` — extracts model name from the Ecore model
- `resolveModelVersion` — extracts version from the Ecore model

### Requirement: GenModel Configuration
The `esm.genmodel` SHALL configure EMF code generation with the following key settings:

| Setting | Value | Purpose |
|---------|-------|---------|
| `modelDirectory` | `src-gen` | Output directory for generated code |
| `rootExtendsClass` | `MinimalEObjectImpl$Container` | Lightweight base class (less memory) |
| `complianceLevel` | `21.0` | Java 21 language features |
| `featureDelegation` | `Dynamic` | Reflective feature access for flexibility |
| `operationReflection` | `true` | Dynamic operation invocation support |
| `oSGiCompatible` | `true` | OSGi-friendly package metadata |
| `extensibleProviderFactory` | `true` | Factory extensibility for custom adapters |
| `fileExtensions` | `.esm` | Primary file extension for ESM models |

### Requirement: Generated Code Structure
The EMF code generation SHALL produce the following for each EPackage:

| Generated Artifact | Example | Purpose |
|--------------------|---------|---------|
| Package interface | `StructurePackage` | EClass/EAttribute/EReference constants |
| Package implementation | `StructurePackageImpl` | Package initialization |
| Factory interface | `StructureFactory` | Element creation methods |
| Factory implementation | `StructureFactoryImpl` | Element creation logic |
| EClass interfaces | `EntityType`, `DataMember`, etc. | Type-safe model element access |
| EClass implementations | `EntityTypeImpl`, `DataMemberImpl`, etc. | Model element behavior |

### Requirement: Builder Generation
The BuilderGeneratorWorkflow SHALL generate builder classes for convenient model element construction.

#### Scenario: Builder usage
- **GIVEN** a generated builder for EntityType
- **THEN** it SHALL support fluent API construction:
  ```java
  EntityType entity = EntityTypeBuilder.create()
      .withName("Order")
      .withAbstract(false)
      .build();
  ```

### Requirement: Generated vs Hand-Written Code
The project SHALL maintain a clear separation:

| Directory | Content | Editable |
|-----------|---------|----------|
| `model/src-gen/` | EMF-generated Java code | NO — regenerated on build |
| `model/src/main/java/` | Hand-written extensions (EsmUtils, EsmModelCache, etc.) | YES |

#### Scenario: Regeneration safety
- **WHEN** the MWE2 workflow runs
- **THEN** `src-gen/` SHALL be cleaned and fully regenerated
- **AND** `src/main/java/` SHALL NOT be affected
