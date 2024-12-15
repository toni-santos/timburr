package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.semanticModel.Table;

public record ActionAtParams(Table table, int x, int y) implements ActionParams{ }
