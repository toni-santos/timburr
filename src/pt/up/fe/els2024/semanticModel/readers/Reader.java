package pt.up.fe.els2024.semanticModel.readers;

import pt.up.fe.els2024.semanticModel.Table;

public interface Reader {
    public Table read(String path,String location);
}
