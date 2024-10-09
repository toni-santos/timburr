package pt.up.fe.els2024.semanticModel;

import java.util.*;

public class Table {

    private final Map<String, List<String>> m;
    int rows = 0;

    public static Table fromMap(Map<String, List<String>> map) {
        var t = new Table(new ArrayList<>(map.keySet()));
        int rows = 0;
        for (var col : map.keySet()) {
            var colList = map.get(col);
            rows = Math.max(colList.size(), rows);
            t.m.put(col, map.get(col));
        }
        t.rows = rows;
        for (var colName : t.getHeader()) {
            t.fillColumn(colName, "<EMPTY>");
        }
        return t;
    }

    public Set<String> getHeader() {
        return m.keySet();
    }

    public List<List<String>> getMatrix() {
        List<List<String>> m = new ArrayList<>();
        boolean init = false;
        int rows = 0;
        for (var col : this.m.keySet()) {
            var colValues = this.m.get(col);
            if (!init) {
                init = true;
                rows = colValues.size();
                for (int i = 0; i < rows; i++) {
                    m.add(new ArrayList<>());
                }
            }
            for (int i = 0; i < rows; i++) {
                String toAdd = "EMPTY";
                if (i < colValues.size()) {
                    toAdd = colValues.get(i);
                }
                m.get(i).add(toAdd);
            }
        }
        return m;
    }

    public Table(List<String> columns) {
        this.m = new HashMap<>();
        for (var col : columns) {
            this.m.put(col, new ArrayList<>());
        }
    }

    public static Table union(List<Table> tables) {
        if (tables.isEmpty()) {
            return null;
        }
        boolean allEqualHeaders = true;
        for (int i = 1; i < tables.size(); i++) {
            var areEquals = tables.get(i).getHeader().equals(tables.get(i - 1).getHeader());
            allEqualHeaders = allEqualHeaders && areEquals;
        }

        if (!allEqualHeaders) {
            return null;
        }

        Map<String, List<String>> map = new HashMap<>();
        for (var colName : tables.get(0).getHeader()) {
            List<String> colUnion = new ArrayList<>();
            for (var table : tables) {
                colUnion.addAll(table.getColumn(colName));
            }
            map.put(colName, colUnion);
        }
        return Table.fromMap(map);
    }

    public void printTable() {
        for (var col : this.m.keySet()) {
            System.out.printf("%s | ", col);
            System.out.println(this.m.get(col));
        }

    }

    public List<String> getColumn(String columnName) {
        if (!this.m.containsKey(columnName)) {
            return null;
        }
        return this.m.get(columnName);
    }

    public boolean addColumn(String columnName) {
        if (this.m.containsKey(columnName)) {
            return false;
        }
        this.m.put(columnName, new ArrayList<>());
        return true;
    }

    public void fillColumn(String colName, String val) {
        var col = m.get(colName);
        int missingValues = rows - col.size();
        while (missingValues > 0) {
            col.add(val);
            missingValues--;
        }
    }

}