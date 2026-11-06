# `EsmValidatorUtil.java`

Runs EMF validation over a resolved ESM model and republishes results as
markers. Exports static `validateAndMark(EsmModelResolver)`. Wraps
`EValidator.Registry.INSTANCE` in an anonymous `EValidatorRegistryImpl` whose
`get` falls back to the `eClass().eContainer()` package, because EMF does not
register the ESM root namespace package itself.

Feeds the `Diagnostic` to `EsmMarkerHelper.updateMarkers`; `CoreException` is
printed, not propagated. Returns true only when no error marker remains on
`modelResolver.getModelFile()`.