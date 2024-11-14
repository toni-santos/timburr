package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.Table;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// TODO: how to pass on the value???
public class ActionAverage implements Action {

    private final String type = "average";
    private final ActionAverageParams params;

    public ActionAverage(ActionAverageParams params){
        this.params = params;
    }

    public String getType() {return type;}
    public ActionParams getParams() {return params;}

    @Override
    public Table run() {
        double average = 0;
        double sum = 0.0;
        int count = 0;
        var column = this.params.table().getColumn(this.params.column());

        for (int i = 1; i < column.size(); i++) {
            Object value = column.get(i);
            try {
                double numericValue = Double.parseDouble(value.toString().trim());
                sum += numericValue;
                count++;
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Non-numeric value found: " + value);
            }
        }

        if (count != 0) average = sum / count;
        System.out.println("The average of column " + this.params.column() + " is " + (average % 1 == 0 ? String.valueOf((int) average) : average));

        // Save in a table
        List<String> average_column = new ArrayList<>();
        average_column.add(String.valueOf(average));
        Map<String, List<String>> average_map = new HashMap<>();
        average_map.put(this.params.column() + " Average", average_column);

        return Table.fromMap(average_map);
    }

    public static Action build(ActionConfig actionConfig, Map<String, Table> resultTables) {
        Table table = resultTables.get((String) actionConfig.params().get("table_id"));
        String column = (String) actionConfig.params().get("column");
        if (table == null || column == null) {
            return null;
        }
        ActionAverageParams params = new ActionAverageParams(table, column);
        return new ActionAverage(params);
    }
}
