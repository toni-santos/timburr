package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.semanticModel.Table;

import java.util.List;

public record ActionSelectParams(Table table, List<String> columns) implements ActionParams {
}