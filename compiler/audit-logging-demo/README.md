# Audit logging and failed events

The generated `AuditLoggingProcessor` enriches orders, checks notional risk and has
a deliberate `FAIL` handler. `AuditLoggingDemoRunner` initialises it, installs a
listener, sends two successful orders and one failing order, then tears it down.
The normal notional values are 21050 (accepted) and 1600500 (refused).

Runtime 1.2.0 closes a failed-event record with `failed: true` and the exception
class. The host listener copies the record immediately, before the runtime reuses
its buffers, and retains it for the catch block. Do not rely on
`getLastAuditLogRecord()` retaining a partial record after the cycle is cleared.
`AuditLoggingDemoTest` checks both risk decisions and the retained failed record.

Use the [root AOT build instructions](../../README.md). From the repository root:

```sh
mvn -pl compiler/audit-logging-demo exec:java -Dexec.mainClass=com.telamin.fluxtion.example.sampleapps.audit.AuditLoggingDemoRunner
```

`AuditLoggingAOTGraphBuilder` registers nodes and event audit with Maven's scan; its
old generation-only main is no longer a separate example. Generated sources and
request stamps are committed together and reused when inputs are unchanged.

Logging records node values; TRACE additionally records traversal. A listener owns
any retained copy. This demo allocates strings and log messages and makes no zero-GC
claim for that output path.
