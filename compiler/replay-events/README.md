# Event capture and replay

`GeneraEventLogMain` captures two P&L updates with an injected synthetic clock, then
replays them through a fresh `GlobalPnlProcessor`. `YamlReplayRecordWriter` records
`PnlUpdate` events and timestamps; `YamlReplayRunner` restores those times before
replaying. The UTC output is identical in both runs:

```text
CAPTURE RUN:
time,globalPnl
00:00:00.000,200
00:00:00.250,255
REPLAY RUN:
time,globalPnl
00:00:00.000,200
00:00:00.250,255
```

The graph has three DEMO books and a global sum. Capture uses clock values 0 and
250, not sleeps. `ReplayExampleTest` checks every nonblank output line.

Use the [root AOT build instructions](../../README.md). From the repository root:

```sh
mvn -pl compiler/replay-events exec:java -Dexec.mainClass=com.telamin.fluxtion.example.compile.replay.replay.GeneraEventLogMain
```

The builder is `GlobalPnlAOTGraphBuilder`; its generation-only main has been merged
into Maven's scan. The unrelated duplicate pricing main has been removed.

Replay is reproducible here because initial state, event order, code, inputs and
clock values are controlled. AOT alone does not guarantee identical external
services, files, randomness or configuration. Capture those dependencies or replace
them with controlled fixtures before making the same claim for another application.
