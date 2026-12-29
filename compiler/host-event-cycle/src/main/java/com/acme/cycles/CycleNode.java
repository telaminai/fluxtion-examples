package com.acme.cycles;
import com.telamin.fluxtion.runtime.annotations.*;
import com.telamin.fluxtion.runtime.annotations.builder.Inject;
import com.telamin.fluxtion.runtime.callback.EventDispatcher;
import java.util.*;
public class CycleNode {
    @Inject public EventDispatcher dispatcher;
    private transient final List<String> trace = new ArrayList<>();
    private transient int edits;
    private transient boolean queueOnClose;
    public void edit(String label) { edits++; trace.add("edit:" + label); }
    public void note(String label) { trace.add(label); }
    public void clearTrace() { trace.clear(); }
    public List<String> trace() { return List.copyOf(trace); }
    public int edits() { return edits; }
    public void queueOnNextClose() { queueOnClose = true; }
    @OnEventHandler public boolean onText(String text) {
        trace.add("event:" + text);
        if (text.equals("node-failure")) {
            dispatcher.processAsNewEventCycle("discard-from-node");
            throw new IllegalStateException("node failed");
        }
        return true;
    }
    @AfterEvent public void afterEvent() {
        trace.add("afterEvent");
        if (queueOnClose) {
            queueOnClose = false;
            dispatcher.processAsNewEventCycle("discard-from-close");
        }
    }
    @AfterFailedEvent public void failed() { trace.add("afterFailedEvent"); }
}
