# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/esm/validation/rules/structure`

| File | Purpose |
| --- | --- |
| `ClassValidations.java` | Validation constraints for ESM `Class` types. Exports rules `inheritingNamedElementsOfTheSameNameIsNotAllowed` preventing duplicate inherited feature names across super types, and `inheritanceIsNotRecursive`. |
| `ConstraintValidations.java` | Validation rules for `InvariantConstraint`. Exports constraint `inheritedAndOwnConstraintNameIsUniqueInEntityType` ensuring invariant names do not clash with inherited entity elements, and guard `hasContainerWithGeneralizations`. |
| `DataFeatureValidations.java` | Validation rules for `DataFeature`. Exports constraint `inheritedNamesAndOwnAttributeNamesAreUnique` and guard `guardHasContainerWithGeneralizations` verifying attribute names against inherited namespaces. |
| `DataMemberValidations.java` | Validation constraints, critiques, and guards for `DataMember` elements. Checks derived getter expressions, mapping bindings, container types, identifier numeric scale limits, and transient member constraints. |
| `EntityTypeValidations.java` | Validation rules for `EntityType` definitions. Exports constraint `entityTypeHasMapping`, constraint `entityTypeMustBeAbstractIfAnOperationIsAbstract`, and name uniqueness critique `entityTypeNamesAreUnique`. |
| `GeneralizationValidations.java` | Validation constraints for class `Generalization` relationships. Verifies target container alignment, transfer object mapping consistency with generalized types, and abstractness propagation from entity types. |
| `OneWayRelationMemberValidations.java` | Validation rules for `OneWayRelationMember`. Verifies storage contracts, container entity requirements, cascade-delete settings, mapping target validity, cardinality compatibility, and aggregation constraints. |
| `QueryFeatureValidations.java` | Validation rules for `QueryFeature`. Exports constraint `queryMustHaveInputParameter` and guard `guardIsQuery`, verifying input parameter existence on active queries. |
| `ReferenceTypedElementValidations.java` | Validation critiques for `ReferenceTypedElement`. Exports `noTransientRelationInCreatableAndUpdateableType` and `noTransientAttributeInCreatableAndUpdateableType`, warning against transient members on creatable/updateable types. |
| `RelationFeatureValidations.java` | Validation rules for `RelationFeature`. Checks target existence, relation name uniqueness against inherited features, type bounds (entity vs transfer object), abstract targets, query associations, and reverse cascade delete validity. |
| `SequenceValidations.java` | Validation rules for sequence definitions. Exports constraints `validInitialValue`, `validIncrement`, `validMaximumValue`, and entity sequence name collision checks with inherited content. |
| `StaticDataValidations.java` | Validation rules for `StaticData` declarations. Exports constraint `staticDataGetterCannotBeEmpty` and critique `staticDataNamesAreUnique`. |
| `StaticNavigationValidations.java` | Validation constraints for `StaticNavigation`. Exports rules `staticNavigationGetterCannotBeEmpty` and `staticNavigationTargetIsMappedTransferObjectType`. |
| `TransferObjectTypeValidations.java` | Validation rules for `TransferObjectType`. Verifies mapping targets, operation override requirements for multiple inheritance, required UI bindings for input/output types, and non-abstract subtype existence. |
| `TwoWayRelationMemberValidations.java` | Validation rules for `TwoWayRelationMember`. Exports constraints verifying stored member type, container entity type, partner relation validity, bilateral aggregation limits, and association bounds critique. |
