# AGENTS.md — `osgi-itest/src/test/resources`

Test resources for OSGi integration testing, including test ESM models and Karaf feature repositories descriptor.

| File | Purpose |
| --- | --- |
| `northwind-esm-invalid.model` | XMI serialized ESM test model containing intentionally invalid element structures for negative validation testing in OSGi. |
| `northwind-esm.model` | Minimal XMI serialized ESM model fixture declaring empty `demo` namespace model element. |
| `test-features.xml` | Apache Karaf test feature repository descriptor. Declares dependent Maven repositories and bundles required for running Pax Exam integration tests. No CXF repository or features: tests do not use CXF. See change: karaf45-jakarta-runtime. |
