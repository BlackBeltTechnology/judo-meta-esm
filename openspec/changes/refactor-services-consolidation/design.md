# Design: Services.java Code Consolidation

## Context
Services.java is a Sirius VSM service class with ~4500 lines after the AQL-to-services migration. Multiple methods contain repetitive patterns that can be consolidated without changing the public API.

## Goals
- Reduce code duplication in Services.java
- Improve maintainability
- Move reusable ESM model helpers to EsmUtils
- Keep all public method signatures unchanged

## Non-Goals
- Change public API signatures
- Add new features
- Modify behavior of existing methods

## Decisions

### Decision 1: Helper Method Placement
- **Services.java private helpers**: UI/Sirius-specific helpers, label formatting, icon logic
- **EsmUtils public helpers**: General ESM metamodel operations, type checking, member access patterns

**Rationale**: EsmUtils is already used for general EMF/ESM utilities. Sirius-specific code should stay in Services.java.

### Decision 2: Pattern Categories to Consolidate

#### Category A: Member Access with Null Checks (Move to EsmUtils)
Pattern: `getMember() != null && getMember().someProperty()`
Examples:
- `r.getMember() != null && r.getMember().isIsQuery()`
- `a.getMember() != null && !a.getMember().isIsQuery()`

Helper: `EsmUtils.getMemberSafe(reference)` and predicate-based filtering

#### Category B: Type Checking Patterns (Move to EsmUtils)
Pattern: `self instanceof TypeA || self instanceof TypeB`
Examples:
- Container type checks
- TransferObjectType checks
- Feature reference type checks

Helper: `EsmUtils.isAnyOf(obj, Class... types)`

#### Category C: setDefaultIcon Methods (Keep in Services.java)
Pattern: Long if-else chains checking member types and setting icons
Methods: `setDefaultIconForDataField`, `setDefaultIconForDataColumn`, `setDefaultIconForDataFilter`

Helper: `private static String getIconForDataMember(DataMember member)`

#### Category D: Label Generation Patterns (Keep in Services.java)
Pattern: `name + " : " + type + qualifier`
Methods: Various `*Label` methods with similar string building

Helper: `private static String buildLabel(String name, String type, String qualifier)`

#### Category E: Representation Check Methods (Keep in Services.java)
Pattern: All `hasNo*Representation` methods already call `hasRepresentationOfType`
Status: Already consolidated - no action needed

#### Category F: Inherited Reference Filtering (Keep in Services.java)
Pattern: Stream filter on inherited references with query/non-query check
Methods: `getInheritedNonQueryRelationReferences`, `getInheritedQueryRelationReferences`, etc.

Helper: `private static <T> List<T> filterByQuery(List<T> refs, Function<T, Boolean> isQueryGetter, boolean wantQuery)`

### Decision 3: Implementation Order
1. Start with simplest, most isolated patterns (Category B - type checking)
2. Progress to more complex patterns with dependencies
3. Run tests after each category consolidation
4. Keep changes atomic and reversible

## Risks / Trade-offs

### Risk: Breaking existing behavior
**Mitigation**: 
- Keep all public signatures unchanged
- Run model-test after each change
- Test in Eclipse designer after completion

### Risk: Over-abstraction
**Mitigation**:
- Only extract patterns that appear 3+ times
- Keep helper methods simple and focused
- Avoid deep abstraction hierarchies

## Migration Plan
1. Implement helpers incrementally
2. Update callers one category at a time
3. Build and test after each category
4. No rollback needed - each step is independent

## Open Questions
None - scope is well-defined as internal refactoring only.
