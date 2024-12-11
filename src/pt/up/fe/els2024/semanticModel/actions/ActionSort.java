package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.Table;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActionSort implements Action {
    private final String type = "sort";
    private final ActionSortParams params;

    public String getType() {return type;}

    public ActionParams getParams() {return params;}

    public ActionSort(ActionSortParams params){
        this.params = params;
    }

    @Override
    public Table run() {
        var keyList = params.table().getColumn(params.column());

        // TODO: sort original list
        Map<Object, Integer> orderMap = new HashMap<>();
        for (int i = 0; i < keyList.size(); i++) {
            orderMap.put(keyList.get(i), i);
        }

        Map<String, List<Object>> res_map = new HashMap<>();
        var matrix = params.table().getMatrix();

        for (int i = 0; i < matrix.size(); i++) {
            List<Object> list = matrix.get(i);
            list.sort(Comparator.comparingInt(o -> orderMap.getOrDefault(o, Integer.MAX_VALUE)));
            res_map.put(params.table().getHeader().get(i), list);
        }
        return Table.fromMap(res_map);
    }

    public static Action build(ActionConfig actionConfig, Map<String, Table> resultTables) {
        Table table = resultTables.get((String) actionConfig.params().get("table_id"));
        String column = (String) actionConfig.params().get("column");
        Boolean reverse = (Boolean) actionConfig.params().get("reverse");

        if (table == null || column == null || reverse == null) {
            return null;
        }

        ActionSortParams params = new ActionSortParams(table, column, reverse);

        return new ActionSort(params);
    }

}
