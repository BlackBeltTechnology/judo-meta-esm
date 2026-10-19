## ADDED Requirements

### Requirement: Structured merge conflicts
`EsmModelCompare.merge` SHALL return, next to the merged change count and the open conflict
summaries, one detail per conflict with: the kind (`CHANGE_CHANGE`, `DELETE_CHANGE`,
`CHANGE_DELETE`), the conflicting element in base, mine and theirs (absent where it does not
exist), the feature name, the feature's base/mine/theirs values before the merge, the summary,
and whether it was resolved for theirs. The open conflict summaries SHALL be exactly the
summaries of the unresolved details.

#### Scenario: Conflicting renames
- **WHEN** `mine` renames `Rack` to `RackUnit` and `theirs` renames it to `Shelf`
- **THEN** one `CHANGE_CHANGE` detail has feature `name`, values `Rack` / `RackUnit` / `Shelf`,
  the mine element is mine's `Rack`, and it is not applied

#### Scenario: Delete in mine, change in theirs
- **WHEN** `mine` deletes `Item` and `theirs` renames it
- **THEN** one `DELETE_CHANGE` detail has no mine element and theirs' renamed element, and `Item`
  stays deleted in `mine`

#### Scenario: Change in mine, delete in theirs
- **WHEN** `mine` renames `Item` and `theirs` deletes it
- **THEN** one `CHANGE_DELETE` detail is returned and `mine` keeps the renamed `Item`

### Requirement: Resolve selected conflicts for theirs
`merge` SHALL accept a preference (`MINE`, `THEIRS`) or a predicate over the unresolved conflict
details. Every selected conflict SHALL be resolved for theirs: theirs' changes applied, mine's
conflicting changes reverted. The others SHALL keep mine. Resolved conflicts SHALL be marked
applied and SHALL NOT be listed as open.

#### Scenario: Prefer theirs on renames
- **WHEN** the conflicting-renames merge runs with `THEIRS`
- **THEN** the entity is named `Shelf` and no conflict is open

#### Scenario: Only selected conflicts
- **WHEN** `Rack` and `Item` are both renamed differently and only the `Rack` conflict is selected
- **THEN** `Rack` gets theirs' name, `Item` keeps mine's, and one conflict is open

### Requirement: A change to an element the other side deleted is always a conflict
A change on one side to an element (or anything inside it) that the other side deleted SHALL be
reported as `DELETE_CHANGE` or `CHANGE_DELETE`, also when the change sets the default value.
When both sides deleted the element, no conflict SHALL be reported.

#### Scenario: Change to the default value
- **WHEN** `mine` deletes attribute `Rack.label` and `theirs` sets its `required` to `false`
- **THEN** a `DELETE_CHANGE` conflict is returned instead of silently dropping theirs' change

#### Scenario: Mine keeps its change against theirs' delete
- **WHEN** `mine` sets `required` of `Rack.label` to `false` and `theirs` deletes the attribute
- **THEN** a `CHANGE_DELETE` conflict is returned and `mine` keeps the attribute

#### Scenario: Deleted on both sides
- **WHEN** both sides delete entity `Rack`
- **THEN** no conflict is returned

### Requirement: Theirs restores a deleted element completely
When a conflict whose mine side deleted an element is resolved for theirs, the element SHALL be
restored with its `xmi:id`, theirs' changes, its own references the delete had removed, and
the references to it from other elements that the delete had removed.

#### Scenario: Restored attribute is complete
- **WHEN** `mine` deleted `Rack.label`, `theirs` changed its `required`, and the conflict is
  resolved for theirs
- **THEN** `Rack.label` exists with theirs' `required`, its `dataType` and its `binding`

#### Scenario: Inbound reference restored
- **WHEN** `mine` deleted entity `Rack` (unsetting `RackInfo.mappedEntity`), `theirs` renamed it
  to `Shelf`, and the conflict is resolved for theirs
- **THEN** `Shelf` exists and `RackInfo.mappedEntity` references it, with no unresolved proxies

### Requirement: Shared changes are not merged again
Changes both sides made identically SHALL NOT be merged or counted.

#### Scenario: Repeated merge
- **WHEN** `theirs` is merged into `mine` and then merged again with the same `base`
- **THEN** the second merge reports zero merged changes and no conflict
