# Structure Validation Rules

This document describes all validation rules for structural elements including entity types, transfer object types, relations, data members, and related concepts.

## EntityType Validations

### EntityTypeNamesAreUnique

**Type:** Critique (Warning)

**Context:** `ESM!EntityType`

**Guard:** `satisfies("NamedElementIsUniqueInItsContainer")`

**Description:** Entity type names should be globally unique across the model (case-insensitive).

```evl
critique EntityTypeNamesAreUnique {
    guard: self.satisfies("NamedElementIsUniqueInItsContainer")
    check: not ESM!EntityType.all.excluding(self).exists(t | t.name.toLowerCase() == self.name.toLowerCase())
    message: "There are two or more entity types of the same name: " + self.name
}
```

---

### EntityTypeHasMapping

**Type:** Constraint (Error)

**Context:** `ESM!EntityType`

**Description:** Every entity type must have a mapping that points back to itself.

```evl
constraint EntityTypeHasMapping {
    check: self.mapping.isDefined() and self.mapping.target = self
    message: "Entity type: " + self.name + " must have mapping with a target pointing to the entity type"
}
```

---

### EntityTypeMustBeAbstractIfAnOperationIsAbstract

**Type:** Constraint (Error)

**Context:** `ESM!EntityType`

**Description:** If an entity type has abstract operations without implementation, the entity type itself must be abstract.

```evl
constraint EntityTypeMustBeAbstractIfAnOperationIsAbstract {
    check: esmUtils.getAllAbstractOperationsWithoutImplementation(self).size() > 0 implies self.abstract
    message: "Entity type: " + self.name + " must be abstract if it has abstract operations: " + esmUtils.getAllAbstractOperationsWithoutImplementation(self).concat(",")
}
```

---

## Class Validations

### InheritingNamedElementsOfTheSameNameIsNotAllowed

**Type:** Constraint (Error)

**Context:** `ESM!Class`

**Description:** A class cannot inherit named elements (excluding operations) with the same name from different supertypes.

```evl
constraint InheritingNamedElementsOfTheSameNameIsNotAllowed {
    check: esmUtils.getInheritedNamedElementNamesWithoutOperations(self)
        .forAll(n | esmUtils.getAllSuperTypes(self)
            .collect(s | s.eContents()).flatten()
            .select(e | e.isKindOf(ESM!NamedElement))
            .select(e | e.name.toLowerCase() == n.toLowerCase()).size() == 1)
    message: self.name + " is inheriting named elements of the same name."
}
```

---

### InheritanceIsNotRecursive

**Type:** Constraint (Error)

**Context:** `ESM!Class`

**Description:** Circular/recursive inheritance is not allowed.

```evl
constraint InheritanceIsNotRecursive {
    check: not esmUtils.getAllSuperTypes(self).contains(self)
    message: self.name + " is recursive"
}
```

---

## Generalization Validations

### TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer

**Type:** Constraint (Error)

**Context:** `ESM!Generalization`

**Guard:** Container is an EntityType

**Description:** If a generalization is contained in an EntityType, its target must also be an EntityType.

```evl
constraint TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer {
    guard: self.eContainer.isDefined() and self.eContainer.isKindOf(ESM!EntityType)
    check: self.target.isKindOf(ESM!EntityType)
    message: "Type of generalization target: " + self.target.name + " doesn't match type of the container: " + self.eContainer.name
}
```

---

### GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping

**Type:** Constraint (Error)

**Context:** `ESM!Generalization`

**Description:** If a generalization's target has a mapping, the generalized transfer object type must also have a mapping.

```evl
constraint GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping {
    guard: self.eContainer.isDefined() and self.target.mapping.isDefined()
    check: self.eContainer.mapping.isDefined()
    message: "Transfer object type: " + self.eContainer.name + " must have mapping, because its generalization: " + self.target.name + " has one"
}
```

---

### MappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject

**Type:** Constraint (Error)

**Context:** `ESM!Generalization`

**Description:** The mapping of a generalized transfer object type must match or extend the mapping of its generalization.

```evl
constraint MappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject {
    guard: self.eContainer.isDefined() and self.target.mapping.isDefined() and
            self.satisfies("GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping")
    check: self.target.mapping.target = self.eContainer.mapping.target
        or esmUtils.getAllSuperTypes(self.eContainer.mapping.target).includes(self.target.mapping.target)
    message: "Mapping of generalized transfer object type: " + self.eContainer.name + " must match the mapping of generalization: " + self.target.name
}
```

---

### GeneralizationMustBeAbstractIfEntityTypeIsAbstract

**Type:** Constraint (Error)

