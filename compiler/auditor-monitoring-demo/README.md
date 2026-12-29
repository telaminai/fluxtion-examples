# Auditor monitoring

`MonitoringAuditor` tracks event cycles, node invocations and durations. A publisher
interface separates collection from the destination; the shipped `SimpleOtelPublisher`
logs locally. It is an illustration, not an OpenTelemetry network exporter.

Both `eventReceived(Object)` and `eventReceived(Event)` are implemented. The plain
`Trade` record needs the Object callback. `processingComplete()` records a duration
only when an event is active; it never times from an uninitialised timestamp.

The finite runner initialises `AuditorMonitoringProcessor`, sends three DEMO trades,
and tears down. Its five cycles include init and teardown. The three trade-node
invocations produce a final count of 3. `MonitoringDemoTest` checks these totals and
both callback overloads without asserting machine-dependent timing values.

Use the [root AOT build instructions](../../README.md). From the repository root:

```sh
mvn -pl compiler/auditor-monitoring-demo exec:java -Dexec.mainClass=com.telamin.fluxtion.example.sampleapps.auditmon.AuditorMonitoringDemoRunner
```

`AuditorMonitoringAOTGraphBuilder` is scanned by Maven; it no longer has a separate
generation-only main. Keep the generated processor and its request stamp together.
