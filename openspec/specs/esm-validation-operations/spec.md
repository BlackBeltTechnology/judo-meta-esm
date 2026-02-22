# esm-validation-operations Specification

## Purpose
Documents the EVL constraints that enforce correctness of operations and parameters — operation type rules, naming restrictions, inheritance/overriding semantics, binding validity, and parameter compatibility.

## Implementation
Rules are in `model/src/main/epsilon/validations/operation/`.

## Constraint Catalog

### File: `operation.evl`

#### General Operation Rules

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `OperationNameIsNotSetter` | Operation | error | Name does not match attribute/relation setter pattern | Name cannot be a setter |
| `OperationNameIsNotGetter` | Operation | error | Name does not match attribute/relation getter pattern | Name cannot be a getter |
| `InitializerOperationIsValid` | Operation | error | If initializer, must be STATIC with no input | Initializer must be static without input |
| `UnmappedTransferObjectTypeHasStaticOperations` | Operation | error | In unmapped TO, operation must be STATIC | Unmapped types can only have static operations |
| `OperationInputTargetIsDefined` | Operation | error | If input exists, `self.input.target` is defined | Input parameter must have target |
| `OperationOutputTargetIsDefined` | Operation | error | If output exists, `self.output.target` is defined | Output parameter must have target |
| `OperationFaultTargetsAreDefined` | Operation | error | All fault targets are defined | Fault parameters must have targets |

#### ABSTRACT Operation Rules

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `AbstractOperationBelongsToEntityType` | Operation (ABSTRACT) | error | Container is EntityType | Abstract ops must be in entities |
| `AbstractOperationBelongsToAbstractEntityType` | Operation (ABSTRACT) | error | Container entity is abstract | Container must be abstract entity |
| `AbstractOperationIsValid` | Operation (ABSTRACT) | error | No non-abstract inherited ops with same name | Cannot be abstract if concrete base exists |
| `AbstractOperationCannotHaveImplementation` | Operation (ABSTRACT) | warning | No body defined | Should not have implementation |
| `OverridingAbstractOperationWithValidParameters` | Operation (ABSTRACT) | error | Parameters match inherited abstract ops | Parameters must be compatible |
| `BindingIsNotDefinedIfAbstract` | Operation (ABSTRACT) | warning | No binding | Should not have binding |

#### INSTANCE Operation Rules

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `InstanceOperationHasImplementation` | Operation (INSTANCE) | error | Has body or customImplementation | Must have implementation |
| `BindingIsNotDefinedIfInstance` | Operation (INSTANCE) | warning | No binding | Should not have binding |
| `OverridingOperationWithValidParameters` | Operation (INSTANCE) | error | No incompatible parameter overrides | Cannot override with incompatible params |
| `ImplementationOfAbstractOperationIsStateful` | Operation (INSTANCE) | error | If implementing abstract op, is stateful | Abstract implementations must be stateful |
| `StatefulFlagIsValid` | Operation (INSTANCE) | error | Stateful flag consistent with overridden | Stateful flag must match overrides |
| `InheritedNamesAndOwnNonStaticOperationNameAreUnique` | Operation (non-STATIC) | error | Name unique among inherited non-statics | Non-static name must be unique |
| `StaticOperationIsNotOverridenByNonStaticOperation` | Operation (non-STATIC) | error | Does not override a static operation | Cannot override static with non-static |

#### MAPPED Operation Rules

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `MappedOperationContainerIsMapped` | Operation (MAPPED) | error | Container TO has mapping | Container must be mapped |
| `BindingOfMappedOperationIsValid` | Operation (MAPPED) | error | Binding resolves to non-static entity op | Binding must resolve correctly |
| `BindingParametersOfMappedOperationAreValid` | Operation (MAPPED) | error | Parameters match bound operation | Parameters must be compatible |
| `MappedOperationShouldNotHaveImplementation` | Operation (MAPPED) | warning | No own body | Should not have implementation |
| `MappedOperationIsValid` | Operation (MAPPED) | error | Does not override inherited operations | Cannot override inherited ops |

#### STATIC Operation Rules

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `BindingIsNotDefinedIfStatic` | Operation (STATIC) | warning | No binding | Should not have binding |
| `InheritedNamesAndOwnStaticOperationNameAreUnique` | Operation (STATIC) | error | Name unique among inherited statics | Static name must be unique |
| `StaticOperationHasImplementation` | Operation (STATIC) | error | Has body or customImplementation | Must have implementation |

### File: `parameter.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `FaultCardinalityIsValid` | Parameter (fault) | error | Cardinality is 1..1 | Fault must be exactly one |
| `DerivedRangeHasRangeExpression` | Parameter (input, DERIVED range) | error | Range expression is set | Derived range must have expression |

## Summary

| Area | Errors | Warnings | Total |
|------|--------|----------|-------|
| General | 7 | 0 | 7 |
| ABSTRACT | 3 | 3 | 6 |
| INSTANCE | 5 | 1 | 6 |
| MAPPED | 4 | 1 | 5 |
| STATIC | 2 | 1 | 3 |
| Parameter | 2 | 0 | 2 |
| **Total** | **23** | **6** | **29** |
