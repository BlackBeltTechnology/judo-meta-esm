# Design: Java-Based Validation Framework

## Context

The ESM metamodel uses EVL (Epsilon Validation Language) for model validation. While functional, EVL has limitations:
- External dependency on Epsilon runtime
- Limited tooling support compared to Java
- Script interpretation overhead
- Difficult to debug and test in isolation

This design proposes a native Java validation framework that replicates EVL semantics while leveraging Java's type system and tooling ecosystem.

## Goals / Non-Goals

### Goals
- Provide annotation-based validation rule definition
- Support constraint (error) and critique (warning) severities
- Enable guard conditions for conditional evaluation
- Implement `satisfies()` dependency mechanism with caching
- Support parallel validation execution
- Handle pre/post lifecycle hooks
- Maintain API compatibility with existing test patterns

### Non-Goals
- Automatic EVL-to-Java transpilation
- Removal of EVL validation (both will coexist)
- UI-based validation rule editing

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                     EsmJavaValidator                             │
│  (Entry point - validates entire model)                          │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  ┌──────────────────┐    ┌──────────────────┐                   │
│  │ ValidationRegistry│    │ ValidationExecutor│                  │
│  │ - Scans classpath │    │ - Parallel jobs   │                  │
│  │ - Registers rules │    │ - Dependency mgmt │                  │
│  └────────┬─────────┘    └────────┬─────────┘                   │
│           │                       │                              │
│           ▼                       ▼                              │
│  ┌──────────────────────────────────────────────────┐           │
│  │            ValidationContext                      │           │
│  │  - Current element                                │           │
│  │  - EsmUtils instance                             │           │
│  │  - Result cache (satisfies)                      │           │
│  │  - Pre/post hooks                                │           │
│  └──────────────────────────────────────────────────┘           │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                    Validation Rules                              │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  @ValidationContext(EntityType.class)                           │
│  public class EntityTypeValidations {                           │
│                                                                  │
│      @Constraint(                                                │
│          name = "EntityTypeHasMapping",                         │
│          message = "Entity type: {name} must have mapping..."   │
│      )                                                          │
│      @Guard(method = "hasContainer")                            │
│      public ValidationRule entityTypeHasMapping() {             │
│          return (element, ctx) -> {                             │
│              EntityType e = (EntityType) element;               │
│              return e.getMapping() != null                      │
│                  && e.getMapping().getTarget() == e;            │
│          };                                                     │
│      }                                                          │
│  }                                                              │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

## Decisions

### Decision 1: Annotation-Based Rule Definition

Validation rules are defined using annotations on methods that return `ValidationRule` functional interfaces.

**Annotations:**
- `@ValidationContext(EClass.class)` - Class-level, defines the EClass type this validator handles
- `@Constraint(name, message)` - Method-level, defines an error-level rule
- `@Critique(name, message)` - Method-level, defines a warning-level rule
- `@Guard(method)` - Method-level, references a guard predicate method
- `@Satisfies(constraints)` - Method-level, declares dependency on other constraints

**Rationale:** Annotations provide compile-time validation, IDE support, and are familiar to Java developers.

**Alternatives considered:**
- XML configuration - Rejected due to verbosity and lack of type safety
- Fluent builder API - Rejected as less discoverable than annotations

### Decision 2: Functional Interface for Validation Logic

```java
@FunctionalInterface
public interface ValidationRule {
    ValidationResult validate(EObject element, ValidationContext ctx);
}

@FunctionalInterface
public interface Guard {
    boolean evaluate(EObject element, ValidationContext ctx);
}
```

**Rationale:** Functional interfaces enable lambda syntax and method references, making rules concise and testable.

### Decision 2b: Guard with Multiple Satisfies and Cross-Object Dependencies

Guards can contain multiple `satisfies()` calls combined with logical operators, and can invoke `satisfies()` on objects other than the current element (`self`).

**EVL Pattern Examples:**
```evl
// Multiple satisfies on self
guard: self.satisfies("BindingIsSetIfMapped") and self.satisfies("ContainerHasMappingIfMapped") and self.satisfies("BindingIsValid")

// Satisfies on related objects (supertypes)
guard: self.satisfies("InheritanceIsNotRecursive") and esmUtils.getAllSuperTypes(self).excluding(self).forAll(s | s.satisfies("NeedToOverrideMultipleNonStaticOperationImplementations"))

// Satisfies on collection of related objects
guard: esmUtils.getAllRelationFeatures(self).select(r | r.memberType == ESM!MemberType#MAPPED).forAll(r | r.satisfies("BindingIsSetIfMapped"))
```

