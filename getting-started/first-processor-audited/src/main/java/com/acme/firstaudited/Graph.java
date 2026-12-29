// docs:start first-audited-graph
package com.acme.firstaudited;
import com.telamin.fluxtion.builder.compile.config.*;
import com.telamin.fluxtion.builder.generation.config.EventProcessorConfig;
import com.telamin.fluxtion.runtime.audit.EventLogControlEvent.LogLevel;
public class Graph implements FluxtionGraphBuilder {
    @Override public void buildGraph(EventProcessorConfig cfg) {
        Price p = new Price();
        Position q = new Position();
        Risk r = new Risk(p, q);
        Alert a = new Alert(r);
        cfg.addNode(p, "price");
        cfg.addNode(q, "position");
        cfg.addNode(r, "risk");
        cfg.addNode(a, "alert");
        cfg.addEventAudit(LogLevel.INFO, true, false);
    }
    @Override public void configureGeneration(FluxtionCompilerConfig cfg) {
        cfg.setPackageName("com.acme.firstaudited.generated"); cfg.setClassName("RiskProcessor");
    }
}
// docs:end first-audited-graph
