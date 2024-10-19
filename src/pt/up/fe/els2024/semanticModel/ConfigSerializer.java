package pt.up.fe.els2024.semanticModel;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface ConfigSerializer {
    void addSource(String path, String... ids);
    void addTarget(String path, List<String> extensions, String id);
    void addTable(String id);
    void addColumnToTable(String tableId, String name, String columnId, String value, String defaultValue);
    void addAction(String type, String tableId, String column);
    void addOption(String key, Object value);
    Map<String, Object> build(boolean show) throws IOException;
}