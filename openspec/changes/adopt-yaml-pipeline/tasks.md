## Tasks for judo-meta-esm

Part of feature: **adopt-yaml-pipeline**

# Module tasks — judo-meta-esm (feature adopt-yaml-pipeline, branch feature/JNG-6460_AdoptYamlPipeline)

Source: master design D11 (spike `spike-threadsafety-design.md`, patched copy `/tmp/jng6461-spike/overlay-esm/`), spec expression-measure-adapter-concurrency, test-plan TP-37. Jira JNG-6461.

## 1. judo-meta-esm (rank 4)

- [ ] 1.1 Add a package-private static test hook in `EsmModelCache` that triggers the cache content-adapter registration for a ResourceSet (`CacheContentAdapterForResourceSet` is private), then write TP-37 in `model-test` and confirm it fails today (adapter removed and re-added).
- [ ] 1.2 `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/EsmModelCache.java`: make `registerCacheContentAdapterForResource` (`:69-87`) idempotent — under `synchronized (resourceSet)` reuse an existing `CacheContentAdapterForResourceSet` and rebind its `cache` (field `volatile`); add only when none exists; never remove-then-add.
- [ ] 1.3 Existing model-test suites unchanged and green.
- [ ] 1.4 Update the directory `AGENTS.md` row for `EsmModelCache`.

## F. Folded test tasks (test-plan.md, automated rows)

- [ ] Add unit test: CONC idempotent ESM cache adapter — in model-test/src/test/java/hu/blackbelt/judo/meta/esm; copy harness glue from
      models/judo-meta-esm/model-test/src/test/java/hu/blackbelt/judo/meta/esm/EsmRealWorldValidationTest.java (ESM model loading); Triple: Northwind ESM ResourceSet / register the EsmModelCache twice / every ESM object carries the same adapter instance as after the first registration (fails first)
      (test-plan #TP-37)

