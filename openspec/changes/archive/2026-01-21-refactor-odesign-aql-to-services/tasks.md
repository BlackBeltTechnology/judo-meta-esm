# Tasks

> **Implementation Pattern**: All new methods using only ESM types go into **EsmUtils.java** (core logic). **Services.java** only contains thin delegate wrappers with `checkLoaded()`.

## 1. Add New Service Methods to EsmUtils

### 1.1 RelationFeatureReference MemberType Methods
- [x] 1.1.1 Add `hasMemberType(RelationFeatureReference self, MemberType type)` to EsmUtils
- [x] 1.1.2 Add wrapper method to Services.java
- [ ] 1.1.3 Add unit tests for the new method

### 1.2 OperationReference Type Methods
- [x] 1.2.1 Add `hasOperationType(OperationReference self, OperationType type)` to EsmUtils
- [x] 1.2.2 Add `isOperationTypeStaticOrInstance(OperationReference self)` to EsmUtils
- [x] 1.2.3 Add `isMemberInitializer(OperationReference self)` to EsmUtils
- [x] 1.2.4 Add wrapper methods to Services.java
- [ ] 1.2.5 Add unit tests for the new methods

### 1.3 DataFeatureReference Property Methods
- [x] 1.3.1 Add `isMemberRequired(DataFeatureReference self)` to EsmUtils
- [x] 1.3.2 Add `isMemberIdentifier(DataFeatureReference self)` to EsmUtils
- [x] 1.3.3 Add wrapper methods to Services.java
- [ ] 1.3.4 Add unit tests for the new methods

### 1.4 RelationFeatureReference Property Methods
- [x] 1.4.1 Add `isMemberLowerPositive(RelationFeatureReference self)` to EsmUtils
- [x] 1.4.2 Add `isMemberReverseCascadeDelete(RelationFeatureReference self)` to EsmUtils
- [x] 1.4.3 Add wrapper methods to Services.java
- [ ] 1.4.4 Add unit tests for the new methods

## 2. Update esm.odesign - Phase 1 (Use Existing Methods)

### 2.1 Replace isInTransferObjectType Patterns
- [x] 2.1.1 Replace line 158: TransferAttributeGroup precondition
- [x] 2.1.2 Replace line 222: TransferRelationGroup precondition
- [x] 2.1.3 Replace line 1969: deleteMapping precondition
- [x] 2.1.4 Replace line 1977: deleteAttribute precondition
- [x] 2.1.5 Replace line 1985: deleteRelation precondition
- [x] 2.1.6 Replace line 2953: TransferAttributeGroup precondition
- [x] 2.1.7 Replace line 3015: TransferRelationGroup precondition
- [x] 2.1.8 Replace line 4700: TransferAttributeGroup precondition
- [x] 2.1.9 Replace line 4762: TransferRelationGroup precondition
- [x] 2.1.10 Replace line 4915: TransferRelationGroup precondition

### 2.2 Replace isMemberNotQuery Patterns
- [x] 2.2.1 Replace line 799: Relation preconditionExpression (partial - keep isEnabled)
- [x] 2.2.2 Replace line 808: InheritedRelation preconditionExpression
- [x] 2.2.3 Replace line 1515: TransferRelation preconditionExpression (partial - keep isEnabled)
- [x] 2.2.4 Replace line 1523: InheritedTransferRelation preconditionExpression

## 3. Update esm.odesign - Phase 2 (Use New Methods)

### 3.1 Replace MemberType Checks (DataFeatureReference)
- [x] 3.1.1 Replace memberType != DERIVED (isEnabled check) - 3 occurrences
- [x] 3.1.2 Replace memberType == MAPPED (isEnabled check) - 4 occurrences
- [x] 3.1.3 Replace memberType == STORED predicates
- [x] 3.1.4 Replace memberType == MAPPED predicates
- [x] 3.1.5 Replace memberType == TRANSIENT predicates

### 3.2 Replace MemberType Checks (RelationFeatureReference)
- [x] 3.2.1 Replace memberType == MAPPED predicates
- [x] 3.2.2 Replace memberType == DERIVED predicates

### 3.3 Replace OperationType Checks
- [x] 3.3.1 Replace operationType == STATIC or INSTANCE (combined check)
- [x] 3.3.2 Replace operationType == STATIC predicates
- [x] 3.3.3 Replace operationType == ABSTRACT predicates
- [x] 3.3.4 Replace operationType == STATIC + initializer predicates
- [x] 3.3.5 Replace operationType == MAPPED predicates

### 3.4 Replace Property Access Patterns
- [x] 3.4.1 Replace member.lower > 0 (predicate)
- [x] 3.4.2 Replace member.reverseCascadeDelete predicates
- [x] 3.4.3 Replace member.required predicates
- [x] 3.4.4 Replace member.identifier predicates (in combined expressions)

## 4. Verification

- [x] 4.1 Run Maven build to verify compilation
- [x] 4.2 Run model-test unit tests
- [ ] 4.3 Test designer in Eclipse runtime (manual)
- [ ] 4.4 Verify all replaced expressions work identically
