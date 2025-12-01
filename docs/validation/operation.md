# Operation Validations

This document describes all validation rules for operations and parameters in the ESM metamodel.

## Table of Contents

- [Overview](#overview)
- [Operation Types](#operation-types)
- [Abstract Operation Validations](#abstract-operation-validations)
- [Instance Operation Validations](#instance-operation-validations)
- [Mapped Operation Validations](#mapped-operation-validations)
- [Static Operation Validations](#static-operation-validations)
- [General Operation Validations](#general-operation-validations)
- [Parameter Validations](#parameter-validations)

---

## Overview

Operations in ESM represent executable behaviors that can be defined on entity types and transfer object types. The validation system ensures that operations are properly structured, have valid bindings, and follow inheritance rules.

### Key Concepts

- **Operation**: An executable behavior with optional input, output, and fault parameters
- **Binding**: A reference to the underlying operation that a mapped operation delegates to
- **Stateful Operations**: Operations that may modify state
- **Custom Implementation**: Operations with external implementation rather than a body expression

---

## Operation Types

ESM supports four operation types, each with specific rules:

| Type | Description | Container | Implementation |
|------|-------------|-----------|----------------|
| `ABSTRACT` | Defines a contract to be implemented by subclasses | Abstract EntityType | No body allowed |
| `INSTANCE` | Concrete implementation operating on an instance | EntityType / TransferObjectType | Body required |
| `MAPPED` | Delegates to an operation on the mapped entity | Mapped TransferObjectType | Binding required |
| `STATIC` | Class-level operation not requiring an instance | Any | Body required |

---

## Abstract Operation Validations

**Source**: `model/src/main/epsilon/validations/operation/operation.evl`

**Context Guard**: `self.satisfies("NamedElementHasContainer") and self.operationType == ESM!OperationType#ABSTRACT`

### AbstractOperationBelongsToEntityType

**Type**: Constraint (Error)

**Purpose**: Ensures abstract operations are only defined on entity types.

**Rule**: The container of an abstract operation must be an EntityType.

**EVL Code**:
```evl
constraint AbstractOperationBelongsToEntityType {
    check: self.eContainer.isKindOf(ESM!EntityType)
    message: "Container of abstract operation: " + self.eContainer.name + "." + self.name + " must be an abstract entity type"
}
```

**Valid Example**:
```
EntityType Order {
    abstract: true
    operations: [
        Operation calculateTotal { operationType: ABSTRACT }
    ]
}
```

**Invalid Example**:
```
TransferObjectType OrderDTO {
    operations: [
        Operation calculateTotal { operationType: ABSTRACT }  // ERROR: Not an EntityType
    ]
}
```

---

### AbstractOperationBelongsToAbstractEntityType

**Type**: Constraint (Error)

**Purpose**: Ensures abstract operations are only in abstract entity types.

**Guard**: `self.satisfies("AbstractOperationBelongsToEntityType")`

**Rule**: The containing EntityType must be marked as abstract.

**EVL Code**:
```evl
constraint AbstractOperationBelongsToAbstractEntityType {
    guard: self.satisfies("AbstractOperationBelongsToEntityType")
    check: self.eContainer.`abstract`
    message: "Container of abstract operation: " + self.eContainer.name + "." + self.name + " must be an abstract entity type"
}
```

**Valid Example**:
```
EntityType Order {
    abstract: true  // Abstract entity type
    operations: [
        Operation calculateTotal { operationType: ABSTRACT }
    ]
}
```

**Invalid Example**:
```
EntityType Order {
    abstract: false  // ERROR: Not abstract
    operations: [
        Operation calculateTotal { operationType: ABSTRACT }
    ]
}
```

---

### AbstractOperationIsValid

**Type**: Constraint (Error)

**Purpose**: Prevents defining an abstract operation if a non-abstract implementation already exists in the inheritance hierarchy.

**Rule**: No inherited non-abstract operations with the same name should exist.

**EVL Code**:
```evl
constraint AbstractOperationIsValid {
    check: esmUtils.getInheritedNonAbstractOperationsByName(self.eContainer, self.name).size() == 0
    message: "Operation: " + self.eContainer.name + "." + self.name + " cannot be abstract, if it has non abstract bases."
}
```

---

### AbstractOperationCannotHaveImplementation

**Type**: Critique (Warning)

**Purpose**: Abstract operations should not have implementation bodies.

**Guard**: `self.satisfies("AbstractOperationIsValid")`

**Rule**: The body should be undefined or empty.

**EVL Code**:
```evl
critique AbstractOperationCannotHaveImplementation {
    guard: self.satisfies("AbstractOperationIsValid")
    check: self.body.isUndefined() or self.body.trim().length() == 0
    message: "Abstract operation: " + self.eContainer.name + "." + self.name + " should not have implementation."
}
```

---

### OverridingAbstractOperationWithValidParameters (Constraint)

**Type**: Constraint (Error)

**Purpose**: Ensures parameter compatibility when overriding abstract operations.

**Guard**: Multiple constraint dependencies must be satisfied.

**Rule**: All inherited abstract operations with the same name must have compatible parameters.

**EVL Code**:
```evl
constraint OverridingAbstractOperationWithValidParameters {
    guard: self.satisfies("AbstractOperationBelongsToAbstractEntityType") 
            and self.satisfies("AbstractOperationIsValid") 
            and self.satisfies("AbstractOperationCannotHaveImplementation")
    check: esmUtils.getInheritedAbstractOperationsByName(self.eContainer, self.name).forAll(o | esmUtils.parametersAreCompatible(o,self))
    message:  "Abstract operation: " + self.eContainer.name + "." + self.name + " cannot override operations."
}
```

---

### OverridingAbstractOperationWithValidParameters (Critique)

**Type**: Critique (Warning)

**Purpose**: Warns when an abstract operation overrides another abstract operation.

**Guard**: Previous constraint must be satisfied.

**Rule**: Flags abstract operations that override inherited abstract operations.

**EVL Code**:
```evl
critique OverridingAbstractOperationWithValidParameters {
    guard: self.satisfies("AbstractOperationBelongsToAbstractEntityType") 
            and self.satisfies("AbstractOperationIsValid") 
            and self.satisfies("AbstractOperationCannotHaveImplementation") 
            and self.satisfies("OverridingAbstractOperationWithValidParameters")
    check: esmUtils.getInheritedAbstractOperationsByName(self.eContainer, self.name).size() == 0
    message:  "Abstract operation: " + self.eContainer.name + "." + self.name + " is overriding an abstract operation."
}
```

---

### BindingIsNotDefinedIfAbstract

**Type**: Critique (Warning)

**Purpose**: Abstract operations should not have bindings.

**Rule**: Binding should be undefined or empty.

**EVL Code**:
```evl
critique BindingIsNotDefinedIfAbstract {
    check: self.binding.isUndefined() or self.binding.trim().length() == 0
    message: "Abstract operation: " + self.eContainer.name + "." + self.name + " should not have binding."
}
```

---

## Instance Operation Validations

**Context Guard**: `self.satisfies("NamedElementHasContainer") and self.operationType == ESM!OperationType#INSTANCE`

### InstanceOperationHasImplementation

**Type**: Constraint (Error)

**Purpose**: Ensures instance operations have concrete implementations.

**Rule**: Either `customImplementation` flag is true OR body is defined and non-empty.

**EVL Code**:
```evl
constraint InstanceOperationHasImplementation {
    check: self.customImplementation or (self.body.isDefined() and self.body.trim().length() > 0)
    message: "Instance operation: " + self.eContainer.name + "." + self.name + " must have implementation"
}
```

**Valid Examples**:
```
// With body
Operation calculateTotal {
    operationType: INSTANCE
    body: "self.items.sum(i | i.price * i.quantity)"
}

// With custom implementation
Operation processPayment {
    operationType: INSTANCE
    customImplementation: true
}
```

**Invalid Example**:
```
Operation calculateTotal {
    operationType: INSTANCE
    // ERROR: No body and not custom implementation
}
```

---

### BindingIsNotDefinedIfInstance

**Type**: Critique (Warning)

**Purpose**: Instance operations should not have bindings (bindings are for mapped operations).

**EVL Code**:
```evl
critique BindingIsNotDefinedIfInstance {
    check: self.binding.isUndefined() or self.binding.trim().length() == 0
    message: "Instance operation: " + self.eContainer.name + "." + self.name + " should not have binding."
}
```

---

### OverridingOperationWithValidParameters

**Type**: Constraint (Error)

**Purpose**: Ensures parameter compatibility when overriding operations.

**Rule**: All inherited operations (abstract and non-abstract) with the same name must have compatible parameters.

**EVL Code**:
```evl
constraint OverridingOperationWithValidParameters {
    check: esmUtils.getInheritedAbstractOperationsByName(self.eContainer, self.name)
        .includingAll(esmUtils.getInheritedNonAbstractOperationsByName(self.eContainer, self.name))
        .forAll(o | esmUtils.parametersAreCompatible(o,self))
    message: "Operation: " + self.eContainer.name + "." + self.name + " cannot override operations."
}
```

---

### ImplementationOfAbstractOperationIsStateful

**Type**: Constraint (Error)

**Purpose**: Implementations of abstract operations must be stateful.

**Guard**: There are inherited abstract operations with the same name.

**Rule**: If implementing an abstract operation, the `stateful` flag must be true.

**EVL Code**:
```evl
constraint ImplementationOfAbstractOperationIsStateful {
    guard: esmUtils.getInheritedAbstractOperationsByName(self.eContainer, self.name).notEmpty()
    check: self.stateful
    message: "Implementation of abstract operation: " + self.eContainer.name + "." + self.name + " must be stateful."
}
```

---

### StatefulFlagIsValid

**Type**: Constraint (Error)

**Purpose**: Ensures consistent stateful flags across overriding operations.

**Rule**: The stateful flag must match the flag of all overridden non-abstract operations.

**EVL Code**:
```evl
constraint StatefulFlagIsValid {
    check: esmUtils.getInheritedNonAbstractOperationsByName(self.eContainer, self.name).forAll(o | o.stateful == self.stateful)
    message: "Stateful flag of operation " + self.eContainer.name + "." + self.name + " must match the stateful flag of overloaded operations."
}
```

---

## Mapped Operation Validations

**Context Guard**: `self.satisfies("NamedElementHasContainer") and self.operationType == ESM!OperationType#MAPPED`

Mapped operations exist on transfer object types and delegate to operations on the mapped entity type.

### MappedOperationContainerIsMapped

**Type**: Constraint (Error)

**Purpose**: Ensures mapped operations are only in mapped transfer object types.

**Rule**: 
- Container must NOT be an EntityType
- Container must be mapped (`isMapped()` returns true)

**EVL Code**:
```evl
constraint MappedOperationContainerIsMapped {
    check: not self.eContainer.isKindOf(ESM!EntityType) and self.eContainer.isMapped()
    message: "Container of mapped operation: " + self.eContainer.name + "." + self.name + " must be mapped."
}
```

---

### BindingOfMappedOperationIsValid

**Type**: Constraint (Error)

**Purpose**: Ensures mapped operations have valid bindings to entity operations.

**Guard**: `self.satisfies("MappedOperationContainerIsMapped")`

**Rule**: 
- Binding must be defined and non-empty
- Binding must resolve to a non-static operation on the mapped entity

**EVL Code**:
```evl
constraint BindingOfMappedOperationIsValid {
    guard: self.satisfies("MappedOperationContainerIsMapped")
    check: self.binding.isDefined() and self.binding.trim().length() > 0 and esmUtils.resolveBindingOfOperation(self.eContainer, self).isPresent()
    message:  "Binding of mapped operation: " + self.eContainer.name + "." + self.name + " must be the name of a non static operation in the mapping of the referencing transfer object type"
}
```

**Valid Example**:
```
EntityType Order {
    Operation calculateTotal { operationType: INSTANCE, body: "..." }
}

TransferObjectType OrderDTO {
    mapping: Order
    operations: [
        Operation getTotal { 
            operationType: MAPPED
            binding: "calculateTotal"  // References Order.calculateTotal
        }
    ]
}
```

---

### BindingParametersOfMappedOperationAreValid

**Type**: Constraint (Error)

**Purpose**: Ensures parameter compatibility between mapped operation and its binding.

**Guard**: Previous binding constraints satisfied.

**Rule**: Parameters must be compatible with the bound operation.

**EVL Code**:
```evl
constraint BindingParametersOfMappedOperationAreValid {
    guard: self.satisfies("MappedOperationContainerIsMapped") and self.satisfies("BindingOfMappedOperationIsValid")
    check: esmUtils.bindingParametersAreCompatible(self.eContainer, self)
    message: "Binding of mapped operation: " + self.eContainer.name + "." + self.name + " must match the parameters of its binding"
}
```

---

### MappedOperationShouldNotHaveImplementation

**Type**: Critique (Warning)

**Purpose**: Mapped operations delegate to entity operations and shouldn't have their own implementation.

**Rule**: `customImplementation` should be false and body should be empty.

**EVL Code**:
```evl
critique MappedOperationShouldNotHaveImplementation {
    check: not self.customImplementation and (self.body.isUndefined() or self.body.trim().length() == 0)
    message: "Mapped operation: " + self.eContainer.name + "." + self.name + " should not have implementation."
}
```

---

### MappedOperationIsValid

**Type**: Constraint (Error)

**Purpose**: Prevents mapped operations from overriding inherited non-static operations.

**Rule**: No inherited non-static operations with the same name should exist.

**EVL Code**:
```evl
constraint MappedOperationIsValid {
    check:  esmUtils.getInheritedNonStaticOperationsByName(self.eContainer, self.name).size() == 0
    message: "Mapped operation: " + self.eContainer.name + "." + self.name + " cannot override inherited operations."
}
```

---

## Static Operation Validations

**Context Guard**: `self.satisfies("NamedElementHasContainer") and self.operationType == ESM!OperationType#STATIC`

### BindingIsNotDefinedIfStatic

**Type**: Critique (Warning)

**Purpose**: Static operations should not have bindings.

**EVL Code**:
```evl
critique BindingIsNotDefinedIfStatic {
    check: self.binding.isUndefined() or self.binding.trim().length() == 0
    message: "Static operation: " + self.eContainer.name + "." + self.name + " should not have binding."
}
```

---

### InheritedNamesAndOwnStaticOperationNameAreUnique

**Type**: Constraint (Error)

**Purpose**: Static operations cannot have names that conflict with inherited members or non-static operations.

**Rule**: Name must not match any inherited named element (excluding operations) or inherited non-static operations.

**EVL Code**:
```evl
constraint InheritedNamesAndOwnStaticOperationNameAreUnique {
    check: not esmUtils.getInheritedNamedElementNamesWithoutOperations(self.eContainer).includingAll(esmUtils.getInheritedNonStaticOperationNames(self.eContainer))
                .exists(n | n.toLowerCase() == self.name.toLowerCase())
    message: "Static operation: " + self.eContainer.name + "." + self.name + " has the same name as inherited content(s)" 
}
```

---

### StaticOperationHasImplementation

**Type**: Constraint (Error)

**Purpose**: Static operations must have concrete implementations.

**Rule**: Either `customImplementation` flag is true OR body is defined and non-empty.

**EVL Code**:
```evl
constraint StaticOperationHasImplementation {
    check: self.customImplementation or (self.body.isDefined() and self.body.trim().length() > 0)
    message: "Static operation: " + self.eContainer.name + "." + self.name + " must have implementation"
}
```

---

## General Operation Validations

**Context Guard**: `self.satisfies("NamedElementHasContainer")` (applies to all operation types)

### OperationNameIsNotSetter

**Type**: Constraint (Error)

**Purpose**: Prevents operations from using setter naming conventions that would conflict with generated code.

**Rule**: Operation name cannot be `set<AttributeName>` for any attribute or relation.

**EVL Code**:
```evl
constraint OperationNameIsNotSetter {
    check: not esmUtils.getAllDataMemberAndRelationFeatureNames(self.eContainer()).exists(n | self.name.toLowerCase().equals("set" + n.toLowerCase()))
    message: "Name of operation " + self.eContainer.name + "." + self.name + " cannot be an attribute or relation setter."
}
```

**Invalid Example**:
```
EntityType Customer {
    attributes: [name: String]
    operations: [
        Operation setName { ... }  // ERROR: Conflicts with generated setter
    ]
}
```

---

### OperationNameIsNotGetter

**Type**: Constraint (Error)

**Purpose**: Prevents operations from using getter naming conventions that would conflict with generated code.

**Rule**: Operation name cannot be `get<AttributeName>` for any attribute or relation.

**EVL Code**:
```evl
constraint OperationNameIsNotGetter {
    check: not esmUtils.getAllDataMemberAndRelationFeatureNames(self.eContainer()).exists(n | self.name.toLowerCase().equals("get" + n.toLowerCase()))
    message: "Name of operation " + self.eContainer.name + "." + self.name + " cannot be an attribute or relation getter."
}
```

---

### InitializerOperationIsValid

**Type**: Constraint (Error)

**Purpose**: Validates initializer operations have correct configuration.

**Rule**: If `initializer` is true, operation must be STATIC and have no input parameter.

**EVL Code**:
```evl
constraint InitializerOperationIsValid {
    check: self.initializer implies (self.operationType == ESM!OperationType#STATIC and self.input.isUndefined())
    message: "Initializer operation: " + self.eContainer.name + "." + self.name + " must be static without input."
}
```

**Valid Example**:
```
Operation createDefault {
    operationType: STATIC
    initializer: true
    // No input parameter
    output: OrderDTO
}
```

**Invalid Example**:
```
Operation createDefault {
    operationType: INSTANCE  // ERROR: Must be STATIC
    initializer: true
    input: InitParams  // ERROR: Must not have input
}
```

---

### InheritedNamesAndOwnNonStaticOperationNameAreUnique

**Type**: Constraint (Error)

**Purpose**: Non-static operations cannot have names that conflict with inherited non-operation members.

**Guard**: `self.operationType <> ESM!OperationType#STATIC`

**Rule**: Name must not match any inherited named element (excluding operations).

**EVL Code**:
```evl
constraint InheritedNamesAndOwnNonStaticOperationNameAreUnique {
    guard: self.operationType <> ESM!OperationType#STATIC
    check: not esmUtils.getInheritedNamedElementNamesWithoutOperations(self.eContainer).exists(n | n.toLowerCase() == self.name.toLowerCase())
    message: "Operation: " + self.eContainer.name + "." + self.name + " has the same name as inherited content(s)" 
}
```

---

### UnmappedTransferObjectTypeHasStaticOperations

**Type**: Constraint (Error)

**Purpose**: Unmapped transfer object types can only have static operations.

**Guard**: Container has no mapping (`self.eContainer.mapping.isUndefined()`)

**Rule**: Operation type must be STATIC.

**EVL Code**:
```evl
constraint UnmappedTransferObjectTypeHasStaticOperations {
    guard: self.eContainer.mapping.isUndefined()
    check: self.operationType == ESM!OperationType#STATIC
    message: "Operation: " + self.eContainer.name + "." + self.name + " must be static in unmapped transfer object type"
}
```

---

### StaticOperationIsNotOverridenByNonStaticOperation

**Type**: Constraint (Error)

**Purpose**: Non-static operations cannot override static operations.

**Guard**: `self.operationType <> ESM!OperationType#STATIC`

**Rule**: No inherited static operations with the same name should exist.

**EVL Code**:
```evl
constraint StaticOperationIsNotOverridenByNonStaticOperation {
    guard: self.operationType <> ESM!OperationType#STATIC
    check: esmUtils.getInheritedStaticOperationsByName(self.eContainer, self.name).isEmpty()
    message: "Non-static operation: " + self.eContainer.name + "." + self.name + " cannot override static operation."
}
```

---

## Parameter Validations

**Source**: `model/src/main/epsilon/validations/operation/parameter.evl`

### FaultCardinalityIsValid

**Type**: Constraint (Error)

**Purpose**: Ensures fault parameters have valid cardinality for exception handling.

**Guard**: Parameter is in the faults collection.

**Rule**: Both lower and upper bounds must be exactly 1.

**EVL Code**:
```evl
constraint FaultCardinalityIsValid {
    guard: self.satisfies("NamedElementHasContainer") and self.eContainer.faults.includes(self)
    check: self.lower == 1 and self.upper == 1
    message:  "Cardinality of fault parameter: " + self.eContainer.eContainer.name + "." + self.eContainer.name + "." + self.name  + " must be 1..1"
}
```

**Valid Example**:
```
Operation processPayment {
    faults: [
        Parameter paymentError { type: PaymentException, lower: 1, upper: 1 }
    ]
}
```

**Invalid Example**:
```
Operation processPayment {
    faults: [
        Parameter paymentError { type: PaymentException, lower: 0, upper: -1 }  // ERROR: Must be 1..1
    ]
}
```

---

### DerivedRangeHasRangeExpression

**Type**: Constraint (Error)

**Purpose**: Ensures derived range parameters have a range expression defined.

**Guard**: 
- `rangeType == DERIVED`
- Parameter is the input of the operation

**Rule**: Range expression must be defined and non-empty.

**EVL Code**:
```evl
constraint DerivedRangeHasRangeExpression {
   guard: self.rangeType == ESM!RangeType#DERIVED and self.eContainer.input.isDefined() and self.eContainer.input == self
   check: self.rangeExpression.isDefined() and self.rangeExpression.trim().length() > 0
   message: "Derived range expression of the input of operation: " + self.eContainer.eContainer.name + "." + self.eContainer.name + " must be defined."
}
```

**Valid Example**:
```
Operation selectCategory {
    input: Parameter selection {
        type: Category
        rangeType: DERIVED
        rangeExpression: "Category.all().filter(c | c.active)"
    }
}
```

**Invalid Example**:
```
Operation selectCategory {
    input: Parameter selection {
        type: Category
        rangeType: DERIVED
        // ERROR: Missing rangeExpression
    }
}
```

---

## Summary

### Operation Type Constraints

| Operation Type | Container Requirements | Implementation | Binding |
|---------------|------------------------|----------------|---------|
| ABSTRACT | Abstract EntityType | Not allowed | Not allowed |
| INSTANCE | EntityType / TransferObjectType | Required (body or custom) | Not allowed |
| MAPPED | Mapped TransferObjectType | Not allowed | Required |
| STATIC | Any | Required (body or custom) | Not allowed |

### Constraint Summary Table

| Context | Constraint Name | Type | Description |
|---------|----------------|------|-------------|
| Operation (ABSTRACT) | AbstractOperationBelongsToEntityType | Error | Container must be EntityType |
| Operation (ABSTRACT) | AbstractOperationBelongsToAbstractEntityType | Error | EntityType must be abstract |
| Operation (ABSTRACT) | AbstractOperationIsValid | Error | No non-abstract implementations in hierarchy |
| Operation (ABSTRACT) | AbstractOperationCannotHaveImplementation | Warning | Body should be empty |
| Operation (ABSTRACT) | OverridingAbstractOperationWithValidParameters | Error | Parameter compatibility required |
| Operation (ABSTRACT) | BindingIsNotDefinedIfAbstract | Warning | No binding allowed |
| Operation (INSTANCE) | InstanceOperationHasImplementation | Error | Body or customImplementation required |
| Operation (INSTANCE) | BindingIsNotDefinedIfInstance | Warning | No binding allowed |
| Operation (INSTANCE) | OverridingOperationWithValidParameters | Error | Parameter compatibility required |
| Operation (INSTANCE) | ImplementationOfAbstractOperationIsStateful | Error | Must be stateful |
| Operation (INSTANCE) | StatefulFlagIsValid | Error | Stateful flag must match overridden |
| Operation (MAPPED) | MappedOperationContainerIsMapped | Error | Container must be mapped |
| Operation (MAPPED) | BindingOfMappedOperationIsValid | Error | Valid binding required |
| Operation (MAPPED) | BindingParametersOfMappedOperationAreValid | Error | Parameters must match binding |
| Operation (MAPPED) | MappedOperationShouldNotHaveImplementation | Warning | No body or custom allowed |
| Operation (MAPPED) | MappedOperationIsValid | Error | Cannot override inherited |
| Operation (STATIC) | BindingIsNotDefinedIfStatic | Warning | No binding allowed |
| Operation (STATIC) | InheritedNamesAndOwnStaticOperationNameAreUnique | Error | Name must be unique |
| Operation (STATIC) | StaticOperationHasImplementation | Error | Body or customImplementation required |
| Operation (All) | OperationNameIsNotSetter | Error | Name cannot be set+attribute |
| Operation (All) | OperationNameIsNotGetter | Error | Name cannot be get+attribute |
| Operation (All) | InitializerOperationIsValid | Error | Must be static without input |
| Operation (All) | InheritedNamesAndOwnNonStaticOperationNameAreUnique | Error | Name must not conflict |
| Operation (All) | UnmappedTransferObjectTypeHasStaticOperations | Error | Only static in unmapped |
| Operation (All) | StaticOperationIsNotOverridenByNonStaticOperation | Error | Cannot override static |
| Parameter | FaultCardinalityIsValid | Error | Fault must be 1..1 |
| Parameter | DerivedRangeHasRangeExpression | Error | Range expression required |

### Helper Methods Used

- `esmUtils.getInheritedAbstractOperationsByName(container, name)` - Gets inherited abstract operations
- `esmUtils.getInheritedNonAbstractOperationsByName(container, name)` - Gets inherited concrete operations
- `esmUtils.getInheritedStaticOperationsByName(container, name)` - Gets inherited static operations
- `esmUtils.getInheritedNonStaticOperationsByName(container, name)` - Gets inherited non-static operations
- `esmUtils.getInheritedNamedElementNamesWithoutOperations(container)` - Gets non-operation member names
- `esmUtils.getInheritedNonStaticOperationNames(container)` - Gets inherited non-static operation names
- `esmUtils.parametersAreCompatible(op1, op2)` - Checks parameter compatibility
- `esmUtils.bindingParametersAreCompatible(container, operation)` - Checks binding parameter compatibility
- `esmUtils.resolveBindingOfOperation(container, operation)` - Resolves operation binding
- `esmUtils.getAllDataMemberAndRelationFeatureNames(container)` - Gets attribute and relation names
