## Context

The ESM designer is a Sirius-based Eclipse plugin (`hu.blackbelt.judo.meta.esm.designer`) that provides a visual editor for ESM models. It already has:

- **Custom EEF widgets**: The `colorpicker` package demonstrates the pattern for custom property sheet widgets (Provider → LifecycleManager → Controller → SWT widget), registered via `plugin.xml` extension point `org.eclipse.eef.ide.ui.eefLifecycleManagerProvider`.
- **Tree label customization**: `EsmNavigatorLabelProvider` (implements `IStyledLabelProvider`) renders all Model Explorer tree labels via `getStyledText()`. Only `getStyledText()` is called by the Common Navigator framework — `getText()` is NOT used for rendering.
- **Icon properties**: The metamodel already defines `iconName` (EString) on `VisualElement` and `applicationIcon` (EString) on `ActorType`. These store MDI icon names as strings.
- **CLI module**: A client-server CLI JAR (`cli/`) with commands for model operations (start, stop, query). New commands can be added here.
- **No icon assets**: Currently there are no MDI icon images bundled with the designer. Users type icon names blindly.

## Goals / Non-Goals

**Goals:**
- Provide a visual icon browser dialog for selecting MDI icons in the property sheet
- Bundle pre-rendered MDI icon PNGs (16x16, 24x24, 32x32) as git-committed resources
- Display MDI icons next to elements in the Model Explorer tree
- Show DataColumn labels (e.g., `myColumn "Column Label"`) instead of type name in tree
- Provide a CLI command to download and update MDI icon assets

**Non-Goals:**
- Custom/user-uploaded icons — only MDI icons from pictogrammers.com/library/mdi/
- SVG rendering at runtime — pre-rendered PNGs only
- Animated icons or icon color customization
- Changes to the ESM metamodel (ecore) — uses existing `iconName` EString attributes
- Icon display in the Sirius diagram editor (only Model Explorer tree)

## Decisions

### 1. Icon source: `@mdi/svg` npm package

**Decision**: Download MDI icons via the `@mdi/svg` npm package which contains all SVGs and `meta.json` metadata.

**Rationale**: The npm package is the official distribution channel, provides machine-readable metadata (`meta.json` with name, aliases, tags, codepoint), and includes all 7000+ icons as individual SVG files. The pictogrammers.com website is for browsing, not programmatic access.

**Alternatives considered**:
- Scraping pictogrammers.com website — fragile, no API, rate limiting
- GitHub releases — less structured than npm, same content

### 2. Pre-rendered PNGs committed to git

**Decision**: Convert SVGs to PNGs at 16x16, 24x24, 32x32 using a CLI command, and commit the PNGs to git in the designer bundle's resources.

**Rationale**: Eclipse SWT `Image` class works natively with PNG. Pre-rendering avoids runtime SVG dependencies (Apache Batik is heavy). Git-committed assets ensure no build-time tooling requirements and work in offline/CI environments.

**Storage location**: `designer/icons/mdi/` with subdirectories `16/`, `24/`, `32/` containing `<icon-name>.png` files. The `meta.json` file is stored at `designer/icons/mdi/meta.json`. A `version.txt` file at `designer/icons/mdi/version.txt` records the `@mdi/svg` npm package version used for the download (e.g., `7.4.47`).

**Size estimate**: ~7000 icons × 3 sizes × ~500 bytes avg = ~10MB total (small monochrome PNGs).

### 3. Icon registry as singleton in designer bundle

**Decision**: Implement `MdiIconRegistry` as a singleton class in the designer bundle that lazily loads `meta.json` and provides icon `Image` objects by name and size.

**Rationale**: The registry needs to be accessible from multiple UI components (label provider, property sheet widget, browser dialog). A singleton within the designer bundle avoids OSGi service complexity. Icons are loaded on-demand and cached using SWT `ImageRegistry`.

**Alternatives considered**:
- OSGi Declarative Service — overkill for bundle-internal use, adds registration complexity
- Static utility class — no caching, no lifecycle management

### 4. Icon browser dialog following ColorPicker pattern

**Decision**: Implement the icon browser as a custom EEF widget following the existing `colorpicker` pattern: `IconPickerProvider` → `IconPickerLifecycleManager` → `IconPickerController`. The lifecycle manager creates a composite with a text field + browse button. The browse button opens an `IconBrowserDialog` (SWT `TitleAreaDialog`).

**Rationale**: This follows the established pattern in the codebase. The EEF lifecycle manager provider is already registered via `plugin.xml` and is the standard way to add custom property sheet widgets in Sirius.

**Dialog design**: Grid of icon images (32x32) with a search text field at the top. Typing filters icons by name, aliases, and tags from `meta.json`. Selecting an icon sets the value. The dialog uses SWT `ScrolledComposite` with lazy image loading for performance with 7000+ icons.

### 5. SVG-to-PNG conversion using Apache Batik in CLI

**Decision**: Use Apache Batik Transcoder in the CLI module for SVG-to-PNG conversion.

**Rationale**: Batik is a mature, pure-Java SVG renderer that can produce PNGs at any size. It has no native dependencies, runs on all platforms, and is well-suited for batch conversion. The CLI already packages as a fat JAR, so adding Batik is straightforward.

**Alternatives considered**:
- ImageMagick/Inkscape via shell — requires external tools installed, not portable
- Node.js (sharp, svg2png) — adds Node.js dependency to a Java project
- Java2D manual SVG parsing — SVGs use complex paths, not feasible

### 6. Tree label enhancement in EsmNavigatorLabelProvider

**Decision**: Extend the existing `getStyledText()` method in `EsmNavigatorLabelProvider` to:
- Overlay MDI icons for elements with a non-empty `iconName` property (using `getImage()` override)
- Show DataColumn labels as `dataFeatureName "label"` format

**Rationale**: All tree label rendering goes through `getStyledText()` (not `getText()`). The `getImage()` method from `ILabelProvider` can be overridden to provide custom icons alongside the styled text.

## Risks / Trade-offs

- **Repository size increase (~10MB of PNGs)** → Acceptable for a development tool. PNGs compress well in git packfiles. Icon updates are infrequent.
- **7000+ icons in dialog performance** → Mitigated by lazy loading, search filtering, and virtual/paginated grid. Only visible icons are rendered.
- **MDI version updates** → CLI command saves the downloaded version in `version.txt`. On re-run, it can compare the installed version against the latest available version from npm to determine if an update is needed.
- **SWT Image resource management** → `MdiIconRegistry` uses SWT `ImageRegistry` which handles disposal. Icons loaded per-display lifecycle.
- **Batik dependency size in CLI JAR** → Batik adds ~5MB to CLI JAR. Acceptable since CLI is not distributed with the Eclipse plugin.
