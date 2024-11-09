package pt.up.fe.els2024.semanticModel;

import java.util.*;

public class Table {

    public enum JoinType {
        INNER, LEFT, RIGHT
    }

    public final LinkedHashMap<String,List<String>> m;
    public int rows = 0;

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

    public List<String> getColumnList() { return new ArrayList<>(m.keySet()); }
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
        this.m = new LinkedHashMap<>();
        for (var col : columns) {
            this.m.put(col, new ArrayList<>());
        }
    }

    public void renameColumn(String oldName, String newName) {
        if (m.containsKey(oldName)) {
            List<String> columnData = m.remove(oldName); // Remove the old column
            m.put(newName, columnData); // Insert the column data with the new column name
        } else {
            System.out.println("Column '" + oldName + "' not found.");
        }
    }

    public Table transpose() {
        List<List<String>> originalMatrix = this.getMatrix();
        int numRows = originalMatrix.size();
        int numCols = this.getColumnList().size();

        List<String> newColumns = new ArrayList<>();
        for (int i = 0; i < numRows; i++) {
            newColumns.add("Row_" + i);
        }

        Map<String, List<String>> transposedMap = new HashMap<>();
        for (int i = 0; i < numCols; i++) {
            List<String> newRow = new ArrayList<>();
            for (List<String> row : originalMatrix) {
                newRow.add(row.get(i));
            }
            transposedMap.put(this.getColumnList().get(i), newRow);
        }

        return Table.fromMap(transposedMap);
    }

    public void normalizeColumn(String columnName) {
        List<String> columnData = m.get(columnName);
        if (columnData == null) {
            System.out.println("Column '" + columnName + "' not found.");
            return;
        }

        List<Double> numericValues = new ArrayList<>();
        for (String value : columnData) {
            try {
                numericValues.add(Double.parseDouble(value.trim()));
            } catch (NumberFormatException e) {
                System.out.println("Non-numeric value encountered in column.");
                return;
            }
        }

        double sum = numericValues.stream().mapToDouble(Double::doubleValue).sum();
        double mean = sum / numericValues.size();

        double sumSquaredDifferences = numericValues.stream()
                .mapToDouble(v -> Math.pow(v - mean, 2))
                .sum();
        double stdDev = Math.sqrt(sumSquaredDifferences / numericValues.size());

        for (int i = 0; i < columnData.size(); i++) {
            try {
                double value = Double.parseDouble(columnData.get(i).trim());
                double zScore = (value - mean) / stdDev;
                columnData.set(i, Double.toString(zScore));
            } catch (NumberFormatException e) {
                System.out.println("Non-numeric value encountered during normalization.");
            }
        }
    }

    public Table joinTable(Table other, String columnName, JoinType joinType) {
        List<String> thisColumnData = this.m.get(columnName);
        List<String> otherColumnData = other.m.get(columnName);

        if (thisColumnData != null && otherColumnData != null) {
            List<String> newColumns = createCombinedColumns(other);
            List<List<String>> joinedData = new ArrayList<>();
            Map<String, List<String>> otherTableRows = mapRowsByColumn(other, columnName);

            for (int i = 0; i < thisColumnData.size(); i++) {
                String key = thisColumnData.get(i);
                List<String> row = getRow(this, i);
                List<String> otherRow = otherTableRows.get(key);

                switch (joinType) {
                    case INNER -> {
                        if (otherRow != null) {
                            joinedData.add(combineRows(row, otherRow, newColumns));
                        }
                    }
                    case LEFT -> {
                        joinedData.add(combineRows(row, otherRow, newColumns));
                    }
                    case RIGHT -> {
                        if (otherRow != null) {
                            joinedData.add(combineRows(row, otherRow, newColumns));
                        } else {
                            joinedData.add(combineRows(createNullRow(), otherRow, newColumns));
                        }
                    }
                }
            }

            return buildTable(newColumns, joinedData);
        } else {
            System.out.println("Both tables must contain the specified column for joining.");
            return null;
        }
    }

    private List<String> createCombinedColumns(Table other) {
        List<String> combinedColumns = new ArrayList<>(this.getColumnList());
        for (String col : other.getColumnList()) {
            if (!combinedColumns.contains(col)) {
                combinedColumns.add(col);
            }
        }
        return combinedColumns;
    }

    private Map<String, List<String>> mapRowsByColumn(Table table, String columnName) {
        Map<String, List<String>> rowMap = new HashMap<>();
        List<String> columnData = table.m.get(columnName);

        for (int i = 0; i < columnData.size(); i++) {
            rowMap.put(columnData.get(i), getRow(table, i));
        }
        return rowMap;
    }

    private List<String> getRow(Table table, int rowIndex) {
        List<String> row = new ArrayList<>();
        for (String col : table.getColumnList()) {
            List<String> columnData = table.m.get(col);
            row.add(columnData.get(rowIndex));
        }
        return row;
    }

    private List<String> combineRows(List<String> row1, List<String> row2, List<String> newColumns) {
        List<String> combinedRow = new ArrayList<>(row1);
        if (row2 != null) {
            for (String col : newColumns) {
                if (!this.m.containsKey(col)) {
                    combinedRow.add(row2.get(newColumns.indexOf(col)));
                }
            }
        } else {
            addNulls(combinedRow, newColumns.size() - combinedRow.size());
        }
        return combinedRow;
    }

    private void addNulls(List<String> row, int count) {
        for (int i = 0; i < count; i++) {
            row.add(null);
        }
    }

    private List<String> createNullRow() {
        List<String> nullRow = new ArrayList<>();
        for (String col : this.getColumnList()) {
            nullRow.add(null);
        }
        return nullRow;
    }

    private Table buildTable(List<String> columns, List<List<String>> dataMatrix) {
        Map<String, List<String>> dataMap = new HashMap<>();
        for (int colIdx = 0; colIdx < columns.size(); colIdx++) {
            List<String> columnData = new ArrayList<>();
            for (List<String> row : dataMatrix) {
                columnData.add(row.get(colIdx));
            }
            dataMap.put(columns.get(colIdx), columnData);
        }
        return Table.fromMap(dataMap);
    }

    public static Table tableFromColumns(List<String> names, List<List<String>> columns) {
        LinkedHashMap<String, List<String>> dataMap = new LinkedHashMap<>();
        for (int nameIdx = 0; nameIdx < names.size(); nameIdx++) {
            dataMap.put(names.get(nameIdx), columns.get(nameIdx));
        }
        return Table.fromMap(dataMap);
    }

    public Table concat(Table other, int otherId ,int axis) {
        if (axis == 1) { // Horizontal concatenation
            // Ensure both tables have the same number of rows
            List<List<String>> thisMatrix = this.getMatrix();
            List<List<String>> otherMatrix = other.getMatrix();
            if (thisMatrix.size() != otherMatrix.size()) {
                System.out.println("Tables have different row counts; cannot concatenate horizontally.");
                return null;
            }

            // Prepare columns and data for the new table
            Map<String, List<String>> newTableData = new HashMap<>(this.m);
            for (String col : other.getColumnList()) {
                String newColName = col;
                while (newTableData.containsKey(newColName)) {
                    newColName = otherId > 1 ? col + "_other_" + otherId : col + "_other";
                }
                newTableData.put(newColName, other.m.get(col));
            }

            return Table.fromMap(newTableData);

        } else if (axis == 0) { // Vertical concatenation
            // Ensure both tables have the same columns
            if (!this.getHeader().equals(other.getHeader())) {
                System.out.println("Tables have different columns; cannot concatenate vertically.");
                return null;
            }

            // Prepare columns and data for the new table
            Map<String, List<String>> newTableData = new HashMap<>();
            for (String col : this.getHeader()) {
                List<String> newColumn = new ArrayList<>(this.m.get(col));
                newColumn.addAll(other.m.get(col));
                newTableData.put(col, newColumn);
            }

            return Table.fromMap(newTableData);

        } else {
            System.out.println("Invalid axis value. Use 0 for vertical and 1 for horizontal concatenation.");
            return null;
        }
    }

    public static Table union(List<Table> tables){
        if (tables.isEmpty()){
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