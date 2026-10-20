# Proposal

## Why

The judo-model-cli `merge` command merges `.model` files with `EsmModelCompare.merge`, but git still
merges the designer's `representations.aird` (Sirius) as text. Every `.aird` commit rewrites
`changeId` timestamps, and a model refresh gives generated tree items new ids. So parallel branches
nearly always conflict, and the conflicts point to nothing the user recognises. A spike showed
`EsmModelCompare.merge` merges a real 38 MB `.aird` headless in about 2–5 s, so one aird-aware
helper is enough. The CLI is the consumer.

## What Changes

- New helper class `hu.blackbelt.judo.meta.esm.runtime.EsmRepresentationMerge` in the existing
  `model` bundle, next to `EsmModelCompare` and `EsmUtils`. No new module.
- Fix in `EsmModelCompare.merge`: a clean change of theirs that requires a conflicting change kept for
  mine is not applied, because EMF Compare would apply the required conflicting change with it.
  Replaying merge `27cd54ea` of `model/model/esm.aird` showed 8 conflicts reported as "kept mine"
  while theirs' values were saved.
- Works like the model merge, but file to file:
  - It reads `.aird` files (and the `.model` files they show).
  - It never hands an editable representation to the caller and never writes a `.model`.
  - A user or AI who wants a different resolution edits the mine `.aird` file directly and runs the
    merge again. No aird editing API is provided.
- **diff(older, newer)**: read-only list of the differences between two `.aird` files, each
  classified by origin and linked to its model element.
- **merge(base, mine, theirs, options)**: three-way merge with the model merge's semantics:
  - Theirs' non-conflicting changes are applied to mine, and the result is **saved to the mine
    file** in Sirius format.
  - Conflicts keep mine and are reported read-only, each with a key that stays the same across runs
    (`<uid|xmi:id>[.<feature>]`).
  - Options as in the model merge:
    - `preferTheirs` (default mine);
    - `take` (a set of conflict keys to resolve for theirs);
    - `dryRun` (report only, write nothing).
  - Repeatable: merging again changes nothing more and reports the still-open conflicts with the
    same keys, so a later run can `take` them.
- Origin classification of every difference and conflict:
  - **NOISE** (`changeId`, `UIState`, computed `tooltipText`): never a conflict; `changeId` takes
    the larger value.
  - **GENERATED** (content Sirius derives from the model, such as `initialisation="true"`
    tree/table pages): kept from mine, flagged for refresh in the designer, not reported.
  - **USER** (layout, style, expanded state, hand-created representations and elements): normal
    three-way merge, real conflicts reported.
- Every difference and conflict names the model element it shows (`<model>#<xmi:id>`). Given the
  paired `.model` files (read only), it also gets that element's model conflict or change as the
  cause, and references to elements that no longer exist in the model are reported.
- Optional imports only (`resolution:=optional`, never `Require-Bundle`) in
  `model/META-INF/MANIFEST.MF`: `org.eclipse.sirius.viewpoint`, `org.eclipse.sirius.diagram`,
  `org.eclipse.sirius.tree`, `org.eclipse.sirius.table.metamodel.table`,
  `org.eclipse.gmf.runtime.notation`.
  - They come from the model-only bundles (no UI) of the judo-epp-common p2 site already in the
    target platform.
  - `esm.model` still resolves without Sirius, and there is no `esm.model` -> Sirius -> designer
    cycle.

## Capabilities

### New Capabilities
- `esm-representation-merge`: diff and three-way merge of ESM designer representation (`.aird`)
  files, file to file like the model merge, with origin-classified, model-linked conflict reports
  and Sirius-compatible output.

### Modified Capabilities
- `esm-model-compare`: a non-conflicting change of theirs that requires a conflict kept for mine is
  no longer merged (it used to pull the conflict in). Found by replaying aird merges.

## Impact

- Code:
  - new `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/EsmRepresentationMerge.java`;
  - `model/META-INF/MANIFEST.MF` (optional imports);
  - `runtime/AGENTS.md` row.
- Tests: `model-test` gets Sirius/GMF test dependencies and tests on
  `northwind-model/representations.aird`, with fixtures derived from it. No private models.
- Dependencies: optional imports only, so consumers of `hu.blackbelt.judo.meta.esm.model` are
  unaffected unless they call the helper. Maven consumers such as the CLI declare the `p2.osgi.bundle`
  coordinates themselves, as they already do for EMF Compare.
- Consumer: judo-model-cli. A separate change in that repo makes `merge` also take the `.aird`, with
  the same `--prefer`, `--take` and `--dry-run` options.
- Out of scope:
  - a git merge driver;
  - no longer storing tree/table pages in the aird;
  - interactive Eclipse/EGit merge;
  - headless Sirius refresh;
  - an API for editing `.aird` content;
  - any write to `.model` files;
  - converting `.aird` files written by Sirius before 7: they are rejected with a hint to open and
    save them in the designer first.
