package pt.up.fe.els2024.semanticModel;

import com.fasterxml.jackson.core.JsonProcessingException;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface ConfigSerializer {
    void addSource(String path, String... ids);
    void addTarget(String path, List<String> extensions, String id);
    void addTable(String id);
    void addColumnToTable(String tableId, String name, String columnId, String value, String defaultValue);
    //without options
    void addAction(String type, String resultId, String tableId, String column);
    //with options, one table
    void addAction(String type, String resultId, String tableId, String column, Map<?, ?> options);
    //with options, multiple tables
    void addAction(String type, String resultId, List<String> tableList, Map<?, ?> options);
    void addAction(String type, String resultId, Map<String,Object>params);
    void addOption(String option, String value);
    void addOption(String option, Map<String, Object> value);
    void addOption(String option);
    Map<String, Object> build(String outfile, boolean show) throws IOException;
    Map<String, Object> stringify() throws JsonProcessingException;
}