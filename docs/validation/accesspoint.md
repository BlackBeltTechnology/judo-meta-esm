# Access Point Validation Reference

> Source: [JUDO Meta ESM](https://github.com/BlackBeltTechnology/judo-meta-esm)

## Overview

Access point validations ensure proper configuration of actor types and access definitions in the ESM metamodel. These rules enforce authentication requirements, claim validity, and access target constraints.

**Key Concepts:**
- **ActorType**: User or system actor interacting with the application
- **Access**: Entry point for actors to access data
- **Principal**: Transfer object representing actor's identity
- **Claim**: Identity information (username, email, custom attribute)
- **Realm**: Security realm for authentication

## Actor Architecture

```
ActorType "Customer"
├── principal: CustomerPrincipalDTO
├── realm: "customer-realm"
├── anonymous: false
├── managed: true
├── claims:
│   ├── Claim { claimType: USERNAME, attribute: username }
│   └── Claim { claimType: EMAIL, attribute: email }
└── accesses:
    └── Access "dashboard" { target: DashboardView }
```

## ActorType Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `AtLeastOneClaimAttributeIsIdentifier` | Error | Mapped actors need identifier claim |
| `ClaimAttributesAreMembersOfPrincipal` | Error | Claims must reference principal attributes |
| `RealmIsDefinedIfNotAnonymous` | Error | Non-anonymous actors need realm |
| `ManagedActorsUsernameOrEmailClaimIsSpecified` | Error | Managed actors need login claim |
| `OnlyOneEmailClaimIsDefined` | Error | At most one EMAIL claim |
| `OnlyOneUsernameClaimIsDefined` | Error | At most one USERNAME claim |
| `AllClaimsAreReferencingDifferentAttributes` | Error | Non-USERNAME claims must be unique |
| `ClaimOfMappedActorIsNotTransient` | Error | Identifier claim cannot be transient |
| `ClaimOfMappedActorIsValidMapped` | Error | Mapped claim binding must be identifier |
| `ClaimOfMappedActorIsValidStored` | Error | Stored claim must be identifier |
| `PrincipalHasNoRelationsAndOperations` | Warning | Principals should be simple |

### AtLeastOneClaimAttributeIsIdentifier

**Context:** `ESM!ActorType`  
**Guard:** Principal is defined

Mapped actors must have a claim referencing an identifier attribute.

```evl
constraint AtLeastOneClaimAttributeIsIdentifier {
    guard: self.principal.isDefined()
    check: self.principal.isMapped() implies self.getIdentifierClaim().isDefined()
    message: "At least one claim must reference an identifier"
}
```

**Valid:**
```
ActorType Customer {
    principal: CustomerDTO  // mapped
    claims: [
        Claim { claimType: USERNAME, attribute: customerId }  // identifier
    ]
}
```

---

### ClaimAttributesAreMembersOfPrincipal

**Context:** `ESM!ActorType`  
**Guard:** Claims exist

All claim attributes must exist in the principal.

```evl
constraint ClaimAttributesAreMembersOfPrincipal {
    guard: not self.claims.isEmpty()
    check: self.claims.forAll(c | self.principal.getAllAttributes().contains(c.attribute))
    message: "Claim attributes must be members of principal"
}
```

**Valid:**
```
TransferObjectType CustomerDTO {
    attributes: [username: String, email: String]
}

ActorType Customer {
    principal: CustomerDTO
    claims: [
        Claim { attribute: username }  // OK
        Claim { attribute: email }     // OK
    ]
}
```

---

### RealmIsDefinedIfNotAnonymous

**Context:** `ESM!ActorType`  
**Guard:** Not anonymous

Non-anonymous actors require a security realm.

```evl
constraint RealmIsDefinedIfNotAnonymous {
    guard: not self.isEffectiveAnonymous()
    check: self.realm.isDefined() and self.realm.trim() <> ""
    message: "Realm must be defined for non-anonymous actor"
}
```

**Valid:**
```
ActorType Customer {
    anonymous: false
    realm: "customer-realm"
}

ActorType Guest {
    anonymous: true
    // realm not required
}
```

---

### ManagedActorsUsernameOrEmailClaimIsSpecified

**Context:** `ESM!ActorType`  
**Guard:** Actor is managed

Managed actors need USERNAME or EMAIL claim for login.

```evl
constraint ManagedActorsUsernameOrEmailClaimIsSpecified {
    guard: self.isEffectiveManaged()
    check: self.claims.exists(c | c.claimType == ESM!ClaimType#USERNAME or c.claimType == ESM!ClaimType#EMAIL)
    message: "Managed actor must have USERNAME or EMAIL claim"
}
```

---

### OnlyOneEmailClaimIsDefined

**Context:** `ESM!ActorType`

At most one claim can have `claimType == EMAIL`.

```evl
constraint OnlyOneEmailClaimIsDefined {
    check: self.claims.select(c | c.claimType == ESM!ClaimType#EMAIL).size() < 2
    message: "Only one EMAIL claim allowed"
}
```

---

### OnlyOneUsernameClaimIsDefined

**Context:** `ESM!ActorType`

At most one claim can have `claimType == USERNAME`.

```evl
constraint OnlyOneUsernameClaimIsDefined {
    check: self.claims.select(c | c.claimType == ESM!ClaimType#USERNAME).size() < 2
    message: "Only one USERNAME claim allowed"
}
```

---

### AllClaimsAreReferencingDifferentAttributes

**Context:** `ESM!ActorType`

Non-USERNAME claims cannot reference the same attribute.

```evl
constraint AllClaimsAreReferencingDifferentAttributes {
    check: not self.claims.select(c | c.claimType <> ESM!ClaimType#USERNAME)
        .exists(c | self.claims.excluding(c).exists(c2 | c2.attribute == c.attribute))
    message: "Claims must reference different attributes"
}
```

**Note:** USERNAME claims are excluded because same attribute may be used for both USERNAME and EMAIL.

**Valid:**
```
ActorType Customer {
    claims: [
        Claim { claimType: USERNAME, attribute: email }
        Claim { claimType: EMAIL, attribute: email }      // OK: Same for USERNAME and EMAIL
        Claim { claimType: UNDEFINED, attribute: phone }  // OK: Different
    ]
}
```

---

### ClaimOfMappedActorIsNotTransient

**Context:** `ESM!ActorType`  
**Guard:** Principal is mapped

Identifier claim attribute cannot be transient.

```evl
constraint ClaimOfMappedActorIsNotTransient {
    guard: self.principal.isDefined() and self.principal.isMapped()
    check: self.getIdentifierClaim().attribute.memberType <> ESM!MemberType#TRANSIENT
    message: "Identifier claim cannot be transient"
}
```

---

### PrincipalHasNoRelationsAndOperations

**Context:** `ESM!ActorType`  
**Type:** Warning (Critique)

Principals should be simple identity objects.

```evl
critique PrincipalHasNoRelationsAndOperations {
    guard: self.principal.isDefined()
    check: self.principal.getAllRelations().isEmpty() and self.principal.getAllOperations().isEmpty()
    message: "Principal should not have relations and operations"
}
```

**Good Practice:**
```
// Simple principal
TransferObjectType CustomerPrincipal {
    attributes: [id: UUID, username: String, email: String]
}

// Complex data in separate views
TransferObjectType CustomerDashboard {
    attributes: [...]
    relations: [orders, preferences]
    operations: [updateProfile]
}
```

---

## Access Validations

| Constraint | Type | Description |
|------------|------|-------------|
| `GetterMustBeSetIfTypeIsDerived` | Error | Derived access needs getter expression |
| `AccessTargetMustBeMapped` | Error | Access target must be mapped |

### GetterMustBeSetIfTypeIsDerived

**Context:** `ESM!Access`  
**Guard:** `accessType == DERIVED`

Derived accesses must have getter expression.

```evl
constraint GetterMustBeSetIfTypeIsDerived {
    guard: self.accessType == ESM!AccessType#DERIVED
    check: self.getterExpression.isDefined() and self.getterExpression.trim().length() > 0
    message: "Getter expression required for derived access"
}
```

**Valid:**
```
ActorType Customer {
    accesses: [
        Access "profile" {
            accessType: DERIVED
            target: CustomerProfileDTO
            getterExpression: "CustomerProfile.all().filter(p | p.customerId == actor.id).first()"
        }
    ]
}
```

---

### AccessTargetMustBeMapped

**Context:** `ESM!Access`

Access targets must be mapped transfer objects.

```evl
constraint AccessTargetMustBeMapped {
    check: self.target.isMapped()
    message: "Access target must be mapped"
}
```

**Valid:**
```
TransferObjectType DashboardDTO {
    mapping: Dashboard  // Mapped
}

ActorType Customer {
    accesses: [
        Access "dashboard" { target: DashboardDTO }
    ]
}
```

---

## Claim Types Reference

| ClaimType | Description | Usage |
|-----------|-------------|-------|
| `USERNAME` | Login username | Primary credential |
| `EMAIL` | Email address | Login or notification |
| `UNDEFINED` | Custom claim | Additional identity data |

## Access Types Reference

| AccessType | Description | Getter Required |
|------------|-------------|-----------------|
| `STORED` | Direct access to stored/mapped object | No |
| `DERIVED` | Computed access | Yes |

## Helper Methods

| Method | Description |
|--------|-------------|
| `self.isEffectiveAnonymous()` | Check if actor is anonymous |
| `self.isEffectiveManaged()` | Check if actor is managed |
| `self.getIdentifierClaim()` | Get identifier claim |
| `self.principal.isMapped()` | Check if principal is mapped |
| `self.principal.getAllAttributes()` | Get all principal attributes |
| `self.target.isMapped()` | Check if access target is mapped |

## Java Implementation Example

```java
@ValidationContext(ESM.ActorType.class)
public class ActorTypeValidations {

    @Constraint(name = "RealmIsDefinedIfNotAnonymous",
                message = "Realm must be defined for non-anonymous actor: {0}")
    @Guard("notAnonymous")
    public boolean realmIsDefinedIfNotAnonymous(ActorType self) {
        return self.getRealm() != null && !self.getRealm().trim().isEmpty();
    }

    @Constraint(name = "ManagedActorsUsernameOrEmailClaimIsSpecified",
                message = "Managed actor must have USERNAME or EMAIL claim: {0}")
    @Guard("isManaged")
    public boolean managedActorsHaveLoginClaim(ActorType self) {
        return self.getClaims().stream()
            .anyMatch(c -> c.getClaimType() == ClaimType.USERNAME || 
                          c.getClaimType() == ClaimType.EMAIL);
    }
}
```
