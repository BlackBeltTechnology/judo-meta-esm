# AGENTS.md — `northwind-model/src/test/java/hu/blackbelt/model/northwind/esm`

Integration test verifying the Northwind ESM demo model instance against validation rules.

| File | Purpose |
| --- | --- |
| `NorthwindEsmModelTest.java` | Tests validity of sample Northwind ESM model. Calls `EsmEpsilonValidator.validateEsm()` with buffered SLF4J logger on `NorthwindEsmModel.fullDemo()`. |
