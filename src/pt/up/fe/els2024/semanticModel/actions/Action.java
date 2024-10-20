package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.semanticModel.Table;

// TODO: Action should be typed with generics to support returns
public interface Action {
        ActionParams getParams();
        String getType();
        // Actions are atomic and always return a Table
        Table run();
}
