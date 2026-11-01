# esm-api-element-creation Specification

## Purpose

Create ESM namespace, type, measure, access-control, menu and annotation elements with the
same defaults the Designer applies, so elements created programmatically are equal to
Designer-created ones.

## Requirements

### Requirement: Common creator contract
Every creator in this capability SHALL create the element, attach it to the given owner, set a
name unique among the owner's direct contents (case-insensitive, scheme `prefix`, `prefix_2`,
`prefix_3`, ...), apply the defaults stated for that element, and return it. A creator SHALL
NOT change any element other than the owner and the created element.

#### Scenario: Unique naming
- **WHEN** a package is created twice in the same namespace
- **THEN** the packages are named `package` and `package_2`

### Requirement: Create packages and enumerations
The runtime API SHALL create a `Package` (prefix `package`) and an `EnumerationType` (prefix
`enumeration`) in a namespace (model or package). It SHALL add an `EnumerationMember` to an
enumeration, with `ordinal` set to the enumeration's next free ordinal and name prefix
`LITERAL_<ordinal>`, matching the Designer's diagram tools.

#### Scenario: Enumeration with members
- **WHEN** an enumeration is created and two members are added
- **THEN** the members have ordinals 1 and 2 and names `LITERAL_1` and `LITERAL_2`

#### Scenario: Ordinal gap is reused
- **WHEN** an enumeration has members with ordinals 1 and 3, and a member is added
- **THEN** the new member has ordinal 2

### Requirement: Create primitive types
The runtime API SHALL create a primitive type of any concrete primitive kind (string, numeric,
boolean, date, time, timestamp, binary, password, XML, custom) in a namespace. A
`NumericType` SHALL default to precision 9 and scale 0. Other kinds SHALL get only the
common creator defaults. Asking for a class that is not a concrete primitive kind SHALL raise
an error.

#### Scenario: Numeric defaults
- **WHEN** a numeric type is created
- **THEN** its precision is 9 and its scale is 0

#### Scenario: Non-primitive rejected
- **WHEN** creation of an `EntityType` is requested through the primitive creator
- **THEN** an error is raised and nothing is created

### Requirement: Create measures and units
The runtime API SHALL create:
- a `Measure` in a namespace;
- a `Unit` and a `DurationUnit` in a measure, each with `rateDividend` 1.0 and `rateDivisor`
  1.0;
- a `MeasureDefinitionTerm` in a measure's `terms`, referring to a given unit with `exponent` 1;
- a `MeasuredType` in a namespace, with a given store unit.

#### Scenario: Unit defaults
- **WHEN** a unit is added to measure `Length`
- **THEN** the unit is contained by `Length`, and its rate dividend and divisor are both 1.0

#### Scenario: Measured type requires a unit
- **WHEN** a measured type is created with store unit `metre`
- **THEN** its `storeUnit` is `metre`

### Requirement: Create a mapped transfer object
The runtime API SHALL create a transfer object for an entity and return it. The transfer
object SHALL:
- be named uniquely after the entity;
- be mapped to the entity;
- have one mapped attribute binding for each attribute of the entity, inherited ones included;
- have its view, form and table pages created and fixed;
- be created without any Designer representation update.

#### Scenario: Mapped transfer object for an entity
- **WHEN** a mapped transfer object is created for entity `Order`, which has attributes `number` and `date` (one inherited)
- **THEN** a transfer object named after `Order` exists, is mapped to `Order`, has mapped attributes bound to `number` and `date`, and has view, form and table pages

### Requirement: Create claims
The runtime API SHALL add a `Claim` to an actor for a given claim type and attribute. The
attribute SHALL belong to the actor's principal, inherited attributes included. Otherwise, or
when the actor has no principal, an error SHALL be raised and nothing created. When no
attribute is given, the principal's first attribute SHALL be used and the claim type SHALL
default to `UNDEFINED`, as the Designer does.

#### Scenario: Valid claim
- **WHEN** a claim of type `EMAIL` for attribute `email` of the actor's principal is added
- **THEN** the actor has a claim of type `EMAIL` referring to `email`

#### Scenario: Foreign attribute rejected
- **WHEN** a claim for an attribute that is not on the principal is added
- **THEN** an error is raised and no claim is created

### Requirement: Create menu items
The runtime API SHALL add a `MenuItemGroup` (name prefix `Group`) and a `MenuItemOperation`
(name prefix `Operation`) to an actor's menu items. When a parent group is given, the new
item's `menuGroup` SHALL be set to it. A `MenuItemOperation` SHALL be created structurally complete, with:
- its target operation;
- its target transfer object type (the caller's choice, defaulting to the operation's owner);
- a contained operation form whose name and operation name are set from the target operation,
  the same way `updateOperationMenuItemOperationName` sets them.

#### Scenario: Grouped operation menu item
- **WHEN** a menu group is added, then an operation menu item for operation `export` is added inside that group
- **THEN** the actor has both items, the operation item's `menuGroup` is the group, its `targetOperation` is `export`, and its operation form is named `export` with operation `export`

### Requirement: Create annotations and MIME types
The runtime API SHALL add an `Annotation` to a model (name `New Annotation`, empty
`className`) and a `MimeType` to a model with a given type and subtype (defaults `type` /
`subType`).

#### Scenario: Annotation defaults
- **WHEN** an annotation is added to a model
- **THEN** it is contained in the model's annotations, is named `New Annotation`, and has an empty class name
