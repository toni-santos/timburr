package pt.up.fe.els2024.frontend.generators;

import pt.up.fe.els2024.frontend.nodes.Node;
import pt.up.fe.els2024.frontend.nodes.SourceNode;
import pt.up.fe.els2024.semanticModel.Source;

public class SourceNodeGenerator implements NodeGenerator<Source> {
    @Override
    public Source generate(Node node) {
        SourceNode sourceNode = (SourceNode) node;
        return new Source(sourceNode.path(), sourceNode.ids());
    }
}
