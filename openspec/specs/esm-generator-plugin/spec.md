# esm-generator-plugin Specification

## Purpose
Documents the Maven plugin that wraps the ESM generator engine — the Maven goals for generating code from ESM models, creating new projects, managing checksums, and synchronizing gitignore files.

## Implementation
Plugin class: `generator-maven-plugin/src/main/java/hu/blackbelt/judo/meta/esm/generator/maven/plugin/EsmProjectGenerateMojo.java`
Create class: `generator-maven-plugin/src/main/java/hu/blackbelt/judo/meta/esm/generator/maven/plugin/EsmCreateMojo.java`

## Requirements

### Requirement: Maven Goals
The plugin SHALL provide the following Maven goals:

| Goal | Phase | Purpose |
|------|-------|---------|
| `generate` | GENERATE_RESOURCES | Generate code from an ESM model |
| `create` | *(standalone)* | Create a new ESM project with model (does not require existing project) |
| `checksum` | GENERATE_RESOURCES | Recalculate checksums for generated files |
| `clean` | CLEAN | Remove generated files |
| `resetChecksum` | CLEAN | Reset all checksums |
| `synchronizeGitignore` | PROCESS_RESOURCES | Update .gitignore with generated file paths |

### Requirement: Generate Goal Configuration

| Parameter | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| `esm` | String | yes | - | Path or Maven URL to ESM model file |
| `actors` | List&lt;String&gt; | no | *(all)* | List of actor FQNames to generate for |
| `type` | String | no | `"fullstack-project"` | Descriptor name to use |
| `destination` | File | yes | - | Output directory |
| `uris` | List&lt;String&gt; | yes | - | Template URIs (file paths or `mvn:` URLs) |
| `helpers` | List&lt;String&gt; | no | - | TemplateHelper class names |
| `scanDependencies` | boolean | no | false | Auto-discover @TemplateHelper classes |
| `scanPackages` | List&lt;String&gt; | no | - | Packages to scan for helpers |
| `contextAccessor` | String | no | - | Custom context accessor class |
| `validateChecksum` | boolean | no | true | Validate checksums during generation |
| `parameterFiles` | List&lt;String&gt; | no | - | Properties files for template variables |
| `variablePrecedence` | String | no | - | Order for variable resolution |
| `templateParameters` | Map | no | - | Key-value template parameters |

### Requirement: Maven URL Protocol
The plugin SHALL support Maven artifact resolution via `mvn:` protocol for template URIs.

| Format | Meaning |
|--------|---------|
| `mvn:groupId:artifactId:version` | Resolve artifact from Maven repository |
| `mvn:groupId:artifactId:version!path/in/jar` | Extract directory from inside artifact |

Supported archive formats: `tgz`, `tar.gz`, `zip`, `jar`, `bz2`

#### Scenario: Template URI resolution
- **GIVEN** a URI `mvn:hu.blackbelt.judo:judo-ui-react-template:1.0.0!ui-react`
- **WHEN** the plugin resolves this URI
- **THEN** it SHALL:
  1. Resolve the Maven artifact `hu.blackbelt.judo:judo-ui-react-template:1.0.0`
  2. Extract the `ui-react` directory from the artifact
  3. Make the templates available to the generator engine

### Requirement: ESM Model Loading
The generate goal SHALL load the ESM model via `EsmModel.loadEsmModel()`:

#### Scenario: File path model
- **GIVEN** `esm` parameter is a file path (e.g., `/path/to/model.model`)
- **THEN** the model SHALL be loaded directly from the filesystem

#### Scenario: Maven URL model
- **GIVEN** `esm` parameter is a Maven URL (e.g., `mvn:group:artifact:version`)
- **THEN** the artifact SHALL be resolved and the model loaded from the resolved file

### Requirement: Actor Filtering
The generate goal SHALL filter which actors to generate for.

#### Scenario: No actor filter
- **GIVEN** `actors` parameter is empty or not set
- **THEN** code SHALL be generated for ALL actor types in the model

#### Scenario: Actor filter specified
- **GIVEN** `actors` contains `["com::example::AdminActor", "com::example::UserActor"]`
- **THEN** code SHALL only be generated for those specific actor types
- **AND** other actor types SHALL be skipped

### Requirement: Template Helper Discovery
The plugin SHALL support automatic and manual discovery of Handlebars helper classes.

#### Scenario: Manual helper registration
- **GIVEN** `helpers` contains `["com.example.MyHelper"]`
- **THEN** the class SHALL be loaded and registered as a template helper

#### Scenario: Automatic helper scanning
- **GIVEN** `scanDependencies = true` and `scanPackages` contains `["com.example"]`
- **THEN** all classes annotated with `@TemplateHelper` in the specified packages SHALL be discovered and registered

### Requirement: Template Parameters
The plugin SHALL support template parameter injection from multiple sources.

| Source | Priority | Description |
|--------|----------|-------------|
| `templateParameters` | Configurable | Direct key-value parameters in POM |
| `parameterFiles` | Configurable | Properties files on disk |
| `variablePrecedence` | Controls | Which source takes priority on conflict |

#### Scenario: Parameter available in template
- **GIVEN** `templateParameters` contains `{"appName": "MyApp"}`
- **WHEN** a template references `{{appName}}`
- **THEN** it SHALL resolve to `"MyApp"`

### Requirement: Create Goal
The create goal SHALL scaffold a new ESM project without requiring an existing Maven project.

- `requiresProject = false` — can run standalone
- Creates initial model file and project structure

### Requirement: Gitignore Synchronization
The synchronizeGitignore goal SHALL update the project's `.gitignore` to include paths of all generated files, preventing accidental commits of generated code.
