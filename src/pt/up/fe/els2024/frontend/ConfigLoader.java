package pt.up.fe.els2024.frontend;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import pt.up.fe.els2024.semanticModel.Config;

import java.io.File;
import java.io.IOException;

public class ConfigLoader implements FileLoader {
    public Config config;
    private final String configPath;

    public ConfigLoader(String configPath) {
        this.configPath = configPath;
    }

    public Config load() throws IOException {
        Config config;
        ObjectMapper mapper = new ObjectMapper();

        switch (getFileExtension(this.configPath)) {
            case "json":
                mapper = new ObjectMapper();
                break;
            case "yaml":
                mapper = new ObjectMapper(new YAMLFactory());
                break;
            default:
                break;
        }

        config = mapper.readValue(new File(this.configPath), Config.class);
//        Map<String, ActionParaneter> map = new HashMap<>();
//
//        for (ConfigAction configAction : config.getActions()) {
//            map.get(ConfigAction.TYPE)::par
//        }

        return config;
    }

    public Config getConfig() {
        return config;
    }
}
