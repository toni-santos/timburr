package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.semanticModel.Table;

import java.util.List;

public record ActionTopXParams(Table table, String column, List<String> keep, Integer amount, Boolean reverse) implements ActionParams {
}
