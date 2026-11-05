# `designer-templatemodel-default/src/hu/blackbelt/judo/meta/esm/designer/templatemodel/defaulttemplatemodel` — pre-populated wizard template

| File | Purpose |
|---|---|
| `DefaultEsmTemplateModelProvider.java` | Eclipse `Plugin` implementing `EsmTemplateModelProvider`; offers the pre-populated starter model to `EsmModelWizard`. `getProvidedModel()` loads bundle entry `model/DefaultModel.model` via `EsmModelResourceSupport.loadEsm` with `validateModel(false)`, returns first `namespace.Model`, else a `NamespaceBuilders` placeholder. Returns `null` after logging on `IOException` or `EsmValidationException`, so callers must null-check. |
