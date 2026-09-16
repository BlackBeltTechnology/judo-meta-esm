# `EsmProjectGenerateMojo.java`

Goal `generate`, default phase `generate-resources`, `ResolutionScope.COMPILE`,
`threadSafe = true`. The main code-generation goal: runs the templates named by `type`
over the loaded ESM model into `destination`.

## Behaviour

- `provideUriMap()` resolves every `uris` entry via `getResolvedTemplateDirectory` into a
  `LinkedHashMap` — declaration order is template precedence.
- `performExecutionOnEsmParameters()` collects helper classes from the explicit `helpers`
  list plus, when `scanDependencies` is true, a `TemplateHelperFinder` scan of
  `scanPackages`; resolves a `contextAccessor` (explicit parameter wins over the scanned
  one); assembles template variables; then calls `EsmGenerator.generateToDirectory` with
  `validateChecksum`.

## Parameters

`type` (default `fullstack-project`), `destination` (default
`${project.basedir}/target/fullstack-project`), `uris`, `helpers`, `parameterDirectory`
(default `${project.basedir}/target/fullstack-project`), `parameterFiles` (default
`judo-version.properties,generator-parameter.properties`), `variablePrecedence` (default
`projectProperties,templateVariables,propertiesFiles,environmentVariables,systemProperties`),
`templateParameters`, `contextAccessor`, `scanDependencies` (default `true`),
`validateChecksum` (default `true`), `scanPackages`.

## Contracts

- `variablePrecedence` is applied **last-wins**: each listed source overwrites keys set by
  earlier ones, so the last entry has the highest precedence. Reordering it silently
  changes which value a template sees.
- Recognised precedence tokens are `projectProperties`, `templateVariables`,
  `propertiesFiles`, `environmentVariables`, `systemVariables`. An unrecognised token is
  silently ignored. `systemProperties` — present in the **default** value — is not a
  recognised token, and `systemVariables` reads `System.getenv()`, not system properties.
- `parameterFiles` entries are looked up relative to the file itself, then
  `parameterDirectory`, then `destination`; a file missing from all three logs a warning
  and is skipped.
- Variable keys are normalised via `EsmGenerator.generalizeName`; `null` keys or values
  are dropped.
- An unloadable `helpers` entry is logged and skipped; an unloadable explicit
  `contextAccessor` throws `IllegalArgumentException`.
- With `validateChecksum = true`, generation refuses to overwrite generated files whose
  checksum drifted — clear with the `checksum` or `resetChecksum` goal.
