package pt.up.fe.els2024.frontend;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import pt.up.fe.els2024.frontend.generators.ConfigGenerator;
import pt.up.fe.els2024.frontend.generators.NodeConfigGenerator;
import pt.up.fe.els2024.frontend.nodes.ConfigNode;
import pt.up.fe.els2024.semanticModel.Config;

import java.util.List;

public class ConfigJSONParser implements ConfigParser {
    @Override
    public Config parse(String json) {
        var mapper = new ObjectMapper();
        try {
            var nodeTree = mapper.readValue(json, ConfigNode.class);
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
