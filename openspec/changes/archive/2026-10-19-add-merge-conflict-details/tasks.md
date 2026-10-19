Verification: `./mvnw -q -pl model-test -am install` (`EsmModelCompareTest`).
Implemented in commit `dfec8e5c` on `feature/JNG-6380_cli_guidance` before this change was
written; the change records it.

## 1. Structured conflicts

- [x] 1.1 `MergeConflictKind`, `MergeConflict`, `MergeResult.details()` (keep `MergeResult(int, List<String>)`); verify `conflictingRenamesHaveStructuredDetails`, `deleteInMineVersusChangeInTheirsIsDeleteChange`, `changeInMineVersusDeleteInTheirsIsChangeDelete`

## 2. Selective resolution

- [x] 2.1 `Prefer` + `merge(…, Prefer)` and `merge(…, Predicate<MergeConflict>)` (D2); verify `preferTheirsAppliesConflictingRename`, `preferTheirsRestoresElementDeletedInMine`, `preferTheirsDeletesElementChangedInMine`, `selectedConflictsTakeTheirsOthersKeepMine`

## 3. Merge fixes

- [x] 3.1 Implicit delete-vs-change groups (D3); verify `deletedAttributeVersusChangedFeatureIsDeleteChange`, `changedAttributeVersusDeleteInTheirsIsChangeDeleteAndKeepsMine`, `bothSidesDeletingTheSameElementIsNoConflict`
- [x] 3.2 Revert the delete's cleanup, deletes first (D4); verify `implicitDeleteChangeTakeTheirsRestoresTheElement` (dataType, binding), `takeTheirsOnDeleteChangeAlsoRestoresReferencesMineCleanedUp`
- [x] 3.3 Skip PSEUDO diffs (D5); verify `changesBothSidesAlreadyShareAreNotCounted`

## 4. Verification

- [x] 4.1 Full `model-test` suite green (222 tests) and `install`; judo-model-cli builds against it (`-Djudo-meta-esm-version=1.2.0-SNAPSHOT`) and its merge tests pass
