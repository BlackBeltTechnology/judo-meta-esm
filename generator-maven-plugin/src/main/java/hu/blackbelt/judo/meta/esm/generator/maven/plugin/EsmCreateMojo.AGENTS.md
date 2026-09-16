# `EsmCreateMojo.java`

Goal `create` — bootstraps a brand-new JUDO project directory from the fullstack project
templates. Declared `requiresProject = false`, `ResolutionScope.NONE`, `threadSafe = true`,
so it runs standalone outside any existing project.

## Behaviour

- Overrides `execute()`: loads classpath resource `DefaultModel.model`, renames the first
  ESM namespace (`EsmModelResourceSupport.getStreamOfEsmNamespaceModel().findFirst()`) to
  `modelName`, saves it as `<modelDirectory>/<modelName>.model`, sets inherited field `esm`
  to that path, then calls `super.execute()`.
- `provideUriMap()` resolves every `uris` entry through `getResolvedTemplateDirectory`
  into an insertion-ordered `LinkedHashMap` — declaration order is template precedence.
- `performExecutionOnEsmParameters()` builds the generator context with
  `descriptorName = type`, resolved helpers and `contextAccessor`, then calls
  `EsmGenerator.generateToDirectory`.

## Parameters

`modelName` (required), `groupId` (required), `version` (default `1.0.0-SNAPSHOT`),
`type` (default `fullstack-project`), `uris` (defaults to the
`judo-esm-fullstack-project-template-common` + `-root` mvn coordinates),
`helpers`, `versionProperties` (default `./judo-version.properties`), `contextAccessor`,
`scanDependencies` (default `true`), `validateChecksum` (default `true`), `scanPackages`,
`modelDirectory` (default `./model`), `destination` (default `./`).

## Contracts

- `versionProperties` **must** exist — absence throws
  `MojoExecutionException("Could not load …")` before any generation. Its entries
  interpolate `${…}` placeholders inside `uris` via `StringSubstitutor`, which is how the
  template version is pinned.
- Property keys are normalised through `EsmGenerator.generalizeName` before becoming
  template variables; `createdModelName`, `groupId` and `version` are added on top and win.
- A `helpers` class that fails to load is logged as an error and skipped, not fatal; an
  unloadable explicit `contextAccessor` throws `IllegalArgumentException`.
- With `scanDependencies = true`, a classpath scan finding no `@TemplateHelper` logs a
  warning only.
- `modelDirectory` is created when absent; an existing `<modelName>.model` is overwritten.
