package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.Table;

import java.util.*;

public class ActionSort implements Action {
    private final String type = "sort";
    private final ActionSortParams params;

    public String getType() {return type;}

    public ActionParams getParams() {return params;}

    public ActionSort(ActionSortParams params){
        this.params = params;
    }

    @Override
    public Table run() {
        var keyList = params.table().getColumn(params.column());

        // TODO: sort original list
        Class type = params.table().getColType(params.column());
        List<Integer> sortedIndices = getSortedIndices(keyList, type);

        Map<String, List<Object>> res_map = new HashMap<>();
        List<String> header = params.table().getHeader();

        // Iterate over each entry in the map
        for (var colName : header) {
            List<Object> originalList = params.table().getColumn(colName);
            List<Object> sortedList = new ArrayList<>(originalList.size());

            // Reorder the list according to sorted indices
            for (Integer index : sortedIndices) {
                if (index < originalList.size()) {
                    sortedList.add(originalList.get(index));
                }
            }

            // Add the sorted list to the new map
            res_map.put(colName, sortedList);
        }

        return Table.fromMap(res_map);
    }

    public static <T extends Comparable<T>> List<Integer> getSortedIndices(List<Object> list, Class<T> clazz) {     // Create a list of index-value pairs
        List<IndexValuePair<T>> indexValuePairs = new ArrayList<>();

        // Step 1: Create index-value pairs
        for (int i = 0; i < list.size(); i++) {
            Object obj = list.get(i);
            // Check if the object is an instance of the specified class
            if (clazz.isInstance(obj)) {
                T value = clazz.cast(obj);  // Safe cast
                indexValuePairs.add(new IndexValuePair<>(i, value));  // Pair index with value
            } else {
                throw new IllegalArgumentException("List contains elements that are not of type " + clazz.getName());
            }
        }

        // Step 2: Sort the list of pairs by values (sorting based on value)
        indexValuePairs.sort(Comparator.comparing(IndexValuePair::getValue));

        // Step 3: Extract the sorted indices
        List<Integer> sortedIndices = new ArrayList<>();
        for (IndexValuePair<T> pair : indexValuePairs) {
            sortedIndices.add(pair.getIndex());
        }

        return sortedIndices;
    }

    private static class IndexValuePair<T> {
        private final int index;
        private final T value;

        public IndexValuePair(int index, T value) {
            this.index = index;
            this.value = value;
        }

        public int getIndex() {
            return index;
        }

        public T getValue() {
            return value;
        }
    }

    public static Action build(ActionConfig actionConfig, Map<String, Table> resultTables) {
        Table table = resultTables.get((String) actionConfig.params().get("table_id"));
        String column = (String) actionConfig.params().get("column");
        Boolean reverse = (Boolean) actionConfig.params().get("reverse");

        if (table == null || column == null || reverse == null) {
            return null;
        }

        ActionSortParams params = new ActionSortParams(table, column, reverse);

        return new ActionSort(params);
    }

}
