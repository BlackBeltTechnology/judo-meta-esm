# esm-api-model-wiring Specification

## Purpose

Wire existing ESM elements together (inheritance, actor principal, transfer object mapping,
operation input/output/faults) with the checks and follow-up work the Designer applies, so
programmatic clients produce consistent models.

## Requirements

### Requirement: Add a supertype
The runtime API SHALL add a generalization from a class (entity or transfer object) to a
supertype and return the new `Generalization`. The model SHALL be left unchanged and an error
raised when any of these hold:
- the supertype is the class itself or one of its subclasses (cycle);
- the supertype is already a direct supertype;
- one is an `EntityType` and the other is not;
- for transfer objects: the supertype is mapped, but the class is unmapped or its mapped
  entity is not the supertype's mapped entity or a subclass of it.

#### Scenario: Valid entity inheritance
- **WHEN** entity `Employee` gets supertype `Person`
- **THEN** `Employee` has one generalization targeting `Person` and it is returned

#### Scenario: Cycle rejected
- **WHEN** `Person` gets supertype `Employee`, and `Employee` already extends `Person`
- **THEN** an error is raised and no generalization is added

#### Scenario: Incompatible transfer object mapping rejected
- **WHEN** transfer object `A` (mapped to `Order`) gets supertype `B` (mapped to `Customer`)
- **THEN** an error is raised and no generalization is added

### Requirement: Remove a supertype
The runtime API SHALL remove the generalization from a class to a given supertype, then purify
the side that lost inherited members:
- for a transfer object, the transfer object itself, re-checking the UI usages of the features
  it no longer inherits;
- for an entity, every transfer object mapped to the entity.

Removing a supertype the class does not have SHALL be a no-op that reports false.

#### Scenario: Remove inheritance purifies members
- **WHEN** transfer object `A`'s supertype `B` is removed, and `A`'s view shows an attribute inherited from `B`
- **THEN** the generalization is removed and the view no longer refers to the inherited attribute

#### Scenario: Remove entity inheritance purifies mapped transfer objects
- **WHEN** entity `Employee`'s supertype `Person` is removed, and transfer object `EmployeeInfo` (mapped to `Employee`) has a mapped attribute bound to `Person.name`
- **THEN** that attribute's binding is cleared

### Requirement: Set or clear an actor principal
The runtime API SHALL set an actor's principal to a transfer object, or clear it with null.
- Setting SHALL be rejected, with no change, when the transfer object is already the principal
  of another actor.
- Setting SHALL be rejected, with no change, when the actor already has a mapped principal
  that is a different transfer object. This matches the Designer property-view rule.
- Clearing, or replacing an unmapped principal, SHALL remove all of the actor's claims.

#### Scenario: Set principal
- **WHEN** actor `User` has no principal and gets `UserInfo`, which belongs to no actor
- **THEN** `User.principal` is `UserInfo` and `UserInfo.actorType` is `User`

#### Scenario: Principal of another actor rejected
- **WHEN** `UserInfo` is already the principal of actor `Admin`, and actor `User` is given `UserInfo` as principal
- **THEN** an error is raised and both actors are unchanged

#### Scenario: Clearing removes claims
- **WHEN** actor `User`, with two claims, has its principal cleared
- **THEN** the principal is unset and the actor has no claims

### Requirement: Set, change or remove a transfer object mapping
The runtime API SHALL map a transfer object to an entity, creating the `Mapping` or changing
its target, and SHALL remove a mapping. After every set, change or remove, the transfer
object SHALL be purified, so CRUD flags, members and UI references match the new mapping.

#### Scenario: Map an unmapped transfer object
- **WHEN** unmapped transfer object `T` is mapped to entity `Order`
- **THEN** `T.mapping.target` is `Order`

#### Scenario: Remove mapping purifies
- **WHEN** mapped transfer object `T`, with CRUD flags set, has its mapping removed
- **THEN** `T` has no mapping, its createable, updateable and deleteable flags are false, and its MAPPED attributes become TRANSIENT with no binding

#### Scenario: Retarget mapping purifies members
- **WHEN** `T` is remapped from `Order` to `Customer`, and a mapped attribute of `T` was bound to an `Order` attribute
- **THEN** `T.mapping.target` is `Customer` and that attribute's binding no longer refers to `Order`

### Requirement: Set operation input and output
The runtime API SHALL set or clear an operation's input and output transfer object types.
- Setting SHALL create the parameter if it is missing (named `input` / `output`, cardinality
  1..1) or change its target.
- Null SHALL remove the parameter.
- Setting an input on an operation whose type forbids input (initializer) SHALL be rejected
  with no change.
- If the operation has an inherited-operation reference, it SHALL be kept.

#### Scenario: Set output on an action
- **WHEN** an operation without output gets output `Result`
- **THEN** it has an output parameter named `output`, cardinality 1..1, targeting `Result`

#### Scenario: Clear input
- **WHEN** an operation's input is set to null
- **THEN** the operation has no input parameter

### Requirement: Add and remove operation faults
The runtime API SHALL add a fault to an operation and return the new `Parameter`, named
uniquely with prefix `fault`, cardinality 1..1, targeting the given transfer object type. It
SHALL remove the fault that targets a given transfer object type; removing a fault that is not
present SHALL report false.

#### Scenario: Add two faults
- **WHEN** faults targeting `NotFound` and `Conflict` are added to an operation
- **THEN** the operation has faults named `fault` and `fault_2`, both 1..1, targeting `NotFound` and `Conflict`

#### Scenario: Remove a fault
- **WHEN** the fault targeting `NotFound` is removed
- **THEN** only the `Conflict` fault remains
