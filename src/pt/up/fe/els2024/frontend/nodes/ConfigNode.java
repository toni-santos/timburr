package pt.up.fe.els2024.frontend.nodes;

import java.util.List;

public record ConfigNode(List<SourceNode> sources, List<ActionNode> actions, Object options) { }
