# EsmUtils authoring API

One source of ESM editing rules for the Designer (`esm.odesign`, `Services`, the model explorer) and
programmatic clients such as `judo-model-cli`. Everything is a `public static` function on
`hu.blackbelt.judo.meta.esm.runtime.EsmUtils`. OpenSpec change: `add-esmutils-authoring-api`.

## Conventions

- **Element-based.** Query functions take the element being edited, already attached to its container.
  Placement and creation functions take the container instead.
- **Read-only and total.** Query functions never modify the model and never throw on incomplete elements
  (an unset binding, a missing container, a detached element). When there is no answer they return an
  empty list or `Optional.empty()`.
- **Exact values.** Candidates are the values to store, converted with `getFeatureValue` where the stored
  type differs. For example, `OperationForm.operation` stores the operation's name.
- **No null entries.** Clearability is metadata, never a `null` in a candidate list.
- **Deterministic order.** Declaration or model order, unless the Designer shows a fixed literal order.
- **Consistent with EVL.** EVL is the source of truth and is never changed by this API. Assigning a
  candidate does not introduce EVL errors on the field, which `CandidateEvlParityTest` checks over the
  northwind model.
- **Additive.** Existing `EsmUtils` functions keep their behaviour.

## Candidates (allowed values)

```java
// the dispatcher: empty = free-form field, otherwise the Designer's picker values
Optional<List<?>> hiddenBy = EsmUtils.getCandidates(widget, UiPackage.Literals.COMPONENT__HIDDEN_BY);
Optional<List<?>> superTypes = EsmUtils.getCandidates(entity, "superTypes");      // by name, incl. virtual features

// labels for printing and parsing (unique within the list; FQName on collision)
List<String> labels = EsmUtils.getCandidateLabels(widget, "hiddenBy");
Optional<Object> picked = EsmUtils.findCandidateByLabel(widget, "hiddenBy", "isActive");

// the value to eSet (identity except OperationForm.operation -> operation name)
Object value = EsmUtils.getFeatureValue(form, "operation", operation);
```

Per-field functions behind the dispatcher:

| Field | Function | Rule |
|---|---|---|
| `hiddenBy`, `enabledBy`, `requiredBy` | `getCandidates` | Boolean members of the page TO. For `hiddenBy`/`enabledBy` on an embedded table's row action, also the row TO's members (EVL accepts those). `requiredBy`: root TO only. |
| `confirmationCondition` | `getCandidates` | Booleans of the operation's owner that EVL accepts: root-type attributes only. |
| `minValueBy`, `maxValueBy` | `getCandidates` | Same scope, chosen by the bound attribute's type (numeric, date, timestamp, time). |
| `OperationForm.operation` | `getOperationCandidates(OperationForm)` | Row action: INSTANCE/MAPPED operations of the row TO. Bulk action: the same, without input or output. Table action: STATIC operations (table page) or non-ABSTRACT/INITIALIZER operations (embedded table). Page or action group: the page TO's operations, STATIC only on a form page. Operations already placed are excluded, except the form's own. |
| `DataField/DataColumn/DataFilter.dataFeature` | `getDataFeatureCandidates(...)` | Re-binding only: non-query attributes not yet placed in the same page (fields) or tabular (columns, filters), plus the current binding. Fields offer inherited members as their `InheritedDataFeatureReference`. |
| `ReferenceField/RelationColumn.relationFeature` | `getRelationFeatureCandidates(...)` | Re-binding only, analogous. Relation columns: one-way composition/aggregation, upper ≠ 1. |
| supertypes | `getSuperTypeCandidates(Class)` | Same layer, no self or descendants. A mapped TO supertype must have a compatible mapping. |
| `mappedEntity` | `getMappingCandidates(TransferObjectType)` | Entities. |
| operation input/output/faults | `getParameterTargetCandidates(Operation, kind)` | Transfer objects (not entities). Locked to the current type for overriding, overridden or bound operations. |
| principal, access/relation target, units | `getTargetCandidates(EObject, EReference)` | See the javadoc. Relation targets follow layer, partner and binding rules. |
| enum attributes | `getCandidates` | The Designer's literal order. Context subsets for `memberType`, `operationType` and `relationKind`. |

## Editing

```java
EditResult r = EsmUtils.setValue(attribute, "memberType", MemberType.DERIVED);   // also sets required := false
EsmUtils.setValue(relation, "cardinality", "0..*");                              // virtual feature: lower/upper (+ follow-ons)
EsmUtils.addValue(entity, "superTypes", base);                                   // through addSuperType
if (r.isRejected()) System.out.println(r.rejection().get());                     // e.g. "'getterExpression' does not apply ... (applies when memberType=DERIVED)"
r.changes().forEach(c -> System.out.println(c.feature() + ": " + c.oldValue() + " -> " + c.newValue()));
```

- `setValue` validates against the candidates and the field metadata, applies the Designer's follow-on
  changes (transcribed from the `esm.odesign` edit operations) and lists every change it made. A
  rejected or failing write leaves the model unchanged. It never opens a transaction.
- Virtual features (`getVirtualFeatures(EClass)`): `cardinality` (`0..1`, `1..1`, `0..*`), `composition`
  and `aggregation` (booleans over `relationKind`), and `featuresAsOptional` (the operation input's
  `wrapAsOptional`). Read them with `getValue`.
