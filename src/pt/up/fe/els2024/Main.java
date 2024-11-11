package pt.up.fe.els2024;


import pt.up.fe.els2024.semanticModel.ConfigBuilder;
import pt.up.fe.els2024.semanticModel.readers.JSONReader;
import pt.up.fe.els2024.semanticModel.readers.Reader;
import pt.up.fe.els2024.semanticModel.readers.YAMLReader;
import pt.up.fe.specs.util.SpecsIo;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class Main {

    static Function<String, Function<String, String>> fileContentDir = (dir) -> (path) -> SpecsIo.getResource(dir + path);
    static String directory = "resources/source_files/";
    static Function<String, String> fromSources = fileContentDir.apply(directory);

    static Reader getReaderFromSource(String path) {

        // TODO: abstract this into a class similar to the config loader
        var ext = SpecsIo.getExtension(path);
        if (ext.equals("json")) {
            return new JSONReader();
        } else if (ext.equals("yaml")) {
            return new YAMLReader();
        }
        return null;
    }

    public static void main(String[] args) throws Exception {

        var conf = ConfigBuilder.exportAs("yaml")
                .addSource("./src/resources/source_files/assignment_1", "dt1","dt2","dt3");

        conf.addTarget("./result", List.of("csv", "html"), "dt1")
                .addTable("dt1")
                .addColumnToTable("dt1", "CCP Alpha", "ccp", "params.ccp_alpha", "")
                .addColumnToTable("dt1", "Min Samples Split", "split", "params.min_samples_split", "");

        conf.addTable("dt2")
                .addColumnToTable("dt2", "Splitter", "splitter", "params.splitter", "")
                .addColumnToTable("dt2", "Min Samples Split", "split", "params.min_samples_split", "");

        conf.addTable("dt3")
                .addColumnToTable("dt3", "CCP Alpha", "ccp", "params.ccp_alpha", "");

        conf.addAction("join", "min_join", List.of("dt1","dt2","dt3"), Map.of("saveTable",true, "filename","concat123", "filetype","csv"));
        conf.build("conf",false);
        conf.run();
    }
}