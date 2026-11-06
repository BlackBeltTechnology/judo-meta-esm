# AGENTS.md — `model/src/main/java/hu/blackbelt/judo/eclipse/esm`

Eclipse UI plug-in activator controlling the OSGi bundle lifecycle for ESM models.

| File | Purpose |
| --- | --- |
| `Activator.java` | OSGi bundle activator extending `AbstractUIPlugin`. Exports `PLUGIN_ID = "hu.blackbelt.judo.meta.esm"`, `start(BundleContext)`, `stop(BundleContext)`, and `getDefault()` to track singleton plug-in instance. |
