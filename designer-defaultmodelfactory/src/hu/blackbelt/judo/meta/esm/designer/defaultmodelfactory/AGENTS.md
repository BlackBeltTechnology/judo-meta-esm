# `designer-defaultmodelfactory/src/hu/blackbelt/judo/meta/esm/designer/defaultmodelfactory` — EMF resource factory for designer-authored models

| File | Purpose |
|---|---|
| `JudoDesignerDefaultResourceFactoryImpl.java` | EMF `ResourceFactoryImpl` subclass registered as the designer's default model factory. Overrides `createResource(URI)` to return an `XMIResourceImpl` with encoding `UTF-8` and default save option `XMLResource.OPTION_KEEP_DEFAULT_CONTENT` set `TRUE`, so attributes equal to their EMF default are still serialised. Marked `@generated`; edits are lost on regeneration. |
