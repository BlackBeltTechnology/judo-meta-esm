# AGENTS.md — `designer-eclipse-runtime/src/main/java/hu/blackbelt/judo/meta/esm/designer/eclipse/runtime/launcher/backend`

Launch configuration management and process lifecycle tracking for the JUDO application backend server.

| File | Purpose |
| --- | --- |
| `JudoApplicationBackendLaunchStateTracker.java` | Tracks backend launch lifecycle events and monitors HTTP health endpoint status. Exports `IBackendStateChangeListener` (with states `STARTING`, `STOPPED`, `RUNNING`, `ERROR`), `addBackendStateChangeListener(IBackendStateChangeListener)`, `removeBackendStateChangeListener(IBackendStateChangeListener)`. Polls health endpoint on background thread while launch runs. |
| `JudoApplicationBackendLauncher.java` | Configures and controls Eclipse debug launch processes for the application backend Maven runner. Exports `startApplicationBackendServer(IProject)`, `stopApplicationBackendServer()`, `isBackendLaunch(ILaunch)`, `getApplicationBackendDirectory(IProject)`. |
