# Design

## Context

- `EsmModelCompare.merge(base, mine, theirs, Predicate<MergeConflict>)` (`model/.../runtime/`) is
  generic EMF Compare. It matches with `UseIdentifiers.ONLY`, so Sirius `uid` and GMF `xmi:id` are
  already keys, and the spike merged a real `.aird` with it unchanged.
- The CLI's model merge (`judo-model-cli` `ModelMerge` / `MergeCommand`) is the pattern to follow:
  - options `theirs`, `--base`, `--prefer mine|theirs`, `--take <key,...>`, `--dry-run`, `--json`;
  - conflicts carry a stable key `<xmi:id>[.<feature>]` and are reported read-only;
  - the result is saved to mine;
  - it never runs git.
- An `.aird` is self-describing:
  - `target`/`semanticElements` proxies `<model>#<xmi:id>` point into the ESM model;
  - `actualMapping`/`description` hrefs name the `esm.odesign` mapping or representation that
    produced the element.
- In `esm.odesign`:
  - 2 diagrams, synchronized;
  - 6 tables (5 with `initialisation="true"`);
  - 5 trees (all with `initialisation="true"`);
  - 6 mappings with `createElements="false"`.
- Spike problems:
  - S3: `changeId` noise;
  - S4: expanded vs regenerated item gives CHANGE_DELETE plus a duplicate;
  - S5: both sides regenerate and only one copy remains;
  - default load took 263 s;
  - the default save wrote `xsi:type`.

## Goals / Non-Goals

**Goals:**
- a static helper (like `EsmUtils`/`EsmModelCompare`) in the existing `model` bundle;
- file paths in, mine file out;
- the same options and conflict-key style as the model merge, so the CLI can reuse its command
  shape for the aird.

**Non-Goals:**
- returning an editable resource;
- an aird edit API;
- writing `.model` files;
- headless Sirius refresh;
- resolving model proxies to compute labels;
- git integration.

## Decisions

### D1. One class `EsmRepresentationMerge` in `hu.blackbelt.judo.meta.esm.runtime`
```
List<RepresentationDifference> diff(Path older, Path newer)

RepresentationMergeReport merge(Path base, Path mine, Path theirs, Options options)
RepresentationMergeReport merge(Path base, Path mine, Path theirs, Options options,
                                ModelFiles model)   // paired: model base/mine/theirs, read only

record Options(boolean preferTheirs, Set<String> take, boolean dryRun)

enum Origin { NOISE, GENERATED, USER }
record RepresentationDifference(Origin origin, String kind, String representation,
                                String elementId, String feature, String modelElementId)
record RepresentationConflict(String key, Origin origin, MergeConflictKind kind,
                              String representation, String feature,
                              String base, String mine, String theirs,   // rendered values
                              String modelElementId, String modelCause, boolean resolvedTheirs)
record RepresentationMergeReport(int merged, Map<Origin,Integer> mergedByOrigin,
                                 List<RepresentationConflict> conflicts,
                                 List<String> refreshRequired, List<String> danglingLinks,
                                 boolean saved)
```
- Everything returned is plain values (strings and ids). No `EObject` or `Resource` escapes, so the
  caller cannot edit the representation; this enforces "edit the file, merge again".
- `Options` mirrors the CLI `ModelMerge.Options` (`preferTheirs`, `take`, `dryRun`).
- `MergeConflictKind` is reused from `EsmModelCompare`.
- *Alternative:* a `Resource`-based API like `EsmModelCompare`. Rejected: it invites in-memory
  edits, and the CLI only needs files.
- *Alternative:* a new module. Rejected by decision: one helper class.

### D2. Dependencies: optional `Import-Package` only, never `Require-Bundle`
- The `model` manifest gets optional imports only, as `osgi/pom.xml` already does for emf.compare and
  emf.transaction:
  - `org.eclipse.sirius.viewpoint`, `org.eclipse.sirius.diagram`, `org.eclipse.sirius.tree`,
    `org.eclipse.sirius.table.metamodel.table` and `org.eclipse.gmf.runtime.notation`, each with
    `resolution:=optional`;
  - only the packages the helper names directly; EMF-generated sub-packages are reached through the
    `EPackage` registry.
