package pt.up.fe.els2024.frontend;

import com.fasterxml.jackson.databind.ObjectMapper;
import pt.up.fe.els2024.semanticModel.Config;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;

public class ConfigLoader {
    private final Map<String,ConfigParser> map;
    private final ObjectMapper objectMapper = new ObjectMapper();
    public ConfigLoader(Map<String,ConfigParser> map) {
        this.map = map;

    }

    private ConfigParser getCorrectParser(String extension){
        if (this.map.containsKey(extension)) {
            return this.map.get(extension);
        }
        return null;
    }
    private String getFileExtension(String path) {
        int i = path.lastIndexOf('.');

        if (i != -1)
            return path.substring(i+1);

        return "";
    }

    public Config load(String path) throws IOException {
        String extension = getFileExtension(path);
        ConfigParser parser = getCorrectParser(extension);
        if (parser == null) {
            return null;
        }
        String content = Files.readString(Paths.get(path), StandardCharsets.UTF_8);
        return parser.parse(content);
    }

    public Config load(Map<String, Object> config, String ext) throws IOException {
        ConfigParser parser = getCorrectParser(ext);
        if (parser == null) {
            return null;
        }
        String content = objectMapper.writeValueAsString(config);
        return parser.parse(content);
    }
}
