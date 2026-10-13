# EsmUtils extension: what the CLI needs from `judo-meta-esm`

Research for the `extend-esm-utils` change. Requested by the judo-model-cli change
`add-model-authoring-wizards` (runtime/judo-model-cli, branch `feature/JNG-6380_cli_guidance`).
Research only: no code, no spec yet.

## 1. Context and constraints

The CLI's model edits are being rebuilt so that every edit uses the same `EsmUtils`
functions the Designer uses. Today the CLI creates and changes elements with reflective
EMF (`EsmMutations.handleCreate`), which skips the Designer's cascades (self-Mapping,
reverse two-way member, output Parameter, enum ordinal, …) and produced the broken models
seen in the rackinspect field report.

Agreed architecture (judo-model-cli `DECISIONS.md` [50]):

```mermaid
flowchart TB
  CLI["<b>judo-model-cli</b><br/>flat + GraphQL parsers → MutationRequest<br/>EsmMutator → EsmUtils · ChangeRecorder transaction"]
  ESM["<b>judo-meta-esm</b><br/>metamodel + EsmUtils (+ new functions from this change)"]
  SIB["judo-meta-psm / asm / rdbms / ui"]
  API["<b>judo-cli-api</b><br/>FqnResolver · ModelValidator (unchanged)"]
  CLI --> ESM & SIB & API
  ESM & SIB --> API
```

- **`judo-meta-esm` = metamodel + `EsmUtils`**, the reusable functions shared by the
  Designer and the CLI. This change adds functions to `EsmUtils`. It adds **no CLI code**.
- **`judo-model-cli`** owns the CLI mutation layer (`EsmMutator`, rollback via EMF
  `ChangeRecorder`). `judo-cli-api` is unchanged.

Rules for this change:

1. **Additive only.** Existing `EsmUtils` functions keep their behaviour. The Designer is
   not changed by this release (it MAY adopt the new functions later).
2. **Designer preconditions are intentional, not bugs** (section 6). They stay.
3. **No Sirius / Designer dependencies** in the new functions. Representation updates
   (`Services.updateRepresentation`, diagrams) stay in the Designer.
4. **Match the Designer's current behaviour** where it already exists, so a CLI-made
   element equals a Designer-made one.

## 2. Sources

| Code | File |
|---|---|
| `EU` | `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/EsmUtils.java` (≈7,800 lines; 331 public static methods: 73 mutators, 258 getters) |
| `CM` | `designer/src/main/java/hu/blackbelt/judo/meta/esm/designer/EsmContextMenuActionProvider.java` (Model Explorer context menu) |
| `SV` | `designer/src/main/java/hu/blackbelt/judo/meta/esm/designer/Services.java` |
| `OD` | `designer/description/esm.odesign` (Sirius diagram tools) |
| `ECORE` | `model/model/esm.ecore` (+ generated factories `NamespaceFactory`, `TypeFactory`, `StructureFactory`, `OperationFactory`, `AccesspointFactory`, `UiFactory`, `MeasureFactory` in `src-gen`) |

Full background research lives in the CLI repo under
`openspec/changes/add-model-authoring-wizards/research/`: `esmutils-mutators.md`
(every EsmUtils mutator), `sweep-designer.md` (59 mutating context-menu actions: 38 via
EsmUtils, 24 Designer-only), `sweep-model.md` (no model-module Java outside EsmUtils
mutates the model; 20 mutating ecore EOperations), `esmutils-gaps.md`.

## 3. Already covered: the CLI calls these as they are

`createEntity`, `createTransferObject`, `createAttribute`, `createQuery`,
`createOneWayRelation`, `createComplexQuery`, `createTwoWayRelation`, `createOperation`,
`createActor`, `createAccess`, `create{Attribute,Relation,Operation}Binding`,
`addView/addForm/addTable/addAllPages`, `fixTransferUi`,
`addDataField/addDataColumn/addRelationColumn/addDataFilter/addTabularReferenceField`,
`addOperationForm*`, `operationToTableOperation`, `addFeaturesToRepresentations`,
`removeEmptyPages`, `sortClassFeatures`, `setEntityAbstract`, `setNamespace`,
`delete{Operation,Attribute,Relation,Access,Unit,Measure,Class,Reference,Package}`,
`purify*`, `fix*Properties`, `overrideOperation`, `replace{OneWay,TwoWay}Relation`,
`update*Color`, `updateOperationMenuItemOperationName`, `getNextOrdinal` (EU:3126),
`getUniqueName` (EU:3021), `getAllComponents` (EU:7546).

