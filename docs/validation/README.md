# ESM Model Validation Reference

> Source: [JUDO Meta ESM](https://github.com/BlackBeltTechnology/judo-meta-esm)

## Overview

The ESM (Entity Service Model) validation system ensures models conform to metamodel semantics and business rules. It provides comprehensive validation for naming conventions, structural integrity, type consistency, cardinality rules, inheritance hierarchies, and UI configurations.

**Key Features:**
- Dual implementation: EVL (Epsilon) and native Java
- Constraint dependencies with `satisfies()` mechanism
- Guard conditions for conditional evaluation
- Error (Constraint) and Warning (Critique) severity levels
- Parallel execution support in Java implementation

## Validation Implementations

| Implementation | Description | Benefits |
|----------------|-------------|----------|
| **EVL** | Original Epsilon-based validation | Declarative, concise syntax |
| **Java** | Native Java with annotations | IDE support, type safety, better performance |

The Java validation framework provides identical semantics with:
- Full IDE support (autocomplete, refactoring, debugging)
- Compile-time type safety
- No interpretation overhead
- Parallel execution support
- Built-in result caching

## Validation Categories

| Category | Description | Documentation |
|----------|-------------|---------------|
| Namespace | Named elements, models, naming rules | [namespace.md](namespace.md) |
| Structure | Entity types, relations, data members | [structure.md](structure.md) |
| Type | Primitive types, enumerations, cardinality | [type.md](type.md) |
| Measure | Measures, units, measured types | [measure.md](measure.md) |
| Operation | Operations, parameters | [operation.md](operation.md) |
| AccessPoint | Actors, accesses, claims | [accesspoint.md](accesspoint.md) |
| UI | Views, tables, forms, widgets | [ui.md](ui.md) |
| Java Framework | Complete framework documentation | [java-validation-framework.md](java-validation-framework.md) |

## Constraint vs Critique

### Constraints (Errors)

Hard validation rules that must be satisfied. Violations produce errors requiring fixes.

```evl
constraint EntityTypeHasMapping {
    check: self.mapping.isDefined() and self.mapping.target = self
    message: "Entity type must have mapping"
}
```

### Critiques (Warnings)

Soft validation rules representing recommendations. Violations produce warnings.

```evl
critique EntityTypeNamesAreUnique {
    check: not ESM!EntityType.all.excluding(self).exists(t | t.name.toLowerCase() == self.name.toLowerCase())
    message: "Duplicate entity type name: " + self.name
}
```

## Validation Syntax

### Guard Conditions

Constraints evaluate only when guard conditions pass:

```evl
context ESM!DataMember {
    guard: self.memberType = ESM!MemberType#DERIVED and self.satisfies("NamedElementHasContainer")
    
    constraint GetterIsNotEmptyIfTypeIsDerived {
        check: self.getterExpression.isDefined() and self.getterExpression.trim().length() > 0
        message: "Getter of derived data member cannot be empty."
    }
}
```

### Constraint Dependencies

Constraints can depend on other constraints:

```evl
constraint BindingIsValid {
    guard: self.satisfies("BindingIsSetIfMapped") and self.satisfies("ContainerHasMappingIfMapped")
    check: ...
}
```

## Validation Architecture

```
esm.evl (main entry point)
├── namespace/_importNamespace.evl
│   ├── namedElement.evl
│   └── model.evl
├── structure/_importStructure.evl
│   ├── entityType.evl
│   ├── generalization.evl
│   ├── class.evl
│   ├── constraint.evl
│   ├── dataMember.evl
│   ├── dataFeature.evl
│   ├── staticData.evl
│   ├── oneWayRelationMember.evl
│   ├── twoWayRelationMember.evl
│   ├── relationFeature.evl
│   ├── staticNavigation.evl
│   ├── sequence.evl
│   ├── entitySequence.evl
│   ├── transferObjectType.evl
│   ├── referenceTypedElement.evl
│   └── queryFeature.evl
├── type/_importType.evl
│   ├── enumerationType.evl
│   ├── enumerationMember.evl
│   ├── numeric.evl
│   ├── string.evl
│   ├── timestamp.evl
│   ├── time.evl
│   └── cardinality.evl
├── measure/_importMeasure.evl
│   ├── measure.evl
│   ├── unit.evl
│   ├── durationUnit.evl
│   └── measuredType.evl
├── operation/_importOperation.evl
│   ├── operation.evl
│   └── parameter.evl
├── accesspoint/_importAccesspoint.evl
│   ├── actorType.evl
│   └── access.evl
└── ui/_importUi.evl
    ├── actionButton.evl
    ├── actionGroup.evl
    ├── component.evl
    ├── container.evl
    ├── dataColumn.evl
    ├── dataField.evl
    ├── icon.evl
    ├── menuItem.evl
    ├── widget.evl
    ├── operationForm.evl
    ├── referenceField.evl
    ├── tableOperation.evl
    ├── tabularReferenceField.evl
    ├── transferObjectTable.evl
    └── transferObjectView.evl
```

## EsmUtils Helper Methods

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

## Common Validation Errors

| Error | Description | Resolution |
|-------|-------------|------------|
| `NamedElementHasContainer` | Element has no parent | Ensure proper containment |
| `NamedElementIsUniqueInItsContainer` | Duplicate name | Rename to unique name |
| `EntityTypeHasMapping` | Missing mapping | Add mapping pointing to self |
| `InheritanceIsNotRecursive` | Circular inheritance | Fix inheritance hierarchy |
| `CardinalityLowerIsGreaterThanOrEqualToZero` | Negative lower bound | Set lower >= 0 |
| `LowerMustBeLessOrEqualToUpper` | Invalid cardinality range | Fix lower/upper bounds |

## Common Validation Warnings

| Warning | Description | Recommendation |
|---------|-------------|----------------|
| `EntityTypeNamesAreUnique` | Duplicate entity type names | Use unique names |
| `EnumerationContainsAtLeastTwoMembers` | Enum has < 2 members | Add more members |
| `BaseUnitShouldBeDefined` | Measure has no base unit | Define a base unit |
| `AbstractTypeHasNonAbstractSubType` | No concrete subtype | Add concrete subtype |

## Running Validation

Validation executes via `esm-plugin-validator.evl`:

```evl
import "esm.evl";

pre {
  var esmUtils = new Native("hu.blackbelt.judo.meta.esm.runtime.EsmUtils");
}
```

For Java validation:

```java
EsmValidator validator = new EsmValidator();
List<ValidationResult> results = validator.validate(esmModel);
```

## See Also

- [Judo Zeta Framework](https://github.com/BlackBeltTechnology/judo-zeta) - Main Zeta framework repository
- [Zeta Validation Guide](https://github.com/BlackBeltTechnology/judo-zeta/blob/develop/docs/validation/index.md) - Zeta validation documentation
- [EVL to Zeta Migration](https://github.com/BlackBeltTechnology/judo-zeta/blob/develop/docs/validation/evl-migration.md) - Migration guide from EVL to Zeta
- [Epsilon Documentation](https://eclipse.dev/epsilon/) - Official Epsilon platform documentation
