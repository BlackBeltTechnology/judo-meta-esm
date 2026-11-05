# AGENTS.md — `generator-maven-plugin-test/src/main/java/hu/blackbelt/esm/archetype/maven/plugin/test`

Template helper methods for Handlebars/SpEL template evaluation in archetype tests.

| File | Purpose |
| --- | --- |
| `TestHelper.java` | Template helper converting qualified model identifier strings into paths, package names, and class names. Annotated with `@TemplateHelper`, extends `StaticMethodValueResolver`. Exports `plainName(String)`, `pathName(String)`, `path(String)`, `packageName(String)`, `modelName(String)`, `fqClass(String, String)`. |
