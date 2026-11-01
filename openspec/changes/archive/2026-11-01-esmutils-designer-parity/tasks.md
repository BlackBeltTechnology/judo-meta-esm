# Tasks

- [x] 1.1 `create(ns, EntityType | TransferObjectType)` runs `fixTransferUi` (Services.createEntity / createTransferObject); verify page names equal the Designer sequence
- [x] 1.2 `setValue(to, "name")` runs `fixTransferUi` (JudoDesignerResourceAdapter); verify pages renamed and listed in the changes, other renames leave pages alone
- [x] 1.3 `getCreators(EClass)` with the Designer call per creator; verify every creator exists with its parameter types and returns the type
- [x] 1.4 Verify `addClaim(actor, null, null)` and `addMenuItemOperation` against the Designer Claims and createMenuOperationItem tools
- [x] 1.5 `DataColumn` / `DataFilter` / `RelationColumn` name and `TwoWayRelationMember.memberType` not editable; verify rejection without model change
- [x] 1.6 Document in `docs/authoring-api.md` and `runtime/AGENTS.md`; full build with model-test and osgi-itest
- [x] 1.7 Label `Annotation` candidates by name (CLI 0038); verify the label and its parse-back
- [x] 1.8 `getMissingRequiredFeatures` skips many-valued containment lists; verify a fresh enumeration has none missing
- [x] 1.9 `setValue(relation, "target")` runs `purifyRelation` and moves a two-way partner (JudoDesignerResourceAdapter); verify a following `purifyRelation` changes nothing
