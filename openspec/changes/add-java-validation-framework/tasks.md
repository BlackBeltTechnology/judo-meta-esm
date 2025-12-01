# Tasks: Add Java-Based Validation Framework

## 1. Core Framework

- [ ] 1.1 Create `validation/annotation/` package with annotations
  - [ ] `@ValidationContext` - Class-level EClass binding
  - [ ] `@Constraint` - Error-level validation rule
  - [ ] `@Critique` - Warning-level validation rule
  - [ ] `@Guard` - Conditional evaluation predicate
  - [ ] `@Satisfies` - Constraint dependency declaration
  - [ ] `@PreValidation` - Pre-validation hook
  - [ ] `@PostValidation` - Post-validation hook
  - [ ] `@ExtensionMethod` - Class-level EClass binding for extension methods
  - [ ] `@Cached` - Method-level caching annotation

- [ ] 1.2 Create `validation/core/` package with runtime components
  - [ ] `ValidationRule` functional interface
  - [ ] `Guard` functional interface
  - [ ] `ValidationResult` immutable result object
  - [ ] `Severity` enum (ERROR, WARNING)
  - [ ] `ValidationContext` runtime context holder
  - [ ] `ValidatorDescriptor` metadata container
  - [ ] `CacheKey` immutable cache key class
  - [ ] `CacheKeyBuilder` with type-specific key generation
  - [ ] `ExtensionMethodRegistry` for extension method lookup and invocation
  - [ ] `ExtensionMethodDescriptor` metadata for extension methods

- [ ] 1.3 Implement `ValidationRegistry`
  - [ ] Classpath scanning for annotated classes
  - [ ] Registration of validator descriptors
  - [ ] Lookup by EClass type (including inheritance)

- [ ] 1.4 Implement `ValidationExecutor`
  - [ ] Parallel element processing
  - [ ] Phased dependency resolution for `satisfies()`
  - [ ] Result caching mechanism
  - [ ] Pre/post hook invocation

- [ ] 1.5 Create `EsmJavaValidator` entry point
  - [ ] API compatible with `EsmEpsilonValidator`
  - [ ] Support for expected errors/warnings in tests
  - [ ] Integration with `EsmModel`

- [ ] 1.6 Implement `CacheKeyBuilder` with type-specific strategies
  - [ ] EObject: use XMI ID (via Resource or EcoreUtil.getURI)
  - [ ] Primitives: use value directly (String, Number, Boolean, Enum)
  - [ ] Collection: create ordered list of key parts from elements
  - [ ] Map: sort by key, then process entries as key-value pairs
  - [ ] Null handling with marker object
  - [ ] Fallback for unknown types (identity hash code)

- [ ] 1.7 Implement `ExtensionMethodRegistry`
  - [ ] Scan for `@ExtensionMethod` annotated classes
  - [ ] Register methods by target EClass type
  - [ ] Method lookup by name and argument types
  - [ ] Support for EClass inheritance in lookup
  - [ ] Cache integration for `@Cached` methods
  - [ ] Cache clearing at end of validation run

- [ ] 1.8 Create `validation/extensions/` package with extension methods
  - [ ] `NamedElementExtensions.java` - getFQName, hasContainer, etc.
  - [ ] `EntityTypeExtensions.java` - getAllSuperTypes, getAllDataMembers, getAllRelationFeatures
  - [ ] `TransferObjectTypeExtensions.java` - isMapped, getAllAttributes, getAllRelations
  - [ ] `ClassExtensions.java` - common class hierarchy methods
  - [ ] `DataMemberExtensions.java` - binding resolution, type checks
  - [ ] `RelationFeatureExtensions.java` - target resolution, cardinality checks
  - [ ] `OperationExtensions.java` - parameter compatibility, inheritance checks
  - [ ] `ActorTypeExtensions.java` - claim resolution, principal checks

