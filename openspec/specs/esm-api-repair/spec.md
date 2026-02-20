# esm-api-repair Specification

## Purpose
Documents the EsmUtils methods for repairing, purifying, and sorting model elements — the fix-up operations that restore consistency after structural changes like adding/removing mappings, changing relation targets, or reorganizing the model.

## Implementation
All methods are static on `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/EsmUtils.java`.

## Use Cases

### Use Case: Fix Attribute Properties

| Method | Signature | Description |
|--------|-----------|-------------|
| `fixAttributeProperties` | `DataMember fixAttributeProperties(DataMember dm)` | Fixes memberType and binding based on owner mapping state |
| `purifyAttribute` | `DataFeature purifyAttribute(DataFeature df)` | Fixes properties AND updates all UI references (DataField, DataColumn, DataFilter, Claim) |

#### Scenario: Fix attribute after mapping added
- **WHEN** `fixAttributeProperties(dataMember)` is called
- **AND** the owning TransferObjectType now has a mapping (was unmapped)
- **THEN** the DataMember's memberType SHALL be adjusted based on the new mapping context
- **AND** binding references SHALL be updated to match

#### Scenario: Purify attribute cascade
- **WHEN** `purifyAttribute(dataFeature)` is called
- **THEN** it SHALL:
  1. Call `fixAttributeProperties()` to fix the member itself
  2. Update all DataField references to use the correct DataFeatureReference
  3. Update all DataColumn references
  4. Update all DataFilter references
  5. Update all Claim references

### Use Case: Fix Relation Properties

| Method | Signature | Description |
|--------|-----------|-------------|
| `fixRelationProperties` | `RelationFeature fixRelationProperties(RelationFeature rf)` | Fixes memberType, binding, and CRUD flags based on source/target mapping |
| `purifyRelation` | `RelationFeature purifyRelation(RelationFeature rf)` | Fixes properties AND updates UI references (TabularReferenceField, ReferenceField) |

#### Scenario: Fix relation after target mapping change
- **WHEN** `fixRelationProperties(relation)` is called
- **THEN** the relation's memberType SHALL be adjusted:
  - If source is EntityType: memberType = STORED
  - If source is mapped TO and target is mapped: memberType = MAPPED, binding set
  - If source is unmapped TO: memberType = TRANSIENT
- **AND** CRUD flags SHALL be recalculated

### Use Case: Purify TransferObjectType

| Method | Signature | Description |
|--------|-----------|-------------|
| `purifyTransferObject` | `TransferObjectType purifyTransferObject(TransferObjectType tot)` | Comprehensive fix: CRUD flags + purify all attributes and relations |

#### Scenario: Purify after mapping change
- **WHEN** `purifyTransferObject(transferObject)` is called
- **THEN** it SHALL:
  1. Fix CRUD flags (createable, updateable, deleteable) based on mapping
  2. Call `purifyAttribute()` on each DataFeature
  3. Call `purifyRelation()` on each RelationFeature

### Use Case: Set Entity Abstract

| Method | Signature | Description |
|--------|-----------|-------------|
| `setEntityAbstract` | `Boolean setEntityAbstract(EntityType et, Boolean value)` | Sets abstract flag and updates references (clears composition relations targeting this entity if made abstract) |

#### Scenario: Make entity abstract
- **WHEN** `setEntityAbstract(entity, true)` is called
- **THEN** the entity's `abstract` flag SHALL be set to true
- **AND** all composition relations targeting this entity SHALL be updated (composition requires non-abstract target)

### Use Case: Sort Model Elements

| Method | Signature | Description |
|--------|-----------|-------------|
| `sortModelElements` | `void sortModelElements(Namespace element)` | Sorts namespace elements: ActorTypes first, then Packages, then EntityTypes, then other TransferObjectTypes, then rest — all alphabetically within groups |
| `sortClassFeatures` | `void sortClassFeatures(Class clazz)` | Sorts class features: attributes alphabetically, then relations alphabetically, then operations alphabetically |

#### Scenario: Sort model elements ordering
- **WHEN** `sortModelElements(namespace)` is called
- **THEN** elements SHALL be ordered:
  1. ActorTypes (alphabetical)
  2. Packages (alphabetical)
  3. EntityTypes (alphabetical)
  4. Other TransferObjectTypes (alphabetical)
  5. All remaining NamespaceElements (alphabetical)

### Use Case: Feature Reference Resolution

| Method | Signature | Description |
|--------|-----------|-------------|
| `getDataFeatureReferenceForType` | `DataFeatureReference getDataFeatureReferenceForType(TransferObjectType type, DataFeature dfLookingFor)` | Finds the DataFeatureReference in a type that matches a data feature by name |
| `getRelationFeatureReferenceForType` | `RelationFeatureReference getRelationFeatureReferenceForType(TransferObjectType type, RelationFeature rfLookingFor)` | Finds the RelationFeatureReference in a type that matches a relation by name |

These are used by fix/copy operations to map features from one type to another when the actual EMF references differ (e.g., after inheritance resolution).

### Use Case: Color/Theme Updates

| Method | Signature | Description |
|--------|-----------|-------------|
| `updatePrimaryColor` | `void updatePrimaryColor(ActorType at, String value)` | Updates primary color |
| `updateSecondaryColor` | `void updateSecondaryColor(ActorType at, String value)` | Updates secondary color |
| `updateSubtitleColor` | `void updateSubtitleColor(ActorType at, String value)` | Updates subtitle color |
| `updateBackgroundColor` | `void updateBackgroundColor(ActorType at, String value)` | Updates background color |
| `updatePaperBackgroundColor` | `void updatePaperBackgroundColor(ActorType at, String value)` | Updates paper background color |
| `updateTextPrimaryColor` | `void updateTextPrimaryColor(ActorType at, String value)` | Updates text primary color |
| `updateTextSecondaryColor` | `void updateTextSecondaryColor(ActorType at, String value)` | Updates text secondary color |

### Use Case: Operation Menu Item Sync

| Method | Signature | Description |
|--------|-----------|-------------|
| `updateOperationMenuItemOperationName` | `Boolean updateOperationMenuItemOperationName(MenuItemOperation mio, Operation op)` | Updates the operation name on a MenuItemOperation's OperationForm |
