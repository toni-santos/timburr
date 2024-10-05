package pt.up.fe.els2024.semanticModel.writers;

import pt.up.fe.els2024.semanticModel.Table;

public interface Writer {
    public void write(Table t, String path);
}