- [ ] 1.9 Create `validation/util/EolStyleCollections.java` utility class
  - [ ] `select(collection, predicate)` - Filter elements matching predicate (→ Stream.filter)
  - [ ] `reject(collection, predicate)` - Filter elements NOT matching predicate
  - [ ] `collect(collection, mapper)` - Transform elements (→ Stream.map)
  - [ ] `forAll(collection, predicate)` - Check if all match (→ Stream.allMatch)
  - [ ] `exists(collection, predicate)` - Check if any match (→ Stream.anyMatch)
  - [ ] `one(collection, predicate)` - Check if exactly one matches
  - [ ] `flatten(collections)` - Flatten nested collections (→ Stream.flatMap)
  - [ ] `including(collection, element)` - Add single element (→ Stream.concat)
  - [ ] `excluding(collection, element)` - Remove single element
  - [ ] `includingAll(collection, other)` - Merge collections
  - [ ] `excludingAll(collection, other)` - Remove all from other collection
  - [ ] `first(collection)` - Get first element (→ Stream.findFirst)
  - [ ] `asSet(collection)` - Convert to Set (→ Collectors.toSet)

- [ ] 1.10 Implement `ValidationRule.builder()` fluent API
  - [ ] `guard(BiPredicate<EObject, ValidationContext>)` - Inline lambda guard
  - [ ] `check(BiFunction<EObject, ValidationContext, ValidationResult>)` - Validation logic
  - [ ] `build()` - Create ValidationRule instance
  - [ ] Support for chaining guard conditions with `and()` and `or()`

- [ ] 1.11 Ensure all validation rules use Java lambda/Stream patterns
  - [ ] Replace imperative loops with Stream operations
  - [ ] Use method references where possible (e.g., `Class::method`)
  - [ ] Use `Collectors.toList()` or `toList()` for terminal operations
  - [ ] Use `parallelStream()` for expensive validations on large collections
  - [ ] Document EOL-to-Java translation patterns in code comments

## 2. Namespace Validations

- [ ] 2.1 Create `NamedElementValidations.java`
  - [ ] `ElementNameNotEmpty`
  - [ ] `NamedElementNameContainsValidCharacters`
  - [ ] `NamedElementNameCannotContainSubsequentUnderscores`
  - [ ] `NamedElementNameFirstCharacterMustBeALetter`
  - [ ] `NamedElementNameLastCharacterCannotBeUnderscore`
  - [ ] `NamedElementHasContainer`
  - [ ] `NamedElementIsUniqueInItsContainer`

- [ ] 2.2 Create `ModelValidations.java`
  - [ ] `StandaloneModelLoadedOnly`
  - [ ] `AtLeastOneActorIsDefined`

## 3. Structure Validations

- [ ] 3.1 Create `EntityTypeValidations.java`
  - [ ] `EntityTypeHasMapping`
  - [ ] `EntityTypeNamesAreUnique` (critique)
  - [ ] `InheritanceIsNotRecursive`
  - [ ] `EntityTypeMustBeAbstractIfAnOperationIsAbstract`
  - [ ] `AbstractTypeHasNonAbstractSubType` (critique)
  - [ ] `RequiredAbstractTypeHasNonAbstractSubType`
  - [ ] `InheritingNamedElementsOfTheSameNameIsNotAllowed`

- [ ] 3.2 Create `GeneralizationValidations.java`
  - [ ] `TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer`
  - [ ] `GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping`
  - [ ] `MappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject`

- [ ] 3.3 Create `DataMemberValidations.java`
  - [ ] `InheritedNamesAndOwnDataMemberNameAreUnique`
  - [ ] `GetterIsNotEmptyIfTypeIsDerived`
  - [ ] `NotIdentifierIfTypeIsDerived` (critique)
  - [ ] `BindingIsSelfIfDerivedAndOwnerIsEntityType` (critique)
  - [ ] `ContainerIsNotEntityTypeIfMapped`
  - [ ] `BindingIsDefinedIfMapped`
  - [ ] `ContainerHasMappingIfMapped`
  - [ ] `BindingIsValid`
  - [ ] `BindingDataTypeIsValid`

- [ ] 3.4 Create `RelationFeatureValidations.java`
  - [ ] All one-way relation member constraints
  - [ ] All two-way relation member constraints
  - [ ] Relation binding validations

- [ ] 3.5 Create `TransferObjectTypeValidations.java`
  - [ ] Mapping validations
  - [ ] Inheritance validations

- [ ] 3.6 Create `StaticDataValidations.java`
  - [ ] `StaticDataNamesAreUnique` (critique)
  - [ ] `StaticDataGetterCannotBeEmpty`

- [ ] 3.7 Create `SequenceValidations.java`
  - [ ] Entity sequence validations

- [ ] 3.8 Create `ConstraintValidations.java`
  - [ ] Invariant constraint validations

