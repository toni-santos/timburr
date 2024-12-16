package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.semanticModel.Table;

public record ActionSumParams(Table table, String column) implements ActionParams {
}
