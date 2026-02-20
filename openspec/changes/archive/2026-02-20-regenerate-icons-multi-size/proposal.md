## Why

The current icon set is a mix of legacy GIF files (Eclipse-era, inconsistent styles) and newer PNG pixel-art icons. Many icons only exist as GIF at 16x16 with no 24/32/64 variants. The visual style is inconsistent across the set. We need a unified, consistent icon set across all sizes generated from a single style reference.

## What Changes

- Regenerate all ESM designer icons using Gemini image generation at 4 sizes: 16x16, 24x24, 32x32, 64x64
- New 16x16 versions go into `designer/icons/16/` (originals in root are NOT overwritten)
- Updated 24x24 and 32x32 versions replace existing files in `designer/icons/24/` and `designer/icons/32/`
- New 64x64 versions go into `designer/icons/64/`
- Each generation call MUST pass the following file paths to the `nano-banana-imagegen` skill so Gemini can read them as visual/text context:
  - `docs/icon-grid.png` (composite grid image)
  - `docs/icon-Screenshot 2026-02-16 at 0.44.48.png`
  - `docs/icon-Screenshot 2026-02-16 at 0.45.10.png`
  - `docs/icon-Screenshot 2026-02-16 at 0.45.16.png`
  - `docs/icons.md` (style description + icon descriptions)
- Style: flat, modern, sharp. Consistent with original icon language but unified. No borders or gaps — icons must fill the canvas edge-to-edge because they will be displayed at 16x16. Every pixel counts at that size.

## Capabilities

### New Capabilities
- `icon-regeneration`: Batch regeneration of all ESM designer icons at multiple sizes using Gemini image generation with style context from the icon grid reference

### Modified Capabilities

(none)

## Impact

- New directory: `designer/icons/16/` (regenerated 16x16 PNGs)
- New directory: `designer/icons/64/` (new 64x64 PNGs)
- Modified directory: `designer/icons/24/` (replaced PNGs)
- Modified directory: `designer/icons/32/` (replaced PNGs)
- Original root icons untouched (GIFs and PNGs preserved as-is)
- Requires `nano-banana-imagegen` skill (Gemini image generation)