## 4. Type Validations

- [ ] 4.1 Create `CardinalityValidations.java`
  - [ ] `CardinalityLowerIsGreaterThanOrEqualToZero`
  - [ ] `LowerMustBeLessOrEqualToUpper`
  - [ ] `UpperMustBeMinusOneOrPositive`

- [ ] 4.2 Create `EnumerationTypeValidations.java`
  - [ ] `EnumerationContainsAtLeastTwoMembers` (critique)
  - [ ] `EnumerationMemberOrdinalIsUnique`

- [ ] 4.3 Create `NumericTypeValidations.java`
  - [ ] Precision and scale validations

- [ ] 4.4 Create `StringTypeValidations.java`
  - [ ] Max length validations
  - [ ] Regex pattern validations

- [ ] 4.5 Create `TimestampTypeValidations.java`
  - [ ] Timestamp-specific validations

- [ ] 4.6 Create `TimeTypeValidations.java`
  - [ ] Time-specific validations

## 5. Measure Validations

- [ ] 5.1 Create `MeasureValidations.java`
  - [ ] `NoCircularReferencesOfMeasureWithTerms`
  - [ ] `BaseUnitShouldBeDefined` (critique)
  - [ ] `MeasureNameIsUnique` (critique)
  - [ ] `MeasureSymbolIsUnique`

- [ ] 5.2 Create `UnitValidations.java`
  - [ ] `UnitNameIsUnique` (critique)
  - [ ] `UnitSymbolIsUnique` (critique)
  - [ ] `UnitSymbolIsUniqueInMeasure`

- [ ] 5.3 Create `DurationUnitValidations.java`
  - [ ] Rate validations for all duration types

- [ ] 5.4 Create `MeasuredTypeValidations.java`
  - [ ] `ValidScale`

## 6. Operation Validations

- [ ] 6.1 Create `OperationValidations.java`
  - [ ] Abstract operation validations
  - [ ] Instance operation validations
  - [ ] Mapped operation validations
  - [ ] Static operation validations
  - [ ] General operation validations

- [ ] 6.2 Create `ParameterValidations.java`
  - [ ] `FaultCardinalityIsValid`
  - [ ] `DerivedRangeHasRangeExpression`

## 7. Access Point Validations

- [ ] 7.1 Create `ActorTypeValidations.java`
  - [ ] `AtLeastOneClaimAttributeIsIdentifier`
  - [ ] `ClaimAttributesAreMembersOfPrincipal`
  - [ ] `RealmIsDefinedIfNotAnonymous`
  - [ ] `ManagedActorsUsernameOrEmailClaimIsSpecified`
  - [ ] Claim uniqueness validations

- [ ] 7.2 Create `AccessValidations.java`
  - [ ] `GetterMustBeSetIfTypeIsDerived`
  - [ ] `AccessTargetMustBeMapped`

## 8. UI Validations

- [ ] 8.1 Create `WidgetValidations.java`
  - [ ] `WidgetNameIsUniqueInContainer`

- [ ] 8.2 Create `ContainerValidations.java`
  - [ ] `FrameContainerCannotContainFrameContainer`
  - [ ] `GroupHasLabelOrIcon` (critique)

- [ ] 8.3 Create `DataFieldValidations.java`
  - [ ] `DataFeatureIsValid`
  - [ ] `BinaryDataFieldHasLabelOrIcon` (critique)

- [ ] 8.4 Create `DataColumnValidations.java`
  - [ ] Table and tabular reference validations

- [ ] 8.5 Create `ReferenceFieldValidations.java`
  - [ ] `RelationFeatureIsValid`

- [ ] 8.6 Create `TabularReferenceFieldValidations.java`
  - [ ] Column and table validations

- [ ] 8.7 Create `TransferObjectViewValidations.java`
  - [ ] `TitleAttributeIsSetWhenTitleFromIsAttribute`

- [ ] 8.8 Create `TransferObjectTableValidations.java`
  - [ ] Exposed table validations

- [ ] 8.9 Create `ComponentValidations.java`
  - [ ] `EnabledByIsValid`
  - [ ] `EnabledByIsBooleanType`

- [ ] 8.10 Create `OperationFormValidations.java`
  - [ ] Operation reference validations
  - [ ] Confirmation validations

- [ ] 8.11 Create `TableOperationValidations.java`
  - [ ] Table and row operation type validations

