# AQL Expression to Service Method Mapping

## High Priority Migrations (>20 occurrences)

| Count | AQL Expression | Proposed Service Method | Status |
|-------|----------------|------------------------|--------|
| 56 | `if candidate then 'Yes' else 'No' endif` | `toBooleanLabel(Boolean)` | Pending |
| 29 | `self.oclAsType(ui::VisualElement).getDisplayLabel()` | `getVisualElementDisplayLabel(EObject)` | Pending |
| 26 | `self.name.trim().size() == 0` | `isNameEmpty(NamedElement)` | Pending |
| 24 | `self.oclAsType(structure::DataFeatureReference).getMember()` | `getDataFeatureMember(EObject)` | Pending |
| 23 | `candidate.toString().toLower().toUpperFirst()` | `toDisplayCase(Object)` | Pending |
| 21 | `if candidate <> null then candidate.name else '' endif` | `toOptionalName(Object)` | Pending |
| 20 | `self.oclAsType(structure::RelationFeatureReference).getMember()` | `getRelationFeatureMember(EObject)` | Pending |

## Medium Priority Migrations (10-20 occurrences)

| Count | AQL Expression | Proposed Service Method | Status |
|-------|----------------|------------------------|--------|
| 17 | `self.oclAsType(ui::OperationForm)` | Already type cast | Keep |
| 16 | `self.oclIsKindOf(ui::Container)` | `isContainer(EObject)` | Pending |
| 14 | `self.kind == accesspoint::ActorKind::HUMAN` | `isHumanActor(ActorType)` | Pending |
| 13 | `views->first().target` | Keep (simple navigation) | Keep |
| 12 | `self.oclAsType(ui::TabularReferenceField)` | Already type cast | Keep |
| 12 | `precedingSiblings->size() + 1` | Keep (simple calculation) | Keep |
| 12 | `precedingSiblings->size()` | Keep (simple calculation) | Keep |
| 11 | `self.oclIsKindOf(ui::Tabular)` | `isTabular(EObject)` | Pending |
| 11 | `self.oclAsType(accesspoint::ActorType)` | Already type cast | Keep |
| 10 | `self.eContainer().oclIsTypeOf(structure::TransferObjectType)` | `isInTransferObjectType(EObject)` | Pending |

## Lower Priority Migrations (5-10 occurrences)

| Count | AQL Expression | Proposed Service Method | Status |
|-------|----------------|------------------------|--------|
| 9 | `self.oclIsKindOf(ui::Widget) and not self.eContainer().oclIsTypeOf(ui::TableOperation)` | `isWidgetNotInTableOperation(EObject)` | Pending |
| 8 | `self.getModel().advanced` | `isAdvancedMode(EObject)` | Pending |
| 8 | `input.getOriginalSelection().eContainer().target.isIdentical(self.eContainer())` | `isSelectionInSameContainer(EObject, EObject)` | Pending |
| 7 | `newValue == '1..1'` | Keep (simple comparison) | Keep |
| 7 | `newValue == '0..1'` | Keep (simple comparison) | Keep |
| 7 | `newValue == '0..*'` | Keep (simple comparison) | Keep |
| 6 | `views->size() == 1 and self.oclIsTypeOf(structure::TransferObjectType) and self.isMapped()` | `isSingleMappedTransferObjectView(EObject)` | Pending |
| 5 | `self.getMember().memberType == structure::MemberType::MAPPED and self.getMember().isReadOnly()` | `isMappedAndReadOnly(DataFeatureReference)` | Pending |

## Expressions to Keep As-Is

| Count | AQL Expression | Reason |
|-------|----------------|--------|
| 92 | `newValue` | Simple variable reference |
| 61 | `Sequence{true, false}` | Static constant |
| 59 | `self` | Simple variable reference |
| 45 | `false` | Literal |
| 37 | `self.isEnabled()` | Already service call |
| 34 | `self.getUniqueName()` | Already service call |
| 33 | `true` | Literal |
| 18 | `self.getSimpleDisplayLabel()` | Already service call |
| 14 | `self.name` | Simple property access |
| 14 | `self.getDisplayLabel()` | Already service call |
| 12 | `self.getModel()` | Already service call |

## Complex Expressions Requiring Multiple Methods

### Conditional Type Checking Patterns
```
if self.oclIsKindOf(ui::Widget) then self.oclAsType(ui::Widget).minValueBy else null endif
```
Propose: `getWidgetMinValueBy(EObject)`, `getWidgetMaxValueBy(EObject)`, etc.

### Candidate Display Patterns
```
if candidate.oclIsKindOf(structure::RelationFeature) then candidate.oclAsType(structure::RelationFeature).getSimpleDisplayLabel() else '' endif
```
Propose: `getCandidateDisplayLabel(Object)` with type dispatch

### Range Expression Patterns
```
if self.getMember().rangeType == structure::RangeType::DERIVED then self.getMember().rangeExpression else '' endif
```
Propose: `getRangeExpressionIfDerived(RelationFeatureReference)`
