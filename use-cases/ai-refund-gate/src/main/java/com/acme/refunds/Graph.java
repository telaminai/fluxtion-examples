package com.acme.refunds;

import com.telamin.fluxtion.builder.compile.config.FluxtionCompilerConfig;
import com.telamin.fluxtion.builder.compile.config.FluxtionGraphBuilder;
import com.telamin.fluxtion.builder.generation.config.EventProcessorConfig;
import com.telamin.fluxtion.runtime.audit.EventLogControlEvent.LogLevel;

public class Graph implements FluxtionGraphBuilder {
    @Override public void buildGraph(EventProcessorConfig cfg) {
        // GBP pence: <= £100 automatic, <= £1,000 requires a person, above refused.
        var gate = new RefundGate(10_000L, 100_000L);
        var approvals = new Approvals(gate);
        var outcome = new Outcome(approvals);
        cfg.addNode(gate, "refundGate");
        cfg.addNode(approvals, "approvalDesk");
        cfg.addNode(outcome, "outcome");
        cfg.addEventAudit(LogLevel.INFO, true);
    }
    @Override public void configureGeneration(FluxtionCompilerConfig cfg) {
        cfg.setPackageName("com.acme.refunds.generated");
        cfg.setClassName("RefundProcessor");
    }
}