- [ ] 8.12 Create `ActionValidations.java`
  - [ ] ActionButton, ActionGroup, MenuItem validations

## 9. Test Migration

Each test class must mirror the corresponding EVL test class exactly, with identical test methods testing the same constraints.

- [ ] 9.1 Create test base class `EsmJavaValidationTestBase.java`
  - [ ] Setup method with EsmModel creation
  - [ ] `runJavaValidation()` method mirroring `runEpsilon()`
  - [ ] Expected error/warning assertion support
  - [ ] Helper methods for creating test fixtures

- [ ] 9.2 Create `EsmJavaValidationNamespaceTest.java` (8 tests)
  - [ ] `testStandaloneModelLoadedOnly` - StandaloneModelLoadedOnly constraint
  - [ ] `testElementNameNotEmpty` - ElementNameNotEmpty constraint
  - [ ] `testNamedElementNameContainsValidCharacters` - NamedElementNameContainsValidCharacters constraint
  - [ ] `testNamedElementNameCannotContainSubsequentUnderscores` - NamedElementNameCannotContainSubsequentUnderscores constraint
  - [ ] `testNamedElementNameFirstCharacterMustBeALetter` - NamedElementNameFirstCharacterMustBeALetter constraint
  - [ ] `testNamedElementNameLastCharacterCannotBeUnderscore` - NamedElementNameLastCharacterCannotBeUnderscore constraint
  - [ ] `testNamedElementHasContainer` - NamedElementHasContainer constraint
  - [ ] `testNamedElementIsUniqueInItsContainer` - NamedElementIsUniqueInItsContainer constraint

