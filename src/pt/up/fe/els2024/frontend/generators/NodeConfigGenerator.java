package pt.up.fe.els2024.frontend.generators;

import pt.up.fe.els2024.frontend.nodes.ConfigNode;
import pt.up.fe.els2024.semanticModel.Config;

public class NodeConfigGenerator implements ConfigGenerator {
    private final ConfigNode n;

    public NodeConfigGenerator(ConfigNode nodeTree) {
        this.n = nodeTree;
    }

    public Config visit() {
        return null;
    }

    public Config getConfig() {
        return visit();
    }
}
