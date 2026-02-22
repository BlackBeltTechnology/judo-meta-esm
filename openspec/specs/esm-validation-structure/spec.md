# esm-validation-structure Specification

## Purpose
Documents the EVL constraints that enforce correctness of the ESM structure package — entity types, transfer object types, data members, relations (one-way and two-way), generalizations, mappings, sequences, static data/navigation, and query features. This is the largest validation area with ~60 constraints.

## Implementation
Rules are in `model/src/main/epsilon/validations/structure/`.

## Constraint Catalog

### File: `class.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `InheritingNamedElementsOfTheSameNameIsNotAllowed` | Class | error | No conflicting names from multiple inheritance paths | Inherited elements must not have duplicate names |
| `InheritanceIsNotRecursive` | Class | error | No cycles in generalization chain | Inheritance must not be circular |

### File: `entityType.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `EntityTypeNamesAreUnique` | EntityType | warning | Name is globally unique across model | Entity names should be unique |
| `EntityTypeHasMapping` | EntityType | error | Mapping exists and targets self | EntityType must have self-mapping |
| `EntityTypeMustBeAbstractIfAnOperationIsAbstract` | EntityType | error | If any operation is ABSTRACT, entity is abstract | Entity must be abstract if it has abstract operations |

### File: `transferObjectType.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `TransferObjectTypeNamesAreUnique` | TransferObjectType | warning | Name is globally unique across model | Transfer object names should be unique |
| `TargetOfMappingMustBeEntityType` | TransferObjectType | error | Mapping target is an EntityType | Mapping must point to an entity type |
| `InheritedStaticOperationParametersAreValid` | TransferObjectType | error | Inherited static ops with same name have compatible params | Static operation parameters must be compatible |
| `InheritedNonStaticOperationParametersAreValid` | TransferObjectType | error | Inherited non-static ops with same name have compatible params | Non-static operation parameters must be compatible |
| `InheritedStaticAndNonStaticOperationNamesAreUnique` | TransferObjectType | error | No static/non-static operation name collisions | Static and non-static operations cannot share names |
| `NeedToOverrideMultipleNonStaticOperationImplementations` | TransferObjectType | error | Multiply inherited non-static ops are overridden | Must implement multiply inherited operations |
| `NeedToOverrideMultipleStaticOperationImplementations` | TransferObjectType | error | Multiply inherited static ops are overridden | Must implement multiply inherited static operations |
| `AllRequiredFeaturesHaveBindingIfCreatable` | TransferObjectType | error | All required entity features are bound if type is creatable | Creatable types must bind all required features |
| `ViewIsDefinedIfOutputType` | TransferObjectType | error | View exists if used as HUMAN actor output | Output types must have a view |
| `TableIsDefinedIfOutputType` | TransferObjectType | error | Table exists if used as HUMAN actor output | Output types must have a table |
| `TableIsDefinedIfInputType` | TransferObjectType | error | Table exists if used as HUMAN actor input | Input types must have a table |
| `FormIsDefinedIfInputType` | TransferObjectType | error | Form exists if used as HUMAN actor input | Input types must have a form |
| `AbstractTypeHasNonAbstractSubType` | TransferObjectType | warning | Abstract type has at least one concrete subtype | Abstract types should have subtypes |
| `RequiredAbstractTypeHasNonAbstractSubType` | TransferObjectType | error | Required abstract type has concrete subtype | Required abstract types must have concrete subtypes |
| `QueryParameterTypeShouldBeFlat` | TransferObjectType | warning | Query parameter types have no relations | Query parameter types should be simple |

### File: `dataFeature.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `InheritedNamesAndOwnAttributeNamesAreUnique` | DataFeature | error | Name unique among own + inherited attributes | Attribute name must not conflict with inherited |

### File: `dataMember.evl`

#### DERIVED DataMember guards

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `GetterIsNotEmptyIfTypeIsDerived` | DataMember (DERIVED) | error | `getterExpression` is non-empty | Derived members must have getter |
| `NotIdentifierIfTypeIsDerived` | DataMember (DERIVED) | warning | `identifier == false` | Derived members should not be identifiers |
| `BindingIsSelfIfDerivedAndOwnerIsEntityType` | DataMember (DERIVED) | warning | Binding points to self in entity | Derived entity members should self-bind |
| `DerivedDataMemberCannotBeRequired` | DataMember (DERIVED) | error | `required == false` | Derived members cannot be required |

#### MAPPED DataMember guards

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `ContainerIsNotEntityTypeIfMapped` | DataMember (MAPPED) | error | Container is not EntityType | Mapped members cannot be in entities |
| `NotIdentifierIfMapped` | DataMember (MAPPED) | error | `identifier == false` | Mapped members cannot be identifiers |
| `BindingIsDefinedIfMapped` | DataMember (MAPPED) | error | `binding` is set | Mapped members must have binding |
| `ContainerHasMappingIfMapped` | DataMember (MAPPED) | error | Container has mapping | Container must have mapping |
| `BindingIsValid` | DataMember (MAPPED) | error | Binding is feature of mapping target | Binding must match mapping |
| `BindingIsNotMappedByOtherMappedAttribute` | DataMember (MAPPED) | error | No other mapped member shares binding | Binding must be unique |
| `BindingDataTypeIsValid` | DataMember (MAPPED) | error | Data type matches binding's type | Data types must match |
| `MappedAttributeRequiredMatchesBindingRequired` | DataMember (MAPPED) | error | Required flag matches binding | Required flags must match |

