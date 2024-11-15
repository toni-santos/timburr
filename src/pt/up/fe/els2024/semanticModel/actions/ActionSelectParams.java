package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.semanticModel.Table;

public record ActionSelectParams(Table table,String column) implements ActionParams {
}
