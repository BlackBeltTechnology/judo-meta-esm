## Why

The `DataColumn` class currently serves two distinct purposes: displaying a direct attribute (`dataFeature`) and displaying an aggregated relation's attribute (`relationFeature` + `dataFeatureOfRelationFeature`). Validation rules enforce mutual exclusion between these two modes, which is a code smell — the type system should encode this distinction instead. Additionally, several new features added on the current branch (`ActionGroup.isFloatingActionButton`, `ActionGroup.alignment`, `Action.VIRTUAL`) lack property editors in the Sirius designer, making them invisible to modelers.

## What Changes

- **Split `DataColumn` into two concrete Column subclasses:**
  - `DataColumn` — retains `dataFeature` (direct attribute binding), restores `lowerBound=1`
  - `RelationColumn` (new) — owns `relationFeature` and `dataFeatureOfRelationFeature` (aggregated relation binding), both `lowerBound=1`
  - Shared features (`width`, `formatValue`) move up to the abstract `Column` class
  - **BREAKING**: Existing models using `DataColumn` with `relationFeature` must migrate to `RelationColumn`

- **Add missing property editors in esm.odesign:**
  - `RelationColumn` — separate property group for `relationFeature` and `dataFeatureOfRelationFeature`
  - `ActionGroup.isFloatingActionButton` — checkbox property editor
  - `ActionGroup.alignment` — radio property editor with `ActionGroupAlignment` enum values
  - `Action.VIRTUAL` — add to existing `ActionButton::Action` radio candidates

- **Restrict RelationColumn to aggregation/composition only:**
  - Association relations SHALL NOT be allowed on `RelationColumn` because they cause N+1 select problems on the frontend side (each row would trigger a separate query to resolve the association)
  - Only aggregation and composition relations are safe since their data is already loaded with the parent object

- **Update validation rules:**
  - Simplify `DataColumn` validations (mutual exclusion constraint becomes unnecessary)
  - Create `RelationColumn`-specific validations (collection check, aggregation/composition check, display attribute validity)
  - Add EVL constraint `RelationFeatureIsAggregatedOrComposition` to enforce that `RelationColumn.relationFeature` is aggregation or composition (not association)

- **Add creation tools:**
  - `RelationColumn` creation tool in the designer (alongside existing `DataColumn` creation)

## Capabilities

### New Capabilities
- `relation-column-type`: Introduces `RelationColumn` as a new concrete Column subclass for aggregated relation display in tables

### Modified Capabilities
- `esm-ui-model`: Column class hierarchy changes — `DataColumn` narrows to attribute-only, shared features move to abstract `Column`
- `esm-designer-properties`: New property editors for `RelationColumn`, `ActionGroup.isFloatingActionButton`, `ActionGroup.alignment`, and `Action.VIRTUAL`
- `esm-validation-ui`: Split `DataColumn` validations between `DataColumn` and `RelationColumn`, remove mutual exclusion constraint

## Impact

- **esm.ecore** — Restructure Column hierarchy, introduce `RelationColumn`, move `width`/`formatValue` to `Column`
- **esm.genmodel** — Regenerate for new class
- **Validation rules** — Split `dataColumn.evl`, create `relationColumn.evl`
- **esm.odesign** — New property groups, creation tools, tree item mappings for `RelationColumn`
- **EsmUtils.java** — Add `addRelationColumn()` helper method
- **Downstream (tatami, templates)** — Code referencing `DataColumn` with `relationFeature` must handle `RelationColumn` instead
- **Model migration** — Existing `.model` files using `DataColumn` with `relationFeature` need element renaming
