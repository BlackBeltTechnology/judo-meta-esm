# esm-api-display Specification

## Purpose
Documents the EsmUtils methods for generating display labels, tooltips, fully qualified names, and other user-facing text representations of ESM model elements. These methods are used by the designer UI (tree labels, property views, diagram labels) and by code generation.

## Implementation
All methods are static on `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/EsmUtils.java`.

## Use Cases

### Use Case: Fully Qualified Names

| Method | Signature | Description |
|--------|-----------|-------------|
| `getNamespaceElementFQName` | `String getNamespaceElementFQName(NamespaceElement ne)` | FQName with `::` separator (e.g., `"com::sales::Order"`) |
| `getTransferOperationFQName` | `String getTransferOperationFQName(Operation op)` | Owner FQName + `.` + operation name |
| `getOneWayRelationFQName` | `String getOneWayRelationFQName(OneWayRelationMember rel)` | Owner FQName + `.` + relation name |
| `getTwoWayRelationFQName` | `String getTwoWayRelationFQName(TwoWayRelationMember rel)` | Owner FQName + `.` + relation name |
| `getDataMemberFQName` | `String getDataMemberFQName(DataMember dm)` | Owner FQName + `.` + member name |
| `getAccessFQName` | `String getAccessFQName(Access access)` | ActorType FQName + `.` + access name |

#### Constants
- `NAMESPACE_SEPARATOR` = `"::"` — separates namespace levels
- `OPERATION_SEPARATOR` = `"."` — separates type from operation
- `FEATURE_SEPARATOR` = `"."` — separates type from feature

### Use Case: Display Labels for Visual Elements

| Method | Signature | Description |
|--------|-----------|-------------|
| `getVisualElementDisplayLabel` | `String getVisualElementDisplayLabel(EObject self)` | Display label for any VisualElement |
| `getColumnDisplayLabel` | `String getColumnDisplayLabel(EObject self)` | Display label for a Column |
| `getFilterDisplayLabel` | `String getFilterDisplayLabel(EObject self)` | Display label for a Filter |
| `getQueryFeatureQueryDisplayLabel` | `String getQueryFeatureQueryDisplayLabel(EObject self)` | Display label for a QueryFeature |

### Use Case: Member Display Labels (with container context)

These methods produce labels that include the container type name, useful in property views and cross-references.

| Method | Signature | Description |
|--------|-----------|-------------|
| `getMemberDisplayLabelWithContainer` | `String getMemberDisplayLabelWithContainer(DataFeatureReference dfr)` | `"ContainerType.memberName"` style label |
| `getMemberDisplayLabelWithContainer` | `String getMemberDisplayLabelWithContainer(RelationFeatureReference rfr)` | `"ContainerType.memberName"` style label |
| `getMemberQueryDisplayLabelWithContainer` | `String getMemberQueryDisplayLabelWithContainer(DataFeatureReference dfr)` | Query-specific display label |
| `getMemberQueryDisplayLabelWithContainer` | `String getMemberQueryDisplayLabelWithContainer(RelationFeatureReference rfr)` | Query-specific display label |
| `getMemberSimpleDisplayLabelWithContainer` | `String getMemberSimpleDisplayLabelWithContainer(RelationFeatureReference rfr)` | Simple display label with container |

### Use Case: Properties Panel Labels

