# Host a generated processor

Java 21 and Maven. No sign-in or model-service calls for the shipped processor. From the repository root:

```sh
mvn -pl compiler/embedding-host -am clean package
mvn -pl compiler/embedding-host exec:java -Dexec.mainClass=com.acme.embedding.EmbeddingMain
```

The application prints one business line: `Processed DEMO`. The host owns `init`, `start`, the input event, `stop` and `tearDown`; this example verifies each node callback exactly once and in that order. Its `finally` blocks release lifecycle resources after a successfully initialised processor. It does not define recovery from an initialisation failure.

[EmbeddingMain](src/main/java/com/acme/embedding/EmbeddingMain.java) contains the marked recipe; [LifecycleNode](src/main/java/com/acme/embedding/LifecycleNode.java) records the callbacks so the check can detect an omitted or repeated call. The generated Java and request stamp are checked in. Both a clean build and an unchanged second build reuse them. Changing the graph requires explicit generation (`-Pregen`), a compiler sign-in and potentially one generation; never edit generated Java by hand.
