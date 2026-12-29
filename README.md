# Fluxtion examples

76 runnable entry points demonstrate event handlers, DataFlow operators, windows,
joins, feeds, audit and generated processors. Start with [getting-started](getting-started),
then use the [reference cookbook](reference). Consolidated examples retain named
cases; see [EXAMPLES.md](EXAMPLES.md) for the complete catalogue.

## Versions and prerequisites

Use JDK 21 and Maven 3.9+. The root POM pins BOM 1.1.0 (runtime/API 1.2.0,
compiler/builder 1.1.0) and Maven plugin 1.3.5. Child modules inherit these versions.
Dependencies resolve from Maven Central and Fluxtion's public Repsy repository.

The DSL examples intentionally retain `DataFlowBuilder.build()`: they construct
interpreted processors, rather than generated Java. Building their graph needs the
supported model service and sign-in. The four AOT modules ship generated Java and
request stamps: unchanged generation inputs reuse those sources without a generation
request. Executing a shipped AOT processor does not require sign-in.

```sh
mvn fluxtion:login
mvn clean package
mvn package
```

`package` runs output checks as well as compiling. A second unchanged build should
report reuse for the four AOT processors. Those modules compile graph definitions
first, scan into `target/fluxtion-staging`, compile the generated code, then promote
it into the source tree. Hosts that import generated classes compile afterwards.
Do not hand-edit generated Java or request stamps.

After changing an AOT graph definition, use the signed-in generation path:

```sh
mvn -pl compiler/aot-compiler -Pregen package
```

Generation is a service operation. `-DskipFluxtion` compiles the checked-in processors
without verifying generation inputs; it is not a substitute for regeneration after
a graph change. DSL tests still need graph construction even when AOT scan is skipped.

## Run an example

From the repository root, after building and signing in:

```sh
mvn -pl getting-started exec:java -Dexec.mainClass=com.telamin.fluxtion.example.HelloFluxtion
mvn -pl getting-started exec:java -Dexec.mainClass=com.telamin.fluxtion.example.HelloFluxtion -Dexec.args=map
mvn -pl getting-started exec:java -Dexec.mainClass=com.telamin.fluxtion.example.HelloFluxtion -Dexec.args=subscribe
```

You can also run each `main` from your IDE using its module classpath. Versions are
owned by Maven; these files no longer contain separate JBang dependency pins.

## Modules

| Module | Demonstrates |
| --- | --- |
| [getting-started](getting-started) | Hello, running totals, timed averages, lifecycle, finite loopback HTTP and multi-feed joins |
| [reference](reference) | Individual operators, joins, callbacks, triggers and named window cases |
| [file-feed-sink-demo](sample-apps/file-feed-sink-demo) | Finite input, uppercase/tutorial/read-only cases and owned sink shutdown |
| [junit-testing-demo](sample-apps/junit-testing-demo) | Eight tests with mock services and output assertions |
| [log-config-demo](sample-apps/log-config-demo) | Two events through JUL/Log4j2 and packaged YAML configuration |
| [state-checkpoint-demo](sample-apps/state-checkpoint-demo) | Append-only input and a persisted line checkpoint; not crash-atomic processing |
| [aot-compiler](compiler/aot-compiler/fluxtion_aot_example.md) | Generated price ladder and optional JMH sampling |
| [replay-events](compiler/replay-events) | Capture/replay with the same synthetic timestamps and P&L values |
| [audit-logging-demo](compiler/audit-logging-demo) | Closed failed-event audit records and retention in the host listener |
| [auditor-monitoring-demo](compiler/auditor-monitoring-demo) | Object/Event callbacks, cycle counters and node metrics |

The examples use finite inputs and synthetic clocks where time is part of the
lesson. JMH reports measurements for your machine, not a release performance promise.
`parallelExecution` in the fork/join example is deliberately shown with its 1.2.0
FLX-1048 diagnostic: execution is sequential in this release.

## Learn more

- [Fluxtion](https://github.com/telaminai/fluxtion)
- [1.2.0 upgrade guide](https://github.com/telaminai/fluxtion/blob/main/docs/release-notes/upgrade-1.2.0.md)

Licensed GPL-3.0-only; see LICENSE.
