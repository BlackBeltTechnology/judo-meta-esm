## 1. Metamodel restructuring (esm.ecore)

- [x] 1.1 Move `width` and `formatValue` features from `DataColumn` to abstract `Column` class
- [x] 1.2 Remove `relationFeature` and `dataFeatureOfRelationFeature` references from `DataColumn`
- [x] 1.3 Restore `lowerBound=1` on `DataColumn.dataFeature`
- [x] 1.4 Create `RelationColumn` class extending `Column` with `relationFeature` [1..1] and `dataFeatureOfRelationFeature` [1..1]
- [x] 1.5 Add/move operations (`getName`, `getDisplayLabel`, `includesFeature`) to appropriate classes
- [x] 1.6 Update `esm.genmodel` and regenerate EMF code

## 2. Validation rules

- [x] 2.1 Simplify `dataColumn.evl` — remove relation-related constraints and mutual exclusion constraints
- [x] 2.2 Create `relationColumn.evl` with constraints: `RelationFeatureInTableIsValid`, `RelationFeatureInTableReferenceIsValid`, `RelationFeatureIsCollection`, `RelationFeatureIsAggregatedOrComposition` (reject association — N+1 select), `DataFeatureOfRelationFeatureIsValid`, `RelationColumnHasLabel`
- [x] 2.3 Update validation tests for new class hierarchy

## 3. Designer property editors (esm.odesign)

- [x] 3.1 Add `RelationColumn` property group with relation select and display attribute select controls
- [x] 3.2 Add service methods `getAvailableRelationColumnMembers()` and `getAvailableRelationColumnDataFeatures()` for candidate selection
- [x] 3.3 Add `ActionGroup.isFloatingActionButton` checkbox to ActionGroup property group
- [x] 3.4 Add `ActionGroup.alignment` radio to ActionGroup property group (enabled when FAB is true)
- [x] 3.5 Add `ui::Action::VIRTUAL` to `ActionButton::Action` radio candidates

## 4. Designer tree and creation tools

- [x] 4.1 Add `RelationColumn` SubItemMapping in Tabular tree representation
- [x] 4.2 Add `RelationColumn` creation tool (`addRelationColumnFromTransferObject`) for Tabular elements
- [x] 4.3 Update existing column-related preconditions and expressions to handle both `DataColumn` and `RelationColumn`

## 5. Java utilities

- [x] 5.1 Add `addRelationColumn()` helper method to `EsmUtils.java`
- [x] 5.2 Update `copyColumns()` in `EsmUtils.java` to handle `RelationColumn` instances (already works generically via Column)
- [x] 5.3 Update any column-related service methods in the designer services class

## 6. Verification

- [x] 6.1 Run metamodel validation (`mvn clean install` on model module)
- [ ] 6.2 Verify designer loads and property editors display correctly
- [ ] 6.3 Verify column creation tools work for both DataColumn and RelationColumn
