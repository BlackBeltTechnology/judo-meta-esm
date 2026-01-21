# Change: Replace AQL Expressions with Service Methods in esm.odesign

## Why
The esm.odesign file contains many inline AQL expressions that duplicate logic already implemented as service methods in Services.java and EsmUtils.java. This creates maintenance burden and inconsistency. Many service methods were created during the `refactor-services-consolidation` change but the odesign file was not fully updated to use them.

## What Changes
- Replace inline AQL expressions in esm.odesign with equivalent service method calls
- Focus on patterns that have existing service equivalents
- Maintain exact same behavior (no functional changes)

## Scope

### Pattern 1: Container Type Checks (11 occurrences)
**Current AQL:** `aql:self.eContainer().oclIsTypeOf(structure::TransferObjectType)`
**Service Method:** `isInTransferObjectType(self)` or context-specific methods

| Line | Context | Replacement |
|------|---------|-------------|
| 69 | conditionnalStyles predicateExpression (Operation) | Needs new method or keep AQL |
| 158 | TransferAttributeGroup preconditionExpression | `aql:self.isInTransferObjectType()` |
| 222 | TransferRelationGroup preconditionExpression | `aql:self.isInTransferObjectType()` |
| 1969 | deleteMapping precondition | `aql:self.isInTransferObjectType()` |
| 1977 | deleteAttribute precondition | `aql:self.isInTransferObjectType()` |
| 1985 | deleteRelation precondition | `aql:self.isInTransferObjectType()` |
| 2953 | TransferAttributeGroup preconditionExpression | `aql:self.isInTransferObjectType()` |
| 3015 | TransferRelationGroup preconditionExpression | `aql:self.isInTransferObjectType()` |
| 4700 | TransferAttributeGroup preconditionExpression | `aql:self.isInTransferObjectType()` |
| 4762 | TransferRelationGroup preconditionExpression | `aql:self.isInTransferObjectType()` |
| 4915 | TransferRelationGroup preconditionExpression | `aql:self.isInTransferObjectType()` |

### Pattern 2: Member Type Checks via getMember() (13+ occurrences)
**Current AQL:** `aql:self.getMember().memberType == structure::MemberType::MAPPED`
**Service Method:** `hasMemberType(self, structure::MemberType::MAPPED)` exists for DataFeatureReference

| Line | Expression | Status |
|------|------------|--------|
| 162 | `self.getMember().memberType <> structure::MemberType::DERIVED` | Can use `not hasMemberType(...)` |
| 175 | `self.getMember().memberType == structure::MemberType::MAPPED` | Can use `hasMemberType(...)` |
| 226 | `self.getMember().memberType == structure::MemberType::MAPPED` | Can use `hasMemberType(...)` |
| 715 | `self.getMember().memberType == structure::MemberType::MAPPED` | Needs RelationFeatureReference overload |
| 718 | `self.getMember().memberType == structure::MemberType::MAPPED` | Needs RelationFeatureReference overload |
| 721 | `self.getMember().memberType == structure::MemberType::MAPPED` | Needs RelationFeatureReference overload |
| 725 | `self.getMember().memberType == structure::MemberType::DERIVED` | Needs RelationFeatureReference overload |
| 748 | `self.getMember().memberType == structure::MemberType::STORED` | Can use `hasMemberType(...)` |
| 751 | `self.getMember().memberType == structure::MemberType::STORED` | Can use `hasMemberType(...)` |
| 754 | `self.getMember().memberType == structure::MemberType::MAPPED` | Can use `hasMemberType(...)` |
| 782 | `self.getMember().memberType == structure::MemberType::TRANSIENT` | Can use `hasMemberType(...)` |
| 785 | `self.getMember().memberType == structure::MemberType::TRANSIENT` | Can use `hasMemberType(...)` |
| 788 | `self.getMember().memberType <> structure::MemberType::TRANSIENT` | Can use `not hasMemberType(...)` |

### Pattern 3: Operation Type Checks (7+ occurrences)
**Current AQL:** `aql:self.getMember().operationType == operation::OperationType::STATIC`
**Service Method:** None exists - needs new methods

| Line | Expression | Proposed Method |
|------|------------|-----------------|
| 69 | `self.getMember().operationType == operation::OperationType::STATIC or ...INSTANCE` | `isOperationTypeStaticOrInstance()` |
| 758 | `self.getMember().operationType == operation::OperationType::STATIC` | `hasOperationType(self, OperationType::STATIC)` |
| 761 | `self.getMember().operationType == operation::OperationType::ABSTRACT` | `hasOperationType(self, OperationType::ABSTRACT)` |
| 764 | `self.getMember().operationType == operation::OperationType::STATIC` | `hasOperationType(self, OperationType::STATIC)` |
| 776 | `self.getMember().operationType == operation::OperationType::MAPPED` | `hasOperationType(self, OperationType::MAPPED)` |
| 1942 | `element.getMember().operationType == operation::OperationType::MAPPED` | Keep AQL (element variable) |
| 1945 | `element.getMember().operationType == operation::OperationType::STATIC or ...INSTANCE` | Keep AQL (element variable) |

