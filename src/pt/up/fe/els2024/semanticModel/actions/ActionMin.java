package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.Table;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActionMin implements Action {

    private final String type = "min";
    private final ActionMinParams params;

    public String getType() {return type;}
    public ActionParams getParams() {return params;}

    public ActionMin(ActionMinParams params){
        this.params = params;
    }

    @Override
    public Table run() {
        var column = this.params.table().getColumn(this.params.column()).stream()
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
        int minIdx = 0;

        for (int i = 0; i < column.size(); i++) {
            minIdx = column.get(i) < column.get(minIdx) ? i : minIdx;
        }

        System.out.println("The min value of column " + this.params.column() + " is " +
                (column.get(minIdx) % 1 == 0 ? String.valueOf(column.get(minIdx).intValue()) : column.get(minIdx)) +
                " (item " + (minIdx + 1) + ")");
        // Save in a table
        Map<String, List<String>> min_map = new HashMap<>();

        if (this.params.options().get("saveRow")) {
            for (var colName: this.params.table().getColumnList()) {
                List<String> value = new ArrayList<>();
                value.add(this.params.table().getColumn(colName).get(minIdx));
                min_map.put(colName, value);
            }
            System.out.println();
            Table.fromMap(min_map).printTable();
            System.out.println();

        } else {
            List<String> min_column = new ArrayList<>();
            min_column.add(String.valueOf(column.get(minIdx)));
            min_map.put(this.params.column() + " Max", min_column);
        }

        return Table.fromMap(min_map);
    }

    public static Action build(ActionConfig actionConfig, Map<String, Table> resultTables) {
        Table table = resultTables.get((String) actionConfig.params().get("table_id"));
        String column = (String) actionConfig.params().get("column");
        Map<String, Boolean> options = (Map<String, Boolean>) actionConfig.params().get("options");

        if (table == null || column == null || options == null) {
            return null;
        }

        ActionMinParams params = new ActionMinParams(table, column, options);

        return new ActionMin(params);
    }
}
