# designer Specification

## Purpose
TBD - created by archiving change refactor-odesign-aql-to-services. Update Purpose after archive.
## Requirements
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

### Requirement: Add View action in tree menu
The Model Explorer context menu for TransferObjectType elements SHALL provide an "Add View" action that creates a TransferObjectView if one does not exist.

#### Scenario: Add View shown when view is missing
- **WHEN** the user right-clicks a TransferObjectType in the Model Explorer
- **AND** the TransferObjectType has no view
- **THEN** the context menu SHALL display an "Add View" action

#### Scenario: Add View hidden when view exists
- **WHEN** the user right-clicks a TransferObjectType in the Model Explorer
- **AND** the TransferObjectType already has a view
- **THEN** the context menu SHALL NOT display an "Add View" action

#### Scenario: Add View creates the container
- **WHEN** the user clicks "Add View"
- **THEN** a TransferObjectView SHALL be created via `EsmUtils.addView()`
- **AND** the operation SHALL execute within a transactional command

### Requirement: Add Form action in tree menu
The Model Explorer context menu for TransferObjectType elements SHALL provide an "Add Form" action that creates a TransferObjectForm if one does not exist.

#### Scenario: Add Form shown when form is missing
- **WHEN** the user right-clicks a TransferObjectType in the Model Explorer
- **AND** the TransferObjectType has no form
- **THEN** the context menu SHALL display an "Add Form" action

#### Scenario: Add Form hidden when form exists
- **WHEN** the user right-clicks a TransferObjectType in the Model Explorer
- **AND** the TransferObjectType already has a form
- **THEN** the context menu SHALL NOT display an "Add Form" action

#### Scenario: Add Form creates the container
- **WHEN** the user clicks "Add Form"
- **THEN** a TransferObjectForm SHALL be created via `EsmUtils.addForm()`
- **AND** the operation SHALL execute within a transactional command

### Requirement: Add Table action in tree menu
The Model Explorer context menu for TransferObjectType elements SHALL provide an "Add Table" action that creates a TransferObjectTable if one does not exist.

#### Scenario: Add Table shown when table is missing
- **WHEN** the user right-clicks a TransferObjectType in the Model Explorer
- **AND** the TransferObjectType has no table
- **THEN** the context menu SHALL display an "Add Table" action

#### Scenario: Add Table hidden when table exists
- **WHEN** the user right-clicks a TransferObjectType in the Model Explorer
- **AND** the TransferObjectType already has a table
- **THEN** the context menu SHALL NOT display an "Add Table" action

#### Scenario: Add Table creates the container
- **WHEN** the user clicks "Add Table"
- **THEN** a TransferObjectTable SHALL be created via `EsmUtils.addTable()`
- **AND** the operation SHALL execute within a transactional command

### Requirement: Add All Pages action in tree menu
The Model Explorer context menu for TransferObjectType elements SHALL provide an "Add All Pages" action that creates all missing View, Form, and Table containers.

#### Scenario: Add All Pages shown when any page is missing
- **WHEN** the user right-clicks a TransferObjectType in the Model Explorer
- **AND** at least one of view, form, or table is null
- **THEN** the context menu SHALL display an "Add All Pages" action

#### Scenario: Add All Pages hidden when all pages exist
- **WHEN** the user right-clicks a TransferObjectType in the Model Explorer
- **AND** view, form, and table all exist
- **THEN** the context menu SHALL NOT display an "Add All Pages" action

#### Scenario: Add All Pages creates missing containers
- **WHEN** the user clicks "Add All Pages"
- **THEN** all missing containers SHALL be created via `EsmUtils.addAllPages()`

### Requirement: Remove empty pages action in tree menu for TransferObjectType
The Model Explorer context menu for TransferObjectType elements SHALL provide a "Remove empty pages" action.

#### Scenario: Remove empty pages from TransferObjectType
- **WHEN** the user right-clicks a TransferObjectType and clicks "Remove empty pages"
- **THEN** `EsmUtils.removeEmptyPages(TransferObjectType)` SHALL be called within a transactional command

### Requirement: Remove empty pages action in tree menu for Package
The Model Explorer context menu for Package elements SHALL provide a "Remove empty pages" action.

