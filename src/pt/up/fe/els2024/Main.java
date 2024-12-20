package pt.up.fe.els2024;

import pt.up.fe.els2024.semanticModel.ConfigBuilder;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) throws Exception {
        var conf = ConfigBuilder.exportAs("json");
        conf.addSource("./src/resources/source_files/assignment_3", "ass3");
        conf.addTarget("./exp", List.of("csv", "html"), "ass3");
        conf.addTable("ass3");
        conf.subConfig(o -> {
            var subConfig = ConfigBuilder.exportAs("json");

            /* DEPENDS ON USER CONFIG */
            subConfig.addSource("analysis.xml", "a1");
            subConfig.addSource("analysis.yaml", "a2");
            subConfig.addSource("profiling.json", "p1");
            subConfig.addTarget("./test", List.of("csv", "html"), "a1");
            subConfig.sourceBasis("./src/resources/source_files/assignment_3/");

            subConfig.addTable("a1")
                    .addColumnToTable("a1", "test", "t", "total.results.static.", "");
            subConfig.at("a1", "a1", 0, 0);
            subConfig.suffixColumns("final", "a1", List.of("nodes", "functions"), "(Static)");

            subConfig.addTable("a2")
                    .addColumnToTable("a2", "test", "t", "total.results.dynamic.", "");
            subConfig.at("a2", "a2", 0, 0);
            subConfig.drop("a2", "a2", "File", Map.of("saveTable", false));
            subConfig.suffixColumns("final", "a2", List.of("calls", "iterations"), "(Dynamic)");

            subConfig.addTable("p1")
                    .addColumnToTable("p1", "test1", "t", "functions", "");
            subConfig.at("p1", "p1", 0, 0);
            subConfig.getTopX("p1", "p1", "time%", 3, List.of("time%", "name"), false);
            subConfig.join("final", List.of("a1", "a2", "p1"), Map.of("saveTable", false));//, Map.of("saveTable", false, "filename", "concat123", "filetype", "csv"));

            // TODO: there's a bug with this :P
            // subConfig.convertFileToFolder();
            /* DEPENDS ON USER CONFIG */

            try {
                return subConfig.stringify();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        conf.compute("ass3", "ass3", List.of("average", "sum"));
        conf.build("subTest", false);
        conf.run();
    }

}