package pt.up.fe.els2024.semanticModel;

import java.util.*;
import java.util.stream.Collectors;

public class Table {

    private Map<String, List<Object>> m;
    // In if else we trust
    public Map<String, ColInformation> colInfo;
    private int rows;

    public Table() {
        m = new HashMap<>();
        colInfo = new HashMap<>();
        rows = 0;
    }

    public static <T> Table fromMap(Map<String, List<T>> map) {
        var t = new Table();
        for (var colName : map.keySet()) {
            var colList = map.get(colName);
            t.addColumn(colName, colList);
        }
        return t;
    }

    public void addColumn(String name) {
        addColumn(name, new LinkedList<>());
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
        // https://stackoverflow.com/questions/65969919/differences-of-java-16s-stream-tolist-and-stream-collectcollectors-tolist
        // toList() returns an immutable copy of the list
        m.put(name, col.stream().map(v -> (Object) v).collect(Collectors.toList()));
    }

    public void removeColumn(String name) {
        if (!m.containsKey(name)) {
            return;
        }
        m.remove(name);
        colInfo.remove(name);
    }

    public void renameColumn(String oldName, String newName) {
        if (!m.containsKey(oldName)) {
            return;
        }

        List<Object> data = getColumn(oldName);
        removeColumn(oldName);
        addColumn(newName, data);

    }

    public boolean hasColumn(String name) {
        return this.m.containsKey(name);
    }

    public List<String> getHeader() {
        return this.colInfo.values().stream().sorted(Comparator.comparing(ColInformation::getIndex)).map(s -> s.name).toList();
    }

    public List<Object> getColumn(String columnName) {
        return this.m.get(columnName);
    }

    public Class getColType(String column) {
        return this.colInfo.get(column).type;
    }

    public void setColType(String name, Class<?> type) {
        this.colInfo.get(name).type = type;

    }

    public void fillColumn(String columnName, Object value) {
        // Type checkings
        if (hasColumn(columnName)) {
            var col = getColumn(columnName);
            for (int i = col.size(); i < rows; i++) {
                col.add(value);
            }
        }
    }

    public List<List<Object>> getMatrix() {

        List<List<Object>> matrix = new LinkedList<>();
        var cols = getHeader();
        for (int i = 0; i < rows; i++) {
            matrix.add(new LinkedList<>());
        }
        for (String col : cols) {
            List<Object> colValues = getColumn(col);
            int row;
            for (row = 0; row < colValues.size(); row++) {
                matrix.get(row).add(colValues.get(row));
            }
            for (; row < rows; row++) {
                // TODO: Think on how to add nulls to the table
                matrix.get(row).add("<EMPTY CELL>");
            }
        }

        return matrix;
    }

    public static Table union(List<Table> tables) {
        if (tables.isEmpty()) {
            return new Table();
        }
        boolean allEqualHeaders = true;
        for (int i = 1; i < tables.size(); i++) {
            var areEquals = tables.get(i).getHeader().equals(tables.get(i - 1).getHeader());
            allEqualHeaders = allEqualHeaders && areEquals;
        }

        if (!allEqualHeaders) {
            return null;
        }

        var res = new Table();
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

    public static Table tableFromColumns(List<String> names, List<List<Object>> columns) {
        LinkedHashMap<String, List<Object>> dataMap = new LinkedHashMap<>();
        for (int nameIdx = 0; nameIdx < names.size(); nameIdx++) {
            dataMap.put(names.get(nameIdx), columns.get(nameIdx));
        }
        return Table.fromMap(dataMap);
    }

    public static Table concat(List<Table> tables, int axis) {
        if (tables.isEmpty()) {
            return new Table();
        }
        Table result = tables.get(0);
        for (int i = 1; i < tables.size(); i++) {
            result = result.concat(tables.get(i), i, axis);
            if (result == null) return null;
        }
        return result;
    }

    public Table concat(Table other, int otherId, int axis) {
        if (axis == 1) { // Horizontal concatenation
            // Ensure both tables have the same number of rows
            List<List<Object>> thisMatrix = this.getMatrix();
            List<List<Object>> otherMatrix = other.getMatrix();
            if (thisMatrix.size() != otherMatrix.size()) {
                System.out.println("Tables have different row counts; cannot concatenate horizontally.");
                return null;
            }

            // Prepare columns and data for the new table
            Map<String, List<Object>> newTableData = new HashMap<>(this.m);
            for (String col : other.getHeader()) {
                String newColName = col;
                while (newTableData.containsKey(newColName)) newColName = "%s_%d".formatted(col, otherId + 1);
                newTableData.put(newColName, other.m.get(col));
            }

            return Table.fromMap(newTableData);

        } else if (axis == 0) { // Vertical concatenation
            // Ensure both tables have the same columns
            // if (!this.getHeader().equals(other.getHeader())) {
            //     System.out.println("Tables have different columns; cannot concatenate vertically.");
            //     return null;
            // }
            // Prepare columns and data for the new table
            Map<String, List<Object>> newTableData = new HashMap<>();
            int thisRows = 0;
            for (String col : this.getHeader()) {
                List<Object> newColumn = new ArrayList<>(this.m.get(col));
                thisRows = Math.max(thisRows,newColumn.size());
                newColumn.addAll(other.m.get(col));
                newTableData.put(col, newColumn);
            }
            for(String col: other.getHeader()){
                if(!newTableData.containsKey(col)){
                    List<Object> newColumn = new ArrayList<>();
                    var colData = other.getColumn(col);
                    if(colData.isEmpty()){
                        continue;
                    }
                    for (int i = 0; i < thisRows; i++){
                        if (colData.getFirst() instanceof Number){
                            newColumn.add(0);
                        }else if(colData.getFirst() instanceof String){
                            newColumn.add("");
                        }else if(colData.getFirst() instanceof Table){
                            newColumn.add(new Table());
                        }else {
                            newColumn.add("nan");
                        }
                    }
                    newColumn.addAll(other.getColumn(col));
                    newTableData.put(col, newColumn);
                }
            }

            return Table.fromMap(newTableData);

        } else {
            System.out.println("Invalid axis value. Use 0 for vertical and 1 for horizontal concatenation.");
            return null;
        }
    }


    public void printTable() {
        for (var col : this.m.keySet()) {
            System.out.printf("%s | ", col);
            System.out.println(this.m.get(col));
        }

    }
}
