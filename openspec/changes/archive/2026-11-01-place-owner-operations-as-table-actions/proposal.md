## Why

A table embedded in a page (a `TabularReferenceField` showing a relation of the page's transfer object) can carry
table actions that run an operation of the page's own transfer object, for example `Offer.createOfferItem` above
the `offeringItems` table. The Designer offers these operations ("Create operations…" tool and context menu, both
via `availableOperationsForTable`), and `getPlacementRoles` already allows them as table actions. But
`getPlaceableFeatures` lists only the row type's features, so an authoring client that places "what is placeable"
(judo-model-cli) cannot create them. In the rackinspect reconstruction (JNG-6380, CLI handoff
`handoff-owner-operation-table-actions`), 29 of the reference model's 35 table actions are of this kind and can only
be made in the Designer.

## What Changes

**Owner operations as table actions**

- `getPlaceableFeatures` for an embedded table also lists the page owner's operations that the Designer offers as
  table actions (all except ABSTRACT and INITIALIZER, not yet placed as table actions).
- Those owner operations get the table-action role only: no column, filter, row-action or bulk-action role.
- Row-type features and their roles are unchanged.
- No new placement behaviour: placing uses the Designer's existing creator, so the result keeps the Designer
  defaults (`<op>TableOperation`, form `<op>`, icon `chevron_right`, labels from the operation). Labels and icons
  that users edited in a reference model stay the client's job.

**Icon catalog**

The Designer picks icons in a visual picker over Material Design Icons (7447 icons in the Designer bundle), but
`iconName` is free text in the API and clients have no list. A client or an agent can write names that do not
exist (rackinspect has `mdi:office-building-marker-outline`).

- New read-only functions: the icon name list, a search by name / alias / tag (the Designer browser's rule), and a
  check whether a name is known (MDI names plus the legacy underscore names the UI maps and ESM's defaults use).
- The names-only icon data is copied into the model module and checked against the Designer's icon metadata by a
  test. It is not generated, so nothing outside the authoring API changes.
- `iconName` / `applicationIcon` stay free text; nothing is rejected.
- The catalog prevents invalid names. It does not choose icons: icons a user picked in a reference model are copied
  by the client with `setValue`.

**For both**

- Additive, authoring API only. No EVL rule, no Designer file, no metamodel and no pre-existing EsmUtils function
  changes.

## Capabilities

### New Capabilities

- `esm-api-icon-catalog`: icon name list, search and name check for authoring clients, in step with the Designer's
  icon picker.

### Modified Capabilities

- `esm-api-feature-placement`: placeable features of an embedded table include the page owner's operations,
  in the table-action role only.

## Impact

- Code: the placement helper behind `EsmUtils.getPlaceableFeatures` in
  `model/src/main/java/hu/blackbelt/judo/meta/esm/runtime/`.
- Code: new icon-catalog functions on the `EsmUtils` facade with a package-private helper, and a names-only icon
  resource in the model module.
- Tests: new placement tests in `model-test` (listing, roles, placed shape, owner conditions on the placed form);
  icon catalog tests and a drift test that reads `designer/icons/mdi/meta.json` (read-only).
- Consumer: judo-model-cli picks the operations up from the placeable list without change (`--schema feature`,
  `--add feature … --as tableAction`). If the page owner and the row type both have an operation with the same
  simple name, both are listed; choosing between them by name is the client's resolution (qualified names always
  disambiguate). This does not occur in the rackinspect reference.