**Java Guard Interface:**
```java
@FunctionalInterface
public interface Guard {
    boolean evaluate(EObject element, ValidationContext ctx);
}

// ValidationContext provides satisfies() for any element
public class ValidationContext {
    private final EsmUtils esmUtils;
    private final Map<SatisfiesKey, Boolean> satisfiesCache;
    
    /**
     * Check if a constraint is satisfied for the current element.
     */
    public boolean satisfies(String constraintName) {
        return satisfies(currentElement, constraintName);
    }
    
    /**
     * Check if a constraint is satisfied for ANY element (not just self).
     * This enables cross-object dependency checking in guards.
     */
    public boolean satisfies(EObject element, String constraintName) {
        SatisfiesKey key = new SatisfiesKey(element, constraintName);
        return satisfiesCache.computeIfAbsent(key, k -> evaluateConstraint(element, constraintName));
    }
    
    /**
     * Check if all elements in a collection satisfy a constraint.
     * Convenience method for forAll patterns.
     */
    public boolean allSatisfy(Collection<? extends EObject> elements, String constraintName) {
        return elements.stream().allMatch(e -> satisfies(e, constraintName));
    }
}
```

**Java Guard Example:**
```java
@Constraint(name = "NeedToOverrideMultipleNonStaticOperationImplementations", message = "...")
public ValidationRule needToOverrideMultipleNonStaticOperationImplementations() {
    return (element, ctx) -> {
        TransferObjectType self = (TransferObjectType) element;
        // Check logic here
        return esmUtils.getAllMultipleInheritedOperationsWithoutImplementation(self).isEmpty()
            ? ValidationResult.pass()
            : ValidationResult.fail("...");
    };
}

// Guard method supporting multiple satisfies and cross-object checks
public boolean guardNeedToOverrideMultiple(EObject element, ValidationContext ctx) {
    TransferObjectType self = (TransferObjectType) element;
    
    // self.satisfies("InheritanceIsNotRecursive")
    if (!ctx.satisfies("InheritanceIsNotRecursive")) {
        return false;
    }
    
    // esmUtils.getAllSuperTypes(self).excluding(self).forAll(s | s.satisfies("..."))
    Collection<Class> superTypes = ctx.getEsmUtils().getAllSuperTypes(self);
    superTypes.remove(self);
    return ctx.allSatisfy(superTypes, "NeedToOverrideMultipleNonStaticOperationImplementations");
}
```

**Cache Key for Cross-Object Satisfies:**
```java
public class SatisfiesKey {
    private final EObject element;
    private final String constraintName;
    
    // equals/hashCode based on element identity and constraint name
}
```

**Rationale:** EVL allows `satisfies()` on any element, not just the current context element. This is essential for validating inheritance hierarchies and related object graphs.

### Decision 3: ValidationResult as Immutable Value Object

```java
public class ValidationResult {
    private final boolean passed;
    private final String constraintName;
    private final String message;
    private final Severity severity;  // ERROR or WARNING
    private final EObject context;
    
    public static ValidationResult pass();
    public static ValidationResult fail(String message);
}
```

**Rationale:** Immutable results enable safe caching and parallel execution.

### Decision 4: Parallel Execution with Phased Dependency Resolution

The validator processes elements in parallel but handles `satisfies()` dependencies through phased execution:

1. **Phase 1**: Execute all rules without `@Satisfies` dependencies
2. **Phase 2**: Execute rules with satisfied dependencies
3. **Phase N**: Continue until all rules processed or circular dependency detected

```java
public class ValidationExecutor {
    private final ExecutorService executor;
    private final Map<String, CompletableFuture<ValidationResult>> resultCache;
    
    public List<ValidationResult> validate(Collection<EObject> elements) {
        // Phase-based execution with dependency resolution
    }
}
```

**Rationale:** Phased execution avoids deadlocks while maximizing parallelism.

