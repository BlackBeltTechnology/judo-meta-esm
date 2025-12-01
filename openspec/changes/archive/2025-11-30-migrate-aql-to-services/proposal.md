# Change: Migrate AQL Expressions to Java Services

## Why

Currently, the `esm.odesign` file contains **2,519 AQL expressions** (1,049 unique) with complex inline logic. This creates several issues:

1. **Maintainability**: Complex expressions are difficult to read, test, and modify
2. **Reusability**: Similar logic is duplicated across expressions
3. **Debugging**: Errors in AQL expressions are hard to trace
4. **Performance**: Some complex expressions could be optimized in Java
5. **Type Safety**: Java provides compile-time type checking

## Research Findings

Sirius supports two approaches for calling Java services:

### Option 1: `aql:` prefix (Current + Recommended)
```xml
labelExpression="aql:self.getDisplayLabel()"
```
- Full AQL expression support
- Can combine service calls with AQL operators
- Recommended since Sirius 3.1
- Better IDE support and validation

### Option 2: `service:` prefix (Legacy/Simple)
```xml
labelExpression="service:getDisplayLabel"
```
- Direct service invocation (no parentheses)
- Parameters must be variables only (no expressions)
- Fastest for simple cases but limited flexibility
- No complex expressions support

**Recommendation**: Keep `aql:` prefix but move logic to Services.java methods. The `aql:` expressions become thin wrappers calling Java services.

## Existing Java Service Classes

The project already has **two Java service classes** with utility methods:

### 1. `Services.java` (Designer-specific)
**Location**: `designer/src/main/java/hu/blackbelt/judo/meta/esm/designer/Services.java`

Contains ~100 methods for Sirius designer operations:
- UI operations: `showMessageDialog()`, `showConfirmDialog()`
- CRUD operations: `createEntity()`, `createAttribute()`, `deleteClass()`
- Navigation: `navigateToClassTree()`, `navigateToFormTree()`
- Model queries: `getModel()`, `getAllInstancesOf()`, `getUniqueName()`
- UI helpers: `addDataField()`, `addDataColumn()`, `setDefaultIcon()`

### 2. `EsmUtils.java` (Model utilities)
**Location**: `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/EsmUtils.java`

Contains ~80 static utility methods for model operations:
- FQN helpers: `getNamespaceElementFQName()`, `getTransferOperationFQName()`
- Type hierarchy: `getAllSuperTypes()`, `getAllDataMembers()`, `getAllRelationFeatures()`
- Inheritance: `getInheritedAttributeNames()`, `getInheritedOperationNames()`
- Validation: `isRegex()`, `isStored()`, `isContainment()`
- CRUD support: `isCreateSupported()`, `isUpdateSupported()`, `isDeleteSupported()`
- UI utilities: `fixTransferUi()`, `sortModelElements()`, `sortClassFeatures()`
- Access analysis: `getAllExposedTransferObjectTypesFromAccessPoint()`

**Note**: `EsmUtils` methods can be called from AQL via `Services.java` wrapper methods or directly if registered.

## XML Encoding in AQL Expressions

**IMPORTANT**: Since AQL expressions are extracted from XML (odesign files), they contain XML-encoded characters that must be decoded before processing or comparison.

### Common XML Entity Encodings

| XML Entity | Decoded Character | AQL Usage |
|------------|-------------------|-----------|
| `&lt;` | `<` | Less-than comparison |
| `&gt;` | `>` | Greater-than comparison |
| `&amp;` | `&` | Logical AND (rare in AQL) |
| `&quot;` | `"` | String literals |
| `&apos;` | `'` | String literals |

### Examples from esm.odesign

**Encoded (in XML):**
```xml
conditionExpression="aql:attr &lt;> null"
predicateExpression="aql:self.output &lt;> null"
viewConditionExpression="aql:self.getMember().memberType &lt;> structure::MemberType::TRANSIENT"
```

**Decoded (actual AQL):**
```
aql:attr <> null
aql:self.output <> null
aql:self.getMember().memberType <> structure::MemberType::TRANSIENT
```

### Migration Considerations

