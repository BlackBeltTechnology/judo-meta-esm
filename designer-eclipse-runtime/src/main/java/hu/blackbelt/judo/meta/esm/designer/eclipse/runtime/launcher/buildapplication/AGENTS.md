# AGENTS.md — `designer-eclipse-runtime/src/main/java/hu/blackbelt/judo/meta/esm/designer/eclipse/runtime/launcher/buildapplication`

Launch execution and state tracking for JUDO application Maven builds inside Eclipse.

| File | Purpose |
| --- | --- |
| `JudoBuildApplicationLaunchStateTracker.java` | Tracks debug launch lifecycle events for application build jobs. Exports `IBuildApplicationStateChangeListener` (with states `STOPPED`, `RUNNING`, `ERROR`), `addBuildApplicationStateChangeListener(IBuildApplicationStateChangeListener)`, `removeBuildApplicationStateChangeListener(IBuildApplicationStateChangeListener)`. Inspects termination exit codes to report completion or failure. |
| `JudoBuildApplicationLauncher.java` | Creates and executes Eclipse m2e launch configurations for building the application folder. Exports `buildApplication(IProject, IProgressMonitor)`, `isBuildApplicationLaunch(ILaunch)`, `getApplicationDirectory(IProject)`. Requires existing `application` folder under target project. |
