# A Spring XML graph on runtime 1.2.0

Java 21 and Maven. No sign-in or model-service call is needed for the shipped processor. From the repository root:

```sh
mvn -pl compiler/spring-xml-graph -am clean package
mvn -pl compiler/spring-xml-graph exec:java -Dexec.mainClass=com.acme.springdemo.SpringGraphMain
```

The output is `Hello DEMO`. [greeting.xml](src/main/resources/greeting.xml) creates three beans. [SpringGraph](src/main/java/com/acme/springdemo/SpringGraph.java) explicitly selects `prefix` and `greeting`; the reference in the latter preserves their wiring. `unselected` has its own handler but is not in the graph and produces no output. The test checks both named nodes, their shared reference, the omitted bean, and the exact output.

Spring is used while the graph is described, not by the generated runtime host. The context can close here because these beans own no live resources. The generated Java and matching request stamp ship together; clean and second builds reuse them. Changing the selected graph requires explicit generation (`-Pregen`), compiler sign-in and potentially one generation. Do not edit generated Java by hand.
