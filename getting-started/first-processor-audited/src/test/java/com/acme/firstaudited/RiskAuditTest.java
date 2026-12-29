// docs:start first-audited-test
package com.acme.firstaudited;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
class RiskAuditTest {
    @TempDir Path directory;
    @Test void theWrittenLogShowsWhichNodesRanAndTheirValues() throws Exception {
        Path log = directory.resolve("first-processor.yaml");
        var output = new ByteArrayOutputStream();
        PrintStream previous = System.out;
        try (var capture = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            try { Main.main(new String[]{log.toString()}); }
            finally { System.setOut(previous); }
        }
        assertTrue(Files.readString(log).endsWith("---\n"), "last record has a closing separator");
        List<Map<String, Object>> records = new ArrayList<>();
        try (var reader = Files.newBufferedReader(log, StandardCharsets.UTF_8)) {
            for (Object document : new Yaml(new SafeConstructor(new LoaderOptions())).loadAll(reader)) {
                if (document != null) records.add((Map<String, Object>) ((Map<?, ?>) document).get("eventLogRecord"));
            }
        }
        assertEquals(List.of("Init", "Start", "Tick[price=10.0]", "Trade[qty=5]", "Trade[qty=10]",
                "Tick[price=10.0]", "Stop", "TearDown"),
                records.stream().map(e -> e.get("eventToString")).toList(), "documented zero-based record indexes");
        var events = records.stream().filter(e -> List.of("Tick", "Trade").contains(e.get("event"))).toList();
        assertEquals(List.of("Tick[price=10.0]", "Trade[qty=5]", "Trade[qty=10]", "Tick[price=10.0]"),
                events.stream().map(e -> e.get("eventToString")).toList(), "four inputs, in consumption order");
        assertEquals(List.of("price", "risk"), nodes(events.get(0)), "tracing starts with the first input");
        assertEquals(10.0, number(events.get(0), "price", "lastPrice"));
        assertEquals(List.of("position", "risk"), nodes(events.get(1)), "no Alert on the first trade");
        assertEquals(5.0, number(events.get(1), "position", "position"));
        assertEquals(50.0, number(events.get(1), "risk", "value"));
        assertEquals(100.0, number(events.get(1), "risk", "limit"));
        assertEquals(List.of("position", "risk", "alert"), nodes(events.get(2)), "Alert runs on the second trade");
        assertEquals(15.0, number(events.get(2), "position", "position"));
        assertEquals(150.0, number(events.get(2), "risk", "value"));
        assertEquals(100.0, number(events.get(2), "risk", "limit"));
        assertEquals(150.0, number(events.get(2), "alert", "alert"));
        assertEquals("fire", values(events.get(2), "alert").get("method"));
        assertEquals("OnTrigger", values(events.get(2), "alert").get("annotation"));
        assertEquals(List.of("price"), nodes(events.get(3)), "no Risk on the unchanged last price");
        assertEquals(List.of("price", "risk", "position", "risk", "position", "risk",
                "alert 150.0", "price"), output.toString(StandardCharsets.UTF_8).lines().toList());
    }
    static List<Map<String, Map<String, Object>>> entries(Map<String, Object> event) {
        return (List<Map<String, Map<String, Object>>>) event.get("nodeLogs");
    }
    static List<String> nodes(Map<String, Object> event) {
        return entries(event).stream().flatMap(e -> e.keySet().stream()).toList();
    }
    static Map<String, Object> values(Map<String, Object> event, String node) {
        return entries(event).stream().filter(e -> e.containsKey(node)).findFirst().orElseThrow().get(node);
    }
    static double number(Map<String, Object> event, String node, String key) {
        return ((Number) values(event, node).get(key)).doubleValue();
    }
}
// docs:end first-audited-test
