package pt.up.fe.els2024.frontend.nodes;

import java.util.List;
import java.util.Map;

public record ConfigNode(List<SourceNode> sources, List<TargetNode> targets, List<ActionNode> actions, List<TableNode> tables, List<Map<String, Boolean>> options) implements Node { }
