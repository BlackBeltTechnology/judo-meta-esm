# Access Point Validations

This document describes all validation rules for access points in the ESM metamodel, including actor types and access definitions.

## Table of Contents

- [Overview](#overview)
- [ActorType Validations](#actortype-validations)
- [Access Validations](#access-validations)

---

## Overview

Access points in ESM define security boundaries and authentication mechanisms. They control how users (actors) can access the system and what data they can see.

### Key Concepts

- **ActorType**: Represents a type of user or system actor that can interact with the application
- **Access**: Defines an entry point that an actor can use to access data
- **Principal**: The transfer object type that represents the actor's identity
- **Claim**: A piece of information about the actor (username, email, or custom attribute)
- **Realm**: The security realm for authentication

### Actor Architecture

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

---

## ActorType Validations

**Source**: `model/src/main/epsilon/validations/accesspoint/actorType.evl`

### AtLeastOneClaimAttributeIsIdentifier

**Type**: Constraint (Error)

**Purpose**: Ensures that mapped actors have a claim that can serve as a unique identifier.

**Guard**: `self.principal.isDefined()`

**Rule**: If the principal is mapped, at least one claim must reference an identifier attribute.

**EVL Code**:
```evl
constraint AtLeastOneClaimAttributeIsIdentifier {
    guard: self.principal.isDefined()
    check: self.principal.isMapped() implies self.getIdentifierClaim().isDefined()
    message: "At least one claim of actor type: " + self.name + " must reference an identifier"
}
```

**Why This Matters**: The identifier claim is used to uniquely identify the actor in the system. For mapped principals (which correspond to database entities), this ensures the actor can be properly tracked and authenticated.

**Valid Example**:
```
ActorType Customer {
    principal: CustomerDTO  // mapped to Customer entity
    claims: [
        Claim { claimType: USERNAME, attribute: customerId }  // customerId is an identifier
    ]
}
```

**Invalid Example**:
```
ActorType Customer {
    principal: CustomerDTO  // mapped
    claims: [
        Claim { claimType: EMAIL, attribute: displayName }  // ERROR: displayName is not an identifier
    ]
}
```

---

### ClaimAttributesAreMembersOfPrincipal

**Type**: Constraint (Error)

**Purpose**: Ensures all claim attributes exist in the principal transfer object.

**Guard**: `not self.claims.isEmpty()`

**Rule**: Every claim's attribute must be a member of the principal.

**EVL Code**:
```evl
constraint ClaimAttributesAreMembersOfPrincipal {
    guard: not self.claims.isEmpty()
    check: self.claims.forAll(c | self.principal.isDefined() and self.principal.getAllAttributes().contains(c.attribute))
    message: "Attributes referenced by claims must be members of the principal of actor type: " + self.name
}
```

**Valid Example**:
```
TransferObjectType CustomerDTO {
    attributes: [
        username: String
        email: String
    ]
}

ActorType Customer {
    principal: CustomerDTO
    claims: [
        Claim { attribute: username }   // OK: username is in CustomerDTO
        Claim { attribute: email }      // OK: email is in CustomerDTO
    ]
}
```

**Invalid Example**:
```
ActorType Customer {
    principal: CustomerDTO
    claims: [
        Claim { attribute: phoneNumber }  // ERROR: phoneNumber not in CustomerDTO
    ]
}
```

---

### RealmIsDefinedIfNotAnonymous

**Type**: Constraint (Error)

**Purpose**: Ensures non-anonymous actors have a security realm for authentication.

**Guard**: `not self.isEffectiveAnonymous()`

**Rule**: Realm must be defined and non-empty for authenticated actors.

**EVL Code**:
```evl
constraint RealmIsDefinedIfNotAnonymous {
    guard: not self.isEffectiveAnonymous()
    check: self.realm.isDefined() and self.realm.trim() <> ""
    message: "Realm must be defined for non anonymous actor type: " + self.name
}
```

**Why This Matters**: The realm identifies which authentication provider or security context handles this actor type. Anonymous actors don't need authentication, so they don't require a realm.

**Valid Example**:
```
ActorType Customer {
    anonymous: false
    realm: "customer-realm"  // Required for authenticated actors
}

ActorType Guest {
    anonymous: true
    // realm not required
}
```

**Invalid Example**:
```
ActorType Customer {
    anonymous: false
    // ERROR: Missing realm for non-anonymous actor
}
```

---

### ManagedActorsUsernameOrEmailClaimIsSpecified

**Type**: Constraint (Error)

**Purpose**: Ensures managed actors have credentials for authentication.

**Guard**: `self.isEffectiveManaged()`

**Rule**: Managed actors must have either a USERNAME or EMAIL claim for login purposes.

**EVL Code**:
```evl
constraint ManagedActorsUsernameOrEmailClaimIsSpecified {
    guard: self.isEffectiveManaged()
    check: self.claims.exists(c | c.claimType == ESM!ClaimType#USERNAME or c.claimType == ESM!ClaimType#EMAIL)
    message: "Managed actor: " + self.name + " must have a USERNAME or an EMAIL claim specified."
}
```

**Why This Matters**: Managed actors are users whose accounts are managed by the system. They need a login identifier (username or email) for authentication.

**Valid Example**:
```
ActorType Customer {
    managed: true
    claims: [
        Claim { claimType: USERNAME, attribute: username }
    ]
}
```

**Invalid Example**:
```
ActorType Customer {
    managed: true
    claims: [
        Claim { claimType: UNDEFINED, attribute: customData }  // ERROR: No USERNAME or EMAIL
    ]
}
```

---

### OnlyOneEmailClaimIsDefined

**Type**: Constraint (Error)

**Purpose**: Prevents multiple email claims which would cause ambiguity.

**Rule**: At most one claim can have `claimType == EMAIL`.

**EVL Code**:
```evl
constraint OnlyOneEmailClaimIsDefined {
    check: self.claims.select(c | c.claimType == ESM!ClaimType#EMAIL).size() < 2
    message: "Only one EMAIL claim can be defined, but actor type " + self.name + " has more than one: "
        + self.claims.select(c | c.claimType == ESM!ClaimType#EMAIL).collect(c | c.attribute.eContainer.name + "." + c.attribute.name).concat(", ")
}
```

**Valid Example**:
```
ActorType Customer {
    claims: [
        Claim { claimType: EMAIL, attribute: primaryEmail }
        Claim { claimType: UNDEFINED, attribute: secondaryEmail }  // OK: UNDEFINED type
    ]
}
```

**Invalid Example**:
```
ActorType Customer {
    claims: [
        Claim { claimType: EMAIL, attribute: primaryEmail }
        Claim { claimType: EMAIL, attribute: workEmail }  // ERROR: Second EMAIL claim
    ]
}
```

---

### OnlyOneUsernameClaimIsDefined

**Type**: Constraint (Error)

**Purpose**: Prevents multiple username claims which would cause login ambiguity.

**Rule**: At most one claim can have `claimType == USERNAME`.

**EVL Code**:
```evl
constraint OnlyOneUsernameClaimIsDefined {
    check: self.claims.select(c | c.claimType == ESM!ClaimType#USERNAME).size() < 2
    message: "Only one USERNAME claim can be defined, but actor type " + self.name + " has more than one: "
        + self.claims.select(c | c.claimType == ESM!ClaimType#USERNAME).collect(c | c.attribute.eContainer.name + "." + c.attribute.name).concat(", ")
}
```

---

### AllClaimsAreReferencingDifferentAttributes

**Type**: Constraint (Error)

**Purpose**: Ensures EMAIL and UNDEFINED claims reference unique attributes.

**Rule**: Non-USERNAME claims cannot reference the same attribute as another non-USERNAME claim.

**EVL Code**:
```evl
constraint AllClaimsAreReferencingDifferentAttributes {
    check: not self.claims.select(c | c.claimType <> ESM!ClaimType#USERNAME)
        .exists(c | self.claims.select(c2 | c2.claimType <> ESM!ClaimType#USERNAME).excluding(c).exists(c2 | c2.attribute == c.attribute))
    message: "EMAIL and UNDEFINED claims of actor type: " + self.eContainer.name + " must reference different attributes,"
        + " but the following attributes are referenced by more than one claims: " + 
        self.claims.select(c | c.claimType <> ESM!ClaimType#USERNAME)
        .select(c | self.claims.select(c2 | c2.claimType <> ESM!ClaimType#USERNAME).excluding(c).exists(c2 | c2.attribute == c.attribute))
        .collect(c | c.attribute.eContainer.name + "." + c.attribute.name).asSet().concat(", ")
}
```

**Note**: USERNAME claims are excluded from this check because the same attribute might be used for both USERNAME and another claim type (e.g., email used as both username and email).

**Valid Example**:
```
ActorType Customer {
    claims: [
        Claim { claimType: USERNAME, attribute: email }
        Claim { claimType: EMAIL, attribute: email }      // OK: Same attr for USERNAME and EMAIL
        Claim { claimType: UNDEFINED, attribute: phone }  // OK: Different attr
    ]
}
```

**Invalid Example**:
```
ActorType Customer {
    claims: [
        Claim { claimType: EMAIL, attribute: contact }
        Claim { claimType: UNDEFINED, attribute: contact }  // ERROR: Same attr for two non-USERNAME claims
    ]
}
```

---

### ClaimOfMappedActorIsNotTransient

**Type**: Constraint (Error)

**Purpose**: Ensures the identifier claim is persisted in the database.

**Guard**: 
- Principal is defined and mapped
- `AtLeastOneClaimAttributeIsIdentifier` is satisfied

**Rule**: The identifier claim's attribute cannot have `memberType == TRANSIENT`.

**EVL Code**:
```evl
constraint ClaimOfMappedActorIsNotTransient {
    guard: self.principal.isDefined() and self.principal.isMapped() and self.satisfies("AtLeastOneClaimAttributeIsIdentifier")
    check: self.getIdentifierClaim().attribute.memberType <> ESM!MemberType#TRANSIENT
    message: "Claim attribute: " + self.getIdentifierClaim().attribute.name + " of mapped actor: " + self.eContainer.name + " cannot be transient."
}
```

**Why This Matters**: Transient attributes are not stored in the database. Using one as an identifier would make it impossible to look up the actor.

---

### ClaimOfMappedActorIsValidMapped

**Type**: Constraint (Error)

**Purpose**: Ensures mapped claim attributes properly resolve to identifiers.

**Guard**: Principal is mapped and identifier claim exists.

**Rule**: If the identifier claim's attribute is MAPPED and has a binding, the binding must be an identifier.

**EVL Code**:
```evl
constraint ClaimOfMappedActorIsValidMapped {
    guard: self.principal.isDefined() and self.principal.isMapped() and self.satisfies("AtLeastOneClaimAttributeIsIdentifier")
    check: (self.getIdentifierClaim().attribute.memberType == ESM!MemberType#MAPPED and 
                self.getIdentifierClaim().attribute.binding.isDefined() and
                self.getIdentifierClaim().attribute.binding.memberType == ESM!MemberType#STORED) implies 
            self.getIdentifierClaim().attribute.binding.identifier
    message: "Claim attribute: " + self.getIdentifierClaim().attribute.name + " of mapped actor: " + self.eContainer.name + " must be mapped to identifier or derived."
}
```

---

### ClaimOfMappedActorIsValidStored

**Type**: Constraint (Error)

**Purpose**: Ensures stored claim attributes are identifiers.

**Guard**: Principal is mapped and identifier claim exists.

**Rule**: If the identifier claim's attribute is STORED, it must be marked as an identifier.

**EVL Code**:
```evl
constraint ClaimOfMappedActorIsValidStored {
    guard: self.principal.isDefined() and self.principal.isMapped() and self.satisfies("AtLeastOneClaimAttributeIsIdentifier")
    check: self.getIdentifierClaim().attribute.memberType == ESM!MemberType#STORED implies 
            self.getIdentifierClaim().attribute.identifier
    message: "Claim attribute: " + self.getIdentifierClaim().attribute.name + " of  mapped actor: " + self.eContainer.name + " must be identifier or derived."
}
```

---

### PrincipalHasNoRelationsAndOperations

**Type**: Critique (Warning)

**Purpose**: Recommends principals be simple identity objects without complex features.

**Guard**: `self.principal.isDefined()`

**Rule**: Principal should have no relations and no operations.

**EVL Code**:
```evl
critique PrincipalHasNoRelationsAndOperations {
    guard: self.principal.isDefined()
    check: self.principal.getAllRelations().isEmpty() and self.principal.getAllOperations().isEmpty()
    message: "Principal of actor " + self.name + " should not have relations and operations."
}
```

**Why This Matters**: The principal represents authentication identity data. It should be a simple data structure without business logic or complex relationships. Operations and relations should be on separate views/access points.

**Good Practice**:
```
// Simple principal with only identity attributes
TransferObjectType CustomerPrincipal {
    attributes: [
        id: UUID
        username: String
        email: String
    ]
}

// Complex data in separate views accessible through accesses
TransferObjectType CustomerDashboard {
    attributes: [...]
    relations: [orders, preferences]
    operations: [updateProfile]
}
```

---

## Access Validations

**Source**: `model/src/main/epsilon/validations/accesspoint/access.evl`

Access elements define entry points that actors can use to access data in the system.

### GetterMustBeSetIfTypeIsDerived

**Type**: Constraint (Error)

**Purpose**: Ensures derived accesses have expressions to compute their values.

**Guard**: `self.accessType == ESM!AccessType#DERIVED`

**Rule**: Derived accesses must have a non-empty getter expression.

**EVL Code**:
```evl
constraint GetterMustBeSetIfTypeIsDerived {
    guard: self.accessType == ESM!AccessType#DERIVED
    check: self.getterExpression.isDefined() and self.getterExpression.trim().length() > 0
    message: "Getter expression must be set if access: " + self.name + " is derived."
}
```

**Access Types**:
- **STORED**: Direct access to a stored/mapped transfer object
- **DERIVED**: Computed access that requires a getter expression to determine the result

**Valid Example**:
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

**Invalid Example**:
```
ActorType Customer {
    accesses: [
        Access "profile" {
            accessType: DERIVED
            target: CustomerProfileDTO
            // ERROR: Missing getterExpression for DERIVED access
        }
    ]
}
```

---

### AccessTargetMustBeMapped

**Type**: Constraint (Error)

**Purpose**: Ensures access targets are mapped transfer objects that can be persisted and retrieved.

**Rule**: The access target must be a mapped transfer object type.

**EVL Code**:
```evl
constraint AccessTargetMustBeMapped {
    check: self.target.isMapped()
    message: "Access target have to be mapped : " + self.name + "."
}
```

**Why This Matters**: Access points need to return data that can be persisted and retrieved from the database. Unmapped transfer objects are transient and cannot serve as access targets.

**Valid Example**:
```
TransferObjectType DashboardDTO {
    mapping: Dashboard  // Mapped to entity
}

ActorType Customer {
    accesses: [
        Access "dashboard" { target: DashboardDTO }  // OK: DashboardDTO is mapped
    ]
}
```

**Invalid Example**:
```
TransferObjectType CalculationResult {
    // No mapping - unmapped transfer object
}

ActorType Customer {
    accesses: [
        Access "calculation" { target: CalculationResult }  // ERROR: Not mapped
    ]
}
```

---

## Summary

### Constraint Summary Table

| Element | Constraint Name | Type | Description |
|---------|----------------|------|-------------|
| ActorType | AtLeastOneClaimAttributeIsIdentifier | Error | Mapped actors need identifier claim |
| ActorType | ClaimAttributesAreMembersOfPrincipal | Error | Claims must reference principal attributes |
| ActorType | RealmIsDefinedIfNotAnonymous | Error | Non-anonymous actors need realm |
| ActorType | ManagedActorsUsernameOrEmailClaimIsSpecified | Error | Managed actors need login claim |
| ActorType | OnlyOneEmailClaimIsDefined | Error | At most one EMAIL claim |
| ActorType | OnlyOneUsernameClaimIsDefined | Error | At most one USERNAME claim |
| ActorType | AllClaimsAreReferencingDifferentAttributes | Error | Non-USERNAME claims must be unique |
| ActorType | ClaimOfMappedActorIsNotTransient | Error | Identifier claim cannot be transient |
| ActorType | ClaimOfMappedActorIsValidMapped | Error | Mapped claim binding must be identifier |
| ActorType | ClaimOfMappedActorIsValidStored | Error | Stored claim must be identifier |
| ActorType | PrincipalHasNoRelationsAndOperations | Warning | Principals should be simple |
| Access | GetterMustBeSetIfTypeIsDerived | Error | Derived access needs getter expression |
| Access | AccessTargetMustBeMapped | Error | Access target must be mapped |

### Claim Types Reference

| ClaimType | Description | Usage |
|-----------|-------------|-------|
| `USERNAME` | Login username identifier | Primary login credential |
| `EMAIL` | Email address | Login or notification |
| `UNDEFINED` | Custom claim data | Additional identity attributes |

### Helper Methods Used

- `self.isEffectiveAnonymous()` - Checks if actor is effectively anonymous
- `self.isEffectiveManaged()` - Checks if actor is effectively managed
- `self.getIdentifierClaim()` - Gets the claim used as identifier
- `self.principal.isMapped()` - Checks if principal is mapped to entity
- `self.principal.getAllAttributes()` - Gets all attributes of principal
- `self.principal.getAllRelations()` - Gets all relations of principal
- `self.principal.getAllOperations()` - Gets all operations of principal
- `self.target.isMapped()` - Checks if access target is mapped
