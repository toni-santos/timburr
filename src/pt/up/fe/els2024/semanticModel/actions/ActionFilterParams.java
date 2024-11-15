package pt.up.fe.els2024.semanticModel.actions;

import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.actions.filter.FilterPredicate;

public record ActionFilterParams (Table t, FilterPredicate predicate) implements ActionParams{
}
