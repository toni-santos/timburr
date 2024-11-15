package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.semanticModel.Table;

public class ActionFilter implements Action {
    private final String type = "filter";
    private final ActionFilterParams params;

    public ActionFilter(ActionFilterParams params) {
        this.params = params;
    }

    public String getType () {
        return type;
    }
    public ActionParams getParams () {
        return params;
    }

    @Override
    public Table run () {
        return this.params.predicate().filter(this.params.t());
    }
}