package pt.up.fe.els2024;

import pt.up.fe.els2024.frontend.ConfigJSONParser;
import pt.up.fe.els2024.frontend.ConfigParser;
import pt.up.fe.els2024.frontend.ConfigYAMLParser;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.actions.Action;
import pt.up.fe.els2024.semanticModel.actions.ActionAverage;
import pt.up.fe.els2024.semanticModel.actions.ActionAverageParams;
import pt.up.fe.els2024.semanticModel.readers.JSONReader;
import pt.up.fe.els2024.semanticModel.readers.Reader;
import pt.up.fe.els2024.semanticModel.readers.YAMLReader;
import pt.up.fe.specs.util.SpecsIo;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class Main {

    static Function<String, Function<String, String>> fileContentDir = (dir) -> (path) -> SpecsIo.getResource(dir + path);
    static String directory = "resources/source_files/";
    static Function<String, String> fromSources = fileContentDir.apply(directory);

    static Reader getReaderFromSource(String path) {

        // TODO: abstract this into a class similar to the config loader
        var ext = SpecsIo.getExtension(path);
        if (ext.equals("json")) {
            return new JSONReader();
        } else if (ext.equals("yaml")) {
            return new YAMLReader();
        }
        return null;
    }

    static public Map<String, ConfigParser> frontendMappings() {
        return Map.of("json", new ConfigJSONParser(), "yaml", new ConfigYAMLParser());
    }


    public static void main(String[] args) throws Exception {

        BiConsumer<Table, String> avgColumn = (table, column) -> {
            var params = new ActionAverageParams(table, column);
            Action action = new ActionAverage(params);
            action.run();

        };

        // var configLoader = new ConfigLoader(frontendMappings());

        // Config jsonConfig = configLoader.load("./src/resources/config.json");

        // jsonConfig.run();

        experiment();
    }

    public static void experiment() {

        var t = new Table();
        t.addColumn("id", List.of(1, 2, 3));

        var s = new Table();
        s.addColumn("id", List.of(4, 5, 6));
        var u = Table.union(List.of(t, s));

    }

}