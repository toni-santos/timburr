package pt.up.fe.els2024.frontend.generators;

import pt.up.fe.els2024.frontend.nodes.ActionNode;
import pt.up.fe.els2024.frontend.nodes.Node;
import pt.up.fe.els2024.ir.ActionConfig;

import java.util.Map;

public class ActionNodeGenerator implements NodeGenerator<ActionConfig> {
    @Override
    public ActionConfig generate(Node node) {
        ActionNode actionNode = (ActionNode) node;
        return new ActionConfig(actionNode.type(), actionNode.result_id(), actionNode.params());
    }
}
