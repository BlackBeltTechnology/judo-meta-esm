# AGENTS.md — `designer/src/main/java/hu/blackbelt/judo/meta/esm/designer/colorpicker`

Eclipse EEF custom color picker widget components and controller lifecycle adapters.

| File | Purpose |
| --- | --- |
| `ColorHelper.java` | Converts and caches RGB/RGBA color values via JFace `ColorRegistry`. Exports `getColor(RGB)`, `parseColor(String)`, `toColor(RGB, int)`. |
| `ColorPicker.java` | SWT `CLabel` control rendering a rectangular color preview block. Exports `getColorImage(Color)`, `getSelectedColor()`, `setSelectedColor(Color)`. |
| `ColorPickerController.java` | EEF controller evaluating model value expressions and propagating selected color changes. Implements `IColorPickerController` extending `AbstractEEFCustomWidgetController`. |
| `ColorPickerLifecycleManager.java` | Lifecycle manager creating composite UI containing `ColorPicker`, hex text field, and alpha scale slider. Implements `AbstractEEFWidgetLifecycleManager`. Opens native `ColorDialog` on mouse click. |
| `ColorPickerProvider.java` | EEF widget lifecycle manager provider matching custom widget identifiers ending with `ColorPicker`. Implements `IEEFLifecycleManagerProvider`. |
| `IColorPickerController.java` | Controller interface for color picker widget interactions. Extends `IEEFWidgetController`, defining `onNewValue(Consumer<Color>)`, `removeNewValueConsumer()`, `updateValue(RGBA)`. |
