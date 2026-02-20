# esm-operations Specification

## Purpose
Defines the operation system of the ESM metamodel — how operations are defined on transfer object types and entity types, their type classifications (INSTANCE, ABSTRACT, MAPPED, STATIC), parameter handling, inheritance and overriding semantics, and the binding mechanism that connects transfer object operations to entity operations.

## Architecture

```
TransferObjectType
└── operations: Operation [0..*]       (containment)

Operation (NamedElement)
├── operationType: OperationType
├── body: Script                       (implementation)
├── customImplementation: EBoolean     (external implementation)
├── stateful: EBoolean
├── binding: EString                   (name of bound entity operation)
├── initializer: EBoolean
├── input: Parameter [0..1]            (containment)
├── output: Parameter [0..1]           (containment)
├── faults: Parameter [0..*]           (containment)
└── inherited: InheritedOperationReference [0..1]  (containment)

Parameter (extends ReferenceTypedElement)
├── target → TransferObjectType        (parameter type)
├── lower, upper                       (cardinality)
├── rangeType: RangeType
├── rangeExpression: ReferenceExpression
└── wrapAsOptional: EBoolean
```

### OperationType Enum

| Value | Meaning | Where Valid |
|-------|---------|-------------|
| `INSTANCE` | Concrete operation with implementation | EntityType, mapped TransferObjectType |
| `ABSTRACT` | Declaration without implementation (must be overridden) | Abstract EntityType only |
| `MAPPED` | Bound to an entity operation via `binding` | Mapped TransferObjectType only |
| `STATIC` | Stateless operation, not tied to an instance | Any TransferObjectType |
| `INITIALIZER` | Static operation that creates an initialized instance | Any TransferObjectType |

## Requirements

### Requirement: Operation definition
The `Operation` class SHALL represent a callable behavior on a TransferObjectType, with optional input/output parameters and fault types.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `operationType` | OperationType | 1..1 | INSTANCE | Operation classification |
| `customImplementation` | EBoolean | 1..1 | true | Whether implementation is external |
| `body` | Script | 0..1 | - | Implementation script |
| `stateful` | EBoolean | 1..1 | true | Whether operation requires instance state |
| `binding` | EString | 1..1 | - | Name of the bound entity operation (for MAPPED) |
| `initializer` | EBoolean | 1..1 | false | Whether this is an initializer operation |

#### Scenario: Operation name must not conflict with getters/setters
- **GIVEN** an Operation on a Class with attributes and relations
- **THEN** the operation name SHALL NOT match any attribute/relation getter name (EVL: `OperationNameIsNotGetter`)
- **AND** SHALL NOT match any attribute/relation setter name (EVL: `OperationNameIsNotSetter`)

#### Scenario: Initializer must be static without input
- **GIVEN** an Operation with `initializer = true`
- **THEN** it SHALL be STATIC and SHALL NOT have an input parameter (EVL: `InitializerOperationIsValid`)

### Requirement: INSTANCE operations
INSTANCE operations SHALL represent concrete operations on entity types or mapped transfer objects with an implementation.

#### Scenario: Must have implementation
- **GIVEN** an INSTANCE Operation
- **THEN** it SHALL have either a `body` or `customImplementation = true` (EVL: `InstanceOperationHasImplementation`)

#### Scenario: Cannot override static operations
- **GIVEN** an INSTANCE Operation with the same name as an inherited STATIC operation
- **THEN** validation SHALL fail (EVL: `StaticOperationIsNotOverridenByNonStaticOperation`)

#### Scenario: Must have compatible parameters when overriding
- **GIVEN** an INSTANCE Operation overriding an inherited operation
- **THEN** its input/output/fault parameters SHALL be compatible (EVL: `OverridingOperationWithValidParameters`)

#### Scenario: Stateful flag must be consistent
- **GIVEN** an INSTANCE Operation implementing an abstract operation
- **THEN** it SHALL be stateful (EVL: `ImplementationOfAbstractOperationIsStateful`)
- **AND** its stateful flag SHALL match overridden operations (EVL: `StatefulFlagIsValid`)

### Requirement: ABSTRACT operations
ABSTRACT operations SHALL declare an interface that must be implemented by concrete subtypes.

#### Scenario: Must be in abstract EntityType
- **GIVEN** an ABSTRACT Operation
- **THEN** its container SHALL be an EntityType (EVL: `AbstractOperationBelongsToEntityType`)
- **AND** the EntityType SHALL be abstract (EVL: `AbstractOperationBelongsToAbstractEntityType`)

