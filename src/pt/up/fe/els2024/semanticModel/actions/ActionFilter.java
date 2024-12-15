package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.actions.filter.ColumnTypeFilter;

import java.util.List;
import java.util.Map;

public class ActionFilter implements Action {
    private final String type = "filter";
    private final ActionFilterParams params;

    public ActionFilter(ActionFilterParams params) {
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
        return this.params.predicate().filter(this.params.t());
    }

    public static Action build(ActionConfig actionConfig, Map<String, Table> resultTables) {

        Table table = resultTables.get((String) actionConfig.params().get("table"));
        List<Class> columns = (List<Class>) actionConfig.params().get("keep");
        boolean reverse = (boolean) actionConfig.params().get("reverse");

        if (table == null || columns == null) {
            return null;
        }
        return new ActionFilter(new ActionFilterParams(table, new ColumnTypeFilter(columns, reverse)));

    }
}