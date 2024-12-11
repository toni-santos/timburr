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
        var keyList = params.table().getColumn(params.column());

        // sorting
        // TODO: sort original list
        Map<Object, Integer> orderMap = new HashMap<>();
        for (int i = 0; i < keyList.size(); i++) {
            orderMap.put(keyList.get(i), i);
        }

        Map<String, List<Object>> sort_map = new HashMap<>();
        var matrix = params.table().getMatrix();

        for (int i = 0; i < matrix.size(); i++) {
            List<Object> list = matrix.get(i);
            list.sort(Comparator.comparingInt(o -> orderMap.getOrDefault(o, Integer.MAX_VALUE)));
            sort_map.put(params.table().getHeader().get(i), list);
        }

        // get sublist and kept columns
        Map<String, List<Object>> sub_map = new HashMap<>();
        for (Map.Entry<String, List<Object>> entry : sort_map.entrySet()) {
            if (params.keep().contains(entry.getKey())) {
                var subList = entry.getValue().subList(0, params.amount() - 1);
                if (params.reverse()) subList.reversed();
                sub_map.put(entry.getKey(), subList);
            }
        }

        // build weird table format
        Map<String, List<Object>> res_map = new HashMap<>();
        if (params.reverse()) {
            for (int i = 0; i < params.amount(); i++) {
                for (Map.Entry<String, List<Object>> entry : sort_map.entrySet()) {
                    res_map.put(entry.getKey() + " #" + i, List.of(entry.getValue().get(i)));
                }
            }
        } else {
            for (int i = params.amount() - 1; i > 0; i--) {
                for (Map.Entry<String, List<Object>> entry : sort_map.entrySet()) {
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
