## ADDED Requirements

### Requirement: Owner operations on embedded tables
For a table embedded in a page, `getPlaceableFeatures` SHALL also return the operations of the page's own
transfer object that the Designer offers as table actions (every operation except ABSTRACT and INITIALIZER
ones) and that are not yet placed as a non-bulk table action of that table, after the row type's features.

#### Scenario: Owner operation on an embedded table
- **WHEN** placeable features are requested for a table embedded in a view of transfer object `Offer` that lists `Offer.offeringItems`
- **THEN** they SHALL include `Offer.createOfferItem`, and its placement roles SHALL be exactly the table-action role

#### Scenario: Owner operation already placed
- **WHEN** `Offer.createOfferItem` is already a table action of that table
- **THEN** it SHALL no longer be listed

#### Scenario: Row-type features unchanged
- **WHEN** placeable features are requested for the same table
- **THEN** the row type's attributes, relations and operations SHALL be listed with the same roles as before

#### Scenario: Placing an owner operation
- **WHEN** an owner operation is placed on the embedded table in the table-action role
- **THEN** a non-bulk table action bound to that operation SHALL be appended, with the same defaults the Designer's "Create operations…" tool produces
- **AND** its form's `hiddenBy` and `enabledBy` SHALL accept boolean members of the page's transfer object
