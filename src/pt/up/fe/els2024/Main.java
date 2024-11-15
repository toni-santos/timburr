package pt.up.fe.els2024;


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

        boolean TESTING =false;

        if (TESTING) {
            experiment();
            // testing();
        } else {
            ex1();
        }
    }

    private static void ex1() throws IOException {
        var conf = ConfigBuilder.exportAs("json");

        conf.addSource("./src/resources/source_files/assignment_2/vitis-report.xml", "vitis");
        conf.addSource("./src/resources/source_files/assignment_2/decision_tree.yaml", "dt");
        conf.addSource("./src/resources/source_files/assignment_2/profiling.json", "prof");

        conf.addTarget("./result", List.of("csv", "html"), "result");
        conf.addTable("vitis")
                .addColumnToTable("vitis", "DSP48E", "r", "AreaEstimates.Resources.DSP48E", "")
                .addColumnToTable("vitis", "FF", "r", "AreaEstimates.Resources.FF", "")
                .addColumnToTable("vitis", "LUT", "r", "AreaEstimates.Resources.LUT", "")
                .addColumnToTable("vitis", "BRAM_18K", "r", "AreaEstimates.Resources.BRAM_18K", "")
                .addColumnToTable("vitis", "URAM", "r", "AreaEstimates.Resources.URAM", "");

        conf.addTable("prof")
                .addColumnToTable("prof", "functions", "t", "functions", "");

        conf.addTable("dt")
                .addColumnToTable("dt", "Hello", "x", "", "");
        conf.addAction("at","dt",Map.of("table","dt","x",0,"y",0));

        conf.addAction("select","params",Map.of("table","dt","columns",List.of("params")));
        conf.addAction("filter", "dtFiltered", Map.of("table", "dt", "keep", List.of(Table.class), "reverse",true));


        conf.addAction("at","prof",Map.of("table","prof","x",0,"y",0));
        // TODO: the list of Table:class will be transformed into string, then in comparison cannot use Table.class
        conf.addAction("filter", "prof", Map.of("table", "prof", "keep", List.of(Table.class), "reverse",true));
        conf.addAction("max","prof","prof","time%",Map.of("saveRow",true));
        conf.addAction("select","prof",Map.of("table","prof","columns",List.of("name","time%")));

        conf.addAction("join","result",List.of("vitis","prof","params","dtFiltered"),Map.of("saveTable",true, "filename","concat12", "filetype","csv"));
        conf.addAction("drop","result","result","File",Map.of());
        /// conf.addAction("read","dt",);
        //conf.addAction("filter","prof",Map.of("table","prof","keep",List.of(Table.class),"reverse",true));

        //conf.keepFileCol();
        conf.convertFileToFolder();
        conf.build("conf",false);
        conf.run();
    }

    public static void testing() throws IOException {
        var conf = ConfigBuilder.exportAs("json")
                .addSource("./src/resources/source_files/assignment_1", "dt1","dt2","dt3");

        conf.addTarget("./result", List.of("csv", "html"), "dt1")
                .addTable("dt1")
                .addColumnToTable("dt1", "CCP Alpha", "ccp", "params.ccp_alpha", "")
                .addColumnToTable("dt1", "Min Samples Split", "split", "params.min_samples_split", "");

        // conf.addAction("drop", "dropped","dt1","CCP Alpha", Map.of("saveTable",true, "filename","dropppp", "filetype","csv"));
        conf.addTable("dt2")
                .addColumnToTable("dt2", "Splitter", "splitter", "params.splitter", "")
                .addColumnToTable("dt2", "Min Samples Split", "split", "params.min_samples_split", "");

        conf.addTable("dt3")
                .addColumnToTable("dt3", "CCP Alpha", "ccp", "params.ccp_alpha", "");

        //conf.addAction("join", "min_join", List.of("dt1","dt2","dt3"), Map.of("saveTable",true, "filename","concat123", "filetype","csv"));
//        conf.keepFileCol();
//        conf.convertFileToFolder();
        conf.build("conf",false);
        conf.run();
    }

    public static void experiment() throws IOException {

        var conf = ConfigBuilder.exportAs("json");

        conf.addSource("./src/resources/source_files/assignment_2/profiling.json", "prof");

        conf.addTarget("./result", List.of("csv", "html"), "prof");

        conf.addTable("prof")
                .addColumnToTable("prof", "functions", "t", "functions", "");

        /// conf.addAction("read","dt",);
        // conf.addAction("filter","prof",Map.of("table","prof","keep",List.of(Table.class),"reverse",true));

         conf.addAction("at","prof",Map.of("table","prof","x",0,"y",0));
         // TODO: the list of Table:class will be transformed into string, then in comparison cannot use Table.class
            conf.addAction("filter", "prof", Map.of("table", "prof", "keep", List.of(Table.class), "reverse",true));
            conf.addAction("max","prof","prof","time%",Map.of("saveRow",true));
         conf.addAction("select","prof",Map.of("table","prof","columns",List.of("name","time%")));

//        conf.convertFileToFolder();
        conf.build("conf",false);
        conf.run();

    }

}