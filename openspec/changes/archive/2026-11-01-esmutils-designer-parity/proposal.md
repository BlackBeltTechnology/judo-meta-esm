# Proposal: EsmUtils authoring API, Designer parity fixes for the CLI

## Why

The DebateTest reconstruction with judo-model-cli (JNG-6380) found places where the authoring API added by
`add-esmutils-authoring-api` does not reproduce what the Designer calls:

- `create(namespace, EntityType | TransferObjectType)` returns the element without pages, while the Designer
  (`Services.createEntity` / `createTransferObject`) runs `updateRepresentations`, whose model part is
  `EsmUtils.fixTransferUi`.
- `setValue(transferObject, "name")` does not rename the pages, while the Designer's `JudoDesignerResourceAdapter`
  runs `updateRepresentations` on every TransferObjectType name change.
- Creators for types that need more than a parent (query members, mapped-member bindings, relations, access,
  claims, menu operations) are named only in free text, or not at all (CLI finding 0024).
- `DataColumn`, `DataFilter`, `RelationColumn` names and `TwoWayRelationMember.memberType` are reported editable,
  but getter overrides compute them; writes have no visible effect and the Designer has no widget for them.

## What Changes

Additive, in the new authoring API only. No EVL rule, no Designer file and no pre-existing EsmUtils function
changes.

- `create` for EntityType / TransferObjectType also runs `fixTransferUi`, as the Designer does.
- `setValue(transferObject, "name")` also runs `fixTransferUi`, as the Designer's resource adapter does.
- New `EsmUtils.getCreators(EClass)` returning `Creator(function, parameters, designerCall)`.
- `isFeatureEditable` is false for the getter-computed fields; `setValue` rejects them.
- From the CLI handoff (8.4): annotation candidates are labelled by name (0038); `getMissingRequiredFeatures`
  skips containment lists; `setValue(relation, "target")` runs `purifyRelation` and moves a two-way partner, like
  the Designer's resource adapter.

## Capabilities

### Modified Capabilities

- `esm-api-creation-routing`: Designer page creation in `create`; creator discovery.
- `esm-api-field-editing`: renaming a transfer object renames its pages; retargeting a relation purifies it.
- `esm-api-field-metadata`: getter-computed fields are not editable; containment lists are not missing fields.
- `esm-api-field-candidates`: annotation labels.

## Impact

- `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/`: `EsmCreation`, `EsmFieldEditor`, `EsmFieldMetadata`,
  new `Creator`, `EsmUtils` facade.
- Tests: `DesignerParityTest`.
- Consumer: judo-model-cli (0024; page creation and renaming in rebuilds).