1. **When extracting expressions**: Decode XML entities before analysis
2. **When comparing expressions**: Compare decoded forms to find duplicates
3. **When writing service methods**: Use decoded operators (`<>`, `<`, `>`)
4. **When updating odesign**: Re-encode if editing XML directly

### Decoding Approach

```java
// Pseudo-code for decoding
String decoded = expression
    .replace("&lt;", "<")
    .replace("&gt;", ">")
    .replace("&amp;", "&")
    .replace("&quot;", "\"")
    .replace("&apos;", "'");
```

## Current Expression Categories

| Category | Count | Example | Migration Strategy |
|----------|-------|---------|-------------------|
| Simple variable refs | 184 | `aql:self`, `aql:newValue` | Keep as-is |
| Constants/Literals | 180 | `aql:true`, `aql:Sequence{...}` | Keep as-is |
| Type operations | ~300 | `aql:self.oclAsType(Type)` | Wrap in typed service methods |
| Service calls | ~400 | `aql:self.getDisplayLabel()` | Already in Services.java |
| Collection ops | ~200 | `aql:items->select(...)` | Move complex logic to services |
| Conditionals | ~150 | `aql:if x then y else z endif` | Move to service methods |
| Complex expressions | ~1100 | Combinations of above | Refactor to service calls |

## What Changes

1. **Add new service methods** to `Services.java` for complex expression logic
2. **Reuse existing `EsmUtils` methods** where applicable (wrap or delegate)
3. **Replace complex AQL expressions** with simple service calls
4. **Keep simple expressions** (variable refs, constants, basic navigation)
5. **Document the migration pattern** for future expressions

### Examples of Migration

**Before:**
```xml
preconditionExpression="aql:self.getMember().memberType == structure::MemberType::MAPPED and self.getMember().isReadOnly()"
```

**After:**
```xml
preconditionExpression="aql:self.isMappedAndReadOnly()"
```

**Service method:**
```java
public static boolean isMappedAndReadOnly(DataFeatureReference self) {
    DataMember member = self.getMember();
    return member.getMemberType() == MemberType.MAPPED && member.isReadOnly();
}
```

### Leveraging EsmUtils

Many complex expressions can delegate to existing `EsmUtils` methods:

```java
// In Services.java - delegate to EsmUtils
public static boolean isStoredRelation(RelationFeature self) {
    return EsmUtils.isStored(self);
}

public static Set<TransferObjectType> getExposedTypes(TransferObjectType self) {
    return EsmUtils.getAllExposedTransferObjectTypesFromAccessPoint(self);
}
```

## Impact

- Affected files:
  - `designer/src/main/java/hu/blackbelt/judo/meta/esm/designer/Services.java` - Add ~50-100 new methods
  - `designer/description/esm.odesign` - Simplify ~1000+ expressions
- Leverage existing `EsmUtils.java` methods where possible
- No breaking changes to model or generated code
- Backward compatible (expressions still work via `aql:` prefix)

## Potential Inconsistencies Between Services.java and EsmUtils.java

**IMPORTANT**: During migration, the following methods with similar names/purposes exist in both files. These should be audited for logic differences that may indicate bugs or inconsistencies:

### 1. `getModel(EObject)` - Different implementations

| File | Implementation |
|------|----------------|
| **Services.java:424** | `return (Model)EcoreUtil.getRootContainer(self);` |
| **EsmUtils.java:119** | Iterates up `eContainer()` chain until finding `Model` |

**Risk**: `EcoreUtil.getRootContainer()` may return different results than manual traversal in edge cases (e.g., proxy objects, cross-resource references).

### 2. `getAllSuperTypes(Class)` - Different locations

| File | Implementation |
|------|----------------|
| **Services.java** | Uses `self.getAllSuperClasses()` (calls model method) |
| **EsmUtils.java:193** | Manually traverses `getGeneralizations()` recursively |

**Risk**: May produce different ordering or handle circular references differently.

### 3. `sortClassFeatures(Class)` - Duplicate wrapper

| File | Implementation |
|------|----------------|
| **Services.java:2498** | Delegates to `EsmUtils.sortClassFeatures(clazz)` |
| **EsmUtils.java:1673** | Contains the actual implementation |

**Status**: Correctly delegated, no inconsistency.

### 4. `getAllOperations(TransferObjectType)` - Commented out in Services.java

