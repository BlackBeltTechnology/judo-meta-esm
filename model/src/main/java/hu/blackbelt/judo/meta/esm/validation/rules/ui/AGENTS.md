# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/meta/esm/validation/rules/ui`

| File | Purpose |
| --- | --- |
| `ActionButtonValidations.java` | Validation rules for `ActionButton` elements. Exports critique `actionButtonHasLabelOrIcon` and constraint `actionButtonOnViewMustBeVirtual` requiring view-level buttons to target virtual actions. |
| `ActionGroupValidations.java` | Validation rules for `ActionGroup`. Exports constraints `featuredActionsValueIsNonNegative`, `featuredActionsValueIsValid`, critique `actionGroupHasLabelOrIcon`, and floating action button limits. |
| `ComponentValidations.java` | Validation constraints for UI `Component` elements. Verifies dynamic expression types and scopes for `enabledBy`, `hiddenBy`, and `requiredBy` properties, requiring boolean return types. |
| `ContainerValidations.java` | Structural validation rules for UI `Container` layouts. Exports constraint `frameContainerCannotContainFrameContainer` and guard `guardFrameContainerCannotContainFrameContainer` preventing nested frame containers. |
| `DataColumnValidations.java` | Validation rules for `DataColumn` elements. Verifies data member resolution, table feature validity against target transfer objects, and column header labels. |
| `DataFieldValidations.java` | Validation rules for `DataField` elements. Verifies data feature bindings on transfer objects, resolvable members, assigned data types, and binary field label/icon assignments. |
| `GroupValidations.java` | Validation critiques for UI `Group` components. Exports critique `groupHasLabelOrIcon` checking for user-visible identifiers on displayed groups. |
| `IconValidations.java` | Validation critique for `Icon` specifications. Exports rule `iconHasIcon` checking that icon definitions designate an icon asset name. |
| `MenuItemAccessValidations.java` | Validation constraints for `MenuItemAccess`. Exports rules `menuItemAccessHasAccess` and `menuItemAccessAccessHasTarget` verifying navigation access targets. |
| `MenuItemOperationValidations.java` | Validation constraints for `MenuItemOperation`. Exports rules `menuItemOperationHasOperationForm`, `menuItemOperationHasTargetTransferObjectType`, and `menuItemOperationHasTargetOperation`. |
| `MenuItemValidations.java` | Validation critiques for UI `MenuItem`. Exports rule `menuItemHasLabelOrIcon` ensuring menu entries display text or icons to users. |
| `OperationFormValidations.java` | Validation rules for `OperationForm`. Verifies operation target validity, confirmation type conditions and boolean return expressions, mandatory confirmation messages, and static operation constraints. `MappedInputTargetHasAttributes`/`MappedInputTargetTableHasColumn` guards chain via `ctx.satisfies` like EVL, so they apply to mapped inputs only. See change: split-etl-artifacts. |
| `ReferenceFieldValidations.java` | Validation constraints for `ReferenceField` elements. Exports rule `relationFeatureIsValid` ensuring referenced relation features exist and match container transfer object definitions. |
| `RelationColumnValidations.java` | Validation rules for `RelationColumn` components in tables. Checks relation member resolution, target table compatibility, collection multiplicity, aggregation types, and column label definitions. |
| `TableOperationValidations.java` | Validation constraints for `TableOperation` triggers. Verifies table operation types (static, bulk, row-level) and input/output parameter rules for tabular reference fields and transfer object tables. |
| `TabularReferenceFieldValidations.java` | Validation rules for `TabularReferenceField`. Verifies exposed target table column definitions, attribute presence, relation feature integrity, and display labels. |
| `TransferObjectTableValidations.java` | Validation constraints for `TransferObjectTable`. Exports rules `exposedTransferObjectTableHasColumns` and `exposedTableTargetHasAttributes` ensuring visible tables define columns and bound attributes. |
| `TransferObjectViewValidations.java` | Validation constraints for `TransferObjectView`. Exports rule `titleAttributeIsSetWhenTitleFromIsAttribute` ensuring title attributes are configured when title resolution is set to attribute mode. |
| `WidgetValidations.java` | Validation constraints for UI `Widget` instances. Exports rule `widgetNameIsUniqueInContainer` preventing duplicate widget names within the same parent container. |
