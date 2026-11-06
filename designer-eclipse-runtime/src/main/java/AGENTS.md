# `designer-eclipse-runtime/src/main/java` — source-root copy of the version-updater pin

Java packages under this root carry their own `AGENTS.md`. Only the non-Java file is rowed here.

| File | Purpose |
|---|---|
| `judo-version.properties` | Single-key properties file pinning `judo-version-updater-maven-plugin-version` to `1.0.0.20231027_121339_45b7ebd2_develop`, read by `UpdateVersionsActionDelegate` when it launches the version updater. This source-root copy is older than the packaged `src/main/resources/judo-version.properties`; the resources copy is the one on the bundle classpath, so change both or the runtime pin will not move. |
