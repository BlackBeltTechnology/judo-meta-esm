# esm-api-creation-routing Specification

## Purpose
Tell authoring clients which ESM element types can be created under a given parent, and create them
through one entry point with the Designer's defaults. For types that are only produced through
connectors, placement or page fill, name the route.

## Requirements

### Requirement: Creatable types
`getCreatableTypes(parent)` SHALL return the element classes the Designer can create directly under
the parent, each with its containment reference, in a deterministic order. Feature-bound widgets and
connector-produced types SHALL NOT be listed.

#### Scenario: Group children
- **WHEN** `getCreatableTypes(group)` is called
- **THEN** it SHALL include `Group`, `TabBar`, `TextField`, `Divider`, `ActionGroup` via `components`, and SHALL NOT include `DataField`

### Requirement: Single creation entry point
`create(parent, EClass, EReference)` SHALL create the element through the existing typed creator for
that context. It SHALL apply every Designer default (unique name, ordinal, memberType, relationKind,
operationType, entity self-binding) and return it. It SHALL return empty, with no change, when the
type is not creatable there.

#### Scenario: Attribute in a mapped transfer object
- **WHEN** `create(mappedTO, DataMember, attributes)` is called
- **THEN** the result SHALL equal `createAttribute(mappedTO)`, including its member-type default

#### Scenario: Enum member
- **WHEN** `create(enum, EnumerationMember, members)` is called
- **THEN** its name SHALL be unique and its ordinal SHALL equal `getNextOrdinal`

### Requirement: Feature-bound widgets cannot be created unbound
`create` SHALL return empty for `DataField`, `DataColumn`, `DataFilter`, `RelationColumn`,
`ReferenceField`, `TabularReferenceField` and `OperationForm`. Those widgets SHALL be produced only by
placement.

#### Scenario: DataField request (0018)
- **WHEN** `create(group, DataField, components)` is called
- **THEN** the result SHALL be empty, the model SHALL be unchanged, and no exception SHALL be thrown

### Requirement: Creation routes
`getCreationRoute(EClass)` SHALL describe how a non-creatable type is produced: through a connector
feature (with owner type and feature), through placement, or through a page fill. It SHALL return
empty for directly creatable types.

#### Scenario: Mapping
- **WHEN** `getCreationRoute(Mapping)` is called
- **THEN** it SHALL name connector `TransferObjectType.mapping`

#### Scenario: DataField
- **WHEN** `getCreationRoute(DataField)` is called
- **THEN** it SHALL name placement with role `field`

#### Scenario: Pages
- **WHEN** `getCreationRoute(TransferObjectView)` is called
- **THEN** it SHALL name the page fill / add-view route

#### Scenario: Type the Designer cannot create
- **WHEN** `getCreationRoute(EntitySequence)` is called
- **THEN** it SHALL return a `NOT_AUTHORED` route, and every containable type SHALL be creatable or routed

### Requirement: Created transfer objects get the Designer pages
`create(namespace, EntityType | TransferObjectType)` SHALL, like the Designer's `Services.createEntity` /
`createTransferObject`, run `fixTransferUi` on the new element, so that it has its view, form and table pages.

#### Scenario: New entity
- **WHEN** an entity type is created with `create(package, EntityType, null)`
- **THEN** its pages SHALL be named `Entity_View_Edit`, `Entity_Form` and `Entity_Table`, equal to `createEntity` followed by `fixTransferUi`

### Requirement: Creator discovery
`getCreators(EClass)` SHALL list the public static EsmUtils creator functions for a type that needs more than a
parent, each with its parameters and the Designer call it reproduces. It SHALL return an empty list for types
created from a parent alone, for non-authored types and for null.

#### Scenario: Query members
- **WHEN** creators are requested for `DataMember` and `OneWayRelationMember`
- **THEN** they SHALL include `createQuery` and `createComplexQuery` (the Designer query tools) and the binding creators `createAttributeBinding` / `createRelationBinding`

#### Scenario: Creator signatures
- **WHEN** any listed creator is looked up on `EsmUtils`
- **THEN** a public static function with exactly the listed parameter types SHALL exist and return the type
