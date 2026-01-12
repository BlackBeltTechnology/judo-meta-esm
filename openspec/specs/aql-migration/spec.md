# aql-migration Specification

## Purpose
TBD - created by archiving change migrate-aql-to-services. Update Purpose after archive.
## Requirements
### Requirement: AQL Expression Migration Strategy

The system SHALL migrate complex AQL expressions from `esm.odesign` to Java service methods in `Services.java` while keeping `aql:` prefix wrappers.

The migration SHALL:
- Keep simple expressions as-is (variable refs, constants, single property access)
- Move conditional logic (`if/then/else`) to Java service methods
- Move complex collection operations to Java service methods
- Move repeated type-casting patterns to typed wrapper methods
- Maintain backward compatibility with existing diagram behavior

#### Scenario: Simple expressions remain unchanged

- **WHEN** an AQL expression is a simple variable reference like `aql:self` or `aql:newValue`
- **THEN** the expression SHALL remain unchanged
- **AND** no corresponding service method is created

#### Scenario: Conditional expressions become service calls

- **WHEN** an AQL expression contains `if/then/else` logic
- **THEN** the logic SHALL be moved to a Java service method
- **AND** the AQL expression SHALL become a simple service call like `aql:self.methodName()`
- **AND** the service method SHALL return the same value as the original expression

#### Scenario: Collection operations become service calls

- **WHEN** an AQL expression contains chained collection operations (`->select()->sortedBy()->...`)
- **THEN** the logic SHALL be moved to a Java service method
- **AND** the service method SHALL return the same collection result

### Requirement: Service Method Naming Conventions

The system SHALL follow consistent naming conventions for new service methods.

#### Scenario: Boolean precondition methods

- **WHEN** a service method returns a boolean for precondition checking
- **THEN** the method name SHALL start with `is` or `can`
- **AND** examples include: `isEntityMember()`, `canCreateAttribute()`, `isMappedAndReadOnly()`

#### Scenario: Label generation methods

- **WHEN** a service method generates display labels
- **THEN** the method name SHALL include `Label` or `Display`
- **AND** examples include: `getConditionalLabel()`, `getTypedDisplayLabel()`, `toBooleanLabel()`

#### Scenario: Candidate provider methods

- **WHEN** a service method provides selection candidates
- **THEN** the method name SHALL start with `get` and end with `Candidates`
- **AND** examples include: `getAttributeBindingCandidates()`, `getRelationCandidates()`

### Requirement: AQL Wrapper Pattern

The system SHALL use `aql:` prefix expressions as thin wrappers around Java service calls.

#### Scenario: Wrapper calls service with self

- **WHEN** migrating `aql:if self.x then y else z endif`
- **THEN** the odesign expression becomes `aql:self.computedMethodName()`
- **AND** `Services.java` contains `public static ResultType computedMethodName(SelfType self)`

#### Scenario: Wrapper passes parameters

- **WHEN** migrating `aql:if candidate <> null then candidate.name else '' endif`
- **THEN** the odesign expression becomes `aql:self.toOptionalName(candidate)`
- **AND** `Services.java` contains `public static String toOptionalName(EObject self, Object candidate)`

