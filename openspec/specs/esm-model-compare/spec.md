# esm-model-compare Specification

## Purpose
Compare, summarize and merge git-versioned states of an ESM model, matching elements by
`xmi:id`, so programmatic clients can write commit messages and merge model files from parallel
worktrees.

## Requirements

### Requirement: Diff two versions
`EsmModelCompare.diff(older, newer)` SHALL compare two versions of an ESM model resource,
matching elements by `xmi:id`, and report created, deleted, changed, moved and reordered
elements.

#### Scenario: Reorder is detected
- **WHEN** the newer version only moves an entity to index 0 of its package
- **THEN** the diff contains one move difference for that entity

#### Scenario: Unchanged model
- **WHEN** both versions are equal
- **THEN** the diff has no differences

### Requirement: Summarize for a commit message
`EsmModelCompare.summarize(diff)` SHALL return one line per changed element naming it by ESM
FQN (created, deleted, changed feature, moved, reordered). Changes inside a created or deleted
element SHALL be folded into that element's line.

#### Scenario: Mapped transfer object
- **WHEN** the newer version adds a mapped transfer object with its generated pages
- **THEN** the summary has one "created" line for the transfer object

#### Scenario: Rename
- **WHEN** the newer version renames an entity
- **THEN** the summary has one "changed" line naming the entity and its `name` feature

### Requirement: Three-way merge of worktree states
`EsmModelCompare.merge(base, mine, theirs)` SHALL merge three independently loaded model states:
the git merge-base, the current worktree (`mine`) and the other worktree (`theirs`). It SHALL
apply to `mine` every state difference of `theirs` against `base` that does not conflict with a
state difference of `mine`, and SHALL return the real conflicts without applying them.
Transactions SHALL NOT be persisted or replayed as part of the merge.

#### Scenario: Parallel changes merge
- **WHEN** `mine` renames entity `Rack` and `theirs` adds an attribute to entity `Item`
- **THEN** after the merge `mine` has both changes and no conflict is returned

#### Scenario: Conflicting renames
- **WHEN** `mine` renames `Rack` to `RackUnit` and `theirs` renames it to `Shelf`
- **THEN** one conflict is returned and `Rack` in `mine` stays `RackUnit`

#### Scenario: Git worktree inputs
- **WHEN** `base`, `mine` and `theirs` are loaded from the merge-base and two git worktrees
- **THEN** the result depends only on those three model states and their stable `xmi:id` values,
  not on an in-memory or persisted transaction history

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

### Requirement: A conflict kept for mine is not merged through a dependent change
`EsmModelCompare.merge` SHALL NOT apply a non-conflicting difference of `theirs` that requires
(directly or transitively) a conflicting difference kept for `mine`. Such a difference stays out
of the merge with its conflict; it is applied together with the conflict when that conflict is
resolved for `theirs`.

#### Scenario: Change on theirs' replacement element
- **WHEN** both sides replace the single contained mapping of entity `Rack` and `theirs` also sets the target of its new mapping to a new entity `Shelf`
- **THEN** one conflict is returned, `Rack` in `mine` keeps mine's mapping with no target, and the unrelated new entity `Shelf` is merged
