package pt.up.fe.els2024;

import org.junit.Test;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.actions.*;
import pt.up.fe.els2024.semanticModel.actions.filter.ColumnTypeFilter;
import pt.up.fe.els2024.semanticModel.actions.filter.FilterPredicate;
import pt.up.fe.els2024.semanticModel.readers.JSONReader;
import pt.up.fe.els2024.semanticModel.readers.Reader;
import pt.up.fe.els2024.semanticModel.readers.YAMLReader;
import pt.up.fe.els2024.semanticModel.writers.html.HTMLDOCWriterFactory;
import pt.up.fe.els2024.semanticModel.writers.html.WriterHTMLDoc;
import pt.up.fe.specs.util.SpecsIo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class WriterHTMLDocTest {

    static final String snapshotDir = "test/pt/up/fe/els2024/testFiles/htmlDocTest";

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


    private void test(Table t, WriterHTMLDoc w) {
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

    public Table aliceTable() throws IOException {
        // Reads a resource and tests contents
        List<Table> ts = new ArrayList<>();
        for (var source : Files.list(Path.of("test/pt/up/fe/els2024/testFiles/alice")).toList()) {
            Reader r = getReaderFromSource(source.toString());
            if (r != null) {
                Table t = r.read(Files.readString(source), "/params");
                t.addColumn("File");
                t.addColumn("NULL");
                t.fillColumn("File", source.getFileName().toString());
                ts.add(t);
            } else {
                System.err.printf("Don't know how to read table from %s", source);
            }
        }
        return Table.union(ts);
    }

    public Table intimidateTable() throws IOException {
        var intimidate = "test/pt/up/fe/els2024/testFiles/intimidate.json";

        Reader r = getReaderFromSource(intimidate);
        // TODO:  Example to see how to handle nested tables
        if (r != null) {
            return r.read(Files.readString(Paths.get(intimidate)), "/pokemon");
        } else {
            System.err.printf("Don't know how to read table from %s", intimidate);
            return null;
        }
    }

    @Test
    public void nested_table_pretty() throws IOException {

        Table t1 = new Table();
        t1.addColumn("Name", List.of("Afonso", "Laura"));
        t1.addColumn("Age", List.of("30", "19"));

        Table t2 = new Table();
        t2.addColumn("Name", List.of("Martim", "Lara"));
        t2.addColumn("Age", List.of("22", "22"));

        Table tts = new Table();
        tts.addColumn("Users", List.of(t1, t2));
        test(tts, HTMLDOCWriterFactory.prettyHTMLDoc());
    }

    @Test
    public void raw_html_doc_alice_table() throws IOException {
        test(aliceTable(), HTMLDOCWriterFactory.rawHTMLDoc());
    }

    @Test
    public void pretty_html_doc_intimidate_table() throws IOException {
        test(intimidateTable(), HTMLDOCWriterFactory.prettyHTMLDoc());
    }

    @Test
    public void pretty_intimidate_small_table() throws IOException {

        var intimidate = "test/pt/up/fe/els2024/testFiles/intimidate_small.json";

        Reader r = getReaderFromSource(intimidate);
        // TODO:  Example to see how to handle nested tables
        if (r != null) {
            var t = r.read(Files.readString(Paths.get(intimidate)), "/pokemon");
            test(t, HTMLDOCWriterFactory.prettyHTMLDoc());
        } else {
            System.err.printf("Don't know how to read table from %s", intimidate);
        }

    }

    @Test
    public void pretty_alice_root_table() throws IOException {

        var intimidate = "test/pt/up/fe/els2024/testFiles/testF.json";

        Reader r = getReaderFromSource(intimidate);
        // TODO:  Example to see how to handle nested tables
        if (r != null) {
            var t = r.read(Files.readString(Paths.get(intimidate)), "/functions");
            test(t, HTMLDOCWriterFactory.prettyHTMLDoc());
        } else {
            System.err.printf("Don't know how to read table from %s", intimidate);
        }

    }


    @Test
    public void pretty_html_doc_alice_table() throws IOException {
        test(aliceTable(), HTMLDOCWriterFactory.prettyHTMLDoc());
    }

    @Test
    public void pretty_html_linked_doc_alice_table() throws IOException {
        test(aliceTable(), HTMLDOCWriterFactory.prettyHTMLDocLink());
    }

    @Test
    public void filter_out_table() throws IOException {

        Table t1 = new Table();
        t1.addColumn("Name", List.of("Afonso", "Laura"));
        t1.addColumn("Age", List.of("30", "19"));

        Table t2 = new Table();
        t2.addColumn("Name", List.of("Martim", "Lara"));
        t2.addColumn("Age", List.of("22", "22"));

        Table tts = new Table();
        tts.addColumn("Users", List.of(t1, t2));
        tts.addColumn("Location", List.of("Valpaços", "Porto"));

        FilterPredicate predicate = new ColumnTypeFilter(List.of(Table.class), true);
        Action a = new ActionFilter(new ActionFilterParams(tts, predicate));
        Table result = a.run();
        test(result, HTMLDOCWriterFactory.prettyHTMLDoc());
    }

    @Test
    public void select_from_table() throws IOException {

        Table t1 = new Table();
        t1.addColumn("Name", List.of("Afonso", "Laura"));
        t1.addColumn("Age", List.of("30", "19"));
        t1.addColumn("Sex", List.of("M", "F"));

        Table t2 = new Table();
        t2.addColumn("Name", List.of("Martim", "Lara"));
        t2.addColumn("Age", List.of("22", "22"));
        t2.addColumn("Sex", List.of("M", "F"));

        Table tts = Table.union(List.of(t1, t2));

        Action a = new ActionSelect(new ActionSelectParams(tts, List.of("Name", "Sex")));
        Table result = a.run();
        test(result, HTMLDOCWriterFactory.prettyHTMLDoc());
    }

    @Test
    public void at_from_table_object() throws IOException {

        Table t1 = new Table();
        t1.addColumn("Name", List.of("Afonso", "Laura"));
        t1.addColumn("Age", List.of("30", "19"));

        Table t2 = new Table();
        t2.addColumn("Name", List.of("Martim", "Lara"));
        t2.addColumn("Age", List.of("22", "22"));

        Table tts = new Table();
        tts.addColumn("Users", List.of(t1, t2));
        tts.addColumn("Location", List.of("Valpaços", "Porto"));

        Action a = new ActionAt(new ActionAtParams(tts, 0, 1));
        Table result = a.run();
        test(result, HTMLDOCWriterFactory.prettyHTMLDoc());
    }

    @Test
    public void at_from_table_simple() throws IOException {

        Table t1 = new Table();
        t1.addColumn("Name", List.of("Afonso", "Laura"));
        t1.addColumn("Age", List.of("30", "19"));

        Table t2 = new Table();
        t2.addColumn("Name", List.of("Martim", "Lara"));
        t2.addColumn("Age", List.of("22", "22"));

        Table tts = new Table();
        tts.addColumn("Users", List.of(t1, t2));
        tts.addColumn("Location", List.of("Valpaços", "Porto"));

        Action a = new ActionAt(new ActionAtParams(tts, 1, 0));
        Table result = a.run();
        test(result, HTMLDOCWriterFactory.prettyHTMLDoc());
    }

    @Test
    public void profiling_function_should_merge() throws IOException {
        var source = Path.of("test/pt/up/fe/els2024/testFiles/profiling.json");
        Reader r = getReaderFromSource(source.toString());
        if (r != null) {
            Table t = r.read(Files.readString(source), "/functions");
            test(t, HTMLDOCWriterFactory.prettyHTMLDoc());
        } else {
            System.err.printf("Don't know how to read table from %s", source);
        }
    }
    @Test
    public void test_a() throws IOException {
        var source = Path.of("test/pt/up/fe/els2024/testFiles/a.yaml");
        Reader r = getReaderFromSource(source.toString());
        if (r != null) {
            Table t = r.read(Files.readString(source), "");
            test(t, HTMLDOCWriterFactory.prettyHTMLDoc());
        } else {
            System.err.printf("Don't know how to read table from %s", source);
        }
    }
}
