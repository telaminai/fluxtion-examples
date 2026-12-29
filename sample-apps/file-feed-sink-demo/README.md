# File feed and sink

Read an unchanged, newline-terminated input once, then stop. The host waits for the
observed line count, joins the connector, closes its output sink and tears down the
graph. Input and output must be different files (including symlink aliases).

Use the [root build and sign-in instructions](../../README.md). This module retains
interpreted graph construction; the shaded jar still needs graph-service access to
construct its graph. From this module directory:

```sh
mvn package
java --add-opens=java.base/jdk.internal.misc=ALL-UNNAMED -jar target/file-feed-sink-demo-1.0-SNAPSHOT-jar-with-dependencies.jar data/input.txt data/output.txt uppercase
```

Arguments are input path, output path, and case:

- `uppercase` (default): print each input, uppercase it, append it to the output.
- `tutorial`: the same transformation retained from Tutorial Part 5, checked separately.
- `read-only`: the former runner-only example; print input without creating an output.

The sample's three lines produce `HELLO WORLD`, `FLUXTION IS COOL` and `END TO END DEMO`.
Output is append-only: rerunning appends another copy. Do not modify the input during
this finite run. A partial final line is refused. The existing start/stop scripts
remain available, but background mode now runs a finite process rather than tailing
new input forever.

`FileFeedSinkDemoTest` checks each named case and refusal of partial/aliased input.
