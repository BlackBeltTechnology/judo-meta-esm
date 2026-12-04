## Why

This change is part of the multi-module feature: **adopt-yaml-pipeline**

### Master Feature Context
> Master change for feature `adopt-yaml-pipeline` (JNG-6460, branch `feature/JNG-6460_AdoptYamlPipeline`).
> Module change: `template/judo-esm-fullstack-project-template/openspec/changes/adopt-yaml-pipeline/`
> (template-local capability deltas).

## Why

Generated projects still build their models with the per-module `judo-tatami-workflow` /
`judo-tatami-client-workflow` plugins and run each code generator as a separate `generate` execution in
its module pom. RackInspect (develop `c7e8f227`, "Zeta update", #259) moved all of this into a single
`judo-pipeline-maven-plugin:execute` run driven by `application/model/pipeline.yaml`. Its full build
dropped from about 2:20 to about 1:47. To get there it hand-edited 10 template-generated poms and listed
them in `.generator-ignore`. Every other project would have to repeat that by hand, and RackInspect's
copies will drift from the template.

The upstream blockers are fixed on judo-ng develop:
- JNG-6445: models saved, PSM false positive fixed.
- JNG-6450 / JNG-6451: the UI model is saved and the model version placeholder replaced.
- JNG-6452: generators run inside the pipeline.
- JNG-6454: build performance.
- JNG-6446: the Karaf startup schema check runs without Epsilon.

`versions` develop pins `judo-tatami-pipeline-version` `890915fa` and `judo-zeta-version` `19e56314`. The
template can now emit the pipeline layout itself.

## What Changes

- New generation flag `usePipeline`, **default `true`**; it applies only when the model module is generated.
  `false` emits the current workflow-plugin layout byte for byte, as an escape hatch.
- New template `model/pipeline.yaml.hbs`:
  - all transformation stages on engine `ZETA`, with `asm2rdbms` dialects rendered from the `sqlDialects`
    generation parameter and the `rdbms*` properties;
  - validation bound to `validateModels`;
  - one generator entry per former `generate` execution: `psm-sdk`, `psm-internal`, `psm-rest`, `psm-app`,
    and per actor `ui-react`, `ui-typescript-rest`, `ui-e2e`;
  - each generator keeps its old target directory, so the existing `.generator-ignore` and
    `.generated-files-*` stay valid.
- `model/pom.xml.hbs`, when `usePipeline`:
  - `judo-pipeline-maven-plugin:execute` with `config` = `pipeline.yaml` replaces
    `judo-tatami-workflow-maven-plugin:default-workflow`;
  - `pipeline.validateModels` / `pipeline.validateChecksum` alias properties, so `-DvalidateModels=false` and
    `-DvalidateChecksum=false` still reach the plugin;
  - the node and pnpm properties the UI generators need;
  - the backend model bundle excludes `*-ui.*`.
- `frontend-react/model/pom.xml.hbs` and `e2e/model/pom.xml.hbs`, when `usePipeline`:
  - `judo-tatami-client-workflow` is removed;
  - `maven-resources-plugin:copy-resources` copies `<model>-ui.model` / `<model>-ui.json` from the model
    module's output;
  - a `provided` dependency on `<artifactId>-application-model` orders the reactor.
- `sdk`, `internal`, `rest`, `app`, `frontend-react/actor` and `e2e/actor` pom templates, when `usePipeline`:
  - the `generate` executions and their generator-only plugin dependencies are not emitted;
  - `checksum`, `resetChecksum` and `synchronizeGitignore` stay.
- Root `pom.xml.hbs`: the m2e lifecycle mapping for `judo-pipeline-maven-plugin:execute` replaces the two
  workflow-plugin mappings when `usePipeline`.
- `judo.sh.hbs`: the frontend-only build installs `application/model` first, because the UI model now comes
  from there.
- Version wiring:
  - new `judoTatamiPipelineVersion` template parameter;
  - a `<judo-tatami-pipeline-version>` line in `pom.xml.judo-properties-definition.fragment.hbs`;
  - a pin in the template's own pom and the template-test generator configuration.
- Files the pipeline requires: in pipeline mode the template emits `frontend-react/generator-overrides/ui-react/`
  and `ui-typescript/` (with a `gitkeep` placeholder) and a per-actor `generator-parameter.properties`. The
  pipeline fails on a missing template URI or parameter file; the old plugin only warned.
- Build switches: generator `enabled:` aliases map the existing `-DskipGenerateFrontendReact`,
  `-DskipGenerateServices` and `-DskipGenerateE2E` switches and the `judo.sh` frontend-only, `-a` and `-M`
  modes onto the single pipeline run.
- Customisation: every `pipeline.yaml` generator entry is its own overridable fragment (plus an extra-generators
  fragment), and the pipeline-mode model pom gets properties/plugins/profiles fragments, so customisations no
  longer need `.generator-ignore`.
- **BREAKING** for existing generated projects that hand-edited any of the poms above or protected them in
  `.generator-ignore`. Their regenerate output changes shape. Migration: drop **all** affected entries from
  `.generator-ignore` together (partial protection leaves a build that generates nothing) and regenerate;
  re-apply genuine customisations through template fragments. `usePipeline=false` keeps the old layout.

Out of scope, stays project-specific: RackInspect's scheduler `osgi-liquibase` swap, its test-pom query-model
settings, the removal of its ai_service frontend module, its Karaf `epsilon-runtime` fragment, and its guice
generation on psm-internal (its own #38; it moves into an overridden generator fragment on migration).

### Scope expansion (re-plan 2026-12-04, after SHIP_IT_BLOCKED at stop-gate M1.0)

Making the template-test invoker really build generated Northwind (task 1.0) exposed a pre-existing **esm2ui**
defect in judo-tatami-client, present in both the ETL and the Zeta engine. The JNG-6004 "recursive outputs" rule
makes an operation's input-form call action on an (inherited) output page target **that output page itself**.
The rule was meant only for parameterless re-runs. judo-ui-react then emits a call to an opener that does not
exist (TS2552) for Northwind actors `internal_user` and `auth_internal_user`.

Diagnosis spike: `.orchestra/features/adopt-yaml-pipeline/spike-root-cause.md`. User decisions 2026-12-04:
expand the scope; after the spike, the corrected scope below (it replaces the first proposal to change
judo-ui-react-template). The feature therefore also:
- fixes the rule in **judo-tatami-client** (rank 8) in ETL and Zeta together: self-target only operations without
  input. This is one guard per engine, with an ETL+Zeta dual regression test on Northwind. Blast radius: 2
  Northwind actions; 0 changes in the judo-tatami-tests models and RackInspect.
- rebuilds **judo-tatami-pipeline** (rank 10) against the fixed judo-tatami-client, because pipeline-mode projects
  run esm2ui inside `judo-pipeline-maven-plugin`;
- routes the feature versions into the template-test and judo-tatami-tests generation (master D10).

judo-ui-react-template is **not** changed.

### Scope expansion 2 (re-plan 2026-12-04, after SHIP_IT_BLOCKED at the integrated build)

The integrated scoped build exposed **JNG-6461**. A design spike with measured reproduction
(`.orchestra/features/adopt-yaml-pipeline/spike-threadsafety-design.md`) found two races of the form "an adapter is
installed while another thread reads":
- on the **measure ResourceSet** during the parallel ASM phase, in both the YAML pipeline and today's legacy workflow
  (18 % failure and 8 % silent corruption with 2 threads);
- on the **ESM ResourceSet** during YAML phase 2, through `EsmModelCache` install and re-install.

With `usePipeline=true` as the default, the template-test and every generated build are exposed. User decision:
do the full fix inside this feature. Added modules:
- **judo-meta-esm** (rank 4): idempotent `EsmModelCache` adapter registration;
- **judo-meta-expression-asm** (rank 6): one `MeasureChangeDispatcher` per ResourceSet;
- **judo-tatami** (rank 9): pins the fixed expression-asm for the legacy workflow plugin (the `usePipeline=false`
  path).

judo-tatami-pipeline additionally pre-warms the ESM cache single-threaded and pins both fixed versions. The
template and judo-tatami-tests pick up the new feature builds.

## Capabilities

### New Capabilities
- `model-build-pipeline`: How a generated project builds its models and runs its code generators. One YAML
  pipeline run in the model module, its generator targets, the UI model hand-off to frontend-react and e2e,
  and the `usePipeline=false` fallback.

- `expression-measure-adapter-concurrency`: one measure-change adapter and one ESM cache adapter per ResourceSet,
  installed race-free, so the parallel workflows cannot corrupt shared models. Added by scope expansion 2.
- `esm2ui-operation-call-targets`: an input-form (or input-selector) call action never targets its containing
  output page. The JNG-6004 self-target stays only for operations without input. Added by the 2026-12-04 scope expansion.

### Modified Capabilities
None at the superproject level. The template module's own specs change in the module change
(`template/judo-esm-fullstack-project-template/openspec/changes/adopt-yaml-pipeline/`):
- `template-helpers`: a new `usePipeline` generation flag whose default is `true`, unlike the other optional
  flags.
- `template-resources`: the registry declares `model/pipeline.yaml`, conditional on `usePipeline`; the root
  pom carries the pipeline m2e mapping and `judo-tatami-pipeline-version`.
- `template-test`: the Northwind generated-project build runs through the YAML pipeline by default, and the
  `usePipeline=false` layout still generates.

## Impact

- **Templates** (`judo-esm-fullstack-project-template-application`):
  - `model/pom.xml.hbs`, new `model/pipeline.yaml.hbs`;
  - `frontend-react/model/pom.xml.hbs`, `e2e/model/pom.xml.hbs`;
  - `sdk`, `internal`, `rest`, `app` `pom.xml.hbs`;
  - `frontend-react/actor/pom.xml.hbs`, `e2e/actor/pom.xml.hbs`;
  - `pom.xml.judo-properties-definition.fragment.hbs`;
  - `fullstack-project.yaml` registration.
- **Templates** (`-root`): `pom.xml.hbs` (m2e mapping, version property), `judo.sh.hbs`.
- **judo-tatami-client** (esm2ui, ETL + Zeta): one guard per engine on the JNG-6004 self-target rule + ETL/Zeta
  dual regression test.
- **judo-tatami-pipeline**: `judo-tatami-client-version` bump; plugin test asserts the fixed targets.
- **Helpers** (`-common`): `StoredVariableHelper.USE_PIPELINE` and `shouldUsePipeline()`.
- **Build**: the template pom and `judo-esm-fullstack-project-template-test/pom.xml` get a
  `judo-tatami-pipeline-version` pin and a `judoTatamiPipelineVersion` parameter. The generated project gains
  a dependency on `hu.blackbelt.judo.tatami:judo-pipeline-maven-plugin`.
- **Downstream**:
  - RackInspect can delete its hand-maintained `pipeline.yaml` and 10 `.generator-ignore` pom entries once it
    regenerates on the released template.
  - Other projects pick up the pipeline on their next template bump.
- **Rollback**: set `usePipeline=false` in `generator-parameter.properties` (per project) or revert the
  template version. No runtime or database impact: the model files produced are equal to the workflow
  plugins' output, as RackInspect's old-vs-new comparison showed (DB files equal up to table and foreign-key
  order, UI model equal except the version field).


### Module-Specific Context (judo-meta-esm)
# judo-meta-esm — module agent doctrine

## Module purpose

`judo-meta-esm` owns the *design-time* metamodel of the JUDO pipeline — the
model a human actually authors. Its Ecore root (`model/model/esm.ecore`,
`nsURI http://blackbelt.hu/judo/meta/esm`) splits into nine sub-packages, and
that split is the whole point: `namespace` (`Model`, `Package`,
`NamespaceElement`), `type` (`StringType`, `NumericType`, `EnumerationType`,
`PasswordType`, `XMLType`, …), `structure` (`EntityType`, `TransferObjectType`,
`Mapping`, `Generalization`, `OneWayRelationMember`/`TwoWayRelationMember`,
`InvariantConstraint`, `EntitySequence`), `operation` (`Operation`,
`Parameter`, `OperationType`), `accesspoint` (`ActorType`, `Claim`, `Access`),
`measure` (`Measure`, `Unit`, `MeasuredType`, `DurationType`), `expression`,
`script`, and `ui` (`Component`, `TransferObjectTable`, `TransferObjectForm`,
`MenuItem`, `Filter`, `ActionGroup`, `Widget` …). One ESM instance therefore
carries the entity graph, the exposed transfer objects, the actor/claim access
model, the unit system, and the screen layout together — a single authored
artefact, not a per-concern set of files.

That is what distinguishes it from its downstream neighbour. ESM is written by
a person (Sirius designer, wizard, or `.model` file), so it stays close to how
a designer thinks: an `EntityType` may declare mapped transfer objects inline,
a `Class` may expose `DataFeatureReference`/`InheritedRelationFeatureReference`
shorthands, and `ui` lives in the same tree as the data. The `esm2psm`
transformation in `judo-tatami` then flattens that convenience into the
Platform Specific Model, which normalises everything into explicit, uniformly
resolved elements for `psm2asm`, `psm2measure` and the rest of the chain. So:
ESM = the authored surface; PSM = the derived, normalised surface; ASM = the
runtime surface. Anything expressible only as designer sugar belongs here and
must be resolved away before it reaches PSM.

Producers of an ESM instance: the Sirius designer plus its wizard and template
models in this repo, the `northwind-model` example, or a generator emitting the
XMI directly. Consumers: `judo-tatami-esm2psm` (transformation),
`judo-tatami-esm-validation` and `judo-tatami-expression-esm-validation`
(validation stages), `judo-runtime-core-esm-itest`, `judo-meta-script`'s
`adapter-script-esm`, and this repo's own `judo-esm-generator-maven-plugin`,
which scaffolds and regenerates a whole JUDO project from an ESM file.

What the module ships: the EMF-generated Java API (interfaces, `*Impl`,
factory, package, builders and helpers, regenerated from `esm.genmodel` by the
MWE2 workflow — never hand-edited), the hand-written runtime under
`hu.blackbelt.judo.meta.esm.runtime` (`EsmUtils`, `EsmClassOperations`,
`EsmModelCache`, `EsmResourceFactoryImpl`/`EsmResourceImpl`,
`EsmEpsilonValidator`) plus the CLI-facing `EsmFqnResolverImpl` /
`EsmValidatorImpl`, two validation implementations (Epsilon EVL scripts and a
native Java validation framework), a Handlebars/SpEL project-generation engine
with its Maven plugin, a Sirius-based visual editor, and four delivery shapes
of the same artefact: an Eclipse plugin, Eclipse features, a P2 update site,
and a standalone OSGi bundle for Karaf.

**Repository:** BlackBeltTechnology/judo-meta-esm ·
**Artifact:** `hu.blackbelt.judo.meta:hu.blackbelt.judo.meta.esm`
(packaging `pom`, version `${revision}` = `1.2.0-SNAPSHOT`) ·
**License:** EPL-2.0 · **Java:** 21 · **Build:** Maven 3.9.4+ / Eclipse Tycho 4.0.13.

## Reactor map

The root `pom.xml` declares its `<modules>` inside the `modules` profile, which
is active unless `-DskipModules=true` is passed. Build order is the declared
order — `model` produces the artifact every other module consumes.
`designer-templatemodel-provider` is present on disk but its `<module>` entry is
commented out, so it is **not** in the reactor; do not add it back without
restoring its `pom.xml`.

<modules>
  <module>model</module>
  <module>northwind-model</module>
  <module>model-test</module>
  <module>osgi</module>
  <module>osgi-itest</module>
  <module>generator-engine</module>
  <module>generator-maven-plugin</module>
  <module>generator-maven-plugin-test</module>
  <module>designer</module>
  <module>feature</module>
  <module>designer-eclipse-runtime</module>
  <module>designer-defaultmodelfactory</module>
<!--
  <module>designer-templatemodel-provider</module>
-->
  <module>designer-templatemodel-default</module>
  <module>designer-templatemodel-empty</module>
  <module>designer-wizard</module>
  <module>designer-feature</module>
  <module>site</module>
</modules>

| Module | Artifact / packaging | What it contributes |
|---|---|---|
| `model` | `…esm.model`, `eclipse-plugin` | The metamodel itself and everything derived from it: `model/esm.ecore` + `.genmodel` + `.aird`, the MWE2 workflow that regenerates `src-gen/`, the EVL validation scripts under `src/main/epsilon/validations/` (one directory per Ecore sub-package plus `esm.evl` and `esm-plugin-validator.evl`), the native Java validation framework, and the hand-written runtime (`EsmUtils`, `EsmClassOperations`, `EsmModelCache`, `EsmResourceImpl`, `EsmEpsilonValidator`, `EsmFqnResolverImpl`, `EsmValidatorImpl`). Every other reactor module consumes or repackages this one. |
| `northwind-model` | `…esm.model.northwind`, `bundle` | The reference ESM instance (`model/northwind-esm.model`) built with the generated builder API. Downstream repos load it as the canonical non-trivial fixture, so a metamodel change that cannot express Northwind is a metamodel change that breaks the estate. |
| `model-test` | `…esm.model.test`, `jar` | JUnit 5 proof that the runtime and both validators behave: model load/save round-trips, `EsmUtils` queries, EVL and Java validation outcomes. Depends on `model` at test scope, so it exercises the published API surface rather than internals. |
| `osgi` | `…esm.osgi`, `bundle` (Felix) | Repackages `model` for non-Eclipse OSGi containers. The bundle plugin embeds `../model/model` as `meta/esm` and `../model/src/main/epsilon/validations` as `validations`, exports `hu.blackbelt.judo.meta.esm*`, marks the Epsilon runtime imports `resolution:=optional`, and ships `EsmModelBundleTracker` for manifest-driven model discovery. |
| `osgi-itest` | `…esm.osgi.itest`, `jar` | Pax Exam integration tests that boot an Apache Karaf 4.4.7 container and assert the bundle really resolves there: model loading, OSGi service registration, validation in a live container — the check the unit tests structurally cannot make. |
| `generator-engine` | `judo-esm-generator-engine`, `bundle` | Turns an ESM instance into a project tree: Handlebars templates driven by Spring Expression Language, Jackson-YAML descriptors, entry points `EsmGenerator` / `EsmGeneratorParameter`. Its build stages the Epsilon scripts into `target/classes/tatami/esm2project`, so the generated project carries the transformation assets it needs. |
| `generator-maven-plugin` | `judo-esm-generator-maven-plugin`, `maven-plugin` | Maven front end for the engine. Goals: `generate`, `create`, `clean`, `checksum`, `resetChecksum`, `synchronizeGitignore` — the checksum goals are what make regeneration non-destructive against hand-edited files. |
| `generator-maven-plugin-test` | `judo-esm-generator-maven-plugin-test`, `jar` | Unit and integration tests for the plugin goals, run against real generated output rather than mocks. |
| `designer` | `…esm.designer`, `eclipse-plugin` | The Sirius visual editor: `description/esm.odesign` viewpoint specification, `representations.aird`, and the icon set that gives each ESM classifier its diagram symbol. This is the primary authoring surface for an ESM instance. |
| `feature` | `…esm.feature`, `eclipse-feature` | Installable Eclipse feature grouping the metamodel plugin. Pure descriptor module — no sources. |
| `designer-eclipse-runtime` | `…esm.designer.eclipse.runtime`, `eclipse-plugin` | Eclipse platform glue the designer needs at runtime (workspace/resource integration), kept separate so the metamodel plugin stays free of UI-platform dependencies. |
| `designer-defaultmodelfactory` | `…esm.designer.defaultmodelfactory`, `eclipse-plugin` | Supplies the factory that materialises a new ESM model with its expected default content when the wizard creates one. |
| `designer-templatemodel-default` | `…esm.designer.templatemodel.default`, `eclipse-plugin` | Ships the populated starter template a new project is seeded from. |
| `designer-templatemodel-empty` | `…esm.designer.templatemodel.empty`, `eclipse-plugin` | Ships the bare template for starting from nothing — the counterpart choice offered by the wizard. |
| `designer-wizard` | `…esm.designer.wizard`, `eclipse-plugin` | The "New ESM model" wizard: picks a template plugin, invokes the model factory, opens the Sirius representation. |
| `designer-feature` | `…esm.designer.feature`, `eclipse-feature` | Installable Eclipse feature grouping the designer, its runtime, wizard, factory and templates. Pure descriptor module — no sources. |
| `site` | `…esm.site`, `eclipse-repository` | Builds the P2 update site published for "Install New Software" / consumed as a P2 repository by downstream Tycho builds. Its category P2 URLs carry hardcoded versions (see `update-category-versions`). |

Two directories sit outside the reactor: `cli/` (the `MdiUpdateCommand` CLI
entry point, built independently — its `dependency-reduced-pom.xml` is shade
output) and `targetdefinition/` (P2 repository definitions consumed by Tycho).

## ESM metamodel structure

`model/model/esm.ecore` is one root `EPackage` (`esm`) with these sub-packages,
each on its own `nsURI` under `http://blackbelt.hu/judo/meta/esm/`:

| Package | Purpose |
|---------|---------|
| `namespace` | Core namespace, packages, named elements |
| `type` | Primitive types, custom types, enumerations |
| `structure` | Data structure definitions |
| `operation` | Operations and behaviors |
| `accesspoint` | Access points and actor types |
| `measure` | Measurement definitions |
| `ui` | UI-related definitions |
| `expression` | Expression support |
| `script` | Script support |

**Validation rules — two implementations, both live:**
- **EVL (Epsilon):** `model/src/main/epsilon/validations/` using Epsilon Validation Language
- **Java Validation Framework:** `model/src/main/java/hu/blackbelt/judo/meta/esm/validation/` — native Java alternative with better IDE support, debugging, and performance

## Build commands

```bash
# Standard build
mvn clean install
# or with wrapper
./mvnw clean install

# Memory requirements (configured in .mvn/jvm.config)
# -Xms1024m -Xmx2048m
```

`.mvn/jvm.config` also pins `-Dfile.encoding=UTF-8`, the `java.base` `--add-opens`
flags Tycho needs, `-Dtycho.disableP2Mirrors=true` and `-Djansi.force=true`.
`.mvn/extensions.xml` registers the `wagon-file` and `wagon-webdav-jackrabbit`
extensions used by the deployment profiles.

**Code generation in Eclipse:** run `model/src/workflow/generateModel.mwe2` as an
MWE2 workflow.

### Maven profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Includes all 17 active submodules (default; disable with `-DskipModules=true`) |
| `sign-artifacts` | GPG signing for release |
| `release-central` | Maven Central deployment |
| `release-judong` | Internal Judo repository |
| `release-dummy` | Test deployment to `file:///tmp/...` |
| `update-target-versions` | Version substitution in target definitions |
| `update-category-versions` | Version substitution in P2 site |
| `generate-github-asciidoc-diagrams` | Generate PlantUML/gitflow diagrams from the AsciiDoc under `.github` |
| `update-source-code-license` | Update EPL-2.0 license headers on source files |

## Code generation flow

1. **MWE2 Workflow** (`model/src/workflow/generateModel.mwe2`)
   - Generates EMF code from `esm.ecore`
   - Produces GenModel-based Java classes
   - Generates builders and helpers

2. **Model Compilation**
   - Tycho compiles eclipse-plugin modules
   - OSGi bundle compilation with Felix

3. **Generator Engine**
   - Copies Epsilon scripts to `tatami/esm2project`
   - Maven plugin descriptor generation

4. **Feature/Site Building**
   - P2 metadata generation
   - Feature packaging
   - Update site assembly

## Technology stack

### Core technologies
- **Eclipse Modeling Framework (EMF)** 2.38.0+ — metamodel foundation
- **Ecore** — model definition language
- **MWE2** (Model Workflow Engine) 2.13.0 — code generation workflows
- **Epsilon** 2.8.0 — model validation and transformation; `model` declares `epsilon-runtime-execution` `provided` (optional, only `EsmEpsilonValidator` needs it; callers declare Epsilon themselves, not transitive). See change: split-etl-artifacts.
- **Tycho** 4.0.13 — Eclipse plugin build
- **Xtext** 2.39.0 — MWE2 tooling

### Generator technologies
- **Handlebars** 4.4.0 — template engine
- **Spring Expression Language (SpEL)** — expression evaluation
- **Jackson** 2.17.2 — YAML/JSON parsing

### Runtime
- **Apache Karaf** 4.4.7 — OSGi container
- **Apache Felix** 6.0.0 — OSGi bundle plugin
- **Pax Exam** 4.13.5 — OSGi testing

### Build & quality
- **Maven** 3.9.4+ with wrapper
- **JaCoCo** 0.8.12 — code coverage
- **SonarQube** 3.9.1 — code quality
- **Lombok** 1.18.34 — annotation processing
- **SLF4J** 2.0.16 / **Logback** 1.5.12, **Surefire** 3.5.1

## Architecture pointers

- `model/model/esm.ecore` — the metamodel: nine sub-packages, ~102 `EClass` classifiers.
- `model/model/esm.genmodel` — controls EMF Java code generation parameters.
- `model/src/workflow/generateModel.mwe2` — MWE2 workflow driving Ecore, helper and builder generation.
- `model/src/main/epsilon/validations/` — EVL constraints, one directory per Ecore sub-package.
- `designer/description/esm.odesign` — Sirius viewpoint specification for the visual editor.
- `osgi/pom.xml` (`maven-bundle-plugin` `<instructions>`) — OSGi bundle manifest generation and resource embedding.
- The root `pom.xml` is the parent POM: module definitions, dependency management, plugin management, and every profile listed above.
- Test logging is driven by the repo-root `logback-test.xml`, wired through the `logback-test-config` property.
- [README.md](README.md) — detailed project documentation.
- [cli/src/main/java/hu/blackbelt/judo/meta/esm/cli/AGENTS.md](cli/src/main/java/hu/blackbelt/judo/meta/esm/cli/AGENTS.md) — the Judo ESM Command-Line Interface.
- [docs/validation/README.md](docs/validation/README.md) — validation rules overview; [docs/validation/java-validation-framework.md](docs/validation/java-validation-framework.md) — Java validation framework.
- [docs/aql.md](docs/aql.md), [docs/icons.md](docs/icons.md), [docs/dataColumn-validation-rules.md](docs/dataColumn-validation-rules.md) — topic docs.
- `openspec/AGENTS.md` — OpenSpec workflow for spec-driven development; `openspec/project.md` — project conventions.

## Development environment

**Required:** Java 21 JDK · Maven 3.9.4+ (or `./mvnw`).

**For Eclipse IDE development:** m2e (Maven integration), Epsilon plugin,
Eclipse Modeling Tools, Sirius (for the designer), Xtext/Xtend plugins.

## Git workflow

- **Main branch:** `develop`
- **Versioning:** SNAPSHOT-based development (currently `1.2.0-SNAPSHOT`)
- **Version placeholder:** `$VERSION_PLACEHOLDER$` in model metadata
- **Release process:** CI/CD via Wercker with Maven Central and P2 deployment

## Issue tracking (JIRA)

- **Platform:** JIRA at https://blackbelt.atlassian.net/
- **Project:** JNG

### JIRA components relevant to this project

The JNG project has the following components. When creating or updating tickets for this repository, use the appropriate component(s):

| Component | Relevance to judo-meta-esm |
|-----------|---------------------------|
| `ESM` | Core metamodel (`model/`, `model-test/`, `northwind-model/`) |
| `Designer` | Sirius visual editor (`designer/`, `designer-*` modules) |
| `Model Validation` | Epsilon EVL validation rules (`model/src/main/epsilon/validations/`) |
| `Model Tests` | Metamodel unit tests (`model-test/`) |

Other JNG components not directly related: Editor, Framework, Frontend, Infrastructure, JSL, Karaf, OSGi packages, PSM, React, Runtime, SDK, Tatami, UI Model, ui.

### JIRA integration with the OpenSpec workflow

When a proposal/change is connected to a JIRA ticket (e.g. `JNG-XXXX` referenced in the change name or proposal), use the `/jira-cli` skill for all JIRA operations:

1. **New Change / Fast-Forward (`/opsx:new`, `/opsx:ff`):** When creating the proposal, retrieve the JIRA ticket data (summary, description, acceptance criteria, priority, linked issues) and incorporate it into the `proposal.md` "Why" section as context.
2. **Apply (`/opsx:apply`):** When starting the first implementation task, transition the JIRA ticket to **IN PROGRESS**.
3. **Archive (`/opsx:archive`):** Before archiving, add a summary comment to the JIRA ticket describing what was implemented, then transition the ticket to **DONE**.

## Scope guard — invariants an edit must not break

1. **Never edit `src-gen/`** — regenerated by the MWE2 workflow on every build. Hand-written code belongs in `src/main/java/`.
2. **Understand EMF/Ecore patterns** before modifying model code, and **respect Tycho build constraints** when modifying Eclipse plugins.
3. **Both validation implementations must stay in step** — EVL under `model/src/main/epsilon/validations/` and the Java framework under `model/src/main/java/hu/blackbelt/judo/meta/esm/validation/`. Changing a constraint in one without the other silently splits behaviour between callers.
4. **Generator templates are Handlebars** — they live in the `generator-engine` module, not in `model`.
5. **P2 repository URLs contain hardcoded versions** — Tycho loads repository definitions before Maven property resolution. After changing a dependency version, run the `update-target-versions` and `update-category-versions` profiles.
6. **OSGi model discovery** — bundles carrying an `Esm-Models` manifest header are discovered by `EsmModelBundleTracker` and registered as OSGi services. The header name is a contract with downstream bundles.
7. **`northwind-model` is a compatibility gate** — it must still build and validate after a metamodel change; if it cannot, downstream repos will not either.
8. **Use OpenSpec for significant changes** — see `openspec/AGENTS.md` for the proposal workflow.

## Code instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

<!-- dox-doctrine -->
## Documentation Update Protocol (WRITE discipline)

Per-directory `AGENTS.md` files form a tree. Each directory `AGENTS.md` is the
per-file record for the files in that directory. This module-root `AGENTS.md`
holds doctrine + architecture pointers only — never a per-file index.

**Keep the root lean.** This file loads into every agent turn — every byte costs
tokens on every turn. A verbose root file buries the rules the model must follow
(signal dilution) and measurably degrades adherence; a lean file keeps doctrine
salient. Default assumption: your update does NOT belong in the root — route it
by the table below.

**Route every doc update by kind:**

| Kind of update | Goes in |
|---|---|
| New file in a directory, or its per-file detail / change history | Nearest directory `AGENTS.md`. Add a `` | `<basename>` | <purpose> | `` row, path-alphabetical. |
| Data flow, protocol, architecture rationale | `docs/architecture.md` or a `docs/<topic>.md` |
| End-user / developer setup | `README.md` |
| Cross-cutting rule every agent needs every turn (rare) | this module-root `AGENTS.md` |

**Read before editing (chain walk).** Before editing a file, read the nearest
`AGENTS.md` chain root→leaf so you know the file's recorded purpose, contracts,
and change history. Do not edit blind.

**Update after editing (closeout pass).** After changing a file, update its row
in the nearest directory `AGENTS.md`: find the file's row, update its purpose in
place; if absent, add it in path-alphabetical order. New directory → scaffold
its `AGENTS.md`. One row per file. The purpose carries a one-line summary, key
exported symbols, contracts/invariants, and `See change: <id>` history.

**Row style (caveman).** Short declarative fragments. Drop articles. Subject →
verb → object, present tense. One fact per row. Prefer concrete tokens (paths,
symbols, env vars) over prose. Keep identifiers verbatim.

**Size rule — split an over-large directory `AGENTS.md` file-based.** pi
auto-injects a directory `AGENTS.md` on every turn when cwd sits at/below it, so
an over-large directory `AGENTS.md` is not supported. Split it file-based: a row
exceeding the length threshold promotes to a per-file `<File>.AGENTS.md`
sidecar carrying that file's full detail (including every `See change:`). The
sidecar is pull-only — its name is not `AGENTS.md`, so pi never auto-injects it
— yet it stays search-indexed (`agents` doc_type). The directory `AGENTS.md`
keeps a one-line summary plus a `→ see `<File>.AGENTS.md`` pointer. Rows within
the threshold stay verbatim (lossless).

## Finding docs (READ discipline)

`kb_*` tools are faster and cheaper than raw search — they return a one-line
purpose + key exports per file, not raw bytes. **This fires on the ACTION, not
the intent** — before you `grep`/`rg` for a symbol, `cat`/read a file to learn
what it does, or chase an import, the kb call goes first. It fires **even
mid-task when you already know the file**; knowing the file does not exempt you.
When your reflex is the left column, run the right column instead:

| You're about to… | Do this FIRST instead |
|---|---|
| `grep -rn "SymbolName" src/` — find where a fn / type / const lives | `kb_search --doc-type agents "SymbolName"` — tree indexes key exports per file |
| `grep -rn "feature\|topic" src/` — how does X work / where's X handled | `kb_search "feature topic"` |
| `cat` / read a file just to learn its purpose before editing | `kb agents <path>` — one-line purpose + exports + change history |
| chase imports / callers across files | `kb_neighbors <path\|heading>` |
| read one doc section in full | `kb_get <path> <section>` |

**Fall-through (explicit):** if the kb call returns nothing relevant, `rg` /
source read is allowed — then add the missing directory `AGENTS.md` row per the
WRITE discipline. kb does NOT replace grep; it goes first.


## What Changes

Changes specific to `judo-meta-esm` as part of the adopt-yaml-pipeline feature.
See design.md and tasks.md for implementation details.
