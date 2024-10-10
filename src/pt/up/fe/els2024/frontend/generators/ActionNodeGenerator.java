package pt.up.fe.els2024.frontend.generators;

import pt.up.fe.els2024.frontend.nodes.ActionNode;
import pt.up.fe.els2024.frontend.nodes.Node;
import pt.up.fe.els2024.semanticModel.actions.Action;
import pt.up.fe.els2024.semanticModel.actions.ActionAverage;
import pt.up.fe.els2024.semanticModel.actions.ActionAverageParams;

import java.util.Map;

public class ActionNodeGenerator implements NodeGenerator<Action> {
    @Override
    public Action generate(Node node) {
        ActionNode actionNode = (ActionNode) node;

        switch (actionNode.type()) {
            case "average":
                return null;
                /*
                TODO: Fix table action params (take in table_id and get the corresponding Table)
                Map<String, Object> params = actionNode.params();
                ActionAverageParams actionAverageParams =  new ActionAverageParams(params.get("table_id").toString(), params.get("column").toString());
                return new ActionAverage(actionAverageParams);
                */
        }
        return null;
    }
}
