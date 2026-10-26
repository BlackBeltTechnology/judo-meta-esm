# Design: EsmUtils authoring API

## Context

See proposal.md (Why). Current state that shapes the approach:

- `EsmUtils.java` is 8.5k lines of `public static` helpers in `model/` (eclipse-plugin, also repackaged by
  `osgi/`). It has no Sirius dependency. `Services.java` (designer) mostly delegates to it (233 calls) but
  owns some logic: inherited-operation visibility and layer-gated editing.
- `esm.odesign` holds 199 `candidatesExpression`s. About 99 are in tree-representation tools and popup
  menus (variables `views`, `transferObjectTable`, `containerPerformedOn`), so they are placement queries.
  About 100 are in the properties view (`self` = the edited element, often a `*FeatureReference` that
  shows its member via `getMember()`). There are also 12 `ExtReferenceDescription` widgets with no
  candidates, 154 `isEnabledExpression`s, ~560 edit operations, and 6 `auditExpression`s.
- `EsmContextMenuActionProvider.java` (3.6k lines) is a second creation and placement UI. It has inline
  candidate filters that differ from the odesign ones (by name vs. identity, missing operation-type
  filters).
- Known defects in existing helpers:
  - `getTypedDataMembers` NPEs on an unbound DataField and adds the row TO only for
    `TabularReferenceField`;
  - `availableOperationsFor*` collect into `HashSet` (nondeterministic order) and chain
    `getOperationForm().getOperationReference().getMember()` without null checks.
- EVL is the source of truth and is not modified. `HiddenByIsValid`/`EnabledByIsValid` accept root-TO
  members, and any member for forms of `TabularReferenceField` operations; `RequiredByIsValid` and
  `ConfirmationConditionIsValid` accept root-TO members only. `TransferObjectTable` is a top-level page,
  so its row TO is the page TO itself.
- Existing related specs: `esm-api-element-creation`, `esm-api-widget-creation`, `esm-api-model-wiring`,
  `esm-api-structural-editing`, `esm-api-delete-cleanup`. The new functions build on them. They do not
  replace them.

## Goals / Non-Goals

**Goals:**
- A single place where each authoring rule is defined, called by odesign AQL, `Services`, the context
  menu and the CLI.
- All new query functions read-only and total. All new write functions return a change report instead
  of throwing for domain rejections.
- A phased delivery where each phase is releasable, so the CLI can pin after P1.

**Non-Goals:**
- No metamodel (`esm.ecore`) changes.
- No change to diagram-layer edit gating (`editEntityAllowed` etc.). It depends on the active Sirius
  diagram, stays in `Services`, and is excluded from the API (convention C9).
- No re-design of Designer UX. Visible behaviour changes only where the proposal lists a fix.
- The CLI-side deletion work is not done here. It is done in `judo-model-cli` after the release.

## Decisions

### D1. Static facade on `EsmUtils`, implementation in package-private helpers
The new public functions are `public static` on `EsmUtils`, because AQL service resolution and the CLI
already import it. Their bodies live in new package-private classes in the same package,
`hu.blackbelt.judo.meta.esm.runtime`: `EsmCandidates`, `EsmFieldRules`, `EsmFieldEditor`, `EsmPlacement`,
`EsmCreation`. Same package so they can stay package-private (a sub-package could not be called
from `EsmUtils` without being public), and no new OSGi export is needed.
*Alternative:* add everything to `EsmUtils.java` directly. Rejected because the file is already 8.5k
lines and merge conflicts with Designer work are frequent.
*Alternative:* a new public `EsmAuthoring` class. Rejected because the requirements name `EsmUtils` and
Services/AQL would need a second import.

### D2. One declarative field-rule table drives candidates, applicability, editability, clearability
`FieldRules` registers one `FieldRule` per `(EClass, featureName)`, where the feature name is structural
or virtual. Each rule has these parts:
- `candidates: Function<EObject, List<?>>`, which may be null for free-form fields;
- `applicable: Predicate<EObject>` plus `applicableText`;
- `editable: Predicate<EObject>`;
- `unsettable: boolean`;
- `label: BiFunction<EObject, Object, String>`;
- `setter: FieldSetter`, which may be null for a plain `eSet`.

