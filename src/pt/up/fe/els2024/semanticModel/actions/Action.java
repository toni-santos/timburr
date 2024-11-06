package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.ir.ActionConfig;
import pt.up.fe.els2024.semanticModel.Table;

import java.util.Map;

// TODO: Action should be typed with generics to support returns
public interface Action {
        ActionParams getParams();
        String getType();
        // Actions are atomic and always return a Table
        Table run();

    static Action build(ActionConfig actionConfig, Map<String, Table> resultTables) {
        return null;
    }
}
