# AGENTS.md — `generator-engine/src/test/java/hu/blackbelt/judo/meta/esm/generator/engine`

Test fixtures, unit tests, and template helper resolvers for validating code generation workflows against ESM models.

| File | Purpose |
| --- | --- |
| `EsmGeneratorTest.java` | Tests ignore path resolution during code generation. Verifies `EsmGenerator.getIgnoredFileMatcher` correctly matches exact file patterns and ant-style wildcards (`**/pom.xml`). |
| `Northwind2UiApplicationTest.java` | Integration test generating UI application artifacts from `NorthwindEsmModel`. Configures model execution parameters, template lookup via `TemplateHelperFinder`, and verifies file generation into target directory. |
| `TestHelper.java` | Handlebars template helper extending `StaticMethodValueResolver`. Exports static path and naming utilities (`plainName`, `pathName`, `path`, `packageName`, `modelName`, `fqClass`, `fqClassWithoutModel`). |
