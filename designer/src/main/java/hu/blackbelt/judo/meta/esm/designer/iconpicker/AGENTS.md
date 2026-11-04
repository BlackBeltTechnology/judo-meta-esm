# AGENTS.md — `designer/src/main/java/hu/blackbelt/judo/meta/esm/designer/iconpicker`

Material Design Icons browser dialog, registry, and EEF custom widget integration.

| File | Purpose |
| --- | --- |
| `IconBrowserDialog.java` | Dialog rendering a searchable grid of 32x32 Material Design icons. Extends `TitleAreaDialog`, filtering icon cells dynamically by name, alias, and tag. |
| `IconPickerController.java` | EEF controller synchronizing icon name strings between model attributes and UI widgets. Extends `AbstractEEFCustomWidgetController`. |
| `IconPickerLifecycleManager.java` | EEF widget lifecycle manager rendering icon preview, text input, and browse button triggering `IconBrowserDialog`. Extends `AbstractEEFWidgetLifecycleManager`. |
| `IconPickerProvider.java` | EEF lifecycle manager provider matching widget identifiers ending in `IconPicker`. Implements `IEEFLifecycleManagerProvider`. |
| `MdiIconRegistry.java` | Singleton registry loading Material Design icon metadata from bundle resource `icons/mdi/meta.json`. Exports `getInstance()`, `getIcon(String, int)`, `searchIcons(String)`. |
