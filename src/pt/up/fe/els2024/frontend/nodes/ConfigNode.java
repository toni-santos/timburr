package pt.up.fe.els2024.frontend.nodes;

import pt.up.fe.els2024.ir.Options;

import java.util.List;
import java.util.Map;

public record ConfigNode(List<SourceNode> sources, List<TargetNode> targets, List<ActionNode> actions, List<TableNode> tables, Map<String, Boolean> options) implements Node { }