- [ ] 9.3 Create `EsmJavaValidationStructureTest.java` (55 tests)
  - [ ] `testEntityTypeNamesAreUnique` - EntityTypeNamesAreUnique critique
  - [ ] `testInheritanceIsNotRecursiveEntityType` - InheritanceIsNotRecursive constraint (EntityType)
  - [ ] `testInheritanceIsNotRecursiveTransferObjectType` - InheritanceIsNotRecursive constraint (TransferObjectType)
  - [ ] `testEntityTypeHasMapping` - EntityTypeHasMapping constraint
  - [ ] `testEntityTypeMustBeAbstractIfAnOperationIsAbstract` - EntityTypeMustBeAbstractIfAnOperationIsAbstract constraint
  - [ ] `testAbstractTypeHasImplementation` - RequiredAbstractTypeHasNonAbstractSubType constraint, AbstractTypeHasNonAbstractSubType critique
  - [ ] `testInheritedOperationAndSequenceNamesAreUnique` - InheritingNamedElementsOfTheSameNameIsNotAllowed constraint
  - [ ] `testInheritedOperationAndConstraintNamesAreUnique` - InheritingNamedElementsOfTheSameNameIsNotAllowed constraint
  - [ ] `testTargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer` - TargetOfEntityTypeGeneralizationMustMatchGeneralizationContainer constraint
  - [ ] `testGeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping` - GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping constraint
  - [ ] `testMappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject` - MappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject constraint
  - [ ] `testInheritingNamedElementsOfTheSameNameIsNotAllowedEntityType` - InheritingNamedElementsOfTheSameNameIsNotAllowed constraint (EntityType)
  - [ ] `testInheritingNamedElementsOfTheSameNameIsNotAllowedTransferObjectType` - InheritingNamedElementsOfTheSameNameIsNotAllowed constraint (TransferObjectType)
  - [ ] `testInheritedNamesAndOwnDataMemberNameAreUnique` - InheritedNamesAndOwnAttributeNamesAreUnique constraint
  - [ ] `testGetterIsNotEmptyIfDataMemberTypeIsProperty` - GetterIsNotEmptyIfTypeIsDerived constraint
  - [ ] `testNotIdentifierIfTypeIsProperty` - NotIdentifierIfTypeIsDerived critique
  - [ ] `testBindingIsSelfIfTypeIsPropertyAndOwnerIsEntityType` - BindingIsSelfIfDerivedAndOwnerIsEntityType critique
  - [ ] `testContainerIsNotEntityTypeIfTypeIsBound` - ContainerIsNotEntityTypeIfMapped constraint
  - [ ] `testBindingIsDefinedIfTypeIsBoundDataMember` - BindingIsDefinedIfBound constraint
  - [ ] `testBindingIsSelfIfKindIsAttributeAndOwnerIsEntityType` - BindingIsSelfIfStored critique
  - [ ] `testContainerIsEntityTypeIfAttributeIsIdentifier` - ContainerIsEntityTypeIfStored constraint
  - [ ] `testContainerHasMappingIfBound` - ContainerHasMappingIfMapped constraint
  - [ ] `testBindingIsValidDataMember` - BindingIsValid, BindingIsNotMappedByOtherMappedAttribute constraints
  - [ ] `testBindingDataTypeIsValid` - BindingDataTypeIsValid, MappedAttributeRequiredMatchesBindingRequired constraints
  - [ ] `testStaticDataNamesAreUnique` - StaticDataNamesAreUnique critique
  - [ ] `testStaticDataGetterCannotBeEmpty` - StaticDataGetterCannotBeEmpty constraint
  - [ ] `testCardinalityLowerIsGreaterThanOrEqualToZero` - CardinalityLowerIsGreaterThanOrEqualToZero constraint
  - [ ] `testLowerMustBeLessOrEqualToUpper` - LowerMustBeLessOrEqualToUpper constraint
  - [ ] `testCardinalityUpperIsAtLeastOne` - CardinalityUpperIsAtLeastOne constraint
  - [ ] `testStaticNavigationGetterCannotBeEmpty` - StaticNavigationGetterCannotBeEmpty constraint
  - [ ] `testInheritedNamesAndOwnRelationNameAreUnique` - InheritedNamesAndOwnRelationNameAreUnique constraint
  - [ ] `testRelationOfEntityTypeTargetsEntityType` - RelationOfEntityTypeTargetsEntityType constraint
  - [ ] `testReverseCascadeDeleteCardinalityIsValid` - ReverseCascadeDeleteCardinalityIsValid constraint
  - [ ] `testReverseCascadeDeleteContainerIsValid` - ReverseCascadeDeleteContainerIsValid constraint
  - [ ] `testNotReverseCascadeDeleteIfDerived` - NotReverseCascadeDeleteIfDerived constraint
  - [ ] `testNotCompositionIfDerived` - NotCompositionIfDerived constraint
  - [ ] `testGetterIsNotEmptyIfDerived` - GetterIsNotEmptyIfDerived constraint
  - [ ] `testBindingIsSelfIfDerivedAndOwnerIsEntityType` - BindingIsSelfIfDerivedAndOwnerIsEntityType critique
  - [ ] `testBindingIsSelfIfStoredAndOwnerIsEntityType` - BindingIsSelfIfStored critique
  - [ ] `testBindingIsSetIfBound` - BindingIsSetIfMapped constraint
  - [ ] `testContainerHasMappingIfTypeIsBoundOneWayRelationMember` - ContainerHasMappingIfMapped constraint
  - [ ] `testBindingIsValid` - BindingIsValid, BindingIsNotMappedByOtherMappedRelation constraints
  - [ ] `testBindingTargetIsValid` - BindingTargetIsValid constraint
  - [ ] `testCardinalityMatchesBindingCardinality` - CardinalityMatchesBindingCardinality constraint
  - [ ] `testContainerIsNotEntityTypeIfBound` - ContainerIsNotEntityTypeIfMapped constraint
  - [ ] `testNotContainmentAndNotReverseCascadeDelete` - NotContainmentAndNotReverseCascadeDelete constraint
  - [ ] `testPartnerIsNotSelf` - PartnerIsNotSelf constraint
  - [ ] `testValidPartnerRelations` - ValidPartnerRelations constraint
  - [ ] `testValidPartnerType` - ValidPartnerType constraint
  - [ ] `testAtLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound` - AtLeastOneReferenceOfBidirectionalAssociationHasZeroLowerBound critique
  - [ ] `testAggregationOnBothSidesAreNotAllowed` - AggregationOnBothSidesAreNotAllowed constraint
  - [ ] `testBoundAggregationOnBothSidesAreNotAllowed` - BoundAggregationOnBothSidesAreNotAllowed constraint
  - [ ] `testTwoWayRelationContainerIsEntityType` - TwoWayRelationContainerIsEntityType constraint
  - [ ] `testTwoWayRelationIsNotComposition` - TwoWayRelationIsNotComposition constraint
  - [ ] `testTransferObjectTypeNamesAreUnique` - TransferObjectTypeNamesAreUnique critique

