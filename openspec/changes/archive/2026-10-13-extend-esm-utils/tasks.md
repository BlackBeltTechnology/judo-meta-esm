Verification command used below: `./mvnw -pl model-test -am verify` (model plus model-test).
Tests go in `model-test/src/test/java/hu/blackbelt/judo/meta/esm/EsmUtilsExtensionTest.java`,
using the shared EVL-clean fixture `EsmTestFixture.java`.

## 1. Baseline

- [x] 1.1 Add the shared fixture `EsmTestFixture`: two resources in one ResourceSet, entities with inheritance, mapped TOs with pages, an actor with a principal and claim, a measure with units, and an enum. Verify it passes EVL with no errors.

## 2. Structural editing (spec esm-api-structural-editing)

- [x] 2.1 Add `EsmUtils.findReferrers(EObject)` returning `List<EStructuralFeature.Setting>`, ResourceSet-scoped, without internal, derived and transient references. Verify the "Find referrers" scenarios.
- [x] 2.2 Add `EsmUtils.delete(EObject)`: typed delete where one exists, then clear leftover references in the ResourceSet. Verify the delete scenarios.
- [x] 2.3 Add `EsmUtils.move(EObject, int)` and `EsmUtils.relocate(EObject, EObject, EReference, int)`. Verify the move scenarios, including xmi:id being kept.

## 3. Model wiring (spec esm-api-model-wiring)

- [x] 3.1 Add `addSuperType` (cycle, duplicate, kind and mapping checks) and `removeSuperType` (purify, design D4). Verify the supertype scenarios.
- [x] 3.2 Add `setPrincipal`, `setMapping` and `removeMapping`. Verify the principal and mapping scenarios.
- [x] 3.3 Add `setInput`, `setOutput`, `addFault` and `removeFault`. Verify the parameter scenarios.

## 4. Element creation (spec esm-api-element-creation)

- [x] 4.1 Add `createPackage`, `createEnumerationType`, `addEnumerationMember` and `createPrimitiveType`. Verify naming, ordinal and NumericType defaults.
- [x] 4.2 Add `createMeasure`, `addUnit`, `addDurationUnit`, `addMeasureDefinitionTerm` and `createMeasuredType` with the OD defaults.
- [x] 4.3 Add `createMappedTransferObject` (design D7) and verify the result passes EVL.
- [x] 4.4 Add `addClaim`, `addMenuItemGroup`, `addMenuItemOperation`, `addAnnotation` and `addMimeType`. Verify the claim and menu scenarios.

## 5. Widget creation (spec esm-api-widget-creation)

- [x] 5.1 Add the widget creators (`addGroup`, `addTabBar`, `addStepper`, `addTab`, `addTextField`, `addDivider`, `addIcon`, `addPlaceholder`, `addActionGroup`, `addActionButton` x2) with page-wide unique names. Verify defaults and naming.
- [x] 5.2 Add `splitContainer(Container, Layout)`. Verify the split scenario.

## 6. Integration

- [x] 6.1 Javadoc on the new public methods.
- [x] 6.2 Run `./mvnw -pl model-test -am verify`; existing `EsmUtilsTest` and validation tests still pass.
