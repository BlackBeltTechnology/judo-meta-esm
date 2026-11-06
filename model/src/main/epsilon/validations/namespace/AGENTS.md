# AGENTS.md — `model/src/main/epsilon/validations/namespace`

EVL validation rules and naming constraints for models and named elements.

| File | Purpose |
| --- | --- |
| `_importNamespace.evl` | Aggregates namespace validations by importing `namedElement.evl` and `model.evl`. |
| `model.evl` | Validates `ESM!Model`: enforces standalone single-model loading (`size == 1`) and critiques whether at least one `ActorType` is defined. |
| `namedElement.evl` | Validates `ESM!NamedElement`: enforces container existence, case-insensitive sibling name uniqueness, non-empty identifiers, alphanumeric characters, leading letters, and no trailing/subsequent underscores. |
