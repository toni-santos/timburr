package pt.up.fe.els2024;

import pt.up.fe.els2024.frontend.ConfigLoader;
import pt.up.fe.els2024.frontend.FileProcessorJSON;
import pt.up.fe.els2024.frontend.FileProcessorYAML;
import pt.up.fe.els2024.frontend.RowProcessor;
import pt.up.fe.els2024.semanticModel.Config;
import pt.up.fe.els2024.semanticModel.Table;

import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        String directory = "./src/resources/source_files";
        String configPath = "./src/resources/config.json";
        String key = "params";

        Config config = new ConfigLoader(configPath).load();
        System.out.println(config.getActions().get(0).getParameters());

        FileProcessorJSON jsonProcessor = new FileProcessorJSON(directory, key);
        List<RowProcessor> jsonRowProcessors = jsonProcessor.getRowProcessors();
        Table jsonTable = new Table(jsonProcessor.getHeader(), jsonRowProcessors);
        jsonTable.printTable();
        jsonTable.saveToCSV("output_json.csv");

        FileProcessorYAML yamlProcessor = new FileProcessorYAML(directory, key);
        List<RowProcessor> yamlRowProcessors = yamlProcessor.getRowProcessors();
        Table yamlTable = new Table(yamlProcessor.getHeader(), yamlRowProcessors);
        yamlTable.saveToCSV("output_yaml.csv");

//        System.out.println(jsonTable.getColumn("Ccp Alpha"));
//        System.out.println(yamlTable.getRow(1));
//        System.out.println("Average of column Ccp Alpha (JSON): " + jsonTable.columnAvg(jsonTable.getColumn("Ccp Alpha")));
//        System.out.println("Average of column Ccp Alpha (YAML): " + yamlTable.columnAvg(yamlTable.getColumn("Ccp Alpha")));
//        System.out.println(jsonTable.getRow("decision_tree_3.json"));
    }
}