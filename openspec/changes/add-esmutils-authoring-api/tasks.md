# Tasks

## 1. P1 – Foundation and candidates (closes 0017, 0018 for API clients)

- [x] 1.1 Create the package-private `EsmCandidates`, `EsmFieldRules`, `EsmFieldEditor`, `EsmPlacement` and `EsmCreation` skeletons in `hu.blackbelt.judo.meta.esm.runtime`, and the public types `EditResult`, `VirtualFeature`, `PlacementRole`, `CreationRoute` there; verify `mvn -pl model,osgi -am install` passes and `osgi-itest` resolves the bundle
- [x] 1.2 Add total copies of `getOwnerTransferObject` / `getTypedDataMembers` / `get*DataMembers` in the package-private `EsmAuthoringQueries` (no NPE on unbound fields, detached elements or unset relations); the `EsmUtils` originals stay unchanged; verify `runtime/TypedDataMembersTest`: unbound DataField, TransferObjectTable row action, TabularReferenceField row action
- [x] 1.3 Add deterministic (declaration order), total copies of `availableOperationsForTable` / `…Bulk…` / `…TableRow` in `EsmAuthoringQueries`; originals unchanged; verify `runtime/AvailableOperationsTest` (repeat-call order, incomplete row operations)
- [x] 1.4 Add a copy of `getAvailableRelationColumnMembers` in `EsmAuthoringQueries` that excludes relations used by other columns (keeps the column's own); original unchanged; verify `runtime/EsmAuthoringQueriesTest`
- [x] 1.5 Make the conditional-member and confirmation-condition candidates follow the unchanged EVL (`HiddenByIsValid`, `EnabledByIsValid`, `RequiredByIsValid`, `ConfirmationConditionIsValid`); no EVL rule is modified; verify `git diff model/src/main/epsilon` is empty and the parity sweep passes
- [x] 1.6 Implement `FieldRules` lookup (by `(EClass, feature)` with supertype walk) and the dispatcher `getCandidates(EObject, EStructuralFeature)` / `getCandidates(EObject, String)` / `getFeatureValue`; verify the dispatcher unit tests for free-form, unknown-feature and constrained cases
- [x] 1.7 Register candidate rules for the conditional members (`hiddenBy`, `enabledBy`, `requiredBy`, `minValueBy`, `maxValueBy` with type selection) and for `getOperationCandidates(OperationForm)` across every context; verify the 0017 regression test and the operation-context tests
- [x] 1.8 Register `getDataFeatureCandidates` (DataField/DataColumn/DataFilter) and `getRelationFeatureCandidates` (ReferenceField/TabularReferenceField/RelationColumn) with re-bind semantics, plus `RelationColumn.dataFeatureOfRelationFeature`; the old `getAvailable*Members` stay unchanged; verify the re-bind tests
- [x] 1.9 Register structural candidates: superTypes (cycle-free), mapping, operation input/output/fault targets, principal, access target, relation targets, query input/target, storeUnit, unit, titleAttribute, Claim.attribute; javadoc each previously unconstrained rule; verify unit tests per field
- [x] 1.10 Register enum and boolean candidates with context subsets (memberType, operationType, relationKind, all widget enums, DialogSize, ClaimType, unit enums) and expose the existing binding/mappable/primitive/menu/filter-operation/representation/condition/static-access/action-container/namespace functions through the dispatcher; verify a table-driven test against the odesign literal lists
- [x] 1.11 Implement `getCandidateLabel` / `findCandidateByLabel` (unique within a list, FQName on collision); verify the collision test
- [x] 1.12 Add `getCreationRoute(EClass)` and `create(parent, type, containment)` returning empty for feature-bound widgets; verify the 0018 regression test (`create(group, DataField, components)` is empty, model unchanged, route = PLACEMENT)
- [x] 1.13 Add the read-only invariance test (serialise northwind, call all query functions on all elements, compare) and the candidate-vs-EVL parity test over northwind for the P1-covered fields; verify both pass in `model-test`
- [x] 1.14 Add the odesign coverage test with an allow-list of not-yet-migrated pickers; verify it passes with the current allow-list and fails when an unknown inline AQL picker is added
- [x] 1.15 Document the P1 API in `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/AGENTS.md` and `docs/authoring-api.md` (linked from README.adoc); verify the documented calls compile and run in `AuthoringApiDocSnippetTest`

## 2. P2 – Field editing and metadata

- [x] 2.1 Implement `setValue` / `addValue` / `removeValue` with `EditResult` change capture (a temporary adapter, no transactions), candidate and editability validation, and rejection reporting; verify the plain, rejected and read-only scenarios
- [x] 2.2 Implement follow-on setters for memberType (attribute, one-way relation, TO relation) and dataType→binding; verify one test per follow-on rule against the transcribed odesign semantics
- [x] 2.3 Implement virtual features `cardinality`, `aggregation`, `composition`, `featuresAsOptional` (`getVirtualFeatures`, candidates, setters); verify the virtual-feature tests including the TO `0..*` → AGGREGATION case
- [x] 2.4 Implement icon null→"" normalisation (colours stored as given) and the `OperationForm.operation` setter that keeps `TableOperation.operation` in sync; verify with tests
- [x] 2.5 Map many-valued edits (superTypes, faults, claims, mimeTypes, appliedAnnotations, additionalMaskFeatures) to the existing wiring functions; verify the add, duplicate and remove tests
- [x] 2.6 Transcribe the 154 `isEnabledExpression`s and the properties visibility conditions into `FieldRule.editable` / `applicable` + `applicableText`, including inherited-reference read-only handling; verify a table-driven test per rule group
- [x] 2.7 Implement `isFeatureApplicable`, `isFeatureEditable`, `getApplicabilityCondition`, `isUnsettable`, `hasDerivedName`, `isNameFallback`, `getConnectorFeatures`, `getMissingRequiredFeatures`; verify the `esm-api-field-metadata` scenarios
- [x] 2.8 Extend the read-only invariance test to the metadata functions; verify it passes
- [x] 2.9 Document the editing and metadata API in `runtime/AGENTS.md` and `docs/authoring-api.md`; verify the examples compile and run in `AuthoringApiDocSnippetTest`

## 3. P3 – Placement and creation routing

- [x] 3.1 ~~Move `getInheritedOperations` / `getVisibleInheritedOperations` from `Services` into `EsmUtils`~~ Obsolete: both are commented-out dead code in `Services` and unused by the odesign; the ACTION role uses the "Action from transfer object" tool rule instead (design D6)
- [x] 3.2 Implement `getFeatureSource`, `getPlaceableFeatures` (identity-based "already placed"), and `getPlacementRoles` with the canonical per-role rules from design D6; verify the placement scenarios including the shadowed inherited member
- [x] 3.3 Implement `placeFeature` delegating to the existing `add*` creators for every role; verify that each role produces a bound widget with the Designer defaults, and that an illegal role leaves the model unchanged
- [x] 3.4 Add the `addFeaturesToRepresentations(TransferObjectType, Set<PageKind>)` overload; verify that a subset fill equals the full fill per page
- [x] 3.5 Build the creation table and implement `getCreatableTypes` and the full `create` (unique name, ordinal, memberType/relationKind/operationType defaults, entity self-binding), plus the remaining `getCreationRoute` entries; verify a creation test per table row and per route kind
- [x] 3.6 Implement `getRelocationTargets`; verify the `esm-api-structural-editing` scenarios
- [x] 3.7 Document the placement and creation APIs in `runtime/AGENTS.md` and `docs/authoring-api.md`; verify the examples compile and run in `AuthoringApiDocSnippetTest`

## 4. P4 – Designer rewiring

- [ ] 4.1 Expose the new functions in `Services.java` as thin delegates (String-overload `getCandidates`, `setValue`, metadata, placement); verify the designer module builds
- [ ] 4.2 Replace the properties-view inline AQL `candidatesExpression`s with `self.getCandidates('<feature>')` (with `->prepend(null)` where `isUnsettable`); verify the coverage-test allow-list shrinks to the excluded widgets only
- [ ] 4.3 Replace the properties-view edit operations that carry follow-on logic with `self.setValue('<feature>', newValue)`; verify the setter parity tests and a manual Designer smoke check of memberType, cardinality, composition and dataType
- [ ] 4.4 Replace in-scope `isEnabledExpression`s and visibility conditions with `isFeatureEditable` / `isFeatureApplicable`; verify a manual smoke check: inherited attribute read-only, getterExpression shown only when DERIVED
- [ ] 4.5 Replace tree-tool and popup-menu candidate expressions (`views…`/`transferObjectTable…`) with `getPlaceableFeatures` / role filters; verify the tree tools and the context menu offer identical lists on northwind
- [ ] 4.6 Migrate `EsmContextMenuActionProvider` placement dialogs, creation actions (Package, Enumeration, Enum Member, TO for entity) and "Move element…" to the API, and remove the inline filters; verify the `model-explorer-context-actions` scenarios manually and via a headless test where possible
- [ ] 4.7 Delete the empty `Modifier` and `OnBlur` radio descriptions (the odesign `col`/`row` audits stay); verify the coverage test exclusion list shrinks and the properties view opens without them
- [ ] 4.8 Update `openspec`-tracked docs and the README designer section for the new delegation; verify the coverage test allow-list is empty except for documented exclusions

## 5. Integration and release

- [ ] 5.1 Run the full build `./mvnw clean install` including `model-test`, `osgi-itest` and the designer modules; verify a green build
- [ ] 5.2 Run the EVL parity and read-only invariance tests over all P1–P3 covered fields on northwind; verify they pass
- [ ] 5.3 Write release notes listing the new authoring API functions and the Designer picker changes (EVL-valid candidates only, identity-based placement, relation-column dedupe); state that no existing EsmUtils function or EVL rule changed; verify they are included in the release PR

## Workflow follow-up

- Transition the related JIRA ticket(s) (0017, 0018 parents) to IN PROGRESS when task 1.1 starts.
- Release judo-meta-esm; then, in `judo-model-cli`, pin the version and remove ValidSets scope rules, `placeable*`, the fill subset branch, `setDefaultsForTransferObjectType` / `setSelfBindingIfNeeded`, `SchemaDescriber.CONDITIONAL`, `isFallbackName`, and the connector/auto-type tables.
- Archive the change after review; comment the implementation summary on JIRA and transition to DONE.
