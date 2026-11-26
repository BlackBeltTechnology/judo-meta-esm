# AGENTS.md — `generator-engine/src/main/java/hu/blackbelt/judo/meta/esm/generator/engine`

Core code generator engine executing Handlebars and SpEL templates over ESM models.

| File | Purpose |
| --- | --- |
| `EsmGenerator.java` | Coordinates template generation across `ActorType` targets, handles checksum verification, and reconciles `.gitignore`. Exports `execute(EsmGeneratorParameter)`, `mapEsmParameters(EsmGeneratorParameter)`, `generateToDirectory(EsmGeneratorParameter)`. Wraps each run in `ModelCache.open(esmModel.getResourceSet())` (helper memoization scope). See change: JNG-6430; See change: yaml-pipeline-generators. Uses commons `hu.blackbelt.judo.generator.commons.BufferedSlf4jLogger` (no Epsilon dep). |
| `EsmGeneratorParameter.java` | Parameter holder configuring input `EsmModel`, target directory resolvers, actor predicates, context variables, and checksum flags. Annotated with `@Builder(builderMethodName = "esmGeneratorParameter")`. |
