## Context

`designer/icons/` contains 74 icon files (35 PNG, 47 GIF, minus overlaps) at mixed sizes (8x8, 14-16x16, 64x64, 256x256). The existing `docs/icons.md` documents them in tables with inline image previews. There is no composite reference image. An LLM generating new icons in this style has no single-image context to work from.

## Goals / Non-Goals

**Goals:**
- Generate a single composite grid PNG showing all icons organized by category at native sizes
- Annotate every icon entry in `icons.md` with a grid position coordinate
- Add an LLM-friendly reference section with the grid image, position lookup, and style description

**Non-Goals:**
- Converting GIFs to PNGs (keep originals as-is)
- Touching the 24/ or 32/ subdirectories
- Modifying or regenerating any icon files
- MDI icons (separate collection, already cataloged externally)

## Decisions

### Grid layout: category-grouped rows, 10-column max
Icons are arranged in rows by semantic category (matching existing icons.md sections): CRUD badges, Namespace, Attributes, Relations, Operations, Access, UI Components, Toolbar, CRUD Decorations, Large icons. This groups related icons visually, which is more useful for an LLM than alphabetical order.

**Alternative**: Alphabetical flat grid — rejected because it loses semantic grouping.

### Coordinate system: `<row><col>` e.g. `2a`, `8j`
Row is numeric (0-18), column is lowercase letter (a-j). Simple, compact, unambiguous. Large icons (64x64, 256x256) get their own rows and span multiple grid cells logically but have a single coordinate for the top-left cell.

### Grid image generation: ImageMagick `convert`
Use `convert` (ImageMagick) to compose icons onto a canvas at computed pixel offsets. Each 16x16 cell gets 24px spacing (16px icon + 8px gap). Section headers are drawn as text labels. The output is a single `docs/icon-grid.png`.

**Alternative**: Python PIL — adds a dependency. ImageMagick is already commonly available.

### `find.png` handling
`find.png` exists only in 24/ and 32/, not at 16px root. It will be noted in the grid reference as "no 16px variant" and excluded from the composite image.

### GIF in montage
ImageMagick handles GIF input natively. The composite output is PNG regardless of input format.

## Risks / Trade-offs

- [ImageMagick not installed] → Script checks for `convert`/`magick` and fails with clear message. User can install via `brew install imagemagick`.
- [Grid becomes stale when icons added] → Document how to regenerate. The script is the source of truth, re-run it after adding icons.
- [Mixed sizes make grid uneven] → Group by size: 8x8 row at top, 16x16 bulk in middle, 64x64 and 256x256 at bottom. Visually clean separation.
