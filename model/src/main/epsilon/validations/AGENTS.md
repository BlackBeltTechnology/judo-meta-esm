# AGENTS.md — `model/src/main/epsilon/validations`

Root Epsilon Validation Language (EVL) scripts coordinating ESM model validation suites.

| File | Purpose |
| --- | --- |
| `esm-plugin-validator.evl` | Imports `esm.evl` and initializes native Java utility `hu.blackbelt.judo.meta.esm.runtime.EsmUtils` in pre-validation block. |
| `esm.evl` | Aggregate validation suite root importing sub-domain validators for access points, measures, namespaces, operations, structures, types, and UI. |
