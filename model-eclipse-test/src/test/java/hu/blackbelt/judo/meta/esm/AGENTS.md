# AGENTS.md — `model-eclipse-test/src/test/java/hu/blackbelt/judo/meta/esm`

JUnit 5 tests and shared fixture for the ESM model: `EsmEditingSession` undo/redo, driven partly by `EsmUtils` edits, on a fixture model built to pass EVL.

| File | Purpose |
| --- | --- |
| `EsmEditingSessionTest.java` | Tests `EsmEditingSession` `execute`, `run`, `flush`, `undo`, `redo`, `create`, `of`, `setValidation` and `save`. A failing step rolls back and is rethrown. A blank comment is rejected before the work runs. |
| `EsmTestFixture.java` | Builds the shared model: `person`, `employee`, `order`, `personInfo`, `userInfo`, `user`, `length`. `assertNoEvlErrors()` fails on EVL errors and ignores warnings. `addSecondResource()` adds a second resource to the same `ResourceSet`. |
