package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.semanticModel.Table;

public record ActionAverageParams(String table_id, String column) implements ActionParams {}
