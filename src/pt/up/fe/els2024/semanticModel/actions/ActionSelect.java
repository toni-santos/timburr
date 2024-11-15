package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.semanticModel.Table;

public class ActionSelect implements Action{
    private final String type = "select";
    private final ActionSelectParams params;

    public ActionSelect(ActionSelectParams params){
        this.params = params;
    }

    public String getType() {return type;}
    public ActionParams getParams() {return params;}

    @Override
    public Table run() {
        var table = this.params.table();
        var colName =  this.params.column();

        var res = new Table();
        if(table == null || !table.hasColumn(colName)) {
            return res;
        }
        res.addColumn(colName,table.getColumn(colName));
        return res;
    }
}
