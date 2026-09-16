# `JudoModelingProjectWorkspaceConfigurator.java`

Creates a new JUDO modeling project, or upgrades an existing workspace project
into one. `@SuppressWarnings("restriction")` — leans on internal Sirius API.

Entry point is the static factory
`run(IProject project, IProgressMonitor progressMonitor, ProjectCreationData data)`;
the constructor is private and performs the whole configuration, so `run`
returns an already-configured instance. Accessors `getProject()` and
`getProjectCreationData()` expose the outcome — `getProjectCreationData()` may
differ from the argument, because the configurator rebuilds it from the model it
found on disk.

Contracts a caller can violate:
- Passing both `project` and `data` as null throws
  `Exception("Project or project creation data have to be set")`.
- A null `IProgressMonitor` is replaced by `NullProgressMonitor`; the monitor is
  split via `SubMonitor.convert(..., 100)`.
- `deleteOnError` is set exactly when `project == null`. A failure during
  configuration of a freshly created project deletes that project and rethrows;
  a failure while upgrading an EXISTING project is swallowed, leaving it
  half-configured.
- More than one `*.model` file across the `model` folder and the project root
  throws `"Multiple model found on model directory. Only one .model file can be
  in project."` Model file names must match `[_a-zA-Z0-9]*\.model`.
- If no model is found and no `ProjectCreationData` was supplied, configuration
  returns without touching the project.

What it does: creates the project through
`ModelingProjectManager.INSTANCE.createNewModelingProject` and seeds it with
`JudoProjectGeneratorLauncher.createNewProject` when new; ensures the `model`
folder; loads the ESM model via `EsmModelResourceSupport.loadEsm` with
`validateModel(false)`, takes the first `Model` from
`getStreamOfEsmNamespaceModel()` (throws `"No Model Namespace entry found in
model"` otherwise), and derives defaults `groupId=com.example`,
`artifactId`/`projectName` = model name, `version=1.0.0-SNAPSHOT`. A model
sitting in the project root is `EcoreUtil.copy`-ed, renamed to the project name,
written to `model/<projectName>.model`, and the original is DELETED.

Then it installs resource filters (`org.eclipse.ui.ide.multiFilter`,
expression `1.0-name-matches-<caseSensitive>-<regexp>-<pattern>`) excluding build
output dirs `target`, `build`, `HornetqJournalStore`, `hsqldb`, `ObjectStore`,
`.nodejs`, `node_modules` and generated model files `*-esm.model`, `*-ui.model`,
`*-keycloak.model`, `*-asm.model`, `*-psm.model`, `*-expression.model`,
`*-measure.model`, `*-script.model`, `*-rdbms_*.model`, `*-psm2asm.model`,
`*-psm2measure.model`, `*-asm2keycloak.model`, `*-asm2rdbms_*.model`. Filters are
added only when an identical expression is absent, so the pass is idempotent.

Natures added (only if `workspace.validateNatureSet` returns `IStatus.OK`):
`org.eclipse.m2e.core.maven2Nature`, `org.eclipse.sirius.nature.modelingproject`.

Finally it creates the local representations file when the session is missing,
adds the model as a semantic resource (`AddSemanticResourceCommand`), selects
every viewpoint registered for the `model` extension
(`ViewpointSelection.getViewpoints("model")`; empty set throws `"Could not found
viewport for model file extension "`), creates the representation and opens the
editor via `DialectUIManager.INSTANCE.openEditor`.
