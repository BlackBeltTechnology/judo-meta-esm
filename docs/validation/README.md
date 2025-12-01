# ESM Model Validation Documentation

This documentation describes the comprehensive validation system for the JUDO ESM (Entity Service Model) metamodel. The validation is implemented using EVL (Epsilon Validation Language), which provides constraint and critique definitions for model elements.

## Overview

The ESM validation system ensures that models conform to the metamodel semantics and business rules. It validates:

- **Naming conventions** - Element names must follow specific patterns
- **Structural integrity** - Relationships between model elements
- **Type consistency** - Type compatibility across features
- **Cardinality rules** - Valid lower/upper bounds
- **Inheritance rules** - Proper generalization hierarchies
- **UI consistency** - Valid UI component configurations

## Validation Categories

| Category | Description | Documentation |
|----------|-------------|---------------|
| [Namespace](namespace.md) | Named elements, models, naming rules | Core naming validations |
| [Structure](structure.md) | Entity types, relations, data members | Structural validations |
| [Type](type.md) | Primitive types, enumerations, cardinality | Type system validations |
| [Measure](measure.md) | Measures, units, measured types | Measurement validations |
| [Operation](operation.md) | Operations, parameters | Operation validations |
| [AccessPoint](accesspoint.md) | Actors, accesses, claims | Access point validations |
| [UI](ui.md) | Views, tables, forms, widgets | UI component validations |

## Constraint vs Critique

The ESM validation distinguishes between two types of validation rules:

### Constraints (Errors)

Constraints represent **hard validation rules** that must be satisfied for the model to be valid. Violations result in errors that must be fixed.

```evl
constraint EntityTypeHasMapping {
    check: self.mapping.isDefined() and self.mapping.target = self
    message: "Entity type: " + self.name + " must have mapping..."
}
```

### Critiques (Warnings)

Critiques represent **soft validation rules** that are recommended but not required. Violations result in warnings.

```evl
critique EntityTypeNamesAreUnique {
    check: not ESM!EntityType.all.excluding(self).exists(t | t.name.toLowerCase() == self.name.toLowerCase())
    message: "There are two or more entity types of the same name: " + self.name
}
```

## Validation Architecture

```
esm.evl (main entry point)
    |
    +-- structure/_importStructure.evl
    |       +-- entityType.evl
    |       +-- generalization.evl
    |       +-- class.evl
    |       +-- constraint.evl
    |       +-- dataMember.evl
    |       +-- dataFeature.evl
    |       +-- staticData.evl
    |       +-- oneWayRelationMember.evl
    |       +-- twoWayRelationMember.evl
    |       +-- relationFeature.evl
    |       +-- staticNavigation.evl
    |       +-- sequence.evl
    |       +-- entitySequence.evl
    |       +-- transferObjectType.evl
    |       +-- referenceTypedElement.evl
    |       +-- queryFeature.evl
    |
    +-- type/_importType.evl
    |       +-- enumerationType.evl
    |       +-- enumerationMember.evl
    |       +-- numeric.evl
    |       +-- string.evl
    |       +-- timestamp.evl
    |       +-- time.evl
    |       +-- cardinality.evl
    |
    +-- measure/_importMeasure.evl
    |       +-- measure.evl
    |       +-- unit.evl
    |       +-- durationUnit.evl
    |       +-- measuredType.evl
    |
    +-- operation/_importOperation.evl
    |       +-- operation.evl
    |       +-- parameter.evl
    |
    +-- namespace/_importNamespace.evl
    |       +-- namedElement.evl
    |       +-- model.evl
    |
    +-- accesspoint/_importAccesspoint.evl
    |       +-- actorType.evl
    |       +-- access.evl
    |
    +-- ui/_importUi.evl
            +-- actionButton.evl
            +-- actionGroup.evl
            +-- component.evl
            +-- container.evl
            +-- dataColumn.evl
            +-- dataField.evl
            +-- icon.evl
            +-- menuItem.evl
            +-- widget.evl
            +-- operationForm.evl
            +-- referenceField.evl
            +-- tableOperation.evl
            +-- tabularReferenceField.evl
            +-- transferObjectTable.evl
            +-- transferObjectView.evl
```

## Running Validation

The validation is executed via the `esm-plugin-validator.evl` entry point which:

1. Imports all validation rules from `esm.evl`
2. Initializes the `esmUtils` helper from Java: `hu.blackbelt.judo.meta.esm.runtime.EsmUtils`

```evl
import "esm.evl";

pre {
  var esmUtils = new Native("hu.blackbelt.judo.meta.esm.runtime.EsmUtils");
}
```

## Guard Conditions

Many constraints use guard conditions to determine when they should be evaluated:

```evl
context ESM!DataMember {
    guard: self.memberType = ESM!MemberType#DERIVED and self.satisfies("NamedElementHasContainer")
    
    constraint GetterIsNotEmptyIfTypeIsDerived {
        check: self.getterExpression.isDefined() and self.getterExpression.trim().length() > 0
        message: "Getter of derived data member cannot be empty."
    }
}
```

## Constraint Dependencies

Constraints can depend on other constraints using `satisfies()`:

```evl
constraint BindingIsValid {
    guard: self.satisfies("BindingIsSetIfMapped") and self.satisfies("ContainerHasMappingIfMapped")
    check: ...
    message: ...
}
```

## EsmUtils Helper Methods

The validation uses helper methods from `EsmUtils` Java class:

| Method | Description |
|--------|-------------|
| `getAllSuperTypes(type)` | Get all supertypes including transitive |
| `getAllDataMembers(type)` | Get all data members including inherited |
| `getAllRelationFeatures(type)` | Get all relation features including inherited |
| `getAllOperations(type)` | Get all operations including inherited |
| `getInheritedNamedElementNamesWithOperations(type)` | Get inherited element names |
| `isExposedByHumanActorKind(type)` | Check if exposed to human actors |
| `isExposedBySystemActorKind(type)` | Check if exposed to system actors |
| `parametersAreCompatible(op1, op2)` | Check parameter compatibility |
| `isRegex(pattern)` | Validate regex pattern |
| `getRate(unit, durationType)` | Get conversion rate between units |

## Quick Reference

### Most Common Validation Errors

| Error | Description | Solution |
|-------|-------------|----------|
| `NamedElementHasContainer` | Element has no parent | Ensure element is properly contained |
| `NamedElementIsUniqueInItsContainer` | Duplicate name in container | Rename to unique name |
| `EntityTypeHasMapping` | Entity type missing mapping | Add mapping pointing to self |
| `InheritanceIsNotRecursive` | Circular inheritance | Fix inheritance hierarchy |
| `CardinalityLowerIsGreaterThanOrEqualToZero` | Negative lower bound | Set lower >= 0 |
| `LowerMustBeLessOrEqualToUpper` | Invalid cardinality range | Fix lower/upper bounds |

### Most Common Validation Warnings

| Warning | Description | Recommendation |
|---------|-------------|----------------|
| `EntityTypeNamesAreUnique` | Duplicate entity type names | Use unique names |
| `EnumerationContainsAtLeastTwoMembers` | Enum has < 2 members | Add more members |
| `BaseUnitShouldBeDefined` | Measure has no base unit | Define a base unit |
| `AbstractTypeHasNonAbstractSubType` | Abstract type has no concrete subtype | Add concrete subtype |
