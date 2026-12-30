## Context

Part of feature: **karaf45-jakarta-runtime**

## Upstream Changes

## Upstream Module Changes

### cxf-jaxrs-application-manager

**API Surface:**

- `src/main/java/hu/blackbelt/jaxrs/CxfServerManager.java: public void startApplication(final Long applicationId, final Application application, final Bundle registeringBundle, final List<Object> providers)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: public class BundleDelegatingClassLoader extends ClassLoader`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: public Bundle getBundle()`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: public void bundleChanged(BundleEvent event)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: public Object load(ClassLoader cl, Bus b)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: public Extension cloneNoObject()`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: public class CxfOsgiActivator implements BundleActivator`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: public void start(BundleContext context)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: public void stop(BundleContext context)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: public void removedService(ServiceReference<HttpService> reference, HttpService service)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: public void modifiedService(ServiceReference<HttpService> reference, HttpService service)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: public HttpService addingService(ServiceReference<HttpService> reference)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/ServletExporter.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/ServletExporter.java: public void updated(Dictionary properties) throws ConfigurationException`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public class CxfServerManagerTest`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void setUp() throws Exception`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public Bus getBus()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void tearDown()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void usesBundleThatRegisteredTheApplication()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void usesBundleOfApplicationClassWhenServiceIsAlreadyUnregistered()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void keepsBundleOnRestart()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public Map<String, Object> getProperties()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public String get()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public Bundle getBundle()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`


**Files changed:** 27

- `AGENTS.md`

- `CHANGELOG.md`

- `README.md`

- `examples/echo/Echo.java`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/application-management/spec.md`

- `.../specs/cxf-server/spec.md`

- `.../specs/providers/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`

- `.../hu/blackbelt/jaxrs/ApplicationManager.java`

- `.../java/hu/blackbelt/jaxrs/ApplicationStore.java`

- `.../java/hu/blackbelt/jaxrs/CxfServerManager.java`

- `.../java/hu/blackbelt/jaxrs/ServerManager.java`

- `.../hu/blackbelt/jaxrs/SharedProviderStore.java`

- `.../jaxrs/application/BasicApplication.java`

- `.../jaxrs/osgi/BundleDelegatingClassLoader.java`


### karaf-features


**Files changed:** 20

- `AGENTS.md`

- `karaf-features-apache-arrow/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-common/pom.xml`

- `karaf-features-common/src/main/feature/feature.xml`

- `karaf-features-eclipse-emf/pom.xml`

- `karaf-features-google/pom.xml`

- `karaf-features-google/src/main/feature/feature.xml`

- `karaf-features-jackson/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-jasperreports/pom.xml`

- `karaf-features-jxls/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-xdocreport/pom.xml`

- `.../src/main/feature/feature.xml`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### mapper


**Files changed:** 10

- `AGENTS.md`

- `README.md`

- `.../blackbelt/mapper/itest/CoercerServiceTest.java`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/features/spec.md`

- `.../specs/mapper-itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### openapi-generator-cxf-jaxrs-client-osgi-ds

**API Surface:**

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public class JakartaOutputTest`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public static final TemporaryFolder OUTPUT = new TemporaryFolder()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public static void generate()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedFilesDoNotUseOldApis()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedCodeUsesJakarta()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedPomTargetsCxf4()`


**Files changed:** 17

- `AGENTS.md`

- `README.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/codegen/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`

- `.../codegen/JavaCXFClientOsgiDsCodegen.java`

- `.../resources/JavaJaxRS/cxf/osgi/ds/api.mustache`

- `.../JavaJaxRS/cxf/osgi/ds/api_test.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/model.mustache`

- `.../cxf/osgi/ds/modelServiceActivator.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/pojo.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/pom.mustache`

- `.../hu/blackbelt/openapi/JakartaOutputTest.java`


### osgi-asciidoc-converter


**Files changed:** 8

