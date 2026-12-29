# AOT price ladder

`FluxtionBuilder` defines one canonical `PriceLadderProcessor`. Maven scans that
builder; there is no separate generation-only main. Follow the [root build/sign-in
instructions](../../README.md) to regenerate after graph changes.

The checked-in generated processor runs without graph-service access. From the
repository root after `mvn package`:

```sh
mvn -pl compiler/aot-compiler exec:java -Dexec.mainClass=com.telamin.fluxtion.example.compile.aot.DemoPriceCalculatorMain
```

The runner sends fixed bid/ask ladders, applies a skew of 10 and keeps four levels.
`PriceExampleTest` checks the actual transformed prices and sizes, exported service
wiring and the canonical generated class.

`BenchmarkRunner` is optional JMH experimentation. `--histogram` selects sample-time
mode for `PriceLadderBenchmark.avgTime_BranchingProcessor`; subsequent arguments are
JMH options. One harness owns warmup and sampling. There is no separate timer-overhead
example pretending to measure processor work. The short test proves sampling runs
and emits percentiles; it establishes no performance or allocation budget.

Generated code and request stamps must stay together. An unchanged `mvn clean package`
and subsequent `mvn package` reuse the processor; `-Pregen` requests regeneration.
