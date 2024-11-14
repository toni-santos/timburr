package pt.up.fe.els2024.frontend.generators;

import pt.up.fe.els2024.frontend.nodes.ColumnNode;
import pt.up.fe.els2024.frontend.nodes.Node;
import pt.up.fe.els2024.semanticModel.Column;

public class ColumnNodeGenerator implements NodeGenerator<Column> {
    @Override
    public Column generate(Node node) {
        ColumnNode columnNode = (ColumnNode) node;
        return new Column(columnNode.name(), columnNode.id(), columnNode.value(), columnNode.default_());
    }
}