| Method | Signature | Description |
|--------|-----------|-------------|
| `getPropertiesLabel` | `String getPropertiesLabel(NamedElement self)` | FQName label for properties panel |
| `getPropertiesLabelEffective` | `String getPropertiesLabelEffective(VisualElement self)` | Effective label for properties panel |
| `getSupertypesLabel` | `String getSupertypesLabel(NamedElement self)` | Label showing supertypes |
| `getMemberPropertiesLabel` | `String getMemberPropertiesLabel(RelationFeatureReference rfr)` | FQName + CRUD label |
| `getMemberCRUDLabel` | `String getMemberCRUDLabel(RelationFeatureReference rfr)` | FQName + CRUD capabilities label |
| `getMemberPropertiesLabelSimple` | `String getMemberPropertiesLabelSimple(DataFeatureReference dfr)` | FQName only |
| `getMemberPropertiesLabelSimple` | `String getMemberPropertiesLabelSimple(RelationFeatureReference rfr)` | FQName only |
| `getMemberPropertiesLabelDisplay` | `String getMemberPropertiesLabelDisplay(DataFeatureReference dfr)` | Display label |
| `getMemberPropertiesLabelDisplay` | `String getMemberPropertiesLabelDisplay(RelationFeatureReference rfr)` | Display label |

### Use Case: Relation Property Labels

| Method | Signature | Description |
|--------|-----------|-------------|
| `getRelationTargetFQName` | `String getRelationTargetFQName(EObject self)` | Target class FQName (or empty) |
| `getRelationUpperLabelOrNA` | `String getRelationUpperLabelOrNA(EObject self)` | Upper cardinality label (or "N/A") |
| `getRelationLowerLabelOrNA` | `String getRelationLowerLabelOrNA(EObject self)` | Lower cardinality label (or "N/A") |
| `getRelationUpdateableOrNA` | `String getRelationUpdateableOrNA(EObject self)` | Updateable flag (or "N/A") |
| `getRelationDeleteableOrNA` | `String getRelationDeleteableOrNA(EObject self)` | Deleteable flag (or "N/A") |
| `getRelationCreateableOrNA` | `String getRelationCreateableOrNA(EObject self)` | Createable flag (or "N/A") |
| `getCascadeDeleteLabel` | `String getCascadeDeleteLabel(RelationFeatureReference rfr)` | Cascade delete label |
| `getPartnerLineDisplayLabel` | `String getPartnerLineDisplayLabel(RelationFeatureReference rfr)` | Partner line label for two-way relations |

### Use Case: Contextual Labels

Labels that adapt based on whether the element is in the same container as the view context.

| Method | Signature | Description |
|--------|-----------|-------------|
| `getContextualName` | `String getContextualName(NamedElement self, EObject view)` | Prefixes `"..."` if element is in a different container than the view |
| `getContextualDisplayLabel` | `String getContextualDisplayLabel(EObject self, EObject view)` | Contextual display label with ellipsis prefix |

### Use Case: Tooltips

| Method | Signature | Description |
|--------|-----------|-------------|
| `getTooltip` | `String getTooltip(PrimitiveTypedElement element)` | Tooltip showing type info (type name, constraints) |
| `getTooltipForDataMember` | `String getTooltipForDataMember(DataMember member)` | Extended tooltip for data members |

### Use Case: Text Utilities

| Method | Signature | Description |
|--------|-----------|-------------|
| `toBooleanLabel` | `String toBooleanLabel(Boolean value)` | Converts to localized "Yes"/"No" |
| `toOptionalName` | `String toOptionalName(Object candidate)` | Name if not null, otherwise empty string |
| `toDisplayCase` | `String toDisplayCase(Object candidate)` | Lowercase with first letter uppercase |
| `getFilterOperationTypeCaption` | `String getFilterOperationTypeCaption(FilterOperationType fot)` | Human-readable caption for filter operations |

### Use Case: Description Accessors

| Method | Signature | Description |
|--------|-----------|-------------|
| `getDataFeatureReferenceDescription` | `String getDataFeatureReferenceDescription(EObject self)` | Documentation text from the referenced DataMember |
| `getRelationFeatureReferenceDescription` | `String getRelationFeatureReferenceDescription(EObject self)` | Documentation text from the referenced RelationFeature |
| `getContainerTransferObjectTypeFQName` | `String getContainerTransferObjectTypeFQName(EObject self)` | FQName of the containing TransferObjectType |
| `getNamedElementFQName` | `String getNamedElementFQName(Object candidate)` | Generic FQName for any NamedElement candidate |
