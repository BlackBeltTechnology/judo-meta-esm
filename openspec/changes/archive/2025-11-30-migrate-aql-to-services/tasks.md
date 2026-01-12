## 1. Analysis & Preparation

- [x] 1.1 Export all unique AQL expressions to a tracking file
- [x] 1.2 **Decode XML entities** in extracted expressions (`&lt;` → `<`, `&gt;` → `>`, etc.)
- [x] 1.3 Categorize expressions by type (conditional, collection, type-op, etc.)
- [x] 1.4 Identify expressions with >3 occurrences for prioritization
- [x] 1.5 Create expression-to-service mapping spreadsheet

## 2. High-Frequency Pattern Migration

- [x] 2.1 Add `toBooleanLabel(Boolean)` service for `if candidate then 'Yes' else 'No' endif` (61 uses migrated)
- [x] 2.2 Add `toOptionalName(Object)` service for `if candidate <> null then candidate.name else '' endif` (21 uses migrated)
- [x] 2.3 Add `getVisualElementDisplayLabel()` for `oclAsType(ui::VisualElement).getDisplayLabel()` (32 uses migrated)
- [x] 2.4 Add `toDisplayCase(Object)` for `candidate.toString().toLower().toUpperFirst()` (26 uses migrated)
- [x] 2.5 Add `isNameEmpty()` for `self.name.trim().size() == 0` (26 uses migrated)
- [x] 2.6 Replace expressions in odesign with new service calls
- [ ] 2.7 Test affected diagram elements

## 3. Precondition Expression Migration

- [x] 3.1 Identify all `preconditionExpression` with complex logic
- [x] 3.2 Add `is*` and `can*` service methods for preconditions
- [x] 3.3 Replace precondition expressions with service calls (27 uses migrated)
- [ ] 3.4 Test tool availability in all diagram contexts

## 4. Candidate Expression Migration

- [x] 4.1 Identify all `candidatesExpression` with collection operations
- [x] 4.2 Add `get*Candidates` service methods
- [x] 4.3 Replace candidate expressions with service calls (20 uses migrated)
- [ ] 4.4 Test dropdown/selection behaviors

## 5. Label Expression Migration

- [x] 5.1 Identify all computed `labelExpression` with conditionals
- [x] 5.2 Add `get*Label` service methods
- [x] 5.3 Replace label expressions with service calls (51 uses migrated)
- [ ] 5.4 Verify label rendering in diagrams

## 6. Collection Operation Migration

- [x] 6.1 Identify complex `->select()`, `->collect()`, `->sortedBy()` chains
- [x] 6.2 Add service methods encapsulating collection logic
- [x] 6.3 Replace collection expressions with service calls (24 uses migrated)
- [ ] 6.4 Test data retrieval behaviors

## 7. Type Operation Migration

- [x] 7.1 Identify repeated `oclAsType()` + method call patterns
- [x] 7.2 Add typed wrapper services (avoid runtime casting in AQL)
- [x] 7.3 Replace type operation expressions with service calls (156 uses migrated)
- [ ] 7.4 Verify type-specific behaviors

## 8. Validation & Testing

- [x] 8.1 Run clean compile on all modules
- [x] 8.2 XML validation of esm.odesign
- [x] 8.3 Run model-test suite
- [x] 8.4 Fix AQL service method signatures (added `EObject self` parameter to candidateDisplayExpression methods)
- [ ] 8.5 Manual testing of diagram representations (requires Eclipse)
- [ ] 8.6 Manual testing of tree representations (requires Eclipse)
- [ ] 8.7 Manual testing of table representations (requires Eclipse)

## 9. Documentation

- [x] 9.1 Add inline JavaDoc to all new service methods
- [x] 9.2 Update tasks.md with migration summaries
- [x] 9.3 Document migration patterns for future reference

## Summary of Phase 2 Migration

| Service Method | Original AQL Expression | Uses Migrated |
|----------------|------------------------|---------------|
| `toBooleanLabel(Boolean)` | `if candidate then 'Yes' else 'No' endif` | 61 |
| `toOptionalName(Object)` | `if candidate <> null then candidate.name else '' endif` | 21 |
| `getVisualElementDisplayLabel()` | `self.oclAsType(ui::VisualElement).getDisplayLabel()` | 32 |
| `toDisplayCase(Object)` | `candidate.toString().toLower().toUpperFirst()` | 26 |
| `isNameEmpty()` | `self.name.trim().size() == 0` | 26 |
| **Total** | | **166** |

