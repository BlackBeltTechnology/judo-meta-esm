## Why

judo-model-cli gets a `merge` command (CLI change `add-merge-command`, branch
`feature/JNG-6380_cli_guidance`). It merges worktree copies of a model and prints every conflict
with CLI commands that resolve it. `EsmModelCompare.merge` (change `add-esm-editing-session`)
returns conflicts only as summary strings. That is not enough to generate fix commands or to
resolve one conflict for `theirs`. Testing the command on a real model also showed three
merge defects:
- EMF Compare raises no conflict for "deleted on one side, changed to the default value on the
  other", so the other side's edit is lost silently.
- When `theirs` wins against a delete in `mine`, the element comes back without the references
  the delete had cleaned up (its own `dataType`, inbound bindings), so the model is invalid.
- Changes both sides already share are merged and counted again, so a repeated merge reports
  changes although nothing changes.

## What Changes

All in `EsmModelCompare` (`model` module). Existing signatures keep their behaviour apart from
the three fixes.
- `MergeResult.details()`: one `MergeConflict` per conflict with `kind` (`MergeConflictKind`
  CHANGE_CHANGE / DELETE_CHANGE / CHANGE_DELETE), the element in base/mine/theirs, the feature,
  the base/mine/theirs values, a summary and `applied`. `conflicts()` lists only the open ones.
- `merge(base, mine, theirs, Prefer)` and `merge(base, mine, theirs, Predicate<MergeConflict>)`:
  resolve all or selected conflicts for `theirs`.
- Delete-vs-change conflicts are also reported when EMF Compare treats them as compatible.
- Taking `theirs` on a delete also reverts the delete's cleanup.
- PSEUDO-conflict (shared) diffs are neither merged nor counted.
- No git; inputs stay three independently loaded resources.

## Capabilities

### New Capabilities
<!-- none -->

### Modified Capabilities
- `esm-model-compare`: structured merge conflicts, selective resolution for theirs, implicit
  delete-vs-change conflicts, complete restore of deleted elements, shared changes not counted.
  The capability is introduced by the open change `add-esm-editing-session`; this change adds
  requirements to it.

## Impact

- `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/EsmModelCompare.java`, `EsmModelCompareTest`.
- Consumer: judo-model-cli `merge` (`ModelMerge`, `MergeCommand`).
- Additive API; `merge(base, mine, theirs)` and `MergeResult(int, List<String>)` remain.
