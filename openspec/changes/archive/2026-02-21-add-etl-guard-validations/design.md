## Context

The ESM-to-UI ETL transformation (`judo-tatami-client/judo-tatami-esm2ui`) has ~150 implicit preconditions. When violated, the transformation crashes with Epsilon NPEs. An audit identified ~30 missing EVL validation rules that would catch these conditions with clear error messages.

**Key finding from ecore analysis:** Many references the report flags as "possibly null" actually have `lowerBound="1"` in the metamodel (e.g., `Access.target`, `DataField.dataFeature`, `RelationFeature.target`, `ReferenceField.relationFeature`, `Claim.attribute`, `MenuItemOperation.*`). EMF enforces these at load time, so simple `isDefined()` checks are unnecessary for well-formed models. **The real risk is `getMember()` returning null** — the reference exists but can't resolve to a concrete member (e.g., `InheritedDataFeatureReference` whose container was deleted). Additionally, cross-reference consistency checks (target has table when flag says so, operation parameter targets exist) are genuinely unguarded.

**Classes without lowerBound protection:** `MenuItemAccess.access` (0..1) — genuinely nullable.

## Goals / Non-Goals

**Goals:**
- Add EVL rules that prevent ETL transformation crashes (null deref on `getMember()`, missing cross-references)
- Add `satisfies()` guards to existing rules so they don't NPE when their own preconditions fail
- Add missing contexts: `ESM!Claim`, `ESM!MenuItemOperation`, `ESM!MenuItemAccess`
- Add `hiddenBy`/`requiredBy` validation parity with existing `enabledBy` rules

**Non-Goals:**
- Enum value safety nets (Tier 4 in report) — EMF enforces enum values
- Cycle detection in EOL helper operations — separate concern, not EVL-addressable
- Changes to the ecore metamodel
- Changes to the ETL transformation itself

## Decisions

### 1. Skip pure `isDefined()` checks where EMF lowerBound=1

Since `Access.target`, `DataField.dataFeature`, `RelationFeature.target`, `ReferenceField.relationFeature`, `Claim.attribute`, `MenuItemOperation.operationForm/targetOperation/targetTransferObjectType` all have `lowerBound="1"`, EMF already rejects null values at load time. Adding EVL `isDefined()` checks would be redundant for standard model loading. We will add them ONLY as guards on downstream rules (not as standalone constraints).

**Alternative considered:** Add them anyway as belt-and-suspenders. Rejected because it would create confusing double-validation and bloat the constraint catalog without preventing real failures.

### 2. Focus on `getMember()` resolvability and cross-reference consistency

The real crash vectors are:
- `dataFeature.getMember()` returning null (DataField, DataColumn)
- `relationFeature.getMember()` returning null (RelationColumn, TabularReferenceField)
- `getOperationReference().getMember()` returning null (OperationForm)
- Cross-reference nulls: `target.table`, `target.view`, `target.form` when `isXxxDefined()` returns true
- `input.target`, `output.target` on Operation parameters
- `MenuItemAccess.access` being null (genuinely 0..1)

### 3. Add `satisfies()` guards to existing rules that chain on new preconditions

Existing rules like `DataFeatureIsValid`, `RelationFeatureIsCollection`, `OperationMustBeStaticInForm`, `ExposedTableTargetHasAttributes` all call `getMember()` without checking the result. After adding resolvability constraints, these existing rules will get `satisfies()` guards to skip when the precondition fails.

### 4. New EVL file for Claim context

Create `accesspoint/claim.evl` for the `ESM!Claim` context rather than adding to `actorType.evl`, following the pattern of one-context-per-file where feasible.

### 5. Add MenuItemAccess and MenuItemOperation contexts to `ui/menuItem.evl`

Keep all MenuItem-related validations in the existing file.

## Risks / Trade-offs

- **Risk: Existing valid models may start showing new errors** → Mitigation: All new rules validate conditions that would cause ETL crashes, so any flagged model was already broken (just silently). This is net positive.
- **Risk: `satisfies()` guard changes could mask errors** → Mitigation: The guard pattern only skips downstream checks when the upstream precondition already reported an error. The user sees the root-cause error, not a cascade of NPE-derived errors.
- **Risk: Incorrect ecore analysis (lowerBound assumptions)** → Mitigation: Verified each reference directly in `esm.ecore`. Builder-constructed models bypass EMF validation, but that's the builder's responsibility.
