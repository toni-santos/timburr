package pt.up.fe.els2024.frontend;

import com.fasterxml.jackson.databind.ObjectMapper;
import pt.up.fe.els2024.semanticModel.Config;

import java.io.File;
import java.io.IOException;
import java.util.Map;

public class ConfigLoader {
    private final Map<String,ConfigParser> map;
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
    };

    public Config load(String path) {
        String extension = getFileExtension(path);
        ConfigParser parser = getCorrectParser(extension);
        if (parser == null) {
            return null;
        }
        return parser.parse(path);
    }
}
