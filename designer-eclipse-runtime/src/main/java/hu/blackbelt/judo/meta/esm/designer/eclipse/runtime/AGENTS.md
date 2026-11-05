# AGENTS.md — `designer-eclipse-runtime/.../designer/eclipse/runtime`

Core of the Eclipse/Sirius runtime plug-in: bundle activator, JUDO project
nature and auto-configuration, ESM model resolution, EMF validation markers.

| File | Purpose |
|---|---|
| `ConsoleApplicationLinkPatternMatchListenerDelegate.java` | Turns console URLs into clickable hyperlinks; `connect(TextConsole)`/`matchFound`/`linkActivated` on `IPatternMatchListenerDelegate`. → see `ConsoleApplicationLinkPatternMatchListenerDelegate.java.AGENTS.md` |
| `EclipseRuntimePlugin.java` | Bundle activator of `hu.blackbelt.judo.meta.esm.designer.eclipse.runtime`. → see `EclipseRuntimePlugin.java.AGENTS.md` |
| `EsmMarkerHelper.java` | Maps EMF `Diagnostic` trees onto workspace `IMarker`s. → see `EsmMarkerHelper.java.AGENTS.md` |
| `EsmModelResolver.java` | Resolves an arbitrary workbench selection to an ESM model triple. → see `EsmModelResolver.java.AGENTS.md` |
| `EsmValidatorUtil.java` | Runs EMF validation and republishes results as markers; exports `validateAndMark(EsmModelResolver)`. → see `EsmValidatorUtil.java.AGENTS.md` |
| `JudoModelingProjectWorkspaceConfigurator.java` | Creates or upgrades a workspace project into a JUDO Sirius modeling project. → see `JudoModelingProjectWorkspaceConfigurator.java.AGENTS.md` |
| `JudoProjectCheckListener.java` | Auto-upgrades projects to JUDO modeling projects; exports `processProject(IProject)` on `IResourceChangeListener`. → see `JudoProjectCheckListener.java.AGENTS.md` |
| `JudoProjectNature.java` | Marker project nature identifying a JUDO model project. Implements `IProjectNature`; exports constant `NATURE_ID = "hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.modelnature"` plus `getProject`/`setProject`. `configure()` and `deconfigure()` are intentionally empty — the nature carries no build state, so attaching it is side-effect free and callers must not expect configuration work from it. |
| `LegacyTabFilter.java` | Hides Sirius stock property tabs for ESM selections; `filter(...)` on `IEEFTabDescriptorFilter`. → see `LegacyTabFilter.java.AGENTS.md` |
| `ProjectCreationData.java` | Immutable-by-convention carrier of project-creation inputs; exports `builder()` and getters. → see `ProjectCreationData.java.AGENTS.md` |
