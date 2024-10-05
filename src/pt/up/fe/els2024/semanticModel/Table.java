package pt.up.fe.els2024.semanticModel;

import pt.up.fe.els2024.frontend.RowProcessor;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Table {
    private List<String> columns;
    private List<List<Object>> dataMatrix;
    private List<List<Object>> dataTable;

    public Table(List<String> columns, List<RowProcessor> rowProcessors) {
        this.columns = columns;
        this.dataMatrix = new ArrayList<>();
        this.dataTable = new ArrayList<>();

        for (RowProcessor rp : rowProcessors) {
            List<Object> row = new ArrayList<>(rp.getData().values());
            dataMatrix.add(row);
        }

        dataTable.add(new ArrayList<>(columns));
        dataTable.addAll(dataMatrix);
    }

    public void printTable() {
        for (List<Object> row : dataTable) {
            System.out.println(row);
        }
    }

    public void printMatrix() {
        System.out.println(dataTable);
    }

    public List<Object> getRow(Object indexOrName) {
        List<Object> row = null;

        switch (indexOrName) {
            case Integer rowIndex -> {
                if (rowIndex >= 0 && rowIndex < dataMatrix.size()) {
                    row = dataMatrix.get(rowIndex);
                } else {
                    System.out.println("Row index out of bounds.");
                }
            }
            case String rowName -> {
                row = dataMatrix.stream().filter(r -> r.getFirst().equals(rowName)).findFirst().orElse(null);
                if (row == null) System.out.println("Row '" + rowName + "' not found.");
            }
            case null, default ->
                    System.out.println("Invalid argument. Must be an Integer (index) or String (row name).");
        }

        return row;
    }

    public List<Object> getColumn(String columnName) {
        int index = columns.indexOf(columnName);
        if (index == -1) {
            System.out.println("Column '" + columnName + "' does not exist.");
            return null;
        }
        List<Object> column = new ArrayList<>();
        column.add(columnName);
        for (List<Object> row : dataMatrix) {
            column.add("\n" + row.get(index));
        }
        return column;
    }

    public double columnAvg(Object columnOrName) throws IllegalArgumentException {
        List<Object> column = switch (columnOrName) {
            case String s -> getColumn(s);
            case List list -> (List<Object>) columnOrName;
            case null, default ->
                    throw new IllegalArgumentException("Invalid argument. Must be a column name (String) or a column (List).");
        };

        double sum = 0.0;
        int count = 0;

        for (int i = 1; i < column.size(); i++) {
            Object value = column.get(i);
            try {
                double numericValue = Double.parseDouble(value.toString().trim());
                sum += numericValue;
                count++;
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Non-numeric value found: " + value);
            }
        }

        if (count != 0) return sum / count;
        throw new IllegalArgumentException("No numeric values found.");

    }

    public void saveToCSV(String filePath) {
        try (FileWriter csvWriter = new FileWriter(filePath)) {
            csvWriter.append(String.join(",", columns));
            csvWriter.append("\n");
            for (List<Object> row : dataMatrix) {
                List<String> stringRow = new ArrayList<>();
                for (Object value : row) {
                    if (value == null) stringRow.add("null");
                    else stringRow.add(value.toString());
                }
                csvWriter.append(String.join(",", stringRow));
                csvWriter.append("\n");
            }

            System.out.println("Table saved to CSV file: " + filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}