Additional service methods added but not yet migrated in odesign:
- `getDataFeatureMember(EObject)` - for DataFeatureReference.getMember() casts
- `getRelationFeatureMember(EObject)` - for RelationFeatureReference.getMember() casts
- `isContainer(EObject)` - for oclIsKindOf(ui::Container) checks
- `isTabular(EObject)` - for oclIsKindOf(ui::Tabular) checks
- `isHumanActor(ActorType)` - for ActorKind.HUMAN checks
- `isInTransferObjectType(EObject)` - for container type checks
- `isAdvancedMode(EObject)` - for model.advanced checks
- `isWidgetNotInTableOperation(EObject)` - for combined Widget/TableOperation checks
- `isMappedAndReadOnly(DataFeatureReference)` - for mapped and read-only checks
- `getDataMemberDisplayLabel(Object)` - for DataMember display label
- `getRelationFeatureSimpleDisplayLabel(Object)` - for RelationFeature display label

## Summary of Phase 3 Migration (Preconditions)

| Service Method | Original AQL Expression | Uses Migrated |
|----------------|------------------------|---------------|
| `isInEntityType()` | `self.eContainer().oclIsTypeOf(structure::EntityType)` | 7 |
| `isNotQueryInTransferObjectType()` | `not self.getMember().isQuery and self.getMember().eContainer().oclIsTypeOf(structure::TransferObjectType)` | 5 |
| `isMemberInTransferObjectType()` | `self.getMember().eContainer().oclIsTypeOf(structure::TransferObjectType)` | 4 |
| `isMemberInEntityType()` | `self.getMember().eContainer().oclIsTypeOf(structure::EntityType)` | 5 |
| `isMappedAndEditable()` | `self.getMember().memberType == structure::MemberType::MAPPED and not self.getMember().isReadOnly()` | 2 |
| `isNotInTableOperation()` | `not self.eContainer().oclIsKindOf(ui::TableOperation)` | 2 |
| `isMemberQuery()` | `self.getMember().isQuery` | 2 |
| **Total** | | **27** |

Additional precondition service methods added:
- `isMemberInTransferObjectType(RelationFeatureReference)` - overload for relation references
- `isMemberInEntityType(RelationFeatureReference)` - overload for relation references
- `isNotQueryInTransferObjectType(RelationFeatureReference)` - overload for relation references
- `isNotQueryInEntityType(DataFeatureReference/RelationFeatureReference)` - for entity type checks
- `hasMemberType(DataFeatureReference, MemberType)` - generic member type check
- `isMemberNotQuery(DataFeatureReference/RelationFeatureReference)` - negation helper

## Summary of Phase 4 Migration (Candidate Expressions)

| Service Method | Original AQL Expression | Uses Migrated |
|----------------|------------------------|---------------|
| `getRelationBindingCandidates()` | Complex getMappableRelations()->select()->sortedBy()->excluding()->prepend() | 5 |
| `getAttributeBindingCandidates()` | Complex getMappableAttributes()->select()->sortedBy()->excluding()->prepend() | 4 |
| `getTransferObjectTypesAndNamespaces()` | `getAllInstancesOf(TransferObjectType)->concat(getAllInstancesOf(Namespace))` | 4 |
| `getEntityTypesAndNamespaces()` | `getAllInstancesOf(EntityType)->concat(getAllInstancesOf(Namespace))` | 2 |
| `getSortedPrimitives()` | `getAllInstancesOf(Primitive)->sortedBy(getFQName())` | 3 |
| `getCardinalityOptions()` | `if memberType == DERIVED then Sequence{'0..1', '0..*'} else Sequence{'0..1', '1..1', '0..*'} endif` | 2 |
| **Total** | | **20** |

## Summary of Phase 5 Migration (Label Expressions)

