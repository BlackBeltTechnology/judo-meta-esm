# `ConsoleApplicationLinkPatternMatchListenerDelegate.java`

Turns application URLs printed to Eclipse console into clickable hyperlinks.
Implements `IPatternMatchListenerDelegate` — `connect(TextConsole)` caches
console, `disconnect()` nulls it, `matchFound(PatternMatchEvent)` reads matched
text and adds an `IHyperlink` only when text starts with `http://`.

`linkActivated()` opens the URL in the external browser;
`PartInitException`/`MalformedURLException` are logged via
`EclipseRuntimePlugin.log`, never rethrown. `matchFound` wraps other failures
in `RuntimeException`, so `connect` must run first.