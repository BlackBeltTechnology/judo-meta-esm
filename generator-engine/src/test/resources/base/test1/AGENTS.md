# AGENTS.md — `generator-engine/src/test/resources/base/test1`

Baseline Handlebars template fixtures rendering actor type metadata and formatting helpers.

| File | Purpose |
| --- | --- |
| `actorToDelete.hbs` | Baseline template fixture targeting deletion during template override testing; outputs actor name, fully qualified name, and helper transformations. |
| `actorToNotGenerated.hbs` | Baseline template fixture configured with false condition expression to verify ungenerated template skipping. |
| `actorToOverride.hbs` | Baseline template fixture rendering an extra attribute alongside actor name, FQ name, and path helper projections. |
| `actorToReplace.hbs` | Baseline template fixture targeted for full replacement by override definitions during generation tests. |
