## MODIFIED Requirements

### Requirement: odesign AQL Expression Standardization
The esm.odesign file SHALL use service method calls instead of inline AQL expressions for common patterns to ensure consistency and maintainability. The odesign SHALL also use the IconPicker custom widget for `iconName` and `applicationIcon` properties.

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

#### Scenario: Icon name properties use IconPicker widget
- **WHEN** a property sheet page contains the `iconName` or `applicationIcon` property
- **THEN** the property sheet SHALL use the IconPicker custom EEF widget instead of a plain text field
