# AGENTS.md — `generator-engine/src/main/java/hu/blackbelt/judo/meta/esm/generator/engine`

Core code generator engine executing Handlebars and SpEL templates over ESM models.

| File | Purpose |
| --- | --- |
| `EsmGenerator.java` | Coordinates template generation across `ActorType` targets, handles checksum verification, and reconciles `.gitignore`. Exports `execute(EsmGeneratorParameter)`, `mapEsmParameters(EsmGeneratorParameter)`, `generateToDirectory(EsmGeneratorParameter)`. |
| `EsmGeneratorParameter.java` | Parameter holder configuring input `EsmModel`, target directory resolvers, actor predicates, context variables, and checksum flags. Annotated with `@Builder(builderMethodName = "esmGeneratorParameter")`. |