| Service Method | Original AQL Expression | Uses Migrated |
|----------------|------------------------|---------------|
| `getColumnDisplayLabel()` | `self.oclAsType(ui::Column).getDisplayLabel()` | 9 |
| `getMemberDisplayLabelWithContainer()` | `self.getMember().getDisplayLabel() + ' from ' + container.name` | 5 |
| `getMemberQueryDisplayLabelWithContainer()` | `self.getMember().getQueryDisplayLabel() + ' from ' + container.name` | 4 |
| `getPropertiesLabelEffective()` | `'Properties of ' + self.getEffectiveLabel()` | 4 |
| `getMemberPropertiesLabel()` | `'Properties of ' + self.getMember().getFQName() + ' ' + getCRUDLabel()` | 4 |
| `getPropertiesLabel()` | `'Properties of ' + self.getFQName()` | 3 |
| `getMemberPropertiesLabelSimple()` | `'Properties of ' + self.getMember().getFQName()` | 3 |
| `getFilterDisplayLabel()` | `self.oclAsType(ui::Filter).getDisplayLabel()` | 2 |
| `getQueryFeatureQueryDisplayLabel()` | `self.oclAsType(structure::QueryFeature).getQueryDisplayLabel()` | 2 |
| `getMemberSimpleDisplayLabelWithContainer()` | `self.getMember().getSimpleDisplayLabel() + ' from ' + container.name` | 2 |
| `getMemberPropertiesLabelDisplay()` | `'Properties of ' + self.getMember().getDisplayLabel()` | 2 |
| `getMemberCRUDLabel()` | `'CRUD of ' + self.getMember().getFQName() + ' ' + getCRUDLabel()` | 2 |
| `getRelationTargetFQName()` | `if oclIsKindOf(RelationFeature) then target.getFQName() else '' endif` | 1 |
| `getRelationUpperLabelOrNA()` | `if oclIsKindOf(RelationFeature) then getUpperLabel() else 'N/A' endif` | 1 |
| `getRelationLowerLabelOrNA()` | `if oclIsKindOf(RelationFeature) then getLowerLabel() else 'N/A' endif` | 1 |
| `getRelationUpdateableOrNA()` | `if RelationFeature and target.isMapped() then updateable else 'N/A' endif` | 1 |
| `getRelationDeleteableOrNA()` | `if RelationFeature and target.isMapped() then deleteable else 'N/A' endif` | 1 |
| `getRelationCreateableOrNA()` | `if RelationFeature and target.isMapped() then createable else 'N/A' endif` | 1 |
| `getSupertypesLabel()` | `'Supertypes of ' + self.getFQName()` | 1 |
| `getCascadeDeleteLabel()` | `if self.getMember().reverseCascadeDelete then '(cascade)' else null endif` | 1 |
| `getPartnerLineDisplayLabel()` | `if TwoWayRelationMember then partner.getLineDisplayLabel() else null endif` | 1 |
| **Total** | | **51** |

## Summary of Phase 6 Migration (Collection Operations)

| Service Method | Original AQL Expression | Uses Migrated |
|----------------|------------------------|---------------|
| `getNonQueryRelations()` | `self.relations->select(r \| not r.isQuery)` | 2 |
| `getInheritedNonQueryRelationReferences()` | `getAllInheritedRelationReferences()->select(r \| not r.getMember().isQuery)` | 2 |
| `getInheritedQueryRelationReferences()` | `getAllInheritedRelationReferences()->select(f \| f.getMember().isQuery)` | 2 |
| `getInheritedNonQueryAttributeReferences()` | `getAllInheritedAttributeReferences()->select(a \| not a.getMember().isQuery)` | 2 |
| `getInheritedQueryAttributeReferences()` | `getAllInheritedAttributeReferences()->select(f \| f.getMember().isQuery)` | 2 |
| `getContainersNamespacesAndTransferObjectTypes()` | `getAllInstancesOf(Container)->concat(...Namespace...)->concat(...TransferObjectType)` | 2 |
| `getAllComponents()` | `self.oclAsType(ui::Container).components->select(e \| true)` | 2 |
| `getNonQueryAttributes()` | `self.attributes->select(a \| not a.isQuery)` | 1 |
| `getEntityTypesTransferObjectTypesAndNamespaces()` | `getAllInstancesOf(EntityType)->concat(...TransferObjectType...)->concat(...Namespace)` | 1 |
| `getAccesspointTransferObjectTypes()` | `getAllInstancesOf(TransferObjectType)->select(o \| o.isAccesspoint())` | 1 |
| `getNonAccesspointTransferObjectTypesAndNamespaces()` | `getAllInstancesOf(TransferObjectType)->select(o \| not o.isAccesspoint())->union(...)` | 1 |
| `hasNoModelTreeRepresentation()` | `self.eInverse(tree::DTree)->select(t \| t.description.name == 'ModelTree')->size() == 0` | 1 |
| `hasNoMimeTypeTableRepresentation()` | `self.eInverse(table::DTable)->select(...'MimeTypeTable'...)->size() == 0` | 1 |
| `hasNoDataTypeTableRepresentation()` | `self.eInverse(table::DTable)->select(...'DataTypeTable'...)->size() == 0` | 1 |
| `hasNoAnnotationTableRepresentation()` | `self.eInverse(table::DTable)->select(...'AnnotationTable'...)->size() == 0` | 1 |
| `hasNoAccesspointTableRepresentation()` | `self.eInverse(table::DTable)->select(...'Accesspoint Table'...)->size() == 0` | 1 |
| `getMenuItemsWithoutGroup()` | `self.menuItems->select(m \| m.menuGroup == null)` | 1 |
| **Total** | | **24** |

## Summary of Phase 7 Migration (Type Operations)

