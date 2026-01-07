# Java Validation Framework Reference

> Source: [JUDO Meta ESM](https://github.com/BlackBeltTechnology/judo-meta-esm)

## Overview

The Java validation framework provides a native Java alternative to EVL (Epsilon Validation Language) validation with better IDE integration, debugging support, and performance.

**Key Features:**
- Native Java implementation with full IDE support
- Compile-time type safety
- No interpretation overhead
- Parallel execution support
- Built-in caching for `satisfies()` and extension methods
- Standard Java code that can be unit tested

## Key Concepts

| Concept | EVL Equivalent | Description |
|---------|----------------|-------------|
| `@Constraint` | `constraint` | Error-level rule (must fix) |
| `@Critique` | `critique` | Warning-level rule (recommendation) |
| `@Guard` | `guard:` | Conditional execution predicate |
| `@Satisfies` | `satisfies()` | Constraint dependency declaration |
| `ValidationContext` | `context` | Runtime validation context |

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        EsmValidator                             │
│                       (Entry Point)                             │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                    ValidationRegistry                           │
│  - Scans @ValidationContext classes                             │
│  - Registers @Constraint/@Critique methods                      │
│  - Manages ValidatorDescriptors                                 │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                   ValidationExecutor                            │
│  - Sequential or parallel execution                             │
│  - Iterates elements and validators                             │
│  - Collects ValidationResults                                   │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                   ValidatorDescriptor                           │
│  - Wraps a single validation rule                               │
│  - Handles @Guard evaluation                                    │
│  - Handles @Satisfies dependency checks                         │
└─────────────────────┬───────────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────────┐
│                   ValidationContext                             │
│  - Current element reference                                    │
│  - satisfies() cache (3-state)                                  │
│  - Extension method registry                                    │
│  - EsmUtils access                                              │
└─────────────────────────────────────────────────────────────────┘
```

## Package Structure

```
hu.blackbelt.judo.meta.esm.validation/
├── annotation/           # Annotation definitions
│   ├── Constraint.java
│   ├── Critique.java
│   ├── Guard.java
│   ├── Satisfies.java
│   ├── ValidationContext.java
│   ├── ExtensionMethod.java
│   └── Cached.java
├── core/                 # Core framework
│   ├── ValidationRule.java
│   ├── ValidationResult.java
│   ├── ValidationContext.java
│   ├── ValidationRegistry.java
│   ├── ValidationExecutor.java
│   ├── ValidatorDescriptor.java
│   └── Severity.java
├── extensions/           # Extension methods
│   └── NamedElementExtensions.java
├── rules/                # Validation rules
│   ├── namespace/
│   ├── structure/
│   ├── type/
│   ├── measure/
│   ├── operation/
│   ├── accesspoint/
│   └── ui/
└── EsmValidator.java     # Entry point
```

## Core Components

### ValidationRule

Functional interface for validation rules:

```java
@FunctionalInterface
public interface ValidationRule {
    ValidationResult validate(EObject element, ValidationContext ctx);
}
```

### ValidationResult

Immutable result object:

```java
ValidationResult.pass()                              // Passing
ValidationResult.fail("Error message")               // Error
ValidationResult.warn("Warning message")             // Warning
ValidationResult.fail(name, message, severity, elem) // Full metadata
```

### Severity

| Level | Description |
|-------|-------------|
| `ERROR` | Constraint violation - must fix |
| `WARNING` | Critique violation - recommendation |

## Annotations

### @ValidationContext

Class-level annotation declaring target EClass:

```java
@ValidationContext(EntityType.class)
public class EntityTypeValidations {
    // Rules apply to EntityType elements
}
```

### @Constraint

Error-level validation rule:

```java
@Constraint(name = "EntityTypeHasMapping",
            message = "Entity type must have mapping")
public ValidationRule entityTypeHasMapping() {
    return (element, ctx) -> {
        EntityType self = (EntityType) element;
        return self.getMapping() != null
            ? ValidationResult.pass()
            : ValidationResult.fail("Entity type: " + self.getName() + " must have mapping");
    };
}
```

### @Critique

Warning-level validation rule:

```java
@Critique(name = "EntityTypeNamesAreUnique",
          message = "Duplicate entity type name")
public ValidationRule entityTypeNamesAreUnique() {
    return (element, ctx) -> {
        // Warning-level logic
    };
}
```

### @Guard

Conditional execution predicate:

```java
@Constraint(name = "MyConstraint", message = "...")
@Guard(method = "hasContainer")
public ValidationRule myConstraint() {
    return (element, ctx) -> {
        // Only runs if hasContainer returns true
    };
}

public boolean hasContainer(EObject element, ValidationContext ctx) {
    return element.eContainer() != null;
}
```

### @Satisfies

Constraint dependency declaration:

```java
@Constraint(name = "BindingIsValid", message = "...")
@Satisfies(constraints = {"BindingIsSetIfMapped", "ContainerHasMappingIfMapped"})
public ValidationRule bindingIsValid() {
    return (element, ctx) -> {
        // Only runs if both dependencies satisfied
    };
}
```

### @ExtensionMethod and @Cached

Extension method classes:

```java
@ExtensionMethod(EntityType.class)
public class EntityTypeExtensions {
    @Cached
    public Collection<Class> getAllSuperTypes(EntityType self) {
        // Cached per element
    }
}
```

## Writing Validation Rules

### Basic Structure

```java
@ValidationContext(EntityType.class)
public class EntityTypeValidations {

    // Guard method
    public boolean hasContainer(EObject element, ValidationContext ctx) {
        return element.eContainer() != null;
    }

    // Constraint
    @Constraint(name = "EntityTypeHasMapping",
                message = "Entity type must have mapping")
    @Guard(method = "hasContainer")
    public ValidationRule entityTypeHasMapping() {
        return (element, ctx) -> {
            EntityType self = (EntityType) element;
            
            if (self.getMapping() == null || self.getMapping().getTarget() != self) {
                return ValidationResult.fail("Entity type: " + self.getName() + " must have mapping");
            }
            return ValidationResult.pass();
        };
    }

    // Critique
    @Critique(name = "EntityTypeNamesAreUnique",
              message = "Duplicate entity type name")
    public ValidationRule entityTypeNamesAreUnique() {
        return (element, ctx) -> {
            EntityType self = (EntityType) element;
            
            boolean hasDuplicate = ctx.getAllInstances(EntityType.class).stream()
                .filter(e -> e != self)
                .anyMatch(e -> e.getName().equalsIgnoreCase(self.getName()));
            
            return hasDuplicate
                ? ValidationResult.warn("Duplicate entity type name: " + self.getName())
                : ValidationResult.pass();
        };
    }
}
```

### Rule Method Requirements

1. Return `ValidationRule`
2. Annotate with `@Constraint` or `@Critique`
3. Public, no-argument method
4. Lambda receives `(EObject element, ValidationContext ctx)`

## Constraint Dependencies

### Using @Satisfies

```java
@Constraint(name = "AbstractOperationBelongsToAbstractEntityType", message = "...")
@Satisfies(constraints = {"NamedElementHasContainer", "AbstractOperationBelongsToEntityType"})
public ValidationRule abstractOperationBelongsToAbstractEntityType() {
    return (element, ctx) -> {
        // Safe to assume container is EntityType
        EntityType container = (EntityType) self.eContainer();
        return container.isAbstract()
            ? ValidationResult.pass()
            : ValidationResult.fail("Container must be abstract");
    };
}
```

### Satisfies Cache

| State | Meaning |
|-------|---------|
| `EVALUATING` | Currently evaluating (circular protection) |
| `SATISFIED` | Constraint passed |
| `NOT_SATISFIED` | Constraint or guard failed |

## ValidationContext API

```java
public class ValidationContext {
    // Current element
    EObject getCurrentElement();
    
    // Check constraints
    boolean satisfies(String constraintName);
    boolean satisfies(EObject element, String constraintName);
    boolean allSatisfy(Collection<? extends EObject> elements, String constraintName);
    
    // Model access
    <T extends EObject> Collection<T> getAllInstances(Class<T> eClass);
    
    // Extension methods
    <T> T call(EObject target, String methodName, Object... args);
    <T> T call(String methodName, Object... args);
    
    // Helpers
    EsmUtils getEsmUtils();
    ResourceSet getResourceSet();
}
```

## Running Validation

```java
// Simple validation
EsmValidator.validateEsm(log, esmModel);

// With expected errors/warnings (testing)
EsmValidator.validateEsm(log, esmModel,
    ImmutableList.of("ExpectedError1"),
    ImmutableList.of("ExpectedWarning1"));

// With parallel execution
EsmValidator.validateEsm(log, esmModel,
    expectedErrors, expectedWarnings, true);
```

| Mode | Description | Use Case |
|------|-------------|----------|
| Sequential | Single-threaded | Debugging, deterministic |
| Parallel | Multi-threaded | Production, large models |

## EVL to Java Migration

### Translation Patterns

| EOL | Java |
|-----|------|
| `self.property` | `self.getProperty()` |
| `self.property.isDefined()` | `self.getProperty() != null` |
| `collection.exists(x \| cond)` | `collection.stream().anyMatch(x -> cond)` |
| `collection.forAll(x \| cond)` | `collection.stream().allMatch(x -> cond)` |
| `collection.select(x \| cond)` | `collection.stream().filter(x -> cond).collect(...)` |
| `collection.collect(x \| x.prop)` | `collection.stream().map(x -> x.getProp()).collect(...)` |
| `collection.excluding(self)` | `collection.stream().filter(x -> x != self)` |
| `ESM!Type.all` | `ctx.getAllInstances(Type.class)` |
| `self.satisfies("Constraint")` | `ctx.satisfies("Constraint")` |
| `self.isKindOf(ESM!Type)` | `self instanceof Type` |

### Example Translation

**EVL:**
```evl
context ESM!EntityType {
    constraint EntityTypeHasMapping {
        guard: self.satisfies("NamedElementHasContainer")
        check: self.mapping.isDefined() and self.mapping.target = self
        message: "Entity type: " + self.name + " must have mapping"
    }
}
```

**Java:**
```java
@ValidationContext(EntityType.class)
public class EntityTypeValidations {

    @Constraint(name = "EntityTypeHasMapping",
                message = "Entity type must have mapping")
    @Satisfies(constraints = "NamedElementHasContainer")
    public ValidationRule entityTypeHasMapping() {
        return (element, ctx) -> {
            EntityType self = (EntityType) element;
            boolean isValid = self.getMapping() != null 
                && self.getMapping().getTarget() == self;
            return isValid
                ? ValidationResult.pass()
                : ValidationResult.fail("Entity type: " + self.getName() + " must have mapping");
        };
    }
}
```

## Best Practices

### 1. Keep Rules Focused

```java
// Good: Single responsibility
@Constraint(name = "NameNotEmpty", message = "...")
public ValidationRule nameNotEmpty() { ... }

@Constraint(name = "NameStartsWithLetter", message = "...")
public ValidationRule nameStartsWithLetter() { ... }
```

### 2. Use @Satisfies for Dependencies

```java
// Good: Explicit dependency
@Constraint(name = "BindingIsValid", message = "...")
@Satisfies(constraints = "ContainerHasMapping")
public ValidationRule bindingIsValid() {
    return (element, ctx) -> {
        // Safe: ContainerHasMapping ensures mapping exists
        Mapping mapping = self.eContainer().getMapping();
    };
}
```

### 3. Reuse Guard Methods

```java
public boolean guardAbstractOperation(EObject element, ValidationContext ctx) {
    return ((Operation) element).getOperationType() == OperationType.ABSTRACT;
}

@Constraint(name = "Rule1", message = "...")
@Guard(method = "guardAbstractOperation")
public ValidationRule rule1() { ... }

@Constraint(name = "Rule2", message = "...")
@Guard(method = "guardAbstractOperation")
public ValidationRule rule2() { ... }
```

### 4. Provide Clear Error Messages

```java
// Good: Informative
ValidationResult.fail(
    "Entity type: " + self.getName() + 
    " in model " + model.getName() + 
    " must have mapping pointing to itself"
);

// Bad: Vague
ValidationResult.fail("Invalid mapping");
```

### 5. Document EVL Source

```java
/**
 * EVL: EntityTypeHasMapping
 * 
 * constraint EntityTypeHasMapping {
 *     guard: self.satisfies("NamedElementHasContainer")
 *     check: self.mapping.isDefined() and self.mapping.target = self
 *     message: "Entity type: " + self.name + " must have mapping"
 * }
 */
@Constraint(name = "EntityTypeHasMapping", message = "...")
public ValidationRule entityTypeHasMapping() { ... }
```

## Complete Example

```java
@ValidationContext(EntityType.class)
public class EntityTypeValidations {

    // Guard
    public boolean hasContainer(EObject element, ValidationContext ctx) {
        return element.eContainer() != null;
    }

    // Constraint
    @Constraint(name = "EntityTypeHasMapping",
                message = "Entity type must have mapping")
    @Guard(method = "hasContainer")
    public ValidationRule entityTypeHasMapping() {
        return (element, ctx) -> {
            EntityType self = (EntityType) element;
            if (self.getMapping() == null || self.getMapping().getTarget() != self) {
                return ValidationResult.fail(
                    "Entity type: " + self.getName() + " must have mapping"
                );
            }
            return ValidationResult.pass();
        };
    }

    // Constraint with dependency
    @Constraint(name = "InheritanceIsNotRecursive",
                message = "Circular inheritance detected")
    public ValidationRule inheritanceIsNotRecursive() {
        return (element, ctx) -> {
            EntityType self = (EntityType) element;
            Collection<EntityType> superTypes = ctx.getEsmUtils().getAllSuperTypes(self);
            
            return superTypes.contains(self)
                ? ValidationResult.fail("Entity type: " + self.getName() + " has circular inheritance")
                : ValidationResult.pass();
        };
    }

    // Critique
    @Critique(name = "EntityTypeNamesAreUnique",
              message = "Duplicate entity type names found")
    public ValidationRule entityTypeNamesAreUnique() {
        return (element, ctx) -> {
            EntityType self = (EntityType) element;
            
            boolean hasDuplicate = ctx.getAllInstances(EntityType.class).stream()
                .filter(e -> e != self)
                .anyMatch(e -> e.getName().equalsIgnoreCase(self.getName()));

            return hasDuplicate
                ? ValidationResult.warn("Duplicate entity type name: " + self.getName())
                : ValidationResult.pass();
        };
    }
}
```

## Test Example

```java
@Test
void testEntityTypeHasMapping() throws Exception {
    EntityType entityType = newEntityTypeBuilder()
        .withName("MyEntity")
        .build();  // No mapping - should fail

    Model m = newModelBuilder()
        .withName("M")
        .withElements(ImmutableList.of(entityType))
        .build();

    esmModel.addContent(m);
    
    runJavaValidation(
        ImmutableList.of("EntityTypeHasMapping"),
        ImmutableList.of("AtLeastOneActorIsDefined")
    );
}
```

## See Also

- [Validation README](README.md) - General validation documentation
- [Epsilon Documentation](https://eclipse.dev/epsilon/) - Official Epsilon platform documentation
