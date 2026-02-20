## Context

72 unique 16x16 icon basenames exist in `designer/icons/` (mix of PNG and GIF). The current 24/ and 32/ directories have 60 PNG icons each (generated earlier in pixel-art style). There is no 16/ directory and no 64/ directory. The goal is to regenerate all icons in a unified flat/modern/sharp style at 4 sizes using Gemini image generation.

## Goals / Non-Goals

**Goals:**
- Generate all 72 icons at 16x16, 24x24, 32x32, and 64x64 in a consistent flat, modern, sharp style
- Use `nano-banana-imagegen` skill with `icon-grid.png`, `icon-Screenshot*.png`, and `icons.md` as style context
- Output to `designer/icons/16/`, `designer/icons/24/`, `designer/icons/32/`, `designer/icons/64/`
- Icons must fill the canvas — no borders, no gaps, no wasted pixels (critical at 16x16)

**Non-Goals:**
- Overwriting original root icons (GIFs and PNGs in `designer/icons/` stay as-is)
- Generating MDI icons (separate collection)
- Generating the special sizes: 8x8 CRUD badges (`C_8`, `R_8`, etc.) or `none.png` (1x1)

## Decisions

### Batch by category, not one-by-one
Generate icons in semantic batches (matching the grid categories: Namespace, Attributes, Relations, etc.). Each batch call to `nano-banana-imagegen` includes:
1. `docs/icon-grid.png` — composite visual reference
2. `docs/icon-Screenshot*.png` — 3 screenshot references showing icons in context
3. `docs/icons.md` — style description + semantic descriptions per icon

This gives the model consistent style context across the batch. Generating one-by-one would lose cross-icon consistency.

### Output format: PNG with transparent background
All outputs are PNG with RGBA transparency, regardless of whether the source was GIF or PNG.

### Naming: match original basename
Output files use the original basename + `.png`. Example: `cascadedelete.gif` → `16/cascadedelete.png`, `24/cascadedelete.png`, etc.

### Size-specific generation, not scaling
Each size is generated natively at its target resolution — not scaled up/down from a single size. This ensures pixel-level sharpness at every size, especially critical at 16x16 where every pixel matters.

### Exclude special icons from batch generation
- `none.png` (1x1 transparent pixel) — keep as-is
- `separator.png` (256x256) — keep as-is
- `actor64.png`, `monitor64.png` (already 64x64) — regenerate at 64x64 but also generate 16/24/32 versions
- 8x8 badges (`C_8`, `R_8`, `U_8`, `D_8`, `clear_8`) — skip, too small for generation

## Risks / Trade-offs

- [Style drift across batches] → Keep all context files in every call. Review each batch before proceeding to the next. Regenerate individual icons if they don't match.
- [Gemini may add borders/padding] → Prompt explicitly: "fill entire canvas, no borders, no margins, no padding". Verify output dimensions match target.
- [72 icons x 4 sizes = 288 images] → Batch by category to keep manageable. Expect ~10-12 generation calls.
- [Some icons are very similar] → Group similar icons in same batch so model sees them together (e.g., `create_gray`, `create_gray2`, `update_gray` in one batch).
