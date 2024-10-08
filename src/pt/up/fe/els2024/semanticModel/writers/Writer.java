package pt.up.fe.els2024.semanticModel.writers;

import pt.up.fe.els2024.semanticModel.Table;

public interface Writer {
    // TODO: writer should not take a filepath but something that can be written to like io.Writer in go
    void write(Table t, String path);
}
