# AGENTS.md — `model/src/main/epsilon/validations/accesspoint`

EVL validation rules for access points, actor types, and identity claims in ESM models.

| File | Purpose |
| --- | --- |
| `_importAccesspoint.evl` | Aggregates access point validation modules by importing `actorType.evl`, `access.evl`, and `claim.evl`. |
| `access.evl` | Validates `ESM!Access` instances: enforces non-empty `getterExpression` when `accessType` is `DERIVED` and requires target elements to be mapped. |
| `actorType.evl` | Validates `ESM!ActorType`: enforces identifier claim presence, principal containment of claim attributes, non-anonymous realm definition, single username/email claim uniqueness, and valid credential definitions. |
| `claim.evl` | Validates `ESM!Claim` instances: requires the target `attribute` reference on the owning actor type to be defined. |
