# Tasks: Services.java Code Consolidation

## Summary of Completed Work

### Phase 1: Initial Consolidations
- [x] Extract `getIconNameForDataType(DataType)` - consolidates 3 setDefaultIcon methods
- [x] Extract `getDefaultFilterOperationForDataType(DataType)` - consolidates filter operation logic
- [x] Extract `buildLabelWithContainer(String, EObject)` - consolidates 5 label methods

### Phase 2: Comprehensive Analysis

#### Priority 1: EsmUtils Duplicates Analysis
- [x] `getModel` - **Keep**: Services.java adds `checkLoaded()` validation, EsmUtils version is different implementation
- [x] `getAllOperations` - **No action**: Already commented out in Services.java
- [x] `getNamedElementFQName` - **Keep**: Different purpose (AQL adapter vs manual builder)

#### Priority 2: Internal Duplicates Removed
- [x] Removed `getDataFeatureMember` - duplicate of `getDataFeatureReferenceMember`
- [x] Removed `getRelationFeatureMember` - duplicate of `getRelationFeatureReferenceMember`
- [x] Removed `isContainer` - duplicate of `isContainerType`
- [x] Removed `isTabular` - duplicate of `isTabularType`
- [x] Removed `getDataMemberDisplayLabel` - duplicate of `getDataMemberDisplayLabelIfApplicable`
- [x] Removed `getRelationFeatureSimpleDisplayLabel` - duplicate of `getRelationFeatureSimpleDisplayLabelIfApplicable`

#### Extracted Helpers
- [x] Extract `buildPageName(String, String)` - consolidates page name pattern
- [x] Extract `getRelationPropertyOrNA(EObject, Predicate)` - consolidates OrNA methods

### Verification (Phase 2)
- [x] Designer module compiles successfully
- [x] All model tests pass

---

## Phase 3: Move Model-Related Methods to EsmUtils (COMPLETED)

Methods that query/set model state and don't interact with Sirius elements moved to EsmUtils.
Services.java keeps a thin wrapper that calls `checkLoaded()` then delegates to EsmUtils.

### Batch 1: Core Model Query Methods
- [x] `getApplicableAnnotations(EObject)` - moved to EsmUtils
- [x] `getAllInstancesOf(EObject, EClassifier)` - moved to EsmUtils
- [x] `getNamedMetaClasses(EObject)` - moved to EsmUtils

### Batch 2: Unique Name Methods
- [x] `getUniqueName(NamedElement)` - moved to EsmUtils
- [x] `getUniqueName(ReferenceTypedElement)` - moved to EsmUtils
- [x] `getUniqueName(Class)` - moved to EsmUtils
- [x] `isUniqueName(NamedElement)` - moved to EsmUtils
- [x] `isUniqueNameInClass(NamedElement, Class)` - moved to EsmUtils
- [x] `getNextOrdinal(EnumerationMember)` - moved to EsmUtils

### Batch 3: Reference Check Methods
- [x] `isReferred(Primitive)` - moved to EsmUtils
- [x] `isReferred(Unit)` - moved to EsmUtils
- [x] `isReferred(Measure)` - moved to EsmUtils

### Verification (Phase 3)
- [x] Model module compiles successfully
- [x] Designer module compiles successfully
- [x] All 143 model tests pass

---

## Phase 3 Summary

| Method | Lines Moved to EsmUtils |
|--------|------------------------|
| `getApplicableAnnotations` | ~15 |
| `getAllInstancesOf` | ~17 |
| `getNamedMetaClasses` | ~20 |
| `getUniqueName` (3 overloads) | ~15 |
| `isUniqueName` | ~12 |
| `isUniqueNameInClass` | ~15 |
| `getNextOrdinal` | ~15 |
| `isReferred` (3 overloads) | ~45 |

**Phase 3 total: 12 methods moved, ~150 lines of logic moved to EsmUtils**

---

## Phase 2 Consolidation Summary

