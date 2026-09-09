# `cli/src/main/java/hu/blackbelt/judo/meta/esm/cli` — standalone icon-refresh command

| File | Purpose |
|---|---|
| `MdiUpdateCommand.java` | Refreshes the bundled Material Design Icon set from npm. Exports `main(String[])`, `run(Path outputDir)`, static `extractJsonString`/`extractNestedJsonString`, nested `TarInputStream`/`TarEntry` tar reader. Rasterizes every `package/svg/*.svg` to PNG at 16/24/32 px through Batik `PNGTranscoder`, also writes `meta.json` and `version.txt`. Returns early when `version.txt` already equals the npm `latest` version; outputDir defaults to `designer/icons/mdi`. |
