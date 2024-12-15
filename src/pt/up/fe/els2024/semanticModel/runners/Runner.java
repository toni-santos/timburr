package pt.up.fe.els2024.semanticModel.runners;

import pt.up.fe.els2024.ir.Options;

import java.util.Map;

public abstract class Runner {
    Options options;

    public Runner(Options options) {
        this.options = options;
    }
}
