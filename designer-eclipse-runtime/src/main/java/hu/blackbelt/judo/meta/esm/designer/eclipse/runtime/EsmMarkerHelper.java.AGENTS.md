# `EsmMarkerHelper.java`

711 lines — read at signature level (contract R5). Variant of EMF's
`MarkerHelper` retargeted at ESM diagnostics.

Translates EMF `Diagnostic` trees into workspace `IMarker`s and back.

Key surface: `createMarkers(Diagnostic)`, `createMarkers(Resource, Diagnostic)`,
`updateMarkers(Diagnostic)`, `deleteMarkers(Object)`,
`deleteMarkers(Object, boolean includeSubtypes, int depth)`,
`hasMarkers(Object)`, `hasMarkers(Object, boolean, int)`,
`getMarkerDiagnostics(Object, IFile)` and its `boolean wrap` overload,
`getTargetObjects(Object, IMarker)` and its `wrap` overload,
`getIntrinsicDiagnostics(Object, boolean)`, `getInstrinciDiagnostics(Object, boolean)`
(misspelling is the real symbol — keep verbatim), `getEditorInput(Object)`,
`getWorkspaceModifyOperation(IRunnableWithProgress)`, protected
`getFile(...)` overloads, `composeMessage(Diagnostic, Diagnostic)`,
`adjustMarker(IMarker, Diagnostic, Diagnostic)`, `hasError(IResource)`,
`getDiagnosticSource()`, `getMarkerID()`.

Identity contract: `getDiagnosticSource()` returns
`hu.blackbelt.judo.meta.esm.diagnostic` and `getMarkerID()` returns
`org.eclipse.core.resources.problemmarker` — marker read paths filter on those
two values, so overriding one without the other silently orphans existing
markers. Constant `MODEL_TREE_EDITOR_ID` points at
`hu.blackbelt.judo.jql.ide.eclipse.sirius.validation.ModelTreeEditor`.

Write contract: `updateMarkers` is the entry point callers should use — it runs
inside `ResourcesPlugin.getWorkspace().run(...)`, deletes prior markers first,
and creates new ones only when severity differs from `Diagnostic.OK`. Calling
`createMarkers` alone accumulates duplicates. The target `IFile` is derived from
the diagnostic's data array (`Resource`, `EObject`, `Resource.Diagnostic`,
`IFile`, `IFileEditorInput`); a diagnostic whose data yields no file produces no
marker at all.

`adjustMarker` writes `EValidator.URI_ATTRIBUTE` from the FIRST `EObject` in the
data list and packs the remaining ones, fragment-encoded and space-separated,
into `EValidator.RELATED_URIS_ATTRIBUTE`. `IMarker.LOCATION` prefers the
result of a reflectively invoked `getFQName` operation on the `EObject`'s
`EClass`, falling back to the EMF URI.

`hasError(IResource)` returns **true** for a null or non-existent resource and
on `CoreException` — the safe default is "assume broken", so callers must not
read a true result as proof that markers exist.
