package pt.up.fe.els2024.semanticModel;

import java.util.*;

public class NewTable {

    private HashMap<String, List<Object>> m;
    private HashMap<String, ColInformation> colInfo;
    private int rows = 0;

    public NewTable() {
        m = new HashMap<>();
        colInfo = new HashMap<>();
    }

    public static NewTable fromMap(Map<String, List<?>> map) {
        var t = new NewTable();
        for (var colName : map.keySet()) {
            var colList = map.get(colName);
            t.addColumn(colName, colList);
        }
        return t;
    }

    public <T> void addColumn(String name, List<T> col) {
        var colData = new ColInformation(name);
        if (col.isEmpty()) {
            colData.type = Object.class;
        } else {
            colData.type = col.getFirst().getClass();
        }
        colInfo.put(name, colData);
        rows = Math.max(col.size(), rows);
        m.put(name, col.stream().map(v -> (Object) v).toList());
        for (var colName : getHeader()) {
            fillColumn(colName, null);
        }
    }

    public void removeColumn(String name) {

    }

    public boolean hasColumn(String name) {
        return this.m.containsKey(name);
    }

    public Set<String> getHeader() {
        return this.m.keySet();
    }

    public List<Object> getColumn(String columnName) {
        return this.m.get(columnName);
    }

    public Class<?> getColType(String column) {
        return this.colInfo.get(column).type;
    }

    public void setColType(String name, Class<?> type) {
        this.colInfo.get(name).type = type;

    }

    public void fillColumn(String columnName, Object value) {
        if (hasColumn(columnName)) {
            var col = getColumn(columnName);
            for (int i = col.size(); i < rows; i++) {
                col.add(value);
            }
        }
    }

    public static NewTable union(List<NewTable> tables) {
        if (tables.isEmpty()) {
            return new NewTable();
        }
        boolean allEqualHeaders = true;
        for (int i = 1; i < tables.size(); i++) {
            var areEquals = tables.get(i).getHeader().equals(tables.get(i - 1).getHeader());
            allEqualHeaders = allEqualHeaders && areEquals;
        }

        if (!allEqualHeaders) {
            return null;
        }

        var res = new NewTable();
        for (var colName : tables.get(0).getHeader()) {
            List<Object> colUnion = new LinkedList<>();
            for (var table : tables) {
                colUnion.addAll(table.getColumn(colName));
            }
            res.addColumn(colName, colUnion);
            res.setColType(colName, tables.get(0).getColType(colName));
        }
        return res;
    }
}
