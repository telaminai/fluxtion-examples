# State checkpoint demo

This finite example numbers lines from an unchanged, append-only input file. A
user-managed checkpoint filters previously processed line numbers; accepted lines
print as `EVENT: LineEvent[...]` before their number is persisted. Fluxtion operators
and user nodes can both hold state. The graph is not stateless.

Use JDK 21 and the [root build/sign-in instructions](../../README.md). From this
module directory, prepare a newline-terminated input before running:

```sh
mkdir -p data
printf 'DEMO first\nDEMO second\n' > data/input.txt
mvn package
java --add-opens=java.base/jdk.internal.misc=ALL-UNNAMED -jar target/state-checkpoint-demo-1.0-SNAPSHOT-jar-with-dependencies.jar data/input.txt data/checkpoint.txt
```

The first run prints lines 1 and 2. Running again prints neither. Append a complete
third line and run again: only line 3 prints. The program waits for all input lines
(including skipped ones), closes the connector, then tears down the graph. It does
not generate input or tail the file indefinitely. Do not edit input during a run.

The optional arguments are input and checkpoint paths. The older start/stop helper
scripts remain available; background mode now starts a finite process. Removing the
checkpoint deliberately replays from line 1.

This is not an exactly-once or crash-recovery protocol. Output and checkpoint are
separate effects: a crash between them can duplicate output. The checkpoint does not
identify the input file or restore arbitrary graph state. Replacing/truncating the
input requires an explicit checkpoint reset; corrupt checkpoints are refused. A
production application needs durable identity and transaction/replay policy appropriate
to its effects.

`StateCheckpointDemoTest` checks replay/append behaviour and malformed checkpoints.
