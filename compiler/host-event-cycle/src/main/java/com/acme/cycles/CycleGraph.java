package com.acme.cycles;
import com.telamin.fluxtion.builder.compile.config.*;
import com.telamin.fluxtion.builder.generation.config.EventProcessorConfig;
public class CycleGraph implements FluxtionGraphBuilder {
    @Override public void buildGraph(EventProcessorConfig cfg) { cfg.addNode(new CycleNode(), "work"); }
    @Override public void configureGeneration(FluxtionCompilerConfig cfg) {
        cfg.setPackageName("com.acme.cycles.generated"); cfg.setClassName("CycleProcessor");
    }
}
