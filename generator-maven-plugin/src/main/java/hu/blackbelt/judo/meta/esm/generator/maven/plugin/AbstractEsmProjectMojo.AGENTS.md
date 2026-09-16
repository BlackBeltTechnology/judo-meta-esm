# `AbstractEsmProjectMojo.java`

Base `AbstractMojo` every goal in this package extends. Owns classloader setup, ESM
model loading, and artifact/archive resolution; subclasses supply only the generator
action, the template URI map, and the output directory.

## Exports

- `abstract void performExecutionOnEsmParameters(EsmGeneratorParameter.EsmGeneratorParameterBuilder)` — the subclass's generator action.
- `abstract Map<String, URI> provideUriMap()` — template archives/directories to resolve; may return `null`.
- `abstract File getDestination()` — target directory handed to the builder as `targetDirectoryResolver` and `actorTypeTargetDirectoryResolver`.
- `EsmGeneratorParameterBuilder addEsmModel(EsmGeneratorParameterBuilder)` — loads the `esm` parameter.
- `File getArtifact(String url)`, `File getResolvedTemplateDirectory(String url)`, `ArtifactResult getArtifactResult(String url)`.
- `void iterateArchive(File, Function<ArchiveTuplet, Boolean>)`, `File getFileFromArchive(File, String)`, `File extractArchive(File, String)`.
- `public static final String TEMPLATES_BACKEND_PROJECT = "templates/backend-project"`.

## Contracts

- `execute()` order is fixed: `provideUriMap()` → context classloader → `addEsmModel` →
  builder wiring → `performExecutionOnEsmParameters`. A subclass overriding `execute()`
  must still call `super.execute()` or no model and no classloader are installed.
- `execute()` replaces the **thread context classloader** with a `URLClassLoader` over the
  project compile classpath, `PluginDescriptor` artifacts, the plugin `ClassRealm` URLs and
  every `provideUriMap()` URI. Helper/`contextAccessor` class lookups in subclasses only
  resolve after this step.
- `addEsmModel` loads with `validateModel(false)` — this plugin never validates the ESM
  model; a broken model surfaces later in the generator, not here.
- Empty or missing `esm` yields a `null` `esmModel` on the builder rather than a failure.
- URL grammar: `mvn:<coords>` resolves through `RepositorySystem`; an optional `!<subpath>`
  suffix selects a file inside the resolved directory, jar or zip. Anything else is a
  plain filesystem path. A missing artifact file, missing subpath, or missing local file
  raises `MojoExecutionException`.
- `getResolvedTemplateDirectory` returns the artifact file itself unless it ends in
  `.jar`/`.zip`, in which case the subpath is extracted to a fresh temp directory.
- `iterateArchive` dispatches on filename suffix only — `.tgz`/`.tar.gz`, `.zip`/`.jar`,
  `.bz2`/`.tar.bzip2`. Any other suffix throws `IOException`. The callback returning `true`
  stops iteration.
- Every checked exception out of `performExecutionOnEsmParameters` is re-wrapped as
  `MojoExecutionException`.
