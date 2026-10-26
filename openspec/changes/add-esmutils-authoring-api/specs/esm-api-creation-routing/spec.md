# Spec Delta

## Purpose

Tell authoring clients which ESM element types can be created under a given parent, and create them
through one entry point with the Designer's defaults. For types that are only produced through
connectors, placement or page fill, name the route.

## ADDED Requirements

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

### Requirement: Designer creators use the shared defaults
Model-explorer and Designer creation actions SHALL create elements through the runtime creators.
They SHALL NOT set names, ordinals or mappings inline.

#### Scenario: Enum member from the context menu
- **WHEN** "Enum Member" is used in the model explorer
- **THEN** the new member SHALL equal the one from `create(enum, EnumerationMember, members)`
