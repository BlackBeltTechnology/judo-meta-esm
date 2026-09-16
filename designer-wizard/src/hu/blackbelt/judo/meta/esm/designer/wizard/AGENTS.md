# AGENTS.md — `designer-wizard/src/hu/blackbelt/judo/meta/esm/designer/wizard`

Eclipse wizard UI components for creating new JUDO ESM modeling projects.

| File | Purpose |
| --- | --- |
| `Activator.java` | OSGi plugin activator controlling lifecycle for `hu.blackbelt.judo.meta.esm.designer.wizard`. Exports `getPlugin()`, `getDefault()`, `getDefaultTemplateName()`. Reads default template preference from `DefaultScope`. |
| `EsmModelWizard.java` | New project wizard orchestrating project creation, archetype generation, and workspace modeling configuration. Implements `INewWizard`. Validates model names and runs `JudoModelingProjectWorkspaceConfigurator` in background job. |
| `EsmModelWizardForToolbar.java` | Specialization of `EsmModelWizard` bound to toolbar contribution actions. |
| `EsmModelWizardPageOne.java` | Wizard page capturing project name, Maven groupId, and template model selection. Validates project name against identifier regex `^[a-zA-Z](_?[0-9a-zA-Z])*$` and populates template list via Eclipse extension points. |
| `EsmTemplateModelProvider.java` | Extension interface for contributing ESM template models to the project creation wizard. Exports `getProvidedModel()`. |
| `SelectableModel.java` | Wrapper for wizard template models carrying sort rank and EMF `Model` reference. Implements `Comparable<SelectableModel>` sorted ascending by integer rank. |
| `WizardUtils.java` | Sirius modeling project setup helpers. Exports `openDiagram(Session, RepresentationDescription, String, EObject, IProgressMonitor)`, `enableViewpoint(Session, Viewpoint, IProgressMonitor)`, `addNature(IProject, String, IProgressMonitor)`, `addXTextNature(IProject, IProgressMonitor)`. |
