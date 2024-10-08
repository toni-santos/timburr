package pt.up.fe.els2024.semanticModel.writers;

import pt.up.fe.els2024.semanticModel.Table;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class WriterCSV implements Writer{

    public String escapeSpecialCharacters(String data) {
        String escapedData = data.replaceAll("\\R", " ");
        if (data.contains(",") || data.contains("\"") || data.contains("'")) {
            data = data.replace("\"", "\"\"");
            escapedData = "\"" + data + "\"";
        }
        return escapedData;
    }

    @Override
    public void write(Table t, String path) {
        // TODO remove try-catch and bubble up the exception
        // OR be able to return errors as well
        try (FileWriter csvWriter = new FileWriter(path)) {
            csvWriter.append(String.join(",",t.getHeader()));
            csvWriter.append("\n");
            for (List<String> row : t.getMatrix()) {
                List<String> stringRow = new ArrayList<>();
                for (String val : row) {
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
