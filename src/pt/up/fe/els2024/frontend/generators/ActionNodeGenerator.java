package pt.up.fe.els2024.frontend.generators;

import pt.up.fe.els2024.ir.actions.ActionConfigAverage;
import pt.up.fe.els2024.ir.actions.ActionConfigAverageParams;
import pt.up.fe.els2024.frontend.nodes.ActionNode;
import pt.up.fe.els2024.frontend.nodes.Node;
import pt.up.fe.els2024.ir.actions.ActionConfig;

import java.util.Map;

public class ActionNodeGenerator implements NodeGenerator<ActionConfig> {
    @Override
    public ActionConfig generate(Node node) {
        ActionNode actionNode = (ActionNode) node;

        switch (actionNode.type()) {
            case "average":
                Map<String, Object> params = actionNode.params();
                ActionConfigAverageParams actionAverageParams =  new ActionConfigAverageParams(params.get("table_id").toString(), params.get("column").toString());
                return new ActionConfigAverage(actionAverageParams, actionNode.type());
        }
        return null;
    }
}
