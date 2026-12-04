# AGENTS.md — `model-test/src/test/java/hu/blackbelt/judo/meta/esm/runtime`

Same-package tests for `hu.blackbelt.judo.meta.esm.runtime`; reach package-private seams of `model`.

| File | Purpose |
| --- | --- |
| `EsmModelCacheAdapterIdempotencyTest.java` | TP-37: Northwind ESM; registers `EsmModelCache` adapter twice via `registerCacheContentAdapterForTest`; asserts same `CacheContentAdapterForResourceSet` instance (exactly one) on every notifier. Null cache/ResourceSet no-op, no NPE on notify. See change: adopt-yaml-pipeline (JNG-6461). |
