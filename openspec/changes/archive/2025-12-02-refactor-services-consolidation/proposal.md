# Change: Consolidate Repetitive Code in Services.java

## Why
Services.java contains significant code duplication after the AQL-to-services migration. Many methods have identical or near-identical logic patterns that can be consolidated into reusable helper methods. Additionally, some methods may duplicate functionality already available in EsmUtils.

## What Changes
- Analyze every public method in Services.java one by one
- Extract repetitive patterns into private helper methods within Services.java
- Replace duplicated logic with calls to existing helpers
- Identify and eliminate duplicate methods (same functionality with different names)
- Move general ESM model helpers (not Sirius/UI specific) to EsmUtils class
- Move model manipulation methods to EsmUtils, separating Sirius API calls
- Move UI element handler methods to EsmUtils (they use model UI types, not Sirius API)
- Replace Services.java methods with EsmUtils equivalents where they exist
- Keep all current public method signatures intact (no breaking changes)

## Scope

### Phase 1: Initial Consolidations (COMPLETED)
- Extracted `getIconNameForDataType` helper (consolidates 3 setDefaultIcon methods)
- Extracted `getDefaultFilterOperationForDataType` helper
- Extracted `buildLabelWithContainer` helper (consolidates 5 label methods)

### Phase 2: Comprehensive Method Analysis (COMPLETED)
- Removed 6 internal duplicate methods
- Extracted `buildPageName`, `getRelationPropertyOrNA` helpers
- ~180+ lines reduced

### Phase 3: Move Model Query Methods to EsmUtils (COMPLETED)
- Moved 12 methods: `getApplicableAnnotations`, `getAllInstancesOf`, `getNamedMetaClasses`, `getUniqueName` (3), `isUniqueName`, `isUniqueNameInClass`, `getNextOrdinal`, `isReferred` (3)
- ~150 lines of logic moved to EsmUtils

### Phase 4: Move Model Manipulation Methods to EsmUtils (COMPLETED)

**Methods Moved to EsmUtils (22 methods):**

| # | Method | Status |
|---|--------|--------|
| 1 | `createAccess(ActorType, TransferObjectType)` | Moved |
| 2 | `deleteAccess(Access)` | Moved |
| 3 | `createActor(Namespace)` | Split - model in EsmUtils, Sirius in Services |
| 4 | `createEntity(Namespace)` | Split - model in EsmUtils, Sirius in Services |
| 5 | `createTransferObject(Namespace)` | Split - model in EsmUtils, Sirius in Services |
| 6 | `createAttribute(TransferObjectType)` | Moved |
| 7 | `createQuery(TransferObjectType)` | Moved |
| 8 | `createComplexQuery(TransferObjectType)` | Moved |
| 9 | `createOneWayRelation(Class, Class)` | Moved |
| 10 | `createTwoWayRelation(Class, Class)` | Moved |
| 11 | `createOperation(TransferObjectType, Class)` | Moved |
| 12 | `setNamespace(NamespaceElement, Namespace)` | Moved |
| 13 | `deleteOperation(Operation)` | Moved |
| 14 | `deleteAttribute(DataFeature)` | Moved |
| 15 | `deleteRelation(RelationFeature)` | Moved |
| 16 | `deleteUnit(Unit)` | Moved |
| 17 | `deleteMeasure(Measure)` | Moved |
| 18 | `fixAttributeProperties(DataMember)` | Moved |
| 19 | `purifyAttribute(DataFeature)` | Moved |
| 20 | `fixRelationProperties(RelationFeature)` | Moved |
| 21 | `purifyRelation(RelationFeature)` | Moved |
| 22 | `purifyTransferObject(TransferObjectType)` | Moved |

---

### Phase 5: Move UI Element Handler Methods to EsmUtils (COMPLETED)

UI element methods use model types from `hu.blackbelt.judo.meta.esm.ui.*` package (DataField, DataColumn, TabularReferenceField, etc.). These are **model types**, not Sirius API types. They should be moved to EsmUtils.

**Sirius API packages** (methods using these stay in Services.java):
- `org.eclipse.sirius.business.api.*`
- `org.eclipse.sirius.diagram.*`
- `org.eclipse.sirius.ui.*`
- `org.eclipse.sirius.viewpoint.*`

