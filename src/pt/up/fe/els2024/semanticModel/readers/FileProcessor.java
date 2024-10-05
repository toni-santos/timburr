package pt.up.fe.els2024.semanticModel.readers;

import pt.up.fe.els2024.frontend.RowProcessor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public interface FileProcessor {
    void processFiles();

    default List<String> formatHeader(List<String> rawHeader) {
        List<String> formattedHeader = new ArrayList<>();
        for (String colName : rawHeader) {
            String formattedName = colName.replace("_", " ").toLowerCase();
            formattedName = capitalizeEachWord(formattedName);
            formattedHeader.add(formattedName);
        }
        return formattedHeader;
    }

    default String capitalizeEachWord(String input) {
        String[] words = input.split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1)).append(" ");
        }
        return result.toString().trim();
    }

    default Map<String, Object> setFirstColumn(Map<String, Object> selectedMap, String columnName, String value) {
        Map<String, Object> newMap = new LinkedHashMap<>();
        newMap.put(columnName, value);
        newMap.putAll(selectedMap);
        return newMap;
    }

    default String escapeSpecialCharacters(String data) {
        if (data == null) {
            throw new IllegalArgumentException("Input data cannot be null");
        }
        String escapedData = data.replaceAll("\\R", " ");
        if (data.contains(",") || data.contains("\"") || data.contains("'")) {
            data = data.replace("\"", "\"\"");
            escapedData = "\"" + data + "\"";
        }
        return escapedData;
    }


    List<RowProcessor> getRowProcessors();

    List<String> getHeader();


}
