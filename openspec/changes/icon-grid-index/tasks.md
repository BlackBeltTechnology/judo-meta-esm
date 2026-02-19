## 1. Grid Image Generation

- [x] 1.1 Create ImageMagick script (`docs/generate-icon-grid.sh`) that composites all `designer/icons/` files (PNG + GIF, excluding `none.png`) into a single `docs/icon-grid.png` with category section labels and 24px cell spacing for 16x16 icons, native size for 8x8/64x64/256x256
- [x] 1.2 Run the script and verify `docs/icon-grid.png` is generated correctly with all 73 icons visible

## 2. Update icons.md with Grid Positions

- [x] 2.1 Add grid position coordinate (e.g., `[2a]`) to every icon entry in each table in `docs/icons.md`
- [x] 2.2 Add undocumented icons to `icons.md` (CRUD letter badges C/R/U/D at 8x8 and 16x16, `clear_8`, `entitytype`, `exposedgraph`, `exposedservice_4`, `create_gray`, `delete_widget`, `update2`, `update_gray`, `separator`, `Add_16x16`, `Create_16x16`, `Delete_16x16`)

## 3. LLM Grid Reference Section

- [x] 3.1 Add "Grid Reference" section to `docs/icons.md` with embedded composite image, compact position lookup table, and pixel-art style description paragraph for LLM context