**Alternatives considered:**
- Topological sort of all rules - Rejected as too complex for dynamic dependencies
- Single-threaded with lazy evaluation - Rejected due to performance impact

### Decision 5: Registry with Classpath Scanning

```java
public class ValidationRegistry {
    public void scan(String... packageNames);
    public void register(Class<?> validatorClass);
    public Collection<ValidatorDescriptor> getValidatorsFor(EClass eClass);
}
```

Uses standard Java reflection or ServiceLoader pattern for discovery.

**Rationale:** Automatic discovery reduces boilerplate configuration.

### Decision 6: Pre/Post Hook Support

```java
@ValidationContext(Model.class)
public class ModelValidations {
    
    @PreValidation
    public void setup(ValidationContext ctx) {
        // Initialize shared resources
    }
    
    @PostValidation  
    public void cleanup(ValidationContext ctx) {
        // Release resources
    }
}
```

**Rationale:** Matches EVL's `pre {}` and `post {}` blocks for initialization.

### Decision 7: Message Interpolation

Messages support placeholder syntax for dynamic values:

```java
@Constraint(
    name = "EntityTypeNamesAreUnique",
    message = "There are two or more entity types of the same name: {element.name}"
)
```

**Rationale:** Keeps messages declarative while supporting dynamic content.

### Decision 8: EOL-Style Cached Extension Methods

EOL (Epsilon Object Language) allows extending EClass types with custom methods that can be cached. The Java framework SHALL support similar extension methods with intelligent caching based on the target object and method arguments.

**EOL Pattern:**
```eol
// EOL extension method with @cached annotation
@cached
operation ESM!EntityType getAllSuperTypes(): Collection {
    // Expensive computation cached per EntityType instance
    return self.generalizations.collect(g | g.target).includingAll(
        self.generalizations.collect(g | g.target.getAllSuperTypes()).flatten()
    );
}
```

**Java Extension Method Annotation:**
```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface ExtensionMethod {
    /**
     * The EClass type this method extends.
     */
    Class<? extends EObject> value();
}

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Cached {
    /**
     * Enable caching based on self (target object) and method arguments.
     */
}
```

**Java Extension Method Example:**
```java
@ExtensionMethod(EntityType.class)
public class EntityTypeExtensions {
    
    @Cached
    public Collection<Class> getAllSuperTypes(EntityType self) {
        // Cached per EntityType instance
        return self.getGeneralizations().stream()
            .map(Generalization::getTarget)
            .flatMap(t -> Stream.concat(Stream.of(t), getAllSuperTypes(t).stream()))
            .collect(Collectors.toList());
    }
    
    @Cached
    public Collection<DataMember> getAllDataMembers(EntityType self, MemberType memberType) {
        // Cached per (EntityType, MemberType) combination
        return self.getAttributes().stream()
            .filter(a -> a.getMemberType() == memberType)
            .collect(Collectors.toList());
    }
}
```

**Cache Key Generation:**

The cache key is computed from the target object (`self`) and all method arguments using type-specific strategies:

```java
public class CacheKeyBuilder {
    
    /**
     * Build cache key from method invocation context.
     */
    public static CacheKey build(Object self, String methodName, Object... args) {
        List<Object> keyParts = new ArrayList<>();
        keyParts.add(toKeyPart(self));
        keyParts.add(methodName);
        for (Object arg : args) {
            keyParts.add(toKeyPart(arg));
        }
        return new CacheKey(keyParts);
    }
    
    /**
     * Convert argument to cache key part based on type.
     */
    private static Object toKeyPart(Object value) {
        if (value == null) {
            return NULL_MARKER;
        }
        if (value instanceof EObject) {
            // ECore object: use XMI ID (stable identifier)
            return getXmiId((EObject) value);
        }
        if (value instanceof String || value instanceof Number || 
            value instanceof Boolean || value instanceof Enum) {
            // Primitive types: use value directly
            return value;
        }
        if (value instanceof Collection) {
            // Collection: ordered list of key parts
            return ((Collection<?>) value).stream()
                .map(CacheKeyBuilder::toKeyPart)
                .collect(Collectors.toList());
        }
        if (value instanceof Map) {
            // Map: sorted by key, then process entries
            return ((Map<?, ?>) value).entrySet().stream()
                .sorted(Comparator.comparing(e -> String.valueOf(e.getKey())))
                .map(e -> Arrays.asList(toKeyPart(e.getKey()), toKeyPart(e.getValue())))
                .collect(Collectors.toList());
        }
        // Fallback: use identity hash code (not ideal, but safe)
        return System.identityHashCode(value);
    }
    
    /**
     * Get XMI ID for EObject, generating if necessary.
     */
    private static String getXmiId(EObject eObject) {
        Resource resource = eObject.eResource();
        if (resource instanceof XMIResource) {
            String id = ((XMIResource) resource).getID(eObject);
            if (id != null) {
                return id;
            }
        }
        // Fallback: use URI fragment or generate stable ID
        return EcoreUtil.getURI(eObject).toString();
    }
}
```

