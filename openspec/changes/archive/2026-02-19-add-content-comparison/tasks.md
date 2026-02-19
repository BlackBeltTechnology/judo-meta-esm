## 1. Dependency Update

- [x] 1.1 Bump `judo-generator-commons-version` in `pom.xml` from `1.0.0.20251205_002803_8f2ad582_develop` to `1.0.0.20260219_141233_445dccad_feature_JNG_6357_AddContentComparison`

## 2. Generator Parameter

- [x] 2.1 Add `import hu.blackbelt.judo.generator.commons.FileNormalizerRegistry` to `EsmGeneratorParameter.java`
- [x] 2.2 Add `@Builder.Default FileNormalizerRegistry normalizerRegistry = null` field to `EsmGeneratorParameter`

## 3. Generator Wiring

- [x] 3.1 Add `.normalizerRegistry(parameter.normalizerRegistry)` to the `GeneratorParameter` builder chain in `EsmGenerator.mapEsmParameters()`

## 4. Verification

- [x] 4.1 Build the project with `./mvnw clean install` and confirm no compilation errors
