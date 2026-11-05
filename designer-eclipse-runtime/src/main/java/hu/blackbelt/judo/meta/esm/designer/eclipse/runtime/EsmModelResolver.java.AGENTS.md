# `EsmModelResolver.java`

Resolves an arbitrary workbench selection into the triple
(`IProject`, model `IFile`, ESM root `EObject`).

Exports the single-argument constructor `EsmModelResolver(Object element)`
(throws `CoreException`, `IOException`) plus read accessors `getProject()`,
`getModelFile()`, `getEsmModel()`, `isDirty()`, `isResolved()`,
`getEsmModelName()`.

All work happens in the constructor — the instance is a snapshot, never
refreshed. Accepted selection shapes: Sirius `CommonSessionItem`,
`IdentifiedElement`, plain `EObject`, `ISiriusEditPart` (falls back to the
active editor's project), and `IAdaptable` (adapts to `ModelingProject`, then
`IProject`, then `IResource`). Any other type leaves every field null.

Resolution identity: an ESM root is recognised strictly by its `EClass` URI
equalling `http://blackbelt.hu/judo/meta/esm#//namespace/Model` — no Java type
check — so a structurally similar model with a different nsURI is not resolved.
Last-resort discovery scans every project file recursively for a `.model`
extension and keeps the first whose root matches.

Contract: `isResolved()` is true only when project, `esmModel` AND `modelFile`
are all non-null. Callers must check it before using the accessors; each one may
otherwise return null. A closed project short-circuits the constructor, so
`isResolved()` stays false for it.

`isDirty()` mirrors `SessionStatus.DIRTY` of the Sirius session at construction
time and stays false when the selection carried no session.

`getEsmModelName()` reads the model name reflectively by scanning
`eClass().getEAllAttributes()` for one literally called `name`, and returns null
when absent — it does not depend on the generated ESM Java API.

File loading (`getEsmModelRoot(IFile)`) uses a bare `ResourceSetImpl` with
`OPTION_USE_XML_NAME_TO_FEATURE_MAP`, `OPTION_DEFER_ATTACHMENT` and
`OPTION_DEFER_IDREF_RESOLUTION`, so references in the returned model may be
unresolved; the resource set is local and discarded.
