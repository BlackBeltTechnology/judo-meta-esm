# icon-grid-index Specification

## Purpose
Generate a composite grid image of all ESM designer icons with category grouping, position coordinates, and an LLM-friendly reference section for use as style context in icon generation.

## Requirements

### Requirement: Composite grid image
The system SHALL generate a single PNG image (`docs/icon-grid.png`) containing all icons from `designer/icons/` (excluding `none.png`) arranged in a category-grouped grid. Each icon MUST be rendered at its native size (8x8, ~16x16, 64x64, 256x256). The grid MUST use 24px cell spacing for 16x16 icons (16px icon + 8px gap).

#### Scenario: Grid image generated from mixed formats
- **WHEN** the generation script runs against `designer/icons/` containing both PNG and GIF files
- **THEN** all icons appear in the output `docs/icon-grid.png` as a single composite PNG, grouped by category rows

#### Scenario: Large icons at native size
- **WHEN** the grid includes `actor64.png` (64x64), `monitor64.png` (64x64), and `separator.png` (256x256)
- **THEN** these icons are rendered at their native pixel dimensions, not scaled to 16x16

### Requirement: Grid position coordinates
Every icon entry in `docs/icons.md` MUST include a grid position coordinate in the format `<row><col>` (e.g., `2a`, `8j`). Rows are numeric, columns are lowercase letters. The coordinate MUST appear in the Icon column cell as a label alongside the image preview.

#### Scenario: Icon entry has grid position
- **WHEN** a user reads the `icons.md` table entry for `entity.png`
- **THEN** the entry includes a coordinate like `[2b]` identifying its position in the composite grid image

### Requirement: LLM-friendly grid reference section
`docs/icons.md` MUST contain a "Grid Reference" section that includes:
1. The composite grid image embedded as a markdown image
2. A compact position lookup table mapping coordinates to filenames and descriptions
3. A style description paragraph describing the visual style (pixel-art, color palette, line style, transparency) suitable for an image generation LLM to use as context

#### Scenario: LLM reads grid reference for style context
- **WHEN** an image generation LLM receives the Grid Reference section as context
- **THEN** the section provides a single composite image, a position-to-filename mapping, and a natural language style description sufficient to generate new icons matching the existing set

### Requirement: Category grouping in grid
Icons in the grid MUST be organized by semantic category rows: CRUD Badges (8x8), CRUD Badges (16x16), Namespace & Structure, Attributes, Relations, Operations & Parameters, Access & Actors, UI Components, Toolbar & Actions, CRUD Decorations, Large Icons. Each section MUST have a visible label row in the composite image.

#### Scenario: Related icons appear together
- **WHEN** viewing the grid image
- **THEN** `view`, `table`, `column`, `datafield` are in the same UI Components section, and `action`, `function`, `initializer` are in the same Operations section
