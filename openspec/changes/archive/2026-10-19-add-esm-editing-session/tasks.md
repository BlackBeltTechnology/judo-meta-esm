Verification: `./mvnw -q -pl model-test,model-eclipse-test -am verify`.

## 1. Dependencies

- [x] 1.1 Check that the `judo-epp-commons` p2 repository provides `org.eclipse.emf.transaction` and `org.eclipse.emf.compare`; otherwise add the Eclipse release p2 repository to the root `pom.xml` (D6).
- [x] 1.2 Add unversioned `Require-Bundle` entries for the existing `org.eclipse.emf.transaction` and `org.eclipse.emf.compare` bundles supplied by `judo-epp-commons`, matching the Designer and sibling Judo bundles; rely on normal OSGi package import generation for `osgi`; add no external/republished Maven artifacts. Verify `./mvnw -q -pl model -am install -DskipTests`.

## 2. EsmUtils additions (existing functions unchanged)

- [x] 2.1 Add `EsmUtils.deleteAndCleanUp(EObject)` building on `delete` (D2); test the relation scenario and that `delete` is unchanged (existing `EsmUtilsTest`/`EsmUtilsExtensionTest` pass untouched).

## 3. Editing session

- [x] 3.1 Add `EsmEditingSession` (`create`, `of`, `execute`, `undo`, `redo`, `canUndo`, `canRedo`, `getComments`, `isDirty`, `save`, `flush`, `run`, `dispose`) (D3, D4).
- [x] 3.2 Rollback and unwrapped rethrow of the work's exception (D3). Verify the rollback scenario.
- [x] 3.3 Required step comments and `getComments` with nesting, undo/redo and reset on save (D3a). Verify the comment scenarios.
- [x] 3.4 Optional validation gate (D5). Verify the validation scenario.
- [x] 3.5 Run `EsmEditingSessionTest` in the `model-eclipse-test` Tycho test plug-in: one-step, nested, exact undo/redo (byte compare), comments, existing domain.

## 4. Model compare

- [x] 4.1 Add `EsmModelCompare.diff` and `summarize` with FQN lines and folding (D7). Verify diff and summary scenarios.
- [x] 4.2 Add `EsmModelCompare.merge` returning merged count and REAL conflicts for independently loaded merge-base/ours/theirs resources (D7, D7a). Verify parallel, conflict and git-worktree scenarios.
- [x] 4.3 `EsmModelCompareTest` on the shared fixture, including saving the merged `mine` resource and reloading it with no unresolved proxies.

## 5. Integration

- [x] 5.1 Run `./mvnw -q -pl model-test -am verify`; existing tests still pass.
- [x] 5.2 Document the CLI integration contract: transaction comments become the intent section of the git commit message; EMF Compare summary is the change section; git supplies merge-base/ours/theirs to the merge driver. No transaction persistence or replay.
- [x] 5.3 Run the full `./mvnw clean install` (Designer and `osgi` still resolve).
