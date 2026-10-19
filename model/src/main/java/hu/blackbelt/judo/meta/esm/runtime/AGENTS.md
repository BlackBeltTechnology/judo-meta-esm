# runtime — ESM runtime helpers (rows for files changed since the DOX tree was introduced)

| File | Purpose |
|---|---|
| `EsmModelCompare.java` | EMF Compare of ESM states matched by xmi:id only. `diff`, `summarize` (folded FQN lines). `merge(base, mine, theirs[, Prefer | Predicate<MergeConflict>])`: applies theirs' non-conflicting diffs to mine; skips PSEUDO (shared) diffs; conflicts = EMF REAL + implicit delete-vs-change groups (`addImplicitDeleteConflicts`: EMF ignores change-to-default on deleted elements); taken conflicts revert mine (deletes first, plus `deleteCleanups` references). `MergeResult(mergedChangeCount, conflicts, details)`, `MergeConflict(kind, base/mine/theirsElement, feature, values, summary, applied)`, `MergeConflictKind` CHANGE_CHANGE/DELETE_CHANGE/CHANGE_DELETE. No git. See change: add-merge-conflict-details (consumer: judo-model-cli add-merge-command). |
