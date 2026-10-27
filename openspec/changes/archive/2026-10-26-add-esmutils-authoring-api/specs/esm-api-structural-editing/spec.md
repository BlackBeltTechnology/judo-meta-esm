# Spec Delta

## ADDED Requirements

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