**Cache Key Examples:**

| Method Call | Cache Key |
|-------------|-----------|
| `getAllSuperTypes(entityA)` | `[xmiId(entityA), "getAllSuperTypes"]` |
| `getAllDataMembers(entityA, STORED)` | `[xmiId(entityA), "getAllDataMembers", STORED]` |
| `findByTypes(entityA, [type1, type2])` | `[xmiId(entityA), "findByTypes", [xmiId(type1), xmiId(type2)]]` |
| `lookup(entityA, {"key": value})` | `[xmiId(entityA), "lookup", [["key", value]]]` |

**Extension Method Registry:**
```java
public class ExtensionMethodRegistry {
    private final Map<Class<? extends EObject>, List<ExtensionMethodDescriptor>> extensions = new HashMap<>();
    private final Map<CacheKey, Object> cache = new ConcurrentHashMap<>();
    
    /**
     * Register extension methods from a class.
     */
    public void register(Class<?> extensionClass) {
        ExtensionMethod annotation = extensionClass.getAnnotation(ExtensionMethod.class);
        if (annotation != null) {
            Class<? extends EObject> targetType = annotation.value();
            for (Method method : extensionClass.getDeclaredMethods()) {
                if (Modifier.isPublic(method.getModifiers())) {
                    boolean cached = method.isAnnotationPresent(Cached.class);
                    extensions.computeIfAbsent(targetType, k -> new ArrayList<>())
                        .add(new ExtensionMethodDescriptor(method, cached));
                }
            }
        }
    }
    
    /**
     * Invoke extension method with caching if applicable.
     */
    public Object invoke(EObject target, String methodName, Object... args) {
        ExtensionMethodDescriptor descriptor = findMethod(target.getClass(), methodName, args);
        
        if (descriptor.isCached()) {
            CacheKey key = CacheKeyBuilder.build(target, methodName, args);
            return cache.computeIfAbsent(key, k -> descriptor.invoke(target, args));
        }
        
        return descriptor.invoke(target, args);
    }
    
    /**
     * Clear cache (called at end of validation run).
     */
    public void clearCache() {
        cache.clear();
    }
}
```

**Integration with ValidationContext:**
```java
public class ValidationContext {
    private final ExtensionMethodRegistry extensionRegistry;
    
    /**
     * Call cached extension method on any EObject.
     */
    public <T> T call(EObject target, String methodName, Object... args) {
        return (T) extensionRegistry.invoke(target, methodName, args);
    }
    
    /**
     * Convenience: call extension method on current element.
     */
    public <T> T call(String methodName, Object... args) {
        return call(currentElement, methodName, args);
    }
}
```

**Usage in Validation Rules:**
```java
@Constraint(name = "InheritanceIsNotRecursive", message = "...")
public ValidationRule inheritanceIsNotRecursive() {
    return (element, ctx) -> {
        EntityType self = (EntityType) element;
        
        // Call cached extension method
        Collection<Class> allSuperTypes = ctx.call(self, "getAllSuperTypes");
        
        boolean isRecursive = allSuperTypes.contains(self);
        return isRecursive 
            ? ValidationResult.fail(self.getName() + " is recursive")
            : ValidationResult.pass();
    };
}
```

**Rationale:** 
- EOL's `@cached` operation is heavily used for expensive traversals (inheritance, transitive relations)
- Caching based on XMI ID ensures stable keys even if object references change
- Argument-based caching enables parameterized extension methods
- Collection/Map key generation ensures deterministic cache hits regardless of iteration order

