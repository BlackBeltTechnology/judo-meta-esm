# `cli/src/main/java/hu/blackbelt/judo/meta/esm/cli` — standalone icon-refresh command

| File | Purpose |
|---|---|
| `MdiUpdateCommand.java` | Refreshes bundled Material Design Icons from npm. Exports `main(String[])`, `run(Path outputDir)`, static `extractJsonString`/`extractNestedJsonString`, nested `TarInputStream`/`TarEntry`. Rasterizes `package/svg/*.svg` to PNG at 16/24/32 px via Batik `PNGTranscoder`, writes `meta.json` + `version.txt`. Returns early when `version.txt` equals npm `latest`; outputDir defaults `designer/icons/mdi`. |
