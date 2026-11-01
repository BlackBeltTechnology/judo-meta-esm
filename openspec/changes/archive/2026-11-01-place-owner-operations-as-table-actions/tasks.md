## 1. Implementation

- [x] 1.1 Extend the placement listing for embedded tables with the owner operations the table-action rule offers (after the row type's features, no duplicates); verify with a test that `createOfferItem`-like owner operations are listed with exactly the table-action role
- [x] 1.2 Verify an owner operation already placed as a table action is no longer listed, and that row-type features and roles are unchanged (existing placement tests stay green)
- [x] 1.3 Verify placing an owner operation appends a non-bulk table action equal to the Designer's `addOperationFormToTableActions` result, and that its form's `hiddenBy` / `enabledBy` accept the page owner's boolean members
- [x] 1.4 Verify `getFeatureSource` is unchanged and a `TransferObjectTable` page lists the same features as before

## 2. Icon catalog

- [x] 2.1 Produce the names-only icon resource (name, aliases, tags) from `designer/icons/mdi/meta.json` and add it to the model module; verify its icon count equals the Designer's
- [x] 2.2 Add the icon name list, search and name check to the `EsmUtils` facade (package-private helper, loaded once, read-only, total); verify the `esm-api-icon-catalog` scenarios
- [x] 2.3 Add the drift test that reads the Designer's `meta.json` and fails with the differing names; verify it fails when one name is removed from a copy
- [x] 2.4 Verify `setValue(…, "iconName", …)` still accepts unknown names and `getCandidates(…, "iconName")` is unchanged
- [x] 2.5 Verify the resource loads in OSGi (osgi-itest) and outside OSGi (model-test)

## 3. Documentation and build

- [x] 3.1 Document owner operations in the placement section of `docs/authoring-api.md` and in `runtime/AGENTS.md`, and the icon catalog in a new icons section; verify the doc snippet test still passes
- [x] 3.2 Run the full build `./mvnw -o clean install` (model-test, osgi-itest) and install the local snapshot; verify it is green and that `designer/`, the EVL rules and the metamodel have no diff
