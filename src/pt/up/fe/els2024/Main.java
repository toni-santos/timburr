package pt.up.fe.els2024;

import pt.up.fe.els2024.frontend.ConfigJSONParser;
import pt.up.fe.els2024.frontend.ConfigLoader;
import pt.up.fe.els2024.frontend.ConfigParser;
import pt.up.fe.els2024.frontend.ConfigYAMLParser;
import pt.up.fe.els2024.semanticModel.Config;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.actions.Action;
import pt.up.fe.els2024.semanticModel.actions.ActionAverage;
import pt.up.fe.els2024.semanticModel.actions.ActionAverageParams;
import pt.up.fe.els2024.semanticModel.readers.JSONReader;
import pt.up.fe.els2024.semanticModel.readers.Reader;
import pt.up.fe.els2024.semanticModel.readers.YAMLReader;
import pt.up.fe.els2024.semanticModel.writers.WriterCSV;
import pt.up.fe.specs.util.SpecsIo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class Main {

    static BiConsumer<Table, String> saveToCSV = (table, filePath) -> new WriterCSV().write(table, filePath);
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

        var configLoader = new ConfigLoader(frontendMappings());
        Function<String, Config> loadConfig = (path) -> {
            Config c = null;
            // TODO: remove
            try {
                c = configLoader.load(path);
            } catch (IOException e) {
                System.err.printf("Error loading %s", path);
            }
            if (c == null) {
                System.err.printf("Error loading %s", path);
            }
            return c;
        };

        // Config jsonConfig = loadConfig.apply("./src/resources/new_config.json");
        // Config yamlConfig = loadConfig.apply("./src/resources/new_config.yaml");

        var files = List.of("multiple.json", "multiple.yaml", "decision_tree_1.json", "decision_tree_1.yaml", "decision_tree_2.json", "decision_tree_2.yaml", "decision_tree_3.json", "decision_tree_3.yaml");
        experiment(files, "/params", "output.csv");
    }

    static void experiment(List<String> sources, String location, String destination) {

        List<Table> ts = new ArrayList<>();
        for (var source : sources) {
            Reader r = getReaderFromSource(source);
            if (r != null) {
                Table t = r.read(fromSources.apply(source), location);
                t.addColumn("File");
                t.fillColumn("File", source);
                ts.add(t);
            } else {
                System.err.printf("Don't know how to read table from %s", source);
            }
        }
        var res = Table.union(ts);
        saveToCSV.accept(res, destination);
    }
}