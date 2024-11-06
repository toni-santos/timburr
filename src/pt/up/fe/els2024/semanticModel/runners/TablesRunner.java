package pt.up.fe.els2024.semanticModel.runners;

import pt.up.fe.els2024.ir.ConfigTable;
import pt.up.fe.els2024.semanticModel.Column;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.readers.JSONReader;
import pt.up.fe.els2024.semanticModel.readers.Reader;
import pt.up.fe.els2024.semanticModel.readers.YAMLReader;
import pt.up.fe.specs.util.SpecsIo;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class TablesRunner {
    static private Reader getReaderFromSource(String path) {
        var ext = SpecsIo.getExtension(path);
        if (ext.equals("json")) {
            return new JSONReader();
        } else if (ext.equals("yaml")) {
            return new YAMLReader();
        }
        return null;
    }

    private String getLocation(String full_location) {
        int lastDotIndex = full_location.lastIndexOf(".");

        if (lastDotIndex == -1) {
            return "";
        }

        return full_location.substring(0, lastDotIndex);
    }

    private String getColumnFromLocation(String full_location) {
        int lastDotIndex = full_location.lastIndexOf(".");
        if (lastDotIndex == -1) {
            return full_location;
        }
        return full_location.substring(lastDotIndex + 1);
    }

    private Map<String, Table> createTables(String source, Set<String> locations) throws IOException {
        Reader r = getReaderFromSource(source);
        Map<String, Table> tables = new HashMap<>();
        if (r != null) {
            // read sources
            for (String location : locations) {
                String read_location;
                if (location.equals("")) {
                    read_location = location;
                } else {
                    read_location = "/" + location.replace(".", "/");
                }
                Table t = r.read(Files.readString(Path.of(source)), read_location);

                // TODO: action for this
                t.addColumn("File");
                t.fillColumn("File", source);

                tables.put(location, t);
            }
        } else {
            System.err.printf("Don't know how to read table from %s", source);
        }

        return tables;
    }
    public Map<String, Table> run(List<ConfigTable> tables, Map<String, String> source_maps) throws IOException {
        Map<String, Table> result_tables = new HashMap<>();

        for (ConfigTable table : tables) {
            Set<String> locations = new HashSet<>();
            Queue<String> full_locations = new LinkedList<>();
            List<String> names = new ArrayList<>();
            // TODO: make new columns always go to the front in the future this will be controlled by an action
            names.add("File");
            String source_path = source_maps.get(table.getId());

            for (Column column: table.getColumns()) {
                locations.add(getLocation(column.getValue()));
                full_locations.add(column.getValue());
                names.add(column.getName());
            }

            File file = new File(source_path);
            Map<String, List<Table>> tables_ = new HashMap<>();
            Map<String, Table> new_tables;
            if (file.isDirectory()) {
                for (var f: file.listFiles()) {
                    new_tables = createTables(f.getPath(), locations);
                    for (var key: new_tables.keySet()) {
                        List<Table> temp = tables_.get(key);
                        if (temp != null) {
                            temp.add(new_tables.get(key));
                            tables_.put(key, temp);
                        } else {
                            List<Table> new_list = new ArrayList<>();
                            new_list.add(new_tables.get(key));
                            tables_.put(key, new_list);
                        }
                    }
                }
            } else {
                new_tables = createTables(file.getPath(), locations);

                for (var key: new_tables.keySet()) {
                    List<Table> temp = tables_.get(key);
                    temp.add(new_tables.get(key));
                    tables_.put(key, temp);
                }
            }

            Map<String, Table> join_tables = new HashMap<>();

            for (var key: tables_.keySet()) {
                join_tables.put(key, Table.union(tables_.get(key)));
            }

            List<List<String>> columns = new ArrayList<>();
            String lkey = "";
            int largest = 0;
            for(var key: join_tables.keySet()) {
                if (join_tables.get(key).getColumn("File").size() > largest) {
                    lkey = key;
                    largest = join_tables.get(key).getColumn("File").size();
                }
            }
            columns.add(join_tables.get(lkey).getColumn("File"));

            for (var full: full_locations) {
                String key = getLocation(full);

                Table target_table = join_tables.get(key);
                if (target_table != null) {
                    columns.add(target_table.getColumn(getColumnFromLocation(full)));
                }
            }


            result_tables.put(table.getId(), Table.tableFromColumns(names, columns));
        }
        return result_tables;
    }
}
