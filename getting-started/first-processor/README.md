# A first processor of your own

Copy this entire folder into an empty folder. It is a standalone Maven project with no parent POM. Install Java 21 and Maven; then, inside the copied folder:

```sh
mvn clean package
mvn exec:java -Dexec.mainClass=com.acme.first.Main
```

One test passes. The main prints `price`, `risk`, `position`, `risk`, `position`, `risk`, `alert 150.0`, `price`, each on its own line. The inputs are price 10, trade 5, trade 10, then price 10 again. Position accumulates to 15. Risk is 150.0, above the limit 100. The unchanged final price runs no downstream calculation.

`Tick` and `Trade` are events; `Price`, `Position`, `Risk` and `Alert` are the four nodes. `Graph` declares their references/names. `Main` owns the lifecycle. `RiskTest` checks the output. These complete files are under `src/main/java/com/acme/first` and `src/test/java/com/acme/first`. `@OnEventHandler` accepts an input event; `@OnTrigger` recalculates after a parent propagates. In this graph, a handler or trigger returning `true` permits propagation to its dependent nodes; `false` stops that branch. References declare dependencies. `@AssignToField` names constructor fields for generation; `transient` marks state accumulated from runtime events rather than configured graph values. Unlike the longer home-page example, this first graph has no cleanup trace or extra DSL branch.

Generated `RiskProcessor.java` and its request stamp are included: the first and repeated unchanged build need **zero hosted generation calls and no sign-in**. Maven may download public dependencies into a fresh cache. Generated files are longer than the authored files; inspect `handleEvent(Tick)` and `handleEvent(Trade)`, but do not edit them. This code is [GPL-3.0-only](https://github.com/telaminai/fluxtion-examples/blob/main/LICENSE), as is the examples repository.

## Change it and build again

Change `Risk.limit` from `100` to `200`. The expected risk remains 150.0 but it no longer raises an alert: remove only `"alert 150.0",` from `RiskTest`'s expected list. This changes the graph's initial state, so regenerate explicitly:

```sh
mvn fluxtion:login
mvn -Dregenerate=true -DskipTests package
mvn clean package
mvn exec:java -Dexec.mainClass=com.acme.first.Main
```

Sign-in prints a code and browser address; open that address and approve it using your own account. The first package requests **one source generation** and writes Java after that build's compile phase. **Two package builds** are needed here: the second compiles the new Java and runs the changed assertion without another generation. Do not run the first package's stale classes/jar. Never enable regeneration on every build. Login and generation use the hosted service and its allowance; the shipped demonstration and checks do not. A method-body-only edit can reuse the same graph, but still needs its output tests.
