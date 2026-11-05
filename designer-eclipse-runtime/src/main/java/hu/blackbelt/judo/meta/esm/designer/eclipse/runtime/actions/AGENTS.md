# AGENTS.md — `designer-eclipse-runtime/src/main/java/hu/blackbelt/judo/meta/esm/designer/eclipse/runtime/actions`

Eclipse workbench action delegates for ESM model operations, code generation, validation, and runtime backend control.

| File | Purpose |
| --- | --- |
| `AbstractModelActionDelegate.java` | Base workbench window action delegate resolving selected model elements into `EsmModelResolver`. Exports `selectionChanged(IAction, ISelection)`, abstract `process(IAction, EsmModelResolver)`, abstract `updateActionState(IAction, EsmModelResolver)`. Disables action and sets tooltip when no model is resolved. |
| `BuildApplicationActionDelegate.java` | Workbench action delegate triggering application maven builds via `JudoBuildApplicationLauncher.buildApplication`. Implements `IBuildApplicationStateChangeListener`, `IBackendStateChangeListener`. Tracks backend and build states to toggle execution availability. |
| `FixModelActionDelegate.java` | Executes model repair command on EMF transactional editing domain via `EsmUtils.fixModel(model)`. Resolves model from `EsmModelResolver` and runs repair inside `RecordingCommand`. |
| `GenerateApplicationActionDelegate.java` | Executes application code generation via `JudoApplicationGeneratorLauncher.generateApplication(IProject, IProgressMonitor)`. Runs asynchronously within Eclipse workbench progress service. |
| `ModelValidationActionDelegate.java` | Runs ESM model validation and problem marker generation via `EsmValidatorUtil.validateAndMark(modelResolver)`. Opens Eclipse `ProblemView` after validation completes under progress monitor. |
| `OpenLinkActionDelegate.java` | Launches browser pointing to running application backend web URL. Implements `IBackendStateChangeListener` and opens `IWebBrowser` only when backend state is `STARTED`. |
| `SortModelActionDelegate.java` | Sorts model elements deterministically in EMF transactional editing domain using `EsmUtils.sortModelElements(model)`. Triggers async UI refresh on Sirius Model Explorer view (`org.eclipse.sirius.ui.tools.views.model.explorer`). |
| `StartStopApplicatoionBackendActionDelegate.java` | Manages start and stop lifecycle of the JUDO application backend server process. Implements `IBackendStateChangeListener`, `IBuildApplicationStateChangeListener`, invoking `JudoApplicationBackendLauncher.startApplicationBackendServer` or stopping running launches. |
| `UpdateVersionsActionDelegate.java` | Updates JUDO dependencies across project POMs via `JudoProjectGeneratorLauncher.updateVersions(IProject, IProgressMonitor)`. Runs within workbench progress service. |
