# Getting started

Use the [root build and sign-in instructions](../README.md). All examples retain
interpreted DataFlow construction and can run from the IDE after graph-service sign-in.

| Entry point | Case and expected behaviour |
| --- | --- |
| [HelloFluxtion](src/main/java/com/telamin/fluxtion/example/HelloFluxtion.java) | Default uppercase; `map` lowercase; `subscribe` unchanged strings |
| [TutorialPart1](src/main/java/com/telamin/fluxtion/example/tutorial/TutorialPart1.java) | Per-symbol running quantity; zero quantities filtered |
| [TutorialPart2](src/main/java/com/telamin/fluxtion/example/tutorial/TutorialPart2.java) | Default threshold alerts; `average` retains the grouped speed-window lesson |
| [TutorialPart3](src/main/java/com/telamin/fluxtion/example/tutorial/TutorialPart3.java) | Lifecycle and a stateful average; a negative sample is filtered |
| [TutorialPart4](src/main/java/com/telamin/fluxtion/example/tutorial/TutorialPart4.java) | Binds loopback on an ephemeral port, processes five samples, checks health/metrics, then closes |
| [MultiFeedJoinExample](src/main/java/com/telamin/fluxtion/example/frontpage/multijoin/MultiFeedJoinExample.java) | Synthetic clock, one alarm raised and cleared after the hot samples expire |

The former standalone window/trigger snippets are named cases of
[SlidingWindowSample](../reference/src/main/java/com/telamin/fluxtion/example/reference/windowing/SlidingWindowSample.java)
(`average`) and [TumblingTriggerSample](../reference/src/main/java/com/telamin/fluxtion/example/reference/windowing/TumblingTriggerSample.java)
(`sum`). Tutorial Part 5 is the `tutorial` case of [FileFeedSinkDemo](../sample-apps/file-feed-sink-demo).
The former subscribe snippet is the `front-page` case of
[SubscribeToNodeSample](../reference/src/main/java/com/telamin/fluxtion/example/reference/node/SubscribeToNodeSample.java).
Each case has its own output check.

The HTTP example's optional first argument selects a port; the default `0` lets the
OS choose an unused loopback port. It is a finite embedding demonstration, not a
long-running server. It does not contact an external HTTP endpoint.
