package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.semanticModel.Table;

import java.util.Map;

public record ActionMinParams(Table table, String column, Map<String, Boolean> options) implements ActionParams {
}
