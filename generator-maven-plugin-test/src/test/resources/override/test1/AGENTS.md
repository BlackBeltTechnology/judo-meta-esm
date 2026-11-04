# AGENTS.md — `generator-maven-plugin-test/src/test/resources/override/test1`

Override Handlebars template fixtures providing replacement and partial decoration implementations for maven plugin tests.

| File | Purpose |
| --- | --- |
| `actorReplaced.hbs` | Replacement template fixture prepending `REPLACED` marker before actor metadata and version placeholder (`{{ testVersion }}`). |
| `actorToOverride.override.hbs` | Partial decorator template fixture prepending `DECORATED` before delegating to `test1/actorToOverride.hbs`. |
