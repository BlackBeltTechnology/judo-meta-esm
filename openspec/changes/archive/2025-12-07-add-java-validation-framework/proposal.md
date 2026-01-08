# Change: Add Java-Based Validation Framework

## Why

The current ESM model validation uses EVL (Epsilon Validation Language) which:
- Requires the Epsilon runtime dependency
- Has limited IDE support for debugging and refactoring
- Cannot be easily extended or customized in pure Java
- Makes it difficult to integrate with Java-based tooling and IDEs
- Has performance overhead from script interpretation

A native Java validation framework will provide:
- Better IDE integration (debugging, code completion, refactoring)
- Improved performance through native compilation
- Easier maintenance by Java developers
- Type-safe validation rules
- Seamless integration with existing EsmUtils helper methods
- Parallelizable lambda/Stream processing in validators for better performance on large models

## What Changes

### New Components

1. **Annotation-based validation rules** - Constraints and critiques defined via Java annotations
2. **Validation context system** - Type-safe context binding for EClass types
3. **Guard functional interface** - Conditional evaluation of validation rules
4. **Validation result model** - Structured output with message, context, and severity
5. **Validation registry** - Classpath scanning and rule registration
6. **Parallel execution engine** - Job-based parallel validation with dependency handling
7. **Satisfies mechanism** - Cross-constraint dependency resolution with caching
8. **Pre/post hooks** - Lifecycle callbacks for validation setup and teardown

### Modified Components

1. **model-test module** - Duplicate all EVL validation tests for Java validation
2. **EsmUtils** - May need minor extensions for validation support

### **BREAKING** Changes

- None - EVL validation remains available alongside Java validation

## Impact

- **Affected specs**: New capability `java-validation`
- **Affected code**:
  - `model/src/main/java/hu/blackbelt/judo/meta/esm/validation/` (new package)
  - `model-test/src/test/java/hu/blackbelt/judo/meta/esm/` (new test classes)
- **Dependencies**: No new external dependencies required (uses standard Java annotations and reflection)

## Performance Benchmarking Results

Performance comparison test between EVL and Java validation has been implemented in `EsmValidationPerformanceTest.java`.

### Test Setup
- 100 EntityTypes with self-mappings
- 5 attributes per entity
- 2 relations per entity
- 50 TransferObjectTypes mapped to entities
- Operations on every 5th entity
- 1 ActorType with principal
- **Total: 1179 model elements**

### Results

| Validator | Average | Min | Max | Speedup vs EVL |
|-----------|---------|-----|-----|----------------|
| **EVL** | 1192.60 ms | 1133 ms | 1261 ms | - |
| **Java Sequential** | 144.80 ms | 140 ms | 148 ms | **8.24x faster** |
| **Java Parallel** | 307.20 ms | 280 ms | 320 ms | 3.88x faster |

### Key Findings

1. **Java Sequential validation is 8.24x faster than EVL** - No interpretation overhead
2. **Parallel mode has overhead on small models** - Thread coordination costs exceed benefits for ~1000 elements
3. **Throughput**: Java processes 8.14 elements/ms vs EVL's 0.99 elements/ms
4. **Consistency**: Java validation has much tighter min/max variance (8ms vs 128ms)
