package pt.up.fe.els2024;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.junit.Test;
import pt.up.fe.els2024.semanticModel.readers.YAMLReader;
import pt.up.fe.els2024.semanticModel.writers.WriterCSV;
import pt.up.fe.specs.util.SpecsIo;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class YAMLReaderTest {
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
        var dir = "pt/up/fe/els2024/testFiles/yamlReaderTest/";
        return SpecsIo.getResource(dir + fileName);
    }

    private YAMLReader getReader() {
        return new YAMLReader();
    }

    private List<JsonNode> getExpected(String fileName) {
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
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
        var p = test("a.yaml", "", "a.yaml");
        assertEquals(p.actual, p.expected);
    }

    @Test
    public void test_object_simple_nested() {
        // Reads a resource and tests contents
        var p = test("nestedA.yaml", "/nestedA", "a.yaml");
        assertEquals(p.actual, p.expected);
    }

    @Test
    public void test_object_simple_double_nested() {
        // Reads a resource and tests contents
        var p = test("doubleNestedA.yaml", "/doubleNestedA/nestedA", "a.yaml");
        assertEquals(p.actual, p.expected);
    }

    @Test
    public void test_array_simple() {
        // Reads a resource and tests contents
        var p = test("arrayofAs.yaml", "", "arrayofAs.yaml");
        assertEquals(p.actual, p.expected);
    }

    @Test
    public void test_array_simple_nested() {
        // Reads a resource and tests contents
        var p = test("nestedArrayofAs.yaml", "/nestedA", "arrayofAs.yaml");
        assertEquals(p.actual, p.expected);
    }

    @Test
    public void test_array_simple_double_nested() {
        // Reads a resource and tests contents
        var p = test("doubleNestedArrayofAs.yaml", "/doubleNestedA/nestedA", "arrayofAs.yaml");
        assertEquals(p.actual, p.expected);
    }

    @Test
    public void test_property_builtin_type() {
        var t = getReader().read(getFile("notPointAtObject.yaml"), "/notObject");
        new WriterCSV().write(t, "a.csv");
        assertTrue(t.getHeader().contains("/notObject"));
        assertEquals(1, t.getHeader().size());
        assertEquals(t.getColumn("/notObject").size(), 1);
        assertEquals(t.getColumn("/notObject").get(0), "\"this is not an object should create 1 row table with column name equal to the key\"");
    }

    @Test
    public void test_property_array_type() {

        var t = getReader().read(getFile("notPointAtObject.yaml"), "/notArrayOfObjects");
        var col = Stream.of(
                "despite this being",
                "an array of",
                "something other than",
                "objects this will",
                "create a table",
                "with multiple rows",
                "with the column",
                "name equal to",
                "the key").map(s -> "\"" + s + "\"").toList();
        assertTrue(t.getHeader().contains("/notArrayOfObjects"));
        assertEquals(1, t.getHeader().size());
        assertEquals(t.getColumn("/notArrayOfObjects"), col);
    }
}
