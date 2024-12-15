package pt.up.fe.els2024.semanticModel;

import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import  java.io.FileWriter;
import java.util.*;

public class YamlConfigSerializer implements ConfigSerializer {
    private final Map<String, Object> config = new LinkedHashMap<>();
    private final Yaml yaml = new Yaml();

    @Override
    public void addSource(String path, String... ids) {
        getList("sources").add(createSource(path, ids));
    }

    @Override
    public void addTarget(String path, List<String> extensions, String id) {
        getList("targets").add(createTarget(path, extensions, id));
    }

    @Override
    public void addTable(String id) {
        getList("tables").add(createTable(id));
    }

    @Override
    public void addColumnToTable(String tableId, String name, String columnId, String value, String defaultValue) {
        List<Map<String, Object>> columns = getColumns(tableId);
        if (columns != null) {
            columns.add(createColumn(name, columnId, value, defaultValue));
        }
    }

    // without options
    @Override
    public void addAction(String type, String resultId, String tableId, String column) {
        getList("actions").add(createAction(type, resultId, tableId, column));
    }

    // with options, one table
    @Override
    public void addAction(String type, String resultId, String tableId, String column,  Map<?, ?> options) {
        getList("actions").add(createAction(type, resultId, tableId, column, options));
    }

    // with options, multiple tables
    @Override
    public void addAction(String type, String resultId, List<String> tableList, Map<?, ?> options) {
        getList("actions").add(createAction(type, resultId, tableList, options));
    }

    @Override
    public void addAction(String type, String resultId, Map<String, Object> params) {
        getList("actions").add(createAction(type, resultId, params));

    }

    @Override
    public void addOption(String option) {
        getList("options").add(createOption(option));
    }

    @Override
    public void addOption(String option, String value) {
        getList("options").add(createOption(option, value));
    }

    @Override
    public void addOption(String option, Map<String, Object> value) {
        getList("options").add(createOption(option, value));
    }

    @Override
    public Map<String, Object> build(String outfile, boolean show) throws IOException {
        if(outfile != null) {
            FileWriter writer = new FileWriter("%s.yaml".formatted(outfile));
            yaml.dump(config, writer);
        }
        if (show) System.out.println(yaml.dump(config));
        return config;
    }

    @Override
    public Map<String, Object> stringify() {
        return config;
    }

    // go to the map and if a key exists, get the value
    private List<Map<String, Object>> getList(String key) {
        return (List<Map<String, Object>>) config.computeIfAbsent(key, k -> new ArrayList<>());
    }

    // get the columns from a specific table
    private List<Map<String, Object>> getColumns(String tableId) {
        return getTable(tableId) == null ? null : (List<Map<String, Object>>) getTable(tableId).get("columns");
    }

    // check the tables key in the config, and get the specific table
    private Map<String, Object> getTable(String tableId) {
        return getList("tables").stream()
                .filter(table -> tableId.equals(table.get("id")))
                .findFirst()
                .orElse(null);
    }

    private Map<String, Object> createSource(String path, String... ids) {
        return Map.of("path", path, "ids", List.of(ids));
    }

    private Map<String, Object> createTarget(String path, List<String> extensions, String id) {
        return Map.of("path", path, "extensions", extensions, "id", id);
    }

    private Map<String, Object> createTable(String id) {
        return Map.of("id", id, "columns", new ArrayList<Map<String, Object>>());
    }

    private Map<String, Object> createOption(String option) {
        return Map.of(option, true);
    }

    private Map<String, Object> createOption(String option, String value) {
        return Map.of(option, value);
    }

    private Map<String, Object> createOption(String option, Map<String, Object> value) {
        return Map.of(option, value);
    }

    private Map<String, Object> createColumn(String name, String columnId, String value, String defaultValue) {
        return Map.of("name", name, "id", columnId, "value", value, "default_", defaultValue);
    }

    // without options
    private Map<String, Object> createAction(String type, String resultId, String tableId, String column) {
        return Map.of("type", type, "result_id", resultId, "params", Map.of("table_id", tableId, "column", column));
    }

    private Map<String, Object> createAction(String type, String resultId, Map<String,Object>params) {
        return Map.of("type", type, "result_id", resultId, "params", params);
    }
    // with options, one table
    private Map<String, Object> createAction(String type, String resultId, String tableId, String column, Map<?, ?> options) {
        return Map.of("type", type, "result_id", resultId, "params", Map.of("table_id", tableId, "column", column, "options", options));
    }

    // with options, multiple tables
    private Map<String, Object> createAction(String type, String resultId, List<String> tableList, Map<?, ?> options) {
        return Map.of("type", type, "result_id", resultId, "params", Map.of("tableList", tableList, "options", options));
    }
}