# icon-regeneration Specification

## Purpose
Regenerate all ESM designer icons using Gemini image generation at multiple sizes (16x16, 24x24, 32x32, 64x64) with a unified, consistent visual style, using style context files and batch-by-category generation.

## Requirements

### Requirement: Generate icons at four sizes
The system SHALL generate each icon at 16x16, 24x24, 32x32, and 64x64 pixels using the `nano-banana-imagegen` skill. Each size MUST be generated natively (not scaled from another size).

#### Scenario: All four sizes produced per icon
- **WHEN** an icon (e.g., `entity`) is processed
- **THEN** four PNG files are created: `16/entity.png` (16x16), `24/entity.png` (24x24), `32/entity.png` (32x32), `64/entity.png` (64x64)

### Requirement: Style context files passed to every generation call
Every call to the `nano-banana-imagegen` skill MUST include the following file paths so Gemini can read them as visual and text context:
- `docs/icon-grid.png`
- `docs/icon-Screenshot 2026-02-16 at 0.44.48.png`
- `docs/icon-Screenshot 2026-02-16 at 0.45.10.png`
- `docs/icon-Screenshot 2026-02-16 at 0.45.16.png`
- `docs/icons.md`

#### Scenario: Gemini receives style context
- **WHEN** a batch generation call is made to `nano-banana-imagegen`
- **THEN** all five context files are included in the call so the model can see the existing style and icon descriptions

### Requirement: Flat modern sharp style with no borders or gaps
All generated icons MUST use a flat, modern, sharp style consistent with the original icon language. Icons MUST fill the entire canvas edge-to-edge with no borders, margins, padding, or gaps. This is critical because icons will be displayed at 16x16 where every pixel counts.

#### Scenario: Icon fills canvas completely
- **WHEN** a 16x16 icon is generated
- **THEN** the icon content extends to the canvas edges with no wasted border pixels

#### Scenario: Style consistency across batch
- **WHEN** multiple icons are generated in one batch
- **THEN** all icons in the batch share the same visual style (line weight, color palette, shape language)

### Requirement: PNG output with transparent background
All generated icons MUST be PNG format with RGBA transparent background.

#### Scenario: Transparent background
- **WHEN** an icon is generated
- **THEN** the output file is PNG with alpha channel transparency (no solid background color)

### Requirement: Output directory structure
Generated 16x16 icons MUST go into `designer/icons/16/`. Generated 24x24 icons MUST go into `designer/icons/24/`. Generated 32x32 icons MUST go into `designer/icons/32/`. Generated 64x64 icons MUST go into `designer/icons/64/`. Original files in the root `designer/icons/` directory MUST NOT be overwritten.

#### Scenario: New 16px directory
- **WHEN** 16x16 icons are generated
- **THEN** they are saved to `designer/icons/16/<name>.png`, not to the root directory

#### Scenario: Original icons preserved
- **WHEN** generation is complete
- **THEN** all original files in `designer/icons/*.png` and `designer/icons/*.gif` remain unchanged

### Requirement: Batch by category
Icons MUST be generated in batches grouped by semantic category (Namespace, Attributes, Relations, Operations, Access, UI Components, Toolbar, CRUD Decorations). Each batch call generates all icons in that category at all four sizes.

#### Scenario: Category batch generation
- **WHEN** the Namespace & Structure category is processed
- **THEN** a single `nano-banana-imagegen` call generates `package`, `entity`, `entitytype`, `unmappedtransferobject`, `mappedtransferobject`, `mapping`, `enum`, `literal`, `datatype`, `inheritance`, `mixin` at all four sizes

### Requirement: Icon scope
The following 72 icon basenames SHALL be regenerated: `accesspoint`, `action`, `action_group`, `actor`, `Add_16x16`, `aggregation`, `ascending`, `attribute`, `attribute_ro`, `button`, `C_16`, `cascadedelete`, `column`, `containment`, `create`, `Create_16x16`, `create_gray`, `create_gray2`, `D_16`, `data`, `datafield`, `datatype`, `delete`, `Delete_16x16`, `delete_gray`, `delete_widget`, `derived-aggregation`, `derived-association`, `derivedattribute`, `descending`, `divider`, `down`, `editor`, `entity`, `entitytype`, `enum`, `exposedgraph`, `exposedservice_4`, `form`, `function`, `group`, `icon`, `inheritance`, `initializer`, `literal`, `mappedtransferobject`, `mapping`, `menu_item`, `menu_item_disabled`, `mixin`, `one-to-one-1-dir`, `one-to-one-2-dir`, `operationform`, `package`, `placeholder`, `R_16`, `referencefield`, `split_horizontal`, `split_vertical`, `stepper`, `tabbar`, `table`, `text`, `tree`, `U_16`, `unmappedtransferobject`, `up`, `update`, `update2`, `update3`, `update_gray`, `view`.

The following are EXCLUDED: `none.png` (1x1), `separator.png` (256x256), 8x8 badges (`C_8`, `R_8`, `U_8`, `D_8`, `clear_8`), `actor64.png`, `monitor64.png` (regenerate these two at 64x64 only, plus generate their 16/24/32 variants).

#### Scenario: actor64 and monitor64 handling
- **WHEN** `actor64` and `monitor64` are processed
- **THEN** new versions are generated at 16x16, 24x24, 32x32, and 64x64 (naming: `16/actor64.png`, `24/actor64.png`, `32/actor64.png`, `64/actor64.png`)
