# esm-validation-access Specification

## Purpose
Documents the EVL constraints that enforce correctness of the access control system — actor type configuration, claim rules, and access point validity.

## Implementation
Rules are in `model/src/main/epsilon/validations/accesspoint/`.

## Constraint Catalog

### File: `actorType.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `AtLeastOneClaimAttributeIsIdentifier` | ActorType | error | At least one claim references an identifier attribute | Must have identifier claim |
| `ClaimAttributesAreMembersOfPrincipal` | ActorType | error | All claim attributes are members of the principal TO | Claims must reference principal members |
| `RealmIsDefinedIfNotAnonymous` | ActorType | error | If not anonymous, realm is set | Non-anonymous actors need realm |
| `ManagedActorsUsernameOrEmailClaimIsSpecified` | ActorType | error | If managed, has USERNAME or EMAIL claim | Managed actors need identity claim |
| `OnlyOneEmailClaimIsDefined` | ActorType | error | At most one EMAIL claim | Only one email claim allowed |
| `OnlyOneUsernameClaimIsDefined` | ActorType | error | At most one USERNAME claim | Only one username claim allowed |
| `AllClaimsAreReferencingDifferentAttributes` | ActorType | error | EMAIL and UNDEFINED claims reference different attributes | Claims must reference different attributes |
| `ClaimOfMappedActorIsNotTransient` | ActorType | error | Mapped actor's identifier claim is not transient | Identifier claim cannot be transient |
| `ClaimOfMappedActorIsValidMapped` | ActorType | error | Mapped identifier claim binds to identifier or derived | Mapped claim must bind to identifier |
| `ClaimOfMappedActorIsValidStored` | ActorType | error | Stored identifier claim is an identifier | Stored claim must be identifier |
| `PrincipalHasNoRelationsAndOperations` | ActorType | warning | Principal TO has no relations and operations | Principal should be simple |

### File: `access.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `GetterMustBeSetIfTypeIsDerived` | Access (DERIVED) | error | Getter expression is set | Derived access must have getter |
| `AccessTargetMustBeMapped` | Access | error | Target TO has a mapping (guarded by `self.target.isDefined()`) | Access target must be mapped |

### File: `claim.evl`

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `ClaimAttributeMustBeDefined` | Claim | error | `self.attribute` is defined | Claim attribute must be defined |

### File: `menuItem.evl` (access-related constraints)

| Constraint | Context | Severity | Check | Message |
|-----------|---------|----------|-------|---------|
| `MenuItemAccessHasAccess` | MenuItemAccess | error | `self.access` is defined (when not hidden) | MenuItemAccess must have access reference |
| `MenuItemAccessAccessHasTarget` | MenuItemAccess | error | `self.access.target` is defined (guarded by `MenuItemAccessHasAccess`) | MenuItemAccess access must have target |

## Summary

| Area | Errors | Warnings | Total |
|------|--------|----------|-------|
| ActorType | 10 | 1 | 11 |
| Access | 2 | 0 | 2 |
| Claim | 1 | 0 | 1 |
| MenuItemAccess | 2 | 0 | 2 |
| **Total** | **15** | **1** | **16** |
