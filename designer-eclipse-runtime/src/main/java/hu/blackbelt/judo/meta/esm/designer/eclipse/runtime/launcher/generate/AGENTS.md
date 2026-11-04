# AGENTS.md — `designer-eclipse-runtime/src/main/java/hu/blackbelt/judo/meta/esm/designer/eclipse/runtime/launcher/generate`

Eclipse launcher for JUDO application generation via Maven execution.

| File | Purpose |
| --- | --- |
| `JudoApplicationGeneratorLauncher.java` | Builds and launches Maven compile goal configured with `-DgenerateRoot=true -DgenerateApplication=true -DskipApplicationBuild=true`. Exports `generateApplication(IProject, IProgressMonitor)`, `getLaunchConfigurationType()`. |
