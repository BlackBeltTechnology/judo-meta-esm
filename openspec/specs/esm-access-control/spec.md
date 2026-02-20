# esm-access-control Specification

## Purpose
Defines the access control and actor system of the ESM metamodel — how actors (users and systems) are defined, how they access data through access points, how claims establish identity, and how the menu system organizes navigation. This package bridges the domain model (entities/transfer objects) with the user-facing application.

## Architecture

```
ActorType (NamespaceElement)
├── kind: ActorKind (HUMAN / SYSTEM)
├── realm, anonymous, managed
├── principal → TransferObjectType      (bidirectional: TO.actorType)
├── claims: Claim [0..*]               (containment)
│   └── attribute → DataMember          (identity attribute)
├── accesses: Access [0..*]             (containment)
│   └── target → TransferObjectType     (what data is accessible)
├── menuItems: MenuItem [0..*]          (containment)
│   ├── MenuItemAccess                  (link to Access)
│   ├── MenuItemGroup                   (folder with children)
│   └── MenuItemOperation              (link to Operation)
└── theme properties (colors, icons, titles)
```

### Key Relationships

```
ActorType ──accesses──► Access ──target──► TransferObjectType
    │                                          │
    │ ◄──principal──► TransferObjectType        │
    │                                          │
    └──menuItems──► MenuItem                    │
                    ├── MenuItemAccess ──► Access ──► (same TO)
                    ├── MenuItemGroup ──► [MenuItem...]
                    └── MenuItemOperation ──► Operation
```

## Requirements

### Requirement: ActorType
The `ActorType` class SHALL define a user or system that interacts with the application.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `kind` | ActorKind | 1..1 | HUMAN | Whether actor is human or automated |
| `realm` | EString | 1..1 | DEFAULT | Authentication realm |
| `anonymous` | EBoolean | 1..1 | true | Whether access is anonymous |
| `managed` | EBoolean | 1..1 | true | Whether identity is managed by the system |
| `defaultLanguage` | EString | 0..1 | en-US | Default locale |
| `applicationTitle` | EString | 0..1 | - | Application title |
| `applicationIcon` | EString | 0..1 | - | Application icon (MDI icon name) |
| `applicationLogo` | EString | 0..1 | - | Application logo |
| `applicationBackgroundImage` | EString | 0..1 | - | Background image |
| `supportGuestAccess` | EBoolean | 0..1 | false | Whether guest access is supported |
| `menuOrientation` | MenuOrientation | 0..1 | VERTICAL | Menu layout direction |

#### Theme Color Attributes
| Attribute | Default | Description |
|-----------|---------|-------------|
| `primaryColor` | #3C4166FF | Primary brand color |
| `secondaryColor` | #E7501DFF | Secondary accent color |
| `subtitleColor` | #8C8C8C | Subtitle text color |
| `backgroundColor` | #FAFAFAFF | Application background |
| `paperBackgroundColor` | #FFFFFFFF | Card/paper background |
| `textPrimaryColor` | #17191DFF | Primary text color |
| `textSecondaryColor` | #434448FF | Secondary text color |

#### References
| Reference | Target | Containment | Multiplicity | Description |
|-----------|--------|-------------|--------------|-------------|
| `principal` | TransferObjectType | no | 0..1 | User identity type (bidirectional with TO.actorType) |
| `claims` | Claim | yes | 0..* | Identity claims |
| `accesses` | Access | yes | 0..* | Data access points |
| `menuItems` | MenuItem | yes | 0..* | Top-level menu items |

### Requirement: ActorType validation rules

#### Scenario: Realm required for non-anonymous actors
- **GIVEN** an ActorType with `anonymous = false`
- **THEN** `realm` SHALL be defined (EVL: `RealmIsDefinedIfNotAnonymous`)

#### Scenario: Managed actors must have username or email claim
- **GIVEN** an ActorType with `managed = true`
- **THEN** it SHALL have at least one Claim of type USERNAME or EMAIL (EVL: `ManagedActorsUsernameOrEmailClaimIsSpecified`)

#### Scenario: At least one claim must be an identifier
- **GIVEN** an ActorType with claims
- **THEN** at least one claim SHALL reference an identifier DataMember (EVL: `AtLeastOneClaimAttributeIsIdentifier`)

#### Scenario: Claim attributes must be principal members
- **GIVEN** an ActorType with claims
- **THEN** each claim's attribute SHALL be a member of the principal TransferObjectType (EVL: `ClaimAttributesAreMembersOfPrincipal`)

#### Scenario: Only one email/username claim allowed
- **GIVEN** an ActorType
- **THEN** it SHALL have at most one EMAIL claim (EVL: `OnlyOneEmailClaimIsDefined`)
- **AND** at most one USERNAME claim (EVL: `OnlyOneUsernameClaimIsDefined`)

