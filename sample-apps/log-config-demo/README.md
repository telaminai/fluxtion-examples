# Logging configuration

The finite runner reads a complete input file once, logs each line, waits for the
observed line count and closes the connector. It finishes with `All input logged;
stopped.` rather than relying on a sleep. Do not modify input during a run, and
terminate its last line with a newline.

Use the [root build and sign-in instructions](../../README.md). From this module:

```sh
mvn package
java --add-opens=java.base/jdk.internal.misc=ALL-UNNAMED -Djava.util.logging.manager=org.apache.logging.log4j.jul.LogManager -jar target/log-config-demo-1.0-SNAPSHOT-jar-with-dependencies.jar data/input.txt
```

`log4j2.yaml` is included in the jar as a resource. The root POM pins Log4j2 and
Jackson YAML versions. The JUL manager property routes Java Util Logging through
Log4j2. Change the YAML configuration to choose appenders and levels; changing
logging does not change the graph.

`LogConfigDemoRunnerTest` supplies two lines, captures their log messages, and checks
the completion message. The graph remains interpreted and needs graph-service
sign-in, including when launched from the shaded jar.
