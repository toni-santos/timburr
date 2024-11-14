package pt.up.fe.els2024.ir;

import java.util.Map;

public record ActionConfig(String type, String result_id, Map<String, Object> params) { }
