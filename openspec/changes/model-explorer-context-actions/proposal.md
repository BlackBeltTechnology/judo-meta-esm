## Why

The Model Explorer currently lacks context menu actions for common operations. Users must navigate to diagrams to perform actions like adding attributes or deleting elements, even when they've already located the element in the tree. This creates unnecessary friction and context-switching in the modeling workflow.

## What Changes

### Context Menu Actions via `EsmContextMenuActionProvider`

**Model and Package elements:**
- New > Package, Entity, Transfer Object, Enumeration
- Delete Package (for packages only)

**EntityType elements:**
- Locate in Diagrams
- New > Attribute, One-way Relation, Bidirectional Relation, Operation
- Add transfer object (creates mapped TransferObjectType)
- Show entities > Show all related entities, Show all supertypes, Show all subtypes
- Show mapping transfer objects
- Move element (to different namespace)
- Sort attributes, relations and operations
- Delete Entity

**TransferObjectType elements:**
- Locate in Diagrams
- New > Attribute, One-way Relation, Bidirectional Relation, Operation
- Open > View/Edit Page, Form Page, Table Page (creates if not exists)
- Add features to representations
- Show transfer objects > Show all related transfer objects, Show all supertypes, Show all subtypes
- Show mapped entity (for mapped transfer objects)
- Move element (to different namespace)
- Sort attributes, relations and operations
- Delete Transfer Object

**EnumerationType elements:**
- Locate in Diagrams
- Add Enum Member
- Delete Enumeration

**ActorType (Menu) elements:**
- Open Menu Editor
- Locate in Diagrams
- Delete Actor

**Annotation elements:**
- Locate in Diagrams
- Delete Annotation

**Virtual folder nodes (Attributes, Relations, Operations):**
- Add Attribute (on Attributes folder)
- Add One-way Relation, Add Bidirectional Relation (on Relations folder)
- Add Operation (on Operations folder)

**Feature elements (DataMember, RelationFeature, Operation, EnumerationMember):**
- Delete actions for each feature type

**Page types (TransferObjectView, TransferObjectForm, TransferObjectTable):**
- Open (navigates to corresponding diagram)

### Bug Fixes
- Fixed `isInTransferObjectType()` to exclude EntityType (EntityType extends TransferObjectType), fixing duplicated dialog fields
- Fixed derived feature display in Model Explorer:
  - Added "/" prefix for derived attributes and relations
  - Use `attribute_ro.png` icon for derived attributes (same as Sirius)
  - Use `derived-aggregation.png`/`derived-association.png` for derived relations

## Capabilities

### New Capabilities
- `model-explorer-context-actions`: Context menu actions for Model Explorer tree elements including:
  - Locate in diagrams with diagram selection
  - Create elements (Package, Entity, Transfer Object, Enumeration, features)
  - Delete elements with confirmation
  - Open page editors from TransferObjectType
  - Sirius-specific actions (Show related, Move element, Sort features, Add to representations)

### Modified Capabilities
- `EsmUtils.isInTransferObjectType()`: Now excludes EntityType to fix dialog duplication
- `EsmNavigatorLabelProvider`: Added proper derived feature display (icons and "/" prefix)

## Impact

- **UI**: New context menu entries in Model Explorer for supported element types
- **Code**: 
  - New `EsmContextMenuActionProvider` class in designer plugin
  - Updated `EsmNavigatorLabelProvider` for derived feature display
  - Fixed `EsmUtils.isInTransferObjectType()` 
- **Dependencies**: Reuses existing Services.java and EsmUtils methods
- **User workflow**: Non-breaking addition; provides shortcuts for operations already available in diagrams
