package pt.up.fe.els2024.semanticModel.readers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import pt.up.fe.els2024.semanticModel.Table;

import java.util.*;

public class JSONReader implements Reader {
    @Override
    public Table read(String content, String location) {
        var jsonRows = locateRows(content, location);
        if (jsonRows.isEmpty()) {
            return null;
        }
        List<Table> rows = new ArrayList<>();
        for (var obj : jsonRows) {
            rows.add(jsonToTable(obj));
        }
        return Table.union(rows);
    }

    public List<JsonNode> locateRows(String content, String location) {
        // var jsonObject = new JSONObject(new JSONTokener(content));
        // TODO: https://github.com/FasterXML/jackson-docs/wiki/JacksonStreamingApi#creating-parsers
        ObjectMapper mapper = new ObjectMapper();
        // TODO: handle exception
        JsonNode root = null;
        try {
            root = mapper.readTree(content);
        } catch (JsonProcessingException e) {
            System.err.println("Error parsing json content");
            System.err.println(content);
            throw new RuntimeException(e);
        }

        // TODO:
        // Does the object contain the specified table
        // Does the specified table only contain primitive types? should that types be interpreted as strings if not legal
        if (!isValidLocation(location)) {
            return null;
        }
        return getRows(root, location);

    }

    private Table jsonToTable(JsonNode json) {
        Map<String, List<String>> map = new HashMap<>();
        for (Iterator<Map.Entry<String, JsonNode>> it = json.fields(); it.hasNext(); ) {
            var keyVal = it.next();
            JsonNode value = keyVal.getValue();
            String key = keyVal.getKey();
            String converted = escapeSpecialCharacters(value.toString());
            map.put(key, List.of(converted));
        }
        return Table.fromMap(map);
    }

    private boolean isValidLocation(String location) {
        return true;

    }


    private List<JsonNode> getRows(JsonNode root, String location) {
        JsonNode arrayOrObject = root.at(location);
        List<JsonNode> res = new ArrayList<>();
        if (arrayOrObject.isArray()) {
            var arrayNode = (ArrayNode) arrayOrObject;
            for (var obj : arrayNode) {
                res.add(obj);
            }

        } else if (arrayOrObject.isContainerNode()) {
            res.add(arrayOrObject);

        } else {
            // TODO: report errors

        }
        return res;
    }
    private String escapeSpecialCharacters(String data) {
        if (data == null) {
            return "";
        }
        String escapedData = data.replaceAll("\\R", " ");
        if (data.contains(",") || data.contains("\"") || data.contains("'")) {
            data = data.replace("\"", "\"\"");
            escapedData = "\"" + data + "\"";
        }
        return escapedData;
    }
}
