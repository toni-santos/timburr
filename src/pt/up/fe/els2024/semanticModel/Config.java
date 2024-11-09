package pt.up.fe.els2024.semanticModel;

import pt.up.fe.els2024.ir.ConfigTable;
import pt.up.fe.els2024.ir.Source;
import pt.up.fe.els2024.ir.Target;
import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.runners.ActionsRunner;
import pt.up.fe.els2024.semanticModel.runners.SourcesRunner;
import pt.up.fe.els2024.semanticModel.runners.TablesRunner;
import pt.up.fe.els2024.semanticModel.runners.TargetsRunner;

import java.io.IOException;
import java.util.*;


public class Config {
    private List<Source> sources;
    private List<Target> targets;
    private List<ConfigTable> tables;
    private List<ActionConfig> actions;

    public Config(List<Source> sources, List<Target> targets, List<ConfigTable> tables, List<ActionConfig> actions) {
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

    public List<ActionConfig> getActions() {
        return actions;
    }

    public void setActions(List<ActionConfig> actions) {
        this.actions = actions;
    }

    public void run() throws IOException {
        Map<String, String> source_maps = new SourcesRunner().run(this.sources);
        Map<String, Table> result_tables = new TablesRunner().run(this.tables, source_maps);
        Map<String, Table> actions_tables = new ActionsRunner().run(this.actions, result_tables);
        new TargetsRunner().run(this.targets, actions_tables);
    }
}
