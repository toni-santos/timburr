package pt.up.fe.els2024.frontend.generators;

import pt.up.fe.els2024.ir.Options;
import pt.up.fe.els2024.ir.actions.ActionConfig;
import pt.up.fe.els2024.frontend.nodes.ConfigNode;
import pt.up.fe.els2024.frontend.nodes.Node;
import pt.up.fe.els2024.semanticModel.Config;
import pt.up.fe.els2024.ir.ConfigTable;
import pt.up.fe.els2024.ir.Source;
import pt.up.fe.els2024.ir.Target;

import java.util.List;
import java.util.Map;

public class ConfigNodeGenerator implements NodeGenerator<Config> {
    @Override
    public Config generate(Node node) {
        ConfigNode configNode = (ConfigNode) node;
        List<Source> sources = configNode.sources().stream().map(source -> {
                    return new SourceNodeGenerator().generate(source);
                }
        ).toList();

        List<Target> targets = configNode.targets().stream().map(target -> {
                    return new TargetNodeGenerator().generate(target);
                }
        ).toList();

        List<ConfigTable> tables = configNode.tables().stream().map(table -> {
                    return new ConfigTableNodeGenerator().generate(table);
                }
        ).toList();

        List<ActionConfig> actions = configNode.actions().stream().map(action -> {
                    return new ActionNodeGenerator().generate(action);
                }
        ).toList();

        Options options = new Options(configNode.options());

        return new Config(sources, targets, tables, actions, options);
    }
}
