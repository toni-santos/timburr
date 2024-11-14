package pt.up.fe.els2024.frontend.nodes;

import java.util.Map;

public record ActionNode(String type, String result_id, Map<String, Object> params) implements Node { }
