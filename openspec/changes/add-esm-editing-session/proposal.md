## Why

judo-model-cli needs to change production ESM models in safe, named steps and version them in
git for parallel model work (CLI change `add-model-authoring-wizards`, branch
`feature/JNG-6380_cli_guidance`): several `EsmUtils` calls form one user step, a failed step
must leave the model unchanged, steps must be undoable and redoable, and a git commit needs a
message that says what changed in the model, and parallel branches need a model-level merge.

Research (`research/model-versioning-options.md`, `research/transaction-commit-pattern.md`,
spikes on the rackinspect model, 2.8 MB):
- **EMF Transaction** (already used by the Designer through Sirius) runs a bundle of `EsmUtils`
  calls as one transaction: undo and redo were byte-identical, also for a cascade delete with
  190 changes; an exception or a pre-commit veto rolled the model back unchanged.
- **EMF Compare** compares saved versions by `xmi:id`: it detects creates, deletes, changes,
  moves and reorders, merged parallel work 3-way in 7 ms and reported a real conflict.
- Eclipse Edapt (the first idea for this change) is dropped: it misses reorders and
  single-valued containments, cannot undo a cascade delete, has no merge and is end-of-life.
  A persisted change journal is dropped too: undo from a saved `ChangeDescription` was not exact.

## What Changes

Added to the ESM `model` module, next to `EsmUtils` in `hu.blackbelt.judo.meta.esm.runtime`.
**Existing `EsmUtils` functions are not modified**: the Designer, the generators and other tools
call them, so new behaviour is added as new functions that build on the existing ones.
- **`EsmUtils.deleteAndCleanUp(EObject)`** (new): calls the existing `EsmUtils.delete`, then
  removes every reference left in the ResourceSet to an element that is no longer in a resource
  (the element, its contents, and elements its typed delete removed, e.g. a relation targeting
  a deleted entity), so the model can be saved. `delete` keeps its current behaviour.
- **`EsmEditingSession`**: an editing session on an ESM model's ResourceSet, backed by an EMF
  `TransactionalEditingDomain` (a new one, or the Designer's existing one).
  - `execute(comment, work)` runs `work` (any `EsmUtils` calls) as one transaction and one undo
    step; an exception rolls the whole step back.
  - **Every change has a comment:** the comment is required (a missing or blank comment is
    rejected before anything runs) and states the intent of the step, e.g.
    `"Add Brand to Item so racks can be filtered by vendor"`. Nested steps keep their own
    comments under the outer one.
  - `undo()`, `redo()`, `canUndo()`, `canRedo()`, `isDirty()`, and `getComments()` (the
    comments of the steps since the last save, without undone steps), so the commit message
    records why the model changed, not only what changed.
  - Optional validation gate: before commit, run the ESM EVL validation and roll back on errors.
  - `save()` saves the model and marks the session clean.
- **Git is the model version store:** every saved `.model` state is versioned by the normal git
  commit in its worktree. There is no separate ESM history file and no `commit()` API in the
  model bundle. The CLI builds the git commit message from the transaction comments (intent)
  plus the model diff summary (what changed).
- **`EsmModelCompare`**: comparison and merge of git-versioned ESM model states with EMF Compare.
  - `diff(older, newer)` and `summarize(diff)`: commit-message lines naming elements by ESM FQN
    (created, deleted, changed, moved, reordered).
  - `merge(base, mine, theirs)`: the git merge driver loads the common ancestor and the two
    worktree states, applies all non-conflicting changes from `theirs` to `mine`, and returns
    real conflicts. The merge is state-based; transactions are not replayed.
- Existing target-platform bundles reused: `org.eclipse.emf.transaction` and
  `org.eclipse.emf.compare` (core only), using the same unversioned `Require-Bundle` pattern
  as the Designer and sibling Judo bundles; no new external package or republished artifact
  is introduced.

## Capabilities

### New Capabilities

- `esm-editing-session`: bundle `EsmUtils` calls into named transactions with rollback,
  undo/redo and an optional validation gate, on a standalone or the Designer's editing domain.
- `esm-model-compare`: diff, summarize and 3-way merge ESM model versions.
- `esm-api-delete-cleanup`: `EsmUtils.deleteAndCleanUp`, a delete that leaves a savable model,
  built on the unchanged `EsmUtils.delete`.

### Modified Capabilities

None.

## Impact

- **Code:** `EsmEditingSession`, `EsmModelCompare` in `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/`;
  `model/META-INF/MANIFEST.MF` (`Require-Bundle` for the two existing target-platform bundles).
- **Dependencies:** every user of the `model` bundle uses the EMF Transaction and EMF Compare
  bundles already supplied by the configured `judo-epp-commons` p2 target. They are required
  without guessed version ranges; no external package is added or republished.
- **Tests:** `model-eclipse-test/.../EsmEditingSessionTest.java` runs under Tycho;
  `model-test/.../EsmModelCompareTest.java` covers state comparison.
- **Consumers:** judo-model-cli runs each command as one `execute`, uses `undo` for
  `--dry-run` (it requires a comment per command, e.g. `-m`), saves the resulting model state,
  commits it to git with the transaction comments (intent) and `summarize` (what changed), and
  registers a git merge driver calling `merge(base, ours, theirs)`. The CLI obtains all three
  files from git/worktrees; git invocation itself stays in the CLI.
- **Out of scope:** invoking git from the model bundle, replaying or persisting transactions,
  a separate history or journal, follow-up triggers ported
  from the Designer's `JudoDesignerResourceAdapter`, Designer UI for compare/merge (EGit + EMF
  Compare already exist there), metamodel migration.
- **Existing `EsmUtils` functions are not changed.** `EsmUtils.delete` can still leave
  references to elements its typed delete removed; programmatic clients use the new
  `deleteAndCleanUp` instead.
