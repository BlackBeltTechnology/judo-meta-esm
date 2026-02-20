# esm-api-validation Specification

## Purpose
Documents the EsmUtils methods for runtime type checking, member state inspection, and precondition evaluation — the utility methods used by the designer (odesign preconditions, property view visibility) and validation rules to query element properties without modifying the model.

## Implementation
All methods are static on `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/EsmUtils.java`.

## Use Cases

### Use Case: Container Type Checks

| Method | Signature | Description |
|--------|-----------|-------------|
| `isInEntityType` | `boolean isInEntityType(EObject self)` | Container is an EntityType |
| `isInTransferObjectType` | `boolean isInTransferObjectType(EObject self)` | Container is a TransferObjectType but NOT EntityType |
| `isMemberInEntityType` | `boolean isMemberInEntityType(DataFeatureReference dfr)` | Member's container is EntityType |
| `isMemberInEntityType` | `boolean isMemberInEntityType(RelationFeatureReference rfr)` | Member's container is EntityType |
| `isMemberInEntityType` | `boolean isMemberInEntityType(Operation op)` | Operation's container is EntityType |
| `isMemberInTransferObjectType` | `boolean isMemberInTransferObjectType(DataFeatureReference dfr)` | Member's container is TO (not EntityType) |
| `isMemberInTransferObjectType` | `boolean isMemberInTransferObjectType(RelationFeatureReference rfr)` | Member's container is TO (not EntityType) |
| `isMemberInTransferObjectType` | `boolean isMemberInTransferObjectType(Operation op)` | Operation's container is TO (not EntityType) |

### Use Case: MemberType Checks

| Method | Signature | Description |
|--------|-----------|-------------|
| `hasMemberType` | `boolean hasMemberType(DataFeatureReference dfr, MemberType mt)` | Data member has specific MemberType |
| `hasMemberType` | `boolean hasMemberType(RelationFeatureReference rfr, MemberType mt)` | Relation member has specific MemberType |
| `isMappedAndReadOnly` | `boolean isMappedAndReadOnly(DataFeatureReference dfr)` | Member is MAPPED and read-only |
| `isMappedAndEditable` | `boolean isMappedAndEditable(DataFeatureReference dfr)` | Member is MAPPED and editable |

### Use Case: Query Checks

| Method | Signature | Description |
|--------|-----------|-------------|
| `isMemberQuery` | `boolean isMemberQuery(DataFeatureReference dfr)` | Data member is a query |
| `isMemberQuery` | `boolean isMemberQuery(RelationFeatureReference rfr)` | Relation member is a query |
| `isMemberNotQuery` | `boolean isMemberNotQuery(DataFeatureReference dfr)` | Data member is NOT a query |
| `isMemberNotQuery` | `boolean isMemberNotQuery(RelationFeatureReference rfr)` | Relation member is NOT a query |
| `isNotQueryInTransferObjectType` | `boolean isNotQueryInTransferObjectType(DataFeatureReference dfr)` | Not a query AND in TO (not entity) |
| `isNotQueryInTransferObjectType` | `boolean isNotQueryInTransferObjectType(RelationFeatureReference rfr)` | Not a query AND in TO (not entity) |
| `isNotQueryInEntityType` | `boolean isNotQueryInEntityType(DataFeatureReference dfr)` | Not a query AND in entity |
| `isNotQueryInEntityType` | `boolean isNotQueryInEntityType(RelationFeatureReference rfr)` | Not a query AND in entity |

### Use Case: Operation Type Checks

| Method | Signature | Description |
|--------|-----------|-------------|
| `hasOperationType` | `boolean hasOperationType(OperationReference or, OperationType ot)` | Operation has specific OperationType |
| `isOperationTypeStaticOrInstance` | `boolean isOperationTypeStaticOrInstance(OperationReference or)` | Operation is STATIC or INSTANCE |
| `isMemberInitializer` | `boolean isMemberInitializer(OperationReference or)` | Operation is an initializer |

### Use Case: Feature Property Checks

| Method | Signature | Description |
|--------|-----------|-------------|
| `isMemberRequired` | `boolean isMemberRequired(DataFeatureReference dfr)` | Data member is required |
| `isMemberIdentifier` | `boolean isMemberIdentifier(DataFeatureReference dfr)` | Data member is an identifier |
| `isMemberLowerPositive` | `boolean isMemberLowerPositive(RelationFeatureReference rfr)` | Relation has lower > 0 |
| `isMemberReverseCascadeDelete` | `boolean isMemberReverseCascadeDelete(RelationFeatureReference rfr)` | Relation has reverse cascade delete |
| `hasDataType` | `boolean hasDataType(EObject self)` | DataMember has non-null dataType |
| `hasRelationTarget` | `boolean hasRelationTarget(EObject self)` | RelationFeature has non-null target |

### Use Case: UI Element Type Checks

| Method | Signature | Description |
|--------|-----------|-------------|
| `isContainerType` | `boolean isContainerType(EObject self)` | Self is a Container |
| `isTabularType` | `boolean isTabularType(EObject self)` | Self is a Tabular |
| `isContainerOrSwitchView` | `boolean isContainerOrSwitchView(EObject self)` | Self is Container or SwitchView |
| `isWidgetNotInTableOperation` | `boolean isWidgetNotInTableOperation(EObject self)` | Widget is NOT inside a TableOperation |
| `isNotInTableOperation` | `boolean isNotInTableOperation(EObject self)` | Element is NOT in a TableOperation container |
| `isTabularReferenceFieldWithTargetTable` | `boolean isTabularReferenceFieldWithTargetTable(EObject self)` | TabularReferenceField's relation target has a table |
| `isOperationBulk` | `Boolean isOperationBulk(OperationForm of)` | OperationForm is for a bulk TableOperation |

### Use Case: Model Mode Check

| Method | Signature | Description |
|--------|-----------|-------------|
| `isAdvancedMode` | `boolean isAdvancedMode(EObject self)` | Model has `advanced = true` |

### Use Case: Reference Usage Checks

| Method | Signature | Description |
|--------|-----------|-------------|
| `isReferred` | `boolean isReferred(Primitive primitive)` | At least one PrimitiveTypedElement references this Primitive |
| `isReferred` | `boolean isReferred(Unit unit)` | At least one MeasuredType references this Unit |
| `isReferred` | `boolean isReferred(Measure measure)` | At least one MeasuredType references a Unit of this Measure |
| `isRegex` | `boolean isRegex(String regex)` | Whether the string is a valid Java regex |

### Use Case: Naming Checks

| Method | Signature | Description |
|--------|-----------|-------------|
| `isUniqueName` | `boolean isUniqueName(NamedElement element)` | Name is unique in its container (case-insensitive) |
| `isUniqueNameInClass` | `boolean isUniqueNameInClass(NamedElement element, Class clazz)` | Name is unique in a specific class |
| `isNameEmpty` | `boolean isNameEmpty(NamedElement self)` | Name is null, empty, or whitespace |
| `getUniqueName` | `String getUniqueName(NamedElement element)` | Generate a unique name (metaclass prefix + counter) |
| `getUniqueName` | `String getUniqueName(ReferenceTypedElement element)` | Unique name based on target type name |
| `getUniqueName` | `String getUniqueName(Class clazz)` | Unique name for a class |
| `getNextOrdinal` | `int getNextOrdinal(EnumerationMember member)` | Next available ordinal in enumeration |
