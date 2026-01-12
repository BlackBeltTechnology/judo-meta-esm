# Structure Validation Reference

> Source: [JUDO Meta ESM](https://github.com/BlackBeltTechnology/judo-meta-esm)

## Overview

Structure validations ensure proper configuration of entity types, transfer object types, relations, data members, generalizations, sequences, and constraints. These rules enforce inheritance hierarchies, mapping consistency, and member type semantics.

**Key Concepts:**
- Entity types must have self-referencing mappings
- Inheritance cannot be circular
- Data members have distinct behaviors based on member type (STORED, DERIVED, MAPPED, TRANSIENT)
- Bidirectional associations have strict partner requirements

## EntityType Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `EntityTypeNamesAreUnique` | Warning | Entity type names should be globally unique |
| `EntityTypeHasMapping` | Error | Entity type must have mapping targeting itself |
| `EntityTypeMustBeAbstractIfAnOperationIsAbstract` | Error | Must be abstract if has abstract operations |

### EntityTypeNamesAreUnique

**Context:** `ESM!EntityType`  
**Type:** Warning (Critique)

Entity type names should be globally unique across the model (case-insensitive).

```evl
critique EntityTypeNamesAreUnique {
    guard: self.satisfies("NamedElementIsUniqueInItsContainer")
    check: not ESM!EntityType.all.excluding(self).exists(t | t.name.toLowerCase() == self.name.toLowerCase())
    message: "Duplicate entity type name: " + self.name
}
```

---

### EntityTypeHasMapping

**Context:** `ESM!EntityType`  
**Type:** Error

Every entity type must have a mapping that points back to itself.

```evl
constraint EntityTypeHasMapping {
    check: self.mapping.isDefined() and self.mapping.target = self
    message: "Entity type must have mapping targeting itself: " + self.name
}
```

---

### EntityTypeMustBeAbstractIfAnOperationIsAbstract

**Context:** `ESM!EntityType`  
**Type:** Error

If an entity type has abstract operations without implementation, it must be abstract.

```evl
constraint EntityTypeMustBeAbstractIfAnOperationIsAbstract {
    check: esmUtils.getAllAbstractOperationsWithoutImplementation(self).size() > 0 implies self.abstract
    message: "Entity type must be abstract if it has abstract operations: " + self.name
}
```

---

## Class Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `InheritanceIsNotRecursive` | Error | Circular inheritance not allowed |
| `InheritingNamedElementsOfTheSameNameIsNotAllowed` | Error | Cannot inherit same-named elements from different supertypes |

### InheritanceIsNotRecursive

**Context:** `ESM!Class`  
**Type:** Error

Circular/recursive inheritance is not allowed.

```evl
constraint InheritanceIsNotRecursive {
    check: not esmUtils.getAllSuperTypes(self).contains(self)
    message: self.name + " has recursive inheritance"
}
```

---

### InheritingNamedElementsOfTheSameNameIsNotAllowed

**Context:** `ESM!Class`  
**Type:** Error

A class cannot inherit named elements (excluding operations) with the same name from different supertypes.

```evl
constraint InheritingNamedElementsOfTheSameNameIsNotAllowed {
    check: esmUtils.getInheritedNamedElementNamesWithoutOperations(self)
        .forAll(n | esmUtils.getAllSuperTypes(self)
            .collect(s | s.eContents()).flatten()
            .select(e | e.isKindOf(ESM!NamedElement))
            .select(e | e.name.toLowerCase() == n.toLowerCase()).size() == 1)
    message: self.name + " inherits elements with same name from different supertypes"
}
```

---

## Generalization Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer` | Error | EntityType generalization must target EntityType |
| `GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping` | Error | Must have mapping if generalization has mapping |
| `MappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject` | Error | Mapping must match or extend generalization's mapping |
| `GeneralizationMustBeAbstractIfEntityTypeIsAbstract` | Error | Target must be abstract if container is abstract |

### TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer

**Context:** `ESM!Generalization`  
**Guard:** Container is an EntityType

```evl
constraint TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer {
    guard: self.eContainer.isDefined() and self.eContainer.isKindOf(ESM!EntityType)
    check: self.target.isKindOf(ESM!EntityType)
    message: "Generalization target type must match container type"
}
```

---

### GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping

**Context:** `ESM!Generalization`  
**Guard:** Target has mapping

```evl
constraint GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping {
    guard: self.eContainer.isDefined() and self.target.mapping.isDefined()
    check: self.eContainer.mapping.isDefined()
    message: "Transfer object must have mapping because its generalization has one"
}
```

---

## DataMember Validations

### Member Type Summary

| Member Type | Container | Binding | Getter | Identifier |
|-------------|-----------|---------|--------|------------|
| STORED | EntityType only | self (critique) | - | allowed |
| DERIVED | any | self if EntityType (critique) | required | not allowed (critique) |
| MAPPED | TransferObjectType only | required | - | not allowed |
| TRANSIENT | TransferObjectType only | - | - | not allowed |

### Derived DataMember Rules

**Guard:** `memberType = MemberType#DERIVED`

| Constraint | Type | Description |
|------------|------|-------------|
| `GetterIsNotEmptyIfTypeIsDerived` | Error | Must have getter expression |
| `NotIdentifierIfTypeIsDerived` | Warning | Should not be identifier |
| `BindingIsSelfIfDerivedAndOwnerIsEntityType` | Warning | Binding should be self in EntityType |
| `DerivedDataMemberCannotBeRequired` | Error | Cannot be required |

```evl
constraint GetterIsNotEmptyIfTypeIsDerived {
    check: self.getterExpression.isDefined() and self.getterExpression.trim().length() > 0
    message: "Getter of derived data member cannot be empty: " + self.name
}
```

---

### Mapped DataMember Rules

**Guard:** `memberType = MemberType#MAPPED`

| Constraint | Type | Description |
|------------|------|-------------|
| `ContainerIsNotEntityTypeIfMapped` | Error | Cannot be in EntityType |
| `BindingIsDefinedIfMapped` | Error | Must have binding |
| `ContainerHasMappingIfMapped` | Error | Container must have mapping |
| `BindingIsValid` | Error | Binding must reference container's mapping target |
| `BindingDataTypeIsValid` | Error | Data type must match binding |
| `BindingIsNotMappedByOtherMappedAttribute` | Error | Binding must be unique |
| `MappedAttributeRequiredMatchesBindingRequired` | Error | Required flag must match |

```evl
constraint BindingIsValid {
    guard: self.satisfies("BindingIsDefinedIfMapped") and self.satisfies("ContainerHasMappingIfMapped")
    check: esmUtils.getAllSuperTypes(self.eContainer.mapping.target).including(self.eContainer.mapping.target)
            .collect(t | t.attributes).flatten().includes(self.binding)
    message: "Binding must reference container's mapping target: " + self.name
}
```

---

### Stored DataMember Rules

**Guard:** `memberType = MemberType#STORED`

| Constraint | Type | Description |
|------------|------|-------------|
| `ContainerIsEntityTypeIfStored` | Error | Must be in EntityType |
| `IdentifierCannotBeNumberWithScale` | Error | Identifier cannot be decimal |
| `BindingIsSelfIfStored` | Warning | Binding should be self |

```evl
constraint IdentifierCannotBeNumberWithScale {
    guard: self.satisfies("ContainerIsEntityTypeIfStored") and self.identifier and self.dataType.isKindOf(ESM!NumericType)
    check: self.dataType.scale == 0
    message: "Identifier cannot be numeric with scale: " + self.name
}
```

---

### Transient DataMember Rules

**Guard:** `memberType = MemberType#TRANSIENT`

| Constraint | Type | Description |
|------------|------|-------------|
| `ContainerIsNotEntityTypeIfTransient` | Error | Cannot be in EntityType |
| `NotIdentifierIfTransient` | Error | Cannot be identifier |

---

## OneWayRelationMember Validations

### Derived OneWayRelation Rules

| Constraint | Type | Description |
|------------|------|-------------|
| `NotReverseCascadeDeleteIfDerived` | Error | Cannot have reverse cascade delete |
| `NotCompositionIfDerived` | Error | Cannot be composition |
| `GetterIsNotEmptyIfDerived` | Error | Must have getter expression |
| `BindingIsSelfIfDerivedAndOwnerIsEntityType` | Warning | Binding should be self |
| `TargetHasMappingIfDerived` | Error | Target must have mapping |
| `DerivedRelationIsSingleOrCollection` | Error | Must be single or collection |

### Mapped OneWayRelation Rules

| Constraint | Type | Description |
|------------|------|-------------|
| `ContainerIsNotEntityTypeIfMapped` | Error | Cannot be in EntityType |
| `ContainerHasMappingIfMapped` | Error | Container must have mapping |
| `TargetHasMappingIfMapped` | Error | Target must have mapping |
| `NotContainmentIfMapped` | Warning | Should not be containment |
| `BindingIsSetIfMapped` | Error | Must have binding |
| `BindingIsValid` | Error | Binding must be valid |
| `BindingTargetIsValid` | Error | Binding target must match |
| `CardinalityMatchesBindingCardinality` | Error | Cardinality must match |
| `BindingIsNotMappedByOtherMappedRelation` | Error | Binding must be unique |
| `AggregationOnBothSidesAreNotAllowed` | Error | No double aggregation |

### Stored OneWayRelation Rules

| Constraint | Type | Description |
|------------|------|-------------|
| `ContainerIsEntityType` | Error | Must be in EntityType |
| `NotContainmentAndNotReverseCascadeDelete` | Error | Constraint combination |
| `BindingIsSelfIfStored` | Warning | Binding should be self |

### Transient OneWayRelation Rules

| Constraint | Type | Description |
|------------|------|-------------|
| `ContainerIsNotEntityTypeIfTransient` | Error | Cannot be in EntityType |
| `NotCompositionIfTransient` | Error | Cannot be composition |
| `AggregationIfTransient` | Error | Must be aggregation |

---

## TwoWayRelationMember Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `TwoWayRelationIsStored` | Error | Must be stored |
| `TwoWayRelationContainerIsEntityType` | Error | Must be in EntityType |
| `PartnerIsNotSelf` | Error | Partner cannot be self |
| `ValidPartnerRelations` | Error | Partners must reference each other |
| `ValidPartnerType` | Error | Partner type must match |
| `AtLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound` | Warning | One side should have lower=0 |
| `TwoWayRelationIsNotComposition` | Error | Cannot be composition |
| `AggregationOnBothSidesAreNotAllowed` | Error | No double aggregation |

```evl
constraint PartnerIsNotSelf {
    check: self.partner <> self
    message: "Self partner relation found: " + self.name
}

constraint ValidPartnerRelations {
    check: self.partner.partner = self
    message: "Partner must reference back: " + self.name
}
```

---

## RelationFeature Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `InheritedNamesAndOwnRelationNameAreUnique` | Error | Name must not conflict with inherited |
| `RelationOfEntityTypeTargetsEntityType` | Error | EntityType relation must target EntityType |
| `RelationOfTransferObjectTypeTargetsTransferObjectType` | Error | TOT relation must target TOT |
| `ReverseCascadeDeleteCardinalityIsValid` | Error | Upper must be 1 for reverse cascade |
| `ReverseCascadeDeleteContainerIsValid` | Error | Container must be valid |
| `TargetIsNotAbstract` | Error | Target cannot be abstract for composition |
| `AggregationIfContainerIsUnmapped` | Error | Must be aggregation if unmapped |
| `DerivedRangeHasRangeExpression` | Error | Derived range must have expression |
| `QueryMustBeAssociation` | Error | Query must be association |
| `AnyRangeIsExposedByHumanActor` | Warning | Should be exposed to human actors |

---

## TransferObjectType Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `TransferObjectTypeNamesAreUnique` | Warning | Names should be globally unique |
| `TargetOfMappingMustBeEntityType` | Error | Mapping target must be EntityType |
| `InheritedStaticOperationParametersAreValid` | Error | Static operation params must match |
| `InheritedNonStaticOperationParametersAreValid` | Error | Non-static params must match |
| `InheritedStaticAndNonStaticOperationNamesAreUnique` | Error | No name conflicts |
| `NeedToOverrideMultipleNonStaticOperationImplementations` | Error | Must override conflicts |
| `NeedToOverrideMultipleStaticOperationImplementations` | Error | Must override conflicts |
| `AllRequiredFeaturesHaveBindingIfCreatable` | Error | Required features need binding |
| `ViewIsDefinedIfOutputType` | Error | Must have view if output type |
| `TableIsDefinedIfOutputType` | Error | Must have table if output type |
| `TableIsDefinedIfInputType` | Error | Must have table if input type |
| `FormIsDefinedIfInputType` | Error | Must have form if input type |
| `AbstractTypeHasNonAbstractSubType` | Warning | Should have concrete subtype |
| `RequiredAbstractTypeHasNonAbstractSubType` | Error | Must have concrete subtype if required |
| `QueryParameterTypeShouldBeFlat` | Warning | Query params should be flat |

---

## Sequence Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `ValidInitialValue` | Error | Initial >= 0 |
| `ValidIncrement` | Error | Increment > 0 |
| `ValidMaximumValue` | Error | Max >= initial + increment |
| `InheritedAndOwnSequenceNameIsUniqueInEntityType` | Error | Name must be unique |

```evl
constraint ValidInitialValue {
    check: self.initialValue >= 0
    message: "Initial value must be >= 0: " + self.name
}

constraint ValidIncrement {
    check: self.increment > 0
    message: "Increment must be > 0: " + self.name
}
```

---

## InvariantConstraint Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `InheritedAndOwnConstraintNameIsUniqueInEntityType` | Error | Name must not conflict with inherited |

---

## StaticData Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `StaticDataNamesAreUnique` | Warning | Names should be unique |
| `StaticDataGetterCannotBeEmpty` | Error | Getter must be defined |

---

## Java Implementation Example

```java
@ValidationContext(ESM.EntityType.class)
public class EntityTypeValidations {

    @Constraint(name = "EntityTypeHasMapping",
                message = "Entity type must have mapping targeting itself: {0}")
    public boolean entityTypeHasMapping(EntityType self) {
        return self.getMapping() != null && 
               self.getMapping().getTarget() == self;
    }

    @Critique(name = "EntityTypeNamesAreUnique",
              message = "Duplicate entity type name: {0}")
    @Satisfies("NamedElementIsUniqueInItsContainer")
    public boolean entityTypeNamesAreUnique(EntityType self, ValidationContext ctx) {
        return ctx.getAll(EntityType.class).stream()
            .filter(t -> t != self)
            .noneMatch(t -> t.getName().equalsIgnoreCase(self.getName()));
    }
}
```
