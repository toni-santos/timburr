package pt.up.fe.els2024.ir;

import pt.up.fe.els2024.semanticModel.Column;

import java.util.List;

public class ConfigTable {
    private String id;
    private List<Column> columns;

    public ConfigTable(String id, List<Column> columns) {
        this.id = id;
        this.columns = columns;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<Column> getColumns() {
        return columns;
    }

    public void setColumns(List<Column> columns) {
        this.columns = columns;
    }
}