**Context:** `ESM!Generalization`

**Guard:** Container is an abstract EntityType

**Description:** If an abstract entity type extends another entity type, that target must also be abstract.

```evl
constraint GeneralizationMustBeAbstractIfEntityTypeIsAbstract {
    guard: self.eContainer.isDefined() and self.eContainer.isKindOf(ESM!EntityType) and self.eContainer.abstract and self.satisfies("TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer")
    check: self.target.abstract
    message: "Generalization of abstract entity type: " + self.eContainer.name + " must be abstract"
}
```

---

## DataMember Validations

### Derived DataMember Rules

**Guard:** `memberType = MemberType#DERIVED`

#### GetterIsNotEmptyIfTypeIsDerived

**Type:** Constraint (Error)

**Description:** Derived data members must have a getter expression.

```evl
constraint GetterIsNotEmptyIfTypeIsDerived {
    check: self.getterExpression.isDefined() and self.getterExpression.trim().length() > 0
    message: "Getter of derived data member: " + self.name + " (in: " + self.eContainer.name + ") cannot be empty."
}
```

#### NotIdentifierIfTypeIsDerived

**Type:** Critique (Warning)

**Description:** Derived data members should not be identifiers.

```evl
critique NotIdentifierIfTypeIsDerived {
    check: not self.identifier
    message: "Derived data member: " + self.name + " (in: " + self.eContainer.name + ") cannot be identifier."
}
```

#### DerivedDataMemberCannotBeRequired

**Type:** Constraint (Error)

**Description:** Derived data members cannot be required.

```evl
constraint DerivedDataMemberCannotBeRequired {
    check: not self.required
    message: "Derived data member: " + self.name + " in: " + self.eContainer.name + " cannot be required."
}
```

---

### Mapped DataMember Rules

**Guard:** `memberType = MemberType#MAPPED`

#### ContainerIsNotEntityTypeIfMapped

**Type:** Constraint (Error)

**Description:** Entity types cannot contain mapped data members.

```evl
constraint ContainerIsNotEntityTypeIfMapped {
    check: not self.eContainer.isKindOf(ESM!EntityType)
    message: "Entity type cannot contain mapped data member: " + self.name + " (in: " + self.eContainer.name + ")."
}
```

#### BindingIsDefinedIfMapped

**Type:** Constraint (Error)

**Description:** Mapped data members must have a binding defined.

```evl
constraint BindingIsDefinedIfMapped {
    check: self.binding.isDefined()
    message: "Mapped data member: " + self.name + " (in: " + self.eContainer.name + ") must have binding."
}
```

#### BindingIsValid

**Type:** Constraint (Error)

**Guard:** `satisfies("BindingIsDefinedIfMapped") and satisfies("ContainerHasMappingIfMapped")`

**Description:** The binding must reference an attribute from the container's mapping target.

```evl
constraint BindingIsValid {
    guard: self.satisfies("BindingIsDefinedIfMapped") and self.satisfies("ContainerHasMappingIfMapped")
    check: esmUtils.getAllSuperTypes(self.eContainer.mapping.target).including(self.eContainer.mapping.target)
            .collect(t | t.attributes).flatten().includes(self.binding)
    message: "Binding of data member: " + self.name + " (in: " + self.eContainer.name + ") must match the container's mapping."
}
```

#### BindingDataTypeIsValid

**Type:** Constraint (Error)

**Description:** The data type of a mapped data member must match its binding's data type.

```evl
constraint BindingDataTypeIsValid {
    guard: self.satisfies("BindingIsDefinedIfMapped") 
            and self.satisfies("BindingIsValid") 
            and self.satisfies("ContainerHasMappingIfMapped")
    check: self.binding.dataType == self.dataType
    message: "Data type of data member: " + self.name + " must match the data type of its binding: " + self.binding.name
}
```

---

### Stored DataMember Rules

**Guard:** `memberType = MemberType#STORED`

#### ContainerIsEntityTypeIfStored

**Type:** Constraint (Error)

**Description:** Stored data members can only be contained in entity types.

```evl
constraint ContainerIsEntityTypeIfStored {
    check: self.eContainer.isKindOf(ESM!EntityType)
    message: "Container of stored data member: " + self.name + " must be in entity type."
}
```

#### IdentifierCannotBeNumberWithScale

**Type:** Constraint (Error)

**Description:** Identifier stored data members cannot be numeric types with scale (decimals).

```evl
constraint IdentifierCannotBeNumberWithScale {
    guard: self.satisfies("ContainerIsEntityTypeIfStored")
            and self.identifier
            and self.dataType.isKindOf(ESM!NumericType)
    check: self.dataType.scale == 0
    message: "Identifier stored data member: " + self.name + " cannot be numeric type with scale."
}
```