| Service Method | Original AQL Expression | Uses Migrated |
|----------------|------------------------|---------------|
| `getRelationFeatureReferenceMember()` | `self.oclAsType(structure::RelationFeatureReference).getMember()` | 38 |
| `getDataFeatureReferenceMember()` | `self.oclAsType(structure::DataFeatureReference).getMember()` | 34 |
| `isContainerType()` | `self.oclIsKindOf(ui::Container)` | 20 |
| `isTabularType()` | `self.oclIsKindOf(ui::Tabular)` | 11 |
| `isWidgetNotInTableOperation()` | `self.oclIsKindOf(ui::Widget) and not self.eContainer().oclIsTypeOf(ui::TableOperation)` | 9 |
| `getNamespaceElements()` | `self.oclAsType(namespace::Namespace).elements` | 8 |
| `getRelationFeatureSimpleDisplayLabelIfApplicable()` | `if candidate.oclIsKindOf(RelationFeature) then getSimpleDisplayLabel() else '' endif` | 5 |
| `hasDataType()` | `self.oclAsType(structure::DataMember).dataType <> null` | 5 |
| `getDataMemberDisplayLabelIfApplicable()` | `if candidate.oclIsKindOf(DataMember) then getDisplayLabel() else '' endif` | 4 |
| `getWidgetMinValueBy()` | `if self.oclIsKindOf(ui::Widget) then self.oclAsType(ui::Widget).minValueBy else null endif` | 4 |
| `getWidgetMaxValueBy()` | `if self.oclIsKindOf(ui::Widget) then self.oclAsType(ui::Widget).maxValueBy else null endif` | 4 |
| `getNamedElementFQName()` | `candidate.oclAsType(namespace::NamedElement).getFQName()` | 4 |
| `isTabularReferenceFieldWithTargetTable()` | `self.oclIsKindOf(ui::TabularReferenceField) and ...relationFeature.getMember().target.table <> null` | 4 |
| `getContainerTransferObjectTypeFQName()` | `self.eContainer().oclAsType(structure::TransferObjectType).getFQName()` | 3 |
| `hasRelationTarget()` | `self.oclAsType(structure::RelationFeature).target <> null` | 3 |
| **Total** | | **156** |

## Final Migration Summary

| Phase | Description | Expressions Migrated |
|-------|-------------|---------------------|
| Phase 2 | High-Frequency Pattern Migration | 166 |
| Phase 3 | Precondition Expression Migration | 27 |
| Phase 4 | Candidate Expression Migration | 20 |
| Phase 5 | Label Expression Migration | 51 |
| Phase 6 | Collection Operation Migration | 24 |
| Phase 7 | Type Operation Migration | 156 |
| **Total** | | **444** |

### Key Achievements

1. **444 AQL expressions migrated** from esm.odesign to Java service methods
2. **~80+ new service methods** added to Services.java with full JavaDoc documentation
3. **Improved maintainability**: Complex AQL logic now in testable Java code
4. **Better type safety**: Runtime type casting moved from AQL to compile-time Java
5. **XML validation passed**: All changes validated with xmllint
6. **Compilation successful**: Clean compile on all modules
7. **Tests passed**: model-test suite runs successfully

### Remaining Work

- Manual testing in Eclipse IDE to verify visual representations work correctly
- This requires running the designer plugin in an Eclipse runtime environment

## Phase 8.4: AQL Service Method Signature Fix

### Problem Discovered

After initial migration, Eclipse labels were displaying as empty. Investigation revealed that service methods called with the pattern `aql:self.methodName(candidate)` were not being resolved correctly.

### Root Cause

In Sirius/AQL, when calling a service method using `aql:self.methodName(candidate)`, AQL implicitly passes `self` as the first argument. The method signature must be `methodName(EObject self, Object candidate)`, not just `methodName(Object candidate)`.

### Methods Fixed (8 total)

| Method | Old Signature | New Signature | Usages |
|--------|---------------|---------------|--------|
| `toBooleanLabel` | `(Boolean value)` | `(EObject self, Boolean value)` | 61 |
| `toOptionalName` | `(Object candidate)` | `(EObject self, Object candidate)` | 21 |
| `toDisplayCase` | `(Object candidate)` | `(EObject self, Object candidate)` | 26 |
| `getDataMemberDisplayLabel` | `(Object candidate)` | `(EObject self, Object candidate)` | 0* |
| `getRelationFeatureSimpleDisplayLabel` | `(Object candidate)` | `(EObject self, Object candidate)` | 0* |
| `getDataMemberDisplayLabelIfApplicable` | `(Object candidate)` | `(EObject self, Object candidate)` | 4 |
| `getRelationFeatureSimpleDisplayLabelIfApplicable` | `(Object candidate)` | `(EObject self, Object candidate)` | 5 |
| `getNamedElementFQName` | `(Object candidate)` | `(EObject self, Object candidate)` | 4 |

*These methods exist but aren't currently used directly in odesign - fixed for consistency.

### Verification

- All 70+ other service methods were verified to have correct signatures
- Methods called as `self.method()` (no extra parameters) correctly have single `self` parameter
- Clean compile successful
- Model tests pass