## Package Structure

```
model/src/main/java/hu/blackbelt/judo/meta/esm/
├── validation/
│   ├── annotation/
│   │   ├── ValidationContext.java
│   │   ├── Constraint.java
│   │   ├── Critique.java
│   │   ├── Guard.java
│   │   ├── Satisfies.java
│   │   ├── PreValidation.java
│   │   ├── PostValidation.java
│   │   ├── ExtensionMethod.java
│   │   └── Cached.java
│   ├── core/
│   │   ├── ValidationRule.java
│   │   ├── ValidationRuleBuilder.java
│   │   ├── ValidationResult.java
│   │   ├── ValidationContext.java (runtime context)
│   │   ├── ValidationRegistry.java
│   │   ├── ValidationExecutor.java
│   │   ├── Severity.java
│   │   ├── CacheKey.java
│   │   ├── CacheKeyBuilder.java
│   │   ├── ExtensionMethodRegistry.java
│   │   └── ExtensionMethodDescriptor.java
│   ├── util/
│   │   └── EolStyleCollections.java
│   ├── extensions/
│   │   ├── NamedElementExtensions.java
│   │   ├── EntityTypeExtensions.java
│   │   ├── TransferObjectTypeExtensions.java
│   │   ├── ClassExtensions.java
│   │   ├── DataMemberExtensions.java
│   │   ├── RelationFeatureExtensions.java
│   │   ├── OperationExtensions.java
│   │   └── ActorTypeExtensions.java
│   ├── rules/
│   │   ├── namespace/
│   │   │   ├── NamedElementValidations.java
│   │   │   └── ModelValidations.java
│   │   ├── structure/
│   │   │   ├── EntityTypeValidations.java
│   │   │   ├── DataMemberValidations.java
│   │   │   └── ...
│   │   ├── type/
│   │   ├── measure/
│   │   ├── operation/
│   │   ├── accesspoint/
│   │   └── ui/
│   └── EsmJavaValidator.java
└── runtime/
    └── EsmUtils.java (existing)
```

## Risks / Trade-offs

### Risk 1: Rule Migration Effort
- **Risk**: Manual translation of ~100+ EVL rules to Java
- **Mitigation**: Phased migration by category (namespace, structure, type, etc.)
- **Trade-off**: One-time effort enables long-term maintainability

### Risk 2: Performance Regression
- **Risk**: Java reflection overhead in registry scanning
- **Mitigation**: Cache descriptors after initial scan; scan once at startup
- **Trade-off**: Startup cost vs. runtime performance

### Risk 3: Circular Satisfies Dependencies
- **Risk**: Rules with circular dependencies cause infinite loops
- **Mitigation**: Detect cycles during validation phase; fail fast with clear error
- **Trade-off**: Validation complexity vs. runtime safety

### Risk 4: Message Format Compatibility
- **Risk**: EVL message format differs from Java interpolation
- **Mitigation**: Use similar placeholder syntax (`{element.name}`)
- **Trade-off**: Minor syntax differences acceptable

## Migration Plan

1. **Phase 1**: Core framework implementation (annotations, registry, executor)
2. **Phase 2**: Migrate namespace validations (namedElement.evl, model.evl)
3. **Phase 3**: Migrate structure validations (entityType.evl, dataMember.evl, etc.)
4. **Phase 4**: Migrate type validations
5. **Phase 5**: Migrate measure validations
6. **Phase 6**: Migrate operation validations
7. **Phase 7**: Migrate accesspoint validations
8. **Phase 8**: Migrate UI validations
9. **Phase 9**: Test compatibility and performance benchmarks
10. **Phase 10**: Documentation and developer guide

EVL validation remains available throughout migration for comparison.

### Decision 9: Java Lambda and Stream API for EOL-Style Processing

EVL and EOL use lambda-style collection processing. The Java framework SHALL use Java Stream API and lambda expressions to match this functional style, enabling concise and readable validation logic.

**EOL Collection Operations → Java Stream API:**

