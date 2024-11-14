package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.semanticModel.Table;

import java.util.List;
import java.util.Map;

public record ActionJoinParams(List<Table> tables, Map<?, ?> options) implements ActionParams {
}
