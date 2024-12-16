package pt.up.fe.els2024.semanticModel;

import pt.up.fe.els2024.frontend.ConfigJSONParser;
import pt.up.fe.els2024.frontend.ConfigLoader;
import pt.up.fe.els2024.frontend.ConfigParser;
import pt.up.fe.els2024.ir.ConfigTable;
import pt.up.fe.els2024.ir.Options;
import pt.up.fe.els2024.ir.Source;
import pt.up.fe.els2024.ir.Target;
import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.actions.ActionAt;
import pt.up.fe.els2024.semanticModel.actions.ActionAtParams;
import pt.up.fe.els2024.semanticModel.actions.ActionJoin;
import pt.up.fe.els2024.semanticModel.actions.ActionJoinParams;
import pt.up.fe.els2024.semanticModel.runners.ActionsRunner;
import pt.up.fe.els2024.semanticModel.runners.SourcesRunner;
import pt.up.fe.els2024.semanticModel.runners.TablesRunner;
import pt.up.fe.els2024.semanticModel.runners.TargetsRunner;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;


public class Config {
    private List<Source> sources;
    private List<Target> targets;
    private List<ConfigTable> tables;
    private List<ActionConfig> actions;
    private Options options;

    public Config(List<Source> sources, List<Target> targets, List<ConfigTable> tables, List<ActionConfig> actions, Options options) {
        this.sources = sources;
        this.targets = targets;
        this.tables = tables;
        this.actions = actions;
        this.options = options;
    }

    public List<Source> getSources() {
        return sources;
    }

    public List<Target> getTargets() {
        return targets;
    }

    public List<ConfigTable> getTables() {
        return tables;
    }

    public List<ActionConfig> getActions() {
        return actions;
    }

    public Options getOptions() { return options; }

    public void run() throws IOException {
        Map<String, String> source_maps = new SourcesRunner(options).run(this.sources);
        Map<String, Table> result_tables = new HashMap<>();

        /*
        * Support actions and operations on tables that are still being created by 
        * giving them a config, as an option, and executing it from the original configuration.
        * 
        * This means we have to do some weird stuff like passing in a "basis" for the source file's path and stuff...
        * work-arounds everywhere essentially.
        * 
        * Currently only a single level of "sub-config-nesting" is supported as ensuring it all would work is way too much
        * ,and I'm not doing that. It should work, but I honestly don't know how it would be used so take it as it is I
        * guess. 
        * 
        * Furthermore, we are assuming a single table is being generated to and from so the result of the subConfig will
        * become the value of the table :+1:, which btw should always be a single Table!
        * */
        if (options.subConfig() == null) {
            result_tables = new TablesRunner(options).run(this.tables, source_maps);
        } else {
            Config subConfig = new ConfigLoader(Map.of("json", new ConfigJSONParser())).load(options.subConfig(), "json");
            var temp_res = subConfig.subrun();
            // TODO: GET THE FINAL TABLE, SHOULD ALWAYS BE A SINGLE TABLE IF IT'S NOT THEN NOT OUR PROBLEM
            result_tables.put(this.tables.get(0).getId(), temp_res);
        }

        Map<String, Table> actions_tables = new ActionsRunner(options).run(this.actions, result_tables);
        new TargetsRunner(options).run(this.targets, actions_tables);
    }

    private Table subrun() throws IOException {
        Map<String, String> source_maps = new SourcesRunner(options).run(this.sources);
        Map<String, Table> result_tables = new TablesRunner(options).run(this.tables, source_maps);

        /*
        * result_table ids are of formaat x_number, where x is the defined name by the user and number the order number
        * of the folder that was read, hence given different x's (a, b, and c) they are correlated by their _number
        *
        * we then need to group each of them together as if they were their own result_tables to pass them on to the
        * ActionsRunner
        *
        * we expect for the final table result to be stored on a final called "final", it is what it is, if this isn't
        * true it breaks :shrug:
        * */
        Map<String, Map<String, Table>> grouped = result_tables.entrySet().stream()
                .collect(Collectors.groupingBy(
                        entry -> entry.getKey().split("_")[1],
                        Collectors.toMap(
                                entry -> entry.getKey().split("_")[0],
                                Map.Entry::getValue
                        )
                ));

//        grouped.forEach((number, subMap) -> {
//            System.out.println("NUMBER: " + number);
//            subMap.forEach((id, table) ->
//                    System.out.println("  ID: " + id + ", Table: " + table));
//        });

        Map<String, Table> actions_tables = new HashMap<>();
        for (Map.Entry<String, Map<String, Table>> entry : grouped.entrySet()) {
            Map<String, Table> res = new ActionsRunner(options).run(this.actions, entry.getValue());
            for (var val : entry.getValue().entrySet()) {
                actions_tables.put(val.getKey() + "_" + entry.getKey(), res.get("final"));
            }
        }

        Table t = new ActionJoin(new ActionJoinParams(actions_tables.values().stream().toList(), Map.of("axis", 0))).run();
        return t;
    }
}
