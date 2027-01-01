# `designer-eclipse-runtime/src/main/resources` — packaged version-updater pin

| File | Purpose |
|---|---|
| `judo-version.properties` | Classpath copy of the version-updater pin shipped in the runtime bundle. Sets `judo-version-updater-maven-plugin-version`, the plugin coordinate the designer's version-update launch resolves. Diverges from the stale `src/main/java/judo-version.properties`; this resources copy wins at runtime. |
