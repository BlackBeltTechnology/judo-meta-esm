# ESM editing: transaction and commit layers (EMF Transaction + EMF Compare)

Research for bundling `EsmUtils` calls into transactions with undo/redo, and transactions into
versioned commits. Spike: `emf-transaction-spike/TxSpike.java`, output `emf-transaction-spike/run1.log`
(rackinspect, 2.8 MB, plain JVM, no OSGi).

## Spike results (EMF Transaction 1.10, standalone)

| Test | Result |
|---|---|
| T0 `TransactionalEditingDomain` on the `EsmModel` ResourceSet | 33–55 ms, no OSGi; needs only `emf.transaction`, `emf.validation`, `emf.edit`, `emf.ecore.change` (~1 MB) |
| T1 one unit: `EsmUtils.delete(Address)` cascade (190 notifications) | undo 1–2 ms **byte-identical**, redo byte-identical (Edapt failed this case) |
| T2 one unit of 3 calls: rename + `EsmUtils.move` (reorder) + `createMappedTransferObject` | undo and redo byte-identical |
| T3 exception thrown in the middle of a unit (`addSuperType` cycle after a rename) | rolled back automatically, model unchanged, nothing on the undo stack |
| T4 pre-commit listener vetoes (`RollbackException`) | rolled back, model unchanged → hook for EVL validation |
| T5 persisting a unit's `ChangeDescription` and undoing it in a new session | redo exact, **undo not exact** (57 lines differ: restored references point at wrong ids). Cross-session undo must not rely on a journal. |

Side finding (again): `EsmUtils.delete` leaves references to objects the typed delete detached;
the spike had to sweep them. Bug to fix in extend-esm-utils.

Distribution: `emf.edit` and `emf.ecore.change` are on Maven Central; `emf.transaction` and
`emf.validation` are p2-only (like EMF Compare). The Designer already requires
`org.eclipse.emf.transaction` (Sirius sessions are `TransactionalEditingDomain`s).

## Layers

```
 L4  Version     EsmVersioning   save + git commit, message = transaction labels + EMF Compare summary;
                                  3-way merge (git merge driver); revert a commit at model level
 L3  Transaction EsmEditingSession  TransactionalEditingDomain + CommandStack:
                                  execute(unit) / undo / redo, rollback on error or veto,
                                  pre-commit: follow-up triggers + validation gate, post-commit: change log
 L2  Unit of work EsmUnit         named bundle of EsmUtils calls (one user intent = one transaction)
 L1  Operations  EsmUtils         stateless model operations, know nothing about transactions
```

### L1 EsmUtils (unchanged rule)
Operations stay plain static methods. They never open transactions, so they run inside whatever
transaction the caller owns (CLI session, Sirius session, tests without transactions).

### L2 Unit of work (`EsmUnit`)
A unit is a label plus a function that calls `EsmUtils`; it becomes one `RecordingCommand`:

```java
EsmUnit unit = EsmUnit.of("create mapped TO for entities::Rack", m -> {
    TransferObjectType to = EsmUtils.createMappedTransferObject(m.pkg("api"), m.entity("Rack"));
    EsmUtils.addSuperType(to, m.to("api::Base"));
});
```

- One user intent (one CLI command, one Designer tool) = one unit = one transaction = one undo step.
- Units compose: a wizard is a unit that runs sub-units in the same transaction (nested
  `RecordingCommand`s are allowed by EMF Transaction).
- The command pattern gives `canExecute` for precondition checks without changing the model.

### L3 Transaction (`EsmEditingSession`)
Wraps a `TransactionalEditingDomain`:
- **CLI / tests:** `TransactionalEditingDomain.Factory.INSTANCE.createEditingDomain(esmModel.getResourceSet())`.
- **Designer:** `TransactionUtil.getEditingDomain(model)` (the Sirius session's domain), so the same
  units run on the Designer's undo stack.

API: `execute(unit)` → `CommandStack.execute`; `undo()`, `redo()`; `isDirty()`; options per
execution (e.g. skip validation for `--dry-run`).

Listeners registered once on the domain:
- **Follow-up triggers (pre-commit, `ResourceSetListener.transactionAboutToCommit` returning a
  command):** a model-level port of `JudoDesignerResourceAdapter` (purify a relation after its
  target changes or it is added, move the two-way partner). Triggers run inside the same
  transaction, so they are undone with it, and CLI and Designer get the same follow-up work.
- **Validation gate (pre-commit):** run EVL on the changed elements (or the model); errors →
  `RollbackException`, the model is unchanged (spike T4). Configurable: off, warn, fail.
- **Change log (post-commit):** collect the unit label and its notifications for the commit
  message.

Failure semantics: an exception in the unit or a veto rolls everything back (T3, T4). No
reload is needed for undo or for `--dry-run` (execute, report, undo).

### L4 Version (`EsmVersioning`)
A **commit** is the persisted version: one or more transactions saved to the model file and
committed to git.
- **Commit message:** transaction labels (what the user asked for) + EMF Compare 2-way diff of
  `HEAD:<model>` vs the working copy (what changed, top-level diffs with ESM FQNs). Covers
  edits made outside a session too (Designer, hand edits).
- **Merge:** git merge driver → EMF Compare 3-way (base, ours, theirs), merge non-conflicting
  diffs, run EVL, fail on real conflicts (verified in `emf-compare-spike`).
- **Undo across sessions:** git (checkout / revert the commit). Model-level revert of one older
  commit is possible with EMF Compare (3-way with origin = that commit, right = its parent,
  left = HEAD, merge right→left); to be verified.
- No history file: undo within a session is the command stack; history across sessions is git.

## Undo / redo summary

| Scope | Mechanism | Exact? |
|---|---|---|
| within a session (CLI process, Designer editor) | EMF Transaction command stack | yes (spike T1, T2) |
| failed unit / validation error / `--dry-run` | transaction rollback / execute + undo | yes (T3, T4) |
| across sessions (after save) | git checkout / revert; EMF Compare for model-level revert | yes (git) |
| persisted `ChangeDescription` journal | not used | no (T5) |

## Where the code lives (open)

| Option | Pros | Cons |
|---|---|---|
| A. New bundle `judo-meta-esm/editing` (`hu.blackbelt.judo.meta.esm.editing`): L2–L4, requires `model`, `emf.transaction`, `emf.compare` | model bundle and its other consumers (generators, runtime) get no new dependencies; Designer and CLI share it | one more module |
| B. In `model` next to `EsmUtils` | one bundle | every model consumer gets transaction + compare dependencies |
| C. L2–L3 in `judo-meta-esm`, L4 (git) in the CLI | git handling stays in the CLI | split pattern |

Packaging: republish the p2-only jars the CLI needs (`emf.transaction`, `emf.validation`,
`emf.compare` core, ~1.2 MB) to the BlackBelt Maven repository, pinned; Tycho builds resolve
them from p2 as today.
