## Why

The ETL transformation in `judo-tatami-client/judo-tatami-esm2ui` contains ~150 implicit preconditions (null checks, type assumptions, required references) that are not covered by existing ESM validation rules. When these preconditions are violated, the transformation crashes with cryptic Epsilon runtime errors (NPEs, undefined property access) instead of clear validation messages. Adding EVL rules that catch these conditions early gives modelers actionable error messages and prevents transformation failures.

## What Changes

- Add ~30 new EVL validation rules across 11 EVL files to catch null references, missing targets, and unresolvable members before ETL transformation runs
- Update ~10 existing EVL rules to add `satisfies()` guards so they don't NPE when their own preconditions are violated
- New contexts: `ESM!Claim`, `ESM!MenuItemOperation`, `ESM!AccessMenuItem` (not currently validated)
- New null-safety constraints for: Access.target, RelationFeature.target, DataField.dataFeature.getMember(), RelationColumn members, TabularReferenceField.relationFeature, OperationForm operation chain, Operation parameter targets, TransferObjectType table/form/view consistency

## Capabilities

### New Capabilities

- `etl-guard-validations`: New EVL validation rules that enforce ETL transformation preconditions — null-safety checks, member resolvability, target existence, and cross-reference consistency

### Modified Capabilities

- `esm-validation-access`: Add Access.target null check, AccessMenuItem.access validation, table/view/form consistency guards, and `satisfies()` guards on existing rules
- `esm-validation-structure`: Add RelationFeature.target null check, binding-if-mapped check, TransferObjectType table/form/view object consistency, and `satisfies()` guards on existing rules
- `esm-validation-operations`: Add Operation parameter target null checks
- `esm-validation-ui`: Add DataField/DataColumn/RelationColumn member resolvability, TabularReferenceField relation checks, OperationForm operation chain, hiddenBy/requiredBy validation, MenuItemOperation properties, and `satisfies()` guards on existing rules

## Impact

- **EVL files modified:** `accesspoint/access.evl`, `accesspoint/actorType.evl` (or new `accesspoint/claim.evl`), `structure/relationFeature.evl`, `structure/transferObjectType.evl`, `operation/operation.evl`, `ui/dataField.evl`, `ui/dataColumn.evl`, `ui/relationColumn.evl`, `ui/tabularReferenceField.evl`, `ui/operationForm.evl`, `ui/component.evl`, `ui/menuItem.evl`
- **Tests:** New validation test cases in `model-test/` for each new rule
- **No metamodel (ecore) changes** — only EVL validation rules
- **No breaking changes** — new rules may flag previously-undetected invalid models, but don't change model structure
