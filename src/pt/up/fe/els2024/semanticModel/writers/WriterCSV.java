package pt.up.fe.els2024.semanticModel.writers;

import pt.up.fe.els2024.semanticModel.Table;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WriterCSV implements Writer{

    public String escapeSpecialCharacters(String data) {
        String escapedData = data.replaceAll("\\R", " ");
        if (data.contains(",") || data.contains("\"") || data.contains("'")) {
            data = data.replace("\"", "\"\"");
            escapedData = "\"" + data + "\"";
        }
        return escapedData;
    }

    public List<String> formatHeader(List<String> rawHeader) {
        List<String> formattedHeader = new ArrayList<>();
        for (String colName : rawHeader) {
            String formattedName = colName.replace("_", " ").toLowerCase();
            formattedName = capitalizeEachWord(formattedName);
            formattedHeader.add(formattedName);
        }
        return formattedHeader;
    }

    public String capitalizeEachWord(String input) {
        String[] words = input.split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1)).append(" ");
        }
        return result.toString().trim();
    }

    private List<String> reorderColumns(List<String> columns, String columnToMove, int index) {
        List<String> reorderedColumns = new ArrayList<>(columns);
        if (reorderedColumns.contains(columnToMove)) {
            reorderedColumns.remove(columnToMove);
            reorderedColumns.add(index, columnToMove);
        }
        return reorderedColumns;
    }

    private List<String> reorderRow(List<String> row, List<String> columns, String columnToMove) {
        List<String> reorderedRow = new ArrayList<>();
        int columnIndex = columns.indexOf(columnToMove);

        if (columnIndex != -1) {
            reorderedRow.add(row.get(columnIndex));
            for (int i = 0; i < row.size(); i++) {
                if (i != columnIndex) reorderedRow.add(row.get(i));
            }
        } else reorderedRow.addAll(row);

        return reorderedRow;
    }

    @Override
    public void write(Table t, String path) {
        try (FileWriter csvWriter = new FileWriter(path)) {
            List<String> columns = t.getColumnList();

            if (columns.contains("File")) columns = reorderColumns(columns, "File",0);

            csvWriter.append(String.join(",", formatHeader(columns)));
            csvWriter.append("\n");

            for (List<String> row : t.getMatrix()) {
                List<String> reorderedRow = columns.contains("File") ? reorderRow(row, t.getColumnList(), "File") : row;
                List<String> stringRow = new ArrayList<>();

                for (String val : reorderedRow) {
                    stringRow.add(escapeSpecialCharacters(val));
                }

                csvWriter.append(String.join(",", stringRow));
                csvWriter.append("\n");
            }

            System.out.println("Table saved to CSV file: " + path);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
