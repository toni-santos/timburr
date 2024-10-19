package pt.up.fe.els2024.frontend.nodes;

import java.util.List;

public record SourceNode(String path, List<String> ids) implements Node { }
