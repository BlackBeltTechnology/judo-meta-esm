# AGENTS.md — `model/src/main/epsilon/validations/structure`

EVL structural validations for classes, entity types, transfer objects, data/relation members, sequences, and constraints.

| File | Purpose |
| --- | --- |
| `_importStructure.evl` | Aggregates all structural validation modules by importing entity, transfer object, generalization, relation, member, sequence, and constraint EVL files. |
| `class.evl` | Validates `ESM!Class`: prevents inheriting different named elements with colliding names (excluding operations) and prevents recursive inheritance loops via `esmUtils.getAllSuperTypes()`. |
| `constraint.evl` | Validates `ESM!InvariantConstraint`: ensures constraint names in entity types do not collide with inherited features or operations. |
| `dataFeature.evl` | Validates `ESM!DataFeature`: enforces name uniqueness against inherited features and operations in the containing generalized entity type. |
| `dataMember.evl` | Validates `ESM!DataMember`: checks derived/mapped/stored member constraints including mandatory non-empty getter expressions, identifier exclusion on derived/mapped members, and valid entity mapping bindings. |
| `entitySequence.evl` | Validates `ESM!EntitySequence`: verifies sequence names in entity types do not collide with inherited member or operation names. |
| `entityType.evl` | Validates `ESM!EntityType`: checks uniqueness across entity type names, validates target self-mapping, and enforces abstract modifier when abstract operations without implementation exist. |
| `generalization.evl` | Validates `ESM!Generalization`: ensures target matches entity type hierarchy, aligns transfer object mappings with generalized targets, and propagates abstract requirement to target entity types. |
| `oneWayRelationMember.evl` | Validates `ESM!OneWayRelationMember`: checks derived/transient/stored relation constraints, forbids reverse cascade delete on derived relations, and enforces mapped targets and getter expressions. |
| `queryFeature.evl` | Validates `ESM!QueryFeature`: ensures query features define a non-null input parameter. |
| `referenceTypedElement.evl` | Validates `ESM!ReferenceTypedElement`: critiques presence of transient attributes or relations in creatable or updatable target types. |
| `relationFeature.evl` | Validates `ESM!RelationFeature`: enforces target presence, name uniqueness across generalizations, type alignment (entity targets entity, transfer object targets transfer object), and upper bound 1 on reverse cascade delete. |
| `sequence.evl` | Validates `ESM!Sequence`: checks non-negative `initialValue`, positive `increment`, and `maximumValue >= initialValue + increment`. |
| `staticData.evl` | Validates `ESM!StaticData`: critiques global name uniqueness and enforces non-empty `getterExpression`. |
| `staticNavigation.evl` | Validates `ESM!StaticNavigation`: enforces non-empty `getterExpression` and requires target to be a mapped transfer object type. |
| `transferObjectType.evl` | Validates `ESM!TransferObjectType`: critiques name uniqueness, requires entity type targets for mappings, verifies compatible parameters for inherited operations, and disallows static/non-static operation name collisions. |
| `twoWayRelationMember.evl` | Validates `ESM!TwoWayRelationMember`: requires stored member type, entity type containers, mutual partner alignment (`self.partner.partner = self`), and disallows simultaneous dual aggregation/composition. |
