# `designer-templatemodel-default/src/hu/blackbelt/judo/meta/esm/designer/templatemodel/defaulttemplatemodel` — pre-populated wizard template

| File | Purpose |
|---|---|
| `DefaultEsmTemplateModelProvider.java` | Eclipse `Plugin` implementing `EsmTemplateModelProvider`; offers the pre-populated starter model to `EsmModelWizard`. `getProvidedModel()` loads bundle entry `model/DefaultModel.model` through `EsmModelResourceSupport.loadEsm` with `validateModel(false)` and returns the first `namespace.Model`. Falls back to a `NamespaceBuilders` model named `Could not determinate model from DefaultModel` when the resource holds none; logs and returns `null` on `IOException` or `EsmValidationException`, so callers must null-check. |