Generated esm.ecore EOperations the new functions should build on (not duplicate):
`Class.addGeneralization`, `TransferObjectType.setMappedEntity`,
`Operation.setInputType/setOutputType`, `moveUp/moveDown` (±1, 7 element kinds),
`NamedElement.getUniqueName(prefix)`. `TransferObjectType.actorType` and
`ActorType.principal` are eOpposites.

## 4. Proposed additions

Signatures are proposals in EsmUtils' existing style (`createX(ns)`, `addX(owner, …)`,
return the created/changed element).

### 4.1 Structure (highest value)

| Id | Proposed function | Why / behaviour |
|---|---|---|
| G3.3, G3.4, N8, N9 | `List<EObject> findReferrers(EObject e)` and `boolean delete(EObject e, boolean cascade)` | Generic delete for **any** element (today only operation, attribute, relation, access, unit, measure, class, reference, package have one). `cascade=false`: refuse when inbound non-containment references exist, return them. `cascade=true`: unset/remove every inbound reference, then remove; reuse the existing typed `delete*` where one exists. Root cause of rackinspect field-report issues 0009/0013/0014 (dangling references after delete). `SV:2288 getInverseReferences` is private and Designer-only; the new `findReferrers` is the model-level version (EMF `UsageCrossReferencer` over the ResourceSet). Covers Annotation delete (N9, today raw `EcoreUtil.delete`). |
| G3.1, N5 | `void move(EObject e, int index)` | Absolute reorder inside the containing list (`EList.move`), keeps xmi:id and references. Today only ±1 `moveUp/moveDown` EOperations. |
| G3.2 | `void relocate(EObject e, EObject newParent, int index)` | Change parent. Checks that `newParent` has a containment feature that accepts `e`'s EClass, and that `newParent` is not inside `e` (cycle). Keeps xmi:id and inbound references. |
| G3.5 | `void unset(EObject e, EStructuralFeature f)` | `eUnset` plus the matching cleanup: e.g. clearing a TO's `mapping` runs `purifyTransferObject`. Plain features with no dependent cleanup need no special case. Note: in JUDO null (unset) and empty string are different; `unset` means eUnset. |
| N2 | `void splitContainer(Container c, Layout direction)` | Same behaviour as CM:2994/3028: move existing components into a new first Group (`Top`/`Left`, `stretch=BOTH`), add an empty second Group (`Bottom`/`Right`), set the container layout. Today duplicated in CM and OD. |

### 4.2 Wiring

| Id | Proposed function | Builds on / behaviour |
|---|---|---|
| G2.1 | `Generalization addSuperType(EntityType sub, EntityType sup)` | `addGeneralization` + reject cycles and self-inheritance. |
| G2.2 | `void setPrincipal(ActorType a, TransferObjectType to)` | eOpposite set; reject when existing Claims refer to attributes not on the new principal. |
| G2.3 | `void setMapping(TransferObjectType to, EntityType e)`, `void removeMapping(TransferObjectType to)` | `setMappedEntity` + `purifyTransferObject`, so members stay consistent with the new target. |
| G2.4 | `setInput / setOutput(Operation op, TransferObjectType to)`, `addFault / removeFault(Operation op, TransferObjectType to)` | `setInputType/setOutputType` + the parameter objects and `InheritedOperationReference` the creators make today. |
| G2.5 | Setters only where a flag needs follow-up work: e.g. `setCustomImplementation(op, boolean)` if generating/removing the implementation reference is needed; `requiredBy` re-linking. | Flags with no dependent work (`confirmation`, `postCallAccessNavigation`, `identifier`, relation `lower`, CRUD flags) need **no** function: a typed EMF set is the same as the property panel. See open question Q1. |

### 4.3 Creators with Designer setup

