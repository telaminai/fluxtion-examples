package com.acme.embedding;
import org.junit.jupiter.api.Test;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class EmbeddingTest {
    @Test void hostCallsEachLifecycleOnceInOrderAndProducesOneLine() throws Exception {
        var original = System.out;
        var bytes = new ByteArrayOutputStream();
        List<String> calls;
        try (var output = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(output); calls = EmbeddingMain.run();
        } finally { System.setOut(original); }
        assertEquals(List.of("init", "start", "onEvent:DEMO", "stop", "tearDown"), calls);
        assertEquals(List.of("Processed DEMO"), bytes.toString(StandardCharsets.UTF_8).lines().toList());
    }
}
