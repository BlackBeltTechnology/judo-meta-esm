# esm-api-lifecycle Specification

## Purpose
Documents the EsmUtils methods for creating, deleting, and transforming ESM model elements — the lifecycle operations that modify the model graph. Organized by use case (element creation, element deletion, relation conversion, binding creation).

## Implementation
All methods are static on `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/EsmUtils.java`.

## Use Cases

### Use Case: Create Domain Elements

| Method | Signature | Description |
|--------|-----------|-------------|
| `createEntity` | `EntityType createEntity(Namespace ns)` | Creates an EntityType in a namespace with default settings (self-mapping, unique name) |
| `createTransferObject` | `TransferObjectType createTransferObject(Namespace ns)` | Creates a TransferObjectType with a unique name |
| `createActor` | `ActorType createActor(Namespace ns)` | Creates an ActorType with a unique name |
| `createAttribute` | `DataMember createAttribute(TransferObjectType owner)` | Creates a DataMember with the first available Primitive type and unique name |
| `createQuery` | `DataMember createQuery(TransferObjectType owner)` | Creates a query DataMember (DERIVED, isQuery=true) |
| `createOneWayRelation` | `OneWayRelationMember createOneWayRelation(Class source, Class target)` | Creates a one-way relation between two classes |
| `createTwoWayRelation` | `TwoWayRelationMember createTwoWayRelation(Class source, Class target)` | Creates a bidirectional relation pair |
| `createComplexQuery` | `OneWayRelationMember createComplexQuery(TransferObjectType owner)` | Creates a complex query (derived association) |
| `createOperation` | `Operation createOperation(TransferObjectType owner, Class outputTarget)` | Creates an Operation with output parameter |
| `createAccess` | `Access createAccess(ActorType actor, TransferObjectType target)` | Creates an Access with MenuItemAccess |

#### Scenario: createEntity defaults
- **WHEN** `createEntity(namespace)` is called
- **THEN** the EntityType SHALL:
  - Have a unique name starting with lowercase metaclass name
  - Have a self-mapping (Mapping.target = self)
  - Be added to the namespace's elements

#### Scenario: createTwoWayRelation pair
- **WHEN** `createTwoWayRelation(source, target)` is called
- **THEN** two TwoWayRelationMembers SHALL be created:
  - One on the source class targeting the target
  - One on the target class targeting the source
  - Their `partner` fields SHALL reference each other

#### Scenario: createAccess with menu item
- **WHEN** `createAccess(actorType, targetTO)` is called
- **THEN** an Access SHALL be created on the ActorType
- **AND** a MenuItemAccess SHALL be created referencing the new Access
- **AND** the MenuItemAccess SHALL be added to the ActorType's menuItems

### Use Case: Create Binding Elements

These methods create MAPPED features that bind a transfer object feature to an entity feature.

| Method | Signature | Description |
|--------|-----------|-------------|
| `createAttributeBinding` | `DataMember createAttributeBinding(TransferObjectType to, DataFeature df)` | Creates a MAPPED attribute bound to an entity attribute |
| `createRelationBinding` | `OneWayRelationMember createRelationBinding(TransferObjectType to, RelationFeature rf)` | Creates a MAPPED relation bound to an entity relation |
| `createOperationBinding` | `Operation createOperationBinding(TransferObjectType to, Operation op)` | Creates a MAPPED operation bound to an entity operation |
| `overrideOperation` | `Operation overrideOperation(TransferObjectType tot, InheritedOperationReference ior)` | Creates an INSTANCE operation overriding an inherited operation |

#### Scenario: createAttributeBinding
- **WHEN** `createAttributeBinding(transferObject, entityAttribute)` is called
- **THEN** a DataMember SHALL be created with:
  - `memberType = MAPPED`
  - `binding → entityAttribute`
  - `dataType` matching the entity attribute's type
  - `required` matching the entity attribute's required flag
  - `name` matching the entity attribute's name

