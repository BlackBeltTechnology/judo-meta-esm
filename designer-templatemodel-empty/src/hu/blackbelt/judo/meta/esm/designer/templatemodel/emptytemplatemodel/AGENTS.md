# `designer-templatemodel-empty/src/hu/blackbelt/judo/meta/esm/designer/templatemodel/emptytemplatemodel` — blank wizard template

| File | Purpose |
|---|---|
| `EmptyEsmTemplateModelProvider.java` | Eclipse `Plugin` implementing `EsmTemplateModelProvider`; offers the blank starter model to `EsmModelWizard`. `getProvidedModel()` loads bundle entry `model/EmptyModel.model` via `EsmModelResourceSupport.loadEsm` with `validateModel(false)`, returns first `namespace.Model`, else a `NamespaceBuilders` placeholder. Returns `null` after logging to `Platform.getLog` on load or validation failure. |
