## ADDED Requirements

### Requirement: Access target table/view/form consistency
The `ESM!Access` context SHALL validate that when the target's `isTableDefined()`/`isViewDefined()`/`isFormDefined()` flags are true, the actual table/view/form objects are non-null.

#### Scenario: Access target table exists when declared
- **WHEN** an Access has a target with `isTableDefined() == true`
- **THEN** `self.target.table` SHALL be defined (EVL: `AccessTargetTableExistsWhenDefined`)

#### Scenario: Access target view exists when declared
- **WHEN** an Access has a target with `isViewDefined() == true`
- **THEN** `self.target.view` SHALL be defined (EVL: `AccessTargetViewExistsWhenDefined`)

#### Scenario: Access target form exists when declared
- **WHEN** an Access has a target with `isFormDefined() == true`
- **THEN** `self.target.form` SHALL be defined (EVL: `AccessTargetFormExistsWhenDefined`)

### Requirement: MenuItemAccess access reference validation
The `ESM!MenuItemAccess` context SHALL validate that the `access` reference (0..1) is set and its target is reachable.

#### Scenario: MenuItemAccess must have access reference when not hidden
- **WHEN** a MenuItemAccess is not hidden
- **THEN** `self.access` SHALL be defined (EVL: `MenuItemAccessHasAccess`)

#### Scenario: MenuItemAccess access target must be defined
- **WHEN** a MenuItemAccess has a valid access reference
- **THEN** `self.access.target` SHALL be defined (EVL: `MenuItemAccessAccessHasTarget`)

### Requirement: Claim attribute must be defined
The `ESM!Claim` context (in new file `accesspoint/claim.evl`) SHALL validate that the `attribute` reference is defined.

#### Scenario: Claim attribute must be set
- **WHEN** a Claim exists
- **THEN** `self.attribute` SHALL be defined (EVL: `ClaimAttributeMustBeDefined`)

## MODIFIED Requirements

### Requirement: Access target must be mapped
The existing `AccessTargetMustBeMapped` constraint SHALL add a `satisfies()` guard to prevent NPE when target navigation fails.

#### Attributes (unchanged)

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `AccessTargetMustBeMapped` | Access | error | Target TO has a mapping | Access target must be mapped |

#### Scenario: Access target must be mapped (with guard)
- **WHEN** the `AccessTargetMustBeMapped` constraint runs
- **THEN** it SHALL guard with `self.target.isDefined()` to prevent NPE on `self.target.isMapped()`
