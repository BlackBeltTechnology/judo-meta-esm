Verification: `./mvnw -q -pl model-test -am verify`.

## 1. Dependencies

- [ ] 1.1 Check that the `judo-epp-commons` p2 repository provides `org.eclipse.emf.transaction` and `org.eclipse.emf.compare`; otherwise add the Eclipse release p2 repository to the root `pom.xml` (D6).
- [ ] 1.2 Add both bundles to `model/META-INF/MANIFEST.MF` `Require-Bundle` and as Maven dependencies in `model/pom.xml`; update `osgi` imports; verify `./mvnw -q -pl model -am install -DskipTests`.

## 2. EsmUtils additions (existing functions unchanged)

- [ ] 2.1 Add `EsmUtils.deleteAndCleanUp(EObject)` building on `delete` (D2); test the relation scenario and that `delete` is unchanged (existing `EsmUtilsTest`/`EsmUtilsExtensionTest` pass untouched).

## 3. Editing session

- [ ] 3.1 Add `EsmEditingSession` (`create`, `of`, `execute`, `undo`, `redo`, `canUndo`, `canRedo`, `getComments`, `isDirty`, `save`, `flush`, `run`, `dispose`) (D3, D4).
- [ ] 3.2 Rollback and unwrapped rethrow of the work's exception (D3). Verify the rollback scenario.
- [ ] 3.3 Required step comments and `getComments` with nesting, undo/redo and reset on save (D3a). Verify the comment scenarios.
- [ ] 3.4 Optional validation gate (D5). Verify the validation scenario.
- [ ] 3.5 `EsmEditingSessionTest`: one-step, nested, exact undo/redo (byte compare), comments, existing domain.

## 4. Model compare

- [ ] 4.1 Add `EsmModelCompare.diff` and `summarize` with FQN lines and folding (D7). Verify diff and summary scenarios.
- [ ] 4.2 Add `EsmModelCompare.merge` returning merged count and REAL conflicts for independently loaded merge-base/ours/theirs resources (D7, D7a). Verify parallel, conflict and git-worktree scenarios.
- [ ] 4.3 `EsmModelCompareTest` on the shared fixture, including saving the merged `mine` resource and reloading it with no unresolved proxies.

## 5. Integration

- [ ] 5.1 Run `./mvnw -q -pl model-test -am verify`; existing tests still pass.
- [ ] 5.2 Document the CLI integration contract: transaction comments become the intent section of the git commit message; EMF Compare summary is the change section; git supplies merge-base/ours/theirs to the merge driver. No transaction persistence or replay.
- [ ] 5.3 Run the full `./mvnw clean install` (Designer and `osgi` still resolve).