---

### Transient DataMember Rules

**Guard:** `memberType = MemberType#TRANSIENT`

#### ContainerIsNotEntityTypeIfTransient

**Type:** Constraint (Error)

**Description:** Transient data members cannot be contained in entity types.

```evl
constraint ContainerIsNotEntityTypeIfTransient {
    check: self.eContainer.isKindOf(ESM!TransferObjectType) and not self.eContainer.isKindOf(ESM!EntityType)
    message: "Container of transient data member: " + self.name + " cannot be entity type."
}
```

---

## OneWayRelationMember Validations

### Derived OneWayRelation Rules

**Guard:** `memberType = MemberType#DERIVED`

#### NotReverseCascadeDeleteIfDerived

**Type:** Constraint (Error)

**Description:** Derived relations cannot have reverse cascade delete.

```evl
constraint NotReverseCascadeDeleteIfDerived {
    check: not self.reverseCascadeDelete
    message: "Derived relation: " + self.name + " cannot be reverse cascade delete."
}
```

#### NotCompositionIfDerived

**Type:** Constraint (Error)

**Description:** Derived one-way relations cannot be compositions.

```evl
constraint NotCompositionIfDerived {
    check: not self.isComposition()
    message: "Derived one way relation: " + self.name + " cannot be composition."
}
```

#### GetterIsNotEmptyIfDerived

**Type:** Constraint (Error)

**Description:** Derived relations must have a getter expression.

```evl
constraint GetterIsNotEmptyIfDerived {
    check: self.getterExpression.isDefined() and self.getterExpression.trim().length() > 0
    message: "Getter of derived one way relation: " + self.name + " cannot be empty."
}
```

---

### Mapped OneWayRelation Rules

**Guard:** `memberType = MemberType#MAPPED`

#### ContainerIsNotEntityTypeIfMapped

**Type:** Constraint (Error)

**Description:** Mapped relations cannot be in entity types.

```evl
constraint ContainerIsNotEntityTypeIfMapped {
    check: self.eContainer.isKindOf(ESM!TransferObjectType) and not self.eContainer.isKindOf(ESM!EntityType)
    message: "One way relation: " + self.name + " cannot be mapped in entity type."
}
```

#### TargetHasMappingIfMapped

**Type:** Constraint (Error)

**Description:** The target of a mapped relation must have a mapping.

```evl
constraint TargetHasMappingIfMapped {
    check: self.target.isMapped()
    message: "Target of mapped one way relation: " + self.name + " must have mapping."
}
```

#### BindingIsSetIfMapped

**Type:** Constraint (Error)

**Description:** Mapped relations must have a binding.

```evl
constraint BindingIsSetIfMapped {
    check: self.binding.isDefined()
    message: "Binding of mapped one way relation: " + self.name + " must be set."
}
```

---

## TwoWayRelationMember Validations

### TwoWayRelationIsStored

**Type:** Constraint (Error)

**Context:** `ESM!TwoWayRelationMember`

**Description:** Bidirectional associations must be stored.

```evl
constraint TwoWayRelationIsStored {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.memberType == ESM!MemberType#STORED
    message: "Bidirectional association: " + self.name + " must be stored."
}
```

---

### TwoWayRelationContainerIsEntityType

**Type:** Constraint (Error)

**Description:** Bidirectional associations can only be contained in entity types.

```evl
constraint TwoWayRelationContainerIsEntityType {
    guard: self.satisfies("NamedElementHasContainer")
    check: self.eContainer.isKindOf(ESM!EntityType)
    message: "Container of bidirectional association: " + self.name + " must be entity type"
}
```

---

### PartnerIsNotSelf

**Type:** Constraint (Error)

**Description:** A bidirectional relation's partner cannot be itself.

```evl
constraint PartnerIsNotSelf {
    check: self.partner <> self
    message: "Self partner relation found: " + self.name
}
```

---

### ValidPartnerRelations

**Type:** Constraint (Error)

**Description:** Partners must reference each other correctly.

```evl
constraint ValidPartnerRelations {
    check: self.partner.partner = self
    message: "Opposite partner relation of " + self.partner.name + " must be " + self.name
}
```

---

### TwoWayRelationIsNotComposition

**Type:** Constraint (Error)

**Description:** Bidirectional associations cannot be compositions.

```evl
constraint TwoWayRelationIsNotComposition {
    check: not self.isComposition()
    message: "Bidirectional association: " + self.name + " cannot be composition."
}
```

---

## RelationFeature Validations

### RelationOfEntityTypeTargetsEntityType

**Type:** Constraint (Error)

