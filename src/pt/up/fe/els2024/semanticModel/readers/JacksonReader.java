package pt.up.fe.els2024.semanticModel.readers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import pt.up.fe.els2024.semanticModel.Table;

import java.util.*;

public abstract class JacksonReader implements Reader {

    protected abstract ObjectMapper getMapper();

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
        // TODO: look at this
        var res = Table.concat(rows, 0);
        if (res == null) {
            res = new Table();
            res.addColumn("", rows);
        }
        return res;
    }

    public List<JsonNode> locateRows(String content, String location) {
        // TODO: https://github.com/FasterXML/jackson-docs/wiki/JacksonStreamingApi#creating-parsers
        ObjectMapper mapper = getMapper();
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

    private Object convertJson(JsonNode json) {
        if (json.isArray()) {
            var jsonArray = (ArrayNode) json;
            List<Object> data = new LinkedList<>();
            for (int i = 0; i < jsonArray.size(); i++) {
                data.add(convertJson(jsonArray.get(i)));
            }
            var array = new Table();
            array.addColumn("", data);
            return array;
        } else if (json.isObject()) {
            return jsonToTable(json);
        } else {
            return json.toString();
        }
    }

    private Table jsonToTable(JsonNode json) {

        Map<String, List<Object>> map = new HashMap<>();
        for (Iterator<Map.Entry<String, JsonNode>> it = json.fields(); it.hasNext(); ) {
            var keyVal = it.next();
            JsonNode value = keyVal.getValue();
            Object converted;
            if (value.isObject()) {
                converted = jsonToTable(value);
            } else if (value.isArray()) {
                converted = convertJson(value);
            } else {
                converted = convertJson(value);
            }
            String key = keyVal.getKey();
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
            boolean allNotObjects = true;
            for (var obj : arrayNode) {
                allNotObjects = allNotObjects && !obj.isObject();
            }
            if (allNotObjects) {
                for (var obj : arrayNode) {
                    ObjectNode n = JsonNodeFactory.instance.objectNode();
                    n.set(location, obj);
                    res.add(n);
                }
            } else {
                for (var obj : arrayNode) {
                    res.add(obj);
                }

            }
        } else if (arrayOrObject.isContainerNode()) {
            res.add(arrayOrObject);

        } else {
            // TODO: report errors
            ObjectNode n = JsonNodeFactory.instance.objectNode();
            n.set(location, arrayOrObject);
            res.add(n);

        }
        return res;
    }
}
