## Why

The ESM metamodel already supports icon names as string properties (`iconName` on `VisualElement`, `applicationIcon` on `ActorType`), but the designer provides no visual tooling for browsing or selecting from the 7000+ Material Design Icons (MDI) available at pictogrammers.com/library/mdi/. Users must manually type icon names without preview, validation, or discoverability. Additionally, DataColumn tree labels show the generic type name "DataColumn" instead of meaningful labels, and icon properties have no visual feedback in the Model Explorer.

## What Changes

- **MDI icon asset management**: CLI skill to download all 7000+ MDI icons from pictogrammers.com/library/mdi/ via the `@mdi/svg` npm package, and pre-render PNGs at 16x16, 24x24, and 32x32 pixels. Pre-rendered PNGs are committed to git (not generated at build time). The downloaded MDI version number is saved (e.g., in a version file) so the downloader and converter can track which version is currently installed and detect when updates are available.
- **Icon registry**: OSGi-compatible registry that loads MDI icon metadata (`meta.json`) and serves icon images by name from the bundled resources.
- **Icon browser dialog**: SWT dialog with search/filter capability for browsing and selecting MDI icons visually. Launched via a browse button alongside the icon name text field in the property sheet.
- **Property sheet integration**: Icon name properties display the current icon preview and allow both direct text entry and browser-based selection.
- **Model Explorer tree enhancements**: Elements with `iconName` set display the corresponding MDI icon in the tree. DataColumn nodes show the label text (e.g., `myColumn "Column Label"`) instead of the generic "DataColumn" string.

## Capabilities

### New Capabilities
- `mdi-icon-assets`: CLI skill for downloading, pre-rendering, and updating MDI icon assets (SVG to PNG conversion at multiple sizes)
- `mdi-icon-registry`: OSGi bundle service that loads MDI metadata and provides icon images by name for use by designer UI components
- `mdi-icon-browser-dialog`: SWT icon browser dialog with search/filter for visual icon selection in property sheets
- `mdi-icon-tree-display`: Model Explorer tree label enhancements showing MDI icons and DataColumn display labels

### Modified Capabilities
- `designer`: Update tree label provider to display MDI icons for elements with `iconName` and show DataColumn labels instead of type name

## Impact

- **designer module**: New SWT dialog class, icon registry, property sheet customization, label provider changes
- **cli module**: New CLI command for icon download/update
- **OSGi bundle**: Icon PNGs and metadata bundled as resources
- **Git repository**: ~7000 icons x 3 sizes = ~21000 PNG files added to git (small 16-32px PNGs)
- **Dependencies**: SVG-to-PNG rendering library needed for the CLI skill (e.g., Apache Batik or similar)
- **No metamodel changes**: Uses existing `iconName` (EString) and `applicationIcon` (EString) attributes
