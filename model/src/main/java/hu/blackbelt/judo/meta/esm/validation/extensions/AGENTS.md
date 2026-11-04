# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/esm/validation/extensions`

| File | Purpose |
| --- | --- |
| `ActorTypeExtensions.java` | Extension methods for `ActorType` with caching. Exports `getAllExposedTransferObjectTypes(ActorType)`, `getAccessibleTransferObjects(ActorType)`, `isHuman(ActorType)`, `isSystem(ActorType)`, `isAnonymous(ActorType)`, and access control queries. |
| `ClassExtensions.java` | Common extension methods for ESM structure `Class` types. Exports `getAllSuperTypes(Class)`, `getAllDataMembers(Class)`, `getAllRelationFeatures(Class)`, `getAllOneWayRelationMembers(Class)`, and name/operation collision inspectors. |
| `DataMemberExtensions.java` | Extension methods for `DataMember`. Exports `getFQName(DataMember)`, `isStored(DataMember)`, `isDerived(DataMember)`, `isMapped(DataMember)`, `isTransient(DataMember)`, `hasBinding(DataMember)`, and container type checks. |
| `EntityTypeExtensions.java` | Extension methods for `EntityType`. Exports `getAllSuperTypes(EntityType)`, `getAllDataMembers(EntityType)`, `getAllRelationFeatures(EntityType)`, `getAllOneWayRelationMembers(EntityType)`, `getBoundOperationByName(EntityType, String)`, and inheritance inspectors. |
| `NamedElementExtensions.java` | Extension methods for `NamedElement`. Exports `getFQName(NamedElement)`, `hasContainer(NamedElement)`, `getNamedContainer(NamedElement)`, `getDepth(NamedElement)`. Computes hierarchical double-colon qualified identifiers with caching. |
| `OperationExtensions.java` | Extension methods for ESM `Operation`. Exports `getFQName(Operation)`, `isAbstract(Operation)`, `isInstance(Operation)`, `isStatic(Operation)`, `isMapped(Operation)`, `hasBinding(Operation)`, `hasBody(Operation)`, and container kind checks. |
| `RelationFeatureExtensions.java` | Extension methods for `RelationFeature`. Exports `isContainment(RelationFeature)`, `isStored(RelationFeature)`, `resolvePartner(RelationFeature)`, `isExposedByHumanActorKind(RelationFeature)`, reference support checks, and multiplicity queries. |
| `TransferObjectTypeExtensions.java` | Extension methods for `TransferObjectType`. Exports `isMapped(TransferObjectType)`, `getAllSuperTypes(TransferObjectType)`, `getAllAttributes(TransferObjectType)`, `getAllRelations(TransferObjectType)`, `resolveBindingOfOperation(TransferObjectType, Operation)`, and mapping target inspectors. |
