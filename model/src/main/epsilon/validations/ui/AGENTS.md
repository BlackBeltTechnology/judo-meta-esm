# AGENTS.md — `model/src/main/epsilon/validations/ui`

EVL validation rules and UI layout constraints for view definitions, forms, tables, columns, actions, and widgets.

| File | Purpose |
| --- | --- |
| `_importUi.evl` | Aggregates UI validation modules by importing action buttons/groups, components, containers, columns (`column.evl` for all kinds, `dataColumn.evl`, `relationColumn.evl`), fields, menus, operation forms, tables, and views. |
| `actionButton.evl` | Validates `ESM!ActionButton`: critiques presence of label or icon name, and requires buttons directly on `TransferObjectView` to use `VIRTUAL` action type. |
| `actionGroup.evl` | Validates `ESM!ActionGroup`: bounds `featuredActions` count, critiques label/icon for groups with hidden items, and allows at most one floating action button per page/form. |
| `column.evl` | Validates `ESM!Column`, so data and relation columns: `PinnedColumnHasWidth` requires a non-blank `width` when `pinned` is not `ColumnPin#NONE`. See change: JNG-6443. |
| `component.evl` | Validates `ESM!Component` and `ESM!Widget`: ensures `enabledBy`, `hiddenBy`, and `requiredBy` condition attributes belong to the root transfer object and resolve to `BooleanType`. |
| `container.evl` | Validates `ESM!Container` and `ESM!Group`: prevents nested framed containers (`frame implies inner frame containers empty`) and critiques labels or icons on switch view groups. |
| `dataColumn.evl` | Validates `ESM!DataColumn`: verifies data feature resolves to a member, checks member membership in the root transfer object or reference targets, and critiques label presence. |
| `dataField.evl` | Validates `ESM!DataField`: requires member resolution, ensures defined data types, checks membership in root transfer object, and critiques labels/icons on binary data fields. |
| `icon.evl` | Validates `ESM!Icon`: critiques whether `iconName` is defined and non-empty. |
| `menuItem.evl` | Validates `ESM!MenuItem`, `ESM!MenuItemAccess`, and `ESM!MenuItemOperation`: critiques label/icon existence and validates mandatory targets, access bindings, and operation forms. |
| `operationForm.evl` | Validates `ESM!OperationForm`: checks operation membership, requires static operations in forms, and enforces boolean conditions when confirmation type is `CONDITIONAL`. |
| `referenceField.evl` | Validates `ESM!ReferenceField`: checks that the bound `relationFeature` member belongs to the root transfer object type. |
| `relationColumn.evl` | Validates `ESM!RelationColumn`: ensures relation and data features resolve to members, verifies collection multiplicity (`upper <> 1`), and enforces aggregation or composition kinds. |
| `tableOperation.evl` | Validates `ESM!TableOperation`: restricts operation types in tabular references and tables (disallows abstract/initializer, requires static in tables, requires instance/mapped in bulk/row operations without I/O). |
| `tabularReferenceField.evl` | Validates `ESM!TabularReferenceField`: ensures relation feature resolves, checks defined columns when exposed to human actors, and critiques label/icon on associations. |
| `transferObjectTable.evl` | Validates `ESM!TransferObjectTable`: verifies table columns are defined when the transfer object is exposed via non-single human access points. |
| `transferObjectView.evl` | Validates `ESM!TransferObjectView`: requires `titleAttribute` to be specified when `titleFrom` is set to `ATTRIBUTE`. |
| `widget.evl` | Validates `ESM!Widget`: enforces unique widget names across the root container using `esmUtils.getAllWidgetsOfContainer()`. |
