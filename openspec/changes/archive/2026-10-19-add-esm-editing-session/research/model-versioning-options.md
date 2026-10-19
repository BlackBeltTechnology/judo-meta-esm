# ESM model versioning: options research (2026-10-12)

Question: how should production ESM models get version tracking, commit messages and merging of
parallel work? Is there something more established than adapting Eclipse Edapt?

## Two families of approaches

| | State-based (compare versions) | Operation-based (record edits) |
|---|---|---|
| Input | two or three saved model files (HEAD, working copy, merge base) | live notifications while a tool edits |
| Sees edits from | any tool: Designer, CLI, text editor, git checkout | only tools that run the recorder |
| Storage | nothing extra, git already keeps versions | a history file next to the model |
| Merge | 3-way compare of base/mine/theirs, conflict detection | needs replay / operational transform, rarely offered |
| Main EMF tools | **EMF Compare**, EMF Diff/Merge | EMF `ChangeRecorder`, Edapt recorder, EMFStore, CDO |

Our need (git-versioned model files, edited by the Designer *and* the CLI, parallel branches,
commit messages) is the state-based case. ESM resources use UUID `xmi:id`s
(`EsmResourceImpl.useUUIDs()`), so matching elements across versions is exact.

## Candidates

| Project | What it is | License | Activity | Distribution | Fit |
|---|---|---|---|---|---|
| **EMF Compare** | generic 2-/3-way compare + merge for any metamodel; conflicts; EGit "logical model" merge in Eclipse | EPL | active: 3.5.3 R202605071334 (May 2026), 27 commits / 12 months | p2 only (core bundle 627 KB; needs only `emf.ecore`, `emf.ecore.xmi`, Guava 27–33) | **best fit**; already shipped in BlackBelt's EPP (`judo-epp-common` category: `emf.compare`, `emf.compare.egit`, `emf.compare.diagram.sirius`, `egit`) |
| EMF Diff/Merge (Thales, used by Capella) | diff/merge engine with consistency rules | EPL-2.0 | incubating, 0.15.0 (2024-04) | p2 only | alternative engine, less used, less active |
| EMF `ChangeRecorder` / `ChangeDescription` (EMF core) | records edits in a session, list positions and moves included, exact `applyAndReverse` undo | EPL-2.0 | part of EMF | **Maven Central** `org.eclipse.emf:org.eclipse.emf.ecore.change` | good for in-session undo / per-command delta; not for history or merge |
| Eclipse Edapt | metamodel evolution: records edits to an `.ecore` and migrates instance files; generic history metamodel | EPL-2.0 | **end-of-life**, 1.5.0 (2022-05) | p2 only | recorder usable on instance models but ignores reorders and single-valued containments, no merge |
| Eclipse CDO | model repository server: audit, branches, merge, offline clones, DB stores | EPL-2.0 | very active (300 commits / 12 months) | p2 only; in our EPP (`cdo.sdk`) | full versioning, but replaces files+git with a server and CDO-aware objects; too heavy |
| Eclipse EMFStore | operation-based model versioning server | EPL | dormant, 1.10.0 (2018-12) | p2 only | not viable |
| EMF Transaction (EMF Services) | transactions, undo/redo stacks (used by Sirius) | EPL-2.0 | maintained | p2 (third-party Maven port by Nasdanika) | in-session undo only |
| EMF Cloud model server / modelhub | web model servers with commands, undo, JSON patches | EPL-2.0 / MIT | active | Maven Central (model server, Java); modelhub is TypeScript | for web tools; not for a file+git CLI |

Plain git text merge of XMI is not reliable: element order, ids and cross references are not
line-oriented. EMF Compare's EGit integration exists precisely for this.

## Spike: EMF Compare on rackinspect (standalone, no OSGi)

Setup: EMF Compare core 3.5.3.202605071334 from the p2 site + Guava 33.4.8 + the ESM model jar
+ the CLI standalone jar (EMF). Model: rackinspect (2.8 MB, 11,175 elements). Code and output:
`emf-compare-spike/CompareSpike.java`, `emf-compare-spike/run1.log`.

