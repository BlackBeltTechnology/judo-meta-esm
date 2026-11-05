# `EclipseRuntimePlugin.java`

Bundle activator of the designer runtime plug-in. Extends `AbstractUIPlugin`;
holds the singleton returned by `getDefault()`.

Exports constant `PLUGIN_ID = "hu.blackbelt.judo.meta.esm.designer.eclipse.runtime"`,
statics `getDefault()`, `getWorkspace()`, `getShell()`, `getResourceString(String)`,
`log(String)`, `log(Exception)`, `getJudoApplicationBackendLaunchStateTracker()`,
`getBuildApplicationLaunchStateTracker()`, and instance `getResourceBundle()`.

Lifecycle contract: `start(BundleContext)` assigns the singleton BEFORE calling
`super.start`, registers `JudoProjectCheckListener` as a workspace resource-change
listener, and registers `JudoApplicationBackendLaunchStateTracker` plus
`JudoBuildApplicationLaunchStateTracker` as `DebugPlugin` launch listeners.
`stop(BundleContext)` removes exactly those three. Every static accessor
dereferences the singleton, so calling one before `start` or after `stop` yields
a `NullPointerException`.

Image registry: `initializeImageRegistry(ImageRegistry)` binds keys
`JUDO_PLATFOM_CONSOLE_IMG` (`icons/judo-icon16.png`), `JUDO_PLATFOM_START_IMG`
(`icons/icons8-play-16.png`), `JUDO_PLATFOM_STARTING_IMG`
(`icons/icons8-trading-16.png`), `JUDO_PLATFOM_STOP_IMG`
(`icons/icons8-stop-16.png`). A missing icon is silently skipped — registration
goes through `ResourceLocator.imageDescriptorFromBundle(...).ifPresent`, so
lookups may return null. Constant names carry the misspelling `PLATFOM`;
keep it verbatim.

Resource bundle: `getResourceBundle()` re-resolves `PropertyResourceBundle`
"resources" on every call and returns null when missing;
`getResourceString(key)` then falls back to returning the key itself rather
than throwing.

Both `log` overloads write `IStatus.ERROR` `Status` entries under `PLUGIN_ID`;
the `Exception` overload logs the full stack trace rendered through a
`StringWriter`.
