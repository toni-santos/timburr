package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.Table;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActionCompute implements Action {
    private final String type = "compute";
    private final ActionComputeParams params;

    public String getType() {return type;}
    public ActionParams getParams() {return params;}

    public ActionCompute(ActionComputeParams params){
        this.params = params;
    }

    @Override
    public Table run() {
        Map<String,Object> value = new HashMap<>();
        for (var col: params.table().colInfo.entrySet()) {
            if (col.getValue().type == Integer.class) {
                Double res = 0.0;
                Table t;
                switch (params.type()) {
                    case "min":
                        t = new ActionMin(new ActionMinParams(params.table(), col.getKey(),Map.of("saveRow", false))).run();
                        res = (Double) t.getMatrix().get(0).get(0);
                        value.put(col.getValue().name, res);
                        break;
                    case "max":
                        t = new ActionMax(new ActionMaxParams(params.table(), col.getKey(),Map.of("saveRow", false))).run();
                        res = (Double) t.getMatrix().get(0).get(0);
                        value.put(col.getValue().name, res);
                        break;
                    case "average":
                        t = new ActionAverage(new ActionAverageParams(params.table(), col.getKey())).run();
                        res = (Double) t.getMatrix().get(0).get(0);
                        value.put(col.getValue().name, res);
                        break;
                    default:
                        return Table.fromMap(Map.of());
                }
            } else {
                value.put(col.getValue().name, null);
            }
        }

        Map<String, List<Object>> res_map = new HashMap<>();
        for (var colName : params.table().getHeader()) {
            params.table().getColumn(colName).add(value.get(colName));
            res_map.put(colName, params.table().getColumn(colName));
        }

        return Table.fromMap(res_map);
    }

    public static Action build(ActionConfig actionConfig, Map<String, Table> resultTables) {
        Table table = resultTables.get((String) actionConfig.params().get("table_id"));
        String type = (String) actionConfig.params().get("type");

        if (table == null || type == null) {
            return null;
        }

        ActionComputeParams params = new ActionComputeParams(table, type);

        return new ActionCompute(params);
    }
}