| EOL Operation | Java Stream Equivalent |
|---------------|------------------------|
| `collection.select(c \| condition)` | `collection.stream().filter(c -> condition).collect(toList())` |
| `collection.reject(c \| condition)` | `collection.stream().filter(c -> !condition).collect(toList())` |
| `collection.collect(c \| transform)` | `collection.stream().map(c -> transform).collect(toList())` |
| `collection.forAll(c \| condition)` | `collection.stream().allMatch(c -> condition)` |
| `collection.exists(c \| condition)` | `collection.stream().anyMatch(c -> condition)` |
| `collection.one(c \| condition)` | `collection.stream().filter(c -> condition).count() == 1` |
| `collection.flatten()` | `collection.stream().flatMap(Collection::stream).collect(toList())` |
| `collection.including(elem)` | `Stream.concat(collection.stream(), Stream.of(elem)).collect(toList())` |
| `collection.excluding(elem)` | `collection.stream().filter(c -> !c.equals(elem)).collect(toList())` |
| `collection.includingAll(other)` | `Stream.concat(collection.stream(), other.stream()).collect(toList())` |
| `collection.excludingAll(other)` | `collection.stream().filter(c -> !other.contains(c)).collect(toList())` |
| `collection.first()` | `collection.stream().findFirst().orElse(null)` |
| `collection.size()` | `collection.size()` or `collection.stream().count()` |
| `collection.isEmpty()` | `collection.isEmpty()` |
| `collection.notEmpty()` | `!collection.isEmpty()` |
| `collection.asSet()` | `new HashSet<>(collection)` or `collection.stream().collect(toSet())` |

**EOL Guard Patterns → Java Predicates:**

```evl
// EOL guard with multiple conditions
guard: self.container.isDefined() and self.mapping.isDefined() and 
       self.satisfies("BindingIsValid")
```

```java
// Java guard using Predicate composition
@Guard(method = "guardEntityTypeHasMapping")
public boolean guardEntityTypeHasMapping(EObject element, ValidationContext ctx) {
    EntityType self = (EntityType) element;
    return self.getContainer() != null 
        && self.getMapping() != null 
        && ctx.satisfies("BindingIsValid");
}
```

**EOL Nested Collection Operations → Java Nested Streams:**

```eol
// EOL nested collect/select
self.getAttributes().select(a | a.memberType == STORED)
    .collect(a | a.binding).select(b | b.isDefined())
```

```java
// Java equivalent with Stream API
self.getAttributes().stream()
    .filter(a -> a.getMemberType() == MemberType.STORED)
    .map(DataMember::getBinding)
    .filter(Objects::nonNull)
    .collect(Collectors.toList());
```

**Utility Methods for Common EOL Patterns:**

```java
public class EolStyleCollections {
    
    /**
     * EOL-style select: filter elements matching predicate.
     */
    public static <T> List<T> select(Collection<T> collection, Predicate<T> predicate) {
        return collection.stream().filter(predicate).collect(Collectors.toList());
    }
    
    /**
     * EOL-style reject: filter elements NOT matching predicate.
     */
    public static <T> List<T> reject(Collection<T> collection, Predicate<T> predicate) {
        return collection.stream().filter(predicate.negate()).collect(Collectors.toList());
    }
    
    /**
     * EOL-style collect: transform each element.
     */
    public static <T, R> List<R> collect(Collection<T> collection, Function<T, R> mapper) {
        return collection.stream().map(mapper).collect(Collectors.toList());
    }
    
    /**
     * EOL-style forAll: check if all elements match.
     */
    public static <T> boolean forAll(Collection<T> collection, Predicate<T> predicate) {
        return collection.stream().allMatch(predicate);
    }
    
    /**
     * EOL-style exists: check if any element matches.
     */
    public static <T> boolean exists(Collection<T> collection, Predicate<T> predicate) {
        return collection.stream().anyMatch(predicate);
    }
    
    /**
     * EOL-style one: check if exactly one element matches.
     */
    public static <T> boolean one(Collection<T> collection, Predicate<T> predicate) {
        return collection.stream().filter(predicate).count() == 1;
    }
    
    /**
     * EOL-style flatten: flatten nested collections.
     */
    public static <T> List<T> flatten(Collection<? extends Collection<T>> collections) {
        return collections.stream().flatMap(Collection::stream).collect(Collectors.toList());
    }
    
    /**
     * EOL-style including: add single element to collection.
     */
    public static <T> List<T> including(Collection<T> collection, T element) {
        return Stream.concat(collection.stream(), Stream.of(element)).collect(Collectors.toList());
    }
    
    /**
     * EOL-style excluding: remove single element from collection.
     */
    public static <T> List<T> excluding(Collection<T> collection, T element) {
        return collection.stream().filter(e -> !Objects.equals(e, element)).collect(Collectors.toList());
    }
    
    /**
     * EOL-style includingAll: merge two collections.
     */
    public static <T> List<T> includingAll(Collection<T> collection, Collection<T> other) {
        return Stream.concat(collection.stream(), other.stream()).collect(Collectors.toList());
    }
    
    /**
     * EOL-style excludingAll: remove all elements from other collection.
     */
    public static <T> List<T> excludingAll(Collection<T> collection, Collection<T> other) {
        Set<T> toExclude = new HashSet<>(other);
        return collection.stream().filter(e -> !toExclude.contains(e)).collect(Collectors.toList());
    }
}
```

