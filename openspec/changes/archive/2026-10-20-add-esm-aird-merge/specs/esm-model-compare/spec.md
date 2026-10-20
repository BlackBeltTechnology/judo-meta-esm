## ADDED Requirements

### Requirement: A conflict kept for mine is not merged through a dependent change
`EsmModelCompare.merge` SHALL NOT apply a non-conflicting difference of `theirs` that requires
(directly or transitively) a conflicting difference kept for `mine`. Such a difference stays out
of the merge with its conflict; it is applied together with the conflict when that conflict is
resolved for `theirs`.

#### Scenario: Change on theirs' replacement element
- **WHEN** both sides replace the single contained mapping of entity `Rack` and `theirs` also sets the target of its new mapping to a new entity `Shelf`
- **THEN** one conflict is returned, `Rack` in `mine` keeps mine's mapping with no target, and the unrelated new entity `Shelf` is merged