Lookup walks `eAllSuperTypes`, so the most specific class wins. `getCandidates`, `isFeatureApplicable`,
`isFeatureEditable`, `getApplicabilityCondition`, `isUnsettable`, `getCandidateLabel` and `setValue`
are all thin reads of the table.
*Why:* §D (metadata) and §A (candidates) otherwise become many parallel switch statements that drift
from each other. Having `applicable` and `applicableText` side by side lets `getApplicabilityCondition`
work without an element.
*Alternative:* derive the rules by interpreting the odesign at runtime. Rejected because the model
bundle must not depend on Sirius or the odesign, and the CLI runs headless.

### D3. Dispatcher signatures
- `getCandidates(EObject self, EStructuralFeature f)` and `getCandidates(EObject self, String featureName)`.
  The String overload covers virtual features.
- Both return `Optional<List<?>>`. Empty means the field is free-form, or the feature is unknown for
  that class.
- `getVirtualFeatures(EClass)` returns `List<VirtualFeature>(name, valueType, backing features)`.
- `getFeatureValue(self, feature, candidate)` converts a candidate into the stored value. This is the
  identity except for `OperationForm.operation`, which maps an `Operation` to its name (user decision 1).
- Booleans return `[TRUE, FALSE]` and enums return Java enum instances (user decision 2). EMF `eSet`
  accepts these directly for generated enums.

### D4. Contexts are derived from the element, never from Sirius variables
For tool-dialog queries that use `views` / `transferObjectTable` today, the equivalent API is
container-based: `getPlaceableFeatures(container)`. The odesign tool expressions become
`aql:views.oclAsType(tree::DTreeItem).target.getPlaceableFeatures()` plus a role filter, so the only
Sirius-specific part left is turning the selection into the semantic target.
Properties-view widgets bound to a `DataFeatureReference` resolve the editing target with
`getMember()`. Rules are registered on the member class, and the API is always called with the member
itself. Inherited references make `isFeatureEditable` false (see D7).

### D5. Re-bind vs. new placement (user decision 3)
`getDataFeatureCandidates(widget)` and `getRelationFeatureCandidates(widget)` are for re-binding only.
They include the widget's current binding. New widgets get their candidates from
`getPlaceableFeatures(container)`. This avoids the circular dependency between C2 (element-first) and
"no unbound feature widgets".

### D6. Canonical placement rule
"Already placed" compares by member identity. The context menu's name-based comparison is wrong for
shadowed inherited members. Per role:
- `field`: attributes and relations of the feature source not present in the page, the same rule as
  `getMissingElementsFromView`/`Form`; on forms only INSTANCE/STATIC operations
- `column` / `filter`: non-query attributes of the columns owner
- `relationColumn`: one-way composition or aggregation with upper ≠ 1
- `tableAction`: STATIC operations for `TransferObjectTable`; non-ABSTRACT and non-INITIALIZER
  operations for `TabularReferenceField`
- `bulkAction`: INSTANCE or MAPPED operations without input and output
- `rowAction`: INSTANCE or MAPPED operations
- `action` (ActionGroup): operations of the page TO not yet in the page (the "Action from transfer
  object" tool). `Services.getVisibleInheritedOperations` is commented-out dead code, so it is not used.

The order is the feature-source declaration order, inherited before local, the same order
`getAll*` uses. The rules are the Designer tree tools' rules. Columns of an embedded table require
`isTable()`. Forms take STATIC operations only. "Already placed" is checked by a total page walk with
the `includesFeature` semantics (members by identity, operation forms by name) instead of the
EOperations, which throw on unbound widgets.
`placeFeature` delegates to the existing `addDataField`, `addDataColumn`, `addRelationColumn`,
`addDataFilter`, `addTabularReferenceField`, `addOperationForm*` and
`addOperationFormToTable*Actions` creators, so the defaults stay in one place.

### D7. Editability rules
`isFeatureEditable` is false in these cases:
- the element is reached through an `Inherited*Reference`;
- the widget is inside a `TableOperation`, for `requiredBy` / `minValueBy` / `maxValueBy`;
- the field's dependency condition does not hold (for example `confirmationMessage` requires
  `confirmationType != NONE`, `symbol` requires a changeable feature, and range expressions require
  `rangeType = DERIVED`).

The table is seeded by transcribing the 154 `isEnabledExpression`s, grouped by rule. Layer gating
(`edit*Allowed`) stays outside the API.
- Applicability is transcribed from page and group `preconditionExpression`s, OR-ed over the groups that
  show a feature on a page. A feature without any widget on a page is not treated as a condition.
