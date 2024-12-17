package pt.up.fe.els2024.semanticModel.runners;

import pt.up.fe.els2024.ir.Options;
import pt.up.fe.els2024.ir.Target;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.writers.Writer;
import pt.up.fe.els2024.semanticModel.writers.WriterCSV;
import pt.up.fe.els2024.semanticModel.writers.html.HTMLDOCWriterFactory;
import pt.up.fe.specs.util.SpecsIo;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class TargetsRunner extends Runner {
    public TargetsRunner(Options options) {
        super(options);
    }

    public void run(List<Target> targets, Map<String, Table> result_tables) {

        for (var target : targets) {
            System.out.println(target.getId());
            System.out.println(result_tables.get(target.getId()));
            System.out.println(result_tables.size());

            Table result = result_tables.get(target.getId());

            // Licensa para hackear
            List<String> order = List.of("Folder",
                    // vitis
                    "DSP48E",	"FF",	"BRAM_18K",	"LUT",	"URAM",
                    // Dt filtered
                    "n_classes_",	"n_features_",	"meta",	"max_features_",	"n_outputs_",
                    // Params
                    "criterion", "ccp_alpha", "min_impurity_split", "max_depth", "min_samples_split", "min_impurity_decrease", "min_weight_fraction_leaf", "random_state", "splitter", "min_samples_leaf", "max_features", "max_leaf_nodes", "class_weight",
                    // Profiling
                    "name", "time%"
                    );
            for (int i = 0; i < order.size(); i++) {
                if (result.hasColumn(order.get(i))) {
                    result.colInfo.get(order.get(i)).index = i - 5;
                }
            }
            for (var ext : target.getExtensions()) {
                Writer w = null;
                if (ext.equals("csv")) {
                    w = new WriterCSV();

                } else if (ext.equals("html")) {
                    try {
                        w = HTMLDOCWriterFactory.prettyHTMLDoc();
                    } catch (IOException e) {
                        w = HTMLDOCWriterFactory.rawHTMLDoc();
                        System.err.println("Error Loading prettyHTMLDoc");
                    }
                }
                if (w != null) {
                    String res = w.write(result);
                    SpecsIo.write(new File(target.getPath() + "." + ext), res);
                } else {
                    System.err.printf("Don't have a writer for the extension: %s\n", ext);
                }
            }
        }
    }
}
