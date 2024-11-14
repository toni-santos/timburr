package pt.up.fe.els2024.frontend.generators;

import pt.up.fe.els2024.frontend.nodes.Node;

public interface NodeGenerator<T> {
    default T generate(Node node) {
        return null;
    };
}
