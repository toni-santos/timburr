package pt.up.fe.els2024.semanticModel.actions.filter;

import pt.up.fe.els2024.semanticModel.Table;


public interface FilterPredicate {
    Table filter(Table t);
}

