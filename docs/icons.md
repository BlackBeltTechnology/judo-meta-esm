# ESM Designer Icon Reference

All icons are located in `designer/icons/` (16x16 primary size). Additional sizes are available:
- `designer/icons/24/` — 24x24 variants
- `designer/icons/32/` — 32x32 variants

All icons are PNG format with transparent backgrounds, generated in a consistent retro pixel-art style.

The MDI (Material Design Icons) collection in `designer/icons/mdi/` is not listed here — see [Pictogrammers MDI](https://pictogrammers.com/library/mdi/) for the full MDI catalog.

## Grid Reference

![Icon Grid](icon-grid.png)

The composite grid image above shows all icons organized by category. Each icon's grid position is listed in square brackets (e.g., `[2a]`) in the tables below. Row is numeric, column is a lowercase letter.

### Position Lookup

| Pos | File | Description |
|-----|------|-------------|
| 0a | `C_8.png` | "C" (Create) badge 8x8 |
| 0b | `R_8.png` | "R" (Read) badge 8x8 |
| 0c | `U_8.png` | "U" (Update) badge 8x8 |
| 0d | `D_8.png` | "D" (Delete) badge 8x8 |
| 0e | `clear_8.png` | Clear/empty badge 8x8 |
| 1a | `C_16.png` | "C" (Create) badge 16x16 |
| 1b | `R_16.png` | "R" (Read) badge 16x16 |
| 1c | `U_16.png` | "U" (Update) badge 16x16 |
| 1d | `D_16.png` | "D" (Delete) badge 16x16 |
| 2a | `package.png` | Namespace/package container |
| 2b | `entity.png` | Entity type |
| 2c | `entitytype.gif` | Entity type (legacy GIF) |
| 2d | `unmappedtransferobject.png` | Unmapped transfer object |
| 2e | `mappedtransferobject.png` | Mapped transfer object |
| 2f | `mapping.png` | Entity-TO mapping |
| 2g | `enum.gif` | Enumeration type |
| 2h | `literal.gif` | Enum literal / unit |
| 2i | `datatype.gif` | Primitive / measure |
| 2j | `inheritance.png` | Entity inheritance edge |
| 3a | `mixin.png` | TO mixin/inheritance edge |
| 4a | `attribute.png` | Data attribute |
| 4b | `attribute_ro.png` | Read-only / derived attribute |
| 4c | `derivedattribute.gif` | Derived/query attribute |
| 5a | `one-to-one-1-dir.png` | One-way relation |
| 5b | `one-to-one-2-dir.png` | Bidirectional relation |
| 5c | `containment.png` | Composition (filled diamond) |
| 5d | `aggregation.png` | Aggregation (open diamond) |
| 5e | `derived-association.png` | Derived association |
| 5f | `derived-aggregation.png` | Derived aggregation |
| 5g | `cascadedelete.gif` | Cascade delete indicator |
| 6a | `action.png` | Action operation (void) |
| 6b | `function.png` | Function operation (returns value) |
| 6c | `initializer.gif` | Initializer/constructor |
| 6d | `form.png` | Input parameter / form |
| 6e | `delete.gif` | Delete action / fault param |
| 6f | `data.gif` | Generic data/parameter |
| 7a | `actor.png` | Actor type |
| 7b | `accesspoint.png` | Access/endpoint |
| 7c | `menu_item.gif` | Menu item |
| 7d | `menu_item_disabled.gif` | Hidden menu item |
| 7e | `exposedgraph.png` | Exposed graph |
| 7f | `exposedservice_4.gif` | Exposed service |
| 8a | `view.gif` | View/Edit page |
| 8b | `table.gif` | Table page |
| 8c | `column.gif` | Table column |
| 8d | `datafield.gif` | Data field / filter |
| 8e | `referencefield.gif` | Tabular reference field |
| 8f | `operationform.gif` | Operation form/dialog |
| 8g | `button.gif` | Action button |
| 8h | `action_group.gif` | Grouped action buttons |
| 8i | `group.gif` | Container/panel group |
| 8j | `tabbar.gif` | Tab bar |
| 9a | `stepper.gif` | Multi-step wizard |
| 9b | `text.gif` | Text/label field |
| 9c | `divider.png` | Horizontal divider |
| 9d | `icon.gif` | Image/icon component |
| 9e | `placeholder.gif` | Empty placeholder |
| 9f | `split_horizontal.gif` | Split horizontally |
| 9g | `split_vertical.gif` | Split vertically |
| 10a | `find.png` | Find/search (no 16px variant; 24/32 only) |
| 10b | `create.gif` | Create/add action |
| 10c | `update.gif` | Move/relocate element |
| 10d | `ascending.gif` | Sort ascending |
| 10e | `descending.gif` | Sort descending |
| 10f | `up.gif` | Reorder up |
| 10g | `down.gif` | Reorder down |
| 10h | `editor.gif` | Show/navigate action |
| 11a | `tree.gif` | Tree/hierarchy header |
| 12a | `create_gray.gif` | Createable decoration (gray) |
| 12b | `create_gray2.gif` | Createable decoration (gray v2) |
| 12c | `update_gray.gif` | Updateable decoration (gray) |
| 12d | `update2.gif` | Updateable decoration (v2) |
| 12e | `update3.gif` | Updateable decoration (v3) |
| 12f | `delete_gray.gif` | Deleteable decoration (gray) |
| 12g | `delete_widget.gif` | Delete widget action |
| 12h | `Add_16x16.gif` | Add action (legacy) |
| 12i | `Create_16x16.gif` | Create action (legacy) |
| 13a | `Delete_16x16.gif` | Delete action (legacy) |
| 14a | `actor64.png` | Large actor (64x64) |
| 14e | `monitor64.png` | System actor monitor (64x64) |
| 18a | `separator.png` | UI separator (256x256) |

### Style Description (for image generation LLM context)

These icons use a **retro pixel-art style** at 16x16 pixels. Key characteristics:
- **Palette**: Limited color palette, predominantly blues, greens, yellows, and grays with black outlines. No gradients — flat fills only.
- **Lines**: 1px black (#000) outlines with anti-aliasing. Clean pixel-aligned edges.
- **Background**: Fully transparent (RGBA with alpha=0 background).
- **Shape language**: Simple geometric forms — rectangles for containers/documents, arrows for relations/directions, circles/ovals for actors, diamond shapes for aggregation/composition. Small interior detail marks distinguish similar concepts (e.g., filled vs open diamond).
- **Consistency**: All 16x16 icons share the same visual weight and line thickness. Colors encode meaning: blue for structural elements (entities, packages), green for data/attributes, orange/yellow for actions/operations, purple for transfer objects.
- **Format**: PNG with RGBA transparency. Legacy icons are GIF with transparency. Both render identically at 16x16.

When generating new icons for this set: match the 1px outline weight, use the same limited palette, keep shapes simple and recognizable at 16x16, and ensure transparent background.

---

## Model Element Icons

### CRUD Letter Badges

Small letter badges overlaid on diagram nodes to indicate CRUD capabilities:

| Icon | Grid | File | Size | Description |
|------|------|------|------|-------------|
| ![](../designer/icons/C_8.png) | [0a] | `C_8.png` | 8x8 | "C" (Create) badge, small |
| ![](../designer/icons/R_8.png) | [0b] | `R_8.png` | 8x8 | "R" (Read) badge, small |
| ![](../designer/icons/U_8.png) | [0c] | `U_8.png` | 8x8 | "U" (Update) badge, small |
| ![](../designer/icons/D_8.png) | [0d] | `D_8.png` | 8x8 | "D" (Delete) badge, small |
| ![](../designer/icons/clear_8.png) | [0e] | `clear_8.png` | 8x8 | Clear/empty badge, small |
| ![](../designer/icons/C_16.png) | [1a] | `C_16.png` | 16x16 | "C" (Create) badge |
| ![](../designer/icons/R_16.png) | [1b] | `R_16.png` | 14x16 | "R" (Read) badge |
| ![](../designer/icons/U_16.png) | [1c] | `U_16.png` | 14x16 | "U" (Update) badge |
| ![](../designer/icons/D_16.png) | [1d] | `D_16.png` | 14x16 | "D" (Delete) badge |

### Namespace & Structure

| Icon | Grid | File | Model Element(s) | Description |
|------|------|------|-------------------|-------------|
| ![](../designer/icons/package.png) | [2a] | `package.png` | `Model`, `Package` | Namespace container. Used in tree and context menu "New > Package" |
| ![](../designer/icons/entity.png) | [2b] | `entity.png` | `EntityType` | Entity type. Tree label, diagram palette, "Show mapped entity" action |
| ![](../designer/icons/entitytype.gif) | [2c] | `entitytype.gif` | `EntityType` | Entity type (legacy GIF variant) |
| ![](../designer/icons/unmappedtransferobject.png) | [2d] | `unmappedtransferobject.png` | `TransferObjectType` (unmapped) | Transfer object without entity mapping. Tree label, context menu "New > Transfer Object" |
| ![](../designer/icons/mappedtransferobject.png) | [2e] | `mappedtransferobject.png` | `TransferObjectType` (mapped) | Transfer object with entity mapping. Tree label, diagram customization |
| ![](../designer/icons/mapping.png) | [2f] | `mapping.png` | `Mapping` | Mapping reference between TransferObjectType and EntityType. Tree label, diagram palette |
| ![](../designer/icons/enum.gif) | [2g] | `enum.gif` | `EnumerationType` | Enumeration type. Tree label, context menu "New > Enumeration" |
| ![](../designer/icons/literal.gif) | [2h] | `literal.gif` | `EnumerationMember`, `Unit` | Enum literal value or measurement unit. Tree label, diagram palette |
| ![](../designer/icons/datatype.gif) | [2i] | `datatype.gif` | `Primitive`, `Measure` | Primitive data type or measure. Tree label |
| ![](../designer/icons/inheritance.png) | [2j] | `inheritance.png` | `Generalization` (EntityType) | Inheritance/generalization edge. Diagram palette |
| ![](../designer/icons/mixin.png) | [3a] | `mixin.png` | `Generalization` (TransferObjectType) | Mixin/inheritance between transfer objects. Diagram palette |

### Attributes

| Icon | Grid | File | Model Element(s) | Description |
|------|------|------|-------------------|-------------|
| ![](../designer/icons/attribute.png) | [4a] | `attribute.png` | `DataMember` (stored/mapped), `DataFeatureReference` | Data attribute. Tree label, virtual folder "Attributes", diagram compartment, context menu |
| ![](../designer/icons/attribute_ro.png) | [4b] | `attribute_ro.png` | `DataMember` (derived/query), `DataFeatureReference` (read-only) | Read-only / derived attribute. Tree label, diagram customization |
| ![](../designer/icons/derivedattribute.gif) | [4c] | `derivedattribute.gif` | `DataMember` (query) | Derived/query attribute. Diagram palette |

### Relations

| Icon | Grid | File | Model Element(s) | Description |
|------|------|------|-------------------|-------------|
| ![](../designer/icons/one-to-one-1-dir.png) | [5a] | `one-to-one-1-dir.png` | `OneWayRelationMember`, `RelationFeatureReference` | One-way (unidirectional) relation. Tree label, virtual folder "Relations", diagram palette, context menu |
| ![](../designer/icons/one-to-one-2-dir.png) | [5b] | `one-to-one-2-dir.png` | `TwoWayRelationMember`, `RelationFeatureReference` (bidirectional) | Bidirectional relation. Tree label, diagram palette, context menu |
| ![](../designer/icons/containment.png) | [5c] | `containment.png` | `RelationFeature` (composition) | Composition/containment relation. Diagram customization (filled diamond) |
| ![](../designer/icons/aggregation.png) | [5d] | `aggregation.png` | `RelationFeature` (aggregation) | Aggregation relation. Diagram customization (open diamond) |
| ![](../designer/icons/derived-association.png) | [5e] | `derived-association.png` | `RelationFeature` (derived, non-aggregation) | Derived association. Tree label, diagram palette |
| ![](../designer/icons/derived-aggregation.png) | [5f] | `derived-aggregation.png` | `RelationFeature` (derived, aggregation) | Derived aggregation. Tree label, diagram tree items |
| ![](../designer/icons/cascadedelete.gif) | [5g] | `cascadedelete.gif` | `RelationFeatureReference` (reverse cascade delete) | Cascade delete indicator on relation edges |

### Operations & Parameters

| Icon | Grid | File | Model Element(s) | Description |
|------|------|------|-------------------|-------------|
| ![](../designer/icons/action.png) | [6a] | `action.png` | `Operation` (action/static, no output), `OperationReference` | Action operation (void). Tree label, virtual folders "Operations" / "Table actions" / "Row actions", diagram palette, context menu |
| ![](../designer/icons/function.png) | [6b] | `function.png` | `Operation` (with output), `Parameter` (output) | Function operation (returns value). Tree label, diagram palette |
| ![](../designer/icons/initializer.gif) | [6c] | `initializer.gif` | `Operation` (initializer) | Initializer/constructor operation. Tree label, diagram customization |
| ![](../designer/icons/form.png) | [6d] | `form.png` | `TransferObjectForm`, `Parameter` (input) | Input parameter / form page. Tree label |
| ![](../designer/icons/delete.gif) | [6e] | `delete.gif` | General delete action, `Parameter` (fault) | Delete action icon. Also used for fault parameters |
| ![](../designer/icons/data.gif) | [6f] | `data.gif` | `Parameter` (generic), `Annotation` | Generic data/parameter. Tree label fallback |

### Access Point

| Icon | Grid | File | Model Element(s) | Description |
|------|------|------|-------------------|-------------|
| ![](../designer/icons/actor.png) | [7a] | `actor.png` | `ActorType` | Actor type. Tree label, diagram badge decoration when `isAccesspoint()` |
| ![](../designer/icons/actor64.png) | [14a] | `actor64.png` | `ActorType` | Large actor icon. Diagram container image (64x64) |
| ![](../designer/icons/monitor64.png) | [14e] | `monitor64.png` | `ActorType` (system kind) | System actor. Replaces actor64 when `kind == SYSTEM` (64x64) |
| ![](../designer/icons/accesspoint.png) | [7b] | `accesspoint.png` | `Access` | Access/endpoint element. Tree label |
| ![](../designer/icons/menu_item.gif) | [7c] | `menu_item.gif` | `MenuItemAccess`, `MenuItem` | Menu item. Tree label, "Open Menu Editor" action |
| ![](../designer/icons/menu_item_disabled.gif) | [7d] | `menu_item_disabled.gif` | `MenuItem` (hidden) | Hidden/disabled menu item. Diagram conditional icon |
| ![](../designer/icons/exposedgraph.png) | [7e] | `exposedgraph.png` | Exposed graph | Exposed graph element |
| ![](../designer/icons/exposedservice_4.gif) | [7f] | `exposedservice_4.gif` | Exposed service | Exposed service element |

### UI Components

| Icon | Grid | File | Model Element(s) | Description |
|------|------|------|-------------------|-------------|
| ![](../designer/icons/view.gif) | [8a] | `view.gif` | `TransferObjectView` | View/Edit page. Tree label, "Open" actions, "Add features to representations" |
| ![](../designer/icons/table.gif) | [8b] | `table.gif` | `TransferObjectTable` | Table page. Tree label, "Go to Table Page" toolbar |
| ![](../designer/icons/column.gif) | [8c] | `column.gif` | `DataColumn` | Table column. Tree label, virtual folder "Columns" |
| ![](../designer/icons/datafield.gif) | [8d] | `datafield.gif` | `DataField`, `DataFilter` | Data field / filter. Tree label, virtual folder "Filters" |
| ![](../designer/icons/referencefield.gif) | [8e] | `referencefield.gif` | `TabularReferenceField` | Tabular reference field (embedded table). Tree label |
| ![](../designer/icons/operationform.gif) | [8f] | `operationform.gif` | `OperationForm` | Operation form/dialog. Tree label |
| ![](../designer/icons/button.gif) | [8g] | `button.gif` | `ActionButton` | Action button. Tree label, popup menu for adding actions |
| ![](../designer/icons/action_group.gif) | [8h] | `action_group.gif` | `ActionGroup` | Grouped action buttons. Tree label, popup menu |
| ![](../designer/icons/group.gif) | [8i] | `group.gif` | `Group` | Container/panel group. Tree label, popup menu |
| ![](../designer/icons/tabbar.gif) | [8j] | `tabbar.gif` | `TabBar` | Tab bar component. Tree label, popup menu |
| ![](../designer/icons/stepper.gif) | [9a] | `stepper.gif` | `Stepper` | Multi-step wizard. Tree label, popup menu |
| ![](../designer/icons/text.gif) | [9b] | `text.gif` | `TextField` | Text/label field. Tree label, popup menu |
| ![](../designer/icons/divider.png) | [9c] | `divider.png` | `Divider` | Horizontal divider/separator. Tree label, popup menu |
| ![](../designer/icons/icon.gif) | [9d] | `icon.gif` | `Icon` | Image/icon component. Tree label, popup menu |
| ![](../designer/icons/placeholder.gif) | [9e] | `placeholder.gif` | `Placeholder` | Empty placeholder slot. Tree label, popup menu |
| ![](../designer/icons/split_horizontal.gif) | [9f] | `split_horizontal.gif` | `Group` (split action) | Split container horizontally. Popup menu action |
| ![](../designer/icons/split_vertical.gif) | [9g] | `split_vertical.gif` | `Group` (split action) | Split container vertically. Popup menu action |
| ![](../designer/icons/separator.png) | [18a] | `separator.png` | UI separator | Visual separator/spacer element (256x256) |

## Toolbar & Action Icons

| Icon | Grid | File | Usage | Description |
|------|------|------|-------|-------------|
| ![](../designer/icons/find.png) | [10a] | `find.png` | Context menu "Locate in Model Explorer" | Find/search action (no 16px variant; 24/32 only) |
| ![](../designer/icons/create.gif) | [10b] | `create.gif` | Context menu "New" submenu, "Add other association end" | Create/add action |
| ![](../designer/icons/update.gif) | [10c] | `update.gif` | Context menu "Move element..." | Move/relocate element |
| ![](../designer/icons/ascending.gif) | [10d] | `ascending.gif` | Context menu "Sort features", DataColumn/DataFilter ascending sort | Sort ascending / sort features |
| ![](../designer/icons/descending.gif) | [10e] | `descending.gif` | DataColumn/DataFilter descending sort indicator | Sort descending |
| ![](../designer/icons/up.gif) | [10f] | `up.gif` | Properties page "Move up" toolbar | Reorder element up |
| ![](../designer/icons/down.gif) | [10g] | `down.gif` | Properties page "Move down" toolbar | Reorder element down |
| ![](../designer/icons/editor.gif) | [10h] | `editor.gif` | "Show entities/transfer objects" submenu, "Go to Form Page" toolbar | Show/navigate action |
| ![](../designer/icons/none.png) | — | `none.png` | Diagram title container background | Transparent placeholder image (1x1, not in grid) |
| ![](../designer/icons/tree.gif) | [11a] | `tree.gif` | ClassTree editor grouping nodes | Tree/hierarchy section header |

## CRUD Diagram Decorations

These icons appear as small badges on diagram nodes (SOUTH_EAST position) to indicate CRUD capabilities:

| Icon | Grid | File | Condition | Description |
|------|------|------|-----------|-------------|
| ![](../designer/icons/create_gray.gif) | [12a] | `create_gray.gif` | `createable == true` | Createable decoration (gray) |
| ![](../designer/icons/create_gray2.gif) | [12b] | `create_gray2.gif` | `createable == true` (mapped) | Createable decoration (gray v2) |
| ![](../designer/icons/update_gray.gif) | [12c] | `update_gray.gif` | `updateable == true` | Updateable decoration (gray) |
| ![](../designer/icons/update2.gif) | [12d] | `update2.gif` | `updateable == true` | Updateable decoration (v2) |
| ![](../designer/icons/update3.gif) | [12e] | `update3.gif` | `updateable == true` (mapped) | Updateable decoration. Also used for "Edit operation body..." button |
| ![](../designer/icons/delete_gray.gif) | [12f] | `delete_gray.gif` | `deleteable == true` (mapped) | Deleteable decoration |
| ![](../designer/icons/delete_widget.gif) | [12g] | `delete_widget.gif` | Widget delete action | Delete widget action |
| ![](../designer/icons/Add_16x16.gif) | [12h] | `Add_16x16.gif` | Add action (legacy) | Add action icon (legacy) |
| ![](../designer/icons/Create_16x16.gif) | [12i] | `Create_16x16.gif` | Create action (legacy) | Create action icon (legacy) |
| ![](../designer/icons/Delete_16x16.gif) | [13a] | `Delete_16x16.gif` | Delete action (legacy) | Delete action icon (legacy) |
