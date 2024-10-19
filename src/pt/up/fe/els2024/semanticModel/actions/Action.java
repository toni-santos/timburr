package pt.up.fe.els2024.semanticModel.actions;

// TODO: Action should be typed with generics to support returns
public interface Action {
        ActionParams getParams();
        String getType();
        // TODO: Run could return errors and values ?
        void run();
}
