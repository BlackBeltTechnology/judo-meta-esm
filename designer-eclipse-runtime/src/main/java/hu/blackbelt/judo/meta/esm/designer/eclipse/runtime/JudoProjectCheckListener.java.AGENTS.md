# `JudoProjectCheckListener.java`

Workspace listener that auto-upgrades projects to JUDO modeling projects.
Implements `IResourceChangeListener`; `resourceChanged` returns early on null
delta, visits the delta and reacts only to `IResource.PROJECT` entries that are
newly `ADDED` or being opened.

Exports `processProject(IProject)`, which schedules a user-visible
`WorkspaceJob` "Checking and updating JUDO project" calling
`JudoModelingProjectWorkspaceConfigurator.run(project, monitor, null)`.
Projects whose name contains `templatemodel` are deliberately skipped.
Errors surface as an SWT `MessageBox` on the UI thread; the job still returns
`Status.OK_STATUS`.