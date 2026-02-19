## Why

The `docs/icons.md` documents all ESM designer icons individually but provides no composite visual reference. An image generation LLM (e.g., Gemini) cannot efficiently use the current doc as style context — it needs a single grid image showing all icons together with position mapping and style description.

## What Changes

- Generate a composite grid PNG image (`docs/icon-grid.png`) from all `designer/icons/` files (PNG + GIF), organized by category with icons at native sizes (8x8, 16x16, 64x64, 256x256)
- Add a grid position identifier (e.g., `[2a]`) to every icon entry in `docs/icons.md`
- Add a new "Grid Reference" section to `icons.md` with the composite image, position lookup table, and a style description paragraph optimized for LLM context

## Capabilities

### New Capabilities
- `icon-grid-index`: Composite grid image generation and grid-position-annotated icon reference documentation for LLM consumption

### Modified Capabilities

(none)

## Impact

- New file: `docs/icon-grid.png` (composite image)
- Modified file: `docs/icons.md` (grid positions added, new reference section)
- Requires ImageMagick (`montage`/`convert`) for grid image generation
