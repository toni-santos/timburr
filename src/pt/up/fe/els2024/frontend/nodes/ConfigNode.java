package pt.up.fe.els2024.frontend.nodes;

import java.util.List;

public record ConfigNode(List<SourceNode> sources, List<TargetNode> targets, List<ActionNode> actions, List<TableNode> tables, Object options) implements Node { }
