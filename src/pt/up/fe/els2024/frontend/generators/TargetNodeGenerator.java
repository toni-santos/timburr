package pt.up.fe.els2024.frontend.generators;

import pt.up.fe.els2024.frontend.nodes.TargetNode;
import pt.up.fe.els2024.semanticModel.Target;

public class TargetNodeGenerator implements NodeGenerator<Target> {
    public Target generate(TargetNode targetNode) {
        return new Target(targetNode.path(), targetNode.id(), targetNode.extensions());
    }
}
