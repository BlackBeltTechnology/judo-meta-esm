# AGENTS.md — `generator-maven-plugin-test/src/test/resources/base/test1`

Handlebars template fixtures for testing baseline actor-type and factory generation rules in the maven plugin.

| File | Purpose |
| --- | --- |
| `actorToDelete.hbs` | Baseline template fixture targeting deletion during plugin template override testing. |
| `actorToNotGenerated.hbs` | Baseline template fixture testing conditional exclusion via false expression evaluation. |
| `actorToOverride.hbs` | Baseline template fixture rendering actor metadata, extra parameter, and version token (`testVersion`). |
| `actorToReplace.hbs` | Baseline template fixture rendering actor metadata and version token, targeted for replacement. |
| `baseFactory.hbs` | Factory template fixture rendering the injected context instance identifier (`{{ self }}`). |
| `language.hbs` | Language properties template fixture outputting language code (`Lang: {{ self }}`). |
