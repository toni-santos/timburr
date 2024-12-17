package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.semanticModel.Table;

import java.util.List;

public record ActionSortParams(Table table, String column, Boolean reverse) implements ActionParams {
}
