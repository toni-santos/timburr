package pt.up.fe.els2024.semanticModel.runners;

import pt.up.fe.els2024.ir.Options;
import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.actions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ActionsRunner extends Runner {
    public ActionsRunner(Options options) {
        super(options);
    }

    public Map<String, Table> run(List<ActionConfig> actions, Map<String, Table> result_tables) {
        for (var actionConfig: actions) {
            // Setup
            // Run the action
            Action action = configToAction(actionConfig, result_tables);
            if (action == null) {
                result_tables.put(actionConfig.result_id(), new Table());
                System.out.println("Error - invalid action params");
                continue;
            }

            Table action_table = action.run();
            // Add the new table to the list of available tables
            result_tables.put(actionConfig.result_id(), action_table);
        }

        return result_tables;
    }

    private Action configToAction(ActionConfig actionConfig, Map<String, Table> resultTables) {
        return switch (actionConfig.type()) {
            case "average" -> ActionAverage.build(actionConfig, resultTables);
            case "sum" -> ActionSum.build(actionConfig, resultTables);
            case "max" -> ActionMax.build(actionConfig, resultTables);
            case "min" -> ActionMin.build(actionConfig, resultTables);
            case "join" -> ActionJoin.build(actionConfig, resultTables);
            case "filter" -> ActionFilter.build(actionConfig,resultTables);
            case "select" -> ActionSelect.build(actionConfig,resultTables);
            case "at" -> ActionAt.build(actionConfig,resultTables);
            case "drop" -> ActionDrop.build(actionConfig, resultTables);
            case "compute" -> ActionCompute.build(actionConfig, resultTables);
            case "rename" -> ActionRename.build(actionConfig, resultTables);
            case "topx" -> ActionTopX.build(actionConfig, resultTables);
            case "sort" -> ActionSort.build(actionConfig, resultTables);
            default -> throw new IllegalStateException("Unexpected value: " + actionConfig.type());
        };

    }

}