#### Scenario: Claims must reference different attributes
- **GIVEN** an ActorType with multiple claims
- **THEN** EMAIL and UNDEFINED claims SHALL reference different attributes (EVL: `AllClaimsAreReferencingDifferentAttributes`)

#### Scenario: Principal should not have relations and operations
- **GIVEN** an ActorType with a principal
- **THEN** the principal TransferObjectType SHOULD NOT have relations and operations (EVL critique: `PrincipalHasNonRelationsAndOperations`)

### Requirement: Claim
The `Claim` class SHALL define an identity attribute claim for authentication.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `claimType` | ClaimType | 1..1 | UNDEFINED | Claim classification |

#### ClaimType Enum
| Value | Meaning |
|-------|---------|
| `UNDEFINED` | General purpose claim |
| `EMAIL` | Email address claim |
| `USERNAME` | Username claim |

#### References
| Reference | Target | Multiplicity | Description |
|-----------|--------|--------------|-------------|
| `attribute` | DataMember | 1..1 | The principal attribute this claim maps to |

#### Scenario: Claim of mapped actor with stored identifier
- **GIVEN** a mapped ActorType's identifier claim referencing a STORED attribute
- **THEN** the attribute SHALL be an identifier (EVL: `ClaimOfMappedActorIsValidStored`)

#### Scenario: Claim of mapped actor with mapped identifier
- **GIVEN** a mapped ActorType's identifier claim referencing a MAPPED attribute
- **THEN** the attribute SHALL be mapped to an identifier or derived (EVL: `ClaimOfMappedActorIsValidMapped`)

#### Scenario: Claim cannot reference transient attribute
- **GIVEN** a mapped ActorType's identifier claim
- **THEN** it SHALL NOT reference a TRANSIENT attribute (EVL: `ClaimOfMappedActorIsNotTransient`)

### Requirement: Access
The `Access` class SHALL define a data access point from an ActorType to a TransferObjectType. It extends `ReferenceTypedElement`, giving it a target type and cardinality.

#### Attributes
| Attribute | Type | Multiplicity | Default | Description |
|-----------|------|--------------|---------|-------------|
| `accessType` | AccessType | 1..1 | ALL | Whether all instances or derived subset |
| `getterExpression` | ReferenceExpression | 0..1 | - | Query expression (for DERIVED) |

#### AccessType Enum
| Value | Meaning |
|-------|---------|
| `ALL` | Access to all instances of the target type |
| `DERIVED` | Access to a computed subset |

#### Scenario: Derived access must have getter
- **GIVEN** an Access with accessType DERIVED
- **THEN** `getterExpression` SHALL NOT be empty (EVL: `GetterMustBeSetIfTypeIsDerived`)

#### Scenario: Access target must be mapped
- **GIVEN** an Access
- **THEN** its target TransferObjectType SHALL have a mapping (EVL: `AccessTargetMustBeMapped`)

### Requirement: Menu system
The menu system SHALL organize navigation for HUMAN actors through a tree of MenuItems.

#### MenuItem (abstract)
| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `label` | EString | - | Display label (inherited from VisualElement) |
| `iconName` | EString | - | Icon name (inherited from VisualElement) |
| `hidden` | EBoolean | false | Whether the menu item is hidden |

#### MenuItemAccess
Links to an Access, providing navigation to its target type.

| Reference | Target | Description |
|-----------|--------|-------------|
| `access` | Access | The access point this menu item navigates to |

#### MenuItemGroup
A folder containing child menu items (recursive).

| Reference | Target | Multiplicity | Description |
|-----------|--------|--------------|-------------|
| `menuItems` | MenuItem | 0..* | Child menu items (bidirectional with MenuItem.menuGroup) |

#### MenuItemOperation
Links to an Operation, providing an action in the menu.

| Reference | Target | Description |
|-----------|--------|-------------|
| `targetOperation` | Operation | The operation to invoke |
| `targetAccess` | Access | Optional access context |
| `targetTransferObjectType` | TransferObjectType | The type to operate on |
| `operationForm` | OperationForm | Contained operation form (containment) |

#### Scenario: Menu item should have label or icon
- **GIVEN** a MenuItem
- **THEN** it SHOULD have a label or iconName defined (EVL critique: `MenuItemHasLabelOrIcon`)

### Requirement: Actor type exposure graph
The system SHALL determine all TransferObjectTypes and RelationFeatures accessible from an ActorType by traversing the access → relation → operation graph.

#### Scenario: Human actor exposure
- **GIVEN** a HUMAN ActorType
- **THEN** `getAllTransferObjectTypesExposedByActorType()` SHALL return all types reachable through:
  - Direct Access targets
  - Relation targets of exposed types (recursively)
  - Operation input/output types of exposed types (recursively)

#### Scenario: Human vs system exposure check
- **GIVEN** a TransferObjectType
- **THEN** `isExposedByHumanActorKind()` SHALL return true if any HUMAN actor exposes it
- **AND** `isExposedBySystemActorKind()` SHALL return true if any SYSTEM actor exposes it