**ESM UI model packages** (methods using only these can move to EsmUtils):
- `hu.blackbelt.judo.meta.esm.ui.*`

#### Batch 5.1: UI Factory Methods (15 methods) - COMPLETED

| # | Method | Status |
|---|--------|--------|
| 1 | `addDataField(Container, DataFeatureReference)` | ✅ Moved |
| 2 | `addDataColumn(Tabular, DataFeatureReference)` | ✅ Moved |
| 3 | `addDataFilter(Tabular, DataFeatureReference)` | ✅ Moved |
| 4 | `addTabularReferenceField(Container, RelationFeatureReference)` | ✅ Moved |
| 5 | `addOperationForm(Container, OperationReference)` | ✅ Moved |
| 6 | `addOperationFormToActionGroup(ActionGroup, OperationReference)` | ✅ Moved |
| 7 | `operationToTableOperation(OperationReference, boolean)` | ✅ Moved |
| 8 | `addOperationFormToTableActions(Tabular, OperationReference, boolean)` | ✅ Moved |
| 9 | `addOperationFormToTableRowActions(Tabular, OperationReference)` | ✅ Moved |
| 10 | `setDefaultIcon(DataField)` | ✅ Moved |
| 11 | `setDefaultIcon(DataColumn)` | ✅ Moved |
| 12 | `setDefaultIcon(DataFilter)` | ✅ Moved |
| 13 | `setDefaultFilterOperationType(DataFilter)` | ✅ Moved |
| 14 | `copyColumns(Tabular)` | ✅ Moved |
| 15 | `copyFilters(Tabular)` | ✅ Moved |

#### Batch 5.2: Binding Methods (6 methods) - COMPLETED

| # | Method | Status |
|---|--------|--------|
| 1 | `hasAttributeBinding(TransferObjectType, DataFeature)` | ✅ Moved |
| 2 | `createAttributeBinding(TransferObjectType, DataFeature)` | ✅ Moved |
| 3 | `hasRelationBinding(TransferObjectType, RelationFeature)` | ✅ Moved |
| 4 | `createRelationBinding(TransferObjectType, RelationFeature)` | ✅ Moved |
| 5 | `hasOperationBinding(TransferObjectType, Operation)` | ✅ Moved |
| 6 | `createOperationBinding(TransferObjectType, Operation)` | ✅ Moved |

#### Batch 5.3: Query/Selection Methods (36 methods) - COMPLETED

| # | Method | Status |
|---|--------|--------|
| 1 | `getMissingElementsFromView(TransferObjectType)` | ✅ Moved |
| 2 | `getMissingElementsFromForm(TransferObjectType)` | ✅ Moved |
| 3 | `getTransferObjectTypeAttributes(TransferObjectType)` | ✅ Moved |
| 4 | `getTabularSelectableAttributes(Tabular)` | ✅ Moved |
| 5 | `getTransferObjectViewSelectableAttributes(TransferObjectView)` | ✅ Moved |
| 6 | `getFilterOperationTypeCaption(FilterOperationType)` | ✅ Moved |
| 7 | `getFilterOperationCandidates(DataFilter)` | ✅ Moved |
| 8 | `getCompatibleTransferObjects(TransferObjectType)` | ✅ Moved |
| 9 | `getAccessibleTransferObjects(ActorType)` | ✅ Moved |
| 10 | `getAccessibleTransferObjects(TransferObjectType, UniqueEList)` | ✅ Moved |
| 11 | `getOwnerTransferObject(VisualElement)` | ✅ Moved |
| 12 | `getTypedDataMembers(VisualElement, Class<DataType>)` | ✅ Moved |
| 13 | `getBooleanDataMembers(VisualElement)` | ✅ Moved |
| 14 | `getNumericDataMembers(VisualElement)` | ✅ Moved |
| 15 | `getDateDataMembers(VisualElement)` | ✅ Moved |
| 16 | `getTimestampDataMembers(VisualElement)` | ✅ Moved |
| 17 | `getTimeDataMembers(VisualElement)` | ✅ Moved |
| 18 | `getHiddenBy(VisualElement)` | ✅ Moved |
| 19 | `getEnabledBy(VisualElement)` | ✅ Moved |
| 20 | `getAvailableDataFieldMembers(DataField)` | ✅ Moved |
| 21 | `getAvailableTabularReferenceFieldMembers(TabularReferenceField)` | ✅ Moved |
| 22 | `getAvailableOperationFormMembers(OperationForm)` | ✅ Moved |
| 23 | `getAvaliableActionContainers(PerformableAction)` | ✅ Moved |
| 24 | `getAvaliableStaticCreateAccess(ReferenceTypedElement)` | ✅ Moved |
| 25 | `getSelectableMenuItemGroups(MenuItem)` | ✅ Moved |
| 26 | `getSelectableOutputNavigationAccesses(OperationForm)` | ✅ Moved |
| 27 | `getSelectableMenuItemOperationAccesses(MenuItemOperation)` | ✅ Moved |
| 28 | `getSelectableMenuItemOperationTransferObjects(MenuItemOperation)` | ✅ Moved |
| 29 | `getSelectableMenuItemOperations(MenuItemOperation)` | ✅ Moved |
| 30 | `availableOperationsForTable(Tabular)` | ✅ Moved |
| 31 | `availableBulkOperationsForTable(Tabular)` | ✅ Moved |
| 32 | `availableOperationsForTableRow(Tabular)` | ✅ Moved |
| 33 | `getAvailableConditionAttributes(OperationForm)` | ✅ Moved |
| 34 | `getRepresentationTypes(TabularReferenceField)` | ✅ Moved |
| 35 | `getRepresentationTypes(TransferObjectTable)` | ✅ Moved |
| 36 | `isOperationBulk(OperationForm)` | ✅ Moved |

