package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.Table;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActionTopX implements Action {
    private final String type = "topx";
    private final ActionTopXParams params;

    public String getType() {return type;}

    public ActionParams getParams() {return params;}

    public ActionTopX(ActionTopXParams params){
        this.params = params;
    }

    @Override
    public Table run() {
        // sorting
        var sorted = new ActionSort(new ActionSortParams(params.table(), params.column(), false)).run();

        // get sublist of "kept" columns
        Map<String, List<Object>> sub_map = new HashMap<>();
        for (String colName : sorted.getHeader()) {
            if (params.keep().contains(colName)) {
                var subList = params.table().getColumn(colName).subList(0, params.amount() - 1);
                if (params.reverse()) subList.reversed();
                sub_map.put(colName, subList);
            }
        }

        // build weird table format
        Map<String, List<Object>> res_map = new HashMap<>();
        if (params.reverse()) {
            for (int i = 0; i < params.amount(); i++) {
                for (Map.Entry<String, List<Object>> entry : sub_map.entrySet()) {
                    res_map.put(entry.getKey() + " #" + i, List.of(entry.getValue().get(i)));
                }
            }
        } else {
            for (int i = params.amount() - 1; i > 0; i--) {
                for (Map.Entry<String, List<Object>> entry : sub_map.entrySet()) {
                    res_map.put(entry.getKey() + " #" + i + 1, List.of(entry.getValue().get(i)));
                }
            }
        }

        return Table.fromMap(res_map);
    }

    public static Action build(ActionConfig actionConfig, Map<String, Table> resultTables) {
        Table table = resultTables.get((String) actionConfig.params().get("table_id"));
        String column = (String) actionConfig.params().get("column");
        Integer amount = (Integer) actionConfig.params().get("amount");
        List<String> keep = (List<String>) actionConfig.params().get("keep");
        Boolean reverse = (Boolean) actionConfig.params().get("reverse");

        if (table == null || column == null || amount == null  || reverse == null || keep == null) {
            return null;
        }

        ActionTopXParams params = new ActionTopXParams(table, column, keep, amount, reverse);

        return new ActionTopX(params);
    }

}
