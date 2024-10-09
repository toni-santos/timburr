package pt.up.fe.els2024.semanticModel;

import pt.up.fe.els2024.semanticModel.actions.Action;

import java.util.ArrayList;
import java.util.List;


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
}