| Id | Proposed function | Designer behaviour to match |
|---|---|---|
| G1.10 | `TransferObjectType createMappedTransferObject(Namespace ns, EntityType e)` | Model part of `SV:634 addTransferObjectType`: `createTransferObject(ns)`, name `getUniqueName(e.getName())`, `Mapping` with `target=e`, `createAttributeBinding` for every `e.getAllAttributes()`, `fixTransferUi`. **Without** the Sirius `updateRepresentation` calls (they stay in the Designer, which would call the new function then update representations). |
| G1.8 | UI widget creators (section 5) | Unique name per container + the label/icon/basis defaults below. |
| G1.1 | `Package createPackage(Namespace parent)` | CM:849: `NamespaceFactory.createPackage`, unique name `package` (CM:878 `hasElementWithName`), add to `parent.elements`. |
| G1.3 | `EnumerationType createEnumerationType(Namespace ns)` | CM:933: unique name `enumeration`, no other defaults. |
| G1.6 | `Claim addClaim(ActorType a, ClaimType t, DataMember attr)` | Validate that `attr` belongs to the actor's principal TO. |
| G1.7 | `MenuItemGroup addMenuItemGroup(EObject owner)`, `MenuItemOperation addMenuItemOperation(EObject owner, Operation op)` | Today only `MenuItemAccess` (via `createAccess`). `MenuItemOperation.targetOperation` is the ecore feature name. |

### 4.4 Thin creators (optional, see Q1)

No Designer setup beyond factory + unique name + attach. Candidates only if the rule
"the CLI calls EsmUtils only" is kept strictly:

| Id | Elements |
|---|---|
| G1.2 | `StringType`, `NumericType`, `BooleanType`, `DateType`, `TimeType`, `TimestampType`, `BinaryType`, `PasswordType`, `XMLType`, `CustomType` (one `createPrimitiveType(ns, EClass)`) |
| G1.5 | `Measure`, `Unit`, `DurationUnit`, `MeasuredType` |
| G1.9 | `StaticData`, `StaticNavigation`, `NamespaceSequence`, `EntitySequence`, `InvariantConstraint`, `Annotation` |

## 5. UI widget creators (G1.8), verified

All nine classes exist in `esm.ecore` (`ui` package) and none is abstract:

| Class | ECORE line | Extends |
|---|---|---|
| `Group` | 631 | `Container`, `Component` |
| `TextField` | 977 | `Widget` |
| `ActionButton` | 980 | `Widget`, `PerformableAction` |
| `Divider` | 989 | `Widget` |
| `Placeholder` | 990 | `Widget` |
| `Icon` | 991 | `Widget` |
| `TabBar` | 992 | `SwitchView` |
| `Stepper` | 993 | `SwitchView` |
| `ActionGroup` | 1042 | `Widget`, `PerformableAction` |

Designer defaults, from both entry points:

| Class | Context menu (CM) | Diagram tool (OD) | Difference |
|---|---|---|---|
| `TextField` | CM:2607 name `text…`, `label=name` | OD:10495 name `getUniqueName()`, `label=name` | name scheme |
| `Divider` | CM:2627 name `divider…` | OD:10527 name `getUniqueName()` | name scheme |
| `Icon` | CM:2646 name `icon…`, `iconName="texture"` | OD:10554 same + `iconName "texture"` | name scheme |
| `Placeholder` | CM:2664 name `placeholder…` | OD:10586 name `getUniqueName()` | name scheme |
| `ActionGroup` | CM:2683 name `actionGroup…`, `label=name`, `iconName="chevron-down"` | OD:10613 same values | name scheme |
| `ActionButton` | CM:2704 name `actionButton…`, `label=name`; CM:2724 also into an ActionGroup's `actions` | OD:10650 name, `label=name` | name scheme |
| `Group` (in container) | CM:2934 name `group…` | OD:10688 name, **`basis=30`** | **basis** |
| `Group` (tab of SwitchView) | CM:2950 name `group…` into `tabs` | OD:10709 name, **`label=name.toUpperFirst()`, `basis=30`** | **label, basis** |
| `TabBar` | CM:2976 name `tabs…` | OD:10747 name, **`basis=30`** | **basis** |
| `Stepper` | none (OD only) | OD:10779 name, **`basis=30`** | only in OD |

