# `LegacyTabFilter.java`

Hides Sirius stock property tabs when the selection is an ESM element.
Implements `IEEFTabDescriptorFilter.filter(...)`; suppresses tab ids
`org.eclipse.sirius.ui.tools.views.model.explorer.tab`, `property.tab.semantic`,
`property.tab.documentation`, `property.tab.behaviors` (prefix match, group ids
gain a runtime suffix).

Filters only inside `SiriusDiagramEditor` or `IModelExplorerView`, and only
when the selected `EObject` (or the `View`'s `DSemanticDecorator` target)
comes from `http://blackbelt.hu/judo/meta/esm`. Returns true (keep tab) on any
`ClassCastException`.