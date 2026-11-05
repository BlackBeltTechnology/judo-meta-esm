# AGENTS.md — `designer-wizard/src/org/eclipse/wb/swt`

WindowBuilder SWT resource manager caching colors, fonts, images, and cursors.

| File | Purpose |
| --- | --- |
| `SWTResourceManager.java` | Caches and manages SWT display resources across controls. Exports `getColor(RGB)`, `getImage(String)`, `getFont(String, int, int)`, `getCursor(int)`, `dispose()`. Callers must explicitly invoke `dispose()` on shutdown to release native OS graphics handles. |
