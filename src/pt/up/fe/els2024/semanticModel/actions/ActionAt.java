package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.Table;

import java.util.List;
import java.util.Map;

public class ActionAt implements Action {
    private final String type = "at";
    private final ActionAtParams params;

    public ActionAt(ActionAtParams params) {
        this.params = params;
    }

    public String getType() {
        return type;
    }

    public ActionAtParams getParams() {
        return params;
    }

    @Override
    public Table run() {
        var table = this.params.table();
        var x = this.params.x();
        var y = this.params.y();

        if (table == null) {
            return new Table();
        }
        var header = table.getHeader();
        if (x > header.size()) {
            return new Table();
        }
        var col = table.getColumn(header.get(x));
        if (y > col.size()) {
            return new Table();
        }
        var val = col.get(y);
        if (val instanceof Table) {
            return (Table) val;
        }
        var res = new Table();
        res.addColumn("", List.of(val));
        return res;
    }

    public static Action build(ActionConfig actionConfig, Map<String, Table> resultTables) {

        Table table = resultTables.get((String) actionConfig.params().get("table"));
        int x = (int) actionConfig.params().get("x");
        int y = (int) actionConfig.params().get("y");

        if (table == null) {
            return null;
        }
        return new ActionAt(new ActionAtParams(table, x, y));

    }
}
