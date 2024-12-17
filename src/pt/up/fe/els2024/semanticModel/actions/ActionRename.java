package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.Table;

import java.util.List;
import java.util.Map;

public class ActionRename implements Action {
    private final String type = "rename";
    private final ActionRenameParams params;

    public String getType() {return type;}
    public ActionParams getParams() {return params;}

    public ActionRename(ActionRenameParams params){
        this.params = params;
    }

    @Override
    public Table run() {
        for (var col: params.columns()) {
            switch (params.type()) {
                case "suffix":
                    params.table().renameColumn(col, col + " " + params.name());
                    break;
                case "prefix":
                    params.table().renameColumn(col, params.name() + " " + col);
                    break;
                default:
                    params.table().renameColumn(col, params.name());
                    break;
            }
        }

        return params.table();
    }

    public static Action build(ActionConfig actionConfig, Map<String, Table> resultTables) {
        Table table = resultTables.get((String) actionConfig.params().get("table_id"));
        List<String> columns = (List<String>) actionConfig.params().get("columns");
        String name = (String) actionConfig.params().get("name");
        String type = (String) actionConfig.params().get("type");

        if (table == null || columns == null || name == null || type == null) {
            return null;
        }

        ActionRenameParams params = new ActionRenameParams(table, columns, name, type);

        return new ActionRename(params);
    }
}