- [ ] 9.4 Create `EsmJavaValidationTypeTest.java` (13 tests)
  - [ ] `testValidMaxLength` - ValidMaxLength constraint
  - [ ] `testMaxLengthIsNotTooLarge` - MaxLengthIsNotTooLarge constraint
  - [ ] `testValidRegex` - ValidRegex constraint
  - [ ] `testScaleIsLowerThanPrecision` - ScaleIsLowerThanPrecision constraint
  - [ ] `testValidScale` - ValidScale constraint
  - [ ] `testEnumerationMemberNameIsUnique` - EnumerationMemberNameIsUnique constraint
  - [ ] `testEnumerationMemberValueIsUnique` - EnumerationMemberValueIsUnique constraint
  - [ ] `testEnumerationContainsAtLeastTwoMembers` - EnumerationContainsAtLeastTwoMembers critique
  - [ ] `testEnumerationMemberHasEnumerationType` - EnumerationMemberHasEnumerationType constraint
  - [ ] `testTimeStampBaseUnitIsValid` - TimeStampBaseUnitIsValid constraint
  - [ ] `testTimeBaseUnitIsValid` - TimeBaseUnitIsValid constraint
  - [ ] `testIdentifierCannotBeDecimalNumber` - IdentifierCannotBeDecimalNumber constraint
  - [ ] Additional type-specific validations

- [ ] 9.5 Create `EsmJavaValidationMeasureTest.java` (15 tests)
  - [ ] `testNoCircularReferencesOfMeasureWithTerms` - NoCircularReferencesOfMeasureWithTerms constraint
  - [ ] `testBaseUnitShouldBeDefined` - BaseUnitShouldBeDefined critique
  - [ ] `testMeasureNameIsUnique` - MeasureNameIsUnique critique
  - [ ] `testMeasureSymbolIsUnique` - MeasureSymbolIsUnique constraint
  - [ ] `testUnitNameIsUnique` - UnitNameIsUnique critique
  - [ ] `testUnitSymbolIsUnique` - UnitSymbolIsUnique critique
  - [ ] `testUnitSymbolIsUniqueInMeasure` - UnitSymbolIsUniqueInMeasure constraint
  - [ ] `testMicrosecondRateIsValid` - MicrosecondRateIsValid constraint
  - [ ] `testMillisecondRateIsValid` - MillisecondRateIsValid constraint
  - [ ] `testSecondRateIsValid` - SecondRateIsValid constraint
  - [ ] `testMinuteRateIsValid` - MinuteRateIsValid constraint
  - [ ] `testHourRateIsValid` - HourRateIsValid constraint
  - [ ] `testDayRateIsValid` - DayRateIsValid constraint
  - [ ] `testWeekRateIsValid` - WeekRateIsValid constraint
  - [ ] `testValidScale` - ValidScale constraint (MeasuredType)

- [ ] 9.6 Create `EsmJavaValidationOperationTest.java` (14 tests)
  - [ ] `testAbstractOperationBelongsToAbstractEntityType` - AbstractOperationBelongsToAbstractEntityType constraint
  - [ ] `testAbstractOperationIsValid` - AbstractOperationIsValid constraint
  - [ ] `testOperationInEntityTypeIsValid` - OperationInEntityTypeIsValid constraint
  - [ ] `testOperationInTransferObjectTypeIsValid` - OperationInTransferObjectTypeIsValid constraint
  - [ ] `testBindingIsValid` - BindingIsValid constraint (Operation)
  - [ ] `testOverridingWithValidParameters` - OverridingWithValidParameters constraint
  - [ ] `testInheritedNamesAndOperationNameAreUnique` - InheritedNamesAndOperationNameAreUnique constraint
  - [ ] `testInitializerOperationIsValid` - InitializerOperationIsValid constraint
  - [ ] `testOperationNameIsValid` - OperationNameIsValid constraint
  - [ ] `testStaticOperationIsNotOverridenByNonStaticOperation` - StaticOperationIsNotOverridenByNonStaticOperation constraint
  - [ ] `testQueryParameterTypeShouldBeFlat` - QueryParameterTypeShouldBeFlat constraint
  - [ ] `testOperationInheritanceInEntityType` - OperationInheritance constraints (EntityType)
  - [ ] `testOperationInheritanceInTransferObjectType` - OperationInheritance constraints (TransferObjectType)
  - [ ] Additional operation validation tests

