package pt.up.fe.els2024.semanticModel.readers;

import pt.up.fe.els2024.semanticModel.Table;

public class YAMLReader implements Reader {
    @Override
    public Table read(String content, String location) {
        /**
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
        */
        return null;
    }
}
