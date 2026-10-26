# Proposal: EsmUtils authoring API (one source of ESM editing rules for Designer and CLI)

## Why

`judo-model-cli` still hand-codes ESM editing knowledge: which values a field may take, where features
can be placed, creation defaults, which properties apply, and the side effects of changing a field. The
Designer encodes the same rules in `esm.odesign` (199 `candidatesExpression`s, 154 `isEnabledExpression`s,
~560 edit operations), in `Services.java`, and a third time in `EsmContextMenuActionProvider.java`, and
these copies already disagree. Two production defects come from this drift:

- **0017**: `hiddenBy` on a table row operation is checked against the view root TO instead of the row TO.
  `EsmUtils.getTypedDataMembers` already adds the row TO for embedded tables (`TabularReferenceField`, the
  only embeddable `Tabular`; a `TransferObjectTable` page's row TO is its own TO), but the CLI re-implements
  the rule against the root TO, and the helper NPEs when the embedded table's relation is unset.
- **0018**: `create { dataField }` throws an NPE. An unbound `DataField` reaches
  `getTypedDataMembers`, which dereferences `getDataFeature().getMember()`.

The Designer and the CLI must get every authoring answer from the same public static `EsmUtils`
functions. Neither may contain ESM rules of its own.

## What Changes

- **Candidates (read side).** A dispatcher `getCandidates(self, feature)` and per-field
  `get<Field>Candidates` functions. They cover every Designer picker: properties-view selects and radios,
  `ExtReferenceDescription` widgets that currently fall back to "all instances of type", list editors,
  and virtual fields (cardinality, aggregation, composition, featuresAsOptional). Rules are element-based,
  read-only, total (never throw), deterministic, null-free and EVL-consistent.
- **Field editing (write side).** A single `setValue(self, feature, value)` (plus `addValue` /
  `removeValue` for many-valued fields). It applies the Designer's follow-on changes, for example:
  memberType sets `required := false`; cardinality maps to lower/upper/relationKind; dataType clears
  `binding`; theme colours and icons normalise null to `""`. The odesign edit operations call it instead
  of inline `If`/`SetValue` chains.
- **Field metadata.** `isFeatureApplicable` (shown), `isFeatureEditable` (enabled; new: inherited members
  are read-only), `getApplicabilityCondition`, `isUnsettable`, derived-name metadata, connector features,
  `getMissingRequiredFeatures`, and `getCandidateLabel` for unambiguous printing and parsing of candidates.
- **Feature placement.** `getFeatureSource`, `getPlaceableFeatures`, `getPlacementRoles`, `placeFeature`,
  and a page-subset overload of `addFeaturesToRepresentations`. One canonical rule replaces the three
  diverging copies (inline AQL in tree tools, `EsmContextMenuActionProvider`, older EsmUtils helpers).
- **Creation routing.** `getCreatableTypes(parent)`, a single `create(parent, type, containment)` that
  applies Designer defaults, and `getCreationRoute(type)` for types that must be produced via
  connectors or placement. Feature-bound widgets can never be created unbound (closes 0018).
- **Structural editing.** `getRelocationTargets(element)`, so "Move element…" legality is no longer
  inline Designer code.
- **Additive only.** Existing `EsmUtils` functions and the EVL rules are not modified: EVL is the
  source of truth and the new functions follow it. Where a new function needs a total (never throwing),
  deterministic or binding-aware variant of an existing query (`getTypedDataMembers`,
  `getOwnerTransferObject`, `availableOperationsFor*`, `getAvailableRelationColumnMembers`, ...), it uses
  a new package-private copy (`EsmAuthoringQueries`); the original keeps its behaviour for EVL and the
  Designer. 0017 and 0018 are closed by the new functions, which the CLI calls instead of its own rules.
- **Designer rewiring.** `esm.odesign` properties, tree tools and `EsmContextMenuActionProvider` call the
  new functions. The inherited-operation logic moves from `Services` into `EsmUtils`.
- **Consumer contract.** After release, the CLI pins this version and deletes:
  - its ValidSets scope rules;
  - `placeable*`;
  - the fill subset branch;
  - `setDefaultsForTransferObjectType` / `setSelfBindingIfNeeded`;
  - `SchemaDescriber.CONDITIONAL`;
  - `isFallbackName`;
  - its connector and auto-type tables.

No **BREAKING** changes. No existing `EsmUtils` function and no EVL rule changes its behaviour; the
change only adds functions.

## Capabilities

### New Capabilities

- `esm-api-field-candidates`: allowed values for every Designer-pickable field and virtual field,
  through one dispatcher plus per-field functions, with labels for display and parsing.
- `esm-api-field-editing`: setting, adding and removing field values with the Designer's follow-on
  changes; virtual-field write semantics.
- `esm-api-field-metadata`: per-element and per-type answers to "is this field shown / editable /
  clearable / required / derived / a connector".
- `esm-api-feature-placement`: which transfer-object features can be placed into a page container
  or tabular, in which roles, and placing them as correctly bound widgets.
- `esm-api-creation-routing`: which element types can be created where, one creation entry point
  with Designer defaults, and routes for types that cannot be created directly.

### Modified Capabilities

- `esm-designer-properties`: candidate-selection logic SHALL delegate to the `esm-api-field-candidates`
  functions instead of inline AQL; edit operations SHALL delegate to `esm-api-field-editing`.
- `model-explorer-context-actions`: context-menu creation and placement dialogs SHALL use the
  placement and creation-routing functions instead of inline filters.
- `esm-api-structural-editing`: adds relocation-target discovery.

## Impact

- **Code**:
  - `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/EsmUtils.java`, likely split into
    package-private helpers behind the static facade (see design.md);
  - `designer/description/esm.odesign`;
  - `designer/.../Services.java`;
  - `designer/.../EsmContextMenuActionProvider.java`.
  EVL rules (`model/src/main/epsilon/validations`) are not modified.
- **Tests**: new suites in `model-test`. They cover candidates, editing, metadata, placement, creation,
  the 0017/0018 regressions, a read-only invariance check, an EVL-parity sweep over the northwind
  model, and an odesign coverage test.
- **Consumers**: `judo-model-cli` (pins the released version); the Designer (behaviour is unchanged for
  users).
- **Release**: shipped in a judo-meta-esm version, published to Maven Central and P2.
- **JIRA**: components `ESM`, `Designer`, `Model Tests`.