### Pattern 4: Member Property Access (various)
**Current AQL:** `aql:self.getMember().required`, `aql:self.getMember().identifier`, etc.
**Service Method:** Some exist, some need creation

| Line | Property | Existing Method |
|------|----------|-----------------|
| 712 | `self.getMember().lower > 0` | None - needs `isMemberLowerPositive()` |
| 728 | `self.getMember().oclAsType(...).partner.lower > 0` | None - complex, keep AQL |
| 731 | `self.getMember().reverseCascadeDelete` | None - needs `isMemberReverseCascadeDelete()` |
| 735 | `self.getMember().reverseCascadeDelete` | None - needs `isMemberReverseCascadeDelete()` |
| 742 | `self.getMember().required` | None - needs `isMemberRequired()` |
| 748 | `self.getMember().identifier` | None - needs `isMemberIdentifier()` |

### Pattern 5: isQuery Checks (5+ occurrences)
**Current AQL:** `aql:not self.getMember().isQuery`
**Service Method:** `isMemberNotQuery()` exists

| Line | Expression | Replacement |
|------|------------|-------------|
| 799 | `not self.getMember().isQuery` | `aql:self.isMemberNotQuery()` |
| 808 | `not self.getMember().isQuery` | `aql:self.isMemberNotQuery()` |
| 1515 | `not self.getMember().isQuery` | `aql:self.isMemberNotQuery()` |
| 1523 | `not self.getMember().isQuery` | `aql:self.isMemberNotQuery()` |
| 1538 | `not a.getMember().isQuery` | Keep AQL (iterator variable) |

### Pattern 6: eContainer() Source Finder Expressions (4 occurrences)
**Current AQL:** `aql:self.getMember().eContainer()`
**Service Method:** None - these are used for Sirius edge sourceFinderExpression

| Line | Context | Action |
|------|---------|--------|
| 62 | OperationRelation sourceFinderExpression | Keep AQL (Sirius navigation) |
| 799 | Relation sourceFinderExpression | Keep AQL (Sirius navigation) |
| 808 | InheritedRelation sourceFinderExpression | Keep AQL (Sirius navigation) |
| 1515 | TransferRelation sourceFinderExpression | Keep AQL (Sirius navigation) |

## Implementation Pattern

All new methods that use only ESM types (not Sirius-specific types) must be implemented in **EsmUtils.java**. The **Services.java** class should only contain thin delegate/wrapper methods following this pattern:

```java
// In EsmUtils.java - Core implementation
public static boolean hasMemberType(RelationFeatureReference self, MemberType type) {
    // Actual logic here
    return self.getMember() != null && self.getMember().getMemberType() == type;
}

// In Services.java - Thin wrapper only
public static boolean hasMemberType(RelationFeatureReference self, MemberType type) {
    checkLoaded(self);
    return EsmUtils.hasMemberType(self, type);
}
```

This follows the established pattern from the `refactor-services-consolidation` change where:
- **EsmUtils.java**: Contains all core logic, can be used in tests and other contexts
- **Services.java**: Sirius-specific wrappers that call `checkLoaded()` and delegate to EsmUtils

Methods that require Sirius-specific types (like EObject navigation for Sirius diagrams) can remain directly in Services.java.

## Summary of Required Changes

### New Methods - Implementation Location:

All 8 methods below use only ESM types → implement in **EsmUtils.java**, add delegate wrapper in **Services.java**:

| # | Method | Purpose |
|---|--------|---------|
| 1 | `hasMemberType(RelationFeatureReference self, MemberType type)` | Overload for relations |
| 2 | `hasOperationType(OperationReference self, OperationType type)` | Operation type checks |
| 3 | `isOperationTypeStaticOrInstance(OperationReference self)` | Combined static/instance check |
| 4 | `isMemberRequired(DataFeatureReference self)` | Check member.required |
| 5 | `isMemberIdentifier(DataFeatureReference self)` | Check member.identifier |
| 6 | `isMemberLowerPositive(RelationFeatureReference self)` | Check member.lower > 0 |
| 7 | `isMemberReverseCascadeDelete(RelationFeatureReference self)` | Check reverse cascade delete |
| 8 | `isMemberInitializer(OperationReference self)` | Check operation.initializer |

### odesign Updates (can use existing methods):

1. Replace 10 occurrences of `self.eContainer().oclIsTypeOf(structure::TransferObjectType)` with `self.isInTransferObjectType()`
2. Replace 5 occurrences of `not self.getMember().isQuery` with `self.isMemberNotQuery()` where applicable
3. Replace memberType checks in DataFeatureReference contexts with `hasMemberType()`

### odesign Updates (after new methods created):

4. Replace remaining memberType checks with new `hasMemberType()` overloads
5. Replace operationType checks with new `hasOperationType()` methods
6. Replace property access patterns with new helper methods

## Impact
- Affected files: 
  - `designer/description/esm.odesign` (~50+ expression replacements)
  - `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/EsmUtils.java` (new methods)
  - `designer/src/main/java/hu/blackbelt/judo/meta/esm/designer/Services.java` (new method wrappers)
- No functional changes - pure refactoring
- Improves maintainability and consistency
