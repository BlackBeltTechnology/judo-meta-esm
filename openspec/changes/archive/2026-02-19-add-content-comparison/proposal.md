## Why

The judo-generator-commons library now supports `FileNormalizerRegistry` for whitespace-tolerant file comparison during code generation. The PSM metamodel already wires this through its generator parameter/engine. The ESM generator needs the same passthrough so that callers can supply a normalizer registry for content comparison, preventing unnecessary regeneration due to formatting-only differences.

## What Changes

- Add `FileNormalizerRegistry normalizerRegistry` field to `EsmGeneratorParameter`
- Wire `normalizerRegistry` through `EsmGenerator.mapEsmParameters()` into the generic `GeneratorParameter` builder
- Bump `judo-generator-commons` dependency to the feature branch version that includes `FileNormalizerRegistry`

## Capabilities

### New Capabilities
- `normalizer-passthrough`: Wire `FileNormalizerRegistry` from generator-commons through EsmGeneratorParameter into the generic GeneratorParameter builder chain

### Modified Capabilities

## Impact

- `generator-engine/` module: `EsmGenerator.java` and `EsmGeneratorParameter.java`
- `pom.xml`: `judo-generator-commons-version` dependency bump
- No breaking changes — the new field defaults to `null` (opt-in behavior)