**Complete Validation Rule Example with Lambda Style:**

```evl
// EVL rule
@Constraint(name = "EntityTypeNamesAreUnique")
context EntityType {
    guard: self.container.isDefined()
    
    check: 
        Model.allInstances()
            .collect(m | m.elements).flatten()
            .select(e | e.isKindOf(EntityType))
            .select(e | e.name == self.name)
            .size() == 1
    
    message: "Entity type name is not unique: " + self.name
}
```

```java
// Java equivalent with lambdas
@Constraint(
    name = "EntityTypeNamesAreUnique",
    message = "Entity type name is not unique: {element.name}"
)
@Guard(method = "hasContainer")
public ValidationRule entityTypeNamesAreUnique() {
    return (element, ctx) -> {
        EntityType self = (EntityType) element;
        
        long count = ctx.getAllInstances(Model.class).stream()
            .flatMap(m -> m.getElements().stream())
            .filter(EntityType.class::isInstance)
            .map(EntityType.class::cast)
            .filter(e -> Objects.equals(e.getName(), self.getName()))
            .count();
        
        return count == 1 
            ? ValidationResult.pass() 
            : ValidationResult.fail("Entity type name is not unique: " + self.getName());
    };
}
```

**Lambda-Based Guard Declaration:**

Guards can be declared inline using lambda expressions:

```java
// Method reference style
@Constraint(name = "MappingIsValid", message = "...")
@Guard(method = "hasMapping")
public ValidationRule mappingIsValid() { ... }

// Or inline using lambda in annotation (requires custom annotation processor)
@Constraint(name = "MappingIsValid", message = "...")
public ValidationRule mappingIsValid() {
    return ValidationRule.builder()
        .guard((self, ctx) -> ((EntityType) self).getMapping() != null)
        .check((self, ctx) -> {
            EntityType entity = (EntityType) self;
            return entity.getMapping().getTarget() == entity
                ? ValidationResult.pass()
                : ValidationResult.fail("...");
        })
        .build();
}
```

**Parallel Stream Processing for Large Collections:**

```java
// Use parallel streams for expensive validations on large collections
public ValidationRule checkAllRelationsValid() {
    return (element, ctx) -> {
        EntityType self = (EntityType) element;
        
        boolean allValid = self.getRelations().parallelStream()
            .allMatch(r -> ctx.satisfies(r, "RelationIsValid"));
        
        return allValid ? ValidationResult.pass() : ValidationResult.fail("...");
    };
}
```

**Rationale:**
- Java Stream API closely matches EOL collection operations, enabling direct translation
- Lambda expressions make validation logic concise and readable
- Method references (`Class::method`) further reduce boilerplate
- Utility class provides EOL-named methods for developers familiar with Epsilon
- Parallel streams enable performance optimization for large models

## Open Questions

1. **ServiceLoader vs. Classpath Scanning**: Should we use `ServiceLoader` for rule discovery or reflective classpath scanning?
   - ServiceLoader: Explicit registration, faster startup
   - Classpath scanning: Automatic discovery, more magic

2. **Thread Pool Configuration**: Should the executor use a fixed pool, ForkJoinPool, or configurable?

3. **Cache Invalidation**: How long should `satisfies()` results be cached? Per-validation-run or persistent?