#### Batch 5.4: Copy/Fix UI Reference Methods (7 methods) - COMPLETED

| # | Method | Status |
|---|--------|--------|
| 1 | `copyContainers(List, Container)` | ✅ Moved |
| 2 | `copyContainer(Container, Container)` | ✅ Moved |
| 3 | `getDataFeatureReferenceForType(TransferObjectType, DataFeature)` | ✅ Moved |
| 4 | `getRelationFeatureReferenceForType(TransferObjectType, RelationFeature)` | ✅ Moved |
| 5 | `fixTabularColumns(Tabular, TransferObjectType)` | ✅ Moved |
| 6 | `fixTabularFilters(Tabular, TransferObjectType)` | ✅ Moved |
| 7 | `fixReferences(Component, TransferObjectType)` | ✅ Moved |

#### Batch 5.5: Orchestration Methods (8 methods) - COMPLETED

| # | Method | Status |
|---|--------|--------|
| 1 | `deleteReference(ClassReference)` | ✅ Moved |
| 2 | `deleteClass(Class)` | ✅ Moved |
| 3 | `deletePackage(Package)` | ✅ Moved |
| 4 | `addTransferObjectType(EntityType, Namespace)` | Keep in Services - calls Sirius updateRepresentations |
| 5 | `replaceOneWayRelation(OneWayRelationMember)` | ✅ Moved |
| 6 | `replaceTwoWayRelation(TwoWayRelationMember)` | ✅ Moved |
| 7 | `setEntityAbstract(EntityType, Boolean)` | ✅ Moved |
| 8 | `addFeaturesToRepresentations(TransferObjectType)` | ✅ Moved |

#### Batch 5.6: Helper Methods to Move (7 methods) - COMPLETED

| # | Method | Status |
|---|--------|--------|
| 1 | `getIconNameForDataType(DataType)` | Keep in Services - private helper only used internally |
| 2 | `getDefaultFilterOperationForDataType(DataType)` | Keep in Services - private helper only used internally |
| 3 | `getEntityType(Class)` | ✅ Moved |
| 4 | `isEntityAssignable(Class, Class)` | ✅ Moved |
| 5 | `collectAllDescendants(MenuItem, List)` | ✅ Moved |
| 6 | `getAllDescendantsGroup(MenuItem)` | ✅ Moved |
| 7 | `updateOperartionMenuItemOperationName(MenuItemOperation, Operation)` | ✅ Moved

---

## Methods to KEEP in Services.java (Sirius API Only)

Only methods that use Sirius API directly should remain in Services.java:

