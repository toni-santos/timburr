package pt.up.fe.els2024;


import pt.up.fe.els2024.semanticModel.ConfigBuilder;
import pt.up.fe.els2024.semanticModel.readers.JSONReader;
import pt.up.fe.els2024.semanticModel.readers.Reader;
import pt.up.fe.els2024.semanticModel.readers.YAMLReader;
import pt.up.fe.specs.util.SpecsIo;

import java.util.LinkedHashMap;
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

        var conf = ConfigBuilder.create("json")
                .addSource("./src/resources/source_files/", "dt1");

        conf.addTarget("./result", List.of("csv", "html"), "dt1")
                .addTable("dt1")
                .addColumnToTable("dt1", "Splitter", "splitter", "params.splitter", "")
                .addColumnToTable("dt1", "CCP Alpha", "ccp", "params.ccp_alpha", "")
                .addColumnToTable("dt1", "Min Samples Split", "split", "params.min_samples_split", "");

        conf.addAction("average", "dt1", "Min Samples Split");
        conf.addAction("max", "dt1", "Min Samples Split", Map.of("saveRow",false));
        conf.addAction("min", "dt1", "Min Samples Split", Map.of("saveRow",true));
        //        conf.build(true);
        conf.run();

//            ConfigBuilder.create("yaml")
//                .addSource("./src/resources/source_files/", "dt1")
//                .addTarget("./result", List.of("csv", "html"), "dt1")
//                .addTable("dt1")
//                .addColumnToTable("dt1", "Max Depth", "depth", "params", "")
//                .addColumnToTable("dt1", "Splitter", "splitter", "params.splitter", "")
//                .addColumnToTable("dt1", "CCP Alpha", "ccp", "params.ccp_alpha", "")
//                .addColumnToTable("dt1", "Min Samples Split", "split", "params.min_samples_split", "")
//                    .addAction("max", "dt1", "Min Samples Split", Map.of("saveRow", true))
//                .addAction("average", "dt1", "Min Samples Split")
//                .run();
    }
}