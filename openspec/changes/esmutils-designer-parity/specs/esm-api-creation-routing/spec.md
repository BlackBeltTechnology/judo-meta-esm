# Spec Delta

## ADDED Requirements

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
