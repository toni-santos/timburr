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
import pt.up.fe.els2024.semanticModel.writers.WriterCSV;
import pt.up.fe.specs.util.SpecsIo;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class Main {
    static public Map<String, ConfigParser> frontendMappings() {
        return Map.of("json", new ConfigJSONParser(), "yaml", new ConfigYAMLParser());
    }


    public static void main(String[] args) throws Exception {
        BiConsumer<Table, String> saveToCSV = (table, filePath) -> new WriterCSV().write(table, filePath);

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
        Function<String, String> fileContent = SpecsIo::getResource;
        Function<String, Function<String, String>> fileContentDir = (dir) -> (path) -> SpecsIo.getResource(dir + path);

        Config jsonConfig = loadConfig.apply("./src/resources/new_config.json");
        Config yamlConfig = loadConfig.apply("./src/resources/new_config.yaml");

        System.out.println("\nLoaded Configs!\n");

        String directory = "resources/source_files/";
        var fromSources = fileContentDir.apply(directory);
        Reader jsonReader = new JSONReader();

        Table jsonTable = jsonReader.read(fromSources.apply("decision_tree_1.json"), "/params");
        Table jsonTable2 = jsonReader.read(fromSources.apply("decision_tree_2.json"), "/params");
        var result = Table.union(List.of(jsonTable, jsonTable2));

        result.printTable();


        saveToCSV.accept(jsonTable, "output_json.csv");


        /*
        FileProcessorYAML yamlProcessor = new FileProcessorYAML(directory, key);
        List<RowProcessor> yamlRowProcessors = yamlProcessor.getRowProcessors();
        Table yamlTable = new Table(yamlProcessor.getHeader());

        saveToCSV.accept(yamlTable, "output_yaml.csv");

        var column = "Ccp Alpha";
        avgColumn.accept(yamlTable, column);
        avgColumn.accept(jsonTable, column);
*/
//        System.out.println(jsonTable.getColumn("Ccp Alpha"));
//        System.out.println(yamlTable.getRow(1));
//        System.out.println("Average of column Ccp Alpha (JSON): " + jsonTable.columnAvg(jsonTable.getColumn("Ccp Alpha")));
//        System.out.println("Average of column Ccp Alpha (YAML): " + yamlTable.columnAvg(yamlTable.getColumn("Ccp Alpha")));
//        System.out.println(jsonTable.getRow("decision_tree_3.json"));
    }
}