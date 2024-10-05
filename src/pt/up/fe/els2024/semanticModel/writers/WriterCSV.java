package pt.up.fe.els2024.semanticModel.writers;

import pt.up.fe.els2024.semanticModel.Table;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class WriterCSV implements Writer{

    @Override
    public void write(Table t, String path) {
        // TODO remove try-catch and bubble up the exception
        // OR be able to return errors as well
        try (FileWriter csvWriter = new FileWriter(path)) {
            csvWriter.append(String.join(",",t.getHeader()));
            csvWriter.append("\n");
            for (List<Object> row : t.getMatrix()) {
                List<String> stringRow = new ArrayList<>();
                for (Object value : row) {
                    if (value == null) stringRow.add("null");
                    else stringRow.add(value.toString());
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
