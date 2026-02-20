# esm-api-navigation Specification

## Purpose
Documents the EsmUtils methods for navigating and querying the ESM model — finding elements by type, traversing inheritance hierarchies, resolving exposure graphs, checking CRUD capabilities, and querying model relationships. These are read-only operations that don't modify the model.

## Implementation
All methods are static on `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/EsmUtils.java`.

## Use Cases

### Use Case: Model Root Access

| Method | Signature | Description |
|--------|-----------|-------------|
| `getModel` | `Model getModel(EObject element)` | Traverses containment up to the root Model from any element |

### Use Case: Inheritance Traversal

| Method | Signature | Description |
|--------|-----------|-------------|
| `getAllSuperTypes` | `EList<Class> getAllSuperTypes(Class type)` | All supertypes (transitive) via generalization chain |
| `getAllDataMembers` | `EList<DataMember> getAllDataMembers(Class type)` | Own + inherited data members |
| `getAllRelationFeatures` | `EList<RelationFeature> getAllRelationFeatures(Class type)` | Own + inherited relation features |
| `getAllOneWayRelationMembers` | `EList<OneWayRelationMember> getAllOneWayRelationMembers(Class type)` | Own + inherited one-way relations |
| `getAllDataMemberAndRelationFeatureNames` | `List<String> getAllDataMemberAndRelationFeatureNames(Class type)` | Names of all features (own + inherited) |
| `getInheritedAttributeNames` | `Set<String> getInheritedAttributeNames(Class type)` | Names of inherited-only attributes |
| `getInheritedRelationNames` | `Set<String> getInheritedRelationNames(Class type)` | Names of inherited-only relations |
| `getInheritedOperationNames` | `Set<String> getInheritedOperationNames(Class type)` | Names of all inherited operations |
| `getInheritedStaticOperationNames` | `Set<String> getInheritedStaticOperationNames(Class type)` | Names of inherited static operations |
| `getInheritedNonStaticOperationNames` | `Set<String> getInheritedNonStaticOperationNames(Class type)` | Names of inherited non-static operations |
| `getInheritedSequenceNames` | `Set<String> getInheritedSequenceNames(EntityType type)` | Names of inherited sequences |
| `getInheritedConstraintNames` | `Set<String> getInheritedConstraintNames(EntityType type)` | Names of inherited constraints |
| `getInheritedNamedElementNamesWithoutOperations` | `Set<String> getInheritedNamedElementNamesWithoutOperations(Class type)` | Inherited names excluding operations |
| `getInheritedNamedElementNamesWithOperations` | `Set<String> getInheritedNamedElementNamesWithOperations(Class type)` | All inherited named element names |

### Use Case: Operation Lookup

| Method | Signature | Description |
|--------|-----------|-------------|
| `getAllOperations` | `EList<Operation> getAllOperations(TransferObjectType tot)` | All operations including inherited |
| `getAllOperationsOfEntityType` | `EList<Operation> getAllOperationsOfEntityType(EntityType et, boolean static, boolean withImpl)` | Filtered entity operations |
| `getAllOperationsOfTransferObjectType` | `EList<Operation> getAllOperationsOfTransferObjectType(TransferObjectType tot, boolean static, boolean withImpl)` | Filtered TO operations |
| `getInheritedNonAbstractOperationsByName` | `EList<Operation> getInheritedNonAbstractOperationsByName(Class type, String name)` | Inherited non-abstract ops by name |
| `getInheritedAbstractOperationsByName` | `EList<Operation> getInheritedAbstractOperationsByName(Class type, String name)` | Inherited abstract ops by name |
| `getInheritedStaticOperationsByName` | `EList<Operation> getInheritedStaticOperationsByName(Class type, String name)` | Inherited static ops by name |
| `getInheritedNonStaticOperationsByName` | `EList<Operation> getInheritedNonStaticOperationsByName(Class type, String name)` | Inherited non-static ops by name |
| `getAllAbstractOperationsWithoutImplementation` | `List<String> getAllAbstractOperationsWithoutImplementation(EntityType et)` | Unimplemented abstract op names |
| `getAllMultipleInheritedOperationsWithoutImplementation` | `List<String> getAllMultipleInheritedOperationsWithoutImplementation(TransferObjectType tot)` | Multiply inherited ops needing override |
| `getBoundOperationOfEntityTypeByName` | `Optional<Operation> getBoundOperationOfEntityTypeByName(EntityType et, String name)` | Find bound entity operation |
| `getBoundOperationOfTransferObjectTypeByName` | `Optional<Operation> getBoundOperationOfTransferObjectTypeByName(TransferObjectType tot, String name)` | Find bound TO operation |
| `getUnboundOperationOfTransferObjectTypeByName` | `Optional<Operation> getUnboundOperationOfTransferObjectTypeByName(TransferObjectType tot, String name)` | Find unbound (static) operation |
| `resolveBindingOfOperation` | `Optional<Operation> resolveBindingOfOperation(TransferObjectType tot, Operation op)` | Resolve TO operation → entity operation |

