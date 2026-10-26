# esm-api-structural-editing Specification

## Purpose

Generic, model-level structural editing helpers on `EsmUtils` for any ESM element: find who
refers to an element, delete it without leaving dangling references, reorder it inside its
owner and move it to a new owner. No Sirius dependencies.

## Requirements

### Requirement: Find referrers of an element
`EsmUtils.findReferrers(EObject)` SHALL return, as EMF `EStructuralFeature.Setting`s, every
inbound non-containment reference to the element or to anything it contains. The search SHALL
cover every resource in the element's ResourceSet, or the element's own resource when it has no
ResourceSet. Each setting SHALL appear once. Derived and transient features SHALL NOT be
reported. References from objects inside the element's own containment subtree SHALL NOT be
reported.

#### Scenario: Referrers across resources
- **WHEN** transfer object `R` in resource 2 is mapped to entity `Person` in resource 1 of the same ResourceSet
- **THEN** the referrers of `Person` include `R`'s mapping

#### Scenario: Internal references are not referrers
- **WHEN** the referrers of an element are queried
- **THEN** no returned setting belongs to an object inside the element

### Requirement: Delete without dangling references
`EsmUtils.delete(EObject)` SHALL delete the element. When a typed delete exists for the
element's kind (`deleteClass`, `deletePackage`, `deleteAccess`, `deleteRelation`,
`deleteAttribute`, `deleteOperation`, `deleteUnit`, `deleteMeasure`, `deleteReference`), it
SHALL be used, so the Designer's follow-up work is kept. A `Generalization` SHALL be deleted
through `removeSuperType`. Afterwards every reference to the element or its contents that is
still left anywhere in the ResourceSet SHALL be unset (single value) or removed from the list
(multi value). The helper does not refuse; a caller that wants to refuse deleting a used
element SHALL check `findReferrers` first.

#### Scenario: References in other resources are cleared
- **WHEN** attribute `Person.email` is deleted and a mapped attribute in another resource is bound to it
- **THEN** the attribute is removed and no reference to it remains in the ResourceSet

#### Scenario: Unit used as store unit
- **WHEN** a `Unit` that is the `storeUnit` of a `MeasuredType` is deleted
- **THEN** the unit is removed and the measured type's `storeUnit` is unset

#### Scenario: Two-way relation
- **WHEN** a two-way relation is deleted
- **THEN** its partner is removed as well (typed delete semantics)

### Requirement: Reorder within the owner
`EsmUtils.move(EObject, int)` SHALL move an element to an absolute index in the containment
list that holds it, keeping its identity (xmi:id) and every reference to it. An index outside
`0..size-1`, or an element held by a single-valued containment, SHALL be rejected with an
`IllegalArgumentException`.

#### Scenario: Move to first position
- **WHEN** the last element of a package is moved to index 0
- **THEN** it becomes the first element and keeps its xmi:id

#### Scenario: Invalid index
- **WHEN** an element is moved to an index outside its list
- **THEN** an `IllegalArgumentException` is raised

### Requirement: Move to a new owner
`EsmUtils.relocate(EObject element, EObject newParent, EReference feature, int index)` SHALL
move an element into the given containment feature of a new parent, at the given index (`-1`
appends). It SHALL throw `IllegalArgumentException` when the feature is not a containment
feature of the new parent, does not accept the element's class, the new parent is the element
or inside it, or a single-valued feature already holds another element. The element's identity
and every reference to it SHALL be kept.

#### Scenario: Move an entity to a package in another resource
- **WHEN** entity `Order` is moved into package `ext` of another resource
- **THEN** `Order` is contained by `ext` and has the same xmi:id

#### Scenario: Cycle and wrong feature are rejected
- **WHEN** a package is moved into its own sub-package, or an entity into another class's `attributes`
- **THEN** an `IllegalArgumentException` is raised and the model is unchanged

### Requirement: Relocation targets
`EsmUtils.getRelocationTargets(EObject element)` SHALL return every owner the element can legally be
moved into with `relocate`, each with its containment reference, in deterministic order. It SHALL
exclude the element, its descendants and its current owner. It SHALL be read-only and total.

#### Scenario: Namespace element
- **WHEN** relocation targets are requested for an entity type
- **THEN** the result SHALL contain the model and every package, each via `elements`, except the entity's current owner

#### Scenario: Package cannot move into itself
- **WHEN** relocation targets are requested for package `a` containing package `a.b`
- **THEN** neither `a` nor `a.b` SHALL be in the result

#### Scenario: Non-relocatable element
- **WHEN** relocation targets are requested for a `Mapping`
- **THEN** the result SHALL be empty