Name schemes: CM uses `getUniqueComponentName(container, base)` (CM:3193, private:
`base`, `base1`, `base2`, … unique among the container's components). OD uses the
metamodel's `getUniqueName()`. Both produce unique names; the bases differ.

Proposed functions (one per class, container-scoped):
`addGroup(Container)`, `addTab(SwitchView)` (Group into `tabs`), `addTabBar(Container)`,
`addStepper(Container)`, `addTextField(Container)`, `addDivider(Container)`,
`addIcon(Container)`, `addPlaceholder(Container)`, `addActionGroup(Container)`,
`addActionButton(Container)`, `addActionButton(ActionGroup)`.
Each: factory → unique name → defaults → attach → return. Which defaults (CM or OD,
e.g. `basis=30`) is open question Q2; the existing Designer entry points are not changed
by this release.

## 6. Designer preconditions: intentional, not changed

These are how EsmUtils is called from the Designer. The Designer always satisfies them,
so the functions do not check. They are **not bugs and are not changed**; the CLI's
`EsmMutator` satisfies them before calling, as the Designer does.

| Id | EsmUtils behaviour | How the Designer (and CLI) calls it |
|---|---|---|
| G4.1 | `addFeaturesToRepresentations` expects view/form/table to exist | pages created first (`addAllPages`) |
| G4.2 | `fixTabularColumns` expects no `RelationColumn` | called only where none is present |
| G4.3 | `fixReferences` does not re-link `requiredBy` | caller re-links it when it changed it |
| G4.4 | creators set `customImplementation=false` | set later by the property panel / a following step |

## 7. Out of scope (would change existing Designer behaviour)

Each needs its own decision; not part of this additive release.

| Id | Item | Why out |
|---|---|---|
| G1.4 | Enum member ordinal: CM:1577 sets `members.size()` (0-based); `getNextOrdinal` (EU:3126) returns the first unused positive (1-based) | aligning either side changes existing behaviour. The CLI can call `getNextOrdinal` today without a new function. |
| N1 | `rename` with page/reference cascade (today OD `editLabel` is a raw set) | changes rename behaviour |
| N4 | retarget relation/mapping/supertype with purify (12 OD reconnect tools do raw `SetValue(target)`) | changes reconnect behaviour; `setMapping`/`addSuperType` (4.2) cover the CLI's needs additively |
| N6 | unify CM vs OD widget defaults | changes Designer output (section 5) |
| N7 | OD/CM OperationForm sets `operation` as a name string (CM:2914), ignoring `addOperationFormToActionGroup` | changes Designer output |
| N3 | paste class/member | no CLI command uses it |

## 8. Suggested delivery order

1. **Structure**: `findReferrers`, `delete(e, cascade)`, `move`, `relocate`, `unset`, `splitContainer`.
2. **`createMappedTransferObject`** and the **UI widget creators** (section 5).
3. **Wiring**: `addSuperType`, `setPrincipal`, `setMapping`/`removeMapping`, `setInput`/`setOutput`/`addFault`/`removeFault`.
4. **Creators with setup**: `createPackage`, `createEnumerationType`, `addClaim`, menu items.
5. (If Q1 = strict) thin creators.

Each function: unit tests in `model-test` against a small fixture model, including
"result equals what the Designer entry point produces" where one exists.

## 9. Open questions

| # | Question | Options |
|---|---|---|
| Q1 | Strictness of "CLI calls EsmUtils only" | (a) strict: add thin creators (4.4) and plain flag setters; (b) pragmatic: CLI uses the generated factory for no-setup elements and typed `eSet` for plain flags; EsmUtils gets only functions with real logic. (b) keeps EsmUtils smaller. |
| Q2 | Widget defaults for the new creators | (a) context-menu values (no `basis`); (b) diagram-tool values (`basis=30`, tab label `toUpperFirst`); (c) parameter. |
| Q3 | `delete(e, cascade=true)` on required references | remove the referrer, unset the reference (leaving it invalid for validation to report), or refuse? |
| Q4 | Designer adoption | Should the Designer switch to the new functions (delete, split, mapped TO) in a later change, removing its duplicated code? |
| Q5 | Name base for unique names | keep CM bases (`group`, `tabs`, `text`, …) or the metamodel's `getUniqueName()` default |
