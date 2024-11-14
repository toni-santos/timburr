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
            Table result = result_tables.get(target.getId());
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