| Helper Method | Location | Replaces | Lines Saved |
|--------------|----------|----------|-------------|
| `getIconNameForDataType` | Services.java | 3 setDefaultIcon methods | ~40 |
| `getDefaultFilterOperationForDataType` | Services.java | setDefaultFilterOperationType | ~15 |
| `buildLabelWithContainer` | Services.java | 5 label methods | ~25 |
| `buildPageName` | Services.java | 7 page name patterns | ~14 |
| `getRelationPropertyOrNA` | Services.java | 3 OrNA methods | ~18 |
| Removed duplicates | Services.java | 6 duplicate methods | ~70 |

**Phase 2 total lines reduced: ~180+ lines**

---

---

## Phase 4: Move Model Manipulation Methods to EsmUtils (COMPLETED)

- [x] All 22 methods moved as documented in proposal.md

---

## Phase 5: Move UI Element Handler Methods to EsmUtils (COMPLETED)

### Batch 5.1: UI Factory Methods (15 methods) - COMPLETED
- [x] All 15 methods moved to EsmUtils

### Batch 5.2: Binding Methods (6 methods) - COMPLETED
- [x] All 6 methods moved to EsmUtils

### Batch 5.3: Query/Selection Methods (36 methods) - COMPLETED
- [x] 34 methods moved to EsmUtils
- [x] `getRepresentationTypes(TabularReferenceField)` - Now delegates to EsmUtils
- [x] `getRepresentationTypes(TransferObjectTable)` - Now delegates to EsmUtils

### Batch 5.4: Copy/Fix UI Reference Methods (7 methods) - COMPLETED
- [x] `copyContainers(List, Container)` - Moved to EsmUtils
- [x] `copyContainer(Container, Container)` - Moved to EsmUtils
- [x] `getDataFeatureReferenceForType(TransferObjectType, DataFeature)` - Moved to EsmUtils
- [x] `getRelationFeatureReferenceForType(TransferObjectType, RelationFeature)` - Moved to EsmUtils
- [x] `fixTabularColumns(Tabular, TransferObjectType)` - Moved to EsmUtils
- [x] `fixTabularFilters(Tabular, TransferObjectType)` - Moved to EsmUtils
- [x] `fixReferences(Component, TransferObjectType)` - Moved to EsmUtils

### Batch 5.5: Orchestration Methods (8 methods) - COMPLETED
- [x] 7 methods moved to EsmUtils
- [x] `addTransferObjectType` kept in Services.java (calls Sirius APIs)

### Batch 5.6: Helper Methods (7 methods) - COMPLETED
- [x] 4 methods moved to EsmUtils
- [x] 2 private helpers kept in Services.java (internal use only)
- [x] `updateOperartionMenuItemOperationName(MenuItemOperation, Operation)` - Moved to EsmUtils (as `updateOperationMenuItemOperationName`)

---

## Phase 5 Summary

All 10 leftover methods have been moved to EsmUtils:

| # | Method | Status |
|---|--------|--------|
| 1 | `getRepresentationTypes(TabularReferenceField)` | ✅ Delegating to EsmUtils |
| 2 | `getRepresentationTypes(TransferObjectTable)` | ✅ Delegating to EsmUtils |
| 3 | `copyContainers(List, Container)` | ✅ Moved to EsmUtils |
| 4 | `copyContainer(Container, Container)` | ✅ Moved to EsmUtils |
| 5 | `getDataFeatureReferenceForType(TransferObjectType, DataFeature)` | ✅ Moved to EsmUtils |
| 6 | `getRelationFeatureReferenceForType(TransferObjectType, RelationFeature)` | ✅ Moved to EsmUtils |
| 7 | `fixTabularColumns(Tabular, TransferObjectType)` | ✅ Moved to EsmUtils |
| 8 | `fixTabularFilters(Tabular, TransferObjectType)` | ✅ Moved to EsmUtils |
| 9 | `fixReferences(Component, TransferObjectType)` | ✅ Moved to EsmUtils |
| 10 | `updateOperartionMenuItemOperationName(MenuItemOperation, Operation)` | ✅ Moved to EsmUtils |

**Total: ~153 lines of logic moved to EsmUtils**

### Verification
- [x] Model module compiles successfully
- [x] Designer module compiles successfully
- [x] All model tests pass
