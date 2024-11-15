package pt.up.fe.els2024.semanticModel;

import pt.up.fe.els2024.frontend.ConfigJSONParser;
import pt.up.fe.els2024.frontend.ConfigLoader;
import pt.up.fe.els2024.frontend.ConfigParser;
import pt.up.fe.els2024.frontend.ConfigYAMLParser;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    // without options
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
    public ConfigBuilder addAction(String type, String resultId,Map<String,Object>params) {
        serializer.addAction(type, resultId,params);
        return this;
    }

    //with options, on a table
    public ConfigBuilder addAction(String type, String resultId, String tableId, String columnId, Map<?, ?> options) {
        if (!tables.containsKey(tableId)) {
            throw new IllegalArgumentException("Table with id '" + tableId + "' does not exist.");
        }
        Map<String, String> columns = tables.get(tableId);
        if (!columns.containsKey(columnId)) {
            if (!columns.containsValue(columnId))
                throw new IllegalArgumentException("Column with id '" + columnId + "' does not exist in table '" + tableId + "'.");
            serializer.addAction(type, resultId, tableId, columnId, options);
            return this;
        }
        serializer.addAction(type, resultId, tableId, columns.get(columnId), options);
        return this;
    }

    //with options, on multiple tables
    public ConfigBuilder addAction(String type, String resultId, List<String> tableIds, Map<?, ?> options) {
        List<String> ids = new ArrayList<>();
        for (String tableId : tableIds) {
            if (!tables.containsKey(tableId))
                throw new IllegalArgumentException("Table with id '" + tableId + "' does not exist.");
            else ids.add(tableId);

        }
        serializer.addAction(type, resultId, ids, options);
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

    // no parameters
    public Map<String, Object> build() throws IOException {
        return serializer.build("config", false );
    }

    // only show
    public Map<String, Object> build(boolean show) throws IOException {
        return serializer.build("config", show);
    }

    // show and save
    public Map<String, Object> build(String outfile, boolean show) throws IOException {
        return serializer.build(outfile, show);
    }

    public void run() throws IOException {
        Config configFile = configLoader.load(serializer.build(null, false), type);
        configFile.run();
    }
}