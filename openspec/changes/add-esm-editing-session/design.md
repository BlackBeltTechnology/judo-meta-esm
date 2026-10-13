## Context

`EsmUtils` holds stateless static model operations used by the Designer and the CLI. The
Designer runs edits inside Sirius sessions, which are EMF `TransactionalEditingDomain`s
(`JudoDesignerResourceAdapter` already uses `RecordingCommand`s). The CLI edits a plain
ResourceSet with no undo, and reloads the model to roll back.

Spikes on rackinspect (`research/emf-transaction-spike`, `research/emf-compare-spike`):
- EMF Transaction 1.10 runs standalone without OSGi on the `EsmModel` ResourceSet (domain
  creation 33–55 ms); undo/redo of a cascade delete and of a rename+reorder+create bundle were
  byte-identical; an exception or a pre-commit `RollbackException` left the model unchanged.
- EMF Compare 3.5 core runs standalone; matching by `xmi:id` (UUIDs from `EsmResourceImpl`)
  finds creates, deletes, value changes, moves and reorders; 3-way merge of 81 changes took 7 ms;
  conflicting renames gave one REAL conflict.
- Saving a `ChangeDescription` and applying it in a new session did not restore the model
  exactly, so nothing is journaled.

The layers (from `research/transaction-commit-pattern.md`): L1 `EsmUtils` operations, L2 a
commented unit of work, L3 a transaction, L4 a git-versioned saved model state. This change adds
L2/L3 (`EsmEditingSession`) and the model-aware diff/merge used by L4 (`EsmModelCompare`);
git remains the authoritative version store and stays in the CLI.

## Goals / Non-Goals

**Goals:** run a bundle of `EsmUtils` calls as one named transaction with rollback, undo and
redo, in the CLI and on the Designer's domain; diff, summarize and 3-way merge saved ESM model
versions; everything in the `model` module next to `EsmUtils`.

**Non-Goals:** git integration, persisted history, Designer follow-up triggers in the model,
Designer compare/merge UI, metamodel migration, changing `EsmUtils`.

## Decisions

### D1. In the `model` module, `hu.blackbelt.judo.meta.esm.runtime`
Next to `EsmUtils`, as decided. Alternatives (a separate `editing` bundle; git handling in
judo-meta-esm) were rejected for this change. Consequence: every `model` consumer gets the
EMF Transaction and EMF Compare dependencies (D6).

### D2. Existing `EsmUtils` functions are not modified; new ones build on them
The Designer, the generators and other tools call `EsmUtils`. Changing an existing function's
behaviour can break them, so this change only adds new functions, which call the existing ones
and add the extra work after them. The same applies to transactions: `EsmUtils` methods never
open or require a transaction.

`deleteAndCleanUp(EObject element)`: remembers the element's resource, calls
`EsmUtils.delete(element)`, then walks all cross references in the ResourceSet (resource, or
root when not in a resource) and removes each changeable, non-derived, non-transient reference
whose target is no longer in a resource and is not a proxy. Spikes on rackinspect showed
`delete(Brand)` / `delete(Address)` otherwise fail to save with `DanglingHREFException`.

`EsmUtils` methods never open or require a transaction. They run inside whatever the caller
owns: an `EsmEditingSession` step, a Sirius `RecordingCommand`, or nothing (tests, generators).
This keeps existing callers working and lets the same unit run in the CLI and the Designer.

### D3. One step = one `RecordingCommand`
`EsmEditingSession.execute(String comment, Runnable work)` wraps `work` in a `RecordingCommand`
whose label is `comment` and executes it on the domain's `TransactionalCommandStack`:
- EMF Transaction records the changes; `undo`/`redo` delegate to the command stack.
- An exception thrown by `work` rolls the transaction back; `execute` rethrows it (unwrapped,
  so `IllegalArgumentException` from `EsmUtils` reaches the caller) and nothing goes onto the
  undo stack.
- Nested `execute` calls inside `work` join the outer transaction (nested commands), so a
  wizard step can be built from smaller steps and is undone as one.
- Changes outside a transaction fail (`IllegalStateException`) on a session-managed ResourceSet;
  reads need no transaction.

### D3a. Every change has a comment
The comment documents the intent of a change so it can be traced later (commit messages,
review of parallel model work); EMF Compare only shows what changed, not why.
- `comment` is required: `null` or blank throws `IllegalArgumentException` before the
  transaction starts. There is no `execute` overload without a comment.
