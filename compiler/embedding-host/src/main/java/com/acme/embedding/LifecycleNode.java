package com.acme.embedding;
import com.telamin.fluxtion.runtime.annotations.*;
import java.util.ArrayList;
import java.util.List;
public class LifecycleNode {
    private transient final List<String> calls = new ArrayList<>();
    private transient boolean started;
    @Initialise public void init() { calls.add("init"); }
    @Start public void start() { calls.add("start"); started = true; }
    @OnEventHandler public boolean onText(String text) {
        if (!started) throw new IllegalStateException("start the processor before sending events");
        calls.add("onEvent:" + text);
        System.out.println("Processed " + text);
        return true;
    }
    @Stop public void stop() { calls.add("stop"); started = false; }
    @TearDown public void tearDown() { calls.add("tearDown"); }
    public List<String> calls() { return List.copyOf(calls); }
}
