package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.Table;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActionMax implements Action {
    private final String type = "max";
    private final ActionMaxParams params;

    public String getType() {return type;}
    public ActionParams getParams() {return params;}

    public ActionMax(ActionMaxParams params){
        this.params = params;
    }

    @Override
    public Table run() {
        //var column = this.params.table().getColumn(this.params.column()).stream().map(Integer::parseInt).toList();
        List<Double> column = this.params.table().getColumn(this.params.column()).stream()
                .map(value -> {
                    try {
                        double doubleValue = Double.parseDouble(value);
                        if (doubleValue == Math.floor(doubleValue)) return (double) ((int) doubleValue);
                        return doubleValue;
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Invalid numeric value: " + value);
                    }
                })
                .toList();
        int maxIdx = 0;

        for (int i = 0; i < column.size(); i++) {
            maxIdx = column.get(i) > column.get(maxIdx) ? i : maxIdx;
        }

        System.out.println("The max value of column " + this.params.column() + " is " + column.get(maxIdx) + " (item " + (maxIdx+1) +")");

        // Save in a table

        Map<String, List<String>> max_map = new HashMap<>();

        if (this.params.options().get("saveRow")) {
            for (var colName: this.params.table().getColumnList()) {
                List<String> value = new ArrayList<>();
                value.add(this.params.table().getColumn(colName).get(maxIdx));
                max_map.put(colName, value);
            }
            System.out.println();
            Table.fromMap(max_map).printTable();
        } else {
            List<String> max_column = new ArrayList<>();
            max_column.add(String.valueOf(column.get(maxIdx)));
            max_map.put(this.params.column() + " Max", max_column);
        }
        return Table.fromMap(max_map);
    }

    public static Action build(ActionConfig actionConfig, Map<String, Table> resultTables) {
        Table table = resultTables.get((String) actionConfig.params().get("table_id"));
        String column = (String) actionConfig.params().get("column");
        Map<String, Boolean> options = (Map<String, Boolean>) actionConfig.params().get("options");

        if (table == null || column == null || options == null) {
            return null;
        }

        ActionMaxParams params = new ActionMaxParams(table, column, options);

        return new ActionMax(params);
    }
}
