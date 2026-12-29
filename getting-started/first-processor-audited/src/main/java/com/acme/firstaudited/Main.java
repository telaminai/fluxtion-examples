// docs:start first-audited-main
package com.acme.firstaudited;
import com.acme.firstaudited.generated.RiskProcessor;
import com.telamin.fluxtion.runtime.audit.EventLogManager;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
public class Main {
    public static void main(String[] args) throws IOException, NoSuchFieldException {
        Path log = Path.of(args.length == 0 ? "logs/first-processor.yaml" : args[0]);
        Files.createDirectories(log.toAbsolutePath().getParent());
        try (var writer = Files.newBufferedWriter(log, StandardCharsets.UTF_8)) {
            var processor = new RiskProcessor();
            EventLogManager audit = processor.getAuditorById(EventLogManager.NODE_NAME);
            // Install the sink before init, so the whole lifecycle is captured.
            audit.setLogSink(record -> {
                try { writer.append(record.asCharSequence()).append("\n---\n"); }
                catch (IOException e) { throw new UncheckedIOException(e); }
            });
            processor.init();
            try {
                processor.start();
                try {
                    processor.onEvent(new Tick(10));
                    processor.onEvent(new Trade(5));
                    processor.onEvent(new Trade(10));
                    processor.onEvent(new Tick(10));
                } finally { processor.stop(); }
            } finally { processor.tearDown(); }
        }
    }
}
// docs:end first-audited-main
