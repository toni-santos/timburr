package pt.up.fe.els2024.frontend.generators;

import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.ir.Options;
import pt.up.fe.els2024.frontend.nodes.ConfigNode;
import pt.up.fe.els2024.frontend.nodes.Node;
import pt.up.fe.els2024.semanticModel.Config;
import pt.up.fe.els2024.ir.ConfigTable;
import pt.up.fe.els2024.ir.Source;
import pt.up.fe.els2024.ir.Target;

import java.util.HashMap;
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

        List<ActionConfig> actions = configNode.actions() == null ?
                List.of() :
                configNode.actions().stream()
                        .map(action -> new ActionNodeGenerator().generate(action))
                        .toList();

        Options options;
        if (configNode.options() == null) {
            options = new Options(Map.of());
        } else {
            Map<String, Object> options_map = new HashMap<>();
            for (var option: configNode.options()) {
                options_map.put(option.keySet().stream().findFirst().get(), option.values().stream().findFirst().get());
            }
            options = new Options(options_map);
        }

        return new Config(sources, targets, tables, actions, options);
    }
}