- `AGENTS.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### osgi-configuration-mapper

**API Surface:**

- `src/test/java/hu/blackbelt/configuration/mapper/DefaultTemplatedConfigSetTest.java: public void init() throws IOException, InvalidSyntaxException, InterruptedException`


**Files changed:** 12

- `AGENTS.md`

- `CONTRIBUTING.md`

- `README.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/configuration-mapper/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`

- `src/main/bindings/SkipElementProperties.xjc`

- `.../OsgiTemplatedConfigurationSetHandler.java`

- `.../mapper/DefaultTemplatedConfigSetTest.java`


### java-embedded-compiler


**Files changed:** 22

- `AGENTS.md`

- `CONTRIBUTING.md`

- `README.md`

- `java-embedded-compiler-ecj/pom.xml`

- `.../compiler/ecj/EclipseCompilerUtilTest.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../src/test/resources/jakarta.ws.rs-api-4.0.0.jar`

- `.../src/test/resources/javax.ws.rs-api-2.1.1.jar`

- `java-embedded-compiler-jdt/pom.xml`

- `.../api/filemanager/JdtCompilerUtilTest.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../src/test/resources/jakarta.ws.rs-api-4.0.0.jar`

- `.../src/test/resources/javax.ws.rs-api-2.1.1.jar`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/integration-tests/spec.md`


### osgi-email


**Files changed:** 14

- `AGENTS.md`

- `README.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/integration-tests/spec.md`

- `.../specs/karaf-features/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `osgi-email-itest/pom.xml`

- `.../src/test/resources/test-features.xml`

- `osgi-email-karaf-features/pom.xml`

- `.../src/main/feature/feature.xml`

- `pom.xml`


### judo-meta-jql


**Files changed:** 8

- `AGENTS.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/osgi-itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-meta-jsl


**Files changed:** 7

- `AGENTS.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### judo-zeta


**Files changed:** 12

- `AGENTS.md`

- `README.md`

- `docs/validation/architecture/overview.md`

- `docs/validation/reference/troubleshooting.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `.../java/hu/blackbelt/judo/zeta/itest/AGENTS.md`

- `osgi-itest/src/test/resources/AGENTS.md`

- `osgi-itest/src/test/resources/test-features.xml`

- `pom.xml`


### osgi-filestore

**API Surface:**

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: @Override`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: public String getCharacterEncoding()`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: @Override`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: public String getContentType()`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: @Override`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: public int getContentLength()`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: @Override`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: public long contentLength()`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: @Override`

- `filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/JakartaUploadContext.java: public InputStream getInputStream() throws IOException`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: @Override`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: public boolean isFinished()`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: @Override`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: public boolean isReady()`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: @Override`

- `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/MultipartLimitsTest.java: public void setReadListener(final ReadListener listener)`


**Files changed:** 25

- `AGENTS.md`

- `filestore-itest/pom.xml`

- `.../osgi/filestore/itest/FilestoreTest.java`

- `filestore-servlet/pom.xml`

- `.../hu/blackbelt/osgi/filestore/servlet/AGENTS.md`

- `.../filestore/servlet/AbstractUploadListener.java`

- `.../osgi/filestore/servlet/DownloadServlet.java`

- `.../filestore/servlet/JakartaUploadContext.java`

- `.../osgi/filestore/servlet/UploadAction.java`

- `.../osgi/filestore/servlet/UploadListener.java`

- `.../osgi/filestore/servlet/UploadServlet.java`

- `.../osgi/filestore/servlet/UploadUtils.java`

- `.../filestore/servlet/utils/CorsProcessor.java`

- `.../osgi/filestore/servlet/BlankTokenTest.java`

- `.../filestore/servlet/MultipartLimitsTest.java`

- `.../servlet/ServletConfigurationWarningTest.java`

- `.../osgi/filestore/servlet/WithoutOsgiTest.java`

