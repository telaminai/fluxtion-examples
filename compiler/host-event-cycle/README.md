# A host action inside an event cycle

Java 21 and Maven; the shipped generated processor runs without sign-in or model-service calls. From the repository root:

```sh
mvn -pl compiler/host-event-cycle -am clean package
mvn -pl compiler/host-event-cycle exec:java -Dexec.mainClass=com.acme.cycles.HostCycleMain
```

The main prints three traces and `edits retained: 2`. The audit-context strings passed to `runInEventCycle` are not dispatched as input events.

1. A successful action changes node state and queues an event. The action ends, `AfterEvent` runs, then the queued event runs in its own cycle.
2. A host action changes state, queues an event and throws. Its original exception reaches the caller. `AfterEvent` still runs, but work queued by either the action or that close is discarded; no failure hook runs. A subsequent event works. The earlier state change remains.
3. A node handler throws instead. Its failure hook runs; that failed event's `AfterEvent` does not. Its queued event is discarded and the next input works.

The exact traces are independently specified in [HostCycleTest](src/test/java/com/acme/cycles/HostCycleTest.java). [HostCycleMain](src/main/java/com/acme/cycles/HostCycleMain.java) is the marked recipe. The trace deliberately excludes initialisation/start and final stop/teardown callbacks. This demonstrates engine behaviour; deciding whether to continue after a failure is the application's responsibility.

Ordinary builds reuse the generated source and matching request stamp. A graph change requires explicit `-Pregen`, compiler sign-in and potentially one generation. Do not hand-edit generated Java.
