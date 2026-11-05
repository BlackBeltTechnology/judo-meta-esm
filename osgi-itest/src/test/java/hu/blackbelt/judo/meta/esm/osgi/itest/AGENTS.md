# AGENTS.md — `osgi-itest/src/test/java/hu/blackbelt/judo/meta/esm/osgi/itest`

Pax Exam OSGi integration tests validating ESM model bundle provisioning, resolution, and service loading inside Apache Karaf.

| File | Purpose |
| --- | --- |
| `EsmModelLoadITest.java` | OSGi integration test running in Karaf container. Provisions TinyBundle model bundle and asserts injected `BundleTrackerManager`, `BundleContext`, and `EsmModel` service resolution. |
| `KarafFeatureProvider.java` | Configures Pax Exam Apache Karaf container runtime. Exports `karafConfig()`, `karafUrl()`, `getFreePort()`, `getOsgiService()`, `assertBundleStarted()`, and bundle tracking helpers. |
