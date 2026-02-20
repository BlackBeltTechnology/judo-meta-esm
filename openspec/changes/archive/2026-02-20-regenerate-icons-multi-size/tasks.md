## 1. Setup

- [x] 1.1 Create output directories: `designer/icons/16/`, `designer/icons/64/` (24/ and 32/ already exist)

## 2. Batch Generation — Namespace & Structure

- [x] 2.1 Generate `package`, `entity`, `entitytype`, `unmappedtransferobject`, `mappedtransferobject`, `mapping`, `enum`, `literal`, `datatype`, `inheritance`, `mixin` at 16/24/32/64 using `nano-banana-imagegen` with all 5 context files

## 3. Batch Generation — Attributes

- [x] 3.1 Generate `attribute`, `attribute_ro`, `derivedattribute` at 16/24/32/64

## 4. Batch Generation — Relations

- [x] 4.1 Generate `one-to-one-1-dir`, `one-to-one-2-dir`, `containment`, `aggregation`, `derived-association`, `derived-aggregation`, `cascadedelete` at 16/24/32/64

## 5. Batch Generation — Operations & Parameters

- [x] 5.1 Generate `action`, `function`, `initializer`, `form`, `delete`, `data` at 16/24/32/64

## 6. Batch Generation — Access & Actors

- [x] 6.1 Generate `actor`, `accesspoint`, `menu_item`, `menu_item_disabled`, `exposedgraph`, `exposedservice_4` at 16/24/32/64

## 7. Batch Generation — UI Components

- [x] 7.1 Generate `view`, `table`, `column`, `datafield`, `referencefield`, `operationform`, `button`, `action_group`, `group`, `tabbar` at 16/24/32/64
- [x] 7.2 Generate `stepper`, `text`, `divider`, `icon`, `placeholder`, `split_horizontal`, `split_vertical` at 16/24/32/64

## 8. Batch Generation — Toolbar & Actions

- [x] 8.1 Generate `find`, `create`, `update`, `ascending`, `descending`, `up`, `down`, `editor`, `tree` at 16/24/32/64

## 9. Batch Generation — CRUD Badges & Decorations

- [x] 9.1 Generate `C_16`, `R_16`, `U_16`, `D_16` at 16/24/32/64
- [x] 9.2 Generate `create_gray`, `create_gray2`, `update_gray`, `update2`, `update3`, `delete_gray`, `delete_widget`, `Add_16x16`, `Create_16x16`, `Delete_16x16` at 16/24/32/64

## 10. Batch Generation — Large Actor Icons

- [x] 10.1 Generate `actor64`, `monitor64` at 16/24/32/64

## 11. Verification

- [x] 11.1 Verify all 74 icons exist in each of the 4 output directories (16/, 24/, 32/, 64/) as PNG with correct dimensions and transparent background
