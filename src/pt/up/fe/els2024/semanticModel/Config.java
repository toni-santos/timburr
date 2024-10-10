package pt.up.fe.els2024.semanticModel;

import pt.up.fe.els2024.semanticModel.actions.Action;
import pt.up.fe.els2024.semanticModel.readers.JSONReader;
import pt.up.fe.els2024.semanticModel.readers.Reader;
import pt.up.fe.els2024.semanticModel.readers.YAMLReader;
import pt.up.fe.els2024.semanticModel.writers.WriterCSV;
import pt.up.fe.specs.util.SpecsIo;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;


public class Config {
    private List<Source> sources;
    private List<Target> targets;
    private List<ConfigTable> tables;
    private List<Action> actions;

    public Config(List<Source> sources, List<Target> targets, List<ConfigTable> tables, List<Action> actions) {
        this.sources = sources;
        this.targets = targets;
        this.tables = tables;
        this.actions = actions;
    }


    public List<Source> getSources() {
        return sources;
    }

    public void setSources(List<Source> sources) {
        this.sources = sources;
    }

    public List<Target> getTargets() {
        return targets;
    }

    public void setTargets(List<Target> targets) {
        this.targets = targets;
    }

    public List<ConfigTable> getTables() {
        return tables;
    }

    public void setTables(List<ConfigTable> tables) {
        this.tables = tables;
    }

    public List<Action> getActions() {
        return actions;
    }

    public void setActions(List<Action> actions) {
        this.actions = actions;
    }

    static private BiConsumer<Table, String> saveToCSV = (table, filePath) -> new WriterCSV().write(table, filePath);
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
                String read_location = "/" + location.replace(".", "/");
                Table t = r.read(Files.readString(Path.of(source)), read_location);

                // hardcoded for now
                t.addColumn("File");
                t.fillColumn("File", source);

                tables.put(location, t);
            }
        } else {
            System.err.printf("Don't know how to read table from %s", source);
        }

        return tables;
    }

    public void run() throws IOException {
        Map<String, String> source_maps = new HashMap<>();

        for (Source source : sources) {
            for (String id: source.getIds()) {
                source_maps.put(id, source.getPath());
            }
        }

        Map<String, Table> result_tables = new HashMap<>();
        for (ConfigTable table : tables) {
            Set<String> locations = new HashSet<>();
            Queue<String> full_locations = new LinkedList<>();
            List<String> names = new ArrayList<>();
            names.add("File");
            String source_path = source_maps.get(table.getId());

            for (Column column: table.getColumns()) {
                locations.add(getLocation(column.getValue()));
                full_locations.add(column.getValue());
                names.add(column.getName());
            }

            File file = new File(source_path);
            Map<String, List<Table>> tables = new HashMap<>();
            Map<String, Table> new_tables;
            if (file.isDirectory()) {
                for (var f: file.listFiles()) {
                    new_tables = createTables(f.getPath(), locations);
                    System.out.println(new_tables);
                    for (var key: new_tables.keySet()) {
                        List<Table> temp = tables.get(key);
                        if (temp != null) {
                            temp.add(new_tables.get(key));
                            tables.put(key, temp);
                        } else {
                            List<Table> new_list = new ArrayList<>();
                            new_list.add(new_tables.get(key));
                            tables.put(key, new_list);
                        }
                    }
                }
            } else {
                new_tables = createTables(file.getPath(), locations);

                for (var key: new_tables.keySet()) {
                    List<Table> temp = tables.get(key);
                    temp.add(new_tables.get(key));
                    tables.put(key, temp);
                }
            }

            Map<String, Table> join_tables = new HashMap<>();

            for (var key: tables.keySet()) {
                join_tables.put(key, Table.union(tables.get(key)));
            }

            List<List<String>> columns = new ArrayList<>();

            for(var key: join_tables.keySet()) {
                columns.add(join_tables.get(key).getColumn("File"));
            }

            for (var full: full_locations) {
                String key = getLocation(full);

                Table target_table = join_tables.get(key);
                if (target_table != null) {
                    columns.add(target_table.getColumn(getColumnFromLocation(full)));
                }
            }


            result_tables.put(table.getId(), Table.tableFromColumns(names, columns));
        }


        for (var target : targets) {
            Table result = result_tables.get(target.getId());
            System.out.println(result);
            saveToCSV.accept(result, target.getPath());
        }
    }
}
