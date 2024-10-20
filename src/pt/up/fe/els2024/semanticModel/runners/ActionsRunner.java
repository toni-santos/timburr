package pt.up.fe.els2024.semanticModel.runners;

import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.actions.Action;
import pt.up.fe.els2024.semanticModel.actions.ActionAverage;
import pt.up.fe.els2024.semanticModel.actions.ActionAverageParams;

import java.util.List;
import java.util.Map;

public class ActionsRunner {
    public Map<String, Table> run(List<ActionConfig> actions, Map<String, Table> result_tables) {
        for (int i = 0; i < actions.size(); i++) {
            Action action = configToAction(actions.get(i), result_tables);
            if (action == null) {
                System.out.println("Error - invalid action params");
                continue;
            }
            Table action_table = action.run();
            // Add the new table to the list of available tables
            // TODO: get better table id-ing
            result_tables.put(action.getType() + "_" + i, action_table);
        }

        return result_tables;
    }

    private Action configToAction(ActionConfig actionConfig, Map<String, Table> resultTables) {
        switch (actionConfig.type()) {
            case "average":
                Table table = resultTables.get((String) actionConfig.params().get("table_id"));
                String column = (String) actionConfig.params().get("column");
                if (table == null || column == null) {
                    return null;
                }
                ActionAverageParams params = new ActionAverageParams(table, column);
                return new ActionAverage(params);
        }

        return null;
    }

}