#### Scenario: Remove empty pages from Package
- **WHEN** the user right-clicks a Package and clicks "Remove empty pages"
- **THEN** `EsmUtils.removeEmptyPages(Package)` SHALL be called within a transactional command

### Requirement: Remove empty pages action in tree menu for Model
The Model Explorer context menu for Model elements SHALL provide a "Remove empty pages" action.

#### Scenario: Remove empty pages from Model
- **WHEN** the user right-clicks a Model and clicks "Remove empty pages"
- **THEN** `EsmUtils.removeEmptyPages(Model)` SHALL be called within a transactional command

### Requirement: Add View action in Sirius diagram
The Sirius diagram context menu for TransferObjectType elements SHALL provide an "Add View" popup menu tool with a precondition that the view does not exist.

#### Scenario: Add View in diagram when view is missing
- **WHEN** the user right-clicks a TransferObjectType in the diagram
- **AND** `Services.hasNoView(transferObjectType)` returns true
- **THEN** the "Add View" action SHALL be available
- **AND** clicking it SHALL call `Services.addView(transferObjectType)`

### Requirement: Add Form action in Sirius diagram
The Sirius diagram context menu for TransferObjectType elements SHALL provide an "Add Form" popup menu tool with a precondition that the form does not exist.

#### Scenario: Add Form in diagram when form is missing
- **WHEN** the user right-clicks a TransferObjectType in the diagram
- **AND** `Services.hasNoForm(transferObjectType)` returns true
- **THEN** the "Add Form" action SHALL be available
- **AND** clicking it SHALL call `Services.addForm(transferObjectType)`

### Requirement: Add Table action in Sirius diagram
The Sirius diagram context menu for TransferObjectType elements SHALL provide an "Add Table" popup menu tool with a precondition that the table does not exist.

#### Scenario: Add Table in diagram when table is missing
- **WHEN** the user right-clicks a TransferObjectType in the diagram
- **AND** `Services.hasNoTable(transferObjectType)` returns true
- **THEN** the "Add Table" action SHALL be available
- **AND** clicking it SHALL call `Services.addTable(transferObjectType)`

### Requirement: Add All Pages action in Sirius diagram
The Sirius diagram context menu for TransferObjectType elements SHALL provide an "Add All Pages" popup menu tool with a precondition that at least one page is missing.

#### Scenario: Add All Pages in diagram when any page is missing
- **WHEN** the user right-clicks a TransferObjectType in the diagram
- **AND** `Services.hasAnyMissingPage(transferObjectType)` returns true
- **THEN** the "Add All Pages" action SHALL be available
- **AND** clicking it SHALL call `Services.addAllPages(transferObjectType)`

### Requirement: Remove empty pages action in Sirius diagram
The Sirius diagram context menu for TransferObjectType, Package, and Model elements SHALL provide a "Remove empty pages" popup menu tool.

#### Scenario: Remove empty pages from diagram element
- **WHEN** the user right-clicks a TransferObjectType, Package, or Model in the diagram
- **AND** clicks "Remove empty pages"
- **THEN** `Services.removeEmptyPages(element)` SHALL be called

### Requirement: Service precondition methods
`Services.java` SHALL provide boolean precondition methods for use in odesign expressions: `hasNoView(TransferObjectType)`, `hasNoForm(TransferObjectType)`, `hasNoTable(TransferObjectType)`, `hasAnyMissingPage(TransferObjectType)`.

#### Scenario: hasNoView returns true when view is null
- **WHEN** `Services.hasNoView(transferObjectType)` is called
- **AND** `transferObjectType.getView()` is null
- **THEN** the method SHALL return true

#### Scenario: hasNoView returns false when view exists
- **WHEN** `Services.hasNoView(transferObjectType)` is called
- **AND** `transferObjectType.getView()` is not null
- **THEN** the method SHALL return false

#### Scenario: hasAnyMissingPage returns true when at least one is null
- **WHEN** `Services.hasAnyMissingPage(transferObjectType)` is called
- **AND** view is null but form and table exist
- **THEN** the method SHALL return true

#### Scenario: hasAnyMissingPage returns false when all exist
- **WHEN** `Services.hasAnyMissingPage(transferObjectType)` is called
- **AND** view, form, and table all exist
- **THEN** the method SHALL return false

