package com.acme.refunds;

import java.nio.file.Files;
import java.nio.file.Path;

// docs:start example-ai-refund-gate
public class Main {
    public static void main(String[] args) throws Exception {
        Path input = Path.of(args.length == 0 ? "data/events.txt" : args[0]);
        Path out = Path.of("target/run");
        Files.createDirectories(out);
        try (var first = new Host()) {
            for (String line : Files.readAllLines(input)) first.accept(line);
            Files.write(out.resolve("recorded-events.txt"), first.recordedEvents);
            Files.write(out.resolve("decisions.txt"), first.decisions);
            Files.write(out.resolve("audit.yaml"), first.audit);
            Files.write(out.resolve("payment-requests.txt"), first.paymentRequests.stream().map(Object::toString).toList());
            Files.write(out.resolve("approval-requests.txt"), first.approvalRequests.stream().map(Object::toString).toList());
            first.decisions.forEach(System.out::println);
            try (var replay = new Host()) {
                for (String line : Files.readAllLines(out.resolve("recorded-events.txt"))) replay.accept(line);
                if (!first.decisions.equals(replay.decisions) || !first.paymentRequests.equals(replay.paymentRequests)
                        || !first.approvalRequests.equals(replay.approvalRequests))
                    throw new IllegalStateException("Replay decisions differ");
                Files.write(out.resolve("replayed-decisions.txt"), replay.decisions);
            }
        }
        System.out.println("Replay: same decisions and requested actions (no AI or payment calls)");
    }
}
// docs:end example-ai-refund-gate