### Use Case: Exposure Graph Traversal

| Method | Signature | Description |
|--------|-----------|-------------|
| `getAllExposedTransferObjectTypesFromAccessPoint` | `Set<TransferObjectType> getAll...FromAccessPoint(TransferObjectType ap)` | All TOs reachable via relations |
| `getAllTransferObjectTypesExposedByTransferObjectType` | `Set<TransferObjectType> getAll...ByTransferObjectType(TransferObjectType tot)` | TOs via relations + operations |
| `getAllExposedRelationsFromAccessPoint` | `Set<RelationFeature> getAll...FromAccessPoint(TransferObjectType ap)` | All relations in exposure graph |
| `getAllDescendantsOfTransferObjectType` | `Set<TransferObjectType> getAll...(TransferObjectType tot)` | All subtypes (transitive) |
| `getAllTransferObjectTypesExposedByActorType` | `Set<TransferObjectType> getAll...ByActorType(ActorType at)` | All TOs accessible from actor |
| `getAllActorTypesOfTransferObjectType` | `Set<ActorType> getAll...OfTransferObjectType(TransferObjectType tot)` | All actors that expose a TO |
| `getAllExposedTransferObjectTypesFromAccessPointIncludingOutputTypes` | `Set<TransferObjectType> getAll...IncludingOutputTypes(TransferObjectType ap)` | TOs via relations + operation outputs |
| `getAllExposedOperationsFromAccessPoint` | `Set<Operation> getAll...FromAccessPoint(TransferObjectType ap)` | All operations in exposure graph |
| `getAllTransferObjectTypesExposedByAccessPointRelations` | `Map<RelationFeature, Set<TransferObjectType>> getAll...ByAccessPointRelations(TransferObjectType ap)` | TOs grouped by access point relation |
| `getAllRelationFeaturesExposedByAccessPointRelations` | `Map<RelationFeature, Set<RelationFeature>> getAll...ByAccessPointRelations(TransferObjectType ap)` | Relations grouped by access point relation |
| `getExposedRelationsFromAccessPointToTransferObjectType` | `Set<RelationFeature> get...ToTransferObjectType(TransferObjectType ap, TransferObjectType tot)` | Path from access point to specific TO |

### Use Case: Actor Kind Checks

| Method | Signature | Description |
|--------|-----------|-------------|
| `isExposedByHumanActorKind` | `boolean isExposedByHumanActorKind(TransferObjectType tot)` | Whether any HUMAN actor exposes this TO |
| `isExposedBySystemActorKind` | `boolean isExposedBySystemActorKind(TransferObjectType tot)` | Whether any SYSTEM actor exposes this TO |
| `isExposedByHumanActorKind` | `boolean isExposedByHumanActorKind(RelationFeature rf)` | Whether relation is exposed by HUMAN actor (incl. subclasses) |
| `isUiInputType` | `boolean isUiInputType(TransferObjectType tot)` | Whether TO is used as operation input by human actor |
| `isUiOutputType` | `boolean isUiOutputType(TransferObjectType tot)` | Whether TO is used as operation output by human actor |
| `isHumanActor` | `boolean isHumanActor(ActorType at)` | Whether actor is HUMAN kind |

### Use Case: CRUD Capability Checks

| Method | Signature | Description |
|--------|-----------|-------------|
| `isCreateSupported` | `boolean isCreateSupported(ReferenceTypedElement rte)` | Whether create is supported for relation/access |
| `isValidateCreateSupported` | `boolean isValidateCreateSupported(ReferenceTypedElement rte)` | Whether create validation is supported |
| `isUpdateSupported` | `boolean isUpdateSupported(TransferObjectType tot)` | Whether update is supported |
| `isValidateUpdateSupported` | `boolean isValidateUpdateSupported(TransferObjectType tot)` | Whether update validation is supported |
| `isDeleteSupported` | `boolean isDeleteSupported(TransferObjectType tot)` | Whether delete is supported |
| `isRefreshSupported` | `boolean isRefreshSupported(TransferObjectType tot)` | Whether refresh is supported |
| `isSetReferenceSupported` | `boolean isSetReferenceSupported(RelationFeature rf)` | Whether set reference is supported |
| `isUnsetReferenceSupported` | `boolean isUnsetReferenceSupported(RelationFeature rf)` | Whether unset reference is supported |
| `isAddReferenceSupported` | `boolean isAddReferenceSupported(RelationFeature rf)` | Whether add reference is supported |
| `isRemoveReferenceSupported` | `boolean isRemoveReferenceSupported(RelationFeature rf)` | Whether remove reference is supported |
| `isGetRangeSupported` | `boolean isGetRangeSupported(RelationFeature rf)` | Whether range query is supported |
| `isGetRangeSupported` | `boolean isGetRangeSupported(Parameter param)` | Whether range query is supported for param |
| `isGetTemplateSupported` | `boolean isGetTemplateSupported(TransferObjectType tot)` | Whether template is supported |
| `isGetUploadTokenSupported` | `boolean isGetUploadTokenSupported(DataMember dm)` | Whether upload token is supported |
| `isListSupported` | `boolean isListSupported(ReferenceTypedElement rte)` | Whether list operation is supported |
| `isExportSupported` | `boolean isExportSupported(ReferenceTypedElement rte)` | Whether export is supported |