- `.../filestore/servlet/utils/CorsProcessorTest.java`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`



## Module: judo-meta-esm

### Module Architecture (from AGENTS.md)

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
- **JaCoCo** 0.8.16 — code coverage
- **SonarQube** 3.9.1 — code quality
- **Lombok** 1.18.48 — annotation processing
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


## Design

## Context

The largest and riskiest step of the Java 25 work. It is done on Java 21, so that it can be released and used on its own.

## Goals / Non-Goals

**Goals:** the same application behaviour on Karaf 4.5, proven by the same tests.
**Non-Goals:** supporting `javax` and `jakarta` applications in one container.

## Decisions

**D1 One coordinated branch.** All modules move on one feature branch in rank order. Merging half of it would leave `develop` without a working platform. Pull requests merge upstream first, in one session.

**D2 Mechanical conversion first.** One commit per module contains only the scripted package change. Manual fixes follow in separate commits, so that reviewers can skip the first one. The script is `convert-jakarta.py`. Run on all 39 modules on 2026-12-30 it left two places for a manual change, and a second run changed nothing. It also removes the CXF features from `test-features.xml`: the tests of the model modules install them without need, and do not start on Karaf 4.5 with them.

**D3 Convert three APIs only.** `javax.ws.rs`, `javax.servlet` and `javax.xml.bind` become `jakarta`. The trial ran with everything else on `javax`: `annotation`, `inject`, `mail`, `json`, `validation`, `transaction`. OSGi `Import-Package` ranges, SCR descriptors, `feature.xml` files, templates (`*.hbs`) and string literals are converted too.

**D4 Old JAXB for libraries.** A library that needs `javax.xml.bind` gets it from the ServiceMix bundles, as in the trial. docx4j is the known open case (finding F13).

**D5 No maintenance of the old line.** Decided by Robert Csakany on 2026-12-30: no support for the old Karaf, so there are no maintenance branches. Published `javax` releases stay available, but get no fixes. Because of that, `develop` must stay releasable until all pull requests are ready: they are merged together, and the last release before the merge is named in the migration guide. The 18 modules whose published result changes get the next major version. The 20 script-only modules and `judo-meta-jsl` change only their tests and keep their version, because a new major version of a model would force everything that uses it to be rebuilt.

**D6 JNG-6488 step 3 comes first.** Guice 6 and Guava 33 change the same Karaf features. JNG-6488 is done.

**D7 One variant.** Only the Jakarta variant is published, no `javax` twin per release. `guice-cxf` and `guice-jetty` move to CXF 4 and Jetty 12 together with the rest, coordinated with `standalone-guice-runtime`, which is developed at the same time.

**D9 What the script alone is enough for.** Tried on JDK 21 with the published versions of the other modules: 20 modules build and pass their tests after the script. In 17 of them the log confirms Karaf 4.5.1. `judo-meta-query` and `mapper` pass, but keep no Karaf log. `judo-rdbms-schema` has no test in Karaf. `osgi-email`, `judo-tatami` and `judo-meta-jsl` need more, see their module tasks.

**D10 CXF features belong to `karaf-features`.** All other feature files for third-party libraries are there. The repository is `mvn:hu.blackbelt.karaf.features/apache-cxf-features/${karaf-features-version}/xml/features`; it replaces `mvn:org.apache.cxf.karaf/apache-cxf/...` and needs `jackson-features` next to it. The feature names stay the same, but only the ones JUDO uses exist.

**D11 Branch versions.** The local build uses the snapshots of the other modules, but CI uses the versions in `pom.xml`. After each group of ranks, the `<name>-version` properties of the next modules are set to the versions published from this branch (`..._feature_JNG_6548_Karaf45Jakarta`). Otherwise their CI runs with the old `develop` versions and fails. The release after the merge replaces them.

**D8 Known start problem.** Starts of Northwind sometimes stall, also on Karaf 4.4 (JNG-6526). A stalled start is repeated and counted, not treated as a failure of this change.

## Risks / Trade-offs

- Spring stays on 5.3, which gets no free updates any more. Spring 6 needs Jakarta transactions, but Pax TransX is still `javax`.
- PostgreSQL, the reference projects, frontends and performance were not part of the trial.
- Missing `Import-Package` changes only show at runtime. Integration tests must start every feature, not only compile.
- 39 modules on one branch drift from `develop`. The branch should be short-lived.

## Batch run

JDK 21. Expect stops: this change is not mechanical everywhere.

