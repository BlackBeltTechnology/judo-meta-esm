# AGENTS.md — `model-test/src/test/java/hu/blackbelt/judo/meta/esm/runtime`

Same-package tests for `hu.blackbelt.judo.meta.esm.runtime`; reach package-private seams of `model`.

| File | Purpose |
| --- | --- |
| `AuthoringInvarianceTest.java` | Calls authoring queries on every element of `NorthwindEsmModel.fullDemo()`; serialized model must stay identical (over 500 elements, 5000 calls). `callAllQueries`, `fieldNames` (also used by `CandidateEvlParityTest`), `serialize`. New query functions must be added to `callAllQueries` by hand. |
| `AvailableOperationsTest.java` | `EsmAuthoringQueries.availableOperationsForTable`, `ForTableRow`, `availableBulkOperationsForTable`: declaration order, placed operations excluded, `STATIC` only on table page. Incomplete, unbound, detached or null tabular does not throw. |
| `CandidateEvlParityTest.java` | Assigns `EsmUtils.getCandidates` values to single-valued references of Northwind in 3 rounds, runs EVL, fails on errors absent from baseline. `CONNECTORS` (`ActorType.principal`, `TransferObjectType.mappedEntity`) skipped: their setters have follow-on work. `evlErrors` parses "unexpected errors" text of validator log. |
| `CreationCoverageTest.java` | Every concrete containable ESM type is in `EsmCreation.table()` or has `EsmUtils.getCreationRoute`; every table row creates named child under its parent. New parent class in creation table needs entry in `parents` map, else "no test parent" failure. |
| `EsmAuthoringQueriesTest.java` | `EsmAuthoringQueries.getAvailableRelationColumnMembers`: only aggregation or composition collections; relations of other columns excluded, own binding stays selectable. Null, detached and unbound columns give empty list. |
| `EsmCreationTestAccess.java` | Exposes package-private `EsmCreation.table()` to tests. `table()` returns `List<EsmCreation.Creatable>`; itself package-private, so usable only from `hu.blackbelt.judo.meta.esm.runtime`. |
| `EsmModelCacheAdapterIdempotencyTest.java` | TP-37: Northwind ESM; registers `EsmModelCache` adapter twice via `registerCacheContentAdapterForTest`; asserts same `CacheContentAdapterForResourceSet` instance (exactly one) on every notifier. Null cache/ResourceSet no-op, no NPE on notify. See change: adopt-yaml-pipeline (JNG-6461). |
| `EsmModelCacheConcurrencyTest.java` | `EsmModelCache` under concurrent readers and `clear()`: one shared map / list per key, never null, no stale value after clear, reading the same type during the walk. Rounds: `-DesmModelCacheRaceRounds`. See change: JNG-6464. |
| `OdesignPickerCoverageTest.java` | Parses `../designer/description/esm.odesign`; every select, radio and reference picker must have candidate rule in `EsmFieldRules`, or be enum or boolean. New picker fails until rule is registered or widget name is in `EXCLUDED` with reason. Relative path: run from `model-test`. |
| `TypedDataMembersTest.java` | `EsmAuthoringQueries.getBooleanDataMembers`, `getDateDataMembers`, `getOwnerTransferObject`: row actions of embedded table see page and row members, table actions only page members. Unbound or detached widgets do not throw; `DataField` excludes its own member. |
