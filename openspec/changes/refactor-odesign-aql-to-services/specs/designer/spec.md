## Implementation Pattern

All service methods that use only ESM types (not Sirius-specific types) SHALL be implemented in **EsmUtils.java** with delegate wrapper methods in **Services.java** following this pattern:

- **EsmUtils.java**: Core implementation logic
- **Services.java**: Thin wrapper that calls `checkLoaded(self)` then delegates to EsmUtils

## ADDED Requirements

### Requirement: RelationFeatureReference MemberType Check
The system SHALL provide a service method `hasMemberType(RelationFeatureReference, MemberType)` that checks if a relation feature reference's member has the specified member type.

#### Scenario: Check relation member type is MAPPED
- **WHEN** `hasMemberType(relationRef, MemberType.MAPPED)` is called
- **AND** the relation member's memberType is MAPPED
- **THEN** the method returns true

#### Scenario: Check relation member type is not MAPPED
- **WHEN** `hasMemberType(relationRef, MemberType.MAPPED)` is called
- **AND** the relation member's memberType is DERIVED
- **THEN** the method returns false

### Requirement: OperationReference Type Check
The system SHALL provide a service method `hasOperationType(OperationReference, OperationType)` that checks if an operation reference's member has the specified operation type.

#### Scenario: Check operation type is STATIC
- **WHEN** `hasOperationType(opRef, OperationType.STATIC)` is called
- **AND** the operation's operationType is STATIC
- **THEN** the method returns true

#### Scenario: Check operation type is not STATIC
- **WHEN** `hasOperationType(opRef, OperationType.STATIC)` is called
- **AND** the operation's operationType is INSTANCE
- **THEN** the method returns false

### Requirement: OperationReference Static or Instance Check
The system SHALL provide a service method `isOperationTypeStaticOrInstance(OperationReference)` that checks if an operation is either STATIC or INSTANCE type.

#### Scenario: Operation is STATIC
- **WHEN** `isOperationTypeStaticOrInstance(opRef)` is called
- **AND** the operation's operationType is STATIC
- **THEN** the method returns true

#### Scenario: Operation is INSTANCE
- **WHEN** `isOperationTypeStaticOrInstance(opRef)` is called
- **AND** the operation's operationType is INSTANCE
- **THEN** the method returns true

#### Scenario: Operation is ABSTRACT
- **WHEN** `isOperationTypeStaticOrInstance(opRef)` is called
- **AND** the operation's operationType is ABSTRACT
- **THEN** the method returns false

### Requirement: DataFeatureReference Required Check
The system SHALL provide a service method `isMemberRequired(DataFeatureReference)` that checks if a data feature reference's member has the required flag set.

#### Scenario: Member is required
- **WHEN** `isMemberRequired(dataRef)` is called
- **AND** the data member's required flag is true
- **THEN** the method returns true

#### Scenario: Member is not required
- **WHEN** `isMemberRequired(dataRef)` is called
- **AND** the data member's required flag is false
- **THEN** the method returns false

### Requirement: DataFeatureReference Identifier Check
The system SHALL provide a service method `isMemberIdentifier(DataFeatureReference)` that checks if a data feature reference's member has the identifier flag set.

#### Scenario: Member is identifier
- **WHEN** `isMemberIdentifier(dataRef)` is called
- **AND** the data member's identifier flag is true
- **THEN** the method returns true

#### Scenario: Member is not identifier
- **WHEN** `isMemberIdentifier(dataRef)` is called
- **AND** the data member's identifier flag is false
- **THEN** the method returns false

### Requirement: RelationFeatureReference Lower Positive Check
The system SHALL provide a service method `isMemberLowerPositive(RelationFeatureReference)` that checks if a relation feature reference's member has a lower bound greater than zero.

#### Scenario: Member lower is positive
- **WHEN** `isMemberLowerPositive(relRef)` is called
- **AND** the relation member's lower bound is 1
- **THEN** the method returns true

#### Scenario: Member lower is zero
- **WHEN** `isMemberLowerPositive(relRef)` is called
- **AND** the relation member's lower bound is 0
- **THEN** the method returns false

### Requirement: RelationFeatureReference Reverse Cascade Delete Check
The system SHALL provide a service method `isMemberReverseCascadeDelete(RelationFeatureReference)` that checks if a relation feature reference's member has the reverseCascadeDelete flag set.

#### Scenario: Member has reverse cascade delete
- **WHEN** `isMemberReverseCascadeDelete(relRef)` is called
- **AND** the relation member's reverseCascadeDelete flag is true
- **THEN** the method returns true

#### Scenario: Member does not have reverse cascade delete
- **WHEN** `isMemberReverseCascadeDelete(relRef)` is called
- **AND** the relation member's reverseCascadeDelete flag is false
- **THEN** the method returns false

### Requirement: OperationReference Initializer Check
The system SHALL provide a service method `isMemberInitializer(OperationReference)` that checks if an operation reference's member has the initializer flag set.

#### Scenario: Operation is initializer
- **WHEN** `isMemberInitializer(opRef)` is called
- **AND** the operation's initializer flag is true
- **THEN** the method returns true

#### Scenario: Operation is not initializer
- **WHEN** `isMemberInitializer(opRef)` is called
- **AND** the operation's initializer flag is false
- **THEN** the method returns false

## MODIFIED Requirements

### Requirement: odesign AQL Expression Standardization
The esm.odesign file SHALL use service method calls instead of inline AQL expressions for common patterns to ensure consistency and maintainability.

#### Scenario: Container type check uses service method
- **WHEN** a precondition needs to check if an element's container is a TransferObjectType
- **THEN** the expression uses `aql:self.isInTransferObjectType()` instead of `aql:self.eContainer().oclIsTypeOf(structure::TransferObjectType)`

#### Scenario: Member query check uses service method
- **WHEN** a precondition needs to check if a member is not a query
- **THEN** the expression uses `aql:self.isMemberNotQuery()` instead of `aql:not self.getMember().isQuery`

#### Scenario: Member type check uses service method
- **WHEN** a precondition needs to check a member's type
- **THEN** the expression uses `aql:self.hasMemberType(structure::MemberType::MAPPED)` instead of `aql:self.getMember().memberType == structure::MemberType::MAPPED`

#### Scenario: Operation type check uses service method
- **WHEN** a precondition needs to check an operation's type
- **THEN** the expression uses `aql:self.hasOperationType(operation::OperationType::STATIC)` instead of `aql:self.getMember().operationType == operation::OperationType::STATIC`
