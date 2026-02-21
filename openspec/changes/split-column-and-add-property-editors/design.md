## Context

The ESM metamodel's `DataColumn` class currently serves two purposes: binding a table column to a direct attribute (`dataFeature`) or to an aggregated relation's display attribute (`relationFeature` + `dataFeatureOfRelationFeature`). Validation rules enforce mutual exclusion between these two modes. Additionally, several new features on the current branch (ActionGroup FAB/alignment, Action VIRTUAL) lack designer property editors.

The abstract `Column` class hierarchy is:
```
Column (abstract) ── VisualElement, AbstractColumnReference
└── DataColumn (concrete)
    ├── dataFeature: DataFeatureReference
    ├── relationFeature: RelationFeatureReference
    ├── dataFeatureOfRelationFeature: DataFeatureReference
    ├── width: String
    └── formatValue: boolean (default: true)
```

`Column` is owned by `Tabular.columns [0..*]` (containment). `Tabular` is implemented by `TransferObjectTable` and `TabularReferenceField`.

## Goals / Non-Goals

**Goals:**
- Split `DataColumn` into `DataColumn` (attribute-only) and `RelationColumn` (aggregated relation) to enforce correct usage through the type system
- Move shared features (`width`, `formatValue`) to the abstract `Column` class
- Add missing property editors for `ActionGroup.isFloatingActionButton`, `ActionGroup.alignment`, and `Action.VIRTUAL`
- Add property editors for `RelationColumn` features
- Split validation rules to match the new class hierarchy

**Non-Goals:**
- Changing downstream consumers (tatami, templates) — those are separate repositories
- Migrating existing `.model` files — migration is documented but executed separately
- Adding new UI capabilities beyond what the metamodel already supports

## Decisions

### 1. Column hierarchy restructuring

**Decision:** Keep `DataColumn` name for attribute columns, introduce `RelationColumn` as sibling.

**Rationale:** `DataColumn` is referenced extensively in downstream code (tatami transformations, templates, tests). Keeping the name avoids a massive rename. The new `RelationColumn` is the only addition.

**Alternative considered:** Rename `DataColumn` → `AttributeColumn`. Rejected due to high blast radius across multiple repositories.

**Resulting hierarchy:**
```
Column (abstract)
├── visible, sort, sortPrecedence     (existing, stay)
├── width: String                     (moved up from DataColumn)
├── formatValue: boolean              (moved up from DataColumn)
├── getDisplayLabel(), getName(), includesFeature()  (abstract)
│
├── DataColumn (concrete)
│   └── dataFeature: DataFeatureReference  [1..1]  (restored lowerBound)
│
└── RelationColumn (concrete, NEW)
    ├── relationFeature: RelationFeatureReference  [1..1]
    └── dataFeatureOfRelationFeature: DataFeatureReference  [1..1]
```

### 2. Feature multiplicity changes

**Decision:** Restore `lowerBound=1` on `DataColumn.dataFeature`. Set `lowerBound=1` on both `RelationColumn` references.

**Rationale:** With the split, each class only serves one purpose. The feature is always required within its context. The current `lowerBound=0` was only needed to allow the mutual exclusion pattern.

### 3. Operations split

**Decision:** Move abstract operation declarations to `Column`, implement in each subclass.

| Operation | DataColumn impl | RelationColumn impl |
|-----------|----------------|-------------------|
| `getName()` | `dataFeature.getMember().name` | `relationFeature.getMember().name` |
| `getDisplayLabel()` | Based on dataFeature label | Based on relationFeature label |
| `includesFeature(Element)` | Checks dataFeature | Checks relationFeature |

### 4. Property editor layout

**Decision:** Separate property groups per column type.

| Group | domainClass | Controls |
|-------|------------|----------|
| `Column::DataColumn` (existing) | `ui::DataColumn` | Attribute label, width, formatValue, sort |
| `Column::RelationColumn` (new) | `ui::RelationColumn` | Relation select, display attribute select, width, formatValue, sort |

The `RelationColumn` group needs:
- **Relation** — `SelectDescription` with `getAvailableRelationColumnMembers()` (new service method, filters to aggregated collections)
- **Display Attribute** — `SelectDescription` with `getAvailableRelationColumnDataFeatures()` (new service method, returns attributes of the relation target), enabled only when `relationFeature` is set

### 5. ActionGroup property editors

**Decision:** Add checkbox for `isFloatingActionButton` and radio for `alignment`.

| Control | Type | Details |
|---------|------|---------|
| `isFloatingActionButton` | `CheckboxDescription` | Simple true/false toggle |
| `alignment` | `RadioDescription` | Candidates: `TOP_LEFT`, `TOP_RIGHT`, `BOTTOM_LEFT`, `BOTTOM_RIGHT`. Enabled only when `isFloatingActionButton = true` |

### 6. Action.VIRTUAL in ActionButton editor

**Decision:** Add `ui::Action::VIRTUAL` to the existing `RadioDescription` candidates list.

Current: `aql:Sequence{ui::Action::SUBMIT, ui::Action::CANCEL}`
Updated: `aql:Sequence{ui::Action::SUBMIT, ui::Action::CANCEL, ui::Action::VIRTUAL}`

### 7. Validation rule restructuring

**Decision:** Split `dataColumn.evl` into two files. Remove mutual exclusion constraint.

| File | Constraints |
|------|------------|
| `dataColumn.evl` | `DataFeatureInTableIsValid`, `DataFeatureInTableReferenceIsValid`, `DataColumnHasLabel` |
| `relationColumn.evl` (new) | `RelationFeatureInTableIsValid`, `RelationFeatureInTableReferenceIsValid`, `RelationFeatureIsCollection`, `RelationFeatureIsAggregated`, `DataFeatureOfRelationFeatureIsValid`, `RelationColumnHasLabel` |

Removed constraints (enforced by type system):
- `DataColumnOnlyHasDataFeatureOrRelationFeature`
- `DataFeatureOfRelationFeatureIsProvidedForRelationFeature`
- `DataFeatureOfRelationFeatureNotSetForDataFeature`

### 8. Designer creation tools

**Decision:** Add a `RelationColumn` creation tool alongside existing `DataColumn` creation.

The existing `addColumnFromTransferObject` tool creates `DataColumn` entries from attributes. A new `addRelationColumnFromTransferObject` tool will create `RelationColumn` entries from aggregated collection relations.

## Risks / Trade-offs

- **[Breaking change]** Existing models with `DataColumn` using `relationFeature` will fail to load → **Mitigation:** Document migration steps (rename XML element, move features). This only affects models created on this branch, not released models.
- **[Downstream impact]** Tatami transformations reference `DataColumn` for relation columns → **Mitigation:** Those repos will need to add `RelationColumn` handling. The `Column` abstract type can be used for shared logic.
- **[GenModel regeneration]** Adding a new class requires genmodel update and code regeneration → **Mitigation:** Standard MWE2 workflow handles this.
- **[Service methods]** Two new Java service methods needed for candidate selection → **Mitigation:** Follow existing patterns in `EsmUtils.java` / designer services.
