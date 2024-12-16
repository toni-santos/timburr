package pt.up.fe.els2024;


import pt.up.fe.els2024.semanticModel.Config;
import pt.up.fe.els2024.semanticModel.ConfigBuilder;
import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.specs.util.SpecsIo;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class Main {

    static Function<String, Function<String, String>> fileContentDir = (dir) -> (path) -> SpecsIo.getResource(dir + path);
    static String directory = "resources/source_files/";
    static Function<String, String> fromSources = fileContentDir.apply(directory);

    public static void main(String[] args) throws Exception {

        boolean TESTING = true;

        if (TESTING) {
            experiment();
            // testing();
        } else {
            ex1();
        }
    }

    private static void ex1() throws IOException {
        var conf = ConfigBuilder.exportAs("json");

//        conf.addSource("./src/resources/source_files/assignment_2/vitis-report.xml", "vitis");
//        conf.addSource("./src/resources/source_files/assignment_2/decision_tree.yaml", "dt");
//        conf.addSource("./src/resources/source_files/assignment_2/profiling.json", "prof");
//
//        conf.addTarget("./result", List.of("csv", "html"), "result");
//        conf.addTable("vitis")
//                .addColumnToTable("vitis", "all", "r", "AreaEstimates.Resources", "");
////        conf.addAction("at","vitis",Map.of("table","vitis","x",0,"y",0));
//        conf.addTable("prof")
//                .addColumnToTable("prof", "functions", "t", "functions", "");
//
//        conf.addTable("dt")
//                .addColumnToTable("dt", "Hello", "x", "", "");
//        conf.addAction("at","dt",Map.of("table","dt","x",0,"y",0));
//
//        conf.addAction("select","params",Map.of("table","dt","columns",List.of("params")));
//        conf.addAction("at","params",Map.of("table","params","x",0,"y",0));
//        conf.addAction("filter", "dtFiltered", Map.of("table", "dt", "keep", List.of(Table.class), "reverse",true));
//
//
//        conf.addAction("at","prof",Map.of("table","prof","x",0,"y",0));
//        conf.addAction("filter", "prof", Map.of("table", "prof", "keep", List.of(Table.class), "reverse",true));
//        conf.addAction("max","prof","prof","time%",Map.of("saveRow",true));
//        conf.addAction("select","prof",Map.of("table","prof","columns",List.of("name","time%")));
//
//        conf.addAction("join","result",List.of("vitis","prof","params","dtFiltered"),Map.of("saveTable",true, "filename","concat12", "filetype","csv"));
//        conf.addAction("drop","result","result","File",Map.of());
//        conf.keepFileCol();
//        conf.convertFileToFolder();
//        conf.addAction("drop","result","result","File",Map.of());
//        conf.build("conf",false);
//        conf.run();


        //new
        conf.addSource("./src/resources/source_files/assignment_2/vitis-report.xml", "vitis")
                .addSource("./src/resources/source_files/assignment_2/decision_tree.yaml", "dt")
                .addSource("./src/resources/source_files/assignment_2/profiling.json", "prof");

        conf.addTarget("./result", List.of("csv", "html"), "result");

        conf.addTable("vitis")
                .addColumnToTable("vitis", "all", "r", "AreaEstimates.Resources", "");

        conf.addTable("prof")
                .addColumnToTable("prof", "functions", "t", "functions", "");

        conf.addTable("dt")
                .addColumnToTable("dt", "Hello", "x", "", "")
                .at("dt", "dt", 0, 0);

        conf.select("params", "dt", List.of("params"))
                .at("params", "params", 0, 0)
                .filter("dtFiltered", "dt", List.of(Table.class), true);

        conf.at("prof", "prof", 0, 0)
                .filter("prof", "prof", List.of(Table.class), true)
                .max("prof", "prof", "time%", true)
                .select("prof", "prof", List.of("name", "time%"));

        conf.join("result", List.of("vitis", "prof", "params", "dtFiltered"), Map.of("saveTable", true, "filename", "concat12", "filetype", "csv"))
                .drop("result", "result", "File", Map.of())
                .keepFileCol()
                .convertFileToFolder()
                .drop("result", "result", "File", Map.of());

        conf.build("conf", false);
        conf.run();
    }

    public static void testing() throws IOException {
        var conf = ConfigBuilder.exportAs("json")
                .addSource("./src/resources/source_files/assignment_1", "dt1","dt2","dt3");

//        conf.addTarget("./result", List.of("csv", "html"), "dt1")
//                .addTable("dt1")
//                .addColumnToTable("dt1", "CCP Alpha", "ccp", "params.ccp_alpha", "")
//                .addColumnToTable("dt1", "Min Samples Split", "split", "params.min_samples_split", "");
//
//        // conf.addAction("drop", "dropped","dt1","CCP Alpha", Map.of("saveTable",true, "filename","dropppp", "filetype","csv"));
//        conf.addTable("dt2")
//                .addColumnToTable("dt2", "Splitter", "splitter", "params.splitter", "")
//                .addColumnToTable("dt2", "Min Samples Split", "split", "params.min_samples_split", "");
//
//        conf.addTable("dt3")
//                .addColumnToTable("dt3", "CCP Alpha", "ccp", "params.ccp_alpha", "");

        //conf.addAction("join", "min_join", List.of("dt1","dt2","dt3"), Map.of("saveTable",true, "filename","concat123", "filetype","csv"));
//        conf.keepFileCol();
//        conf.convertFileToFolder();


        conf.addTarget("./result", List.of("csv", "html"), "dt1")
                .addTable("dt1")
                .addColumnToTable("dt1", "CCP Alpha", "ccp", "params.ccp_alpha", "")
                .addColumnToTable("dt1", "Min Samples Split", "split", "params.min_samples_split", "");

        conf.drop("dropped", "dt1", "CCP Alpha", Map.of("saveTable", true, "filename", "dropppp", "filetype", "csv"));

        conf.addTable("dt2")
                .addColumnToTable("dt2", "Splitter", "splitter", "params.splitter", "")
                .addColumnToTable("dt2", "Min Samples Split", "split", "params.min_samples_split", "");

        conf.addTable("dt3")
                .addColumnToTable("dt3", "CCP Alpha", "ccp", "params.ccp_alpha", "");

        conf.join("min_join", List.of("dt1", "dt2", "dt3"), Map.of("saveTable", true, "filename", "concat123", "filetype", "csv"));
        conf.keepFileCol();
        conf.convertFileToFolder();
        conf.build("conf", false);
        conf.run();
    }

    public static void experiment() throws IOException {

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
            subConfig.sourceBasis("./src/resources/source_files/assignment_3");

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

//        var conf = ConfigBuilder.exportAs("json");
//
//        conf.addSource("./src/resources/source_files/assignment_2/profiling.json", "prof");
//
//        conf.addTarget("./result", List.of("csv", "html"), "prof");
//
//        conf.addTable("prof")
//                .addColumnToTable("prof", "functions", "t", "functions", "");
//
//        /// conf.addAction("read","dt",);
//        // conf.addAction("filter","prof",Map.of("table","prof","keep",List.of(Table.class),"reverse",true));
//
////         conf.addAction("at","prof",Map.of("table","prof","x",0,"y",0));
////            conf.addAction("filter", "prof", Map.of("table", "prof", "keep", List.of(Table.class), "reverse",true));
////            conf.addAction("max","prof","prof","time%",Map.of("saveRow",true));
////         conf.addAction("select","prof",Map.of("table","prof","columns",List.of("name","time%")));
//
//        conf.at("prof", "prof", 0, 0)
//                .filter("prof", "prof", List.of(Table.class), true)
//                .max("prof", "prof", "time%", true)
//                .select("prof", "prof", List.of("name", "time%"));
//
////        conf.convertFileToFolder();
//        conf.build("conf",false);
//        conf.run();

    }

}