Versions built from the same origin:
- *Alice* (left): rename `Rack`→`RackUnit`, `EsmUtils.move(FaultRegistryError, 0)`,
  `EsmUtils.createMappedTransferObject(entities, RackUnit)`.
- *Bob* (right): `EsmUtils.delete(Brand)`, new attribute `Item.bobNote`.
- *Carol*: rename `Rack`→`Shelf`.

| Test | Result |
|---|---|
| T1 2-way, origin vs Alice (commit message case) | 190 ms warm (560 ms first); 24 diffs, **3 top-level**: `CHANGE RackUnit.name`, `MOVE entities.elements FaultRegistryError`, `ADD entities.elements RackUnit_2` — the reorder is detected |
| T2 3-way origin / Alice / Bob, merge Bob into Alice | compare 230 ms, merge 7 ms (81 diffs); 0 conflicts; merged model has Brand deleted, `bobNote` added, Alice's rename + reorder kept; **0 dangling references** |
| T3 3-way origin / Alice / Carol | 1 REAL conflict: `LEFT CHANGE name=RackUnit` vs `RIGHT CHANGE name=Shelf` |

Side finding: `EsmUtils.delete(Brand)` (extend-esm-utils) left 2 references to objects detached
by `deleteClass` (relations targeting Brand); the leftover cleanup only looks for references to
the deleted subtree. Needs a fix in `EsmUtils.delete` (clear references to any object that the
typed delete detached).

## Comparison with the Edapt approach

| Need | Edapt recorder (adapted) | EMF Compare |
|---|---|---|
| commit message for a command / commit | yes, per command | yes, per commit (diff HEAD vs working copy); top-level diffs are concise |
| reorders | needs our fix | built in (`MOVE`) |
| single-valued containments | needs our fix | built in |
| edits made in the Designer or by hand | not recorded unless the Designer records too | covered (compares files) |
| merging parallel work | not provided | 3-way merge + conflicts, verified on rackinspect |
| undo / `--dry-run` | not exact (spike) | not its job; CLI reloads the file |
| code we own | ~1,000 lines + metamodel of an EOL project | none (only an ESM-specific summary / merge wrapper) |
| distribution | vendored source | p2 only: republish one 627 KB jar to our Maven repo, or resolve via Tycho |
| Designer | — | already in our EPP with EGit model merge |

## Recommendation

Use **EMF Compare** for ESM model versioning instead of adapting Edapt:
1. **Commit messages:** CLI compares `git show HEAD:<model>` with the working copy (2-way) and
   prints the top-level diffs with ESM FQNs. No history file needed; covers Designer edits too.
2. **Merging parallel work:** a git merge driver in the CLI (`.gitattributes: *.model merge=esm`,
   `merge.esm.driver = judo-model-cli merge %O %A %B`) runs a 3-way compare, merges
   non-conflicting changes, writes `%A`, and fails with the list of real conflicts. In the
   Designer, EGit + EMF Compare already do logical model merge.
3. **Per-command record / undo:** keep it simple: the command line goes into the commit message;
   undo / `--dry-run` reload the saved file. If a per-command delta is ever needed, EMF core's
   `ChangeRecorder` (on Maven Central) is enough.
4. **Packaging:** EMF Compare core is p2-only. Republish the single core jar (pinned version,
   upstream-maintained) to the BlackBelt Maven repository, or resolve it through Tycho where
   the bundle is built. Its only other dependencies (EMF, Guava) are on Maven Central.
5. **Where the code lives:** an ESM-specific helper (`EsmCompare`: compare, summarize with ESM
   FQNs, 3-way merge) next to `EsmUtils`, or in the CLI if `judo-meta-esm` should not depend on
   EMF Compare.
6. Keep **Edapt** only for its real purpose, metamodel migration of `.esm` files when
   `esm.ecore` changes, if that is ever needed (separate decision).

Open questions:
- `judo-meta-esm` depending on EMF Compare vs keeping the compare helper in the CLI.
- How to publish the EMF Compare core jar to Maven (BlackBelt Nexus / Central under a BlackBelt
  group, or a Tycho-built repackaging).
- Summary format: which diffs to fold (e.g. the 21 non-top-level diffs of a mapped transfer
  object creation are already folded by EMF Compare's `requires` graph).
