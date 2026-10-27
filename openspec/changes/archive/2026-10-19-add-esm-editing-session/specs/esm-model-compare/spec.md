## Purpose

Compare, summarize and merge git-versioned states of an ESM model, matching elements by
`xmi:id`, so programmatic clients can write commit messages and merge model files from parallel
worktrees.

## ADDED Requirements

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
