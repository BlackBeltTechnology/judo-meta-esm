# esm-designer-preconditions Specification

## Purpose
Documents the business rules enforced by the Sirius designer through preconditions, enablement expressions, and conditional logic in `esm.odesign` and `Services.java`. Cross-references each rule against the EVL validation rules to identify which are model-level invariants (enforced both in designer and at validation time) vs. designer-only guards (enforced only in the UI).

Rules marked **TODO** are enforced only by the designer and have no corresponding EVL validation. If a model is created programmatically (via builders, API, or file editing), these rules would not be checked.

## Architecture

```
Business Rule Enforcement Layers

  ┌─────────────────────────────────────────────────────┐
  │ Layer 1: Designer Preconditions (esm.odesign)       │
  │  ~130 precondition expressions on tools             │
  │  Prevents invalid actions in the UI                 │
  │  NOT checked when models are loaded from file       │
  └──────────────────────┬──────────────────────────────┘
                         │ overlaps with
  ┌──────────────────────▼──────────────────────────────┐
  │ Layer 2: Designer Enablement (esm.odesign)          │
  │  ~130 isEnabledExpression rules on property fields  │
  │  Controls when fields are editable                  │
  │  NOT checked when models are loaded from file       │
  └──────────────────────┬──────────────────────────────┘
                         │ should be backed by
  ┌──────────────────────▼──────────────────────────────┐
  │ Layer 3: EVL Validation Rules (~170 constraints)    │
  │  Checked at validation time regardless of source    │
  │  Covers models created by builder, API, or file     │
  └─────────────────────────────────────────────────────┘
```

## Requirements

### Requirement: Inheritance Rules

#### No Inheritance Cycles
- **Designer precondition**: `preSource.getSelfAndAllSubClasses()->excludes(preTarget) and preSource.getSuperClasses()->excludes(preTarget)`
- **EVL coverage**: `InheritanceIsNotRecursive` (class.evl) — `not esmUtils.getAllSuperTypes(self).contains(self)`
- **Status**: COVERED

#### TO Inheritance Requires Mapping Compatibility
- **Designer precondition**: `preTarget.isMapped() implies (preSource.isMapped() and preSource.mapping.target.getSelfAndAllSuperClasses()->includes(preTarget.mapping.target))`
- **EVL coverage**: `GeneralizedTransferObjectTypeMustHaveMappingIfGeneralizationHasMapping` + `MappingOfGeneralizationMatchesMappingOfGeneralizedTransferObject` (generalization.evl)
- **Status**: COVERED

#### Reconnection Target Cannot Create Inheritance Cycle
- **Designer precondition**: `self.eContainer().getSelfAndAllSubClasses()->excludes(target) and self.eContainer().getSuperClasses()->excludes(target)`
- **EVL coverage**: `InheritanceIsNotRecursive` would catch the result post-factum
- **Status**: COVERED (proactive guard for existing EVL rule)

### Requirement: Mapping Rules

#### Cannot Create Mapping on Already-Mapped Type
- **Designer precondition**: `not preSource.isMapped()`
- **EVL coverage**: None — EVL validates mapping correctness but not duplicate mapping prevention
- **Status**: **TODO** — No EVL rule prevents a type from having its mapping overwritten. If a model is loaded with an already-mapped type and a second mapping is added programmatically, no validation would catch this.

### Requirement: Relation Rules

#### Entity-to-Entity One-Way Relation Restriction
- **Designer precondition**: `preSource.oclIsTypeOf(EntityType) implies preTarget.oclIsTypeOf(EntityType)`
- **EVL coverage**: `RelationOfEntityTypeTargetsEntityType` (relationFeature.evl)
- **Status**: COVERED

#### Reconnection Target Inheritance Check (Relations)
- **Designer precondition**: `self.eContainer().getSelfAndAllSubClasses()->excludes(target) and self.eContainer().getSuperClasses()->excludes(target) and (target.isMapped() implies self.eContainer().isMapped())`
- **EVL coverage**: Inheritance cycle is covered; mapping compatibility for reconnection targets is covered by generalization.evl rules
- **Status**: COVERED