- Not transcribed (they depend on the Sirius selection or are not field edits): Column/Filter label,
  name and icon (`input.getOriginalSelection()`), the inherited-operation fault list
  (`getDiagramElementName`), creation-dialog widgets, and display-only labels. The menu-operation
  `confirmationCondition` enablement (`not self.isIsBulk()` on `MenuItemOperation`, which has no
  `isBulk`) does not evaluate in the Designer and is left out.
- `setValue` and `addValue` reject fields that are not applicable or not editable; the rejection names
  the applicability condition.
- Rule lookup merges each part (candidates, applicability, editability, ...) from the most specific
  class that defines it, so metadata registered on a subclass does not hide candidates of a supertype.

### D8. Write side: `setValue` / `addValue` / `removeValue` return `EditResult`
`EditResult` contains `{ boolean applied; List<Change(EObject, String feature, Object old, Object new)> changes; Optional<String> rejection }`.
The functions validate the value with candidates and editability, run the rule's `FieldSetter` (or a
plain `eSet`), and record the changes through a temporary `EContentAdapter` attached for the duration
of the call. They do not open transactions, which follows the existing L1 rule ("EsmUtils never opens
transactions"; see `add-esm-editing-session` research). Callers wrap the call in their own transaction.
Follow-on setters are transcribed from the odesign `If`/`SetValue` chains: memberType, cardinality,
aggregation, composition, dataType→binding, and icon normalisation. Many-valued edits delegate to
the existing `esm-api-model-wiring` functions (`addSuperType`, `addFault`, …).
- Transcribed as the Designer does it (P2 check against `esm.odesign`): attributes clear `required`
  only for `DERIVED`; entity relations set to `DERIVED` get ASSOCIATION / no reverse cascade / lower 0;
  TO relations set to `TRANSIENT` become AGGREGATION and set to `DERIVED` get lower 0; `0..*` clears
  `reverseCascadeDelete` (entity relations) or sets AGGREGATION (TO relations); `composition=false`
  only resets the kind; entity/query `dataType` runs `purifyAttribute`, TO `dataType` clears `binding`;
  only `iconName`/`applicationIcon` map null to `""` (theme colours are stored as given).
- Virtual-field enablement follows the Designer: `composition` only for STORED entity relations,
  `aggregation` only for non-TRANSIENT relations of a mapped TO, `featuresAsOptional` only for an
  unmapped input type, `Access` cardinality only for DERIVED accesses.
- `OperationForm.operation` applies to page and action-group forms only (the Designer hides it inside
  table operations), so a table action's operation stays the one set at creation.
- A write that throws after changing the model is reversed from the recorded notifications and
  reported as a rejection. Elements reached through an `Inherited*Reference` are rejected outright.

### D9. Creation routing table
`Creation` holds a static table `(parentEClass, containment, childEClass) → creator`. It is built from
the existing typed creators: `createEntity`, `createAttribute`, `addGroup`, `addEnumerationMember`, ….
`getCreatableTypes(parent)` filters the table by `parent.eClass()`. `getCreationRoute(EClass)` returns
one of these routes:
- `CONNECTOR(ownerType, feature)` for Mapping, Generalization, Parameter and relation targets;
- `PLACEMENT(role)` for feature-bound widgets;
- `PAGE_FILL` for the View, Form and Table pages;
- `INHERITANCE` for `Inherited*Reference`;
- `MENU_ACCESS` for `MenuItemAccess`.

Feature-bound widgets are absent from the table by construction, which closes 0018.
- Every containable concrete type is either in the creation table or has a route (`CreationCoverageTest`).
  Types without a Designer creation tool or creator (entity and namespace sequences, invariant
  constraints, static data, static navigations) get the `NOT_AUTHORED` route instead of invented defaults.
- Relocation (`getRelocationTargets`) follows the Designer's "Move element": namespace elements into any
  other namespace of the model via `elements`. Widgets are copied, not moved, so they have no targets.

### D10. Additive only: existing functions and EVL stay unchanged
- No existing `EsmUtils` function changes its behaviour or signature, and no EVL rule, odesign audit or
  EOL operation is modified. EVL and the Designer keep calling the originals.
- Where a new function needs a better variant of an existing query, it uses a package-private copy in
  `EsmAuthoringQueries`: total `getOwnerTransferObject` / `getTypedDataMembers` / `get*DataMembers` (no NPE
  on unbound fields, detached elements or unset relations; row-TO members as `getTypedDataMembers`
  already offers them), deterministic and total `availableOperationsFor*`, `getAvailableRelationColumnMembers`
  excluding relations used by other columns, total `getAvailableConditionAttributes`, and declaration-order
  `getAllSuperTypes` / `getAllDataMembers` / `getAllRelationFeatures` (the originals collect via `HashSet`,
  and the original `addSuperTypes` throws on entity generalizations).
- Candidates follow EVL, not the other way round (C7): relation targets follow the partner (two-way),
  binding (mapped TO relations) and abstract-composition rules; parameter types are locked for
  overriding, overridden and bound operations; identifier-claim attributes follow the actor EVL;
  `confirmationCondition` offers only root-type attributes (so a row action of an embedded table with a
  different row TO offers none). `ActorType.principal` and `mappedEntity` are connectors and are verified
  through their setters, not by a raw `eSet`.

### D11. Layout audits
- The odesign `col`/`row` audits stay in the odesign; they are not moved into EVL by this change.

### D12. Tests (model-test, JUnit 5)
- **Unit tests per capability**, on small builder-made models.
- **0017 regression:** a view with an embedded `TabularReferenceField` whose target TO ≠ root, with a
  row action. Assert the candidates (root + target members) and no NPE when the relation is unset.
- **0018 regression:** `create(group, DataField, components)` is empty, `getCreationRoute(DataField)`
  is PLACEMENT, and `getBooleanDataMembers` on an unbound DataField does not throw.
- **Read-only invariance:** serialise northwind, call every query function on every element,
  re-serialise, and compare.
- **EVL parity:** for each covered field on northwind, assign each candidate to a copy, run EVL, and
  assert no constraint for that field fails.
- **Coverage:** parse `esm.odesign` with plain XML (no Sirius at test time) and enumerate properties
  pickers (`SelectDescription`, `RadioDescription`, `ExtReferenceDescription`, `ListDescription`). Fail
  when a picker's candidates are not `aql:self.getCandidates(...)` or a listed EsmUtils function, or
  when its `(domainClass, feature)` has no `FieldRule` and is not on the exclusion list. The exclusion
  list starts with the empty `Modifier` and `OnBlur` radios, which are to be deleted.
- **Designer parity for setters:** apply the odesign edit-operation semantics (transcribed) and
  `setValue`, then EMF Compare the results. Once the odesign calls `setValue` directly, this reduces to
  a smoke test.

## Risks / Trade-offs

- [Transcription errors while moving ~250 odesign expressions into Java] → Each phase lands with the
  coverage test as a ratchet: an allow-list of not-yet-migrated pickers that may only shrink. Parity
  tests run against the northwind model.
- [Visible Designer behaviour changes from canonicalising divergent rules (by identity vs. by name,
  action-group operation filter)] → These are listed in the proposal. Manual Designer smoke checklist
  in tasks.
- [The Designer offers values that EVL rejects (e.g. row-TO `confirmationCondition` on embedded-table
  row actions)] → The new functions offer only EVL-valid values. Once the odesign delegates to them (P4),
  the Designer stops offering invalid values; EVL itself is unchanged.
- [The `FieldRule` table becomes a new central hotspot] → One registration file per area
  (structure/operation/ui/menu/measure). Lookup is by `(EClass, feature)`, so the files don't overlap.
- [AQL service resolution with overloads (`getCandidates(EObject, EStructuralFeature)` vs `String`)]
  → The odesign uses only the String overload (`self.getCandidates('hiddenBy')`), which avoids
  ambiguous dispatch.
- [OSGi bundle exports] → Helpers are package-private inside the already-exported `...runtime`
  package. `EditResult`, `VirtualFeature`, `PlacementRole` and `CreationRoute` are public types there.
  Checked by `osgi-itest`.

## Migration Plan

1. **P1** — the candidate dispatcher (D3, D10) and creation routing. Release `x.y.0`; the CLI can pin it and drop ValidSets.
2. **P2** — `setValue` / virtual features / `FieldRules` editability and applicability. Release.
3. **P3** — placement and creation routing; context menu and tree tools migrated. Release.
4. **P4** — odesign properties rewired to the API; coverage allow-list reaches zero.
5. **Rollback:** every phase is additive (D10); reverting a phase removes only new functions.

## Open Questions

- Resolved (P1): `getCandidateLabel` uses the simple name, the fully qualified name for type pickers (as the
  Designer displays them), and the fully qualified name for any label that collides within the list.