| # | Method | Sirius API Usage |
|---|--------|------------------|
| 1 | `showMessageDialog(EObject, String)` | Uses `MessageDialog` (Eclipse/SWT) |
| 2 | `showConfirmDialog(EObject, String)` | Uses `MessageDialog` (Eclipse/SWT) |
| 3 | `buildListeners(Resource)` | Adds `JudoDesignerResourceAdapter` |
| 4 | `removeListeners(Resource)` | Removes adapter |
| 5 | `checkLoaded(EObject)` | Checks resource loaded state |
| 6 | `navigateToActorMenu(ActorType)` | Uses `DialectManager`, `DialectUIManager` |
| 7 | `navigateToClassTree(EObject)` | Uses `DialectUIManager` |
| 8 | `navigateToViewTree(EObject)` | Uses `DialectUIManager` |
| 9 | `navigateToFormTree(EObject)` | Uses `DialectUIManager` |
| 10 | `navigateToTableTree(EObject)` | Uses `DialectUIManager` |
| 11 | `navigateToTree(EObject, String, String)` | Uses `DialectUIManager` |
| 12 | `updateRepresentation(EObject, String, String)` | Uses `DialectManager`, `SessionManager` |
| 13 | `findRepresentationDescription(Session, String)` | Uses Sirius `Session`, `Viewpoint` |
| 14 | `updateRepresentations(TransferObjectType)` | Calls `updateRepresentation` (Sirius) |
| 15 | `createActor(Namespace)` | Model + `DialectManager.createRepresentation` |
| 16 | `createEntity(Namespace)` | Model + `updateRepresentations` (Sirius) |
| 17 | `createTransferObject(Namespace)` | Model + `updateRepresentations` (Sirius) |
| 18 | `getActiveDiagram()` | Uses `DDiagramEditor`, `EclipseUIUtil` |
| 19 | `activateAllFilters(EObject)` | Uses `DDiagram` |
| 20 | `getDiagramElementName(EObject, Object)` | Uses `DDiagramElement` |
| 21 | `deleteDiagram(DSemanticDiagram)` | Deletes Sirius diagram |
| 22 | `getModel(EObject)` | Simple util, can stay |
| 23 | `print(EObject, Object)` | Debug method |

---

## Summary of Decision Criteria

Methods should be **moved to EsmUtils** when they:
1. Operate on ESM model elements (including UI model types like DataField, DataColumn)
2. Use only EMF/Ecore APIs and ESM model types
3. Do not call Sirius-specific APIs (DialectManager, SessionManager, DDiagram, etc.)
4. Do not use Eclipse SWT/JFace dialogs

Methods should be **kept in Services.java** when they:
1. Use Sirius API (org.eclipse.sirius.*)
2. Use Eclipse SWT/JFace for dialogs
3. Manage Sirius representations, sessions, or diagrams
4. Are thin wrappers that call EsmUtils + Sirius operations

## Impact
- Affected code: `designer/src/main/java/hu/blackbelt/judo/meta/esm/designer/Services.java`
- Affected code: `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/EsmUtils.java`
- No spec changes required (internal refactoring only)
- No breaking changes to public API
- Model and UI manipulation logic becomes reusable outside Sirius designer

## Approach
1. Work through each method batch by batch
2. For pure model/UI methods: move entire implementation to EsmUtils
3. For mixed methods: extract model logic to EsmUtils, keep Sirius calls in Services.java
4. Services.java methods become thin wrappers: checkLoaded() -> EsmUtils call -> optional Sirius calls
5. Run build and tests after each batch

---

## Summary - All Phases Complete

All phases of the Services.java consolidation have been completed:

- **Phase 1**: Initial consolidations (helpers extracted)
- **Phase 2**: Comprehensive analysis (duplicates removed)
- **Phase 3**: Model query methods moved to EsmUtils (12 methods)
- **Phase 4**: Model manipulation methods moved to EsmUtils (22 methods)
- **Phase 5**: UI element handler methods moved to EsmUtils (all batches complete)

**Total lines of logic moved to EsmUtils: ~500+ lines**

Services.java now contains only:
- Thin wrapper methods that call `checkLoaded()` then delegate to EsmUtils
- Sirius-specific methods that interact with Eclipse/Sirius APIs
- Private helpers used only internally by Services.java