- The comment is the command label (shown by the Designer's Undo/Redo menu) and its
  description.
- A nested step's comment is kept: `getComments()` returns, per top-level step, its comment
  followed by the nested comments indented (`  - <nested comment>`).
- `getComments()` covers the steps executed since creation or the last `save()`/`flush()`,
  excluding undone steps and including redone ones, in execution order.
- Steps rolled back (exception, validation) leave no comment.
- `EsmModelCompare.summarize` stays separate: the git commit message is the transaction
  comments (intent) followed by the state-diff summary (changes). Composing it and invoking git
  is the caller's job (the CLI). Transactions are not persisted or replayed.
- Changes made on a wrapped Designer domain by Designer tools carry the tool's command label,
  not a session comment; `getComments()` reports only the session's own steps.

### D4. Session creation
- `EsmEditingSession.create(EsmModel)`: new `TransactionalEditingDomain` on the model's
  ResourceSet (`TransactionalEditingDomain.Factory.INSTANCE.createEditingDomain(rs)`).
- `EsmEditingSession.of(TransactionalEditingDomain)`: wraps an existing domain (Designer /
  Sirius); undo then shares the Designer's stack.
- `dispose()` disposes only a domain the session created.

### D5. Validation gate (optional)
`setValidation(Validation.OFF | FAIL)`, default `OFF`. With `FAIL`, a pre-commit
`ResourceSetListener` runs `EsmEpsilonValidator.validateEsm` (strict: no expected errors,
warnings ignored) and throws `RollbackException`, so the step is rolled back and `execute`
throws `EsmEditingSession.ValidationException` with the EVL messages. Whole-model validation
(seconds on large models), so the CLI can leave it off and validate before save instead.

### D6. Dependencies
`MANIFEST.MF` `Require-Bundle`: `org.eclipse.emf.transaction`, `org.eclipse.emf.compare`.
Tycho resolves them from the existing `judo-epp-commons` p2 repository, which already ships EMF
Compare and EMF Transaction (task 1.1 checks this; otherwise the Eclipse release p2 repository
is added to the root `pom.xml`). For plain-Maven consumers `model/pom.xml` declares them as
Maven dependencies; `emf.edit` and `emf.ecore.change` come from Maven Central,
`emf.transaction`, `emf.validation` and `emf.compare` must be available in the BlackBelt Maven
repository (published separately, pinned versions). The `osgi` bundle imports the new packages.

### D7. `EsmModelCompare`
- `diff(Resource older, Resource newer)` → EMF Compare `Comparison` (2-way, default match
  engine with identifier matching on `xmi:id`).
- `summarize(Comparison)` → `List<String>`: one line per top-level change, naming elements by
  ESM FQN: `created <EClass> <fqn>`, `deleted <EClass> <fqn>`, `changed <fqn>.<feature>`,
  `moved <fqn> to <fqn>`, `reordered <fqn> in <feature>`. Changes inside a created or deleted
  element are folded into its line (`(+N contained)`), so a mapped transfer object with its
  generated pages is one line.
- `merge(Resource base, Resource mine, Resource theirs)` → `MergeResult` (merged change count,
  REAL conflicts as summary lines). Non-conflicting changes from `theirs` are merged into `mine`
  with `BatchMerger.copyAllRightToLeft`; changes in a REAL conflict are not merged. The caller
  saves `mine` (and validates) or reports the conflicts.

### D7a. Git versions model states; EMF Compare merges worktrees
Git commits of the `.model` file are the model versions. There is no model-owned commit API,
history metamodel, transaction journal or sidecar history file.

For a git merge, the CLI/merge driver supplies three independently loaded model resources:
- `base`: the merge-base version from git;
- `mine`: the current worktree/ours version and merge target;
- `theirs`: the other worktree/theirs version.

`EsmModelCompare.merge(base, mine, theirs)` performs an ID-based state merge into `mine`.
Transactions and their comments are not merge input and are not replayed. Their role is to
record intent in each branch's git commit messages; git retains those comments in history. The
merged model state and the branch commit history together provide versioning and traceability.

### D8. Tests on the shared fixture
`EsmEditingSessionTest` and `EsmModelCompareTest` in `model-test`, using `EsmTestFixture`;
byte comparison of saved resources for exact undo/redo.

## Risks / Trade-offs

- **[Risk] Every `model` consumer gets ~1.6 MB more dependencies,** two of them p2-only.
  → Accepted with D1; publishing to the BlackBelt Maven repository is a prerequisite for the CLI.
- **[Risk] Write transactions are exclusive.** Code that changes the ResourceSet outside
  `execute` (e.g. `Resource.setURI`, loading resources) fails once a session exists.
  → `EsmEditingSession.run(Runnable)` for non-undoable changes (unprotected/`runExclusive`
  style); documented.
- **[Risk] Undo memory:** the command stack keeps the changes of every step.
  → `flush()` after save clears it; the CLI is short-lived.
- **[Trade-off] EMF Compare is state-based:** it merges saved worktree states, not transaction
  order. This is deliberate: git versions the states, while required transaction comments
  preserve intent in commit history (D3a, D7a).
- **[Trade-off] Two delete functions.** `delete` keeps its behaviour for existing callers;
  new clients must use `deleteAndCleanUp` to get a savable model (documented in both javadocs).
