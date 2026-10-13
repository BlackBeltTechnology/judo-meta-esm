## Why

The judo-model-cli is moving its model editing onto the same `EsmUtils` functions the
Designer uses (CLI change `add-model-authoring-wizards`, branch
`feature/JNG-6380_cli_guidance`). Today the CLI creates and changes elements with reflective
EMF and skips the Designer's follow-up work (self-Mapping, reverse two-way member, output
Parameter, enum ordinal, purify, claim cleanup). This produced invalid models with dangling
references (rackinspect field report, issues 0009/0013/0014).

Two sweeps of the metamodel, `EsmUtils` and the Designer found the gaps
(`research/esmutils-extension-report.md` plus the findings recorded in `design.md`):
- 66 concrete metaclasses. More than 30 of them can be created only from Designer code: the
  private `Action.run()` bodies of `EsmContextMenuActionProvider`, `Services` (mixed with
  Sirius calls) and the `esm.odesign` tools. That code sets defaults and runs checks EsmUtils
  does not know about, and the CLI cannot call it.
- Some of the Designer's editing goes straight to EMF (`EcoreUtil.delete`, `EList.move`,
  list `add` for "Move to…", `addGeneralization` after an AQL precondition). Even where EMF
  can do the work, the CLI needs one `EsmUtils` helper per action so it gets the same checks
  and follow-up work as the Designer.
- The typed `delete*` functions look only in the element's own resource, so references from
  other resources are left dangling. There is no generic delete for the other element kinds.
- There is no reorder, re-parent, supertype, principal, mapping or operation-parameter helper
  that also does the follow-up work.

## What Changes

All changes are additive. Existing `EsmUtils` functions keep their behaviour, and the Designer
is not changed by this release. All new functions are simple public static helpers directly
on `EsmUtils`, like every other function there. No new classes or value types are added;
where a result type is needed, EMF's own types are used. Invalid arguments throw
`IllegalArgumentException` before the model is changed.

- **Structural editing:**
  - `findReferrers(EObject)` returns EMF `EStructuralFeature.Setting`s, searched across the
    whole ResourceSet.
  - `delete(EObject)` runs the existing typed delete for the element's kind (`deleteClass`,
    `deleteAttribute`, `deleteRelation`, ...), then clears every leftover reference in the
    ResourceSet. It does not refuse; the caller checks `findReferrers` first if it wants to.
  - `move(EObject, int)` (absolute index) and `relocate(EObject, EObject, EReference, int)`
    (new parent plus an explicit containment feature).
- **Wiring with follow-up work:** `addSuperType` / `removeSuperType` on any `Class`, with the
  cycle, duplicate and mapping-compatibility checks. `setPrincipal` (clearing it removes the
  claims, and it refuses a TO that already belongs to another actor). `setMapping` /
  `removeMapping` (always purify). `setInput` / `setOutput` / `addFault` / `removeFault`.
- **Element creators with the Designer's defaults:** `createMappedTransferObject`,
  `createPackage`, `createEnumerationType`, `addEnumerationMember` (`getNextOrdinal`,
  `LITERAL_<n>`), `createPrimitiveType` (`NumericType` precision 9 / scale 0),
  `createMeasure`, `addUnit`, `addDurationUnit`, `addMeasureDefinitionTerm`,
  `createMeasuredType`, `addClaim`, `addMenuItemGroup`, `addMenuItemOperation`,
  `addAnnotation`, `addMimeType`.
- **UI widget creators:** `addGroup`, `addTab`, `addTabBar`, `addStepper`, `addTextField`,
  `addDivider`, `addIcon`, `addPlaceholder`, `addActionGroup`, `addActionButton` (into a
  container or an `ActionGroup`), and `splitContainer`.
- **Naming rule:** new creators name elements with the metamodel's
  `NamedElement.getUniqueName(prefix)`. Widgets are named uniquely across their whole page,
  covering the scope of the EVL rule `WidgetNameIsUniqueInContainer`.
- **Not added (by decision):**
  - Delete refusal, dry runs, change reports and transactions. Rollback and change tracking
    are the caller's job (e.g. not saving after a failure, comparing model versions).
  - A generic `unset` (plain `eUnset` has no follow-up work, and `removeMapping` covers the
    mapping case).
  - Creators for classes that no part of the Designer creates today (sequences,
    StaticData/StaticNavigation, Custom/Password/XML types, Column/FilterReference). Those
    stay plain factory calls.

## Capabilities

### New Capabilities

- `esm-api-structural-editing`: reference lookup, delete without dangling references,
  absolute reorder and re-parenting for any ESM element.
- `esm-api-model-wiring`: supertype, principal, mapping and operation input/output/fault
  wiring, each with the follow-up work and checks the Designer does.
- `esm-api-element-creation`: creators for namespace, type, measure, access-control and menu
  elements, plus the mapped transfer object, matching the Designer's defaults.
- `esm-api-widget-creation`: creators for the basic UI widgets and containers, plus container
  split.

### Modified Capabilities

None. Existing `EsmUtils` requirements (`esm-api-lifecycle`, `esm-api-repair`,
`esm-api-ui-management`, `esm-api-navigation`) are unchanged. The new functions only call
them.

## Impact

- **Code:** `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/EsmUtils.java` only. New
  public static methods in one section at the end of the file. No Sirius or Eclipse UI
  imports.
- **Tests:** one new class, `model-test/.../EsmUtilsExtensionTest.java`, with a shared
  EVL-clean fixture `EsmTestFixture.java`.
- **Consumers:** judo-model-cli (`EsmMutator`) adopts the helpers. The Designer may adopt
  them later in a separate change.
- **APIs:** additive public API in `hu.blackbelt.judo.meta.esm.runtime`. Nothing breaks.
- **Out of scope (Designer issues found during the sweep, not changed here):**
  - The Designer's `JudoDesignerResourceAdapter` purifies a relation after its `target` is
    changed or it is added to a transfer object, and moves a two-way partner. The CLI does
    not get this; a `setRelationTarget` helper can follow in a later change.
  - The diagram tools set a `basis=30` feature that does not exist, and the matching
    `modeltree-page-actions` spec does the same.
  - `OD:7058` creates an `ActorType` without a container.
  - The context-menu enum ordinal (`members.size()`) disagrees with the diagram tools.
  - Typo in `Services.updateOperartionMenuItemOperationName`.
  - Rename cascade and unifying the widget defaults in the Designer.
