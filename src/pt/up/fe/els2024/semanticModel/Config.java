package pt.up.fe.els2024.semanticModel;

import java.util.List;


public class Config {
    private List<Source> sources;
    private List<Target> targets;
    private List<ConfigTable> tables;
    private List<ConfigAction> actions;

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

    public List<ConfigAction> getActions() {
        return actions;
    }

    public void setActions(List<ConfigAction> actions) {
        this.actions = actions;
    }
}