#### Scenario: createOperationBinding
- **WHEN** `createOperationBinding(transferObject, entityOperation)` is called
- **THEN** an Operation SHALL be created with:
  - `operationType = MAPPED`
  - `binding` set to the entity operation's name
  - Input/output/fault parameters copied from the entity operation

### Use Case: Delete Elements

All delete methods handle cascade removal of referencing elements.

| Method | Signature | Description |
|--------|-----------|-------------|
| `deleteClass` | `Boolean deleteClass(Class clazz)` | Deletes a class and all references pointing to it (DataFeatures, RelationFeatures, ClassReferences) |
| `deletePackage` | `Boolean deletePackage(Package pkg)` | Recursively deletes a package and all contained classes and measures |
| `deleteAttribute` | `boolean deleteAttribute(DataFeature df)` | Deletes an attribute and removes all DataField, DataColumn, DataFilter, Claim references |
| `deleteRelation` | `boolean deleteRelation(RelationFeature rf)` | Deletes a relation (and partner for TwoWayRelation), removes ReferenceField references |
| `deleteOperation` | `boolean deleteOperation(Operation op)` | Deletes an operation and removes all OperationForm references |
| `deleteAccess` | `boolean deleteAccess(Access access)` | Deletes an access and its associated MenuItemAccess |
| `deleteUnit` | `boolean deleteUnit(Unit unit)` | Deletes a unit and all MeasureDefinitionTerms referencing it |
| `deleteMeasure` | `boolean deleteMeasure(Measure measure)` | Deletes a measure and all its units |
| `deleteReference` | `Boolean deleteReference(ClassReference cr)` | Deletes a class reference based on type (Mapping, Access, RelationFeature) |

#### Scenario: deleteClass cascade
- **WHEN** `deleteClass(entity)` is called
- **THEN** the following SHALL be removed:
  - All DataFeatures/RelationFeatures of the class
  - All ClassReferences (Mapping, Generalization) targeting the class
  - All RelationFeatures in other classes targeting the class
  - The class itself from its container

#### Scenario: deleteRelation with TwoWayRelationMember
- **WHEN** `deleteRelation(twoWayRelation)` is called
- **THEN** both the relation AND its partner SHALL be deleted

### Use Case: Transform Relations

| Method | Signature | Description |
|--------|-----------|-------------|
| `replaceOneWayRelation` | `TwoWayRelationMember replaceOneWayRelation(OneWayRelationMember owr)` | Converts a one-way relation to a bidirectional pair |
| `replaceTwoWayRelation` | `OneWayRelationMember replaceTwoWayRelation(TwoWayRelationMember twr)` | Converts a bidirectional relation to one-way (deletes partner) |

#### Scenario: replaceOneWayRelation
- **WHEN** `replaceOneWayRelation(oneWayRelation)` is called
- **THEN** a TwoWayRelationMember SHALL replace the OneWayRelationMember
- **AND** a partner TwoWayRelationMember SHALL be created on the target class
- **AND** the original relation's properties (name, cardinality, etc.) SHALL be preserved

### Use Case: Move Elements

| Method | Signature | Description |
|--------|-----------|-------------|
| `setNamespace` | `boolean setNamespace(NamespaceElement element, Namespace target)` | Moves a NamespaceElement to a different Namespace |

### Use Case: Binding Candidate Queries

| Method | Signature | Description |
|--------|-----------|-------------|
| `hasAttributeBinding` | `boolean hasAttributeBinding(TransferObjectType to, DataFeature df)` | Whether a binding already exists for this entity attribute |
| `hasRelationBinding` | `boolean hasRelationBinding(TransferObjectType to, RelationFeature rf)` | Whether a binding already exists for this entity relation |
| `hasOperationBinding` | `boolean hasOperationBinding(TransferObjectType to, Operation op)` | Whether a binding already exists for this entity operation |
| `getAttributeBindingCandidates` | `List<DataFeature> getAttributeBindingCandidates(DataFeatureReference dfr)` | Mappable entity attributes for a data member |
| `getRelationBindingCandidates` | `List<RelationFeature> getRelationBindingCandidates(RelationFeatureReference rfr)` | Mappable entity relations for a relation member |
