# AGENTS.md — `designer-eclipse-runtime/src/main/java/hu/blackbelt/judo/meta/esm/designer/eclipse/runtime/launcher/versionupdater`

Maven project generator and version updater launcher inside Eclipse.

| File | Purpose |
| --- | --- |
| `JudoProjectGeneratorLauncher.java` | Runs `judo-version-updater-maven-plugin` to scaffold new projects or update existing JUDO version coordinates. Exports `createNewProject(IProject, ProjectCreationData, IProgressMonitor)`, `updateVersions(IProject, IProgressMonitor)`, `getUpdaterVersion()`. Reads plugin version from `judo-version.properties`. |