**Context:** `ESM!RelationFeature`

**Guard:** Container is EntityType

**Description:** Relations in entity types must target entity types.

```evl
constraint RelationOfEntityTypeTargetsEntityType {
    guard: self.eContainer.isKindOf(ESM!EntityType)
    check: self.target.isKindOf(ESM!EntityType)
    message: "Target of relation: " + self.name + " must be entity type, because its container is entity type."
}
```

---

### ReverseCascadeDeleteCardinalityIsValid

**Type:** Constraint (Error)

**Guard:** `reverseCascadeDelete = true`

**Description:** Reverse cascade delete is only allowed for relations with upper cardinality of 1.

```evl
constraint ReverseCascadeDeleteCardinalityIsValid {
    guard: self.reverseCascadeDelete
    check: self.upper == 1
    message: "Cascade delete behavior only allowed on endpoints if their upper cardinality is 1: " + self.name
}
```

---

## TransferObjectType Validations

### TransferObjectTypeNamesAreUnique

**Type:** Critique (Warning)

**Context:** `ESM!TransferObjectType`

**Guard:** Not an EntityType

**Description:** Transfer object type names should be globally unique.

```evl
critique TransferObjectTypeNamesAreUnique {
    guard: not self.isKindOf(ESM!EntityType) and self.satisfies("NamedElementIsUniqueInItsContainer")
    check: not ESM!TransferObjectType.all.excluding(self).select(t | not t.isKindOf(ESM!EntityType))
        .exists(t | t.name.toLowerCase() == self.name.toLowerCase())
    message: "There are two or more transfer object types of the same name: " + self.name
}
```

---

### TargetOfMappingMustBeEntityType

**Type:** Constraint (Error)

**Guard:** Mapping is defined

**Description:** The target of a transfer object type's mapping must be an entity type.

```evl
constraint TargetOfMappingMustBeEntityType {
    guard: self.mapping.isDefined()
    check: self.mapping.target.isKindOf(ESM!EntityType)
    message: "Target of transfer object type (" + self.name + ") mapping must be entity type"
}
```

---

### ViewIsDefinedIfOutputType

**Type:** Constraint (Error)

**Guard:** Type is used as UI output

**Description:** If a transfer object type is used as output, it must have a view defined.

```evl
constraint ViewIsDefinedIfOutputType {
    guard: esmUtils.isUiOutputType(self)
    check: self.view.isDefined()
    message: "View of: " + self.name + " must be defined, because it's used as an output type."
}
```

---

### TableIsDefinedIfOutputType

**Type:** Constraint (Error)

**Guard:** Type is used as UI output

**Description:** If a transfer object type is used as output, it must have a table defined.

```evl
constraint TableIsDefinedIfOutputType {
    guard: esmUtils.isUiOutputType(self)
    check: self.table.isDefined()
    message: "Table of: " + self.name + " must be defined, because it's used as an output type."
}
```

---

## Sequence Validations

### ValidInitialValue

**Type:** Constraint (Error)

**Context:** `ESM!Sequence`

**Description:** Initial value must be >= 0.

```evl
constraint ValidInitialValue {
    check: self.initialValue >= 0
    message: "Initial value of sequence: " + self.name + " must be greater than or equal to zero"
}
```

---

### ValidIncrement

**Type:** Constraint (Error)

**Description:** Increment must be > 0.

```evl
constraint ValidIncrement {
    check: self.increment > 0
    message: "Increment of sequence: " + self.name + " must be greater than zero"
}
```

---

### ValidMaximumValue

**Type:** Constraint (Error)

**Guard:** `maximumValue <> 0`

**Description:** Maximum value must be >= initialValue + increment.

```evl
constraint ValidMaximumValue {
    guard: self.maximumValue <> 0
    check: self.maximumValue >= self.initialValue + self.increment
    message: "Maximum value of sequence: " + self.name + " must be greater than or equal to the sum of initial value and increment"
}
```

---

## InvariantConstraint Validations

### InheritedAndOwnConstraintNameIsUniqueInEntityType

**Type:** Constraint (Error)

**Context:** `ESM!InvariantConstraint`

**Description:** Constraint names must not conflict with inherited content names.

```evl
constraint InheritedAndOwnConstraintNameIsUniqueInEntityType {
    guard: self.satisfies("NamedElementHasContainer") and not self.eContainer.generalizations.isEmpty()
    check: not esmUtils.getInheritedNamedElementNamesWithOperations(self.eContainer)
                .exists(n | n.toLowerCase() == self.name.toLowerCase())
    message: "Constraint: " + self.eContainer.name + "." + self.name + " has the same name as inherited content(s)" 
}
```
