# Operation Validation Reference

> Source: [JUDO Meta ESM](https://github.com/BlackBeltTechnology/judo-meta-esm)

## Overview

Operation validations ensure proper configuration of operations and parameters in the ESM metamodel. These rules enforce operation type semantics, binding validity, inheritance rules, and parameter compatibility.

**Key Concepts:**
- **Operation**: Executable behavior with optional input, output, and fault parameters
- **Binding**: Reference to underlying operation for mapped operations
- **Stateful Operations**: Operations that may modify state
- **Custom Implementation**: External implementation rather than body expression

## Operation Types

| Type | Description | Container | Implementation |
|------|-------------|-----------|----------------|
| `ABSTRACT` | Contract for subclasses | Abstract EntityType | No body |
| `INSTANCE` | Concrete implementation | EntityType / TransferObjectType | Body required |
| `MAPPED` | Delegates to entity operation | Mapped TransferObjectType | Binding required |
| `STATIC` | Class-level operation | Any | Body required |

## Abstract Operation Validations

**Guard:** `operationType == ABSTRACT`

| Constraint | Type | Description |
|------------|------|-------------|
| `AbstractOperationBelongsToEntityType` | Error | Must be in EntityType |
| `AbstractOperationBelongsToAbstractEntityType` | Error | EntityType must be abstract |
| `AbstractOperationIsValid` | Error | No non-abstract impl in hierarchy |
| `AbstractOperationCannotHaveImplementation` | Warning | Body should be empty |
| `OverridingAbstractOperationWithValidParameters` | Error | Parameter compatibility |
| `BindingIsNotDefinedIfAbstract` | Warning | No binding allowed |

### AbstractOperationBelongsToAbstractEntityType

**Context:** `ESM!Operation` (ABSTRACT)

Abstract operations can only exist in abstract entity types.

```evl
constraint AbstractOperationBelongsToAbstractEntityType {
    guard: self.satisfies("AbstractOperationBelongsToEntityType")
    check: self.eContainer.`abstract`
    message: "Container must be abstract entity type"
}
```

**Valid:**
```
EntityType Order {
    abstract: true
    operations: [
        Operation calculateTotal { operationType: ABSTRACT }
    ]
}
```

**Invalid:**
```
EntityType Order {
    abstract: false  // Error!
    operations: [
        Operation calculateTotal { operationType: ABSTRACT }
    ]
}
```

---

## Instance Operation Validations

**Guard:** `operationType == INSTANCE`

| Constraint | Type | Description |
|------------|------|-------------|
| `InstanceOperationHasImplementation` | Error | Body or customImpl required |
| `BindingIsNotDefinedIfInstance` | Warning | No binding allowed |
| `OverridingOperationWithValidParameters` | Error | Parameter compatibility |
| `ImplementationOfAbstractOperationIsStateful` | Error | Must be stateful if implementing abstract |
| `StatefulFlagIsValid` | Error | Stateful flag must match overridden |

### InstanceOperationHasImplementation

**Context:** `ESM!Operation` (INSTANCE)

Instance operations must have concrete implementations.

```evl
constraint InstanceOperationHasImplementation {
    check: self.customImplementation or (self.body.isDefined() and self.body.trim().length() > 0)
    message: "Instance operation must have implementation"
}
```

**Valid:**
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

---

## Mapped Operation Validations

**Guard:** `operationType == MAPPED`

| Constraint | Type | Description |
|------------|------|-------------|
| `MappedOperationContainerIsMapped` | Error | Container must be mapped TOT |
| `BindingOfMappedOperationIsValid` | Error | Valid binding required |
| `BindingParametersOfMappedOperationAreValid` | Error | Parameters must match |
| `MappedOperationShouldNotHaveImplementation` | Warning | No body allowed |
| `MappedOperationIsValid` | Error | Cannot override inherited |

### BindingOfMappedOperationIsValid

**Context:** `ESM!Operation` (MAPPED)

Mapped operations must have valid bindings to entity operations.

```evl
constraint BindingOfMappedOperationIsValid {
    guard: self.satisfies("MappedOperationContainerIsMapped")
    check: self.binding.isDefined() and self.binding.trim().length() > 0 
           and esmUtils.resolveBindingOfOperation(self.eContainer, self).isPresent()
    message: "Binding must reference valid entity operation"
}
```

**Valid:**
```
EntityType Order {
    Operation calculateTotal { operationType: INSTANCE, body: "..." }
}

TransferObjectType OrderDTO {
    mapping: Order
    operations: [
        Operation getTotal { 
            operationType: MAPPED
            binding: "calculateTotal"
        }
    ]
}
```

---

## Static Operation Validations

**Guard:** `operationType == STATIC`

| Constraint | Type | Description |
|------------|------|-------------|
| `BindingIsNotDefinedIfStatic` | Warning | No binding allowed |
| `InheritedNamesAndOwnStaticOperationNameAreUnique` | Error | Name must be unique |
| `StaticOperationHasImplementation` | Error | Body or customImpl required |

### StaticOperationHasImplementation

**Context:** `ESM!Operation` (STATIC)

Static operations must have concrete implementations.

```evl
constraint StaticOperationHasImplementation {
    check: self.customImplementation or (self.body.isDefined() and self.body.trim().length() > 0)
    message: "Static operation must have implementation"
}
```

---

## General Operation Validations

Applies to all operation types.

| Constraint | Type | Description |
|------------|------|-------------|
| `OperationNameIsNotSetter` | Error | Name cannot be set+attribute |
| `OperationNameIsNotGetter` | Error | Name cannot be get+attribute |
| `InitializerOperationIsValid` | Error | Must be static without input |
| `InheritedNamesAndOwnNonStaticOperationNameAreUnique` | Error | Name must not conflict |
| `UnmappedTransferObjectTypeHasStaticOperations` | Error | Only static in unmapped TOT |
| `StaticOperationIsNotOverridenByNonStaticOperation` | Error | Cannot override static |

### OperationNameIsNotSetter

**Context:** `ESM!Operation`

Operation names cannot conflict with generated setters.

```evl
constraint OperationNameIsNotSetter {
    check: not esmUtils.getAllDataMemberAndRelationFeatureNames(self.eContainer())
               .exists(n | self.name.toLowerCase().equals("set" + n.toLowerCase()))
    message: "Name cannot be attribute setter"
}
```

**Invalid:**
```
EntityType Customer {
    attributes: [name: String]
    operations: [
        Operation setName { ... }  // Conflicts with generated setter
    ]
}
```

---

### InitializerOperationIsValid

**Context:** `ESM!Operation`

Initializer operations must be static with no input.

```evl
constraint InitializerOperationIsValid {
    check: self.initializer implies (self.operationType == ESM!OperationType#STATIC and self.input.isUndefined())
    message: "Initializer must be static without input"
}
```

**Valid:**
```
Operation createDefault {
    operationType: STATIC
    initializer: true
    output: OrderDTO
}
```

---

## Parameter Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `FaultCardinalityIsValid` | Error | Fault must be 1..1 |
| `DerivedRangeHasRangeExpression` | Error | Range expression required |

### FaultCardinalityIsValid

**Context:** `ESM!Parameter` (in faults)

Fault parameters must have cardinality 1..1.

```evl
constraint FaultCardinalityIsValid {
    guard: self.eContainer.faults.includes(self)
    check: self.lower == 1 and self.upper == 1
    message: "Fault cardinality must be 1..1"
}
```

**Valid:**
```
Operation processPayment {
    faults: [
        Parameter paymentError { type: PaymentException, lower: 1, upper: 1 }
    ]
}
```

---

### DerivedRangeHasRangeExpression

**Context:** `ESM!Parameter` (input with DERIVED range)

Derived range parameters must have range expression.

```evl
constraint DerivedRangeHasRangeExpression {
   guard: self.rangeType == ESM!RangeType#DERIVED and self.eContainer.input == self
   check: self.rangeExpression.isDefined() and self.rangeExpression.trim().length() > 0
   message: "Derived range expression must be defined"
}
```

**Valid:**
```
Operation selectCategory {
    input: Parameter selection {
        type: Category
        rangeType: DERIVED
        rangeExpression: "Category.all().filter(c | c.active)"
    }
}
```

---

## Operation Type Summary

| Type | Container | Implementation | Binding | Stateful |
|------|-----------|----------------|---------|----------|
| ABSTRACT | Abstract EntityType | Not allowed | Not allowed | N/A |
| INSTANCE | EntityType/TOT | Required | Not allowed | Optional |
| MAPPED | Mapped TOT | Not allowed | Required | N/A |
| STATIC | Any | Required | Not allowed | N/A |

## Helper Methods

| Method | Description |
|--------|-------------|
| `esmUtils.getInheritedAbstractOperationsByName(container, name)` | Get inherited abstract operations |
| `esmUtils.getInheritedNonAbstractOperationsByName(container, name)` | Get inherited concrete operations |
| `esmUtils.getInheritedStaticOperationsByName(container, name)` | Get inherited static operations |
| `esmUtils.parametersAreCompatible(op1, op2)` | Check parameter compatibility |
| `esmUtils.resolveBindingOfOperation(container, operation)` | Resolve operation binding |
| `esmUtils.getAllDataMemberAndRelationFeatureNames(container)` | Get attribute/relation names |

## Java Implementation Example

```java
@ValidationContext(ESM.Operation.class)
public class OperationValidations {

    @Constraint(name = "InstanceOperationHasImplementation",
                message = "Instance operation must have implementation: {0}")
    @Guard("isInstance")
    public boolean instanceOperationHasImplementation(Operation self) {
        return self.isCustomImplementation() || 
               (self.getBody() != null && !self.getBody().trim().isEmpty());
    }

    @Constraint(name = "BindingOfMappedOperationIsValid",
                message = "Binding must reference valid entity operation: {0}")
    @Guard("isMapped")
    @Satisfies("MappedOperationContainerIsMapped")
    public boolean bindingOfMappedOperationIsValid(Operation self, ValidationContext ctx) {
        return self.getBinding() != null && !self.getBinding().trim().isEmpty() &&
               EsmUtils.resolveBindingOfOperation(self.eContainer(), self).isPresent();
    }
}
```
