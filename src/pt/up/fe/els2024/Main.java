package pt.up.fe.els2024;

import pt.up.fe.els2024.frontend.ConfigJSONParser;
import pt.up.fe.els2024.frontend.ConfigLoader;
import pt.up.fe.els2024.frontend.ConfigParser;
import pt.up.fe.els2024.frontend.ConfigYAMLParser;
import pt.up.fe.els2024.semanticModel.actions.Action;
import pt.up.fe.els2024.semanticModel.actions.ActionAverage;
import pt.up.fe.els2024.semanticModel.actions.ActionAverageParams;
import pt.up.fe.els2024.semanticModel.readers.FileProcessorJSON;
import pt.up.fe.els2024.semanticModel.readers.FileProcessorYAML;
import pt.up.fe.els2024.semanticModel.Config;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.readers.RowProcessor;
import pt.up.fe.els2024.semanticModel.writers.WriterCSV;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class Main {
    static public Map<String, ConfigParser> frontendMappings() {
        return Map.of( "json", new ConfigJSONParser(), "yaml", new ConfigYAMLParser());
    }
    public static void main(String[] args) throws Exception {
        BiConsumer<Table,String> saveToCSV = (table, filePath) ->  new WriterCSV().write(table, filePath);
        BiConsumer<Table,String> avgColumn = (table,column) ->  {
            var params = new ActionAverageParams(table,column);
            Action action = new ActionAverage(params);
            action.run();

        };

        var configLoader = new ConfigLoader(frontendMappings());
        String directory = "./src/resources/source_files";
        String configPath = "./src/resources/config.json";
        String key = "params";

        Config config = configLoader.load(configPath);
        //System.out.println(config.getActions().get(0).getParameters());

        FileProcessorJSON jsonProcessor = new FileProcessorJSON(directory, key);
        // The processor should output a table, the table should not be aware of the processor
        List<RowProcessor> jsonRowProcessors = jsonProcessor.getRowProcessors();
        Table jsonTable = new Table(jsonProcessor.getHeader());
        jsonTable.printTable();
        saveToCSV.accept(jsonTable,"output_json.csv");


        FileProcessorYAML yamlProcessor = new FileProcessorYAML(directory, key);
        List<RowProcessor> yamlRowProcessors = yamlProcessor.getRowProcessors();
        Table yamlTable = new Table(yamlProcessor.getHeader());

        saveToCSV.accept(yamlTable,"output_yaml.csv");

        var column = "Ccp Alpha";
        avgColumn.accept(yamlTable,column);
        avgColumn.accept(jsonTable,column);

//        System.out.println(jsonTable.getColumn("Ccp Alpha"));
//        System.out.println(yamlTable.getRow(1));
//        System.out.println("Average of column Ccp Alpha (JSON): " + jsonTable.columnAvg(jsonTable.getColumn("Ccp Alpha")));
//        System.out.println("Average of column Ccp Alpha (YAML): " + yamlTable.columnAvg(yamlTable.getColumn("Ccp Alpha")));
//        System.out.println(jsonTable.getRow("decision_tree_3.json"));
    }
}