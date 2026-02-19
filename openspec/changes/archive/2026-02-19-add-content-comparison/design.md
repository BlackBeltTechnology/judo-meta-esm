## Context

The `judo-generator-commons` library (on feature branch `JNG-6357_AddContentComparison`) introduces `FileNormalizerRegistry`, which enables content normalization before file comparison during code generation. This allows whitespace-tolerant comparison so formatting-only changes don't trigger unnecessary file regeneration.

The PSM metamodel (`judo-meta-psm`) has already wired this through its `PsmGeneratorParameter` → `PsmGenerator.mapPsmParameters()` → `GeneratorParameter.normalizerRegistry`. The ESM metamodel needs the identical passthrough.

## Goals / Non-Goals

**Goals:**
- Wire `FileNormalizerRegistry` from `EsmGeneratorParameter` through to `GeneratorParameter` in `EsmGenerator.mapEsmParameters()`
- Bump `judo-generator-commons` dependency to the feature branch version
- Maintain exact structural parity with the PSM implementation

**Non-Goals:**
- Defining ESM-specific normalizers (callers supply their own registry)
- Changing existing checksum or generation behavior (new field defaults to `null`)

## Decisions

**Mirror PSM approach exactly**: Add a `@Builder.Default FileNormalizerRegistry normalizerRegistry = null` field to `EsmGeneratorParameter` and pass it through in `mapEsmParameters()`. This matches the PSM pattern 1:1 and keeps both metamodel generators consistent.

No alternatives considered — the PSM implementation is the reference and the change is a mechanical port.

## Risks / Trade-offs

- [Feature branch dependency] The `judo-generator-commons` version references a feature branch build. → This is expected; will be updated to a release version when the feature branch merges.
- [No risk of breakage] The new field defaults to `null`, which means `GeneratorParameter.getEffectiveNormalizerRegistry()` falls back to building from `GeneratorModel` config or returning `null`. Existing callers are unaffected.
