package pt.up.fe.els2024;

import org.junit.Test;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.readers.JSONReader;
import pt.up.fe.els2024.semanticModel.readers.Reader;
import pt.up.fe.els2024.semanticModel.readers.YAMLReader;
import pt.up.fe.els2024.semanticModel.writers.html.WriterHTML;
import pt.up.fe.specs.util.SpecsIo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class WriterHTMLTest {

    static final String snapshotDir = "test/pt/up/fe/els2024/testFiles/writerHTMLTest";

    public SnapShotTest getSnapShoter() {
        try {
            return new SnapShotTest(snapshotDir);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    //Get method name using StackTraceElement.getMethodName()
    public static String getCaller() {
        StackTraceElement stackTraceElements[] = (new Throwable()).getStackTrace();
        return stackTraceElements[2].getMethodName();
    }


    private void test(Table t) {
        var w = getWriter();
        var methodName = getCaller() + ".html";

        var s = getSnapShoter();
        var contents = w.write(t);
        try {
            s.writeExpected(methodName, contents);
            // Running this will update all snapshots and make all snapshot tests pass
            //s.updateAll();
            String expected = s.getExpected(methodName);
            String actual = s.getActual(methodName);
            assertEquals(expected, actual);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private WriterHTML getWriter() {
        return new WriterHTML();
    }

    @Test
    public void test_empty_table() {
        test(new Table(new ArrayList<>()));
    }

    @Test
    public void test_1col_empty_table() {
        var t = new Table(List.of("Column 1"));

        test(t);
    }

    @Test
    public void test_1col_with_values_table() {
        var m = new HashMap<String, List<String>>();
        m.put("Column 1", List.of("1", "2", "3", "4", "5"));
        var t = Table.fromMap(m);
        test(t);
    }

    @Test
    public void test_multiple_lines_table() {
        var m = new HashMap<String, List<String>>();
        m.put("Column 1", List.of("1", "2", "3", "4", "5"));
        m.put("Column 2", List.of("a", "b", "c", "d", "e"));
        var t = Table.fromMap(m);
        test(t);

    }

    public Table readTableFrom(String path, String location) {
        var dir = "pt/up/fe/els2024/testFiles/jsonReaderTest/";
        return new JSONReader().read(SpecsIo.getResource(dir + path), location);
    }

    static Reader getReaderFromSource(String path) {

        // TODO: abstract this into a class similar to the config loader
        var ext = SpecsIo.getExtension(path);
        if (ext.equals("json")) {
            return new JSONReader();
        } else if (ext.equals("yaml")) {
            return new YAMLReader();
        }
        return null;
    }


    @Test
    public void test_alice() throws IOException {
        // Reads a resource and tests contents
        List<Table> ts = new ArrayList<>();
        for (var source : Files.list(Path.of("test/pt/up/fe/els2024/testFiles/alice")).toList()) {
            Reader r = getReaderFromSource(source.toString());
            if (r != null) {
                Table t = r.read(Files.readString(source), "/params");
                t.addColumn("File");
                t.fillColumn("File", source.getFileName().toString());
                ts.add(t);
            } else {
                System.err.printf("Don't know how to read table from %s", source);
            }
        }
        var res = Table.union(ts);
        test(res);
    }

    @Test
    public void test_location_at_simple_type() throws IOException {
        // Reads a resource and tests contents
        var filePath = "test/pt/up/fe/els2024/testFiles/jsonReaderTest/notPointAtObject.json";
        Reader r = getReaderFromSource(filePath);
        if (r != null) {
            Table t = r.read(Files.readString(Path.of(filePath)), "/notObject");
            test(t);
        } else {
            System.err.printf("Don't know how to read table from %s", filePath);
        }

    }
    @Test
    public void test_location_at_array_of_simple_type() throws IOException {
        // Reads a resource and tests contents
        var filePath = "test/pt/up/fe/els2024/testFiles/jsonReaderTest/notPointAtObject.json";
        Reader r = getReaderFromSource(filePath);
        if (r != null) {
            Table t = r.read(Files.readString(Path.of(filePath)), "/notArrayOfObjects");
            test(t);
        } else {
            System.err.printf("Don't know how to read table from %s", filePath);
        }

    }
}
