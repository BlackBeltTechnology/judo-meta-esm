## Context

The `esm.odesign` Sirius designer file contains 2,519 AQL expressions defining diagram behavior, labels, preconditions, and tool operations. Many expressions contain complex logic that should be in Java for better maintainability.

### Current Architecture
```
esm.odesign (XML)
    └── AQL expressions (inline)
            ├── Simple: aql:self.name
            ├── Complex: aql:if self.oclIsKindOf(X) then ... else ... endif
            └── Calls Services.java methods
                    
Services.java
    └── ~100 existing service methods
```

### Target Architecture
```
esm.odesign (XML)
    └── AQL expressions (thin wrappers)
            ├── Simple: aql:self.name (unchanged)
            ├── Service calls: aql:self.getConditionalLabel()
            └── All logic delegated to Services.java
                    
Services.java
    └── ~200 service methods (all logic here)
```

## Goals / Non-Goals

**Goals:**
- Move complex AQL logic to Java service methods
- Improve maintainability and testability
- Keep `aql:` prefix for IDE support and flexibility
- Maintain backward compatibility

**Non-Goals:**
- Switch to `service:` prefix (too limited)
- Rewrite all expressions (keep simple ones as-is)
- Change runtime behavior

## Decisions

### Decision 1: Keep `aql:` prefix
- **Why**: `service:` prefix doesn't support complex expressions or computed parameters
- **Trade-off**: Slightly more verbose but much more flexible

### Decision 2: Expression categories to migrate

| Migrate | Keep As-Is |
|---------|------------|
| Conditionals (`if/then/else`) | Simple variable refs (`aql:self`) |
| Complex collection chains | Constants (`aql:true`, `aql:Sequence{...}`) |
| Multi-step type operations | Single property access (`aql:self.name`) |
| Repeated patterns (>3 uses) | Existing service calls |

### Decision 3: Naming conventions for new services

```java
// Precondition checks: is* or can*
public static boolean isEntityMember(DataFeatureReference self)
public static boolean canCreateAttribute(TransferObjectType self)

// Label generators: get*Label or get*Display
public static String getConditionalLabel(VisualElement self)

// Candidate providers: get*Candidates
public static List<DataFeature> getAttributeBindingCandidates(DataMember self)

// Value transformers: to* or format*
public static String toCardinalityString(RelationFeature self)
```

### Decision 4: Migration order

1. **High-value first**: Expressions used >5 times
2. **Complexity next**: Long conditional chains
3. **Related groups**: All expressions for a single tool/mapping together

## Risks / Trade-offs

| Risk | Mitigation |
|------|------------|
| Breaking existing diagrams | Test each diagram type after migration |
| Performance regression | Java methods are typically faster than AQL |
| Service class becomes too large | Organize by domain (TypeServices, UiServices, etc.) later if needed |

## Migration Plan

### Phase 1: High-frequency patterns (50+ uses)
- `aql:if candidate then 'Yes' else 'No' endif` → `aql:self.toBooleanLabel(candidate)`
- `aql:self.oclAsType(X).getDisplayLabel()` → `aql:self.getTypedDisplayLabel()`

### Phase 2: Precondition expressions
- All `preconditionExpression` with conditionals
- All `isEnabledExpression` with complex logic

### Phase 3: Candidate expressions  
- All `candidatesExpression` with collection operations
- All `*FinderExpression` with complex queries

### Phase 4: Label expressions
- All computed labels with conditionals
- All context-dependent labels

### Phase 5: Validation
- Test all diagram types
- Test all tree representations
- Test all table representations

## Open Questions

1. **Should Services.java be split?** - Defer until after migration; split if >500 methods
2. **Unit tests for services?** - Yes, add tests for new methods in `model-test/`
