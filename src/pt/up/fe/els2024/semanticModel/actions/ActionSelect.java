package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.semanticModel.Table;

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
}
