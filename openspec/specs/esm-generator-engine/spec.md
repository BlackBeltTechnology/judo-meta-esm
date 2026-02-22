# esm-generator-engine Specification

## Purpose
Documents the ESM code generation engine — how ESM model instances are transformed into generated output using Handlebars templates, Spring Expression Language (SpEL) for dynamic paths and conditions, and YAML-based template descriptors. This covers the architecture from the ESM model consumer perspective.

## Implementation
Main class: `generator-engine/src/main/java/hu/blackbelt/judo/meta/esm/generator/engine/EsmGenerator.java`
Parameter class: `generator-engine/src/main/java/hu/blackbelt/judo/meta/esm/generator/engine/EsmGeneratorParameter.java`

## Architecture

```
ESM Model (.model file)
    │
    ▼
EsmGenerator.generateToDirectory(EsmGeneratorParameter)
    │
    ├── Load template descriptors (YAML)
    │   └── Each descriptor defines a set of templates
    │
    ├── Discover ActorTypes from model
    │   └── Filter by actorTypePredicate
    │
    ├── For each template in descriptor:
    │   │
    │   ├── Build Handlebars context
    │   │   └── model, actorType, actorTypes, self, template, extras
    │   │
    │   ├── Build SpEL EvaluationContext
    │   │   └── Same variables as Handlebars
    │   │
    │   ├── Evaluate conditions (SpEL conditionExpression)
    │   │
    │   ├── If actorTypeBased:
    │   │   ├── For each actor type:
    │   │   │   ├── Evaluate factoryExpression (SpEL) → collection
    │   │   │   ├── For each element in collection:
    │   │   │   │   └── Render template → output file
    │   │   │   └── (or just render once per actor)
    │   │   └── Output to actorTypeTargetDirectory
    │   │
    │   └── If NOT actorTypeBased:
    │       └── Render template once → output file
    │
    └── Output directory structure
```

## Requirements

### Requirement: Template Descriptor Format
The generation engine SHALL read YAML template descriptors that define which templates to apply and how to generate output paths.

```yaml
templates:
  - name: templateName
    templateName: path/to/template.hbs
    pathExpression: "SpEL expression for output file path"
    actorTypeBased: true|false
    conditionExpression: "SpEL boolean expression"     # optional
    factoryExpression: "SpEL collection expression"    # optional
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `name` | String | yes | Unique template name |
| `templateName` | String | yes | Path to `.hbs` template file |
| `pathExpression` | SpEL | yes | Output file path (evaluated per generation) |
| `actorTypeBased` | boolean | no (default: false) | Whether to iterate over actor types |
| `conditionExpression` | SpEL | no (default: true) | Skip generation if evaluates to false |
| `factoryExpression` | SpEL | no | Creates a collection; template rendered per element |

### Requirement: Handlebars Template Context
Templates SHALL have access to the following context variables:

| Variable | Type | Description |
|----------|------|-------------|
| `model` | Model | The root ESM Model instance |
| `actorType` | ActorType | Current actor type (only if actorTypeBased) |
| `actorTypes` | List&lt;ActorType&gt; | All filtered actor types |
| `self` | Object | Current element (from factoryExpression, or actorType, or model) |
| `template` | GeneratorTemplate | Template metadata |
| `addDebugToTemplate` | boolean | Debug mode flag |
| *(extras)* | varies | Additional variables from `extraContextVariables` |

### Requirement: SpEL Integration
SpEL expressions SHALL have access to the same variables as the Handlebars context. SpEL is used for:

1. **Path expressions** — determining output file paths dynamically
2. **Condition expressions** — skipping template generation conditionally
3. **Factory expressions** — creating element collections for multi-file generation

#### Scenario: Actor-based path expression
- **GIVEN** a template with `pathExpression: "#actorType.name + '/pages/' + #self.name + '.tsx'"`
- **AND** `actorTypeBased: true`
- **WHEN** the generator processes ActorType "Admin" and element "OrderView"
- **THEN** the output path SHALL be `"Admin/pages/OrderView.tsx"`

### Requirement: Two Generation Modes

#### Actor-type-based generation
- **WHEN** `actorTypeBased: true`
- **THEN** the template SHALL be rendered once per ActorType (filtered by predicate)
- **AND** if `factoryExpression` is set, once per element in the factory collection per ActorType
- **AND** output files SHALL go to `actorTypeTargetDirectoryResolver`

#### Model-based generation
- **WHEN** `actorTypeBased: false`
- **THEN** the template SHALL be rendered once for the entire model
- **AND** output files SHALL go to `targetDirectoryResolver`

### Requirement: EsmGeneratorParameter
The parameter object SHALL be built via Lombok @Builder pattern with the following fields:

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `esmModel` | EsmModel | yes | The loaded ESM model |
| `generatorContext` | ModelGeneratorContext | yes | Template context with descriptors |
| `actorTypePredicate` | Predicate&lt;ActorType&gt; | no | Filter which actors to generate for |
| `actorTypeTargetDirectoryResolver` | Function | no | Maps actor type to output directory |
| `targetDirectoryResolver` | Function | no | Maps template to base output directory |
| `extraContextVariables` | Map&lt;String, Object&gt; | no | Additional template variables |
| `validateChecksum` | boolean | no | Whether to validate generated file checksums |
| `normalizerRegistry` | FileNormalizerRegistry | no | File content normalizers |

### Requirement: Template Helper Classes
Custom helper methods can be registered via `@TemplateHelper` annotated classes that extend `StaticMethodValueResolver`.

```java
@TemplateHelper
public class MyHelper extends StaticMethodValueResolver {
    public static String myMethod(String input) { ... }
}
```

#### Scenario: Helper method in template
- **GIVEN** a registered TemplateHelper with method `plainName(String)`
- **WHEN** a Handlebars template uses `{{plainName self.name}}`
- **THEN** the helper method SHALL be invoked with the element's name

### Requirement: Checksum Management
The generator SHALL support incremental generation via file checksums.

- Generated files MAY contain embedded checksums
- On subsequent runs, unchanged files SHALL NOT be overwritten
- Override templates (`.override.hbs`) can modify generated output while preserving checksums

### Requirement: Parallel Generation
The generator SHALL support parallel file generation using `CompletableFuture` for performance on large models with many actor types and templates.
