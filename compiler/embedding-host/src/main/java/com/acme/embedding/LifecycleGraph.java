package com.acme.embedding;
import com.telamin.fluxtion.builder.compile.config.*;
import com.telamin.fluxtion.builder.generation.config.EventProcessorConfig;
public class LifecycleGraph implements FluxtionGraphBuilder {
    @Override public void buildGraph(EventProcessorConfig cfg) { cfg.addNode(new LifecycleNode(), "application"); }
    @Override public void configureGeneration(FluxtionCompilerConfig cfg) {
        cfg.setPackageName("com.acme.embedding.generated"); cfg.setClassName("LifecycleProcessor");
    }
}
