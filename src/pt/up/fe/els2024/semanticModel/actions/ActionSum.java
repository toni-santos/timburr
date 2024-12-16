package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.Table;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActionSum implements Action {

    private final String type = "sum";
    private final ActionSumParams params;

    public ActionSum(ActionSumParams params){
        this.params = params;
    }

    public String getType() {return type;}
    public ActionParams getParams() {return params;}

    @Override
    public Table run() {
        double sum = 0.0;
        var column = this.params.table().getColumn(this.params.column());

        for (int i = 1; i < column.size(); i++) {
            Object value = column.get(i);
            try {
                double numericValue = Double.parseDouble(value.toString().trim());
                sum += numericValue;
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Non-numeric value found: " + value);
            }
        }

        System.out.println("The sum of column " + this.params.column() + " is " + sum);

        // Save in a table
        List<String> sum_column = new ArrayList<>();
        sum_column.add(String.valueOf(sum));
        Map<String, List<String>> sum_map = new HashMap<>();
        sum_map.put(this.params.column() + " Average", sum_column);

        return Table.fromMap(sum_map);
    }

    public static Action build(ActionConfig actionConfig, Map<String, Table> resultTables) {
        Table table = resultTables.get((String) actionConfig.params().get("table_id"));
        String column = (String) actionConfig.params().get("column");
        if (table == null || column == null) {
            return null;
        }
        ActionSumParams params = new ActionSumParams(table, column);
        return new ActionSum(params);
    }
}
