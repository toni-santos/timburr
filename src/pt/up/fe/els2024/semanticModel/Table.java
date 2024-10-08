package pt.up.fe.els2024.semanticModel;

import java.util.*;

public class Table {

    private Map<String,List<String>> m;

    public static Table fromMap(Map<String,List<String>> map){
        var t = new Table(new ArrayList<>(map.keySet()));
        for (var col : map.keySet()) {
            t.m.put(col,map.get(col));
        }
        return t;
    }

    public Set<String> getHeader() {
        return m.keySet();
    }
    public Table(List<String> columns) {
        this.m = new HashMap<>();
        for (var col : columns){
            this.m.put(col,new ArrayList<>());
        }
    }

    public static Table union(List<Table> tables){
        if (tables.isEmpty()){
            return null;
        }
        boolean allEqualHeaders = true;
        for(int i = 1; i < tables.size(); i++){
            var areEquals = tables.get(i).getHeader().equals(tables.get(i-1).getHeader());
            allEqualHeaders = allEqualHeaders && areEquals;
        }

        if (! allEqualHeaders) {
            return null;
        }

        Map<String,List<String>> map = new HashMap<>();
        for (var colName : tables.get(0).getHeader()){
            List<String> colUnion = new ArrayList<>();
            for (var table : tables){
                colUnion.addAll(table.getColumn(colName));
            }
            map.put(colName,colUnion);
        }
        return Table.fromMap(map);
    }

    public void printTable() {
        for (var col: this.m.keySet() ) {
            System.out.printf("%s | ",col);
            System.out.println(this.m.get(col));
        }

    }

    public List<String> getColumn(String columnName) {
        if (!this.m.containsKey(columnName)) {
            return null;
        }
        return this.m.get(columnName);
    }

}