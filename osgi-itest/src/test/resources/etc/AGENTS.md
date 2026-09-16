# AGENTS.md — `osgi-itest/src/test/resources/etc`

Karaf runtime configuration files for Pax Exam OSGi integration tests.

| File | Purpose |
| --- | --- |
| `org.ops4j.pax.logging.cfg` | Log4j2 logging configuration for Pax Exam Karaf container. Configures `Console`, `RollingFile`, and `PaxOsgi` appenders and log levels. |
| `org.ops4j.pax.url.mvn.cfg` | Pax URL Maven handler configuration for Karaf. Configures repository resolution, local repository location, certificate checks, and settings file path. |
