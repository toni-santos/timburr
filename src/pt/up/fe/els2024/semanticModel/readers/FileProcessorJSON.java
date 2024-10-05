package pt.up.fe.els2024.semanticModel.readers;

import org.json.JSONObject;
import org.json.JSONTokener;
import pt.up.fe.els2024.RowProcessor;
import pt.up.fe.els2024.frontend.RowProcessor;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class FileProcessorJSON implements FileProcessor {
    private String directoryPath;
    private String key;
    private List<RowProcessor> rowProcessors;
    private List<String> header;

    public FileProcessorJSON(String directoryPath, String key) {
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
                if (file.isFile() && file.getName().endsWith(".json")) {
                    try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                        StringBuilder jsonContent = new StringBuilder();
                        String line;
                        while ((line = reader.readLine()) != null) jsonContent.append(line);

                        JSONObject jsonObject = new JSONObject(new JSONTokener(jsonContent.toString()));

                        if (jsonObject.has(key)) {
                            JSONObject selectedObject = jsonObject.getJSONObject(key);

                            Map<String, Object> selectedMap = jsonToMap(selectedObject);
                            selectedMap = setFirstColumn(selectedMap, "File Name", file.getName());

                            RowProcessor rowProcessor = new RowProcessor(file.getName(), selectedMap);
                            rowProcessors.add(rowProcessor);

                            if (header == null) {
                                header = new ArrayList<>(selectedMap.keySet());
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

    private Map<String, Object> jsonToMap(JSONObject jsonObject) {
        Map<String, Object> map = new HashMap<>();
        for (String key : jsonObject.keySet()) {
            Object value = jsonObject.get(key);
            value = escapeSpecialCharacters(value.toString());
            map.put(key, value);
        }
        return map;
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
