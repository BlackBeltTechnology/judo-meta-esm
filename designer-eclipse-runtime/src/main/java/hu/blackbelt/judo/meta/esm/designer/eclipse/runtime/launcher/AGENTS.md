# AGENTS.md — `designer-eclipse-runtime/src/main/java/hu/blackbelt/judo/meta/esm/designer/eclipse/runtime/launcher`

Launch constants and m2e launch integration utilities for Eclipse runtime launchers.

| File | Purpose |
| --- | --- |
| `LaunchUtil.java` | Defines configuration attribute keys `JUDO_PLATFORM_LAUNCHER_TYPE` and `JUDO_PLATFORM_PROJECT` identifying custom JUDO launch configurations. |
| `MavenUtil.java` | Launches Eclipse m2e maven goals programmatically. Exports `getProjectFacade(IProject, IProgressMonitor)`, `launch(IResource, String, String, String, String, String, IProgressMonitor)`. Resolves pom container and configures `ILaunchConfigurationWorkingCopy` with goals and profiles. |
