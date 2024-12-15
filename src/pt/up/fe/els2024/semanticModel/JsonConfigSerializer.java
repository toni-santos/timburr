package pt.up.fe.els2024.semanticModel;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JsonConfigSerializer implements ConfigSerializer {
    private final Map<String, Object> config = new HashMap<>();

    @Override
    public void addSource(String path, String... ids) {
        List<Map<String, Object>> sources = getList("sources");
        sources.add(createSource(path, ids));
    }

    @Override
    public void addTarget(String path, List<String> extensions, String id) {
        List<Map<String, Object>> targets = getList("targets");
        targets.add(createTarget(path, extensions, id));
    }

    @Override
    public void addTable(String id) {
        List<Map<String, Object>> tables = getList("tables");
        tables.add(createTable(id));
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
        List<Map<String, Object>> actions = getList("actions");
        actions.add(createAction(type, resultId, tableId, column));
    }

    // with options, one table
    @Override
    public void addAction(String type, String resultId, String tableId, String column,  Map<?, ?> options) {
        List<Map<String, Object>> actions = getList("actions");
        actions.add(createAction(type, resultId,  tableId, column, options));
    }

    // with options, multiple tables
    @Override
    public void addAction(String type, String resultId, List<String> tableList, Map<?, ?> options) {
        List<Map<String, Object>> actions = getList("actions");
        actions.add(createAction(type, resultId, tableList, options));
    }

    @Override
    public void addAction(String type, String resultId, Map<String, Object> params) {
        List<Map<String, Object>> actions = getList("actions");
        actions.add(createAction(type, resultId, params));

    }

    @Override
    public void addOption(String option) {
        var options = getList("options");
        options.add(createOption(option));
    }

    @Override
    public void addOption(String option, String value) {
        var options = getList("options");
        options.add(createOption(option, value));
    }

    @Override
    public void addOption(String option, Map<String, Object> value) {
        var options = getList("options");
        options.add(createOption(option, value));
    }

    @Override
    public Map<String, Object> build(String outfile, boolean show) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        if (outfile != null)
            mapper.writerWithDefaultPrettyPrinter().writeValue(new File("%s.json".formatted(outfile)), config);
        if (show) System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(config));
        return config;
    }

    @Override
    public Map<String, Object> stringify() throws JsonProcessingException {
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
        Map<String, Object> source = new HashMap<>();
        source.put("path", path);
        source.put("ids", List.of(ids));
        return source;
    }

    private Map<String, Object> createTarget(String path, List<String> extensions, String id) {
        Map<String, Object> target = new HashMap<>();
        target.put("path", path);
        target.put("extensions", extensions);
        target.put("id", id);
        return target;
    }

    private Map<String, Object> createTable(String id) {
        Map<String, Object> table = new HashMap<>();
        table.put("id", id);
        table.put("columns", new ArrayList<Map<String, Object>>());
        return table;
    }

    private Map<String, Object> createColumn(String name, String columnId, String value, String defaultValue) {
        Map<String, Object> column = new HashMap<>();
        column.put("name", name);
        column.put("id", columnId);
        column.put("value", value);
        column.put("default_", defaultValue);
        return column;
    }

    // without options
    private Map<String, Object> createAction(String type, String resultId, String tableId, String column) {
        Map<String, Object> action = new HashMap<>();
        action.put("type", type);
        action.put("params", Map.of("table_id", tableId, "column", column));
        return action;
    }

    // with options, one table
    private Map<String, Object> createAction(String type, String resultId, String tableId, String column, Map<?, ?> options) {
        Map<String, Object> action = new HashMap<>();
        action.put("type", type);
        action.put("result_id", resultId);
        action.put("params", Map.of("table_id", tableId, "column", column, "options", options));
        return action;
    }

    // with options, multiple tables
    private Map<String, Object> createAction(String type, String resultId, List<String> tableList, Map<?, ?> options) {
        Map<String, Object> action = new HashMap<>();
        action.put("type", type);
        action.put("result_id", resultId);
        action.put("params", Map.of("tableList", tableList, "options", options));
        return action;
    }
    private Map<String, Object> createAction(String type, String resultId,Map<String,Object>params) {
        Map<String, Object> action = new HashMap<>();
        action.put("type", type);
        action.put("result_id", resultId);
        action.put("params", params);
        return action;
    }

    private Map<String, Object> createOption(String option) {
        Map<String, Object> option_map = new HashMap<>();
        option_map.put(option, true);
        return option_map;
    }

    private Map<String, Object> createOption(String option, String value) {
        Map<String, Object> option_map = new HashMap<>();
        option_map.put(option, value);
        return option_map;
    }

    private Map<String, Object> createOption(String option, Map<String, Object> value) {
        Map<String, Object> option_map = new HashMap<>();
        option_map.put(option, value);
        return option_map;
    }
}