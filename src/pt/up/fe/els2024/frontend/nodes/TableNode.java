package pt.up.fe.els2024.frontend.nodes;

import java.util.List;

public record TableNode(String id, List<ColumnNode> columns) implements Node { }
