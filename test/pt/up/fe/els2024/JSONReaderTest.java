package pt.up.fe.els2024;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import org.junit.Test;
import pt.up.fe.els2024.semanticModel.readers.JSONReader;
import pt.up.fe.specs.util.SpecsIo;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class JSONReaderTest {
    // Could be a record but it is just a little helper class
    private class Pair {
        public List<JsonNode> actual;
        public List<JsonNode> expected;

        Pair(List<JsonNode> a, List<JsonNode> b) {
            this.actual = a;
            this.expected = b;
        }
    }

    private String getFile(String fileName) {
        var dir = "pt/up/fe/els2024/testFiles/jsonReaderTest/";
        return SpecsIo.getResource(dir + fileName);
    }

    private JSONReader getReader() {
        return new JSONReader();
    }

    private List<JsonNode> getExpected(String fileName) {
        ObjectMapper mapper = new ObjectMapper();
        List<JsonNode> res = new ArrayList<>();
        try {
            JsonNode fromFile = mapper.readTree(getFile(fileName));
            if (fromFile.isArray()) {
                var arrayNode = (ArrayNode) fromFile;
                for (var obj : arrayNode) {
                    res.add(obj);
                }
            } else {
                res.add(fromFile);
            }

        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);

        }
        return res;
    }

    private Pair test(String file, String path, String goldFile) {
        var reader = getReader();
        var actual = reader.locateRows(getFile(file), path);
        return new Pair(actual, getExpected(goldFile));
    }

    @Test
    public void test_object_simple() {
        // Reads a resource and tests contents
        var p = test("a.json", "", "a.json");
        assertEquals(p.actual, p.expected);
    }

    @Test
    public void test_object_simple_nested() {
        // Reads a resource and tests contents
        var p = test("nestedA.json", "/nestedA", "a.json");
        assertEquals(p.actual, p.expected);
    }

    @Test
    public void test_object_simple_double_nested() {
        // Reads a resource and tests contents
        var p = test("doubleNestedA.json", "/doubleNestedA/nestedA", "a.json");
        assertEquals(p.actual, p.expected);
    }

    @Test
    public void test_array_simple() {
        // Reads a resource and tests contents
        var p = test("arrayofAs.json", "", "arrayofAs.json");
        assertEquals(p.actual, p.expected);
    }

    @Test
    public void test_array_simple_nested() {
        // Reads a resource and tests contents
        var p = test("nestedArrayofAs.json", "/nestedA", "arrayofAs.json");
        assertEquals(p.actual, p.expected);
    }

    @Test
    public void test_array_simple_double_nested() {
        // Reads a resource and tests contents
        var p = test("doubleNestedArrayofAs.json", "/doubleNestedA/nestedA", "arrayofAs.json");
        assertEquals(p.actual, p.expected);
    }
}
