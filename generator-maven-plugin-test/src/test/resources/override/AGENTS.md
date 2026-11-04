# AGENTS.md — `generator-maven-plugin-test/src/test/resources/override`

Override template descriptor configuring template substitution and deletion for plugin tests.

| File | Purpose |
| --- | --- |
| `test-project.yaml` | Overrides base plugin templates by substituting `testReplace` with `test1/actorReplaced.hbs` and excluding `testDelete` (`exclude: true`). |
