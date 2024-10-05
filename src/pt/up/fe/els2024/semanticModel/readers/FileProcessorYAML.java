package pt.up.fe.els2024.semanticModel.readers;

import org.yaml.snakeyaml.Yaml;
import pt.up.fe.els2024.RowProcessor;
import pt.up.fe.els2024.frontend.RowProcessor;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class FileProcessorYAML implements FileProcessor {
    private String directoryPath;
    private String key;
    private List<RowProcessor> rowProcessors;
    private List<String> header;

    public FileProcessorYAML(String directoryPath, String key) {
        this.directoryPath = directoryPath;
        this.key = key;
        this.rowProcessors = new ArrayList<>();
        this.header = null;
        processFiles();
    }

    @Override
    public void processFiles() {
        File dir = new File(directoryPath);
        if (dir.isDirectory()) {
            for (File file : Objects.requireNonNull(dir.listFiles())) {
                if (file.isFile() && file.getName().endsWith(".yaml")) {
                    try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                        Yaml yaml = new Yaml();
                        Map<String, Object> yamlContent = yaml.load(reader);

                        if (yamlContent.containsKey(key)) {
                            Map<String, Object> selectedObject = (Map<String, Object>) yamlContent.get(key);

                            Map<String, Object> flatMap = flattenMap("", selectedObject, new LinkedHashMap<>());
                            flatMap = setFirstColumn(flatMap, "File Name", file.getName());

                            RowProcessor rowProcessor = new RowProcessor(file.getName(), flatMap);
                            rowProcessors.add(rowProcessor);

                            if (header == null) {
                                header = new ArrayList<>(flatMap.keySet());
                                header = formatHeader(header);
                            }
                        } else {
                            System.out.println("Key '" + key + "' not found in file: " + file.getName());
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        } else {
            System.out.println(directoryPath + " is not a directory.");
        }
    }


    private Map<String, Object> flattenMap(String prefix, Map<String, Object> map, Map<String, Object> flatMap) {
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
            if (entry.getValue() instanceof List<?>) {

                String listAsString = escapeSpecialCharacters(entry.getValue().toString());
                map.put(entry.getKey(), listAsString);
            }
            if (entry.getValue() instanceof Map) flattenMap(key, (Map<String, Object>) entry.getValue(), flatMap);
            else flatMap.put(key, entry.getValue());
        }
        return flatMap;
    }

    @Override
    public List<RowProcessor> getRowProcessors() {
        return rowProcessors;
    }

    @Override
    public List<String> getHeader() {
        return header;
    }
}
