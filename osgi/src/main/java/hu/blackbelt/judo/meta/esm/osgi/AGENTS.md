# AGENTS.md — `osgi/src/main/java/hu/blackbelt/judo/meta/esm/osgi`

| File | Purpose |
| --- | --- |
| `EsmModelBundleTracker.java` | OSGi Declarative Services component tracking bundle lifecycles to discover and register `EsmModel` OSGi services. Reads `Esm-Models` bundle manifest headers, registers models into OSGi service registry upon bundle start, and unregisters them on deactivation. |