- Connector fields go through their wiring functions: `mappedEntity` (`setMapping` / `removeMapping`),
  `principal` (`setPrincipal`), `inputType` / `outputType` (`setInput` / `setOutput`), and through
  `addValue`/`removeValue`: `superTypes`, `faults` and `claims`.

## Field metadata

```java
boolean shown = EsmUtils.isFeatureApplicable(attribute, "getterExpression");              // Designer shows it
boolean enabled = EsmUtils.isFeatureEditable(form, "confirmationMessage");                // Designer enables it
String when = EsmUtils.getApplicabilityCondition(StructurePackage.Literals.DATA_MEMBER, "getterExpression");
List<String> missing = EsmUtils.getMissingRequiredFeatures(parameter);                     // e.g. [target]
```

Applicability comes from the properties-view page and group preconditions, and editability from the
widget `isEnabledExpression`s. Fields reached through an `Inherited*Reference` are never editable.
`isUnsettable`, `hasDerivedName`, `isNameFallback` and `getConnectorFeatures` complete the metadata.

## Placement

```java
TransferObjectType source = EsmUtils.getFeatureSource(table);                      // row TO of a tabular, page TO otherwise
List<Object> placeable = EsmUtils.getPlaceableFeatures(table);                      // not yet placed, declaration order
List<PlacementRole> roles = EsmUtils.getPlacementRoles(table, operation);           // e.g. [ROW_ACTION, BULK_ACTION]
Optional<EObject> action = EsmUtils.placeFeature(table, operation, roles.get(0));   // TableOperation via the creators
EsmUtils.addFeaturesToRepresentations(to, Set.of(PageKind.VIEW));                   // fill only the view
```

The rules are the Designer tree tools' rules:
- **FIELD:** attributes, relations and operations not yet shown in the page. Forms take STATIC
  operations only.
- **ACTION:** operations placed in an action group.
- **COLUMN / FILTER:** attributes without a column or filter.
- **RELATION_COLUMN:** one-way composition or aggregation relations with `upper != 1`.
- **TABLE_ACTION / ROW_ACTION / BULK_ACTION:** the `available*Operations*` rules.

On a table embedded in a page, the placeable features also include the page owner's operations, as the
Designer's "Create operations…" tool offers them (all except ABSTRACT and INITIALIZER). They follow the row
type's features and have only the TABLE_ACTION role.

"Already placed" compares members by identity. Operation forms compare by operation name, which is
what they store.

## Creators and Designer parity

`getCreators(type)` lists the creator functions for types that need more than a parent, each with its
parameters and the Designer call it reproduces:
- `DataMember`: `createAttribute`, `createQuery`, `createAttributeBinding`
- `OneWayRelationMember`: `createOneWayRelation`, `createComplexQuery`, `createRelationBinding`
- `TwoWayRelationMember`: `createTwoWayRelation`
- `Operation`: `createOperation`, `createOperationBinding`
- `Access`: `createAccess`
- `Claim`: `addClaim`
- `MenuItemOperation`: `addMenuItemOperation`

Create mapped members with the binding creators: they copy `required`, `dataType` and the name from the
bound feature, as the Designer does.

Like the Designer:
- `create` for entities and transfer objects also creates their pages (`fixTransferUi`).
- `setValue(to, "name")` renames the pages.

Names of data columns, filters and relation columns, and `TwoWayRelationMember.memberType`, are computed by
their getters, so they are not editable.

## Icons

The Designer picks icons from Material Design Icons. The same list is available without the Designer:

```java
List<String> all = EsmUtils.getIconNames();              // sorted names, same version as the Designer
List<String> found = EsmUtils.searchIcons("warehouse");  // name, alias or tag, case-insensitive
boolean ok = EsmUtils.isKnownIconName("chevron_right");  // true: MDI name or legacy UI name
```

`iconName` and `applicationIcon` stay free text: `setValue` accepts any string. `isKnownIconName` is advisory.
Besides MDI names it accepts the underscore names the generated UI maps and ESM's defaults use
(`chevron_right`, `format_size`, `table_rows`, `check_box`).

## Relocation

`getRelocationTargets(element)` lists the `(owner, containment)` pairs that `relocate` accepts, following
the Designer's "Move element". Namespace elements can move into the model or any package, excluding
themselves, their descendants and their current owner. Other elements are not relocatable.

## Creation

```java
List<CreatableType> types = EsmUtils.getCreatableTypes(group);                     // Group, TabBar, ..., ActionButton
Optional<EObject> divider = EsmUtils.create(group, UiPackage.Literals.DIVIDER, null); // Designer defaults applied
Optional<CreationRoute> route = EsmUtils.getCreationRoute(UiPackage.Literals.DATA_FIELD); // PLACEMENT, role FIELD
```

Feature-bound widgets (`DataField`, `DataColumn`, `DataFilter`, `RelationColumn`, `TabularReferenceField`,
`OperationForm`) are never created unbound. `create` returns empty for them, and `getCreationRoute` names
the placement role. Every contained element type is either creatable somewhere or has a route. The route
can be connector, placement, page fill, inheritance, dedicated creator, or `NOT_AUTHORED` for types the
Designer cannot create (sequences, invariant constraints, static data and static navigations).
