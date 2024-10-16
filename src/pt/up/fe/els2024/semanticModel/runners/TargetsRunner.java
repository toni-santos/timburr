package pt.up.fe.els2024.semanticModel.runners;

import pt.up.fe.els2024.ir.Target;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.writers.WriterCSV;
import pt.up.fe.specs.util.SpecsIo;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class TargetsRunner {
    static private BiConsumer<Table, String> saveToCSV = (table, filePath) -> {
        String csv = new WriterCSV().write(table);
        SpecsIo.write(new File(filePath), csv);
    };

    public void run(List<Target> targets, Map<String, Table> result_tables) {

        for (var target : targets) {
            Table result = result_tables.get(target.getId());
            saveToCSV.accept(result, target.getPath());
        }
    }
}
