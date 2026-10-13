## Context

See `proposal.md` (Why) and the four delta specs for the required behaviour. This section only
lists the facts about the current code that shape the approach. They come from two sweeps of
`esm.ecore`, `EsmUtils`, the EVL rules, `EsmContextMenuActionProvider` (CM), `Services` (SV)
and `esm.odesign` (OD). See `research/esmutils-extension-report.md` for the original request.

- **EsmUtils.** About 7,800 lines and 331 public static methods (73 change the model). It has
  no Sirius imports. Creators attach the element first and then name it with
  `NamedElement.getUniqueName(prefix)`. That method compares case-insensitively against the
  direct siblings in `eContainer()` and produces `prefix`, `prefix_2`, ...
- **Typed deletes** (`deleteClass`, `deleteAttribute`, `deleteRelation`, `deleteOperation`,
  `deleteAccess`, `deleteUnit`, `deleteMeasure`, `deletePackage`, `deleteReference`):
  - they never refuse and always return true;
  - `deleteAttribute` and `deleteRelation` look for usages with `UsageCrossReferencer` in the
    element's *own resource* only;
  - each cleans up only certain referrer classes.
  - Designer `SV.getInverseReferences` scans the whole ResourceSet by hand and can report the
    same referrer twice.
- **Metamodel operations we build on:** `Class.addGeneralization`, which checks nothing.
  `TransferObjectType.setMappedEntity`, which does not purify. `Operation.setInputType` and
  `setOutputType`, which create a 1..1 `input`/`output` Parameter. `moveUp`/`moveDown`, which
  move ±1 for 7 kinds of element.
- **Cycles.** `EsmClassOperations.getAllSuperClasses` has no cycle guard, so one inheritance
  cycle makes every inheritance getter loop forever.
- **Paired references (eOpposites):** `appliedAnnotations`/`elements`,
  `principal`/`actorType`, `performableActions`/`actionContainer`, `menuGroup`/`menuItems`.
  `actionContainer` is a link the user chooses, not a pointer to the parent.
- **Owners that accept the same class in several slots:** `Operation` holds Parameters in
  `input`, `output` and `faults`. `Tabular` holds TableOperations in `rowOperations` and
  `tableOperations`. `OperationForm` can sit in four different owners.
- **Caches.** `EsmModelCache` clears itself on every model change (EContentAdapter).
  `EsmFqnResolverImpl` (`cli` package) caches FQNs and has to be cleared by hand with
  `invalidateCurrentCache()`.
- **Widget names.** EVL `WidgetNameIsUniqueInContainer` checks uniqueness across all widgets
  of the root page, case-sensitively. CM's `getUniqueComponentName` only checks the immediate
  container, so it can produce names that fail validation.
- **Designer defaults** the creators must reproduce are in the OD tools (NumericType
  precision/scale, Unit rates, term exponent, fault 1..1, Claim attribute and type,
  Annotation and MimeType defaults, menu item prefixes, enum `getNextOrdinal` + `LITERAL_n`)
  and in CM (widget labels and icons, split container).

## Goals / Non-Goals

**Goals:**
- Simple public static helpers directly on `EsmUtils`, like every other function there. No new
  classes and no new value types.
- Do what the Designer does through its context menu and diagram tools, without Sirius, so the
  CLI produces the same models.
- Model-level code only: EMF, ESM and the JDK.

**Non-Goals:**
- Changing existing `EsmUtils` functions or any Designer code (CM, SV, OD).
- Transactions, undo, dry runs or change reports. Rollback and change tracking are the
  caller's job (e.g. comparing model versions, or not saving after a failure).
- Clearing caches in the `cli` package from the runtime package.

## Decisions

### D1. Everything in `EsmUtils`
All helpers are public static methods in one section at the end of `EsmUtils`, with a few
private helpers (`nameOf`, `require`, `named`, `uniqueWidgetName`, `addComponent`,
`allSuperTypes`). EMF types are used where a result type is needed: `findReferrers` returns
`List<EStructuralFeature.Setting>`.

### D2. Invalid arguments throw `IllegalArgumentException`
Checks the Designer makes in tool preconditions (cycle, duplicate supertype, principal already
taken, claim attribute not on the principal, bad index, wrong feature) throw
`IllegalArgumentException` before the model is changed.

### D3. Delete = typed delete + clear leftovers
`delete(EObject)` calls the existing typed delete for the element's kind (so `deleteClass`
still purifies, `deleteRelation` still removes the partner, ...), removes the element, then
clears every reference to the element or its contents still left in the ResourceSet (the
typed deletes only look at the element's own resource). It never refuses; callers that want
to refuse a used element check `findReferrers` first. Unsetting a required reference (e.g. an
attribute's `dataType`) leaves a model that EVL reports, not a dangling one.

### D4. Supertype removal purifies the subclass side (deviates from the Designer)
The Designer's inheritance delete (`OD:3607`) purifies the *supertype*. `removeSuperType`
purifies the transfer object that loses the inherited members (and re-checks the UI usages of
the lost features), or, for an entity, the transfer objects mapped to it. The Designer issue is
out of scope here.

### D5. Names
- Non-widget creators: attach, then `getUniqueName(prefix)` (`prefix`, `prefix_2`, ...), as
  the OD tools and the existing EsmUtils creators do.
- Widgets: the same scheme, checked case-insensitively against every named element of the
  page, so names pass `WidgetNameIsUniqueInContainer`.

### D6. `col`, not `basis`
`basis` is not a metamodel feature. Widget creators leave `col` at its default. The OD
`basis=30` writes are out of scope here.

### D7. Mapped transfer object
Same model steps as `SV.addTransferObjectType`: `createTransferObject`, name from the entity,
`setMapping`, `createAttributeBinding` per entity attribute, `fixTransferUi` once.

### D8. Caches stay the caller's job
`EsmModelCache` clears itself. FQN cache clearing (`EsmFqnResolverImpl.invalidateCurrentCache`)
stays with the caller (the CLI).

### D9. Tests
One test class, `EsmUtilsExtensionTest`, in `model-test`, using the shared EVL-clean
`EsmTestFixture`. Structural tests run EVL on the result where it applies.

## Risks / Trade-offs

- **[Trade-off] `delete` never refuses.** Simpler, and the CLI can check `findReferrers`
  first. A delete of a still-used type leaves EVL errors rather than dangling references.
- **[Trade-off] Different names from CM-created elements** (`package_2` vs `package1`). Both
  are valid.
- **[Trade-off] `addEnumerationMember` follows OD (`getNextOrdinal`), not CM (`size()`).**

## Migration Plan

The change only adds API and ships with the next `judo-meta-esm` SNAPSHOT/release. No
migration is needed. The CLI raises its `judo-meta-esm` dependency version to adopt it.
Rollback: callers stop using the new methods, because existing behaviour is unchanged.

## Open Questions

- Whether the Designer should switch to the new functions (delete, split, mapped TO, widget
  creators). This would be a separate change after this one ships, and doesn't affect these
  specs.
