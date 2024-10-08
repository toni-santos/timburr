package pt.up.fe.els2024.frontend;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import pt.up.fe.els2024.frontend.generators.ConfigGenerator;
import pt.up.fe.els2024.frontend.generators.NodeConfigGenerator;
import pt.up.fe.els2024.frontend.nodes.ConfigNode;
import pt.up.fe.els2024.semanticModel.Config;

import java.util.List;

public class ConfigYAMLParser implements ConfigParser {
    @Override
    public Config parse(String yaml) {
        var mapper = new ObjectMapper(new YAMLFactory());
        try {
            var nodeTree = mapper.readValue(yaml, ConfigNode.class);
            System.out.println(nodeTree);
            ConfigGenerator g = new NodeConfigGenerator(nodeTree);
            return g.getConfig();
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<ParserError> getErrors() {
        return null;
    }
}
