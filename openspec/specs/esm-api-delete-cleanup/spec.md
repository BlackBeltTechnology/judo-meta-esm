# esm-api-delete-cleanup Specification

## Purpose
A delete for programmatic clients that leaves a savable model, built on the existing
`EsmUtils.delete` without changing it.

## Requirements

### Requirement: Delete and clean up leftover references
`EsmUtils.deleteAndCleanUp(EObject)` SHALL delete the element with the existing
`EsmUtils.delete`, and then remove every reference left in the ResourceSet to any element that
is no longer in a resource, including elements the typed delete removed, so the model can be
saved. The existing `EsmUtils.delete` SHALL keep its behaviour.

#### Scenario: Relation removed by the typed delete
- **WHEN** entity `Brand` is deleted with `deleteAndCleanUp` while relation `Order.brand` targets it and a transfer object relation is bound to `Order.brand`
- **THEN** `Order.brand` is removed, no reference to it remains, and the resource saves without a dangling reference

#### Scenario: Existing delete unchanged
- **WHEN** the same entity is deleted with `EsmUtils.delete`
- **THEN** the result is the same as before this change
