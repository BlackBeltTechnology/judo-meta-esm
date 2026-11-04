## Context

See proposal.md (Why). Current state:

- The placement listing walks only the feature source. For an embedded table that is the row type, so the page
  owner's operations never appear.
- The role rule for operations on a table already includes owner operations: its table-action check uses the
  authoring copy of `availableOperationsForTable` (page owner, not ABSTRACT, not INITIALIZER, not yet placed).
  That is the same rule the Designer's "Create operations…" tool and context menu call.
- Placing in the table-action role already calls the Designer's creator `addOperationFormToTableActions`.
- The table-action form's `hiddenBy` / `enabledBy` candidates already include the root (page) TO's boolean members
  (0017 fix).

Validated against the rackinspect reference: 35 table actions, all on embedded tables. The 29 non-bulk ones all run
a page-owner operation (all INSTANCE). The 6 bulk ones run row-type operations. Every `hiddenBy` / `enabledBy`
references a boolean member of the page owner.

## Goals / Non-Goals

**Goals:**
- List the owner operations the Designer offers as table actions, so a client that places "what is placeable"
  reaches the same set.

- Give clients the Designer's icon list, search and a name check, without Eclipse or the Designer bundle.

**Non-Goals:**
- No change to roles, placement, creators, defaults or candidate rules.
- No reproduction of user-edited labels or icons. In the reference, 26 of 29 forms have a custom icon and several
  labels are edited; those are set after placing.
- No name resolution between equally named owner and row operations. That happens in the client.
- No EVL, Designer, metamodel or existing EsmUtils function change.
- No icon validation in `setValue` and no candidate list for `iconName`: legacy names like `chevron_right` are
  ESM's own defaults and must stay valid.
- No icon images in the model module. The PNGs (89 MB) stay in the Designer.

## Decisions

- **Reuse the existing table-action rule as the source of the extra entries.** The listing adds exactly the
  operations for which the role check would return the table-action role, so listing and roles cannot disagree.
  The alternative, a separate owner-operation walk, could drift from the role rule.
- **Order: row type's features first, then owner operations.** This keeps today's listing order for existing
  clients. Owner operations come in the Designer's declaration order. An operation that is in both sets (owner
  equals row type) is listed once.
- **Embedded tables only.** For a table page (`TransferObjectTable`) the feature source already is the page TO,
  so its STATIC operations are already listed. Nothing changes there.

- **Icon data: copy once, plus a drift test.** The Designer reads `designer/icons/mdi/meta.json` (MDI 7.4.47,
  2 MB, with authors, versions, ids). The model module gets a names-only resource (name, aliases, tags). It is
  produced once from that file and committed. A test in `model-test` reads the Designer's `meta.json` (read-only)
  and fails when the names differ. Alternative rejected: let `MdiUpdateCommand` write both files. It is the clean
  long-term source, but it changes code outside the authoring API. If the drift test fails after an MDI update,
  the resource is regenerated from the same file.
- **Search rule copied from the Designer.** `MdiIconRegistry.searchIcons` matches a case-insensitive substring of
  the name, an alias or a tag. The API uses the same rule so an agent finds what a user finds in the dialog.
- **Known names = MDI names + a fixed legacy set.** The legacy set is the underscore names ESM's creators write
  (`chevron_right`, `format_size`, `table_rows`) and the ones the generated UI maps (`table_rows`, `check_box`).
  Other underscore names are not added; the check is advisory.

## Risks / Trade-offs

- [A client resolving simple names may pick the row operation when owner and row type share a name] → Both are
  listed, and the qualified name always disambiguates. This does not occur in rackinspect. It is documented in
  the proposal.
- [The copied icon list goes stale after an MDI update in the Designer] → The drift test fails the build and
  names the difference.
- [Resource size in the model bundle] → Names, aliases and tags only, well under the 2 MB source. Checked in the
  OSGi integration test like the other runtime resources.
- [Clients that assumed every listed feature belongs to the feature source] → The roles of an owner operation are
  table-action only, and `getFeatureSource` is unchanged. Documented in `docs/authoring-api.md`.
