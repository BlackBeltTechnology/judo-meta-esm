# `ProjectCreationData.java`

Immutable-by-convention carrier of the inputs needed to create a JUDO project.
Exports getters `getProjectName`, `getTemplateModel` (ESM `Model`),
`getGroupId`, `getArtifactId`, `getVersion`, and static `builder()` returning
nested `Builder` with `withProjectName`/`withTemplateModel`/`withGroupId`/
`withArtifactId`/`withVersion`/`build`.

No field is validated and `build()` hands back the same instance the builder
mutated, so a builder must not be reused after `build()`.