#### STORED DataMember guards

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `ContainerIsEntityTypeIfStored` | DataMember (STORED) | error | Container is EntityType | Stored members must be in entities |
| `IdentifierCannotBeNumberWithScale` | DataMember (STORED) | error | Identifier numerics have scale 0 | Identifiers cannot have decimal scale |
| `BindingIsSelfIfStored` | DataMember (STORED) | warning | Binding points to self | Stored members should self-bind |

#### TRANSIENT DataMember guards

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `ContainerIsNotEntityTypeIfTransient` | DataMember (TRANSIENT) | error | Container is not EntityType | Transient members cannot be in entities |
| `NotIdentifierIfTransient` | DataMember (TRANSIENT) | error | `identifier == false` | Transient members cannot be identifiers |

### File: `relationFeature.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `RelationFeatureTargetMustBeDefined` | RelationFeature | error | `self.target` is defined | Relation target must be defined |
| `InheritedNamesAndOwnRelationNameAreUnique` | RelationFeature | error | Name unique among own + inherited relations | Relation name must not conflict |
| `RelationOfEntityTypeTargetsEntityType` | RelationFeature | error | Entity relations target entities (guarded by `RelationFeatureTargetMustBeDefined`) | Entity relations must target entities |
| `RelationOfTransferObjectTypeTargetsTransferObjectType` | RelationFeature | error | TO relations target TOs (guarded by `RelationFeatureTargetMustBeDefined`) | TO relations must target TOs |
| `ReverseCascadeDeleteCardinalityIsValid` | RelationFeature | error | If reverseCascadeDelete, upper == 1 | Reverse cascade delete requires single cardinality |
| `ReverseCascadeDeleteContainerIsValid` | RelationFeature | error | No reverse cascade delete in TOs | Reverse cascade delete not in transfer objects |
| `TargetIsNotAbstract` | RelationFeature | error | Composition targets non-abstract entity (guarded by `RelationFeatureTargetMustBeDefined`) | Composition target must be concrete |
| `AggregationIfContainerIsUnmapped` | RelationFeature | error | Unmapped container → aggregation only | Unmapped types can only have aggregation |
| `DerivedRangeHasRangeExpression` | RelationFeature | error | DERIVED range has expression | Derived range must have expression |
| `QueryMustBeAssociation` | RelationFeature | error | Query relations are derived associations | Query relations must be derived associations |
| `AnyRangeIsExposedByHumanActor` | RelationFeature | warning | ANY range not exposed by both actor kinds | ANY range should not be dual-exposed |

### File: `oneWayRelationMember.evl`

#### DERIVED guards

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `NotReverseCascadeDeleteIfDerived` | OneWay (DERIVED) | error | No reverse cascade delete | Derived cannot reverse cascade |
| `NotCompositionIfDerived` | OneWay (DERIVED) | error | Not composition | Derived cannot be composition |
| `GetterIsNotEmptyIfDerived` | OneWay (DERIVED) | error | Getter is set | Derived must have getter |
| `BindingIsSelfIfDerivedAndOwnerIsEntityType` | OneWay (DERIVED) | warning | Self-binding in entity | Should self-bind |
| `TargetHasMappingIfDerived` | OneWay (DERIVED) | error | Target has mapping | Target must be mapped |
| `DerivedRelationIsSingleOrCollection` | OneWay (DERIVED) | error | Lower == 0 | Derived cannot be required |

#### TRANSIENT guards

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `ContainerIsNotEntityTypeIfTransient` | OneWay (TRANSIENT) | error | Not in entity | Not in entity types |
| `NotCompositionIfTransient` | OneWay (TRANSIENT) | error | Not composition | Cannot be composition |
| `AggregationIfTransient` | OneWay (TRANSIENT) | error | Is aggregation | Must be aggregation |

#### STORED guards

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `ContainerIsEntityType` | OneWay (STORED) | error | In entity type | Must be in entity |
| `NotContainmentAndNotReverseCascadeDelete` | OneWay (STORED) | error | Not both containment + reverse cascade | Cannot combine containment with reverse cascade |
| `BindingIsSelfIfStored` | OneWay (STORED) | warning | Self-binding | Should self-bind |

