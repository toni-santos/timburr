package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.semanticModel.Table;

import java.util.List;

public record ActionRenameParams(Table table, List<String> columns, String name, String type) implements ActionParams { }
