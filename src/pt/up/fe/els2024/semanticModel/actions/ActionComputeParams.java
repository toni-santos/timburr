package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.semanticModel.Table;

public record ActionComputeParams(Table table, String type) implements ActionParams {
}
