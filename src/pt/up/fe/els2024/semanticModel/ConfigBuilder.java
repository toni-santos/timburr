package pt.up.fe.els2024.semanticModel;

import com.fasterxml.jackson.core.JsonProcessingException;
import pt.up.fe.els2024.frontend.ConfigJSONParser;
import pt.up.fe.els2024.frontend.ConfigLoader;
import pt.up.fe.els2024.frontend.ConfigParser;
import pt.up.fe.els2024.frontend.ConfigYAMLParser;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ConfigBuilder {
    private ConfigSerializer serializer;
    private String type;
    private ConfigLoader configLoader = new ConfigLoader(frontendMappings());

    private Map<String, Map<String, String>> tables = new HashMap<>();

    static public Map<String, ConfigParser> frontendMappings() {
        return Map.of("json", new ConfigJSONParser(), "yaml", new ConfigYAMLParser());
    }

    public static ConfigBuilder exportAs(String type) {
        ConfigBuilder builder = new ConfigBuilder();
        builder.type = type.toLowerCase();
        builder.serializer = createSerializer(type);
        return builder;
    }

    private static ConfigSerializer createSerializer(String type) {
        return "yaml".equalsIgnoreCase(type) ? new YamlConfigSerializer() : new JsonConfigSerializer();
    }

    public ConfigBuilder addSource(String path, String... ids) {
        serializer.addSource(path, ids);
        return this;
    }

    public ConfigBuilder addTarget(String path, List<String> extensions, String id) {
        serializer.addTarget(path, extensions, id);
        return this;
    }

    public ConfigBuilder addTable(String id) {
        if (!tables.containsKey(id)) {
            tables.put(id, new HashMap<>());
            serializer.addTable(id);
        }
        return this;
    }

    public ConfigBuilder addColumnToTable(String tableId, String name, String columnId, String value, String defaultValue) {
        if (!tables.containsKey(tableId)) {
            throw new IllegalArgumentException("Table with id '" + tableId + "' does not exist.");
        }
        Map<String, String> columns = tables.get(tableId);
        columns.put(columnId, name);
        serializer.addColumnToTable(tableId, name, columnId, value, defaultValue);
        return this;
    }

    // ORIGINAL ACTIONS: serve as basis for the fluid API

    public ConfigBuilder addAction(String type, String resultId, String tableId, String columnId) {
        if (!tables.containsKey(tableId)) {
            throw new IllegalArgumentException("Table with id '" + tableId + "' does not exist.");
        }
        Map<String, String> columns = tables.get(tableId);
        if (!columns.containsKey(columnId)) {
            if (!columns.containsValue(columnId))
                throw new IllegalArgumentException("Column with id '" + columnId + "' does not exist in table '" + tableId + "'.");
            serializer.addAction(type, resultId, tableId, columnId);
            return this;
        }
        serializer.addAction(type, resultId, tableId, columns.get(columnId));
        return this;
    }

    public ConfigBuilder addAction(String type, String resultId, Map<String, Object> params) {
        serializer.addAction(type, resultId, params);
        return this;
    }

    public ConfigBuilder addAction(String type, String resultId, String tableId, String columnId, Map<?, ?> options) {
        Map<String, String> columns = tables.get(tableId);
        if (columns == null || !columns.containsKey(columnId)) {
            serializer.addAction(type, resultId, tableId, columnId, options);
            return this;
        }
        serializer.addAction(type, resultId, tableId, columns.get(columnId), options);
        return this;
    }

    public ConfigBuilder addAction(String type, String resultId, List<String> tableIds, Map<?, ?> options) {
        serializer.addAction(type, resultId, tableIds, options);
        return this;
    }

    // FLUID API: Wraps the original methods

    public ConfigBuilder read(String resultId) {
        return addAction("read", resultId, Map.of());
    }

    public ConfigBuilder filter(String resultId, String tableId, List<?> keep, boolean reverse) {
        return addAction("filter", resultId, Map.of("table", tableId, "keep", keep, "reverse", reverse));
    }

    public ConfigBuilder at(String resultId, String tableId, int x, int y) {
        return addAction("at", resultId, Map.of("table", tableId, "x", x, "y", y));
    }

    public ConfigBuilder max(String resultId, String tableId, String columnId, boolean saveRow) {
        return addAction("max", resultId, tableId, columnId, Map.of("saveRow", saveRow));
    }

    public ConfigBuilder select(String resultId, String tableId, List<String> columns) {
        return addAction("select", resultId, Map.of("table", tableId, "columns", columns));
    }

    public ConfigBuilder drop(String resultId, String tableId, String columnId, Map<String, Object> options) {
        return addAction("drop", resultId, tableId, columnId, options);
    }

    public ConfigBuilder join(String resultId, List<String> tableIds, Map<String, Object> options) {
        return addAction("join", resultId, tableIds, options);
    }

    public ConfigBuilder suffixColumns(String resultId, String tableId, List<String> columns, String suffix) {
        return addAction("rename", resultId, Map.of("table_id", tableId, "columns", columns, "name", suffix, "type", "suffix"));
    }

    public ConfigBuilder prefixColumns(String resultId, String tableId, List<String> columns, String prefix) {
        return addAction("rename", resultId, Map.of("table_id", tableId, "columns", columns, "name", prefix, "type", "prefix"));
    }

    public ConfigBuilder getTopX(String resultId, String tableId, String column, Integer amount, List<String> keepColumns, Boolean reverse) {
        return addAction("topx", resultId, Map.of("table_id", tableId, "column", column, "amount", amount, "keep", keepColumns, "reverse", reverse));
    }

    public ConfigBuilder computeAverage(String resultId, String tableId) {
        return addAction("compute", resultId, Map.of("table_id", tableId, "types", List.of("average")));
    }

    public ConfigBuilder computeSum(String resultId, String tableId) {
        return addAction("compute", resultId, Map.of("table_id", tableId, "types", List.of("sum")));
    }

    public ConfigBuilder compute(String resultId, String tableId, List<String> types) {
        return addAction("compute", resultId, Map.of("table_id", tableId, "types", types));
    }


    public ConfigBuilder subConfig(Function<Void, Map<String, Object>> config) {
        Map<String, Object> subConfig = config.apply(null);
        serializer.addOption("subConfig", subConfig);
        return this;
    }

    public ConfigBuilder keepFileCol() {
        serializer.addOption("keepFileCol");
        return this;
    }

    public ConfigBuilder convertFileToFolder() {
        serializer.addOption("convertFileToFolder");
        return this;
    }

    public ConfigBuilder sourceBasis(String basis) {
        serializer.addOption("sourceBasis", basis);
        return this;
    }

    // Build methods

    public Map<String, Object> build() throws IOException {
        return serializer.build("config", false);
    }

    public Map<String, Object> build(boolean show) throws IOException {
        return serializer.build("config", show);
    }

    public Map<String, Object> build(String outfile, boolean show) throws IOException {
        return serializer.build(outfile, show);
    }

    public Map<String, Object> stringify() throws JsonProcessingException {
        return serializer.stringify();
    }

    public void run() throws IOException {
        Config configFile = configLoader.load(serializer.build(null, false), type);
        configFile.run();
    }
}