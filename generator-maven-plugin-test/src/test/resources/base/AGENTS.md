# AGENTS.md — `generator-maven-plugin-test/src/test/resources/base`

Base project generation descriptor defining actor and factory-based template specifications for maven plugin integration tests.

| File | Purpose |
| --- | --- |
| `test-project.yaml` | Declares template targets including actor-based templates (`testOverride`, `testReplace`, `testDelete`, `testNotGenerated`, `language`) and factory-driven templates (`baseFactory` mapped over `#stringListFactory`). |
