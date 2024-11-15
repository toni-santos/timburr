package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.actions.filter.ColumnTypeFilter;

import java.util.List;
import java.util.Map;

public class ActionSelect implements Action {
    private final String type = "select";
    private final ActionSelectParams params;

    public ActionSelect(ActionSelectParams params) {
        this.params = params;
    }

    public String getType() {
        return type;
    }

    public ActionParams getParams() {
        return params;
    }

    @Override
    public Table run() {
        var table = this.params.table();
        var columns = this.params.columns();

        var res = new Table();
        if (table == null) {
            return res;
        }
        for (var col : columns) {
            if (table.hasColumn(col)) {
                res.addColumn(col, table.getColumn(col));
            }
        }
        return res;
    }

    public static Action build(ActionConfig actionConfig, Map<String, Table> resultTables) {

        Table table = resultTables.get((String) actionConfig.params().get("table_id"));
        List<String> columns = (List<String>) actionConfig.params().get("columns");

        if (table == null || columns == null) {
            return null;
        }
        return new ActionSelect(new ActionSelectParams(table,columns));

    }
}
