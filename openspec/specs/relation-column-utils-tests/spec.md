### Requirement: addRelationColumn creates and wires a RelationColumn
`EsmUtils.addRelationColumn(Tabular, RelationFeatureReference)` SHALL create a new `RelationColumn`, add it to the tabular's columns list, set its `relationFeature` from the reference's member, and set its label from `getEffectiveLabel()`.

#### Scenario: Creates RelationColumn with correct wiring
- **WHEN** `addRelationColumn` is called with a Tabular and a RelationFeatureReference pointing to a valid OneWayRelationMember
- **THEN** a new RelationColumn is returned, it is contained in the tabular's columns, its `relationFeature` equals the reference's member, and its label is set

#### Scenario: Multiple calls accumulate columns
- **WHEN** `addRelationColumn` is called twice on the same Tabular with different relation references
- **THEN** the tabular's columns list contains both RelationColumns

### Requirement: getAvailableRelationColumnMembers filters to aggregation/composition collections
`EsmUtils.getAvailableRelationColumnMembers(RelationColumn)` SHALL return only `OneWayRelationMember` relations that are aggregation or composition AND are collections (upper != 1). This is the N+1 safety guard.

#### Scenario: Returns aggregation collection relations
- **WHEN** the owning TransferObjectType has an AGGREGATION relation with upper=-1 (unbounded collection)
- **THEN** `getAvailableRelationColumnMembers` includes that relation in the result

#### Scenario: Returns composition collection relations
- **WHEN** the owning TransferObjectType has a COMPOSITION relation with upper=-1
- **THEN** `getAvailableRelationColumnMembers` includes that relation in the result

#### Scenario: Excludes association relations
- **WHEN** the owning TransferObjectType has an ASSOCIATION relation (even if it is a collection)
- **THEN** `getAvailableRelationColumnMembers` does NOT include that relation

#### Scenario: Excludes single-valued relations
- **WHEN** the owning TransferObjectType has an AGGREGATION relation with upper=1 (single-valued)
- **THEN** `getAvailableRelationColumnMembers` does NOT include that relation

#### Scenario: Returns empty when no matching relations exist
- **WHEN** the owning TransferObjectType has no relations, or only association/single-valued relations
- **THEN** `getAvailableRelationColumnMembers` returns an empty list

### Requirement: getAvailableRelationColumnDataFeatures returns target type data members
`EsmUtils.getAvailableRelationColumnDataFeatures(RelationColumn)` SHALL return all data members of the target TransferObjectType of the RelationColumn's `relationFeature`.

#### Scenario: Returns data members of target type
- **WHEN** the RelationColumn has a `relationFeature` set to a relation whose target has data attributes
- **THEN** `getAvailableRelationColumnDataFeatures` returns those data attributes

#### Scenario: Returns empty when relationFeature is null
- **WHEN** the RelationColumn has no `relationFeature` set (null)
- **THEN** `getAvailableRelationColumnDataFeatures` returns an empty list

#### Scenario: Returns empty when relation target is null
- **WHEN** the RelationColumn has a `relationFeature` but the relation's target is null
- **THEN** `getAvailableRelationColumnDataFeatures` returns an empty list
