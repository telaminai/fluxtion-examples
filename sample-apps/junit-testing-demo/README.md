# Testing a DataFlow with JUnit

`OrderProcessorTest` constructs the real order-processing graph and registers
Mockito payment and inventory services. Events execute synchronously; assertions
check completed business effects without sleeps. Eight cases cover success,
insufficient stock, declined payment, multiple orders, event delivery, service
state changes, a feed and a summary sink.

Use the [root build/sign-in instructions](../../README.md), then explicitly opt in from this module (eight model-building calls per complete run):

```sh
mvn -Pcheck-interpreted test
mvn -Pcheck-interpreted test -Dtest=OrderProcessorTest
```

`DataFlowBuilder.build()` has already initialised the graph. A separate public
`OrderCounter` node captures counts without capturing the JUnit instance inside a
lambda. Service mocks implement interfaces, so the test selects Mockito's subclass
mock maker and does not require JVM self-attachment.

Graph construction is interpreted and uses the compiler's model service when run
with the public dependencies. Service calls are mocks; no payment or inventory
endpoint is contacted by these tests.