- They come from the model-only bundles of the judo-epp-common p2 site (`sirius.model`,
  `.diagram.model`, `.tree.model`, `.table.model`, `gmf.runtime.notation`); no `*.ui`, GEF or EEF.
- Why optional and package-level:
  - `designer` requires `esm.model` and the Sirius UI bundles, so a hard `esm.model` → Sirius edge
    risks a cycle, and every consumer of the core bundle would have to resolve Sirius.
  - With optional imports, `esm.model` resolves without Sirius; only `EsmRepresentationMerge`
    needs the classes at run time.
- Tycho puts optional imports on the compile and `model-test` classpath (verified by a probe test).
  `pomDependencies` stays as configured.
- The helper names Sirius/GMF only by class name and nsURI (reflection), so the bnd-built `osgi`
  bundle imports nothing from them and `osgi/pom.xml` is unchanged; Karaf `osgi-itest` passes.
- Run-time guard: the helper checks once that the Sirius/GMF packages are present. If they are
  missing it throws an `IllegalStateException` naming the 5 bundles. No other `esm.model` class
  references Sirius.
- *Alternative:* `Require-Bundle` (hard). Rejected: circular-dependency risk and a forced dependency.
- *Alternative:* `DynamicPackage` loading. Rejected: classification needs typed `DSemanticDecorator`,
  `DRepresentationDescriptor` and `Bounds`.

### D3. Reading (private)
- A local `ResourceSet` per call with the ESM, Sirius and GMF packages registered (never the global
  registry).
- `setIntrinsicIDToEObjectMap(new HashMap<>())` (263 s → 1.4 s), `OPTION_DEFER_IDREF_RESOLUTION`,
  `OPTION_USE_PARSER_POOL`.
- Model hrefs stay proxies; the model element id is the proxy URI fragment, which makes the merge
  independent of the model file path.

### D4. Saving (private, only into the mine path)
- `OPTION_USE_XMI_TYPE=true`, UTF-8, Sirius' line width and type-information settings.
- Acceptance: base = mine = theirs gives a byte-identical file.
- If options alone are insufficient, copy Sirius `AirDResourceImpl`'s default save options. The
  fallback is a dedicated `XMISaveImpl`, never text post-processing.
- Atomic write: save to `<mine>.tmp`, then move over mine, so a failed save never corrupts mine.
- With `dryRun`, nothing is written.

### D5. Merge = align → `EsmModelCompare.merge` with a classifying predicate → link → save
1. **Align generated items** (in memory, on the loaded copies only). In GENERATED representations,
   give the `base`/`theirs` items the `uid` of mine's item that shows the same model element. The
   key is (representation, parent key, `actualMapping` href, `target` fragment), and key collisions
   are not aligned.
   - Regenerated-only differences then match, which fixes S4 and S5.
   - Mine's `expanded` state survives as a normal attribute merge.
   - Alignment is applied to mine as well, so the saved file keeps mine's uids and a re-run sees no
     change.
2. **Merge** via `EsmModelCompare.merge(base, mine, theirs, predicate)`. The predicate classifies
   each `MergeConflict` (D6) and decides:
   - NOISE: theirs if `changeId`(theirs) > `changeId`(mine), else mine; never reported.
   - GENERATED: mine; the representation is added to `refreshRequired`; not reported.
   - USER: theirs if `preferTheirs` or its key is in `take`, else mine (open); reported.
3. **Key** = `<id>[.<feature>]`, as in the CLI `ModelMerge.key`. `id` is the Sirius `uid`, or the
   `xmi:id` for GMF notation. The same conflict yields the same key on every run.
4. **Link.** From the conflicting element, walk up to the nearest `DSemanticDecorator` and use the
   `target` fragment as `modelElementId`. In a paired merge, the model `MergeResult` details give
   `modelCause` by `xmi:id`.
