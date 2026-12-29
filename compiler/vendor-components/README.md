# Consume a component from a supplier jar

Java 21 and Maven. These are two real, local Maven modules, not coordinates for an external product: `com.acme.examples:greeting-component` and the separate application that depends on it. Their code is under this repository's GPL-3.0 licence; [the repository licence](../../LICENSE) applies. The component's public API is one no-argument node and one String handler. It prints a greeting; it makes no service or network calls.

No sign-in or model-service allowance is needed for the checked-in generated application. From the repository root, build the supplier jar before the application consumes it:

```sh
mvn -f compiler/vendor-components/pom.xml clean package
java --add-opens java.base/jdk.internal.misc=ALL-UNNAMED -jar compiler/vendor-components/application/target/examples-component-application-1.0-SNAPSHOT-jar-with-dependencies.jar
```

The output is `Hello DEMO`. The supplier jar is `supplier/target/greeting-component-1.0-SNAPSHOT.jar`. The runnable application jar bundles its runtime dependency; it does not contact a compiler.

Now select the second supplier artifact version and rebuild both modules:

```sh
mvn -f compiler/vendor-components/pom.xml -Pcomponent-v2 clean package
java --add-opens java.base/jdk.internal.misc=ALL-UNNAMED -jar compiler/vendor-components/application/target/examples-component-application-1.0-SNAPSHOT-jar-with-dependencies.jar
```

The output is `Welcome DEMO`, and the supplier jar is now `greeting-component-2.0-SNAPSHOT.jar`. The profile selects `supplier/src/upgrade/java` and the Maven CI-friendly `revision` property; it never edits a source file. Both component versions have the same public shape. Their different method body changes the output without changing the processor's graph. Tests specify both expected outputs independently, keyed by the selected artifact version. Always use `clean` when switching versions so obsolete class files cannot masquerade as an upgrade.

Restore the first version with the first build command. The generated processor and its request stamp stay the same for this method-body-only change. A component or application change that alters the graph needs explicit regeneration (`-Pregen`), compiler sign-in and potentially one generation. Do not edit generated Java by hand. A production supplier/application upgrade also needs its own compatibility and licence checks; this example makes no blanket compatibility promise.