### Use Case: Relation Property Checks

| Method | Signature | Description |
|--------|-----------|-------------|
| `isContainment` | `boolean isContainment(RelationFeature rf)` | Whether relation is composition (containment) |
| `isComposition` | `boolean isComposition(ReferenceTypedElement rte)` | Whether reference is composition |
| `isStored` | `boolean isStored(RelationFeature rf)` | Whether relation is stored (direct or via binding) |
| `isStored` | `boolean isStored(DataMember dm)` | Whether attribute is stored (direct or via binding) |
| `resolvePartner` | `RelationFeature resolvePartner(RelationFeature rf)` | Get partner of two-way relation |

### Use Case: General Model Queries

| Method | Signature | Description |
|--------|-----------|-------------|
| `getAllContents` | `<T> Stream<T> getAllContents(EObject eo, Class<T> clazz)` | Stream all objects of a type from resource set |
| `getAllInstancesOf` | `UniqueEList<EObject> getAllInstancesOf(EObject eo, EClassifier ec)` | All instances of a classifier in the model |
| `getNamedMetaClasses` | `EList<EClass> getNamedMetaClasses(EObject eo)` | All EClasses that are subtypes of NamedElement |
| `getApplicableAnnotations` | `EList<Annotation> getApplicableAnnotations(EObject eo)` | Annotations applicable to an element |
| `getEntityType` | `EntityType getEntityType(Class clazz)` | Resolve the entity type from a class (via mapping) |
| `getMeasure` | `Optional<Measure> getMeasure(Unit unit)` | Get measure containing a unit |
| `getAllTermMeasures` | `EList<Measure> getAllTermMeasures(Measure measure)` | All term measures of a derived measure |
| `getRate` | `Optional<Rate> getRate(DurationUnit du, DurationType dt)` | Conversion rate between duration units |

### Use Case: Mapping and Binding Queries

| Method | Signature | Description |
|--------|-----------|-------------|
| `getUnboundRequiredFeaturesOfMappingTarget` | `Set<String> get...(TransferObjectType tot)` | Names of required entity features not yet bound |
| `isTargetOfRequiredRelation` | `boolean isTargetOfRequiredRelation(TransferObjectType tot)` | Whether TO is target of a required relation |
| `isAggregatedByInputType` | `boolean isAggregatedByInputType(TransferObjectType tot)` | Whether TO is aggregated by an input parameter type |
| `bindingParametersAreCompatible` | `boolean bindingParametersAreCompatible(TransferObjectType tot, Operation op)` | Whether operation parameters match binding |
| `parametersAreCompatible` | `boolean parametersAreCompatible(Operation op1, Operation op2)` | Whether two operations have compatible params |
| `isEntityAssignable` | `boolean isEntityAssignable(Class base, Class test)` | Whether test is assignable to base (inheritance) |

### Use Case: UI Container Traversal

| Method | Signature | Description |
|--------|-----------|-------------|
| `getAllInnerFrameContainers` | `Set<Container> getAllInnerFrameContainers(Container c)` | All nested frame containers |
| `getAllDataFieldsOfContainer` | `Set<DataField> getAllDataFieldsOfContainer(Container c)` | All data fields (recursive) |
| `getAllReferenceFieldsOfContainer` | `Set<ReferenceField> getAllReferenceFieldsOfContainer(Container c)` | All reference fields (recursive) |
| `getAllOperationFormsOfContainer` | `Set<OperationForm> getAllOperationFormsOfContainer(Container c)` | All operation forms (recursive, incl. action groups) |
| `getAllWidgetsOfContainer` | `Set<Widget> getAllWidgetsOfContainer(VisualElement ve)` | All widgets (recursive) |
| `getAllActionGroupsOfContainer` | `Set<ActionGroup> getAllActionGroupsOfContainer(VisualElement ve)` | All action groups (recursive) |
