## Context

`EsmModelCompare.merge` compares `mine` (left) and `theirs` (right) against `base` (origin),
matching by `xmi:id` (`UseIdentifiers.ONLY`), copies non-conflicting RIGHT diffs into `mine`
with `BatchMerger.copyAllRightToLeft` and returns REAL conflicts as summary strings.

## Goals / Non-Goals

**Goals:** give callers enough structure to render and resolve each conflict; never drop an edit
silently; leave a restored element complete.

**Non-Goals:** no CLI formatting (fix commands, keys) here; no add-add (same-name) detection, since
that is a name clash, not an EMF Compare conflict, and the CLI handles it; no git.

## Decisions

**D1. Conflict groups.** A conflict is a list of diffs: an EMF REAL `Conflict`, or an implicit
delete group (D3). `MergeConflict` is described from the group *before* merging. Kind:
LEFT containment delete → DELETE_CHANGE, RIGHT containment delete → CHANGE_DELETE, else
CHANGE_CHANGE. Element/feature come from the first non-delete diff's match. Values come from
`eGet` per side (lists copied).

**D2. Selection by predicate.** `merge(…, Predicate<MergeConflict>)` tests each open conflict.
Selected groups are merged with `copyAllRightToLeft`: on RIGHT diffs this applies theirs, on LEFT
diffs it reverts mine. `Prefer` maps to a constant predicate. Callers select by their own key
(the CLI uses `xmi:id` + feature).

**D3. Implicit delete conflicts.** EMF Compare treats "deleted vs changed to the default" as
compatible (a delete resets every feature). For every containment delete not already in a
conflict, the other side's non-delete diffs inside the deleted subtree form a group. They count
only where the element still exists on the editing side: when both sides deleted it, those diffs
are just cleanup.

**D4. Revert the delete's cleanup.** When a group containing a delete is taken for theirs, these
are reverted too: same-side diffs inside the deleted subtree (e.g. `dataType` unset before
removal) and same-side non-containment references into it (e.g. a mapping or binding).
Containment deletes are reverted first, so feature changes land on the restored element.

**D5. Shared changes.** Diffs in PSEUDO conflicts are already in `mine`. They are excluded from
merging and from `mergedChangeCount`.

## Risks / Trade-offs

- [D3 widens what counts as a conflict] → only when the other side really edited the deleted
  element; a delete on both sides stays conflict-free (test).
- [D4 may revert cleanup that also served another purpose] → limited to diffs inside, or
  pointing into, the deleted subtree; the CLI re-validates after merging.