#### MAPPED guards

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `ContainerIsNotEntityTypeIfMapped` | OneWay (MAPPED) | error | Not in entity | Not in entity types |
| `ContainerHasMappingIfMapped` | OneWay (MAPPED) | error | Container has mapping | Container must be mapped |
| `TargetHasMappingIfMapped` | OneWay (MAPPED) | error | Target has mapping | Target must be mapped |
| `NotContainmentIfMapped` | OneWay (MAPPED) | warning | Not composition | Should not be composition |
| `BindingIsSetIfMapped` | OneWay (MAPPED) | error | Binding is set | Must have binding |
| `BindingIsValid` | OneWay (MAPPED) | error | Binding matches mapping | Binding must match |
| `BindingTargetIsValid` | OneWay (MAPPED) | error | Binding target compatible | Target types must align |
| `CardinalityMatchesBindingCardinality` | OneWay (MAPPED) | error | Cardinality matches | Cardinality must match |
| `BindingIsNotMappedByOtherMappedRelation` | OneWay (MAPPED) | error | Binding unique | Binding must be unique |
| `AggregationOnBothSidesAreNotAllowed` | OneWay (MAPPED) | error | No mutual aggregation on same bidirectional | No circular aggregation |

### File: `twoWayRelationMember.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `TwoWayRelationIsStored` | TwoWayRelationMember | error | memberType is STORED | Must be stored |
| `TwoWayRelationContainerIsEntityType` | TwoWayRelationMember | error | Container is EntityType | Must be in entity |
| `PartnerIsNotSelf` | TwoWayRelationMember | error | partner != self | Cannot be own partner |
| `ValidPartnerRelations` | TwoWayRelationMember | error | Partners reference each other | Mutual partnership |
| `ValidPartnerType` | TwoWayRelationMember | error | Partner types align | Types must match |
| `AtLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound` | TwoWayRelationMember | warning | At least one side has lower == 0 | One side should be optional |
| `AggregationOnBothSidesAreNotAllowed` | TwoWayRelationMember | error | Not aggregation on both sides | No mutual aggregation |
| `TwoWayRelationIsNotComposition` | TwoWayRelationMember | error | Not composition | Cannot be composition |

### File: `generalization.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer` | Generalization | error | Entity → entity generalization | Target type must match |
| `GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping` | Generalization | error | Mapping consistency | Mapping must propagate |
| `MappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject` | Generalization | error | Mapping target compatibility | Mapping targets must align |
| `GeneralizationMustBeAbstractIfEntityTypeIsAbstract` | Generalization | error | Abstract entity → abstract generalization | Abstract must generalize abstract |

### File: `referenceTypedElement.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `NoTransientRelationInCreatableAndUpdateableType` | ReferenceTypedElement | warning | No transient relation refs in CRUD types | Transient refs in CRUD types are suspicious |
| `NoTransientAttributeInCreatableAndUpdateableType` | ReferenceTypedElement | warning | No transient attribute refs in CRUD types | Transient attrs in CRUD types are suspicious |

### File: `sequence.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `ValidInitialValue` | Sequence | error | `initialValue >= 0` | Initial value must be non-negative |
| `ValidIncrement` | Sequence | error | `increment > 0` | Increment must be positive |
| `ValidMaximumValue` | Sequence | error | `maximumValue >= initialValue + increment` | Maximum must accommodate at least one step |

### File: `entitySequence.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `InheritedAndOwnSequenceNameIsUniqueInEntityType` | EntitySequence | error | Name unique with inherited | Sequence name must be unique |

### File: `constraint.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `InheritedAndOwnConstraintNameIsUniqueInEntityType` | InvariantConstraint | error | Name unique with inherited | Constraint name must be unique |

### File: `staticData.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `StaticDataNamesAreUnique` | StaticData | warning | Globally unique name | Names should be unique |
| `StaticDataGetterCannotBeEmpty` | StaticData | error | Getter expression is set | Getter must not be empty |

### File: `staticNavigation.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `StaticNavigationGetterCannotBeEmpty` | StaticNavigation | error | Getter expression is set | Getter must not be empty |
| `StaticNavigationTargetIsMappedTransferObejctType` | StaticNavigation | error | Target is mapped TO | Target must be mapped |

### File: `queryFeature.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `QueryMustHaveInputParameter` | QueryFeature | error | Query has input parameter | Query must have input |

## Summary

| Area | Errors | Warnings | Total |
|------|--------|----------|-------|
| Class (inheritance) | 2 | 0 | 2 |
| EntityType | 2 | 1 | 3 |
| TransferObjectType | 12 | 3 | 15 |
| DataFeature/DataMember | 14 | 4 | 18 |
| RelationFeature (base) | 10 | 1 | 11 |
| OneWayRelationMember | 18 | 4 | 22 |
| TwoWayRelationMember | 7 | 1 | 8 |
| Generalization | 4 | 0 | 4 |
| ReferenceTypedElement | 0 | 2 | 2 |
| Sequence | 3 | 0 | 3 |
| EntitySequence | 1 | 0 | 1 |
| Constraint | 1 | 0 | 1 |
| StaticData | 1 | 1 | 2 |
| StaticNavigation | 2 | 0 | 2 |
| QueryFeature | 1 | 0 | 1 |
| **Total** | **78** | **17** | **95** |