- [ ] 9.7 Create `EsmJavaValidationAccesspointTest.java` (8 tests)
  - [ ] `testClaimAttributesAreMembersOfPrincipal` - ClaimAttributesAreMembersOfPrincipal constraint
  - [ ] `testRealmIsDefinedIfNotAnonymous` - RealmIsDefinedIfNotAnonymous constraint
  - [ ] `testGetterMustBeSetIfTypeIsDerived` - GetterMustBeSetIfTypeIsDerived constraint
  - [ ] `testAllClaimsAreReferencingDifferentAttributes` - AllClaimsAreReferencingDifferentAttributes constraint
  - [ ] `testOnlyOneUsernameAndEmailClaimIsDefined` - OnlyOneUsernameAndEmailClaimIsDefined constraint
  - [ ] `testPrincipalHasNoRelationsAndOperations` - PrincipalHasNoRelationsAndOperations constraint
  - [ ] `testAccessTargetMustBeMapped` - AccessTargetMustBeMapped constraint
  - [ ] Additional actor and access validations

- [ ] 9.8 Create `EsmJavaValidationUITest.java` (14 tests)
  - [ ] `testForms` - Form-related validations (OperationFormHasOperation, etc.)
  - [ ] `testWidgets` - Widget validations (WidgetNameIsUniqueInContainer, DataFeatureIsValid, etc.)
  - [ ] `testConfirmationTypeAndEnabledBy` - ConfirmationType and EnabledBy validations
  - [ ] `testExposedTransferObjectTableHasColumns` - ExposedTransferObjectTableHasColumns constraint
  - [ ] `testOperationInputTargetHasTableOrTableColumns` - OperationInputTargetHasTableOrTableColumns constraint
  - [ ] `testEmptyTables` - Empty table validations
  - [ ] `testTitleAttributeIsSet` - TitleAttributeIsSetWhenTitleFromIsAttribute constraint
  - [ ] `testTransferObjectTableContainsNotAcceptableTableOperations` - TransferObjectTableContainsNotAcceptableTableOperations constraint
  - [ ] `testTransferObjectTableContainsNotAcceptableBULKTableOperations` - BULK table operation validations
  - [ ] `testTabularReferenceFieldContainsNotAcceptableTableOperations` - TabularReferenceField operation validations
  - [ ] `testTabularReferenceFieldContainsNotAcceptableBULKTableOperations` - BULK tabular reference validations
  - [ ] Additional UI component validations

- [ ] 9.9 Create `EsmJavaNorthwindValidationTest.java` (1 test)
  - [ ] `testExposedFeatures` - Integration test with Northwind model

- [ ] 9.10 Additional Structure Tests
  - [ ] `testInheritedAndOwnConstraintNameIsUniqueInEntityType` - InheritedAndOwnConstraintNameIsUniqueInEntityType constraint
  - [ ] `testInheritedAndOwnSequenceNameIsUniqueInEntityType` - InheritedAndOwnSequenceNameIsUniqueInEntityType constraint
  - [ ] `testValidIncrement` - ValidIncrement constraint (EntitySequence)
  - [ ] `testValidInitialValue` - ValidInitialValue constraint (EntitySequence)
  - [ ] `testValidMaximumValue` - ValidMaximumValue constraint (EntitySequence)
  - [ ] `testNotRequiredIfDerived` - NotRequiredIfDerived constraint
  - [ ] `testTargetIsNotAbstract` - TargetIsNotAbstract constraint
  - [ ] `testAllRequiredFeaturesHaveBindingIfCreatable` - AllRequiredFeaturesHaveBindingIfCreatable constraint
  - [ ] `testAnyAndDerivedRangeValidation` - AnyAndDerivedRangeValidation constraint
  - [ ] `testQueryMustBeAssociation` - QueryMustBeAssociation constraint
  - [ ] `testQueryMustHaveInputParameter` - QueryMustHaveInputParameter constraint

## 10. Documentation & Finalization

- [ ] 10.1 Update AGENTS.md with Java validation information
- [ ] 10.2 Create developer guide in docs/validation/java-framework.md
- [ ] 10.3 Performance comparison benchmarks (EVL vs Java)
- [ ] 10.4 Code review and cleanup