### Requirement: Operation Rules

#### Only Mapped Types Can Have Operations (Diagram Tool)
- **Designer precondition**: `container.isMapped()`
- **EVL coverage**: `MappedOperationContainerIsMapped` + `UnmappedTransferObjectTypeHasStaticOperations` (operation.evl) — EVL allows STATIC operations on unmapped TOs
- **Status**: **TODO** — The designer is STRICTER than EVL. The designer blocks ALL operation creation on unmapped types, but EVL permits static operations on unmapped TOs. This inconsistency means the designer prevents a valid model state. Consider either: (a) relaxing the designer precondition to allow static operation creation, or (b) adding an EVL rule to match the stricter designer behavior.

#### Only Mapped Types Can Create Functions
- **Designer precondition**: `preSource.isMapped()`
- **EVL coverage**: Same as above — partially covered
- **Status**: **TODO** — Same inconsistency as above for function (edge) creation.

### Requirement: Access Rules

#### Access Target Must Be Mapped
- **Designer precondition**: `preTarget.isMapped()`
- **EVL coverage**: `AccessTargetMustBeMapped` (access.evl)
- **Status**: COVERED

#### Principal Target Must Have No Actor
- **Designer precondition**: `preTarget.actorType == null`
- **EVL coverage**: None
- **Status**: **TODO** — No EVL rule prevents assigning a TransferObjectType as principal when it already has an `actorType` reference. If two actors are programmatically assigned the same principal, no validation would catch the duplicate assignment.

### Requirement: Delete Guards

#### Cannot Delete Referenced Primitives/Units/Measures
- **Designer precondition**: `not self.isReferred()`
- **EVL coverage**: None — EVL validates structural correctness of existing elements, not deletion safety
- **Status**: **TODO** — No EVL rule checks referential integrity for deletion. If a referenced primitive/unit/measure is deleted programmatically, the model would contain dangling references with no validation error. Note: EMF cross-reference resolution would show null references at runtime, but no explicit validation reports this.

### Requirement: MemberType Rules

#### DERIVED Members Cannot Be Required
- **Designer precondition**: `not self.hasMemberType(DERIVED)` (disables Required field)
- **EVL coverage**: `DerivedDataMemberCannotBeRequired` (dataMember.evl), `DerivedRelationIsSingleOrCollection` (oneWayRelationMember.evl)
- **Status**: COVERED

#### TRANSIENT Members Have CRUD Flags Cleared
- **Designer enforcement**: `fixRelationProperties()` clears createable/updateable/deleteable when memberType is TRANSIENT
- **EVL coverage**: None
- **Status**: **TODO** — No EVL rule validates that TRANSIENT members have their CRUD flags set to false. If a transient member is created programmatically with CRUD flags set, no validation would catch this inconsistency. The designer's model change adapter (`JudoDesignerResourceAdapter`) enforces this via `fixRelationProperties()`, but that only runs in the designer.

#### Unmapped TO Cannot Have MAPPED Members
- **Designer precondition**: Binding field disabled when container is unmapped
- **EVL coverage**: `ContainerHasMappingIfMapped` (dataMember.evl, oneWayRelationMember.evl)
- **Status**: COVERED

### Requirement: Actor Rules

#### Theme Fields Only for HUMAN Actors
- **Designer precondition**: `self.kind == HUMAN` (disables 12 theme color fields)
- **EVL coverage**: None
- **Status**: **TODO** — No EVL rule validates that theme properties are empty/default for non-HUMAN actors. If theme colors are set on a SYSTEM actor programmatically, no validation would flag this. This may be acceptable (theme values are simply ignored for system actors), but it represents an undocumented assumption.

#### Realm Fields Only for Non-Anonymous Actors
- **Designer precondition**: `not self.isEffectiveAnonymous()` (hides realm fields)
- **EVL coverage**: `RealmIsDefinedIfNotAnonymous` (actorType.evl) — validates non-anonymous actors HAVE a realm
- **Status**: COVERED (business rule is validated; the UI visibility is an additional designer concern)

