package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.writers.WriterCSV;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActionDrop implements Action {
    private final String type = "drop";
    private final ActionDropParams params;

    public String getType() {return type;}
    public ActionParams getParams() {return params;}

    public ActionDrop(ActionDropParams params){
        this.params = params;
    }

    @Override
    public Table run() {
        var result = this.params.table();
        result.removeColumn(this.params.column());

        if (this.params.options().get("saveTable") == null) {
            return result;
        }
        if (this.params.options().get("filename") != null && this.params.options().get("filetype") != null) {
            WriterCSV writerCSV = new WriterCSV();
            var new_t = writerCSV.write(result);
            var filename = "%s.%s".formatted(this.params.options().get("filename"), this.params.options().get("filetype"));
            if(this.params.options().get("filetype").equals("csv")) {
                try (FileWriter writer = new FileWriter(filename)) {
                    writer.write(new_t);
                } catch (IOException e) {
                    System.err.println("Error writing to file: " + e.getMessage());
                }
            }
        }else System.err.println("Ensure the filename and filetype are set, to be able to save the join result.");

        System.out.println();
        result.printTable();
        return result;
    }

    public static Action build(ActionConfig actionConfig, Map<String, Table> resultTables) {
        Table table = resultTables.get((String) actionConfig.params().get("table_id"));
        String column = (String) actionConfig.params().get("column");
        Map<?, ?> options = (Map<?, ?>) actionConfig.params().get("options");

        if (table == null || column == null || options == null) {
            return null;
        }

        ActionDropParams params = new ActionDropParams(table, column, options);

        return new ActionDrop(params);
    }
}
