package pt.up.fe.els2024.semanticModel.writers;

import pt.up.fe.els2024.semanticModel.Table;

import java.util.ArrayList;
import java.util.List;

public class WriterCSV implements Writer {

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
            // TODO: ESTA função seguinte tem um bug para titulos vazios
            //formattedName = capitalizeEachWord(formattedName);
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



    @Override
    public String write(Table t) {
        var s = new StringBuilder();

        s.append(String.join(",", formatHeader(t.getHeader())));
        s.append("\n");

        for (List<Object> row : t.getMatrix()) {
            List<String> stringRow = new ArrayList<>();
            for (Object val : row) {
                stringRow.add(escapeSpecialCharacters(val.toString()));
            }

            s.append(String.join(",", stringRow));
            s.append("\n");
        }
        return s.toString();
    }
}
