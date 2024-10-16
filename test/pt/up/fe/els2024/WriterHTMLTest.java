package pt.up.fe.els2024;

import org.junit.Test;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.writers.WriterHTML;

import java.io.IOException;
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
}