#### Cannot Create Instances of Abstract Types
- **Designer precondition**: `not self.target.isAbstract()` (disables Create checkbox)
- **EVL coverage**: `TargetIsNotAbstract` (relationFeature.evl)
- **Status**: COVERED

### Requirement: Layout Rules

#### Column Width Must Be Between 1 and 12, Row Must Be Positive
- **Designer validation**: `self.col > 0`, `self.col <= 12`, `self.row > 0` (property validation rules)
- **EVL coverage**: None
- **Status**: **TODO** — No EVL rules validate layout positioning constraints. If a component is created programmatically with `col = 0`, `col = 13`, or `row = 0`, no validation would catch this. These layout constraints are only enforced by the designer's inline property validation.

### Requirement: Parameter Validation

#### Parameter Must Have Unique Name, Non-Empty Name, Non-Null Target
- **Designer precondition**: `self.target <> null and self.isUniqueName() and self.name <> ''`
- **EVL coverage**: `ElementNameNotEmpty` + `NamedElementIsUniqueInItsContainer` (namedElement.evl); target enforced by EMF metamodel (`lowerBound=1`)
- **Status**: COVERED

### Requirement: Singleton Representation Prevention

#### Cannot Create Duplicate Table Representations
- **Designer precondition**: `self.eInverse(table::DTable)->size() == 0` (for MenuTable, measureUnitsTable) and `hasNoAnnotationTableRepresentation()`, `hasNoMimeTypeTableRepresentation()` (for others)
- **EVL coverage**: None (this is a Sirius representation concern, not a model invariant)
- **Status**: N/A — This is designer infrastructure, not a model-level business rule. No EVL needed.

## Summary

### Coverage Matrix

| Category | Total Rules | Covered by EVL | TODO (Designer-only) |
|----------|------------|----------------|---------------------|
| Inheritance | 3 | 3 | 0 |
| Mapping | 1 | 0 | 1 |
| Relations | 2 | 2 | 0 |
| Operations | 2 | 0 | 2 (stricter than EVL) |
| Access | 2 | 1 | 1 |
| Delete Guards | 1 | 0 | 1 |
| MemberType | 3 | 2 | 1 |
| Actor | 3 | 2 | 1 |
| Layout | 1 | 0 | 1 |
| Parameters | 1 | 1 | 0 |
| **Total** | **19** | **11** | **8** |

### TODO Items for EVL Validation Parity

| # | Rule | Risk if Not Validated | Suggested EVL Rule |
|---|------|----------------------|-------------------|
| 1 | Cannot create mapping on already-mapped type | Low — EMF would overwrite the mapping reference, but no data loss occurs | `TransferObjectTypeHasAtMostOneMapping` |
| 2 | Only mapped types can have operations (designer is stricter) | Medium — inconsistency between designer and EVL; static ops on unmapped TOs are valid per EVL | Relax designer precondition OR add `UnmappedTransferObjectTypeCannotHaveOperations` |
| 3 | Only mapped types can create functions (same issue) | Same as #2 | Same as #2 |
| 4 | Principal target must have no actor | Medium — dual-principal assignment could cause runtime issues | `PrincipalTargetHasNoOtherActor` |
| 5 | Cannot delete referenced primitives/units/measures | High — dangling references break the model | Consider `ReferencedElementHasNoOrphanedReferences` or rely on EMF cross-reference cleanup |
| 6 | TRANSIENT members have CRUD flags cleared | Low — CRUD flags on transient members would be ignored at runtime | `TransientMemberHasNoCrudFlags` |
| 7 | Theme fields only for HUMAN actors | Low — theme values are ignored for system actors | Optional: `SystemActorHasNoThemeProperties` |
| 8 | Layout col/row bounds | Medium — invalid layout could cause UI rendering issues | `ComponentLayoutColumnBetween1And12`, `ComponentLayoutRowPositive` |
