# Epsilon Languages Documentation

This directory contains comprehensive documentation for all Epsilon platform languages. Epsilon is a family of languages and tools for code generation, model-to-model transformation, model validation, comparison, migration, refactoring, and more.

## Core Language

| Language | File | Description |
|----------|------|-------------|
| **EOL** | [EOL.md](EOL.md) | Epsilon Object Language - The foundation language providing imperative model navigation and modification capabilities |

## Model-to-Model Transformation

| Language | File | Description |
|----------|------|-------------|
| **ETL** | [ETL.md](ETL.md) | Epsilon Transformation Language - Rule-based model-to-model transformations |
| **Flock** | [Flock.md](Flock.md) | Model Migration Language - Updating models when metamodels evolve |

## Model-to-Text Transformation

| Language | File | Description |
|----------|------|-------------|
| **EGL** | [EGL.md](EGL.md) | Epsilon Generation Language - Template-based code/text generation |
| **EGX** | [EGX.md](EGX.md) | EGL Co-ordination - Rule-based orchestration of EGL templates |

## Model Validation

| Language | File | Description |
|----------|------|-------------|
| **EVL** | [EVL.md](EVL.md) | Epsilon Validation Language - Constraints, critiques, and quick fixes |

## Model Comparison and Merging

| Language | File | Description |
|----------|------|-------------|
| **ECL** | [ECL.md](ECL.md) | Epsilon Comparison Language - Identifying matching elements between models |
| **EML** | [EML.md](EML.md) | Epsilon Merging Language - Merging models based on comparison results |

## Pattern Matching

| Language | File | Description |
|----------|------|-------------|
| **EPL** | [EPL.md](EPL.md) | Epsilon Pattern Language - Detecting patterns in models |

## Interactive Refactoring

| Language | File | Description |
|----------|------|-------------|
| **EWL** | [EWL.md](EWL.md) | Epsilon Wizard Language - User-driven model refactoring |

## Model Generation

| Language | File | Description |
|----------|------|-------------|
| **EMG** | [EMG.md](EMG.md) | Epsilon Model Generation - Creating test models with random/controlled data |

## Testing

| Language | File | Description |
|----------|------|-------------|
| **EUnit** | [EUnit.md](EUnit.md) | Unit Testing Framework - Testing model management tasks |

## Data Extraction

| Language | File | Description |
|----------|------|-------------|
| **Pinset** | [Pinset.md](Pinset.md) | Dataset Extraction - Converting models to tabular data |

## Language Relationships

```
                    EOL (Core Language)
                           |
    +----------+----------+----------+----------+
    |          |          |          |          |
   ETL        EGL        EVL        ECL        EPL
    |          |                     |
  Flock       EGX                   EML
                                     
              EMG       EWL        EUnit      Pinset
```

All languages extend EOL and share its expression syntax, type system, and standard library.

## Common Concepts

### Models and Metamodels

All Epsilon languages work with models conforming to metamodels. Model elements are accessed using the syntax:
```
ModelName!TypeName
```

### First-Order Operations

Collection operations available in all languages:
- `select(condition)` - Filter elements
- `collect(expression)` - Transform elements
- `exists(condition)` - Check if any element matches
- `forAll(condition)` - Check if all elements match
- `sortBy(expression)` - Sort elements

### Common Patterns

**Accessing all instances:**
```eol
Class.all
Class.allInstances()
```

**Creating elements:**
```eol
var x = new TargetModel!Element;
```

**Navigating properties:**
```eol
element.property
element.reference.nestedProperty
```

## Official Documentation

For the most up-to-date documentation, visit:
- [Epsilon Website](https://eclipse.dev/epsilon/)
- [Epsilon Documentation](https://eclipse.dev/epsilon/doc/)
- [Epsilon Playground](https://eclipse.dev/epsilon/playground/)
