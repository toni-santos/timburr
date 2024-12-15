package pt.up.fe.els2024.semanticModel.runners;

import pt.up.fe.els2024.ir.ConfigTable;
import pt.up.fe.els2024.ir.Options;
import pt.up.fe.els2024.semanticModel.Column;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.readers.JSONReader;
import pt.up.fe.els2024.semanticModel.readers.Reader;
import pt.up.fe.els2024.semanticModel.readers.XMLReader;
import pt.up.fe.els2024.semanticModel.readers.YAMLReader;
import pt.up.fe.specs.util.SpecsIo;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class TablesRunner extends Runner {
    public TablesRunner(Options options) {
        super(options);
    }

    static private Reader getReaderFromSource(String path) {
        var ext = SpecsIo.getExtension(path);
        if (ext.equals("json")) {
            return new JSONReader();
        } else if (ext.equals("yaml")) {
            return new YAMLReader();
        } else if (ext.equals("xml")) {
            return new XMLReader();
        }
        return null;
    }

    private String getLocation(String full_location) {
        int lastDotIndex = full_location.lastIndexOf(".");

        // TODO: Isto tinha um bug
        if (lastDotIndex == -1) {
            return full_location;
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
            if (options.keepFileCol()) {
                if (options.convertFileToFolder()) {
                    names.add("Folder");
                } else {
                    names.add("File");
                }
            }

            for (Column column: table.getColumns()) {
                locations.add(getLocation(column.getValue()));
                System.out.println(getLocation(column.getValue()));
                full_locations.add(column.getValue());
                names.add(column.getName());
            }

            String source_path;
            if (options.sourceBasis() != null) {
                /*
                * Each input will always be a file, so it all just kinda works out and generates a result_tables
                * with one table for each subfolder. :+1:
                * */
                File basis = new File(options.sourceBasis());
                for (int i = 0; i < basis.listFiles(File::isDirectory).length; i++) {
                    File f = basis.listFiles(File::isDirectory)[i];
                    source_path = f.getPath() + "\\" + source_maps.get(table.getId());
                    Table t = this.resultTables(locations, full_locations, names, source_path);
                    result_tables.put(table.getId() + "_" + i, t);
                    result_tables.get(table.getId() + "_" + i).printTable();
                }
            } else {
                source_path = source_maps.get(table.getId());
                Table t = this.resultTables(locations, full_locations, names, source_path);
                result_tables.put(table.getId(), t);
            }
        }
        return result_tables;
    }

    private Table resultTables(Set<String> locations, Queue<String> full_locations, List<String> names, String source_path) throws IOException {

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

        Map<String, Table> join_tables = new HashMap<>();

        for (var key: tables_.keySet()) {
            join_tables.put(key, Table.union(tables_.get(key)));
        }

        List<List<Object>> columns = new ArrayList<>();
        String lkey = "";
        int largest = 0;
        for(var key: join_tables.keySet()) {
            if (join_tables.get(key).getColumn("File").size() > largest) {
                lkey = key;
                largest = join_tables.get(key).getColumn("File").size();
            }
        }
        if (options.keepFileCol()) {
            System.out.println("keeping file col");
            List<Object> fileValue = join_tables.get(lkey).getColumn("File");
            if (options.convertFileToFolder()) {
                System.out.println("converting to folder");
                fileValue = join_tables.get(lkey).getColumn("File").stream().map(f -> (Object)(new File((String)f).getParent())).toList();
            }
            columns.add(fileValue);
        }

        for (var full: full_locations) {
            String key = getLocation(full);

            Table target_table = join_tables.get(key);
            if (target_table != null) {
                // TODO: perguntar Toni
                if (target_table.hasColumn(getColumnFromLocation(full))) {
                    columns.add(target_table.getColumn(getColumnFromLocation(full)));
                }
                else{
                    columns.add(List.of(target_table));
                }
            }
        }

        return Table.tableFromColumns(names, columns);
    }
}

