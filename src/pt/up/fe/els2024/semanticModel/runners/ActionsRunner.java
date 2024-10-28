package pt.up.fe.els2024.semanticModel.runners;

import pt.up.fe.els2024.ir.Options;
import pt.up.fe.els2024.ir.actions.ActionConfig;
import pt.up.fe.els2024.ir.actions.ActionConfigAverage;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.actions.Action;
import pt.up.fe.els2024.semanticModel.actions.ActionAverage;
import pt.up.fe.els2024.semanticModel.actions.ActionAverageParams;

import java.util.List;
import java.util.Map;

public class ActionsRunner extends Runner {
    public ActionsRunner(Options options) {
        super(options);
    }

    public Map<String, Table> run(List<ActionConfig> actions, Map<String, Table> result_tables) {
        for (var actionConfig: actions) {
            Action action = configToAction(actionConfig, result_tables);
            action.run();
        }
        // TODO: change/add to result_tables
        return result_tables;
    }

    private Action configToAction(ActionConfig actionConfig, Map<String, Table> resultTables) {
        switch (actionConfig.getType()) {
            case "average":
                ActionConfigAverage actionConfigAverage = (ActionConfigAverage) actionConfig;
                return new ActionAverage(new ActionAverageParams(resultTables.get(actionConfigAverage.params().table_id()), actionConfigAverage.params().column()));
        }
        return null;
    }

}
