package pt.up.fe.els2024.frontend.nodes;

import java.util.List;

public record TargetNode(String path, List<String> extensions, String id) implements Node { }
