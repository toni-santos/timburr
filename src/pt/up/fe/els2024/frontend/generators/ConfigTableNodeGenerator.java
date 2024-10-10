package pt.up.fe.els2024.frontend.generators;

import pt.up.fe.els2024.frontend.nodes.Node;
import pt.up.fe.els2024.frontend.nodes.TableNode;
import pt.up.fe.els2024.semanticModel.Column;
import pt.up.fe.els2024.semanticModel.ConfigTable;

import java.util.List;

public class ConfigTableNodeGenerator implements NodeGenerator<ConfigTable> {
    @Override
    public ConfigTable generate(Node node) {
        TableNode tableNode = (TableNode) node;
        List<Column> columns = tableNode.columns().stream().map(source -> {
                    return new ColumnNodeGenerator().generate(source);
                }
        ).toList();

        return new ConfigTable(tableNode.id(), columns);
    }
}
