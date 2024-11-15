package pt.up.fe.els2024.semanticModel.actions.filter;


import pt.up.fe.els2024.semanticModel.Table;

import java.util.List;

public class ColumnTypeFilter implements FilterPredicate {
    private List<Class> keep;
    private boolean reverse;
    public ColumnTypeFilter(List<Class> keep,boolean reverse){
        this.keep = keep;
        this.reverse = reverse;
    }
    @Override
    public Table filter(Table t) {
        var res = new Table();

        for (var colName : t.getHeader()){
            boolean condition  = this.keep.contains(t.getColType(colName).getName());
            if (reverse){
                condition = !condition;
            }
            if (condition){
                res.addColumn(colName,t.getColumn(colName));
            }
        }
        return res;
    }
}
