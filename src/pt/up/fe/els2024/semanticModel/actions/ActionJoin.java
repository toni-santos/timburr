package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.writers.WriterCSV;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class ActionJoin implements Action {
    private final String type = "join";
    private final ActionJoinParams params;

    public String getType() {return type;}
    public ActionParams getParams() {return params;}

    public ActionJoin(ActionJoinParams params){
        this.params = params;
    }


    @Override
    public Table run() {
        var tables = this.params.tables();
        Table result = tables.get(0);

        for (int i = 1; i < tables.size(); i++) {
            if (this.params.options().get("axis") != null) {
                result = result.concat(tables.get(i), i, (int) this.params.options().get("axis"));
            } else {
                result = result.concat(tables.get(i), i, 1);
            }
            if (result == null) return null;
        }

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

        var tableIds = (List<String>) actionConfig.params().get("tableList");
        List<Table> tables = new ArrayList<>();
        for (String id : tableIds){
            if (resultTables.containsKey(id)) {
                tables.add(resultTables.get(id));
            }
        }

        Map<?, ?> options = (Map<?, ?>) actionConfig.params().get("options");
        if (options == null) {
            return null;
        }

        ActionJoinParams params = new ActionJoinParams(tables, options);
        return new ActionJoin(params);
    }
}
