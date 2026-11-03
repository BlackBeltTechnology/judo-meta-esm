# Tasks

## 1. Dependencies

- [x] 1.1 Add optional imports (`resolution:=optional`, no `Require-Bundle`) for `org.eclipse.sirius.viewpoint`, `org.eclipse.sirius.diagram`, `org.eclipse.sirius.tree`, `org.eclipse.sirius.table.metamodel.table`, `org.eclipse.gmf.runtime.notation` to `model/META-INF/MANIFEST.MF`; verify `./mvnw -o -pl model install` succeeds
- [x] 1.2 Verify the Sirius/GMF packages reach the `model-test` classpath through Tycho (no pom change needed): a probe test that does `Class.forName` on `ViewpointPackage`, `DiagramPackage`, `TreePackage`, `TablePackage` and `NotationPackage` passes with `./mvnw -o -pl model,model-test install`
- [x] 1.3 Run `osgi-itest` and verify the `esm.model` bundle still resolves in Karaf without the Sirius bundles (the optional imports stay unresolved), and that no class outside `EsmRepresentationMerge` references Sirius/GMF

## 2. Read, save and diff

- [x] 2.1 Add `EsmRepresentationMerge` in `hu.blackbelt.judo.meta.esm.runtime` with private reading (local ResourceSet with ESM, Sirius and GMF packages, intrinsic ID map, deferred IDREF, parser pool; model hrefs stay proxies); verify a test that diffs `northwind-model/representations.aird` against itself reports no error and no difference
- [x] 2.2 Add private Sirius-compatible saving (`xmi:type`, UTF-8, Sirius line layout, temp file then move); verify a test that merges three copies of the northwind aird leaves the saved mine file byte-identical (fallback per design D4 if options alone fail)
- [x] 2.3 Add a read-time test on a synthetically enlarged aird (northwind content duplicated to more than 100k objects); verify it is read in under 30 s
- [x] 2.4 Implement `diff(older, newer)` returning `RepresentationDifference` values (no EObjects); verify the moved-box scenario (one `USER` difference naming the diagram and model element, both files unchanged) and the equal-files scenario

## 3. Origin classification

- [x] 3.1 Implement `Origin` and the classifier (design D6): constant set of the `initialisation="true"` representation names, NOISE features, USER layout/style/expanded, conservative default USER; verify unit tests for one element and feature of each table row, plus the tooltip-noise and generated-tree-item diff scenarios
- [x] 3.2 Add a test that parses `designer/description/esm.odesign` and asserts the constant set equals the representation names with `initialisation="true"`; verify it fails when a name is removed from the set

## 4. Merge

- [x] 4.1 Implement generated-item alignment (design D5.1) keyed by representation, parent, mapping and target fragment, applied to base, mine and theirs; skip groups with key collisions; verify tests: S5 (both regenerate) keeps one item per model element, and a duplicate-key group is left unaligned
- [x] 4.2 Implement `merge(base, mine, theirs, Options)` on top of `EsmModelCompare.merge` with the classifying predicate (NOISE: max `changeId`; GENERATED: mine plus `refreshRequired`; USER: `preferTheirs`/`take`, else open) and stable keys `<uid|xmi:id>[.<feature>]`; verify the scenarios clean merge is saved, open conflict keeps mine, changeId bumped on both sides (S3), and theirs regenerates while mine expands (S4)
- [x] 4.3 Implement `dryRun`, `preferTheirs` and `take`; verify the scenarios dry run writes nothing (mine byte-identical), same key on the next run, prefer theirs, and take one conflict
- [x] 4.4 Verify the write rules: tests that base, theirs and the `.model` files are byte-identical after a merge (clean and conflicting), and that the report contains no `EObject`/`Resource`
- [x] 4.5 Verify repeatability: tests for merging a clean result again (mine content unchanged, 0 merged), an open conflict reported again with the same key and then taken in a later run, and a conflict fixed by editing the mine file no longer reported

## 5. Model link and paired merge

- [x] 5.1 Link each difference and conflict to the nearest `DSemanticDecorator` target fragment (`modelElementId`); verify the user-only conflict scenario names the element and has no model cause
- [x] 5.2 Implement the paired overload with model base/mine/theirs (read only; the model merge runs on in-memory copies): attach `modelCause` by `xmi:id` and report `danglingLinks` against the merged model; verify the scenarios node conflict caused by a model conflict, node of a deleted entity, and model link file name differs, using northwind model and aird fixtures built in the test, and verify the `.model` files are unchanged
- [x] 5.3 Add the `EsmRepresentationMerge` row to `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/AGENTS.md` (API, options, key format, origins, the 5 `p2.osgi.bundle` coordinates for Maven consumers such as the CLI); verify the row names every public method

## 6. Integration

- [x] 6.1 Replay a historical aird merge from this repo (`git log --merges -- '*.aird'`; base = merge-base, mine/theirs = parents, copied to a temp dir) through the paired merge; verify no NOISE or GENERATED conflicts are reported and the remaining USER conflicts are a subset of the git text conflict hunks
- [x] 6.2 Run `./mvnw clean install` for the full build; verify it is green

## Workflow follow-up

- Separate change in judo-model-cli: `merge` also takes the `.aird` through `EsmRepresentationMerge`, with the same `--prefer`, `--take` and `--dry-run` options and the 5 `p2.osgi.bundle` dependencies.
- Archive this change after review.