5. **Dangling.** In a paired merge, list `target`/`semanticElements` fragments that are not in the
   merged model. The model merge runs on in-memory copies; `.model` files are never written by this
   helper.
6. **Save** mine (D4) unless `dryRun`, and set `saved`.

### D6. Origin classification (pure function of element + feature)
| Signal | Origin |
|---|---|
| feature `changeId` or `tooltipText`; element `UIState` or contained in one | NOISE |
| element in a representation whose description is one of the `initialisation="true"` names, except feature `expanded` | GENERATED |
| `Bounds`/`Location`/`RelativeBendpoints`, `*Style` overrides, `expanded`, `DRepresentationDescriptor` add/remove/rename, diagram element of a `createElements="false"` mapping | USER |
| diagram element add/delete whose model target was added or deleted in the model | GENERATED |
| anything else | USER (conservative: reported, never silently dropped) |

The representation name comes from the `description` href fragment. The 10 init names are a
constant set, and a test asserts it matches `esm.odesign`.

### D7. Repeatability
- Running the merge again on the saved mine file with the same base and theirs:
  - all of theirs' clean changes are already present (EMF Compare reports them as PSEUDO and they
    are skipped, as in `EsmModelCompare`);
  - NOISE resolves to the same max `changeId`;
  - the alignment is stable, because mine keeps its uids.
- Open USER conflicts are reported again with the same keys. A conflict the user fixed by editing
  mine is gone because the values now agree.

## Risks / Trade-offs

- [Sirius bundles in the core model bundle reach all consumers] → model-only bundles, no UI. If
  Karaf `osgi-itest` cannot resolve them, check the optional imports and keep the lazy class use inside
  the helper.
- [Maven consumers lack `p2.osgi.bundle` coordinates (404 on Nexus)] → document the 5 coordinates in
  `runtime/AGENTS.md`; this is the existing emf.compare caveat.
- [Uid alignment key collision (the same model element twice under one parent and mapping)] → that
  group is not aligned and falls back to the plain merge; a test covers it.
- [Generated content kept from mine may be stale] → `refreshRequired` lists those representations
  for the designer.
- [Byte-identical save may differ on whitespace encoding of `tooltipText` (`&#xA;`)] → the
  round-trip test plus the D4 fallback.
- [The mine file is overwritten] → atomic temp-file move. Mine is the user's worktree file, the same
  as the model merge saving mine.

## Migration Plan

Additive. The file format is unchanged: written `.aird` files are what the designer writes.
Rollback: do not call the helper; the CLI falls back to the git text merge.

## Implementation notes (found while applying)

- Byte-identical save needs lax extended metadata on load: model links with ESM types that no
  longer exist (e.g. `accesspoint:AccessPoint` in northwind) stay as unknown content in place.
- ESM link objects and the `DAnalysis` root are created as `DynamicEObjectImpl`:
  - generated ESM classes derive values from content a proxy lacks (`DataField.getName`
    crashes when EMF Compare copies a link);
  - `DAnalysisImpl` links `org.eclipse.core.runtime`, which fails on a flat class path mixing
    differently signed Eclipse jars.
- A `DTree`/`DTable` has no description reference; its name comes from the descriptor whose
  `repPath` points at it.
- Alignment also gives a regenerated item's single-valued children (its style) mine's uids.
- Replaying merge `27cd54ea` exposed an `EsmModelCompare.merge` bug: clean diffs requiring a conflict
  kept for mine pulled that conflict in. Fixed there (`requiresAny`), with an `esm-model-compare`
  spec delta and tests at both levels.
- Files written by Sirius < 7 (e.g. merge `6de7bcc5`, a `name` on `DSemanticDiagram`) are rejected
  with a hint to open and save them in the designer first.

## Open Questions

- Clean adds of theirs whose only user was a conflicting change kept for mine can be left
  unreferenced (2 `computedStyleDescriptions` in replay `27cd54ea`). Nothing references them; whether
  Sirius drops them on the next save is unverified, and whether to prune them is open.