| File | Status |
|------|--------|
| **Services.java:1273** | Commented out, with comment "// ******" |
| **EsmUtils.java:532** | Active implementation |

**Risk**: Commented code in Services.java suggests a previous implementation that may have differed. Should verify the model's `getAllOperations()` matches EsmUtils behavior.

### 5. `getAccessibleTransferObjects` vs `getAllExposedTransferObjectTypesFromAccessPoint`

| File | Method |
|------|--------|
| **Services.java:1223** | `getAccessibleTransferObjects(ActorType)` - traverses accesses and principal |
| **EsmUtils.java:744** | `getAllExposedTransferObjectTypesFromAccessPoint(TransferObjectType)` - requires `isAccesspoint()` |

**Risk**: Different entry points and preconditions. Services includes principal, EsmUtils requires accesspoint flag.

### 6. CRUD Support Methods

| Method | Services.java | EsmUtils.java |
|--------|--------------|---------------|
| `isCreateSupported` | Not present | Line 1219 |
| `isUpdateSupported` | Not present | Line 1234 |
| `isDeleteSupported` | Not present | Line 1246 |

**Note**: EsmUtils has the authoritative implementations. During migration, ensure AQL expressions use these rather than inline logic.

### 7. `fixTransferUi(TransferObjectType)`

| File | Usage |
|------|-------|
| **Services.java:234** | `updateRepresentations()` calls `EsmUtils.fixTransferUi(self)` |
| **EsmUtils.java:1624** | Contains the implementation |

**Status**: Correctly delegated.

### 8. EMF Generated Model Code

**IMPORTANT**: The Ecore model generates Java code that may contain methods with similar functionality to Services.java and EsmUtils.java. These generated methods should also be audited:

| Generated Class | Example Methods |
|-----------------|-----------------|
| `TransferObjectType` | `getAllAttributes()`, `getAllRelations()`, `getAllOperations()`, `isMapped()` |
| `Class` | `getAllSuperClasses()`, `getSelfAndAllSubClasses()` |
| `NamedElement` | `getFQName()`, `getUniqueName()` |
| `RelationFeature` | `isComposition()`, `isAggregation()` |
| `DataMember` | `isRequired()`, `isReadOnly()` |

**Risk**: AQL expressions may call generated model methods directly (e.g., `aql:self.getAllAttributes()`), while Services.java or EsmUtils.java have wrapper methods with slightly different logic (e.g., filtering, null-safety, or additional processing).

**Examples of potential conflicts:**
- `self.getAllOperations()` (generated) vs `EsmUtils.getAllOperations(self)` (manual implementation)
- `self.isMapped()` (generated) vs custom mapping checks in Services.java
- `self.getFQName()` (generated) vs `EsmUtils.getNamespaceElementFQName(self)`

**Audit approach:**
1. List all generated model methods used in AQL expressions
2. Compare with EsmUtils.java and Services.java equivalents
3. Document any semantic differences
4. Decide which implementation should be authoritative
5. Update AQL expressions to use consistent method source

### Recommended Actions During Migration

1. **Consolidate duplicates**: Where Services.java has inline logic that EsmUtils already provides, refactor to delegate
2. **Audit `getModel()`**: Test both implementations with edge cases to ensure consistency
3. **Document differences**: For intentionally different behavior, add comments explaining why
4. **Create bug report**: If logic differs unintentionally, create separate issue to fix
5. **Audit generated model methods**: Compare generated EMF methods with EsmUtils/Services equivalents

## Migration Phases

1. **Phase 1**: Identify and categorize all expressions (DONE in analysis)
2. **Phase 2**: Audit EsmUtils for reusable methods
3. **Phase 2.1**: **Audit similar methods for inconsistencies** (Services.java vs EsmUtils.java)
4. **Phase 2.2**: **Audit generated EMF model methods** for conflicts with EsmUtils/Services
5. **Phase 3**: Create service methods for repeated patterns (delegate to EsmUtils where possible)
6. **Phase 4**: Migrate complex conditional expressions
7. **Phase 5**: Migrate complex collection expressions
8. **Phase 6**: Migrate type-heavy expressions
9. **Phase 7**: Validate and test all diagrams
