## 1. MDI Icon Assets - CLI Command

- [x] 1.1 Add Apache Batik dependency to `cli/pom.xml`
- [x] 1.2 Implement `MdiUpdateCommand` CLI command that downloads the `@mdi/svg` npm package (tar.gz from npm registry), extracts SVGs and `meta.json`
- [x] 1.3 Implement SVG-to-PNG batch conversion using Batik PNGTranscoder at 16x16, 24x24, 32x32 sizes
- [x] 1.4 Write PNG files to `designer/icons/mdi/{16,24,32}/<name>.png`, `meta.json` to `designer/icons/mdi/meta.json`, and save the `@mdi/svg` package version to `designer/icons/mdi/version.txt`
- [ ] 1.5 Run `mdi-update` command to generate initial icon assets and commit to git

## 2. MDI Icon Registry

- [x] 2.1 Create `MdiIconRegistry` singleton class in `designer/src/main/java/hu/blackbelt/judo/meta/esm/designer/iconpicker/`
- [x] 2.2 Implement `meta.json` loading and parsing (icon name, aliases, tags)
- [x] 2.3 Implement `getIcon(name, size)` method returning SWT `Image` from bundled PNGs with caching via SWT `ImageRegistry`
- [x] 2.4 Implement `getIconNames()` returning sorted list of all icon names
- [x] 2.5 Implement `searchIcons(query)` filtering by name, aliases, and tags (case-insensitive substring match)

## 3. Icon Browser Dialog

- [x] 3.1 Create `IconBrowserDialog` extending SWT `TitleAreaDialog` with search text field and scrollable icon grid
- [x] 3.2 Implement icon grid layout showing 32x32 icons with name tooltips, using lazy image loading for visible viewport only
- [x] 3.3 Implement search filtering that updates the grid as the user types
- [x] 3.4 Implement icon selection: clicking an icon highlights it, OK returns the icon name, Cancel returns null

## 4. EEF Icon Picker Widget (Property Sheet)

- [x] 4.1 Create `IconPickerProvider` implementing `IEEFLifecycleManagerProvider`, matching on widget identifiers ending with "IconPicker"
- [x] 4.2 Create `IconPickerLifecycleManager` extending `AbstractEEFWidgetLifecycleManager` with text field + browse button + 16x16 icon preview
- [x] 4.3 Create `IconPickerController` implementing `IEEFWidgetController` for reading/writing the icon name EString property
- [x] 4.4 Register `IconPickerProvider` in `designer/plugin.xml` via `org.eclipse.eef.ide.ui.eefLifecycleManagerProvider` extension point
- [x] 4.5 Update `designer/META-INF/MANIFEST.MF` to export the `iconpicker` package if needed

## 5. Odesign Integration

- [x] 5.1 Update `esm.odesign` to use the IconPicker custom widget for `VisualElement.iconName` property
- [x] 5.2 Update `esm.odesign` to use the IconPicker custom widget for `ActorType.applicationIcon` property

## 6. Model Explorer Tree Enhancements

- [x] 6.1 Override `getImage()` in `EsmNavigatorLabelProvider` to return MDI icon (16x16) from `MdiIconRegistry` for elements with non-empty `iconName`
- [x] 6.2 Handle `ActorType.applicationIcon` in `getImage()` for MDI icon display
- [x] 6.3 Add `DataColumn` handler in `getStyledText()` to show `dataFeatureName "label"` format instead of "DataColumn"
- [x] 6.4 Update `plugin.xml` possibleChildren to include `DataColumn` for label provider coverage

## 7. Build and Validation

- [x] 7.1 Add `icons/mdi/` to `designer/build.properties` so PNGs are included in the OSGi bundle (already covered by `icons/` entry)
- [x] 7.2 Verify designer plugin builds with `mvn clean install` (Tycho)
- [ ] 7.3 Test icon browser dialog opens and displays icons correctly in Eclipse runtime
- [ ] 7.4 Test DataColumn tree labels display correctly in Model Explorer
