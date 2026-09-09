# `designer-templatemodel-empty/src/hu/blackbelt/judo/meta/esm/designer/templatemodel/emptytemplatemodel` — blank wizard template

| File | Purpose |
|---|---|
| `EmptyEsmTemplateModelProvider.java` | Eclipse `Plugin` implementing `EsmTemplateModelProvider`; offers the blank starter model to `EsmModelWizard`. `getProvidedModel()` loads bundle entry `model/EmptyModel.model` via `EsmModelResourceSupport.loadEsm` with `validateModel(false)` and returns the first `namespace.Model`, else a `NamespaceBuilders` model named `Could not determinate model from EmptyModel`. Logs to `Platform.getLog` and returns `null` on load or validation failure. |