#### Scenario: Should not have implementation
- **GIVEN** an ABSTRACT Operation
- **THEN** it SHOULD NOT have a `body` (EVL critique: `AbstractOperationCannotHaveImplementation`)

#### Scenario: Can only be abstract if no non-abstract bases exist
- **GIVEN** an ABSTRACT Operation with the same name as operations in base types
- **THEN** all inherited operations with that name SHALL also be abstract (EVL: `AbstractOperationIsValid`)

### Requirement: MAPPED operations
MAPPED operations SHALL bind a transfer object operation to an underlying entity operation via the `binding` field.

#### Scenario: Container must be mapped
- **GIVEN** a MAPPED Operation
- **THEN** its container TransferObjectType SHALL have a mapping (EVL: `MappedOperationContainerIsMapped`)

#### Scenario: Binding must resolve to valid entity operation
- **GIVEN** a MAPPED Operation with binding name "opName"
- **THEN** "opName" SHALL resolve to a non-static operation in the mapped entity type (EVL: `BindingOfMappedOperationIsValid`)

#### Scenario: Binding parameters must be compatible
- **GIVEN** a MAPPED Operation bound to entity operation E
- **THEN** the transfer operation's parameters SHALL be compatible with E's parameters (EVL: `BindingParametersOfMappedOperationAreValid`)

#### Scenario: Should not have own implementation
- **GIVEN** a MAPPED Operation
- **THEN** it SHOULD NOT have its own `body` (EVL critique: `MappedOperationShouldNotHaveImplementation`)

### Requirement: STATIC operations
STATIC operations SHALL be stateless operations that do not require an entity instance.

#### Scenario: Must have implementation
- **GIVEN** a STATIC Operation
- **THEN** it SHALL have either a `body` or `customImplementation = true` (EVL: `StaticOperationHasImplementation`)

#### Scenario: Names unique among inherited statics
- **GIVEN** a STATIC Operation
- **THEN** its name SHALL be unique among own and inherited static operation names (EVL: `InheritedNamesAndOwnStaticOperationNameAreUnique`)

#### Scenario: Valid in unmapped types
- **GIVEN** a TransferObjectType without a mapping
- **THEN** all its operations SHALL be STATIC (EVL: `UnmappedTransferObjectTypeHasStaticOperations`)

### Requirement: Parameter
The `Parameter` class SHALL represent input, output, or fault parameters of an operation. It extends `ReferenceTypedElement`, so it has a target type and cardinality.

#### Key Attributes
| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `rangeType` | RangeType | ANY | Range constraint type |
| `rangeExpression` | ReferenceExpression | - | Range constraint expression |
| `wrapAsOptional` | EBoolean | true | Whether to wrap as optional in generated code |

#### Scenario: Fault cardinality must be 1..1
- **GIVEN** a Parameter used as a fault
- **THEN** its cardinality SHALL be 1..1 (EVL: `FaultCardinalityIsValid`)

#### Scenario: Derived range input must have range expression
- **GIVEN** an input Parameter with rangeType DERIVED
- **THEN** it SHALL have a non-empty `rangeExpression` (EVL: `DerivedRangeHasRangeExpression`)

### Requirement: Operation inheritance
Operations are inherited through the generalization chain. The system SHALL track inherited operations via `InheritedOperationReference`.

#### Scenario: Non-static operation name uniqueness
- **GIVEN** a non-static Operation
- **THEN** its name SHALL be unique among own and inherited non-static operation names (EVL: `InheritedNamesAndOwnNonStaticOperationNameAreUnique`)

#### Scenario: Static and non-static operations cannot share names
- **GIVEN** a TransferObjectType
- **THEN** no inherited static operation SHALL have the same name as an inherited non-static operation (EVL: `InheritedStaticAndNonStaticOperationNamesAreUnique`)

### Requirement: Parameter compatibility
Two operations have compatible parameters when their input, output, and fault parameters match in type and cardinality. This is checked via `EsmUtils.parametersAreCompatible()`.

#### Scenario: Compatible operations
- **GIVEN** two Operations op1 and op2
- **THEN** they are compatible IF:
  - Both have input or both lack input, and input types match
  - Both have output or both lack output, and output types match
  - Fault parameter sets match in type
